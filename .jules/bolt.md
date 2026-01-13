# Bolt's Journal

## 2024-05-20 - Database Migrations in Headless Environment
**Learning:** Adding database indexes (a standard optimization) requires Safe Room migrations or version bumps, which are risky to verify without an emulator or instrumentation tests.
**Action:** Avoid schema changes in this environment unless absolutely necessary. Focus on code-level optimizations (Kotlin/Compose) first.

## 2024-05-20 - LazyColumn Key Optimization
**Learning:** Compose `LazyColumn` without keys causes inefficient recompositions during list updates.
**Action:** Always use `items(list, key = { it.id })` when stable IDs are available.

## 2024-05-20 - DateFormatter Recreation
**Learning:** Creating `SimpleDateFormat` inside a Composable causes it to be recreated on every frame/recomposition, which is expensive.
**Action:** Use `remember { SimpleDateFormat(...) }` to cache instances across recompositions.
