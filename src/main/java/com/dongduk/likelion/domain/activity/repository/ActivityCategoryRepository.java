package com.dongduk.likelion.domain.activity.repository;

import com.dongduk.likelion.domain.activity.entity.ActivityCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityCategoryRepository extends JpaRepository<ActivityCategory, Long> {

    List<ActivityCategory> findAllByOrderByDisplayOrderAscIdAsc();
}
