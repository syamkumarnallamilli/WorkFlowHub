# 04 — Collections and Generics

## 1. What it means
Choosing the right collection for ordering, uniqueness and lookup.

## 2. Why WorkFlowHub needs it
Enum-keyed rule tables, de-duplicating recipients and skills all depend on the right structure.

## 3. Real feature where it is used
Status transitions, comment notifications, employee skills.

## 4. Source files
- `task/domain/TaskStatusTransitions.java`
- `task/service/CommentServiceImpl.java`
- `employee/service/EmployeeProfileServiceImpl.java`
- `employee/entity/EmployeeProfile.java`

## 5. Code from the project
```java
// task/domain/TaskStatusTransitions.java
    private static final Map<TaskStatus, Set<TaskStatus>> ALLOWED =
            new EnumMap<>(TaskStatus.class);
```

```java
// task/service/CommentServiceImpl.java
        Map<Long, User> recipients = new LinkedHashMap<>();

        if (task.getAssignedToUser() != null) {
```

```java
// employee/entity/EmployeeProfile.java
    private Set<String> skills = new LinkedHashSet<>();
```

## 6. How the code works internally
`EnumMap`/`EnumSet` are array/bit-backed and O(1) for enum keys. `LinkedHashMap` keeps insertion order while de-duplicating by user id so a person who is both assignee and creator gets one notification. `LinkedHashSet` keeps skill order while rejecting duplicates.

## 7. Common mistakes
- Using `HashMap` when iteration order matters to the user.
- Using `List.contains` for uniqueness (O(n)).
- Forgetting that case-insensitive uniqueness needs a comparator or normalization.

## 8. Interview questions
1. Why `EnumMap` instead of `HashMap` here?
2. How are duplicate notification recipients avoided?

## 9. Strong model answers
1. Keys are a small fixed enum; `EnumMap` is faster and more memory-efficient and iterates in declaration order.
2. They are put in a map keyed by user id; `putIfAbsent` and `remove(author)` leave each interested person once, never the author.

## 10. Practical exercise
Make skills unique ignoring case using a `TreeSet(String.CASE_INSENSITIVE_ORDER)` and compare with the existing implementation.
