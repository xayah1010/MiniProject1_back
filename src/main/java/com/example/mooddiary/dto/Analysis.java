package com.example.mooddiary.dto;

import lombok.Data;
import java.sql.Timestamp;

@Data
public class Analysis {
  private Long id;
  private Long diaryId;
  private String sentiment; // POS | NEG | NEU
  private String keywords;
  private String summary;
  private Timestamp createdAt;
}
