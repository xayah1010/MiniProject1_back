package com.example.mooddiary.auth;

import com.example.mooddiary.dao.UserDao;
import com.example.mooddiary.dto.User;
import com.example.mooddiary.dto.AuthDtos;
import com.example.mooddiary.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final UserDao userDao;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenProvider jwtTokenProvider;

  @PostMapping("/signup")
  public ResponseEntity<?> signup(@Valid @RequestBody AuthDtos.SignupReq req) {
    User exist = userDao.findByEmail(req.getEmail());
    if (exist != null) return ResponseEntity.status(HttpStatus.CONFLICT).body("이미 가입된 이메일입니다.");
    User u = new User();
    u.setEmail(req.getEmail());
    u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
    userDao.insertUser(u);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@Valid @RequestBody AuthDtos.LoginReq req) {
    User u = userDao.findByEmail(req.getEmail());
    if (u == null || !passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("이메일 또는 비밀번호가 올바르지 않습니다.");
    }
    String token = jwtTokenProvider.createToken(u.getId(), u.getEmail());
    return ResponseEntity.ok(new AuthDtos.TokenRes(token, "Bearer", 7200_000L));
  }
}
