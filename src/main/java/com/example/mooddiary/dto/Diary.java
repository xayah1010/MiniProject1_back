package com.example.mooddiary.dto;

import lombok.Data;
import java.sql.Timestamp;
import java.time.LocalDate;

@Data
public class Diary {
  private Long id;
  private Long userId;
  private String content;
  private LocalDate writtenDate;
  private Timestamp createdAt;
}
