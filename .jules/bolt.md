## 2024-05-22 - Initial Performance Assessment
**Learning:** The `HistoryItem` composable instantiates `SimpleDateFormat` during every recomposition, creating unnecessary object allocation overhead. This should be memoized.
**Action:** Use `remember` to cache formatters in Composables or use `java.time` alternatives.

**Learning:** The `parking_events` table in `AppDatabase.kt` lacks an index on the `time` column, causing inefficient sorting and full table scans.
**Action:** Add `@Index` to the Entity in future updates (requires migration).

**Learning:** `CarParkEvent` model has a stable `id` from the database, but `LazyColumn` in `MainActivity` doesn't use it as a key, potentially causing unnecessary recompositions.
**Action:** Always provide a `key` lambda to `items` in `LazyColumn` for dynamic lists.
