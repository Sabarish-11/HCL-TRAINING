package com.hcltraining.task;

import com.hcltraining.task.entity.TaskEntity;
import com.hcltraining.task.model.TaskPriority;
import com.hcltraining.task.model.TaskStatus;
import com.hcltraining.task.repository.TaskRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class TaskRepositoryTests {
    @Autowired TaskRepository repository;
    @Autowired EntityManager entityManager;

    @Test
    void persistsAndQueriesTasksByProjectAndStatusWithPagingAndAscendingIds() {
        TaskEntity first = repository.saveAndFlush(task(201L, "First", TaskStatus.TODO));
        repository.saveAndFlush(task(201L, "Second", TaskStatus.IN_REVIEW));
        repository.saveAndFlush(task(202L, "Other project", TaskStatus.TODO));
        entityManager.clear();

        PageRequest pageRequest = PageRequest.of(0, 1, Sort.by(Sort.Direction.ASC, "id"));
        Page<TaskEntity> firstPage = repository.findByProjectId(201L, pageRequest);
        Page<TaskEntity> review = repository.findByProjectIdAndStatus(201L, TaskStatus.IN_REVIEW,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "id")));

        assertThat(firstPage.getTotalElements()).isEqualTo(2);
        assertThat(firstPage.getTotalPages()).isEqualTo(2);
        assertThat(firstPage.getContent()).extracting(TaskEntity::getId).containsExactly(first.getId());
        assertThat(review.getContent()).extracting(TaskEntity::getTitle).containsExactly("Second");
        assertThat(repository.findById(first.getId())).isPresent();
    }

    private TaskEntity task(Long projectId, String title, TaskStatus status) {
        return new TaskEntity(projectId, title, "description", status, TaskPriority.MEDIUM, null);
    }
}
