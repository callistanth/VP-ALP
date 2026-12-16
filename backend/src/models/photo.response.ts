import { TaskPhoto } from '@prisma/client';

export interface PhotoResponse {
  id: number;
  taskId: number;
  url: string;
}

export function toPhotoResponse(photo: TaskPhoto): PhotoResponse {
  return {
    id: photo.id,
    taskId: photo.taskId,
    url: photo.url,
  };
}
