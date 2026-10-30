package com.example.service.domain.calendarEvent;

import com.example.service.domain.calendarEvent.dto.CalendarEventResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CalendarEventServiceImpl implements CalendarEventService {

    private final CalendarEventRepository calendarEventRepository;

    @Override
    public void createCalendarEvent() {

    }

    @Override
    public void updateCalendarEvent() {

    }

    @Override
    public void deleteCalendarEvent() {

    }

    @Override
    public List<CalendarEventResponseDTO> getCalendarEventList() {
        return List.of();
    }

    @Override
    public CalendarEventResponseDTO getCalendarEventDetail() {
        return null;
    }
}
