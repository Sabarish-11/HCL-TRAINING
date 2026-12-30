package com.hcltraining.task;

import com.hcltraining.task.entity.TaskEntity;
import com.hcltraining.task.model.TaskPriority;
import com.hcltraining.task.model.TaskStatus;
import com.hcltraining.task.repository.TaskRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "test-user", roles = "USER")
class TaskConcurrentUpdateTests {
    private static final long READ_TIMEOUT_SECONDS = 10;
    private static final long WORKER_TIMEOUT_SECONDS = 20;

    @Autowired private MockMvc mockMvc;
    @Autowired private EntityManager entityManager;
    @MockitoSpyBean private TaskRepository taskRepository;

    @Test
    void twoTransactionsReadVersionZeroBeforeCompetingUpdates() throws Exception {
        TaskEntity saved = taskRepository.saveAndFlush(new TaskEntity(987654L,
                "Concurrent initial", "Concurrency test", TaskStatus.TODO,
                TaskPriority.HIGH, null, "test-user"));
        long taskId = saved.getId();

        CountDownLatch bothTransactionsReadyToFlush = new CountDownLatch(2);
        CountDownLatch releaseFlushes = new CountDownLatch(1);
        AtomicInteger gatedFlushes = new AtomicInteger();
        doAnswer(invocation -> {
            if (gatedFlushes.incrementAndGet() <= 2) {
                bothTransactionsReadyToFlush.countDown();
                if (!releaseFlushes.await(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting to release competing flushes");
                }
            }
            entityManager.flush();
            return null;
        }).when(taskRepository).flush();

        ExecutorService workers = Executors.newFixedThreadPool(2);
        boolean terminated;
        try {
            Future<UpdateResult> first = workers.submit(
                    () -> update(taskId, "Concurrent A"));
            Future<UpdateResult> second = workers.submit(
                    () -> update(taskId, "Concurrent B"));

            assertThat(bothTransactionsReadyToFlush.await(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS))
                    .as("both service transactions must load version 0 before either flush proceeds")
                    .isTrue();
            assertThat(gatedFlushes).hasValue(2);
            releaseFlushes.countDown();

            List<UpdateResult> results = List.of(first.get(WORKER_TIMEOUT_SECONDS, TimeUnit.SECONDS),
                    second.get(WORKER_TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertThat(results.stream().map(UpdateResult::status))
                    .containsExactlyInAnyOrder(200, 409);

            UpdateResult winner = results.stream().filter(result -> result.status() == 200)
                    .findFirst().orElseThrow();
            TaskEntity finalRecord = taskRepository.findById(taskId).orElseThrow();
            assertThat(finalRecord.getTitle()).isEqualTo(winner.title());
            assertThat(finalRecord.getDescription()).isEqualTo("Concurrency test");
            assertThat(finalRecord.getVersion()).isEqualTo(1L);
        } finally {
            releaseFlushes.countDown();
            workers.shutdownNow();
            terminated = workers.awaitTermination(WORKER_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (terminated) {
                taskRepository.deleteById(taskId);
            }
        }
        assertThat(terminated).as("concurrent request workers terminate cleanly").isTrue();
    }

    private UpdateResult update(long taskId, String title) throws Exception {
        return new UpdateResult(title,
                mockMvc.perform(patch("/api/v1/tasks/{taskId}", taskId)
                                .with(user("test-user").roles("USER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"title\":\"" + title + "\",\"version\":0}"))
                        .andReturn().getResponse().getStatus());
    }

    private record UpdateResult(String title, int status) {
    }
}
