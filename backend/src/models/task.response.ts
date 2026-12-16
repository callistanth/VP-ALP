import { Task, TaskPhoto } from '@prisma/client';
import { PhotoResponse, toPhotoResponse } from './photo.response';

// Bentuk JSON ini harus sama dengan TaskDto di Android (data/remote/Dto.kt)
export interface TaskResponse {
  id: number;
  subjectId: number;
  title: string;
  deadline: Date; // dikirim sebagai teks ISO, mis. "2026-12-10T16:59:00.000Z"
  note: string | null;
  isDone: boolean;
  calendarEventId: string | null;
  photos: PhotoResponse[];
  createdAt: Date;
  doneAt: Date | null;
}

export function toTaskResponse(task: Task & { photos: TaskPhoto[] }): TaskResponse {
  return {
    id: task.id,
    subjectId: task.subjectId,
    title: task.title,
    deadline: task.deadline,
    note: task.note,
    isDone: task.isDone,
    calendarEventId: task.calendarEventId,
    photos: task.photos.map(toPhotoResponse),
    createdAt: task.createdAt,
    doneAt: task.doneAt,
  };
}
