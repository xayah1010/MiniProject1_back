package com.example.mooddiary.service;

import com.example.mooddiary.dao.AnalysisDao;
import com.example.mooddiary.dto.Analysis;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AnalysisService {

  private final AnalysisDao analysisDao;
  private final ObjectMapper om = new ObjectMapper();

  @Value("${openai.api-key:}") private String apiKey;
  @Value("${openai.model:gpt-4o-mini}") private String model;
  @Value("${openai.base-url:https://api.openai.com/v1}") private String baseUrl;
  @Value("${openai.timeout-ms:10000}") private int timeoutMs;

  private HttpClient client;

  @jakarta.annotation.PostConstruct
  void init() {
    client = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(timeoutMs)).build();
    System.out.println("[OpenAI] apiKey? " + (apiKey == null || apiKey.isBlank() ? "NONE" : "LOADED(len=" + apiKey.length() + ")"));
  }

  public void analyzeAndSave(Long diaryId, String content) {
    Analysis a = new Analysis();
    a.setDiaryId(diaryId);

    try {
      if (apiKey == null || apiKey.isBlank()) {
        System.err.println("[OpenAI] No API key → skip analysis");
        analysisDao.upsert(a);
        return;
      }

      // 1) JSON만 반환하도록 강제 (chat.completions의 response_format 지원 사용)
      String systemMsg = """
          You are a sentiment analyzer for Korean diary entries.
          Output MUST be a single JSON object with:
          {"sentiment":"POS|NEG|NEU","keywords":["..."],"summary":"..."}.
          """;
      String userMsg = "텍스트: ```" + content + "```";

      Map<String, Object> body = new LinkedHashMap<>();
      body.put("model", model);
      body.put("temperature", 0);
      body.put("response_format", Map.of("type", "json_object")); // ★ JSON 강제
      body.put("messages", List.of(
          Map.of("role", "system", "content", systemMsg),
          Map.of("role", "user",   "content", userMsg)
      ));
      String json = om.writeValueAsString(body);

      // 2) 호출
      HttpRequest req = HttpRequest.newBuilder()
          .uri(URI.create(baseUrl + "/chat/completions"))
          .timeout(Duration.ofMillis(timeoutMs))
          .header("Authorization", "Bearer " + apiKey)
          .header("Content-Type", "application/json; charset=utf-8")
          .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
          .build();

      HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (res.statusCode() / 100 != 2) {
        System.err.println("[OpenAI] HTTP " + res.statusCode() + " body=" + res.body());
        analysisDao.upsert(a);
        return;
      }

      // 3) 응답 파싱 (코드펜스/여분 텍스트 방어)
      String contentText = om.readTree(res.body())
          .path("choices").get(0)
          .path("message").path("content")
          .asText(null);

      if (contentText == null || contentText.isBlank()) {
        System.err.println("[OpenAI] Empty content");
        analysisDao.upsert(a);
        return;
      }

      String jsonOnly = extractJson(contentText);
      JsonNode node = om.readTree(jsonOnly);

      String sentiment = node.path("sentiment").asText(null); // "POS" | "NEG" | "NEU"
      String summary   = node.path("summary").asText(null);
      String keywords  = node.path("keywords").isArray() ? node.path("keywords").toString() : null;

      a.setSentiment(emptyToNull(sentiment));
      a.setSummary(emptyToNull(summary));
      a.setKeywords(emptyToNull(keywords));
    } catch (Exception e) {
      e.printStackTrace();
      a.setSentiment(null);
      a.setSummary(null);
      a.setKeywords(null);
    }

    analysisDao.upsert(a);
  }

  private static String emptyToNull(String s) { return (s == null || s.isBlank()) ? null : s; }

  /** 모델이 ```json ... ``` 같은 코드펜스를 붙여 보내도 JSON만 뽑아내기 */
  private static String extractJson(String text) {
    // 코드펜스 제거
    String t = text.replaceAll("(?s)```json\\s*", "```").replaceAll("(?s)```\\s*", "```");
    if (t.contains("```")) {
      int first = t.indexOf("```"); int last = t.lastIndexOf("```");
      if (first != -1 && last != -1 && last > first) t = t.substring(first + 3, last);
    }
    t = t.trim();

    // 첫 번째 { ... } 블록만 추출 (중첩 괄호 균형 맞추기)
    int start = t.indexOf('{');
    if (start == -1) return t; // 어차피 parse 시 예외 처리
    int depth = 0;
    for (int i = start; i < t.length(); i++) {
      char c = t.charAt(i);
      if (c == '{') depth++;
      if (c == '}') {
        depth--;
        if (depth == 0) return t.substring(start, i + 1);
      }
    }
    return t; // 못 찾았으면 원문 반환
  }
}
