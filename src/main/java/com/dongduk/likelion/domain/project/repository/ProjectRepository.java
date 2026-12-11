package com.dongduk.likelion.domain.project.repository;

import com.dongduk.likelion.domain.project.entity.AwardType;
import com.dongduk.likelion.domain.project.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    String FILTERS = """
            where (:generation is null or g.number = :generation)
              and (:eventId is null or p.event.id = :eventId)
              and (:awarded is null or :awarded = case when exists (
                  select a.id from ProjectAward a where a.projectId = p.id and a.awardType in :prizeTypes
              ) then true else false end)
            """;

    @Query(value = "select p from Project p join fetch p.generation g join fetch p.event " + FILTERS
                    + " order by g.number desc, p.id desc",
            countQuery = "select count(p) from Project p join p.generation g " + FILTERS)
    Page<Project> findForDisplay(
            @Param("generation") Integer generation,
            @Param("eventId") Long eventId,
            @Param("awarded") Boolean awarded,
            @Param("prizeTypes") List<AwardType> prizeTypes,
            Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"generation", "event"})
    Optional<Project> findById(Long id);
}
