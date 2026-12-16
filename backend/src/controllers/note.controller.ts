import { NextFunction, Request, Response } from 'express';
import { ErrorResponse } from '../models/error.response';
import { toNoteResponse } from '../models/note.response';
import { noteService as service } from '../services/note.service';
import { note, noteQuery, updateNote } from '../validations/note.validation';
import { badRequest, idFrom } from './helpers';

// Catatan teks (fitur #14, Michelle)

export async function list(req: Request, res: Response, next: NextFunction) {
  const query = noteQuery.safeParse(req.query);
  if (!query.success) {
    return badRequest(res, query.error);
  }
  try {
    return res.json((await service.list(query.data.subjectId)).map(toNoteResponse));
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
      return res.status(404).json({ error: 'Note not found' } satisfies ErrorResponse);
    }
    return res.json(toNoteResponse(found));
  } catch (error) {
    return next(error);
  }
}

export async function create(req: Request, res: Response, next: NextFunction) {
  const input = note.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    return res.status(201).json(toNoteResponse(await service.create(input.data)));
  } catch (error) {
    return next(error);
  }
}

export async function update(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  const input = updateNote.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    return res.json(toNoteResponse(await service.update(id, input.data)));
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
    await service.remove(id);
    return res.status(204).end();
  } catch (error) {
    return next(error);
  }
}
