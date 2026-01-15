## 2024-05-23 - [Jetpack Compose List Performance]
**Learning:** `LazyColumn` items should always use the `key` parameter to prevent unnecessary recompositions and maintain state, especially with dynamic lists.
**Action:** Always verify `LazyColumn` usage and add `key` where a stable ID is available. Also, `remember` expensive objects like `SimpleDateFormat` inside Composables.
