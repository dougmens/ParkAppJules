## 2024-05-23 - [Jetpack Compose List Optimization]
**Learning:** `LazyColumn` items without a `key` cause unnecessary recompositions of the entire list when items change position or are modified, leading to jank.
**Action:** Always provide a stable `key` (e.g., primary key from DB) to `items` in `LazyColumn` to ensure efficient diffing and smooth animations.

## 2024-05-23 - [Expensive Objects in Composables]
**Learning:** Creating `SimpleDateFormat` inside a Composable function (like a list item) causes expensive object allocation on every frame/recomposition.
**Action:** Always wrap expensive initializations like `SimpleDateFormat` or `DateTimeFormatter` in `remember {}` to cache the instance across recompositions.
