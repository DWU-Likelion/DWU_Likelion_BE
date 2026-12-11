package com.dongduk.likelion.domain.executive.service;

import com.dongduk.likelion.domain.executive.dto.ExecutiveResponse;
import com.dongduk.likelion.domain.executive.repository.ExecutiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExecutiveService {

    private final ExecutiveRepository executiveRepository;

    public List<ExecutiveResponse> findAll(Integer generation) {
        return executiveRepository.findForDisplay(generation).stream()
                .map(ExecutiveResponse::from)
                .toList();
    }
}
