
## 2026-01-14 - [Compose List Rendering Optimization]
**Learning:** The `LazyColumn` displaying parking history lacked stable keys and instantiated `SimpleDateFormat` on every recomposition. In lists with frequent updates or scrolling, this causes unnecessary recompositions and object allocations.
**Action:** Always provide a stable `key` (like `id`) to `items` and use `remember` for expensive objects like `SimpleDateFormat` within list items to minimize overhead.
