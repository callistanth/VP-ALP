import { NextFunction, Request, Response } from 'express';
import { removePhotoFiles } from '../middleware/upload';
import { ErrorResponse } from '../models/error.response';
import { toMemberResponse, toSubjectResponse } from '../models/subject.response';
import { subjectService as service } from '../services/subject.service';
import { join, share, subject, updateSubject } from '../validations/subject.validation';
import { checkAccess } from './access';
import { badRequest, idFrom } from './helpers';

// Folder mata kuliah (fitur #1 dan #8) dan bagikan folder (fitur #15), Callista

/**
 * [READ] GET /subjects -> hanya folder tempat user jadi anggota (miliknya sendiri + dari teman).
 * toSubjectResponse menambahkan peran user dan jumlah anggota.
 */
export async function list(_req: Request, res: Response, next: NextFunction) {
  try {
    const userId: number = res.locals.userId;
    res.json((await service.list(userId)).map(function toResponse(item) {
      return toSubjectResponse(item, userId);
    }));
  } catch (error) {
    next(error);
  }
}

/**
 * [READ] GET /subjects/:id -> cek anggota dulu (bukan anggota -> 404).
 */
export async function get(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  try {
    if (!(await checkAccess(res, id, 'read'))) return;
    const found = await service.get(id);
    if (!found) {
      return res.status(404).json({ error: 'Subject not found' } satisfies ErrorResponse);
    }
    return res.json(toSubjectResponse(found, res.locals.userId));
  } catch (error) {
    return next(error);
  }
}

/**
 * [CREATE] POST /subjects { name, color }
 * Validasi zod -> service.create menjadikan pembuat sebagai owner -> 201 + folder baru.
 */
export async function create(req: Request, res: Response, next: NextFunction) {
  const input = subject.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    return res.status(201).json(toSubjectResponse(await service.create(res.locals.userId, input.data), res.locals.userId));
  } catch (error) {
    return next(error);
  }
}

/**
 * [UPDATE] PATCH /subjects/:id { name?, color? }: ganti nama / warna.
 * Validasi -> checkAccess 'owner' (selain pemilik -> 403) -> simpan.
 */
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
    if (!(await checkAccess(res, id, 'owner'))) return;
    return res.json(toSubjectResponse(await service.update(id, input.data), res.locals.userId));
  } catch (error) {
    return next(error);
  }
}

/**
 * [DELETE] DELETE /subjects/:id (hanya pemilik).
 * Folder + tugas + catatan + foto di database ikut terhapus (cascade), lalu file fotonya dihapus dari folder uploads -> 204.
 */
export async function remove(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  try {
    if (!(await checkAccess(res, id, 'owner'))) return;
    await removePhotoFiles(await service.remove(id));
    return res.status(204).end();
  } catch (error) {
    return next(error);
  }
}

/**
 * [UPDATE] POST /subjects/:id/share { role } (hanya pemilik).
 * Buat kode undangan 6 karakter dan simpan peran yang akan didapat teman (viewer / editor).
 */
export async function createInvite(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  const input = share.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    if (!(await checkAccess(res, id, 'owner'))) return;
    return res.json(toSubjectResponse(await service.createInvite(id, input.data.role), res.locals.userId));
  } catch (error) {
    return next(error);
  }
}

/**
 * [UPDATE] DELETE /subjects/:id/share (hanya pemilik): kode dimatikan (inviteCode = null).
 */
export async function removeInvite(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  try {
    if (!(await checkAccess(res, id, 'owner'))) return;
    return res.json(toSubjectResponse(await service.removeInvite(id), res.locals.userId));
  } catch (error) {
    return next(error);
  }
}

/**
 * [CREATE] POST /subjects/join { code }: gabung ke folder teman.
 * 1. Cari folder dengan kode itu (tidak ada -> 404).
 * 2. Tambahkan user sebagai anggota dengan peran shareRole folder tersebut.
 * 3. Balas folder itu.
 */
export async function joinByCode(req: Request, res: Response, next: NextFunction) {
  const input = join.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    const found = await service.findByCode(input.data.code);
    if (!found) {
      return res.status(404).json({ error: 'Invite code not found' } satisfies ErrorResponse);
    }
    const joined = await service.join(found.id, res.locals.userId, found.shareRole);
    return res.json(toSubjectResponse(joined, res.locals.userId));
  } catch (error) {
    return next(error);
  }
}

/**
 * [READ] GET /subjects/:id/members: daftar anggota (yang meminta harus anggota juga).
 */
export async function members(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  try {
    if (!(await checkAccess(res, id, 'read'))) return;
    return res.json((await service.members(id)).map(toMemberResponse));
  } catch (error) {
    return next(error);
  }
}

/**
 * [DELETE] DELETE /subjects/:id/members/me: keluar dari folder teman.
 * Pemilik tidak bisa keluar (400); pemilik harus menghapus folder.
 */
export async function leave(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return badRequest(res, 'id must be a positive integer');
  }
  try {
    if (!(await checkAccess(res, id, 'read'))) return;
    const found = await service.get(id);
    const me = found?.members.find(function isMe(member) {
      return member.userId === res.locals.userId;
    });
    if (me?.role === 'owner') {
      return res.status(400).json({ error: 'The owner cannot leave. Delete the folder instead.' } satisfies ErrorResponse);
    }
    await service.leave(id, res.locals.userId);
    return res.status(204).end();
  } catch (error) {
    return next(error);
  }
}
