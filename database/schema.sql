CREATE DATABASE IF NOT EXISTS logismart;
USE logismart;

CREATE TABLE IF NOT EXISTS vehicles (
  vehicle_id VARCHAR(30) PRIMARY KEY, hub VARCHAR(40) NOT NULL,
  vehicle_type VARCHAR(30) NOT NULL, capacity_kg DECIMAL(10,2) NOT NULL,
  cost_per_km_inr DECIMAL(10,2) NOT NULL, availability VARCHAR(20) NOT NULL,
  max_working_minutes INT NOT NULL
);
CREATE TABLE IF NOT EXISTS delivery_orders (
  order_id VARCHAR(30) PRIMARY KEY, origin_hub VARCHAR(40) NOT NULL,
  destination_zone VARCHAR(30) NOT NULL, distance_km DECIMAL(10,2) NOT NULL,
  package_weight_kg DECIMAL(10,2) NOT NULL, priority VARCHAR(20) NOT NULL,
  delivery_window VARCHAR(30), required_vehicle_type VARCHAR(30) NOT NULL,
  service_time_min DECIMAL(10,2) NOT NULL,
  existing_planned_distance_km DECIMAL(10,2) NOT NULL,
  existing_estimated_time_min DECIMAL(10,2) NOT NULL,
  delay_min DECIMAL(10,2) NOT NULL, delivery_status VARCHAR(20) NOT NULL
);
CREATE TABLE IF NOT EXISTS zone_distances (
  from_location VARCHAR(40) NOT NULL, to_location VARCHAR(40) NOT NULL,
  distance_km DECIMAL(10,2) NOT NULL,
  PRIMARY KEY(from_location,to_location)
);
CREATE TABLE IF NOT EXISTS optimization_runs (
  run_id BIGINT AUTO_INCREMENT PRIMARY KEY, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  total_orders INT NOT NULL, allocated_orders INT NOT NULL,
  baseline_distance_km DECIMAL(12,2) NOT NULL, optimized_distance_km DECIMAL(12,2) NOT NULL,
  estimated_cost_inr DECIMAL(14,2) NOT NULL
);
CREATE TABLE IF NOT EXISTS assignments (
  assignment_id BIGINT AUTO_INCREMENT PRIMARY KEY, run_id BIGINT NOT NULL,
  order_id VARCHAR(30) NOT NULL, vehicle_id VARCHAR(30),
  allocation_status VARCHAR(30) NOT NULL, reason VARCHAR(100),
  route_sequence INT, route_distance_km DECIMAL(10,2),
  CONSTRAINT fk_assignment_run FOREIGN KEY(run_id) REFERENCES optimization_runs(run_id)
);
CREATE INDEX idx_orders_hub_type ON delivery_orders(origin_hub,required_vehicle_type);
CREATE INDEX idx_vehicle_hub_type_status ON vehicles(hub,vehicle_type,availability);
