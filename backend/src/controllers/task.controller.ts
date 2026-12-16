import { NextFunction, Request, Response } from 'express';
import { removePhotoFiles } from '../middleware/upload';
import { ErrorResponse } from '../models/error.response';
import { toTaskResponse } from '../models/task.response';
import { taskService as service } from '../services/task.service';
import { task, taskQuery, updateTask } from '../validations/task.validation';
import { badRequest, idFrom } from './helpers';

// Tugas dan checklist deadline (fitur #3 dan #5, Angel)

export async function list(req: Request, res: Response, next: NextFunction) {
  const query = taskQuery.safeParse(req.query);
  if (!query.success) {
    return badRequest(res, query.error);
  }
  try {
    return res.json((await service.list(query.data.subjectId)).map(toTaskResponse));
  } catch (error) {
    return next(error);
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
      return res.status(404).json({ error: 'Task not found' } satisfies ErrorResponse);
    }
    return res.json(toTaskResponse(found));
  } catch (error) {
    return next(error);
  }
}

export async function create(req: Request, res: Response, next: NextFunction) {
  const input = task.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    return res.status(201).json(toTaskResponse(await service.create(input.data)));
  } catch (error) {
    return next(error);
  }
}

export async function update(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  const input = updateTask.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    return res.json(toTaskResponse(await service.update(id, input.data)));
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
