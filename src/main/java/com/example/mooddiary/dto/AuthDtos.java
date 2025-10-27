package com.example.mooddiary.dto;

import lombok.*;
import jakarta.validation.constraints.*;

public class AuthDtos {

  @Data
  public static class SignupReq {
    @Email @NotBlank private String email;
    @Size(min=6, max=100) @NotBlank private String password;
  }

  @Data
  public static class LoginReq {
    @Email @NotBlank private String email;
    @NotBlank private String password;
  }

  @Data @AllArgsConstructor
  public static class TokenRes {
    private String token;
    private String tokenType;
    private long expiresIn;
  }
}
