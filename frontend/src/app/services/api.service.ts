import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { map, catchError } from 'rxjs/operators';
import { User, LoginRequest, RegisterRequest } from '../models/user.model';
import { DrivingSession, SpeedRecord, SpeedRecordRequest } from '../models/session.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private baseUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  // Auth endpoints
  register(request: RegisterRequest): Observable<User> {
    return this.http.post<User>(`${this.baseUrl}/api/auth/register`, request);
  }

  login(request: LoginRequest): Observable<User> {
    return this.http.post<User>(`${this.baseUrl}/api/auth/login`, request);
  }

  // User endpoints
  getUser(id: number): Observable<User> {
    return this.http.get<User>(`${this.baseUrl}/api/users/${id}`);
  }

  getAllUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.baseUrl}/api/users`);
  }

  // Session endpoints
  startSession(userId: number): Observable<DrivingSession> {
    return this.http.post<DrivingSession>(`${this.baseUrl}/api/sessions/start/${userId}`, {});
  }

  endSession(sessionId: number): Observable<DrivingSession> {
    return this.http.post<DrivingSession>(`${this.baseUrl}/api/sessions/end/${sessionId}`, {});
  }

  getSession(sessionId: number): Observable<DrivingSession> {
    return this.http.get<DrivingSession>(`${this.baseUrl}/api/sessions/${sessionId}`);
  }

  getUserSessions(userId: number): Observable<DrivingSession[]> {
    return this.http.get<DrivingSession[]>(`${this.baseUrl}/api/sessions/user/${userId}`);
  }

  getActiveSession(userId: number): Observable<DrivingSession | null> {
    return this.http.get<DrivingSession | null>(`${this.baseUrl}/api/sessions/user/${userId}/active`).pipe(
      catchError(() => of(null))
    );
  }

  getCompletedSessions(userId: number): Observable<DrivingSession[]> {
    return this.http.get<DrivingSession[]>(`${this.baseUrl}/api/sessions/user/${userId}/completed`);
  }

  // Speed record endpoints
  recordSpeed(request: SpeedRecordRequest): Observable<SpeedRecord> {
    return this.http.post<SpeedRecord>(`${this.baseUrl}/api/speed-records`, request);
  }

  getSessionRecords(sessionId: number): Observable<SpeedRecord[]> {
    return this.http.get<SpeedRecord[]>(`${this.baseUrl}/api/speed-records/session/${sessionId}`);
  }

  getAverageSpeed(sessionId: number): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/api/speed-records/session/${sessionId}/average`);
  }

  getMaxSpeed(sessionId: number): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/api/speed-records/session/${sessionId}/max`);
  }
}
