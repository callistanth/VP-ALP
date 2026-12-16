import { NextFunction, Request, Response } from 'express';
import { removePhotoFiles } from '../middleware/upload';
import { ErrorResponse } from '../models/error.response';
import { toTaskResponse } from '../models/task.response';
import { taskService as service } from '../services/task.service';
import { task, taskQuery, updateTask } from '../validations/task.validation';
import { checkAccess } from './access';
import { badRequest, idFrom } from './helpers';

// Tugas dan checklist deadline (fitur #3 dan #5, Angel)

/**
 * [READ] GET /tasks (opsional ?subjectId=): hanya tugas di folder tempat user jadi anggota.
 */
export async function list(req: Request, res: Response, next: NextFunction) {
  const query = taskQuery.safeParse(req.query);
  if (!query.success) {
    return badRequest(res, query.error);
  }
  try {
    return res.json((await service.list(res.locals.userId, query.data.subjectId)).map(toTaskResponse));
  } catch (error) {
    return next(error);
  }
}

/** Ambil tugas lalu cek akses folder-nya. null = respons error sudah dikirim. */
async function findTask(req: Request, res: Response, need: 'read' | 'write') {
  const id = idFrom(req);
  if (id === null) {
    badRequest(res, 'id must be a positive integer');
    return null;
  }
  const found = await service.get(id);
  if (!found) {
    res.status(404).json({ error: 'Task not found' } satisfies ErrorResponse);
    return null;
  }
  if (!(await checkAccess(res, found.subjectId, need))) return null;
  return found;
}

/**
 * [READ] GET /tasks/:id: findTask mengecek tugas ada dan user boleh melihat foldernya.
 */
export async function get(req: Request, res: Response, next: NextFunction) {
  try {
    const found = await findTask(req, res, 'read');
    if (found) res.json(toTaskResponse(found));
  } catch (error) {
    next(error);
  }
}

/**
 * [CREATE] POST /tasks { subjectId, title, deadline, note }
 * Validasi zod -> user harus boleh menulis di folder itu (owner / editor; viewer -> 403) -> 201.
 */
export async function create(req: Request, res: Response, next: NextFunction) {
  const input = task.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    if (!(await checkAccess(res, input.data.subjectId, 'write'))) return;
    return res.status(201).json(toTaskResponse(await service.create(input.data)));
  } catch (error) {
    return next(error);
  }
}

/**
 * [UPDATE] PATCH /tasks/:id: dipakai checklist (isDone) dan menyimpan id acara kalender.
 * findTask mengecek tugas ada + akses tulis; doneAt diatur di task.service.
 */
export async function update(req: Request, res: Response, next: NextFunction) {
  const input = updateTask.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    const found = await findTask(req, res, 'write');
    if (found) res.json(toTaskResponse(await service.update(found.id, input.data)));
  } catch (error) {
    next(error);
  }
}

/**
 * [DELETE] DELETE /tasks/:id: hapus tugas (data foto ikut terhapus), lalu hapus file fotonya -> 204.
 */
export async function remove(req: Request, res: Response, next: NextFunction) {
  try {
    const found = await findTask(req, res, 'write');
    if (!found) return;
    await removePhotoFiles(await service.remove(found.id));
    res.status(204).end();
  } catch (error) {
    next(error);
  }
}
