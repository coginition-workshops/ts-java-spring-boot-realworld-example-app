import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { StudentService } from '../../services/student.service';
import { Student } from '../../models/student.model';

@Component({
  selector: 'app-student-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './student-form.component.html',
  styleUrls: ['./student-form.component.scss']
})
export class StudentFormComponent implements OnInit {
  student: Student = {
    studentId: '',
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    course: '',
    department: '',
    year: undefined,
    address: ''
  };

  isEditMode: boolean = false;
  studentDbId: number | null = null;
  loading: boolean = false;
  error: string = '';
  success: string = '';

  constructor(
    private studentService: StudentService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEditMode = true;
      this.studentDbId = +id;
      this.loadStudent(this.studentDbId);
    }
  }

  loadStudent(id: number): void {
    this.loading = true;
    this.studentService.getStudentById(id).subscribe({
      next: (data) => {
        this.student = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Failed to load student details.';
        this.loading = false;
        console.error('Error loading student:', err);
      }
    });
  }

  onSubmit(): void {
    this.error = '';
    this.success = '';
    this.loading = true;

    if (this.isEditMode && this.studentDbId) {
      this.studentService.updateStudent(this.studentDbId, this.student).subscribe({
        next: () => {
          this.success = 'Student updated successfully!';
          this.loading = false;
          setTimeout(() => this.router.navigate(['/students']), 1500);
        },
        error: (err) => {
          this.error = err.error || 'Failed to update student. Please try again.';
          this.loading = false;
          console.error('Error updating student:', err);
        }
      });
    } else {
      this.studentService.createStudent(this.student).subscribe({
        next: () => {
          this.success = 'Student created successfully!';
          this.loading = false;
          setTimeout(() => this.router.navigate(['/students']), 1500);
        },
        error: (err) => {
          this.error = err.error || 'Failed to create student. Please try again.';
          this.loading = false;
          console.error('Error creating student:', err);
        }
      });
    }
  }

  cancel(): void {
    this.router.navigate(['/students']);
  }
}
