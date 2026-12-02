
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AiService {

  private apiUrl = '/api/v1/ai';
  private queryUrl = '/api/v1/queries';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('accessToken');

    return new HttpHeaders({
      Authorization: `Bearer ${token}`
    });
  }

  generateSQL(prompt: string): Observable<any> {
    return this.http.post(
      `${this.apiUrl}/generate-sql`,
      { prompt },
      { headers: this.getHeaders() }
    );
  }

  getQueryHistory(): Observable<any> {
    return this.http.get(
      `${this.queryUrl}/history`,
      { headers: this.getHeaders() }
    );
  }
}
