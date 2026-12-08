package com.talentbridge.service;

import com.talentbridge.model.*;
import com.talentbridge.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class MatchService {

    private final RagService rag;
    private final SemanticService semantic;
    private final ResumeRepository resumes;
    private final JobDescriptionRepository jobs;
    private final MatchAnalysisRepository analyses;

    public MatchService(
            ResumeRepository resumes,
            JobDescriptionRepository jobs,
            MatchAnalysisRepository analyses, SemanticService semantic, RagService rag) {
        this.rag = rag;
        this.semantic = semantic;
        this.resumes = resumes;
        this.jobs = jobs;
        this.analyses = analyses;
    }

    private final List<String> skills = List.of(
        "Java", "Python", "SQL", "Angular",
        "Spring Boot", "JavaScript", "TypeScript",
        "Docker", "Kubernetes", "Git", "AWS",
        "React", "Machine Learning", "REST API",
        "LangChain", "RAG", "PostgreSQL", "MySQL"
    );

    private Set<String> extractSkills(String text) {
        Set<String> result = new LinkedHashSet<>();

        for (String skill : skills) {
            Pattern pattern = Pattern.compile(
                "(?<![a-zA-Z0-9])" +
                Pattern.quote(skill) +
                "(?![a-zA-Z0-9])",
                Pattern.CASE_INSENSITIVE
            );

            if (pattern.matcher(text).find()) {
                result.add(skill);
            }
        }

        return result;
    }

    public MatchAnalysis analyze(Long resumeId, Long jobId) {

        Resume resume = resumes.findById(resumeId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Resume not found"));

        JobDescription job = jobs.findById(jobId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Job not found"));

        Set<String> resumeSkills = extractSkills(resume.resumeText);
        Set<String> jobSkills = extractSkills(job.description);

        Set<String> matched = new LinkedHashSet<>(jobSkills);
        matched.retainAll(resumeSkills);

        Set<String> missing = new LinkedHashSet<>(jobSkills);
        missing.removeAll(resumeSkills);

        double score = jobSkills.isEmpty() ? 0 :
            100.0 * matched.size() / jobSkills.size();

        MatchAnalysis analysis = new MatchAnalysis();
        analysis.resume = resume;
        analysis.job = job;
        analysis.score = Math.round(score * 100.0) / 100.0;
        analysis.matchedSkills = String.join(", ", matched);
        analysis.missingSkills = String.join(", ", missing);
        analysis.explanation = jobSkills.isEmpty()
            ? "No supported skills detected in job description."
            : "Matched " + matched.size() + " out of " +
              jobSkills.size() + " detected job skills.";

        double semanticScore = semantic.semanticScore(
            resume.resumeText, job.description);

        String evidence = semantic.retrieveEvidence(
            resume.resumeText, job.description);

        analysis.score = Math.round(
            (0.6 * score + 0.4 * semanticScore) * 100.0
        ) / 100.0;

        analysis.explanation +=
            " Semantic similarity: " + semanticScore + "%." +
            " Relevant resume evidence: " + evidence;

        analysis.explanation += " AI explanation: " +
            rag.generate(
                job.description,
                evidence,
                analysis.matchedSkills,
                analysis.missingSkills
            );

        return analyses.save(analysis);
    }
}


