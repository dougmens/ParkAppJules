## 2024-05-23 - SimpleDateFormat in Composables
**Learning:** Found heavy `SimpleDateFormat` instantiation inside list items (`HistoryItem`). This causes significant jank during scrolling as it runs on every recomposition/bind.
**Action:** Always wrap locale-sensitive formatters in `remember {}` within Composables, especially in lazy lists.
