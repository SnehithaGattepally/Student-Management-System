import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { BehaviorSubject, Observable, catchError, tap, throwError } from 'rxjs';
import { Student, StudentPayload } from '../models/student';

interface ApiErrorResponse {
  message?: string;
  errors?: Record<string, string>;
}

@Injectable({
  providedIn: 'root'
})
export class StudentService {

  private readonly apiUrl = 'http://localhost:8080/api/students';

  private readonly studentSubject = new BehaviorSubject<Student[]>([]);
  students$ = this.studentSubject.asObservable();

  private readonly loadingSubject = new BehaviorSubject<boolean>(false);
  loading$ = this.loadingSubject.asObservable();

  private readonly errorSubject = new BehaviorSubject<string>('');
  error$ = this.errorSubject.asObservable();

  private readonly selectedStudentSubject = new BehaviorSubject<Student | null>(null);
  selectedStudent$ = this.selectedStudentSubject.asObservable();

  constructor(private http: HttpClient) {}

  // GET all students from Spring Boot REST API
  getStudents(): Observable<Student[]> {
    this.loadingSubject.next(true);
    this.errorSubject.next('');

    return this.http.get<Student[]>(this.apiUrl).pipe(
      tap(students => {
        this.studentSubject.next(students);
        this.loadingSubject.next(false);
      }),
      catchError(error => {
        const message = this.getErrorMessage(error);
        this.errorSubject.next(message);
        this.loadingSubject.next(false);
        return throwError(() => new Error(message));
      })
    );
  }

  // GET single student by ID
  getStudentById(id: number): Observable<Student> {
    return this.http.get<Student>(`${this.apiUrl}/${id}`).pipe(
      catchError(error => throwError(() => new Error(this.getErrorMessage(error))))
    );
  }

  // POST new student to PostgreSQL via Spring Boot API
  addStudent(student: StudentPayload): Observable<Student> {
    return this.http.post<Student>(this.apiUrl, student).pipe(
      tap(createdStudent => {
        const updatedList = [...this.studentSubject.value, createdStudent];
        this.studentSubject.next(updatedList);
        this.errorSubject.next('');
      }),
      catchError(error => throwError(() => new Error(this.getErrorMessage(error))))
    );
  }

  // PUT update existing student
  updateStudent(id: number, student: StudentPayload): Observable<Student> {
    return this.http.put<Student>(`${this.apiUrl}/${id}`, student).pipe(
      tap(updatedStudent => {
        const updatedList = this.studentSubject.value.map(item =>
          item.id === updatedStudent.id ? updatedStudent : item
        );
        this.studentSubject.next(updatedList);
        this.errorSubject.next('');
      }),
      catchError(error => throwError(() => new Error(this.getErrorMessage(error))))
    );
  }

  // DELETE student by ID
  deleteStudent(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      tap(() => {
        const updatedList = this.studentSubject.value.filter(item => item.id !== id);
        this.studentSubject.next(updatedList);
        this.errorSubject.next('');
      }),
      catchError(error => throwError(() => new Error(this.getErrorMessage(error))))
    );
  }

  // Select student for editing
  selectStudent(student: Student | null): void {
    this.selectedStudentSubject.next(student);
  }

  // Convert HTTP / backend error responses into user-friendly messages
  private getErrorMessage(error: HttpErrorResponse): string {
    if (error.status === 0) {
      return 'Unable to connect to the server. Please make sure the Spring Boot backend is running on port 8080.';
    }

    const body = error.error as ApiErrorResponse | string | null;

    if (body && typeof body === 'object') {
      if (body.errors) {
        const firstFieldError = Object.values(body.errors)[0];
        if (firstFieldError) {
          return firstFieldError;
        }
      }
      if (body.message) {
        return body.message;
      }
    }

    if (error.status === 404) {
      return 'Student not found.';
    }
    if (error.status === 409) {
      return 'Email already exists.';
    }
    if (error.status === 400) {
      return 'Invalid student details. Please check your input and try again.';
    }

    return 'Something went wrong while communicating with the server. Please try again.';
  }
}
