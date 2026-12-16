import { prisma } from '../prisma';

// Hak akses di satu folder (fitur #15)
export type Role = 'owner' | 'editor' | 'viewer';

/** Peran user di folder, atau null kalau bukan anggota. */
export async function roleIn(userId: number, subjectId: number): Promise<Role | null> {
  const member = await prisma.subjectMember.findUnique({ where: { subjectId_userId: { subjectId, userId } } });
  return (member?.role as Role | undefined) ?? null;
}

/** Boleh menambah / mengubah isi folder: pemilik dan "Bisa menambah". */
export function canWrite(role: Role | null): boolean {
  return role === 'owner' || role === 'editor';
}

/** Filter Prisma: hanya data di folder tempat user jadi anggota. */
export function memberOf(userId: number) {
  return { members: { some: { userId } } };
}
