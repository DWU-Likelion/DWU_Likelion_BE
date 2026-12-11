package com.dongduk.likelion.domain.activity.repository;

import com.dongduk.likelion.domain.activity.entity.ActivityImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ActivityImageRepository extends JpaRepository<ActivityImage, Long> {

    List<ActivityImage> findByActivityIdInOrderByActivityIdAscDisplayOrderAscIdAsc(Collection<Long> activityIds);
}
