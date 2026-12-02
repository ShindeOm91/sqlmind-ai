
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AiService {

  private apiUrl = '/api/v1/ai';

  constructor(private http: HttpClient) {}

  generateSQL(prompt: string): Observable<any> {

    const token = localStorage.getItem('accessToken');

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.post(
      `${this.apiUrl}/generate-sql`,
      { prompt },
      { headers }
    );
  }
}
