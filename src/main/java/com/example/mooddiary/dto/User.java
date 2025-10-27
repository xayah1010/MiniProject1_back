package com.example.mooddiary.dto;

import lombok.Data;
import java.sql.Timestamp;

@Data
public class User {
  private Long id;
  private String email;
  private String passwordHash;
  private Timestamp createdAt;
}
