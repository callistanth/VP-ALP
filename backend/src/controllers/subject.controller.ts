import { NextFunction, Request, Response } from 'express';
import { removePhotoFiles } from '../middleware/upload';
import { ErrorResponse } from '../models/error.response';
import { toSubjectResponse } from '../models/subject.response';
import { subjectService as service } from '../services/subject.service';
import { subject, updateSubject } from '../validations/subject.validation';
import { badRequest, idFrom } from './helpers';

// Folder mata kuliah (fitur #1 dan #8, Callista)

export async function list(_req: Request, res: Response, next: NextFunction) {
  try {
    res.json((await service.list()).map(toSubjectResponse));
  } catch (error) {
    next(error);
  }
}

export async function get(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  try {
    const found = await service.get(id);
    if (!found) {
      return res.status(404).json({ error: 'Subject not found' } satisfies ErrorResponse);
    }
    return res.json(toSubjectResponse(found));
  } catch (error) {
    return next(error);
  }
}

export async function create(req: Request, res: Response, next: NextFunction) {
  const input = subject.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    return res.status(201).json(toSubjectResponse(await service.create(input.data)));
  } catch (error) {
    return next(error);
  }
}

export async function update(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  const input = updateSubject.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    return res.json(toSubjectResponse(await service.update(id, input.data)));
  } catch (error) {
    return next(error);
  }
}

export async function remove(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  try {
    await removePhotoFiles(await service.remove(id));
    return res.status(204).end();
  } catch (error) {
    return next(error);
  }
}
