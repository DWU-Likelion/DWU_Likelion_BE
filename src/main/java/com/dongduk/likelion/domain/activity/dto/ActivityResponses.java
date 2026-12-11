package com.dongduk.likelion.domain.activity.dto;

import com.dongduk.likelion.domain.activity.entity.ActivityCategory;
import com.dongduk.likelion.domain.activity.entity.ActivityImage;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

public final class ActivityResponses {

    private ActivityResponses() {
    }

    public record Category(long id, String code, String name, int displayOrder) {
        public static Category from(ActivityCategory category) {
            return new Category(category.getId(), category.getCode(), category.getName(), category.getDisplayOrder());
        }
    }

    public record Image(long id, String imageUrl, @Schema(nullable = true) String altText, int displayOrder) {
        public static Image from(ActivityImage image) {
            return new Image(image.getId(), image.getImageUrl(), image.getAltText(), image.getDisplayOrder());
        }
    }

    public record ActivitySummary(
            long id,
            String categoryCode,
            String categoryName,
            @Schema(nullable = true, description = "기수 번호") Integer generation,
            String title,
            String description,
            @Schema(nullable = true) LocalDate activityDate,
            @Schema(nullable = true, minimum = "1", maximum = "12", example = "3") Short displayMonth,
            int displayOrder,
            @Schema(nullable = true, description = "첫 번째 이미지 URL") String thumbnailUrl,
            List<Image> images
    ) {
    }

    public record ActivityDetail(
            long id,
            Category category,
            @Schema(nullable = true, description = "기수 번호") Integer generation,
            String title,
            String description,
            @Schema(nullable = true) LocalDate activityDate,
            @Schema(nullable = true, minimum = "1", maximum = "12", example = "3") Short displayMonth,
            List<Image> images
    ) {
    }
}
