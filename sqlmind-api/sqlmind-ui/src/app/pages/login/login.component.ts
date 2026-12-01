
import { Component } from '@angular/core';
import { RouterLink, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [RouterLink,CommonModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  errorMessage = '';
  isLoading = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  login(email: string, password: string) {
    this.errorMessage = '';

    this.isLoading = true;

    this.authService.login({
      email,
      password
    }).subscribe({
      next: (response) => {
        
        this.isLoading = false;

         const user = response.data;

        localStorage.setItem('accessToken', user.accessToken);
        localStorage.setItem('userName', user.fullName);
        localStorage.setItem('userEmail', user.email);

        this.router.navigate(['/dashboard']);
      },
      error: (error) => {
        this.isLoading = false;
        this.errorMessage =
          error.error?.message || 'Invalid email or password.';
      }
    });
  }
}
