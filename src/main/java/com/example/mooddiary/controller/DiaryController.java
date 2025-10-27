package com.example.mooddiary.controller;

import com.example.mooddiary.auth.CustomUserDetails;
import com.example.mooddiary.service.DiaryService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/diaries")
@RequiredArgsConstructor
public class DiaryController {

  private final DiaryService diaryService;

  private Long currentUserId() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.getPrincipal() instanceof CustomUserDetails cud) {
      return cud.getId();
    }
    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
  }

  public static record WriteReq(@NotBlank String content, @NotNull LocalDate writtenDate) {}

  @PostMapping
  public Map<String,Object> write(@RequestBody WriteReq req) {
    Long id = diaryService.write(currentUserId(), req.content(), req.writtenDate());
    return Map.of("id", id);
  }

  // 페이징 파라미터 추가(size/page). 기본값: size=20, page=0
  @GetMapping
  public List<Map<String,Object>> list(@RequestParam String month,
                                       @RequestParam(required = false) String sentiment,
                                       @RequestParam(defaultValue = "20") int size,
                                       @RequestParam(defaultValue = "0") int page) {
    int offset = page * size;
    return diaryService.listWithAnalysisPaged(currentUserId(), month, sentiment, size, offset);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    boolean ok = diaryService.remove(currentUserId(), id);
    if (!ok) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 글만 삭제 가능");
  }
}
