package com.example.service.domain.daily;

import com.example.service.domain.daily.dto.DailyCreateRequestDTO;
import com.example.service.domain.daily.dto.DailyUpdateRequestDTO;

import java.util.List;

public interface DailyService {

    Daily createDaily(DailyCreateRequestDTO requestDTO,String userId);

    Daily updateDaily(Long dailyId, String userId, DailyUpdateRequestDTO requestDTO);

    void deleteDaily(Long dailyId,String userId);
}
