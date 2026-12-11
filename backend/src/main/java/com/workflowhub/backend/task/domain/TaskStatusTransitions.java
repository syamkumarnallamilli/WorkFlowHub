package com.workflowhub.backend.task.domain;

import com.workflowhub.backend.task.entity.TaskStatus;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Task status state machine.
 *
 * Pure and framework-free so it can be unit-tested without Spring.
 *
 * TODO        -> IN_PROGRESS, CANCELLED
 * IN_PROGRESS -> TODO, IN_REVIEW, DONE, CANCELLED
 * IN_REVIEW   -> IN_PROGRESS, DONE, CANCELLED
 * DONE        -> IN_PROGRESS            (reopen)
 * CANCELLED   -> TODO                   (reopen)
 *
 * Cancelling and reopening require a manager or organization admin.
 */
public final class TaskStatusTransitions {

    private static final Map<TaskStatus, Set<TaskStatus>> ALLOWED =
            new EnumMap<>(TaskStatus.class);

    static {
        ALLOWED.put(TaskStatus.TODO,
                EnumSet.of(TaskStatus.IN_PROGRESS, TaskStatus.CANCELLED));
        ALLOWED.put(TaskStatus.IN_PROGRESS,
                EnumSet.of(TaskStatus.TODO, TaskStatus.IN_REVIEW,
                        TaskStatus.DONE, TaskStatus.CANCELLED));
        ALLOWED.put(TaskStatus.IN_REVIEW,
                EnumSet.of(TaskStatus.IN_PROGRESS, TaskStatus.DONE,
                        TaskStatus.CANCELLED));
        ALLOWED.put(TaskStatus.DONE,
                EnumSet.of(TaskStatus.IN_PROGRESS));
        ALLOWED.put(TaskStatus.CANCELLED,
                EnumSet.of(TaskStatus.TODO));
    }

    private TaskStatusTransitions() {
    }

    /** A move to the same status is a no-op and always allowed. */
    public static boolean isAllowed(TaskStatus from, TaskStatus to) {
        return from == to || ALLOWED.get(from).contains(to);
    }

    /** True when only a manager or organization admin may make the move. */
    public static boolean requiresPrivilege(TaskStatus from, TaskStatus to) {
        return from != to
                && (to == TaskStatus.CANCELLED
                || from == TaskStatus.DONE
                || from == TaskStatus.CANCELLED);
    }
}
