export interface Student {
  id: number;
  fullName: string;
  email: string;
  course: string;
  age: number;
}

export type StudentPayload = Omit<Student, 'id'>;
