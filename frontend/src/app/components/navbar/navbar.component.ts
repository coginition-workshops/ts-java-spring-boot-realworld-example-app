import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <nav class="navbar">
      <div class="navbar-brand">
        <a routerLink="/dashboard">
          <span class="logo-icon">🚗</span>
          <span class="logo-text">Speed Tracker</span>
        </a>
      </div>
      <div class="navbar-menu" *ngIf="authService.isLoggedIn">
        <a routerLink="/dashboard" routerLinkActive="active">Dashboard</a>
        <a routerLink="/history" routerLinkActive="active">History</a>
      </div>
      <div class="navbar-user" *ngIf="authService.isLoggedIn">
        <span class="user-name">{{ authService.currentUser?.fullName || authService.currentUser?.username }}</span>
        <button class="logout-btn" (click)="logout()">Logout</button>
      </div>
    </nav>
  `,
  styles: [`
    .navbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 1rem 2rem;
      background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
    }

    .navbar-brand a {
      display: flex;
      align-items: center;
      text-decoration: none;
      color: #fff;
    }

    .logo-icon {
      font-size: 1.8rem;
      margin-right: 0.5rem;
    }

    .logo-text {
      font-size: 1.4rem;
      font-weight: 700;
      background: linear-gradient(90deg, #00d4ff, #00ff88);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }

    .navbar-menu {
      display: flex;
      gap: 2rem;
    }

    .navbar-menu a {
      color: #a0a0a0;
      text-decoration: none;
      font-weight: 500;
      transition: color 0.3s;
      padding: 0.5rem 1rem;
      border-radius: 8px;
    }

    .navbar-menu a:hover,
    .navbar-menu a.active {
      color: #00d4ff;
      background: rgba(0, 212, 255, 0.1);
    }

    .navbar-user {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .user-name {
      color: #fff;
      font-weight: 500;
    }

    .logout-btn {
      padding: 0.5rem 1rem;
      background: transparent;
      border: 1px solid #ff4757;
      color: #ff4757;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;
    }

    .logout-btn:hover {
      background: #ff4757;
      color: #fff;
    }
  `]
})
export class NavbarComponent {
  constructor(public authService: AuthService, private router: Router) {}

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
