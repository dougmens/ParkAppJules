## 2024-05-23 - Compose List Optimization
**Learning:** `LazyColumn` items without keys cause inefficient list updates and potential state loss. Always use `key` parameter with stable IDs to allow Compose to skip unnecessary recompositions.
**Action:** Check for `key` in all `LazyColumn` / `LazyRow` usages during profile phase.
