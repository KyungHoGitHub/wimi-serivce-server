package com.example.service.domain.daily.domain.evnet;

public record DailyCreatedEvent(
        Long dailyId,
        Long groupId,
        String authorId
) {
}
