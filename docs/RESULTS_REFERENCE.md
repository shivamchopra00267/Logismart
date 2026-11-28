# Dataset baseline reference

Calculated directly from the supplied `Competitor Beta Dataset for Students.xlsx` (all 1,800 Delivery Orders rows):
- Baseline planned distance sum: 77,598.98 km.
- On Time: 1,222; At Risk: 487; Delayed: 91.
- Baseline on-time rate: 1,222 / 1,800 = 67.8889%.
- Mean Delay_Min: 8.7575 minutes.
- Vehicles: 52 total; 47 Available; 5 Maintenance.
- Order counts by required vehicle: Van 1,406; Bike 344; Mini Truck 50.

Optimized metrics are intentionally not asserted here. Run the application against the imported data and record its returned output. The current heuristic's allocation assumptions are stated in `ARCHITECTURE.md`.
