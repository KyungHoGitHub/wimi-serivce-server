package com.example.service.domain.daily.domain.evnet;

public record DailyCommentCreatedEvent(Long dailyId,
                                       Long groupId,
                                       Long commentId,
                                       String userId) {
}