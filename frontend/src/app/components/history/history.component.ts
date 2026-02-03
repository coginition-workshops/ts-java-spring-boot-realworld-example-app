import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NavbarComponent } from '../navbar/navbar.component';
import { AuthService } from '../../services/auth.service';
import { ApiService } from '../../services/api.service';
import { DrivingSession, SpeedRecord } from '../../models/session.model';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartType } from 'chart.js';

@Component({
  selector: 'app-history',
  standalone: true,
  imports: [CommonModule, NavbarComponent, BaseChartDirective],
  template: `
    <app-navbar></app-navbar>
    <div class="history-container">
      <div class="history-header">
        <h1>Driving History</h1>
        <p>View your past driving sessions and statistics</p>
      </div>

      <div class="sessions-list" *ngIf="sessions.length > 0">
        <div 
          class="session-card" 
          *ngFor="let session of sessions"
          [class.expanded]="selectedSession?.id === session.id"
          (click)="selectSession(session)"
        >
          <div class="session-header">
            <div class="session-date">
              <span class="date-icon">📅</span>
              {{ formatDate(session.startTime) }}
            </div>
            <div class="session-status" [class.active]="session.active">
              {{ session.active ? 'Active' : 'Completed' }}
            </div>
          </div>
          
          <div class="session-stats">
            <div class="stat">
              <span class="stat-value">{{ session.averageSpeed | number:'1.1-1' }}</span>
              <span class="stat-label">Avg km/h</span>
            </div>
            <div class="stat">
              <span class="stat-value">{{ session.maxSpeed | number:'1.1-1' }}</span>
              <span class="stat-label">Max km/h</span>
            </div>
            <div class="stat">
              <span class="stat-value">{{ getDuration(session) }}</span>
              <span class="stat-label">Duration</span>
            </div>
          </div>

          <div class="session-details" *ngIf="selectedSession?.id === session.id && sessionRecords.length > 0">
            <h3>Speed Chart</h3>
            <div class="chart-container">
              <canvas baseChart
                [data]="lineChartData"
                [options]="lineChartOptions"
                [type]="lineChartType">
              </canvas>
            </div>
          </div>
        </div>
      </div>

      <div class="no-sessions" *ngIf="sessions.length === 0 && !isLoading">
        <div class="no-sessions-icon">📊</div>
        <h2>No Driving History</h2>
        <p>Complete a driving session to see your history here</p>
      </div>

      <div class="loading" *ngIf="isLoading">
        <p>Loading sessions...</p>
      </div>
    </div>
  `,
  styles: [`
    .history-container {
      min-height: calc(100vh - 70px);
      background: linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%);
      padding: 2rem;
    }

    .history-header {
      text-align: center;
      margin-bottom: 2rem;
    }

    .history-header h1 {
      color: #fff;
      font-size: 2rem;
      margin-bottom: 0.5rem;
    }

    .history-header p {
      color: #a0a0a0;
    }

    .sessions-list {
      max-width: 800px;
      margin: 0 auto;
      display: flex;
      flex-direction: column;
      gap: 1rem;
    }

    .session-card {
      background: rgba(255, 255, 255, 0.05);
      backdrop-filter: blur(10px);
      border-radius: 16px;
      padding: 1.5rem;
      border: 1px solid rgba(255, 255, 255, 0.1);
      cursor: pointer;
      transition: all 0.3s;
    }

    .session-card:hover {
      transform: translateY(-3px);
      border-color: rgba(0, 212, 255, 0.3);
    }

    .session-card.expanded {
      border-color: #00d4ff;
    }

    .session-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 1rem;
    }

    .session-date {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      color: #fff;
      font-weight: 500;
    }

    .date-icon {
      font-size: 1.2rem;
    }

    .session-status {
      padding: 0.25rem 0.75rem;
      border-radius: 20px;
      font-size: 0.8rem;
      font-weight: 500;
      background: rgba(0, 255, 136, 0.2);
      color: #00ff88;
    }

    .session-status.active {
      background: rgba(0, 212, 255, 0.2);
      color: #00d4ff;
    }

    .session-stats {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 1rem;
    }

    .stat {
      text-align: center;
    }

    .stat-value {
      display: block;
      font-size: 1.5rem;
      font-weight: 700;
      color: #00d4ff;
    }

    .stat-label {
      display: block;
      font-size: 0.8rem;
      color: #a0a0a0;
      margin-top: 0.25rem;
    }

    .session-details {
      margin-top: 1.5rem;
      padding-top: 1.5rem;
      border-top: 1px solid rgba(255, 255, 255, 0.1);
    }

    .session-details h3 {
      color: #fff;
      margin-bottom: 1rem;
      font-size: 1.1rem;
    }

    .chart-container {
      height: 200px;
    }

    .no-sessions {
      text-align: center;
      padding: 4rem 2rem;
    }

    .no-sessions-icon {
      font-size: 5rem;
      margin-bottom: 1rem;
    }

    .no-sessions h2 {
      color: #fff;
      margin-bottom: 0.5rem;
    }

    .no-sessions p {
      color: #a0a0a0;
    }

    .loading {
      text-align: center;
      padding: 2rem;
      color: #a0a0a0;
    }
  `]
})
export class HistoryComponent implements OnInit {
  sessions: DrivingSession[] = [];
  selectedSession: DrivingSession | null = null;
  sessionRecords: SpeedRecord[] = [];
  isLoading = true;

