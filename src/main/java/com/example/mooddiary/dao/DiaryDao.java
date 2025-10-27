package com.example.mooddiary.dao;

import com.example.mooddiary.dto.Diary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DiaryDao {

  // 생성
  int insertDiary(Diary d);

  // 월별 조회 (기본)
  List<Diary> selectByMonth(@Param("userId") Long userId,
                            @Param("yyyyMM") String yyyyMM,
                            @Param("sentiment") String sentiment);

  // 월별 조회 (페이징)
  List<Diary> selectByMonthPaged(@Param("userId") Long userId,
                                 @Param("yyyyMM") String yyyyMM,
                                 @Param("sentiment") String sentiment,
                                 @Param("limit") int limit,
                                 @Param("offset") int offset);

  // 삭제 (본인 글만)
  int deleteByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);
}
