package com.workflowhub.backend.task.repository;

import com.workflowhub.backend.task.entity.Task;
import com.workflowhub.backend.task.entity.TaskStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository
        extends JpaRepository<Task, Long> {

    /*
     * Get all tasks belonging to a project
     * inside the current organization.
     */
    List<Task> findAllByProjectIdAndOrganizationId(
            Long projectId,
            Long organizationId
    );

    /*
     * Paginated variant used by GET /tasks/page.
     */
    Page<Task> findAllByProjectIdAndOrganizationId(
            Long projectId,
            Long organizationId,
            Pageable pageable
    );

    /*
     * Get tasks by project, organization and status.
     */
    List<Task> findAllByProjectIdAndOrganizationIdAndStatus(
            Long projectId,
            Long organizationId,
            TaskStatus status
    );

    /*
     * Get one task only when it belongs
     * to the current organization.
     */
    Optional<Task> findByIdAndOrganizationId(
            Long taskId,
            Long organizationId
    );

    /*
     * Get all tasks assigned to a user
     * within an organization.
     */
    Page<Task> findAllByOrganizationIdAndAssignedToUserId(
            Long organizationId,
            Long assignedToUserId,
            Pageable pageable
    );

    List<Task> findAllByOrganizationIdAndAssignedToUserId(
            Long organizationId,
            Long assignedToUserId
    );

    /*
     * Get tasks due on a specific date
     * within an organization.
     */
    List<Task> findAllByOrganizationIdAndDueDate(
            Long organizationId,
            LocalDate dueDate
    );
}