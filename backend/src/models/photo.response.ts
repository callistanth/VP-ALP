import { TaskPhoto } from '@prisma/client';

// Bentuk JSON ini harus sama dengan PhotoDto di Android (data/remote/Dto.kt)
export interface PhotoResponse {
  id: number;
  taskId: number | null;
  noteId: number | null;
  subjectId: number | null;
  source: 'task' | 'note' | 'folder'; // asal foto, untuk label di tab Foto
  url: string;
}

export function toPhotoResponse(photo: TaskPhoto): PhotoResponse {
  let source: PhotoResponse['source'] = 'folder';
  if (photo.taskId !== null) source = 'task';
  else if (photo.noteId !== null) source = 'note';
  return {
    id: photo.id,
    taskId: photo.taskId,
    noteId: photo.noteId,
    subjectId: photo.subjectId,
    source,
    url: photo.url,
  };
}
