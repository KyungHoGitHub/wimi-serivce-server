package com.example.service.common.exception;

/** 다이어리가 없거나 요청한 사용자의 다이어리가 아닐 때 (존재 여부 노출 방지를 위해 둘 다 404) */
public class DiaryNotFoundException extends RuntimeException {
    public DiaryNotFoundException(Long diaryId) {
        super("not found diaryId: " + diaryId);
    }
}
