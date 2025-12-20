## 2024-05-23 - LazyColumn Keys and Object Instantiation
**Learning:** `LazyColumn` items should always utilize the `key` parameter (referencing stable IDs like `CarParkEvent.id`) to optimize list rendering performance. Expensive objects (e.g., `SimpleDateFormat`) must be memoized using `remember` or instantiated outside of Composables to prevent performance overhead during recomposition.
**Action:** Always check `LazyColumn` usage for missing keys and inspect Composables for repeated expensive object creation.
