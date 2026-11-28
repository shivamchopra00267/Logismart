package com.logismart.api;
import com.logismart.service.OptimizationService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@CrossOrigin(origins={"http://localhost:5173"})
@RestController
@RequestMapping("/api")
public class OptimizationController {
 private final OptimizationService service;
 public OptimizationController(OptimizationService service){this.service=service;}
 @GetMapping("/health") public Map<String,Object> health(){return Map.of("status","UP","service","LogiSmart API");}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(){return service.dashboard();}
 @PostMapping("/optimize") public Map<String,Object> optimize(){return service.optimize();}
}
