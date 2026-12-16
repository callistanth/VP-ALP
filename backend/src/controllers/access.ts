import { Response } from 'express';
import { ErrorResponse } from '../models/error.response';
import { canWrite, Role, roleIn } from '../services/access.service';

/**
 * Cek akses folder. Mengembalikan true kalau boleh lanjut.
 * Bukan anggota -> 404 (folder dianggap tidak ada). Anggota "Bisa lihat" yang mau mengubah -> 403.
 */
export async function checkAccess(res: Response, subjectId: number, need: 'read' | 'write' | 'owner'): Promise<boolean> {
  const role: Role | null = await roleIn(res.locals.userId, subjectId);
  if (role === null) {
    res.status(404).json({ error: 'Subject not found' } satisfies ErrorResponse);
    return false;
  }
  if (need === 'write' && !canWrite(role)) {
    res.status(403).json({ error: 'You can only view this folder' } satisfies ErrorResponse);
    return false;
  }
  if (need === 'owner' && role !== 'owner') {
    res.status(403).json({ error: 'Only the folder owner can do this' } satisfies ErrorResponse);
    return false;
  }
  return true;
}
