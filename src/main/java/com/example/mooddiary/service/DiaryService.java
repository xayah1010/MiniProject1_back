package com.example.mooddiary.service;

import com.example.mooddiary.dao.AnalysisDao;
import com.example.mooddiary.dao.DiaryDao;
import com.example.mooddiary.dto.Diary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DiaryService {

  private final DiaryDao diaryDao;
  private final AnalysisDao analysisDao;
  private final AnalysisService analysisService;

  @Transactional
  public Long write(Long userId, String content, LocalDate date) {
    Diary d = new Diary();
    d.setUserId(userId);
    d.setContent(content);
    LocalDate effective = (date != null) ? date : LocalDate.now();
    d.setWrittenDate(effective);
    
    diaryDao.insertDiary(d);
    analysisService.analyzeAndSave(d.getId(), content);
    
    
    return d.getId();
  }

  // 기본 조회
  public List<Map<String, Object>> listWithAnalysis(Long userId, String yyyyMM, String sentiment) {
    var diaries = diaryDao.selectByMonth(userId, yyyyMM, sentiment);
    return toViewModel(diaries);
  }

  // 페이징 조회
  public List<Map<String, Object>> listWithAnalysisPaged(Long userId, String yyyyMM,
                                                         String sentiment, int limit, int offset) {
    var diaries = diaryDao.selectByMonthPaged(userId, yyyyMM, sentiment, limit, offset);
    return toViewModel(diaries);
  }

  public boolean remove(Long userId, Long diaryId) {
    return diaryDao.deleteByIdAndUser(diaryId, userId) == 1;
  }

  /** 내부 공용: 조회 결과를 응답용 Map으로 변환 (null-safe) */
  private List<Map<String, Object>> toViewModel(List<Diary> diaries) {
    List<Map<String, Object>> result = new ArrayList<>();
    for (Diary d : diaries) {
      var a = analysisDao.findByDiaryId(d.getId());

      Map<String, Object> analysisMap = new LinkedHashMap<>();
      if (a != null) {
        analysisMap.put("sentiment", a.getSentiment());
        if (a.getKeywords() != null) analysisMap.put("keywords", a.getKeywords());
        if (a.getSummary() != null) analysisMap.put("summary", a.getSummary());
      } else {
        analysisMap.put("sentiment", null); // LinkedHashMap은 null 허용
      }

      Map<String, Object> item = new LinkedHashMap<>();
      item.put("id", d.getId());
      item.put("date", d.getWrittenDate().toString());
      item.put("content", d.getContent());
      item.put("analysis", analysisMap);

      result.add(item);
    }
    return result;
  }
}
