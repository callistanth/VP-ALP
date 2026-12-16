import { NextFunction, Request, Response } from 'express';
import { removePhotoFiles } from '../middleware/upload';
import { ErrorResponse } from '../models/error.response';
import { toNoteResponse } from '../models/note.response';
import { noteService as service } from '../services/note.service';
import { note, noteQuery, updateNote } from '../validations/note.validation';
import { checkAccess } from './access';
import { badRequest, idFrom } from './helpers';

// Catatan teks (fitur #14, Michelle)

/**
 * [READ] GET /notes (opsional ?subjectId=): hanya catatan di folder tempat user jadi anggota.
 */
export async function list(req: Request, res: Response, next: NextFunction) {
  const query = noteQuery.safeParse(req.query);
  if (!query.success) {
    return badRequest(res, query.error);
  }
  try {
    return res.json((await service.list(res.locals.userId, query.data.subjectId)).map(toNoteResponse));
  } catch (error) {
    return next(error);
  }
}

/** Ambil catatan lalu cek akses folder-nya. null = respons error sudah dikirim. */
async function findNote(req: Request, res: Response, need: 'read' | 'write') {
  const id = idFrom(req);
  if (id === null) {
    badRequest(res, 'id must be a positive integer');
    return null;
  }
  const found = await service.get(id);
  if (!found) {
    res.status(404).json({ error: 'Note not found' } satisfies ErrorResponse);
    return null;
  }
  if (!(await checkAccess(res, found.subjectId, need))) return null;
  return found;
}

/**
 * [READ] GET /notes/:id: dipakai aplikasi untuk mengambil ulang catatan setelah foto di-upload.
 */
export async function get(req: Request, res: Response, next: NextFunction) {
  try {
    const found = await findNote(req, res, 'read');
    if (found) res.json(toNoteResponse(found));
  } catch (error) {
    next(error);
  }
}

/**
 * [CREATE] POST /notes { subjectId, title, content }
 * Validasi zod -> user harus boleh menulis di folder itu -> 201. Foto di-upload terpisah ke POST /notes/:id/photos.
 */
export async function create(req: Request, res: Response, next: NextFunction) {
  const input = note.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    if (!(await checkAccess(res, input.data.subjectId, 'write'))) return;
    return res.status(201).json(toNoteResponse(await service.create(input.data)));
  } catch (error) {
    return next(error);
  }
}

/**
 * [UPDATE] PATCH /notes/:id: ubah folder, judul, atau isi catatan (butuh akses tulis).
 */
export async function update(req: Request, res: Response, next: NextFunction) {
  const input = updateNote.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    const found = await findNote(req, res, 'write');
    if (!found) return;
    // Kalau dipindah ke folder lain, harus punya akses tulis di folder tujuan juga
    if (input.data.subjectId !== undefined && !(await checkAccess(res, input.data.subjectId, 'write'))) return;
    res.json(toNoteResponse(await service.update(found.id, input.data)));
  } catch (error) {
    next(error);
  }
}

/**
 * [DELETE] DELETE /notes/:id: hapus catatan dan file foto lampirannya -> 204.
 */
export async function remove(req: Request, res: Response, next: NextFunction) {
  try {
    const found = await findNote(req, res, 'write');
    if (!found) return;
    await removePhotoFiles(await service.remove(found.id));
    res.status(204).end();
  } catch (error) {
    next(error);
  }
}
