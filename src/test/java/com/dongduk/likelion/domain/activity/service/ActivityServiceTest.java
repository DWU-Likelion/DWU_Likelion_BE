package com.dongduk.likelion.domain.activity.service;

import com.dongduk.likelion.domain.activity.repository.ActivityCategoryRepository;
import com.dongduk.likelion.domain.activity.repository.ActivityImageRepository;
import com.dongduk.likelion.domain.activity.repository.ActivityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    @Mock
    private ActivityCategoryRepository categoryRepository;
    @Mock
    private ActivityImageRepository imageRepository;
    @Mock
    private ActivityRepository activityRepository;

    @InjectMocks
    private ActivityService activityService;

    @Test
    void skipsImageLookupWhenNoActivitiesMatch() {
        when(activityRepository.findForDisplay("MT", null)).thenReturn(List.of());

        assertThat(activityService.findAll("MT", null)).isEmpty();
        verifyNoInteractions(imageRepository);
    }

    @Test
    void skipsImageLookupWhenTheActivityDoesNotExist() {
        when(activityRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> activityService.findById(999))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode().value()).isEqualTo(404));
        verifyNoInteractions(imageRepository);
    }
}
