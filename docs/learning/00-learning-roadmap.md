# 00 — Learning Roadmap

## 1. What it means
A study path through WorkFlowHub that teaches each technology from the project's own code.

## 2. Why WorkFlowHub needs it
Reading generic tutorials does not show how pieces combine. Every guide here points at real files you can open.

## 3. Real feature where it is used
The whole product: auth → organizations → teams/projects → tasks → collaboration.

## 4. Source files
- `docs/learning/*.md`

## 5. Code from the project
Suggested order: 01 setup → 02–06 Java → 07–09 Spring and security → 10–14 API, JPA, SQL, transactions, tenancy → 15–18 frontend → 19–20 testing and deployment → 21–22 design and interviews → 23–24 DSA.

## 6. How the code works internally
Each guide has ten sections (meaning, why, feature, files, code, internals, mistakes, questions, answers, exercise). Code blocks are extracted from the repository by a script, so they match the source at generation time.

## 7. Common mistakes
- Reading without opening the files.
- Skipping the exercises.
- Treating un-run backend code as proven: the backend could not be compiled in the build environment.

## 8. Interview questions
1. Where should a newcomer start?

## 9. Strong model answers
1. Run the stack (01), read the authentication path (09), then follow one feature end to end: create a task (10, 11, 13, 17).

## 10. Practical exercise
Draw the request path of "create task" from the React dialog to the SQL insert, naming every file it touches.
