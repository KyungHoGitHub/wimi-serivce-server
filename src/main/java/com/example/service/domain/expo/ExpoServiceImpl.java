package com.example.service.domain.expo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.example.service.domain.expo.ExpoService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class ExpoServiceImpl implements ExpoService {

    private final RestClient restClient;

    public ExpoServiceImpl() {
        this.restClient = RestClient.builder()
                .baseUrl("https://exp.host/--/api/v2")
                .build();
    }

    @Override
    public String sendPush(
            String pushToken,
            String title,
            String body,
            Map<String, Object> data
    ) {
        Map<String, Object> request = Map.of(
                "to", pushToken,
                "title", title,
                "body", body,
                "sound", "default",
                "data", data == null ? Map.of() : data
        );

        return restClient.post()
                .uri("/push/send")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);
    }

    @Override
    public String sendPushBatch(List<String> pushTokens, String title, String body, Map<String, Object> data) {

        if (pushTokens == null || pushTokens.isEmpty()) {
            return "";
        }

        Map<String, Object> safeData = data == null ? Map.of() : data;

        List<Map<String, Object>> messages = pushTokens.stream()
                .distinct()
                .map(token -> Map.<String, Object>of(
                        "to", token,
                        "title", title,
                        "body", body,
                        "sound", "default",
                        "channelId", "default",   // 안드로이드 알림 채널 (앱에서 만든 채널 이름과 일치해야 함)
                        "data", safeData
                ))
                .toList();

        // Expo 푸시 API는 요청당 최대 100건이라 나눠서 전송
        List<String> responses = new ArrayList<>();
        for (int i = 0; i < messages.size(); i += 100) {
            List<Map<String, Object>> chunk = messages.subList(i, Math.min(i + 100, messages.size()));

            String response = restClient.post()
                    .uri("/push/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(chunk)
                    .retrieve()
                    .body(String.class);
            responses.add(response);
        }

        return String.join("\n", responses);
    }
}