import { Note, TaskPhoto } from '@prisma/client';
import { PhotoResponse, toPhotoResponse } from './photo.response';

// Bentuk JSON ini harus sama dengan NoteDto di Android (data/remote/Dto.kt)
export interface NoteResponse {
  id: number;
  subjectId: number;
  title: string;
  content: string;
  createdAt: Date;
  updatedAt: Date;
  photos: PhotoResponse[];
}

export function toNoteResponse(note: Note & { photos: TaskPhoto[] }): NoteResponse {
  return {
    id: note.id,
    subjectId: note.subjectId,
    title: note.title,
    content: note.content,
    createdAt: note.createdAt,
    updatedAt: note.updatedAt,
    photos: note.photos.map(toPhotoResponse),
  };
}
