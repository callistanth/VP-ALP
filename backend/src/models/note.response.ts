import { Note } from '@prisma/client';

// Bentuk JSON ini harus sama dengan NoteDto di Android (data/remote/Dto.kt)
export interface NoteResponse {
  id: number;
  subjectId: number;
  title: string;
  content: string;
  createdAt: Date;
  updatedAt: Date;
}

export function toNoteResponse(note: Note): NoteResponse {
  return {
    id: note.id,
    subjectId: note.subjectId,
    title: note.title,
    content: note.content,
    createdAt: note.createdAt,
    updatedAt: note.updatedAt,
  };
}
