package com.logismart.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;
import java.math.BigDecimal;

@Service
public class OptimizationService {
 private final JdbcTemplate db;
 public OptimizationService(JdbcTemplate db){this.db=db;}

 public Map<String,Object> dashboard(){
  Map<String,Object> m=new LinkedHashMap<>();
  m.put("orders",safeCount("SELECT COUNT(*) FROM delivery_orders"));
  m.put("vehicles",safeCount("SELECT COUNT(*) FROM vehicles"));
  m.put("availableVehicles",safeCount("SELECT COUNT(*) FROM vehicles WHERE availability='Available'"));
  m.put("baselineDistanceKm",safeNumber("SELECT COALESCE(SUM(existing_planned_distance_km),0) FROM delivery_orders"));
  m.put("onTimeRate",safeNumber("SELECT COALESCE(SUM(delivery_status='On Time')/NULLIF(COUNT(*),0),0)*100 FROM delivery_orders"));
  m.put("averageDelayMin",safeNumber("SELECT COALESCE(AVG(delay_min),0) FROM delivery_orders"));
  return m;
 }
 private long safeCount(String q){try{return db.queryForObject(q,Long.class);}catch(Exception e){return 0L;}}
 private double safeNumber(String q){try{return db.queryForObject(q,Double.class);}catch(Exception e){return 0.0;}}

 // Deterministic greedy allocator: high priority first, then medium/low; exact hub/type match.
 // A vehicle is treated as one trip per order. This intentionally conservative assumption is
 // documented; it avoids pretending that an unknown multi-stop load schedule is feasible.
 public Map<String,Object> optimize(){
  List<Map<String,Object>> orders=db.queryForList("SELECT * FROM delivery_orders ORDER BY CASE priority WHEN 'High' THEN 1 WHEN 'Medium' THEN 2 ELSE 3 END, order_id");
  List<Map<String,Object>> vehicles=db.queryForList("SELECT * FROM vehicles WHERE availability='Available' ORDER BY vehicle_id");
  Set<String> used=new HashSet<>(); List<Map<String,Object>> assigned=new ArrayList<>(), rejected=new ArrayList<>();
  double km=0,cost=0; 
  for(Map<String,Object> o:orders){
   String hub=(String)o.get("origin_hub"), type=(String)o.get("required_vehicle_type");
   double weight=((Number)o.get("package_weight_kg")).doubleValue();
   Map<String,Object> chosen=null; double best=Double.MAX_VALUE;
   for(Map<String,Object> v:vehicles){
    String id=(String)v.get("vehicle_id");
    if(used.contains(id) || !hub.equals(v.get("hub")) || !type.equals(v.get("vehicle_type"))) continue;
    double cap=((Number)v.get("capacity_kg")).doubleValue();
    if(cap<weight) continue;
    double rate=((Number)v.get("cost_per_km_inr")).doubleValue();
    if(rate<best){best=rate;chosen=v;}
   }
   if(chosen==null){rejected.add(Map.of("orderId",o.get("order_id"),"reason","NO_UNUSED_AVAILABLE_COMPATIBLE_VEHICLE_OR_CAPACITY"));continue;}
   used.add((String)chosen.get("vehicle_id"));
   double d=((Number)o.get("distance_km")).doubleValue();
   double c=d*((Number)chosen.get("cost_per_km_inr")).doubleValue(); km+=d;cost+=c;
   assigned.add(Map.of("orderId",o.get("order_id"),"vehicleId",chosen.get("vehicle_id"),"hub",hub,"zone",o.get("destination_zone"),"distanceKm",d,"estimatedCostInr",c));
  }
  int total=orders.size(); double rate=total==0?0:assigned.size()*100.0/total;
  Map<String,Object> result=new LinkedHashMap<>();
  result.put("totalOrders",total);result.put("allocatedOrders",assigned.size());result.put("unallocatedOrders",rejected.size());
  result.put("allocationRatePct",round(rate));result.put("optimizedDistanceKm",round(km));result.put("estimatedCostInr",round(cost));
  result.put("assignments",assigned);result.put("unallocated",rejected);
  return result;
 }
 private double round(double x){return Math.round(x*100.0)/100.0;}
}
