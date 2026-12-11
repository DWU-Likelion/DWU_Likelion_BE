package com.dongduk.likelion.domain.project.repository;

import com.dongduk.likelion.domain.project.entity.ProjectAward;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ProjectAwardRepository extends JpaRepository<ProjectAward, Long> {

    List<ProjectAward> findByProjectIdInOrderByProjectIdAscIdAsc(Collection<Long> projectIds);
}
