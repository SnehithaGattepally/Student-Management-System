import {
  Component,
  OnInit,
  OnDestroy,
  ChangeDetectorRef
} from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Subscription } from 'rxjs';

import { Student, StudentPayload } from '../../models/student';
import { StudentService } from '../../services/student';

@Component({
  selector: 'app-student-form',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './student-form.html',
  styleUrl: './student-form.css'
})
export class StudentForm implements OnInit, OnDestroy {

  student = {
    fullName: '',
    email: '',
    course: '',
    age: null as number | null
  };

  isEditMode = false;
  editId = 0;

  isSubmitting = false;
  successMessage = '';
  errorMessage = '';

  private subscription!: Subscription;

  constructor(
    private studentService: StudentService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.subscription = this.studentService.selectedStudent$.subscribe(student => {
      if (student) {
        this.editStudent(student);
      }
    });
  }

  addStudent(form: NgForm): void {
    if (form.invalid || this.isSubmitting || this.student.age === null) {
      form.control.markAllAsTouched();
      return;
    }

    const payload: StudentPayload = {
      fullName: this.student.fullName.trim(),
      email: this.student.email.trim(),
      course: this.student.course.trim(),
      age: Number(this.student.age)
    };

    this.isSubmitting = true;
    this.successMessage = '';
    this.errorMessage = '';

    if (this.isEditMode) {
      this.studentService.updateStudent(this.editId, payload).subscribe({
        next: () => {
          this.isSubmitting = false;
          this.clearForm(form);
          this.showSuccess('Student updated successfully.');
        },
        error: (err: Error) => {
          this.isSubmitting = false;
          this.showError(err.message);
        }
      });
    } else {
      this.studentService.addStudent(payload).subscribe({
        next: () => {
          this.isSubmitting = false;
          this.clearForm(form);
          this.showSuccess('Student created successfully.');
        },
        error: (err: Error) => {
          this.isSubmitting = false;
          this.showError(err.message);
        }
      });
    }
  }

  editStudent(student: Student): void {
    this.student = {
      fullName: student.fullName,
      email: student.email,
      course: student.course,
      age: student.age
    };

    this.editId = student.id;
    this.isEditMode = true;
    this.errorMessage = '';
    this.cdr.detectChanges();
  }

  clearForm(form?: NgForm): void {
    this.student = {
      fullName: '',
      email: '',
      course: '',
      age: null
    };

    this.editId = 0;
    this.isEditMode = false;
    this.errorMessage = '';

    form?.resetForm({
      fullName: '',
      email: '',
      course: '',
      age: null
    });

    this.studentService.selectStudent(null);
    this.cdr.detectChanges();
  }

  showSuccess(message: string): void {
    this.successMessage = message;
    this.errorMessage = '';
    this.cdr.detectChanges();

    setTimeout(() => {
      if (this.successMessage === message) {
        this.successMessage = '';
        this.cdr.detectChanges();
      }
    }, 3500);
  }

  showError(message: string): void {
    this.errorMessage = message;
    this.successMessage = '';
    this.cdr.detectChanges();
  }

  ngOnDestroy(): void {
    this.subscription?.unsubscribe();
  }
}
