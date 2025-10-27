package com.example.mooddiary.dao;

import com.example.mooddiary.dto.Analysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AnalysisDao {
  int upsert(Analysis a);
  Analysis findByDiaryId(@Param("diaryId") Long diaryId);

  // 통계
  List<Map<String,Object>> monthlySummary(@Param("userId") Long userId, @Param("yyyyMM") String yyyyMM);
  List<Map<String,Object>> dailyTrend(@Param("userId") Long userId, @Param("yyyyMM") String yyyyMM);
}
