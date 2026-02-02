## 2024-10-24 - [Database] Missing Index on Timestamp
**Learning:** The `parking_events` table queries are ordered by `time DESC` but lack an index on the `time` column. This will degrade performance as history grows.
**Action:** In a future task allowing schema changes, add `@Index` to the `ParkingEntity` on the `time` column.

## 2024-10-24 - [Compose] SimpleDateFormat in LazyColumn
**Learning:** Instantiating `SimpleDateFormat` inside `LazyColumn` items causes object allocation on every recomposition/scroll. Using `remember` mitigates this but hoisting is preferred.
**Action:** When optimizing lists, check for object allocations in the `item` block.
