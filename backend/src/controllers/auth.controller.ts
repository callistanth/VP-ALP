import { Prisma } from '@prisma/client';
import { NextFunction, Request, Response } from 'express';
import { AuthResponse, toUserResponse } from '../models/auth.response';
import { ErrorResponse } from '../models/error.response';
import { authService } from '../services/auth.service';
import { credentials, registration } from '../validations/auth.validation';
import { badRequest } from './helpers';

// Login dan daftar akun (Angel)

/**
 * POST /auth/register { name, email, password }
 * 1. Validasi isi dengan zod (registration): password minimal 8 karakter.
 * 2. Simpan user baru (password di-hash di service).
 * 3. Balas 201 + accessToken + data user, jadi aplikasi langsung masuk.
 * Email sudah dipakai -> Prisma error P2002 (unique) -> 409.
 */
export async function register(req: Request, res: Response, next: NextFunction) {
  const input = registration.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  const { name, email, password } = input.data;
  try {
    const user = await authService.register(name, email, password);
    return res.status(201).json({ accessToken: authService.token(user.id), user: toUserResponse(user) } satisfies AuthResponse);
  } catch (error) {
    if (error instanceof Prisma.PrismaClientKnownRequestError && error.code === 'P2002') {
      return res.status(409).json({ error: 'Email is already registered' } satisfies ErrorResponse);
    }
    return next(error);
  }
}

/**
 * POST /auth/login { email, password }
 * Validasi -> cocokkan email + password -> salah: 401, benar: balas accessToken + data user.
 * Logout tidak punya endpoint: aplikasi cukup menghapus token dari HP.
 */
export async function login(req: Request, res: Response, next: NextFunction) {
  const input = credentials.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    const user = await authService.login(input.data.email, input.data.password);
    if (!user) {
      return res.status(401).json({ error: 'Invalid email or password' } satisfies ErrorResponse);
    }
    return res.json({ accessToken: authService.token(user.id), user: toUserResponse(user) } satisfies AuthResponse);
  } catch (error) {
    return next(error);
  }
}

// GET /auth/me (butuh token) -> data akun yang sedang login
export async function me(_req: Request, res: Response, next: NextFunction) {
  try {
    const user = await authService.get(res.locals.userId);
    if (!user) {
      return res.status(401).json({ error: 'Account not found' } satisfies ErrorResponse);
    }
    return res.json(toUserResponse(user));
  } catch (error) {
    return next(error);
  }
}
