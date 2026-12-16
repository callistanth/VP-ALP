import { NextFunction, Request, Response } from 'express';
import { removePhotoFiles } from '../middleware/upload';
import { ErrorResponse } from '../models/error.response';
import { toPhotoResponse } from '../models/photo.response';
import { PhotoOwner, photoService as service } from '../services/photo.service';
import { checkAccess } from './access';
import { badRequest, idFrom } from './helpers';

// Foto tugas, catatan, dan folder (fitur #2, Michelle)

const OWNER_NAME: Record<PhotoOwner, string> = { task: 'Task', note: 'Note', subject: 'Subject' };

// Dipakai ketiga endpoint upload, bedanya hanya pemilik fotonya
async function saveUpload(owner: PhotoOwner, req: Request, res: Response, next: NextFunction) {
  const files = (req.files as Express.Multer.File[] | undefined) ?? [];
  const fileNames = files.map(function toName(file) {
    return file.filename;
  });
  const id = idFrom(req);
  if (id === null) {
    await removePhotoFiles(fileNames);
    return badRequest(res, 'id must be a positive integer');
  }
  if (files.length === 0) {
    return badRequest(res, 'Send at least one image in the "photos" field');
  }
  try {
    const subjectId = await service.subjectIdOf(owner, id);
    if (subjectId === null) {
      await removePhotoFiles(fileNames);
      return res.status(404).json({ error: `${OWNER_NAME[owner]} not found` } satisfies ErrorResponse);
    }
    if (!(await checkAccess(res, subjectId, 'write'))) {
      await removePhotoFiles(fileNames);
      return;
    }
    return res.status(201).json((await service.createMany(owner, id, fileNames)).map(toPhotoResponse));
  } catch (error) {
    await removePhotoFiles(fileNames);
    return next(error);
  }
}

// POST /tasks/:id/photos
export function uploadForTask(req: Request, res: Response, next: NextFunction) {
  return saveUpload('task', req, res, next);
}

// POST /notes/:id/photos
export function uploadForNote(req: Request, res: Response, next: NextFunction) {
  return saveUpload('note', req, res, next);
}

// POST /subjects/:id/photos ("Foto saja" langsung ke folder)
export function uploadForSubject(req: Request, res: Response, next: NextFunction) {
  return saveUpload('subject', req, res, next);
}

// GET /subjects/:id/photos -> semua foto di folder (tab Foto di Isi folder)
export async function listForSubject(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  try {
    if (!(await checkAccess(res, id, 'read'))) return;
    return res.json((await service.listForSubject(id)).map(toPhotoResponse));
  } catch (error) {
    return next(error);
  }
}

// DELETE /photos/:id
export async function remove(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  try {
    const subjectId = await service.subjectIdOfPhoto(id);
    if (subjectId === null) {
      return res.status(404).json({ error: 'Photo not found' } satisfies ErrorResponse);
    }
    if (!(await checkAccess(res, subjectId, 'write'))) return;
    const photo = await service.remove(id);
    await removePhotoFiles([photo.url]);
    return res.status(204).end();
  } catch (error) {
    return next(error);
  }
}
