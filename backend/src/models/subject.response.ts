import { Subject } from '@prisma/client';

export interface SubjectResponse {
  id: number;
  name: string;
  color: string;
}

export function toSubjectResponse(subject: Subject): SubjectResponse {
  return {
    id: subject.id,
    name: subject.name,
    color: subject.color,
  };
}
