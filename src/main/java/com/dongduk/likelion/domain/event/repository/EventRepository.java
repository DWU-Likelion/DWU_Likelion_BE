package com.dongduk.likelion.domain.event.repository;

import com.dongduk.likelion.domain.event.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("select e from Event e order by e.heldAt desc nulls last, e.id desc")
    List<Event> findForDisplay();
}
