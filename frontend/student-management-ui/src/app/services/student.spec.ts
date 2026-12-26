import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { StudentService } from './student';
import { Student } from '../models/student';

describe('StudentService', () => {
  let service: StudentService;
  let httpMock: HttpTestingController;
  const apiUrl = 'http://localhost:8080/api/students';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(StudentService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch students via GET', () => {
    const mockStudents: Student[] = [
      { id: 1, fullName: 'Rahul Sharma', email: 'rahul@example.com', course: 'Java', age: 22 }
    ];

    service.getStudents().subscribe(students => {
      expect(students).toEqual(mockStudents);
    });

    const req = httpMock.expectOne(apiUrl);
    expect(req.request.method).toBe('GET');
    req.flush(mockStudents);
  });

  it('should create a student via POST', () => {
    const payload = { fullName: 'Rahul Sharma', email: 'rahul@example.com', course: 'Java', age: 22 };
    const created: Student = { id: 1, ...payload };

    service.addStudent(payload).subscribe(student => {
      expect(student).toEqual(created);
    });

    const req = httpMock.expectOne(apiUrl);
    expect(req.request.method).toBe('POST');
    req.flush(created);
  });

  it('should update a student via PUT', () => {
    const payload = { fullName: 'Rahul Kumar', email: 'rahul@example.com', course: 'Spring Boot', age: 23 };
    const updated: Student = { id: 1, ...payload };

    service.updateStudent(1, payload).subscribe(student => {
      expect(student).toEqual(updated);
    });

    const req = httpMock.expectOne(`${apiUrl}/1`);
    expect(req.request.method).toBe('PUT');
    req.flush(updated);
  });

  it('should delete a student via DELETE', () => {
    service.deleteStudent(1).subscribe(() => {
      expect(true).toBe(true);
    });

    const req = httpMock.expectOne(`${apiUrl}/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
