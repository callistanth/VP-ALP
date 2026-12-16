import bcrypt from 'bcryptjs';
import jwt from 'jsonwebtoken';
import { prisma } from '../prisma';

// Pola dari contoh backend dosen: password di-hash dengan bcrypt, login mengembalikan JWT.
export const authService = {
  /**
   * [CREATE] Akun baru. Password di-hash bcrypt (10 putaran) sebelum disimpan,
   * jadi password asli tidak pernah tersimpan di database.
   */
  async register(name: string, email: string, password: string) {
    const passwordHash = await bcrypt.hash(password, 10);
    return prisma.user.create({ data: { name, email, passwordHash } });
  },
  /**
   * [READ] Cari user dari email, lalu bcrypt.compare password dengan hash-nya.
   * Email tidak ada atau password salah -> null (controller membalas 401).
   */
  async login(email: string, password: string) {
    const user = await prisma.user.findUnique({ where: { email } });
    if (!user) {
      return null;
    }
    const matches = await bcrypt.compare(password, user.passwordHash);
    return matches ? user : null;
  },
  get(userId: number) {
    return prisma.user.findUnique({ where: { id: userId } });
  },
  /**
   * Buat JWT: subject = id user, berlaku 30 hari, ditandatangani JWT_SECRET dari .env.
   */
  token(userId: number) {
    const secret = process.env.JWT_SECRET;
    if (!secret) {
      throw new Error('JWT_SECRET is required');
    }
    // 30 hari supaya pengguna aplikasi tidak perlu login ulang setiap jam
    return jwt.sign({}, secret, { subject: String(userId), expiresIn: '30d', algorithm: 'HS256' });
  },
};
