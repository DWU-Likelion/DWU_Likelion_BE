package com.dongduk.likelion.domain.project.dto;

import com.dongduk.likelion.domain.project.entity.AwardType;
import com.dongduk.likelion.domain.project.entity.PresentationFileType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public final class ProjectResponses {

    private ProjectResponses() {
    }

    public record Award(AwardType awardType, String awardName) {
    }

    public record Summary(
            long id,
            String teamName,
            String serviceName,
            int generation,
            String eventName,
            String summary,
            @Schema(description = "실제 수상 유형이 하나 이상 있는지 여부") boolean awarded,
            List<Award> awards,
            @Schema(nullable = true, description = "첫 번째 발표 자료 이미지 URL") String thumbnailUrl,
            @Schema(description = "페이지 순서로 정렬된 발표 자료 이미지 URL") List<String> pptImages,
            @Schema(description = "발표 자료 이미지 개수", example = "2") int totalSlides
    ) {
    }

    public record Detail(
            long id,
            String teamName,
            String serviceName,
            int generation,
            String eventName,
            String summary,
            @Schema(nullable = true) String description,
            List<String> members,
            @Schema(description = "실제 수상 유형이 하나 이상 있는지 여부") boolean awarded,
            List<Award> awards,
            @Schema(nullable = true, description = "첫 번째 발표 자료 이미지 URL") String thumbnailUrl,
            @Schema(description = "페이지 순서로 정렬된 발표 자료 이미지 URL") List<String> pptImages,
            @Schema(description = "발표 자료 이미지 개수", example = "2") int totalSlides,
            @Schema(nullable = true, description = "발표 원본 파일 URL") String presentationFileUrl,
            @Schema(nullable = true, description = "발표 원본 형식") PresentationFileType presentationFileType,
            List<String> projectPhotos
    ) {
    }

    public record Page(
            List<Summary> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last
    ) {
    }
}
