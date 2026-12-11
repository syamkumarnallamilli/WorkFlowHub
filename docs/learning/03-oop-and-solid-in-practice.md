# 03 — OOP and SOLID in Practice

## 1. What it means
Single responsibility, dependency inversion and interface-based design applied to services.

## 2. Why WorkFlowHub needs it
The task rules change often (status model, permissions). Isolating them limits the blast radius.

## 3. Real feature where it is used
Task status rules extracted from the service into a pure class.

## 4. Source files
- `task/domain/TaskStatusTransitions.java`
- `task/service/TaskService.java`
- `task/service/TaskServiceImpl.java`

## 5. Code from the project
```java
// task/domain/TaskStatusTransitions.java
    public static boolean isAllowed(TaskStatus from, TaskStatus to) {
        return from == to || ALLOWED.get(from).contains(to);
    }

    /** True when only a manager or organization admin may make the move. */
    public static boolean requiresPrivilege(TaskStatus from, TaskStatus to) {
        return from != to
                && (to == TaskStatus.CANCELLED
                || from == TaskStatus.DONE
                || from == TaskStatus.CANCELLED);
```

## 6. How the code works internally
The service decides *who* may act; `TaskStatusTransitions` decides *whether the move is legal*. The class is `final` with a private constructor and static methods because it holds no state.

## 7. Common mistakes
- Putting every rule in the service (untestable without Spring).
- Depending on implementations instead of interfaces.
- Leaking HTTP concerns into domain classes.

## 8. Interview questions
1. Which SOLID principle motivated `TaskStatusTransitions`?
2. How does constructor injection support the dependency inversion principle?

## 9. Strong model answers
1. Single responsibility: a state machine is a separate reason to change from permissions and persistence.
2. Classes receive abstractions (`TaskService`, `NotificationService`) rather than constructing collaborators, so implementations can be swapped or mocked.

## 10. Practical exercise
Add a rule "IN_REVIEW can only be entered if an assignee exists" to the state machine and write the unit test first.
