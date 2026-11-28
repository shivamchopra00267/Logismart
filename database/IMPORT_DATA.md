# Import supplied data into MySQL Workbench

1. Open MySQL Workbench and connect to the local MySQL 8 server.
2. Open `schema.sql` and execute it. It creates the `logismart` schema and four tables.
3. Import the three CSV files from `data/processed/` using **Table Data Import Wizard**:
   - `delivery_orders.csv` → `delivery_orders`
   - `vehicle_master.csv` → `vehicles`
   - `zone_distance_matrix.csv` is a wide matrix; import via the provided normalized CSV instead (see note below).
4. For the distance matrix, create normalized rows using the SQL helper approach below or use the XLSX sheet as reference. The current Java prototype's optimization endpoint uses each order's `Distance_Km`, not the matrix table.
5. Verify with:
   `SELECT COUNT(*) FROM delivery_orders;` (expected 1800)
   `SELECT COUNT(*) FROM vehicles;` (expected 52)
   `SELECT SUM(existing_planned_distance_km) FROM delivery_orders;` (expected 77598.98)

The matrix is retained in `data/raw/competitor_beta_dataset.xlsx` and `data/processed/zone_distance_matrix.csv` for reference. The prototype does not silently invent missing matrix values.
