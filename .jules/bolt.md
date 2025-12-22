## 2024-05-22 - [Compose List Optimization]
**Learning:** LazyColumn items lacking stable keys cause unnecessary recompositions and state loss during list updates.
**Action:** Always provide a stable `key` parameter (e.g., entity ID) to `items` or `itemsIndexed`.
