package com.dongduk.likelion.domain.project.repository;

import com.dongduk.likelion.domain.project.entity.ImageType;
import com.dongduk.likelion.domain.project.entity.ProjectImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ProjectImageRepository extends JpaRepository<ProjectImage, Long> {

    List<ProjectImage> findByProjectIdInAndImageTypeOrderByProjectIdAscDisplayOrderAscIdAsc(
            Collection<Long> projectIds, ImageType imageType);
}
