import { randomInt } from 'node:crypto';
import { prisma } from '../prisma';
import type { z } from 'zod';
import type { subject, updateSubject } from '../validations/subject.validation';
import { memberOf, Role } from './access.service';

const withMembers = { members: true };

// Huruf yang mudah dibaca (tanpa O/0, I/1)
const CODE_CHARS = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
function newCode(): string {
  let code = '';
  for (let i = 0; i < 6; i++) code += CODE_CHARS[randomInt(CODE_CHARS.length)];
  return code;
}

export const subjectService = {
  /**
   * [READ] memberOf(userId) = filter "folder yang anggotanya ada user ini".
   */
  list(userId: number) {
    return prisma.subject.findMany({ where: memberOf(userId), orderBy: { id: 'asc' }, include: withMembers });
  },
  get(id: number) {
    return prisma.subject.findUnique({ where: { id }, include: withMembers });
  },
  /**
   * [CREATE] Satu query membuat folder SEKALIGUS baris SubjectMember dengan role 'owner'
   * (nested create), jadi pembuat folder otomatis jadi pemiliknya.
   */
  create(userId: number, data: z.infer<typeof subject>) {
    return prisma.subject.create({
      data: { ...data, members: { create: { userId, role: 'owner' } } },
      include: withMembers,
    });
  },
  update(id: number, data: z.infer<typeof updateSubject>) {
    return prisma.subject.update({ where: { id }, data, include: withMembers });
  },
  // Tugas, catatan, dan foto ikut terhapus (onDelete: Cascade). URL foto dikembalikan supaya file-nya bisa dihapus.
  async remove(id: number) {
    const photos = await prisma.taskPhoto.findMany({
      where: { OR: [{ subjectId: id }, { task: { subjectId: id } }, { note: { subjectId: id } }] },
    });
    await prisma.subject.delete({ where: { id } });
    return photos.map(function toUrl(photo) {
      return photo.url;
    });
  },

  // ---------- Bagikan folder (fitur #15) ----------
  /**
   * Buat kode unik: acak 6 huruf dari CODE_CHARS, cek belum dipakai folder lain
   * (maksimal 5 percobaan), lalu simpan kode + peran ke folder.
   */
  async createInvite(id: number, role: Role) {
    // Ulangi kalau kebetulan kodenya sudah dipakai folder lain
    for (let attempt = 0; attempt < 5; attempt++) {
      const code = newCode();
      const used = await prisma.subject.findUnique({ where: { inviteCode: code } });
      if (!used) {
        return prisma.subject.update({ where: { id }, data: { inviteCode: code, shareRole: role }, include: withMembers });
      }
    }
    throw new Error('Could not create a unique invite code');
  },
  removeInvite(id: number) {
    return prisma.subject.update({ where: { id }, data: { inviteCode: null }, include: withMembers });
  },
  findByCode(code: string) {
    return prisma.subject.findUnique({ where: { inviteCode: code } });
  },
  /**
   * Tambah user ke anggota folder. upsert: kalau sudah anggota, perannya tidak diubah
   * (memasukkan kode yang sama dua kali tetap aman).
   */
  async join(subjectId: number, userId: number, role: string) {
    await prisma.subjectMember.upsert({
      where: { subjectId_userId: { subjectId, userId } },
      create: { subjectId, userId, role },
      update: {},
    });
    return prisma.subject.findUniqueOrThrow({ where: { id: subjectId }, include: withMembers });
  },
  members(subjectId: number) {
    return prisma.subjectMember.findMany({ where: { subjectId }, include: { user: true }, orderBy: { createdAt: 'asc' } });
  },
  leave(subjectId: number, userId: number) {
    return prisma.subjectMember.delete({ where: { subjectId_userId: { subjectId, userId } } });
  },
};
