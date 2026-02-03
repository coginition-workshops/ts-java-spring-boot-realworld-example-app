import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { StudentService } from '../../services/student.service';
import { Student } from '../../models/student.model';

@Component({
  selector: 'app-student-detail',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './student-detail.component.html',
  styleUrls: ['./student-detail.component.scss']
})
export class StudentDetailComponent implements OnInit {
  student: Student | null = null;
  loading: boolean = false;
  error: string = '';

  constructor(
    private studentService: StudentService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadStudent(+id);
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

  editStudent(): void {
    if (this.student?.id) {
      this.router.navigate(['/students/edit', this.student.id]);
    }
  }

  deleteStudent(): void {
    if (this.student?.id && confirm('Are you sure you want to delete this student?')) {
      this.studentService.deleteStudent(this.student.id).subscribe({
        next: () => {
          this.router.navigate(['/students']);
        },
        error: (err) => {
          this.error = 'Failed to delete student. Please try again.';
          console.error('Error deleting student:', err);
        }
      });
    }
  }

  goBack(): void {
    this.router.navigate(['/students']);
  }
}
