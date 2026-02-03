export interface DrivingSession {
  id: number;
  userId: number;
  username: string;
  startTime: string;
  endTime: string | null;
  averageSpeed: number;
  maxSpeed: number;
  totalDistance: number;
  active: boolean;
}

export interface SpeedRecord {
  id: number;
  sessionId: number;
  speed: number;
  latitude: number;
  longitude: number;
  timestamp: string;
}

export interface SpeedRecordRequest {
  sessionId: number;
  speed: number;
  latitude?: number;
  longitude?: number;
}
