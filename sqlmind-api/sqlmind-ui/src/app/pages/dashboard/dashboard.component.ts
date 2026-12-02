
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AiService } from '../../services/ai.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css',
})
export class DashboardComponent {
  userName = localStorage.getItem('userName') || 'Developer';

  prompt = '';
  generatedSQL = '';
  errorMessage = '';
  isLoading = false;

  constructor(
    private router: Router,
    private aiService: AiService,
  ) {}

  generateSQL() {
    if (!this.prompt.trim() || this.isLoading) {
      return;
    }

    this.isLoading = true;
    this.generatedSQL = '';
    this.errorMessage = '';

    this.aiService.generateSQL(this.prompt).subscribe({
      next: (response) => {
        this.isLoading = false;
        this.generatedSQL = response.data?.sql || response.sql || '';

        if (!this.generatedSQL) {
          this.errorMessage = 'No SQL query returned by AI.';
        }
      },
      error: (error) => {
        this.isLoading = false;
        this.errorMessage =
          error.error?.message || 'Failed to generate SQL. Please try again.';
      },
    });
  }

  logout() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('userName');
    localStorage.removeItem('userEmail');
    this.router.navigate(['/login']);
  }
  copySQL() {
    navigator.clipboard.writeText(this.generatedSQL);
  }
}