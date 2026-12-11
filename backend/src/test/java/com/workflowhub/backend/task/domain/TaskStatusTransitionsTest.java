package com.workflowhub.backend.task.domain;

import com.workflowhub.backend.task.entity.TaskStatus;
import org.junit.jupiter.api.Test;

import static com.workflowhub.backend.task.entity.TaskStatus.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskStatusTransitionsTest {

    @Test
    void forwardMovesAreAllowed() {
        assertTrue(TaskStatusTransitions.isAllowed(TODO, IN_PROGRESS));
        assertTrue(TaskStatusTransitions.isAllowed(IN_PROGRESS, IN_REVIEW));
        assertTrue(TaskStatusTransitions.isAllowed(IN_REVIEW, DONE));
        assertTrue(TaskStatusTransitions.isAllowed(IN_PROGRESS, DONE));
    }

    @Test
    void skippingAheadFromTodoIsRejected() {
        assertFalse(TaskStatusTransitions.isAllowed(TODO, DONE));
        assertFalse(TaskStatusTransitions.isAllowed(TODO, IN_REVIEW));
    }

    @Test
    void doneAndCancelledOnlyReopen() {
        assertTrue(TaskStatusTransitions.isAllowed(DONE, IN_PROGRESS));
        assertFalse(TaskStatusTransitions.isAllowed(DONE, TODO));
        assertTrue(TaskStatusTransitions.isAllowed(CANCELLED, TODO));
        assertFalse(TaskStatusTransitions.isAllowed(CANCELLED, DONE));
    }

    @Test
    void sameStatusIsANoOp() {
        for (TaskStatus status : TaskStatus.values()) {
            assertTrue(TaskStatusTransitions.isAllowed(status, status));
            assertFalse(TaskStatusTransitions.requiresPrivilege(status, status));
        }
    }

    @Test
    void cancelAndReopenNeedPrivilege() {
        assertTrue(TaskStatusTransitions.requiresPrivilege(TODO, CANCELLED));
        assertTrue(TaskStatusTransitions.requiresPrivilege(DONE, IN_PROGRESS));
        assertTrue(TaskStatusTransitions.requiresPrivilege(CANCELLED, TODO));
        assertFalse(TaskStatusTransitions.requiresPrivilege(TODO, IN_PROGRESS));
        assertFalse(TaskStatusTransitions.requiresPrivilege(IN_REVIEW, DONE));
    }

    @Test
    void everyStatusHasAtLeastOneExit() {
        for (TaskStatus from : TaskStatus.values()) {
            int exits = 0;
            for (TaskStatus to : TaskStatus.values()) {
                if (from != to && TaskStatusTransitions.isAllowed(from, to)) {
                    exits++;
                }
            }
            assertTrue(exits >= 1, from + " must not be a dead end");
        }
        assertEquals(5, TaskStatus.values().length);
    }
}
