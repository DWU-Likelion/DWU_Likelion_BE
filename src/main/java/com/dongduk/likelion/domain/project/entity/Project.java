package com.dongduk.likelion.domain.project.entity;

import com.dongduk.likelion.domain.event.entity.Event;
import com.dongduk.likelion.domain.generation.entity.Generation;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.Instant;

@Entity
@Table(name = "projects")
@Getter
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "generation_id", nullable = false)
    private Generation generation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    private String teamName;
    private String serviceName;
    private String summary;
    private String description;
    private String presentationFileUrl;

    @Enumerated(EnumType.STRING)
    private PresentationFileType presentationFileType;

    private Instant createdAt;
    private Instant updatedAt;

    protected Project() {
    }
}
