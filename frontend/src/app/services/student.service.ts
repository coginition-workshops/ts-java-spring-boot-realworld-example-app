import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Student } from '../models/student.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class StudentService {
  private apiUrl = `${environment.apiUrl}/students`;

  constructor(private http: HttpClient) {}

  getAllStudents(): Observable<Student[]> {
    return this.http.get<Student[]>(this.apiUrl);
  }

  getStudentById(id: number): Observable<Student> {
    return this.http.get<Student>(`${this.apiUrl}/${id}`);
  }

  getStudentByStudentId(studentId: string): Observable<Student> {
    return this.http.get<Student>(`${this.apiUrl}/studentId/${studentId}`);
  }

  createStudent(student: Student): Observable<Student> {
    return this.http.post<Student>(this.apiUrl, student);
  }

  updateStudent(id: number, student: Student): Observable<Student> {
    return this.http.put<Student>(`${this.apiUrl}/${id}`, student);
  }

  deleteStudent(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getStudentsByDepartment(department: string): Observable<Student[]> {
    return this.http.get<Student[]>(`${this.apiUrl}/department/${department}`);
  }

  getStudentsByCourse(course: string): Observable<Student[]> {
    return this.http.get<Student[]>(`${this.apiUrl}/course/${course}`);
  }

  getStudentsByYear(year: number): Observable<Student[]> {
    return this.http.get<Student[]>(`${this.apiUrl}/year/${year}`);
  }

  searchStudents(term: string): Observable<Student[]> {
    return this.http.get<Student[]>(`${this.apiUrl}/search?term=${term}`);
  }
}
