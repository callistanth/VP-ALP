import { RequestHandler } from 'express';
import jwt from 'jsonwebtoken';
import { ErrorResponse } from '../models/error.response';

/**
 * Middleware cek login. Dipasang di app.ts untuk semua route kecuali /auth.
 * 1. Ambil token dari header "Authorization: Bearer <token>" (pola contoh backend dosen).
 * 2. jwt.verify mengecek tanda tangan (JWT_SECRET) dan masa berlaku (30 hari).
 * 3. "sub" di token = id user. Di StudyFolder id berupa angka, jadi diubah ke number
 *    lalu disimpan di res.locals.userId supaya bisa dipakai controller.
 * Tidak ada token / token salah / kedaluwarsa -> 401, dan aplikasi Android otomatis logout.
 */
export const authenticate: RequestHandler = function authenticate(req, res, next) {
  const secret = process.env.JWT_SECRET;
  if (!secret) {
    return next(new Error('JWT_SECRET is required'));
  }
  const match = /^Bearer (\S+)$/i.exec(req.get('Authorization') ?? '');
  if (!match) {
    return res.status(401).json({ error: 'Access token required' } satisfies ErrorResponse);
  }
  try {
    const payload = jwt.verify(match[1], secret, { algorithms: ['HS256'] });
    const userId = typeof payload === 'string' ? NaN : Number(payload.sub);
    if (!Number.isInteger(userId) || userId <= 0) {
      throw new Error('Invalid token');
    }
    res.locals.userId = userId;
    return next();
  } catch {
    return res.status(401).json({ error: 'Invalid or expired access token' } satisfies ErrorResponse);
  }
};
