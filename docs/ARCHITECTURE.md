# Architecture

```text
React + Vite (browser)
       | HTTP JSON /api
       v
Java 21 + Spring Boot REST API
       |
       +-- Validation / AllocationService / Route heuristic / KPI service
       |
       v
MySQL 8 (orders, vehicles, distance matrix, runs, assignments)

Local development: run frontend, backend and MySQL as separate native processes.
```

## API
- `GET /api/health` – service health
- `GET /api/dashboard` – counts and baseline KPIs
- `POST /api/optimize` – run deterministic priority-first allocation and return assignment results

## Current heuristic and assumptions
- Orders are processed High, Medium, Low priority, then by order ID.
- Candidate vehicle must be Available and match the order's origin hub and required vehicle type.
- Package weight must fit the vehicle's rated capacity.
- Each order is modeled as a separate trip. Vehicle working minutes accumulate using `service_time + distance / 30 km/h`; trips exceeding maximum working minutes are rejected.
- The least cost-per-km feasible vehicle is selected. This is a greedy heuristic, not an exact vehicle-routing solver.
- The API uses supplied `Distance_Km` per order for the current estimate. The zone matrix is retained for future multi-stop shortest-path enhancement.
- No actual optimized performance claim is pre-filled. Run the application and capture the returned figures; disclose allocation rate alongside distance.