  lineChartData: ChartConfiguration['data'] = {
    datasets: [
      {
        data: [],
        label: 'Speed (km/h)',
        fill: true,
        tension: 0.4,
        borderColor: '#00d4ff',
        backgroundColor: 'rgba(0, 212, 255, 0.1)',
        pointBackgroundColor: '#00d4ff',
        pointBorderColor: '#fff',
        pointRadius: 3
      }
    ],
    labels: []
  };

  lineChartOptions: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    scales: {
      x: {
        grid: { color: 'rgba(255, 255, 255, 0.1)' },
        ticks: { color: '#a0a0a0' }
      },
      y: {
        grid: { color: 'rgba(255, 255, 255, 0.1)' },
        ticks: { color: '#a0a0a0' },
        min: 0
      }
    },
    plugins: {
      legend: {
        labels: { color: '#fff' }
      }
    }
  };

  lineChartType: ChartType = 'line';

  constructor(
    private authService: AuthService,
    private apiService: ApiService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadSessions();
  }

  loadSessions(): void {
    const userId = this.authService.currentUser?.id;
    if (!userId) return;

    this.apiService.getUserSessions(userId).subscribe({
      next: (sessions) => {
        this.sessions = sessions;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  selectSession(session: DrivingSession): void {
    if (this.selectedSession?.id === session.id) {
      this.selectedSession = null;
      this.sessionRecords = [];
      return;
    }

    this.selectedSession = session;
    this.loadSessionRecords(session.id);
  }

  loadSessionRecords(sessionId: number): void {
    this.apiService.getSessionRecords(sessionId).subscribe({
      next: (records) => {
        this.sessionRecords = records.reverse();
        this.updateChartData();
      }
    });
  }

  updateChartData(): void {
    const labels = this.sessionRecords.map((_, i) => `${i + 1}`);
    const data = this.sessionRecords.map(r => r.speed);

    this.lineChartData = {
      ...this.lineChartData,
      labels: labels,
      datasets: [{
        ...this.lineChartData.datasets[0],
        data: data
      }]
    };
  }

  formatDate(dateStr: string): string {
    const date = new Date(dateStr);
    return date.toLocaleDateString('en-US', {
      weekday: 'short',
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  getDuration(session: DrivingSession): string {
    if (!session.endTime) return 'In Progress';

    const start = new Date(session.startTime);
    const end = new Date(session.endTime);
    const diff = end.getTime() - start.getTime();

    const hours = Math.floor(diff / 3600000);
    const minutes = Math.floor((diff % 3600000) / 60000);
    const seconds = Math.floor((diff % 60000) / 1000);

    if (hours > 0) {
      return `${hours}h ${minutes}m`;
    }
    return `${minutes}m ${seconds}s`;
  }
}
