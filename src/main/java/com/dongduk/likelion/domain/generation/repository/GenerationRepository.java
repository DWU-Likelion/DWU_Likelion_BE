package com.dongduk.likelion.domain.generation.repository;

import com.dongduk.likelion.domain.generation.entity.Generation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GenerationRepository extends JpaRepository<Generation, Long> {

    List<Generation> findAllByOrderByNumberDesc();
}
