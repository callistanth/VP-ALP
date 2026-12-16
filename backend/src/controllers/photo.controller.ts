import { NextFunction, Request, Response } from 'express';
import { removePhotoFiles } from '../middleware/upload';
import { ErrorResponse } from '../models/error.response';
import { toPhotoResponse } from '../models/photo.response';
import { photoService as service } from '../services/photo.service';
import { badRequest, idFrom } from './helpers';

// Foto tugas (fitur #2, Michelle)

export async function upload(req: Request, res: Response, next: NextFunction) {
  const files = (req.files as Express.Multer.File[] | undefined) ?? [];
  const fileNames = files.map(function toName(file) {
    return file.filename;
  });
  const taskId = idFrom(req);
  if (taskId === null) {
    await removePhotoFiles(fileNames);
    return badRequest(res, 'id must be a positive integer');
  }
  if (files.length === 0) {
    return badRequest(res, 'Send at least one image in the "photos" field');
  }
  try {
    if (!(await service.taskExists(taskId))) {
      await removePhotoFiles(fileNames);
      return res.status(404).json({ error: 'Task not found' } satisfies ErrorResponse);
    }
    return res.status(201).json((await service.createMany(taskId, fileNames)).map(toPhotoResponse));
  } catch (error) {
    await removePhotoFiles(fileNames);
    return next(error);
  }
}

export async function remove(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  try {
    const photo = await service.remove(id);
    await removePhotoFiles([photo.url]);
    return res.status(204).end();
  } catch (error) {
    return next(error);
  }
}
