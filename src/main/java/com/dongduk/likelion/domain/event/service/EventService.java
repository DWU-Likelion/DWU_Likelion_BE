package com.dongduk.likelion.domain.event.service;

import com.dongduk.likelion.domain.event.dto.EventResponse;
import com.dongduk.likelion.domain.event.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {

    private final EventRepository eventRepository;

    public List<EventResponse> findAll() {
        return eventRepository.findForDisplay().stream().map(EventResponse::from).toList();
    }
}
