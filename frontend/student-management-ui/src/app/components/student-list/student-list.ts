import {
  Component,
  OnInit,
  OnDestroy,
  ChangeDetectorRef
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { Subscription } from 'rxjs';

import { Student, StudentPayload } from '../../models/student';
import { StudentService } from '../../services/student';

@Component({
  selector: 'app-student-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './student-list.html',
  styleUrl: './student-list.css'
})
export class StudentList implements OnInit, OnDestroy {

  students: Student[] = [];
  allStudents: Student[] = [];

  searchText = '';

  totalStudents = 0;
  totalCourses = 0;

  latestStudent: Student | null = null;

  isLoading = false;
  isUpdating = false;
  isDeleting = false;

  successMessage = '';
  errorMessage = '';
  editErrorMessage = '';

  // Delete Popup
  showDeletePopup = false;
  studentToDeleteId: number | null = null;

  // Edit Popup
  showEditPopup = false;
  editingStudentId = 0;

  editStudentData = {
    fullName: '',
    email: '',
    course: '',
    age: 18
  };

  private subscriptions = new Subscription();

  constructor(
    private studentService: StudentService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.subscriptions.add(
      this.studentService.students$.subscribe(data => {
        this.allStudents = data;

        // Total Students
        this.totalStudents = data.length;

        // Total Courses
        this.totalCourses = new Set(
          data.map(student => student.course.trim().toLowerCase())
        ).size;

        // Recently Added Student
        this.latestStudent = data.length > 0
          ? data.reduce((latest, current) =>
              current.id > latest.id ? current : latest
            )
          : null;

        this.searchStudent();
        this.cdr.detectChanges();
      })
    );

    this.subscriptions.add(
      this.studentService.loading$.subscribe(loading => {
        this.isLoading = loading;
        this.cdr.detectChanges();
      })
    );

    this.subscriptions.add(
      this.studentService.error$.subscribe(error => {
        this.errorMessage = error;
        this.cdr.detectChanges();
      })
    );

    this.loadStudents();
  }

  // LOAD STUDENTS FROM SPRING BOOT BACKEND
  loadStudents(): void {
    this.studentService.getStudents().subscribe({
      error: (err: Error) => {
        this.errorMessage = err.message;
        this.cdr.detectChanges();
      }
    });
  }

  // SEARCH STUDENT
  searchStudent(): void {
    const search = this.searchText.trim().toLowerCase();

    if (!search) {
      this.students = [...this.allStudents];
      return;
    }

    this.students = this.allStudents.filter(student =>
      student.fullName.toLowerCase().includes(search) ||
      student.email.toLowerCase().includes(search) ||
      student.course.toLowerCase().includes(search)
    );
  }

  // OPEN EDIT POPUP
  openEditPopup(student: Student): void {
    this.editingStudentId = student.id;
    this.editErrorMessage = '';

    this.editStudentData = {
      fullName: student.fullName,
      email: student.email,
      course: student.course,
      age: student.age
    };

    this.showEditPopup = true;
  }

  // UPDATE STUDENT
  updateStudent(form: NgForm): void {
    if (form.invalid || this.isUpdating) {
      form.control.markAllAsTouched();
      return;
    }

    const payload: StudentPayload = {
      fullName: this.editStudentData.fullName.trim(),
      email: this.editStudentData.email.trim(),
      course: this.editStudentData.course.trim(),
      age: Number(this.editStudentData.age)
    };

    this.isUpdating = true;
    this.editErrorMessage = '';

    this.studentService.updateStudent(this.editingStudentId, payload).subscribe({
      next: () => {
        this.isUpdating = false;
        this.showEditPopup = false;
        this.showSuccess('Student updated successfully.');
      },
      error: (err: Error) => {
        this.isUpdating = false;
        this.editErrorMessage = err.message;
        this.cdr.detectChanges();
      }
    });
  }

  // CLOSE EDIT POPUP
  closeEditPopup(): void {
    this.showEditPopup = false;
    this.editErrorMessage = '';
  }

  // OPEN DELETE POPUP
  requestDelete(id: number): void {
    this.studentToDeleteId = id;
    this.errorMessage = '';
    this.showDeletePopup = true;
  }

  // CONFIRM DELETE
  confirmDelete(): void {
    if (this.studentToDeleteId === null || this.isDeleting) {
      return;
    }

    this.isDeleting = true;

    this.studentService.deleteStudent(this.studentToDeleteId).subscribe({
      next: () => {
        this.isDeleting = false;
        this.showDeletePopup = false;
        this.studentToDeleteId = null;
        this.showSuccess('Student deleted successfully.');
      },
      error: (err: Error) => {
        this.isDeleting = false;
        this.showDeletePopup = false;
        this.studentToDeleteId = null;
        this.errorMessage = err.message;
        this.cdr.detectChanges();
      }
    });
  }

  // CANCEL DELETE
  cancelDelete(): void {
    this.showDeletePopup = false;
    this.studentToDeleteId = null;
  }

  private showSuccess(message: string): void {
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

  // DESTROY SUBSCRIPTIONS
  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }
}
