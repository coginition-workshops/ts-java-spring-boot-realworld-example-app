import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NavbarComponent } from '../navbar/navbar.component';
import { AuthService } from '../../services/auth.service';
import { ApiService } from '../../services/api.service';
import { DrivingSession, SpeedRecord } from '../../models/session.model';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartType } from 'chart.js';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, NavbarComponent, BaseChartDirective],
  template: `
    <app-navbar></app-navbar>
    <div class="dashboard-container">
      <div class="dashboard-header">
        <h1>Welcome, {{ authService.currentUser?.fullName || authService.currentUser?.username }}!</h1>
        <p>Track your driving speed in real-time</p>
      </div>

      <div class="speed-display-section">
        <div class="speedometer">
          <div class="speed-value">{{ currentSpeed | number:'1.1-1' }}</div>
          <div class="speed-unit">km/h</div>
          <div class="speed-label">Current Speed</div>
        </div>
        
        <div class="session-controls">
          <button 
            *ngIf="!activeSession" 
            class="start-btn" 
            (click)="startSession()"
            [disabled]="isLoading"
          >
            {{ isLoading ? 'Starting...' : 'Start Driving Session' }}
          </button>
          <button 
            *ngIf="activeSession" 
            class="stop-btn" 
            (click)="endSession()"
            [disabled]="isLoading"
          >
            {{ isLoading ? 'Stopping...' : 'End Session' }}
          </button>
        </div>
      </div>

      <div class="stats-grid" *ngIf="activeSession">
        <div class="stat-card">
          <div class="stat-icon">⏱️</div>
          <div class="stat-value">{{ getSessionDuration() }}</div>
          <div class="stat-label">Duration</div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">📊</div>
          <div class="stat-value">{{ averageSpeed | number:'1.1-1' }}</div>
          <div class="stat-label">Avg Speed (km/h)</div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">🚀</div>
          <div class="stat-value">{{ maxSpeed | number:'1.1-1' }}</div>
          <div class="stat-label">Max Speed (km/h)</div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">📍</div>
          <div class="stat-value">{{ speedRecords.length }}</div>
          <div class="stat-label">Data Points</div>
        </div>
      </div>

      <div class="chart-section" *ngIf="activeSession && speedRecords.length > 0">
        <h2>Speed Over Time</h2>
        <div class="chart-container">
          <canvas baseChart
            [data]="lineChartData"
            [options]="lineChartOptions"
            [type]="lineChartType">
          </canvas>
        </div>
      </div>

      <div class="simulation-section" *ngIf="activeSession">
        <h3>Speed Simulation</h3>
        <p>Use the slider to simulate speed changes</p>
        <input 
          type="range" 
          min="0" 
          max="200" 
          [value]="currentSpeed"
          (input)="onSpeedChange($event)"
          class="speed-slider"
        />
        <div class="slider-labels">
          <span>0</span>
          <span>50</span>
          <span>100</span>
          <span>150</span>
          <span>200</span>
        </div>
      </div>

      <div class="no-session" *ngIf="!activeSession">
        <div class="no-session-icon">🚗</div>
        <h2>No Active Session</h2>
        <p>Start a driving session to begin tracking your speed</p>
      </div>
    </div>
  `,
  styles: [`
    .dashboard-container {
      min-height: calc(100vh - 70px);
      background: linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%);
      padding: 2rem;
    }

    .dashboard-header {
      text-align: center;
      margin-bottom: 2rem;
    }

    .dashboard-header h1 {
      color: #fff;
      font-size: 2rem;
      margin-bottom: 0.5rem;
    }

    .dashboard-header p {
      color: #a0a0a0;
    }

    .speed-display-section {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 2rem;
      margin-bottom: 3rem;
    }

    .speedometer {
      width: 250px;
      height: 250px;
      border-radius: 50%;
      background: linear-gradient(145deg, #1a1a2e, #0f0f23);
      box-shadow: 
        20px 20px 60px #0a0a15,
        -20px -20px 60px #242440,
        inset 0 0 50px rgba(0, 212, 255, 0.1);
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      border: 3px solid rgba(0, 212, 255, 0.3);
    }

    .speed-value {
      font-size: 4rem;
      font-weight: 700;
      background: linear-gradient(90deg, #00d4ff, #00ff88);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }

    .speed-unit {
      color: #a0a0a0;
      font-size: 1.2rem;
      margin-top: -0.5rem;
    }

    .speed-label {
      color: #666;
      font-size: 0.9rem;
      margin-top: 0.5rem;
    }

    .session-controls {
      display: flex;
      gap: 1rem;
    }

    .start-btn, .stop-btn {
      padding: 1rem 2.5rem;
      font-size: 1.1rem;
      font-weight: 600;
      border: none;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s;
    }

    .start-btn {
      background: linear-gradient(135deg, #00d4ff 0%, #00ff88 100%);
      color: #0f0f23;
    }

    .start-btn:hover:not(:disabled) {
      transform: translateY(-3px);
      box-shadow: 0 15px 40px rgba(0, 212, 255, 0.4);
    }

    .stop-btn {
      background: linear-gradient(135deg, #ff4757 0%, #ff6b81 100%);
      color: #fff;
    }

    .stop-btn:hover:not(:disabled) {
      transform: translateY(-3px);
      box-shadow: 0 15px 40px rgba(255, 71, 87, 0.4);
    }

    .start-btn:disabled, .stop-btn:disabled {
      opacity: 0.7;
      cursor: not-allowed;
    }

    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 1.5rem;
      margin-bottom: 2rem;
    }

    .stat-card {
      background: rgba(255, 255, 255, 0.05);
      backdrop-filter: blur(10px);
      border-radius: 16px;
      padding: 1.5rem;
      text-align: center;
      border: 1px solid rgba(255, 255, 255, 0.1);
      transition: transform 0.3s;
    }

    .stat-card:hover {
      transform: translateY(-5px);
    }

    .stat-icon {
      font-size: 2rem;
      margin-bottom: 0.5rem;
    }

    .stat-value {
      font-size: 2rem;
      font-weight: 700;
      color: #00d4ff;
    }

    .stat-label {
      color: #a0a0a0;
      font-size: 0.9rem;
      margin-top: 0.25rem;
    }

    .chart-section {
      background: rgba(255, 255, 255, 0.05);
      backdrop-filter: blur(10px);
      border-radius: 16px;
      padding: 1.5rem;
      margin-bottom: 2rem;
      border: 1px solid rgba(255, 255, 255, 0.1);
    }

    .chart-section h2 {
      color: #fff;
      margin-bottom: 1rem;
      font-size: 1.3rem;
    }

    .chart-container {
      height: 300px;
    }

    .simulation-section {
      background: rgba(255, 255, 255, 0.05);
      backdrop-filter: blur(10px);
      border-radius: 16px;
      padding: 1.5rem;
      text-align: center;
      border: 1px solid rgba(255, 255, 255, 0.1);
    }

    .simulation-section h3 {
      color: #fff;
      margin-bottom: 0.5rem;
    }

    .simulation-section p {
      color: #a0a0a0;
      margin-bottom: 1rem;
      font-size: 0.9rem;
    }

    .speed-slider {
      width: 100%;
      max-width: 500px;
      height: 8px;
      -webkit-appearance: none;
      background: linear-gradient(90deg, #00ff88, #00d4ff, #ff4757);
      border-radius: 4px;
      outline: none;
    }

    .speed-slider::-webkit-slider-thumb {
      -webkit-appearance: none;
      width: 24px;
      height: 24px;
      background: #fff;
      border-radius: 50%;
      cursor: pointer;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
    }

    .slider-labels {
      display: flex;
      justify-content: space-between;
      max-width: 500px;
      margin: 0.5rem auto 0;
      color: #666;
      font-size: 0.85rem;
    }

    .no-session {
      text-align: center;
      padding: 4rem 2rem;
    }

    .no-session-icon {
      font-size: 5rem;
      margin-bottom: 1rem;
    }

    .no-session h2 {
      color: #fff;
      margin-bottom: 0.5rem;
    }

    .no-session p {
      color: #a0a0a0;
    }
  `]
})
export class DashboardComponent implements OnInit, OnDestroy {
  activeSession: DrivingSession | null = null;
  speedRecords: SpeedRecord[] = [];
  currentSpeed = 0;
  averageSpeed = 0;
  maxSpeed = 0;
  isLoading = false;
  private sessionStartTime: Date | null = null;
  private speedInterval: any;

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
        pointRadius: 4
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
        min: 0,
        max: 200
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
    public authService: AuthService,
    private apiService: ApiService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.checkActiveSession();
  }

  ngOnDestroy(): void {
    if (this.speedInterval) {
      clearInterval(this.speedInterval);
    }
  }

  checkActiveSession(): void {
    const userId = this.authService.currentUser?.id;
    if (userId) {
      this.apiService.getActiveSession(userId).subscribe({
        next: (session) => {
          console.log('Active session check result:', session);
          if (session && session.id) {
            this.activeSession = session;
            this.sessionStartTime = new Date(session.startTime);
            this.loadSessionRecords(session.id);
            this.cdr.detectChanges();
          }
        },
        error: (err) => {
          console.error('Error checking active session:', err);
        }
      });
    }
  }

  loadSessionRecords(sessionId: number): void {
    this.apiService.getSessionRecords(sessionId).subscribe({
      next: (records) => {
        this.speedRecords = records.reverse();
        this.updateChartData();
        this.calculateStats();
      }
    });
  }

  startSession(): void {
    const userId = this.authService.currentUser?.id;
    if (!userId) return;

    this.isLoading = true;
    this.apiService.startSession(userId).subscribe({
      next: (session) => {
        this.activeSession = session;
        this.sessionStartTime = new Date(session.startTime);
        this.speedRecords = [];
        this.currentSpeed = 0;
        this.averageSpeed = 0;
        this.maxSpeed = 0;
        this.isLoading = false;
        this.updateChartData();
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Failed to start session', err);
        this.isLoading = false;
        this.checkActiveSession();
        this.cdr.detectChanges();
      }
    });
  }

  endSession(): void {
    if (!this.activeSession) return;

    this.isLoading = true;
    this.apiService.endSession(this.activeSession.id).subscribe({
      next: () => {
        this.activeSession = null;
        this.sessionStartTime = null;
        this.currentSpeed = 0;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Failed to end session', err);
        this.isLoading = false;
      }
    });
  }

  onSpeedChange(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.currentSpeed = parseFloat(target.value);
    this.recordSpeed();
  }

  recordSpeed(): void {
    if (!this.activeSession) return;

    this.apiService.recordSpeed({
      sessionId: this.activeSession.id,
      speed: this.currentSpeed,
      latitude: 0,
      longitude: 0
    }).subscribe({
      next: (record) => {
        this.speedRecords.push(record);
        this.updateChartData();
        this.calculateStats();
      }
    });
  }

  updateChartData(): void {
    const labels = this.speedRecords.map((_, i) => `${i + 1}`);
    const data = this.speedRecords.map(r => r.speed);

    this.lineChartData = {
      ...this.lineChartData,
      labels: labels,
      datasets: [{
        ...this.lineChartData.datasets[0],
        data: data
      }]
    };
  }

  calculateStats(): void {
    if (this.speedRecords.length === 0) {
      this.averageSpeed = 0;
      this.maxSpeed = 0;
      return;
    }

    const speeds = this.speedRecords.map(r => r.speed);
    this.averageSpeed = speeds.reduce((a, b) => a + b, 0) / speeds.length;
    this.maxSpeed = Math.max(...speeds);
  }

  getSessionDuration(): string {
    if (!this.sessionStartTime) return '00:00:00';

    const now = new Date();
    const diff = now.getTime() - this.sessionStartTime.getTime();
    const hours = Math.floor(diff / 3600000);
    const minutes = Math.floor((diff % 3600000) / 60000);
    const seconds = Math.floor((diff % 60000) / 1000);

    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
  }
}
