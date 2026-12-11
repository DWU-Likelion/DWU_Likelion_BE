package com.dongduk.likelion.domain.generation.service;

import com.dongduk.likelion.domain.generation.dto.GenerationResponse;
import com.dongduk.likelion.domain.generation.repository.GenerationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GenerationService {

    private final GenerationRepository generationRepository;

    public List<GenerationResponse> findAll() {
        return generationRepository.findAllByOrderByNumberDesc().stream()
                .map(GenerationResponse::from)
                .toList();
    }
}
