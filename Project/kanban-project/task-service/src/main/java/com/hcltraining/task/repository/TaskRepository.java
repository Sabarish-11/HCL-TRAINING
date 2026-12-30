package com.hcltraining.task.repository;

import com.hcltraining.task.entity.TaskEntity;
import com.hcltraining.task.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
    Page<TaskEntity> findByProjectId(Long projectId, Pageable pageable);
    Page<TaskEntity> findByProjectIdAndStatus(Long projectId, TaskStatus status, Pageable pageable);
    Page<TaskEntity> findByProjectIdAndOwnerUsername(Long projectId, String ownerUsername, Pageable pageable);
    Page<TaskEntity> findByProjectIdAndStatusAndOwnerUsername(
            Long projectId, TaskStatus status, String ownerUsername, Pageable pageable);

    @Modifying(flushAutomatically = true)
    @Query("update TaskEntity task set task.version = task.version + 1 "
            + "where task.id = :taskId and task.version = :expectedVersion")
    int incrementVersionIfCurrent(@Param("taskId") Long taskId,
                                  @Param("expectedVersion") Long expectedVersion);
}
