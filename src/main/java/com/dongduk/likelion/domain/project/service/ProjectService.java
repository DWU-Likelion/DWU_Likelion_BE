package com.dongduk.likelion.domain.project.service;

import com.dongduk.likelion.domain.project.dto.ProjectResponses;
import com.dongduk.likelion.domain.project.entity.AwardType;
import com.dongduk.likelion.domain.project.entity.ImageType;
import com.dongduk.likelion.domain.project.entity.Project;
import com.dongduk.likelion.domain.project.entity.ProjectAward;
import com.dongduk.likelion.domain.project.entity.ProjectImage;
import com.dongduk.likelion.domain.project.entity.ProjectMember;
import com.dongduk.likelion.domain.project.repository.ProjectAwardRepository;
import com.dongduk.likelion.domain.project.repository.ProjectImageRepository;
import com.dongduk.likelion.domain.project.repository.ProjectMemberRepository;
import com.dongduk.likelion.domain.project.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectAwardRepository awardRepository;
    private final ProjectImageRepository imageRepository;
    private final ProjectMemberRepository memberRepository;

    public ProjectResponses.Page findAll(int page, int size, Integer generation, Long eventId, Boolean awarded) {
        Page<Project> projects = projectRepository.findForDisplay(
                generation, eventId, awarded, AwardType.prizeTypes(), PageRequest.of(page, size));
        List<ProjectResponses.Summary> content = List.of();

        if (projects.hasContent()) {
            List<Long> projectIds = projects.getContent().stream().map(Project::getId).toList();
            Map<Long, List<ProjectAward>> awards = awardRepository.findByProjectIdInOrderByProjectIdAscIdAsc(projectIds)
                    .stream().collect(groupingBy(ProjectAward::getProjectId));
            Map<Long, List<String>> slides = imageRepository
                    .findByProjectIdInAndImageTypeOrderByProjectIdAscDisplayOrderAscIdAsc(projectIds, ImageType.PPT)
                    .stream().collect(groupingBy(ProjectImage::getProjectId, mapping(ProjectImage::getImageUrl, toList())));
            content = projects.stream()
                    .map(project -> summarize(project, awards.getOrDefault(project.getId(), List.of()),
                            slides.getOrDefault(project.getId(), List.of())))
                    .toList();
        }

        return new ProjectResponses.Page(content, projects.getNumber(), projects.getSize(),
                projects.getTotalElements(), projects.getTotalPages(), projects.isFirst(), projects.isLast());
    }

    public ProjectResponses.Detail findById(long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<ProjectAward> awards = awardRepository.findByProjectIdInOrderByProjectIdAscIdAsc(List.of(id));
        ProjectResponses.Summary summary = summarize(project, awards, imageUrls(id, ImageType.PPT));
        List<String> members = memberRepository.findByProjectIdOrderByDisplayOrderAscIdAsc(id)
                .stream().map(ProjectMember::getName).toList();

        return new ProjectResponses.Detail(summary.id(), summary.teamName(), summary.serviceName(),
                summary.generation(), summary.eventName(), summary.summary(), project.getDescription(), members,
                summary.awarded(), summary.awards(), summary.thumbnailUrl(), summary.pptImages(),
                summary.totalSlides(), project.getPresentationFileUrl(), project.getPresentationFileType(),
                imageUrls(id, ImageType.PROJECT_PHOTO));
    }

    private List<String> imageUrls(long projectId, ImageType imageType) {
        return imageRepository
                .findByProjectIdInAndImageTypeOrderByProjectIdAscDisplayOrderAscIdAsc(List.of(projectId), imageType)
                .stream().map(ProjectImage::getImageUrl).toList();
    }

    private ProjectResponses.Summary summarize(Project project, List<ProjectAward> awards, List<String> slides) {
        boolean awarded = awards.stream().anyMatch(award -> award.getAwardType().isPrize());
        List<ProjectResponses.Award> awardResponses = awards.stream()
                .map(award -> new ProjectResponses.Award(award.getAwardType(), award.getAwardName()))
                .toList();
        String thumbnail = slides.isEmpty() ? null : slides.getFirst();

        return new ProjectResponses.Summary(project.getId(), project.getTeamName(), project.getServiceName(),
                project.getGeneration().getNumber(), project.getEvent().getName(), project.getSummary(),
                awarded, awardResponses, thumbnail, slides, slides.size());
    }
}
