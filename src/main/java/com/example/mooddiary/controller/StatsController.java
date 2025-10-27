package com.example.mooddiary.controller;

import com.example.mooddiary.auth.CustomUserDetails;
import com.example.mooddiary.dao.AnalysisDao;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

  private final AnalysisDao analysisDao;

  private Long userId() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    return ((CustomUserDetails) auth.getPrincipal()).getId();
  }

  @GetMapping("/monthly")
  public Map<String, Object> monthly(@RequestParam String yyyyMM) {
    return Map.of(
        "summary", analysisDao.monthlySummary(userId(), yyyyMM),
        "daily", analysisDao.dailyTrend(userId(), yyyyMM)
    );
  }
}
