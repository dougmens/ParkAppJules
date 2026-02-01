## 2024-05-23 - Database Indexing Restriction
**Learning:** Cannot safely add database indexes (e.g., on `ParkingEntity.time`) because schema migrations cannot be verified (no emulator/tests) and handling Room version bumps without migration scripts is risky.
**Action:** Focus on UI/Code logic optimizations (like Compose stability) that don't require schema changes until environment capabilities improve.
