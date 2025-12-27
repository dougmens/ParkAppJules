# Bolt's Journal

## 2024-05-22 - Room Database Indexing
**Learning:** Adding indexes to frequently queried columns in Room (SQLite) significantly improves query performance, especially for range queries like timestamps.
**Action:** Always verify if filter columns in `WHERE` clauses are indexed.

## 2024-05-22 - LazyColumn Keys
**Learning:** Providing stable keys to `LazyColumn` items avoids unnecessary recompositions and state loss during scrolling or data updates.
**Action:** Always use `key = { item.id }` in `items`.

## 2024-05-23 - DateTimeFormatter caching
**Learning:** Creating `DateTimeFormatter` instances is expensive. In Compose, if used inside a list item, it should be remembered or passed as a static dependency.
**Action:** Use `remember { DateTimeFormatter.ofPattern(...) }` or a static/singleton formatter.
