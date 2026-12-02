
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AiService } from '../../services/ai.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {

  userName = localStorage.getItem('userName') || 'Developer';

  prompt = '';
  generatedSQL = '';
  errorMessage = '';
  isLoading = false;

  queryHistory: any[] = [];
  historyError = '';

  constructor(
    private router: Router,
    private aiService: AiService
  ) {}

  ngOnInit() {
    this.loadQueryHistory();
  }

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
          return;
        }

        this.loadQueryHistory();
      },
      error: (error) => {
        this.isLoading = false;
        this.errorMessage =
          error.error?.message || 'Failed to generate SQL.';
      }
    });
  }

  loadQueryHistory() {
    this.historyError = '';

    this.aiService.getQueryHistory().subscribe({
      next: (response) => {
        this.queryHistory = Array.isArray(response)
          ? response
          : response.data || [];
      },
      error: (error) => {
        console.error('Query history error:', error);
        this.historyError = 'Unable to load query history.';
      }
    });
  }

  selectHistory(item: any) {
    this.prompt = item.prompt;
    this.generatedSQL = item.generatedSql;
  }

  copySQL() {
    navigator.clipboard.writeText(this.generatedSQL);
  }

  logout() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('userName');
    localStorage.removeItem('userEmail');
    this.router.navigate(['/login']);
  }
}
