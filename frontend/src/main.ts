import { Component, signal } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [FormsModule],
  template: `
    <header>
      <div class="brand">Talent<span>Bridge</span></div>
      <div class="subtitle">Intelligent Resume Matching</div>
    </header>

    <main>
      <section class="hero">
        <div class="eyebrow">AI-POWERED RECRUITMENT</div>
        <h1>Find the right talent.<br>Bridge the skill gap.</h1>
        <p>Compare resumes with job descriptions using semantic matching and AI-powered insights.</p>
      </section>

      <div class="grid">
        <section class="panel">
          <h2>01. Candidate Resume</h2>
          <label>Candidate Name</label>
          <input [(ngModel)]="candidateName" placeholder="Enter candidate name">

          <label>Resume Content</label>
          <textarea #uploadText0 [(ngModel)]="resumeText"
            placeholder="Paste resume, experience and skills here...">
          </textarea><label class="upload-label">Upload PDF or TXT<input type="file" accept=".pdf,.txt" (change)="uploadDocument($event, uploadText0)"></label>
        </section>

        <section class="panel">
          <h2>02. Job Description</h2>
          <label>Job Title</label>
          <input [(ngModel)]="jobTitle" placeholder="Enter job title">

          <label>Job Requirements</label>
          <textarea #uploadText1 [(ngModel)]="jobText"
            placeholder="Paste job description here...">
          </textarea><label class="upload-label">Upload PDF or TXT<input type="file" accept=".pdf,.txt" (change)="uploadDocument($event, uploadText1)"></label>
        </section>
      </div>

      <div class="actions">
        <button class="secondary" (click)="loadSample()">Load Sample</button>
        <button (click)="analyze()" [disabled]="loading()">
          {{ loading() ? 'Analyzing...' : 'Analyze Compatibility' }}
        </button>
      </div>

      @if (error()) {
        <div class="error">{{ error() }}</div>
      }

      @if (result(); as r) {
        <section class="results">
          <div class="result-header">
            <div>
              <div class="eyebrow">ANALYSIS COMPLETE</div>
              <h2>Compatibility Report</h2>
              <p>{{ candidateName }} - {{ jobTitle }}</p>
            </div>
            <div class="score">{{ r.score }}%</div>
          </div>

          <div class="progress">
            <div [style.width.%]="r.score"></div>
          </div>

          <div class="grid">
            <div class="skill-box matched">
              <h3>Matched Skills</h3>
              @for (skill of skills(r.matchedSkills); track $index) {
                <span class="chip">{{ skill }}</span>
              }
            </div>

            <div class="skill-box missing">
              <h3>Missing Skills</h3>
              @for (skill of skills(r.missingSkills); track $index) {
                <span class="chip">{{ skill }}</span>
              }
            </div>
          </div>

          <div class="insight">
            <h3>AI-Powered Insights</h3>
            <p>{{ r.explanation }}</p>
          </div>
        </section>
      }

      <footer>
        Angular &middot; Spring Boot &middot; PostgreSQL
        &middot; LangChain4j &middot; RAG
      </footer>
    </main>
  `
})
class App {

  async uploadDocument(event: Event, target: HTMLTextAreaElement) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    if (file.size > 5 * 1024 * 1024) {
      alert('Please select a file under 5 MB.');
      input.value = '';
      return;
    }

    const data = new FormData();
    data.append('file', file);

    try {
      const response = await fetch('/api/extract', {
        method: 'POST',
        body: data
      });

      if (!response.ok) {
        throw new Error('Unable to extract text. Use a readable PDF or TXT file.');
      }

      const result = await response.json();
      target.value = result.text;
      target.dispatchEvent(new Event('input', { bubbles: true }));
    } catch (error) {
      alert(error instanceof Error ? error.message : 'Upload failed.');
    } finally {
      input.value = '';
    }
  }

  candidateName = '';
  resumeText = '';
  jobTitle = '';
  jobText = '';

  loading = signal(false);
  error = signal('');
  result = signal<any>(null);

  loadSample() {
    this.candidateName = 'Sample Candidate';
    this.resumeText = 'Java, SQL, Angular, Spring Boot, Git';
    this.jobTitle = 'Software Developer';
    this.jobText = 'Java, SQL, Angular, Spring Boot, Docker, Kubernetes';
    this.result.set(null);
    this.error.set('');
  }

  skills(value: string): string[] {
    return value ? value.split(',').map(s => s.trim()).filter(Boolean) : [];
  }

  async post(path: string, body?: any) {
    const response = await fetch('/api' + path, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: body === undefined ? undefined : JSON.stringify(body)
    });

    if (!response.ok) {
      throw new Error('Request failed: ' + response.status);
    }

    return response.json();
  }

  async analyze() {
    if (!this.candidateName.trim() || !this.resumeText.trim()
        || !this.jobTitle.trim() || !this.jobText.trim()) {
      this.error.set('Please complete all four fields.');
      return;
    }

    this.loading.set(true);
    this.error.set('');
    this.result.set(null);

    try {
      const resume = await this.post('/resumes', {
        candidateName: this.candidateName,
        resumeText: this.resumeText
      });

      const job = await this.post('/jobs', {
        jobTitle: this.jobTitle,
        description: this.jobText
      });

      const analysis = await this.post(
        '/match/' + resume.id + '/' + job.id
      );

      this.result.set(analysis);

    } catch (e: any) {
      this.error.set(e.message || 'Unable to connect to backend.');
    } finally {
      this.loading.set(false);
    }
  }
}

bootstrapApplication(App).catch(console.error);

