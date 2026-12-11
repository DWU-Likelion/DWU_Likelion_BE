package com.dongduk.likelion.domain.project.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "project_awards")
@Getter
public class ProjectAward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long projectId;
    @Enumerated(EnumType.STRING)
    private AwardType awardType;

    private String awardName;

    protected ProjectAward() {
    }
}
