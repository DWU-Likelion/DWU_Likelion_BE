package com.dongduk.likelion.domain.project.service;

import com.dongduk.likelion.domain.project.dto.ProjectResponses;
import com.dongduk.likelion.domain.project.entity.AwardType;
import com.dongduk.likelion.domain.project.repository.ProjectAwardRepository;
import com.dongduk.likelion.domain.project.repository.ProjectImageRepository;
import com.dongduk.likelion.domain.project.repository.ProjectMemberRepository;
import com.dongduk.likelion.domain.project.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private ProjectAwardRepository awardRepository;
    @Mock
    private ProjectImageRepository imageRepository;
    @Mock
    private ProjectMemberRepository memberRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void skipsChildQueriesWhenThePageIsEmpty() {
        PageRequest pageable = PageRequest.of(0, 9);
        when(projectRepository.findForDisplay(null, null, false, AwardType.prizeTypes(), pageable))
                .thenReturn(Page.empty(pageable));

        ProjectResponses.Page result = projectService.findAll(0, 9, null, null, false);

        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isZero();
        verifyNoInteractions(awardRepository, imageRepository, memberRepository);
    }

    @Test
    void skipsChildQueriesWhenTheProjectIsMissing() {
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.findById(999L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode().value()).isEqualTo(404));
        verifyNoInteractions(awardRepository, imageRepository, memberRepository);
    }
}
