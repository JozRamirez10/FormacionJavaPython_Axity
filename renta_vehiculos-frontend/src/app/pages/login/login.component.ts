import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { extractErrorMessage } from '../../core/models/error.model';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.component.html',
})
export class LoginComponent {
  private authService = inject(AuthService);
  private router = inject(Router);

  employeeNumber = '';
  password = '';
  loading = signal(false);
  errorMessage = signal('');

  onSubmit(): void {
    if (!this.employeeNumber.trim() || !this.password.trim()) {
      this.errorMessage.set('Ingresa tu número de empleado y contraseña.');
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    this.authService
      .login({ employeeNumber: this.employeeNumber.trim(), password: this.password })
      .subscribe({
        next: () => {
          this.loading.set(false);
          void this.router.navigate(['/rentals']);
        },
        error: (err) => {
          this.loading.set(false);
          this.errorMessage.set(extractErrorMessage(err));
        },
      });
  }
}
