package com.talentbridge.model;

import jakarta.persistence.*;

@Entity
@Table(name = "match_analyses")
public class MatchAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    public Resume resume;

    @ManyToOne(optional = false)
    public JobDescription job;

    public double score;

    @Column(columnDefinition = "TEXT")
    public String matchedSkills;

    @Column(columnDefinition = "TEXT")
    public String missingSkills;

    @Column(columnDefinition = "TEXT")
    public String explanation;
}
