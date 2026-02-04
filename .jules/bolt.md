## 2025-02-18 - Scope Discipline
**Learning:** Even when multiple performance issues (e.g., missing `LazyColumn` keys and unmemoized objects) exist in the same file and are easy to fix, grouping them violates the "ONE small performance improvement" constraint. Atomic PRs are stricter than efficiency.
**Action:** When multiple independent optimizations are found, pick the single most impactful one (e.g., heavy object allocation in render loop) and ignore the others for the current task.
