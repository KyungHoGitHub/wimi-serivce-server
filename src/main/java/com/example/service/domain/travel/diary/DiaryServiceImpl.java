package com.example.service.domain.travel.diary;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DiaryServiceImpl implements DiaryService{
    private final DiaryRepository diaryRepository;

    @Override
    public void createDiary(DiaryRequestDTO requestDTO, String userId) {

    }
}
