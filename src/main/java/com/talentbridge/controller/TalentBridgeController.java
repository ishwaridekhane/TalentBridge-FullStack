package com.talentbridge.controller;

import com.talentbridge.model.*;
import com.talentbridge.repository.*;
import com.talentbridge.service.MatchService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class TalentBridgeController {

    private final ResumeRepository resumes;
    private final JobDescriptionRepository jobs;
    private final MatchAnalysisRepository analyses;
    private final MatchService service;

    public TalentBridgeController(
            ResumeRepository resumes,
            JobDescriptionRepository jobs,
            MatchAnalysisRepository analyses,
            MatchService service) {
        this.resumes = resumes;
        this.jobs = jobs;
        this.analyses = analyses;
        this.service = service;
    }

    @PostMapping("/resumes")
    public Resume addResume(@RequestBody Resume resume) {
        if (resume.candidateName == null ||
            resume.candidateName.isBlank() ||
            resume.resumeText == null ||
            resume.resumeText.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Resume details required");
        }
        resume.id = null;
        return resumes.save(resume);
    }

    @GetMapping("/resumes")
    public List<Resume> getResumes() {
        return resumes.findAll();
    }

    @PostMapping("/jobs")
    public JobDescription addJob(@RequestBody JobDescription job) {
        if (job.jobTitle == null ||
            job.jobTitle.isBlank() ||
            job.description == null ||
            job.description.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Job details required");
        }
        job.id = null;
        return jobs.save(job);
    }

    @GetMapping("/jobs")
    public List<JobDescription> getJobs() {
        return jobs.findAll();
    }

    @PostMapping("/match/{resumeId}/{jobId}")
    public MatchAnalysis match(
            @PathVariable Long resumeId,
            @PathVariable Long jobId) {
        return service.analyze(resumeId, jobId);
    }

    @GetMapping("/analyses")
    public List<MatchAnalysis> getAnalyses() {
        return analyses.findAll();
    }
}
