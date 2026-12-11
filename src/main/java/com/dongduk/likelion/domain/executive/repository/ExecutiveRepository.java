package com.dongduk.likelion.domain.executive.repository;

import com.dongduk.likelion.domain.executive.entity.Executive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExecutiveRepository extends JpaRepository<Executive, Long> {

    @Query("""
            select e from Executive e join fetch e.generation g
            where :generation is null or g.number = :generation
            order by g.number desc, e.displayOrder asc, e.id asc
            """)
    List<Executive> findForDisplay(@Param("generation") Integer generation);
}
