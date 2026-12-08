package com.talentbridge.model;

import jakarta.persistence.*;

@Entity
@Table(name = "resumes")
public class Resume {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String candidateName;

    @Column(columnDefinition = "TEXT", nullable = false)
    public String resumeText;
}
