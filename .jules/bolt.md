## 2024-05-23 - Database Indexing for Time-Based Queries
**Learning:** Queries that sort by a column (`ORDER BY time DESC`) can be significantly optimized by adding an index on that column, preventing full table scans.
**Action:** Always check frequently queried and sorted columns for missing indexes. In this case, adding an index to the `time` column in the `parking_events` table optimizes history retrieval.
