package com.talentbridge.model;

import jakarta.persistence.*;

@Entity
@Table(name = "job_descriptions")
public class JobDescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String jobTitle;

    @Column(columnDefinition = "TEXT", nullable = false)
    public String description;
}
