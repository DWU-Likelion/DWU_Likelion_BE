package com.dongduk.likelion.domain.activity.service;

import com.dongduk.likelion.domain.activity.dto.ActivityResponses;
import com.dongduk.likelion.domain.activity.entity.Activity;
import com.dongduk.likelion.domain.activity.entity.ActivityImage;
import com.dongduk.likelion.domain.activity.repository.ActivityCategoryRepository;
import com.dongduk.likelion.domain.activity.repository.ActivityImageRepository;
import com.dongduk.likelion.domain.activity.repository.ActivityRepository;
import com.dongduk.likelion.domain.generation.entity.Generation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ActivityService {

    private final ActivityCategoryRepository categoryRepository;
    private final ActivityRepository activityRepository;
    private final ActivityImageRepository imageRepository;

    public List<ActivityResponses.Category> findCategories() {
        return categoryRepository.findAllByOrderByDisplayOrderAscIdAsc().stream()
                .map(ActivityResponses.Category::from)
                .toList();
    }

    public List<ActivityResponses.ActivitySummary> findAll(String category, Integer generation) {
        List<Activity> activities = activityRepository.findForDisplay(category, generation);
        if (activities.isEmpty()) {
            return List.of();
        }

        List<Long> ids = activities.stream().map(Activity::getId).toList();
        Map<Long, List<ActivityResponses.Image>> images = imageRepository
                .findByActivityIdInOrderByActivityIdAscDisplayOrderAscIdAsc(ids).stream()
                .collect(groupingBy(ActivityImage::getActivityId, mapping(ActivityResponses.Image::from, toList())));

        return activities.stream()
                .map(activity -> summarize(activity, images.getOrDefault(activity.getId(), List.of())))
                .toList();
    }

    public ActivityResponses.ActivityDetail findById(long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<ActivityResponses.Image> images = imageRepository
                .findByActivityIdInOrderByActivityIdAscDisplayOrderAscIdAsc(List.of(id)).stream()
                .map(ActivityResponses.Image::from).toList();

        return new ActivityResponses.ActivityDetail(activity.getId(),
                ActivityResponses.Category.from(activity.getCategory()), generationNumber(activity),
                activity.getTitle(), activity.getDescription(), activity.getActivityDate(),
                activity.getDisplayMonth(), images);
    }

    private ActivityResponses.ActivitySummary summarize(Activity activity, List<ActivityResponses.Image> images) {
        return new ActivityResponses.ActivitySummary(activity.getId(),
                activity.getCategory().getCode(), activity.getCategory().getName(), generationNumber(activity),
                activity.getTitle(), activity.getDescription(), activity.getActivityDate(), activity.getDisplayMonth(),
                activity.getDisplayOrder(), images.isEmpty() ? null : images.getFirst().imageUrl(), images);
    }

    private Integer generationNumber(Activity activity) {
        Generation generation = activity.getGeneration();
        return generation == null ? null : generation.getNumber();
    }
}
