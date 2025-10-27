// src/main/java/com/example/mooddiary/HealthController.java
package com.example.mooddiary;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class HealthController {
  @GetMapping("/api/health")
  public Map<String,String> health() { return Map.of("status","OK"); }
}
