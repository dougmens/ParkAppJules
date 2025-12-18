# Bolt's Journal

## 2024-05-22 - [SimpleDateFormat in Compose]
**Learning:** Instantiating `SimpleDateFormat` directly within a Composable function causes significant overhead because it is re-created on every recomposition.
**Action:** Move `SimpleDateFormat` instances to a companion object, ViewModel, or `remember` block to ensure they are reused.
