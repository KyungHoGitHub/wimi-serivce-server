package com.example.service.domain.expo;

import java.util.List;
import java.util.Map;

public interface ExpoService {
    String sendPush(
            String pushToken,
            String title,
            String body,
            Map<String,Object> data
    );

    // 인터페이스
    String sendPushBatch(List<String> pushTokens, String title, String body, Map<String, Object> data);
}
