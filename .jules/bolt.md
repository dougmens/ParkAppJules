## 2024-05-23 - [Jetpack Compose List Performance]
**Learning:** `LazyColumn` without a `key` parameter causes unnecessary recompositions of all items when the list changes, even for stable datasets. Additionally, instantiating `SimpleDateFormat` inside a Composable causes expensive object creation on every frame/recomposition.
**Action:** Always provide a stable `key` to `items()` and wrap expensive objects like date formatters in `remember { }`.
