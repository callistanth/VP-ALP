import { prisma } from '../prisma';
import type { z } from 'zod';
import type { note, updateNote } from '../validations/note.validation';

// Setiap catatan dikirim bersama foto lampirannya
const withPhotos = { photos: { orderBy: { id: 'asc' as const } } };

export const noteService = {
  // Hanya catatan di folder tempat user jadi anggota
  list(userId: number, subjectId?: number) {
    return prisma.note.findMany({
      where: { subject: { members: { some: { userId } } }, ...(subjectId ? { subjectId } : {}) },
      orderBy: [{ updatedAt: 'desc' }, { id: 'desc' }],
      include: withPhotos,
    });
  },
  get(id: number) {
    return prisma.note.findUnique({ where: { id }, include: withPhotos });
  },
  create(data: z.infer<typeof note>) {
    return prisma.note.create({ data, include: withPhotos });
  },
  update(id: number, data: z.infer<typeof updateNote>) {
    return prisma.note.update({ where: { id }, data, include: withPhotos });
  },
  // URL foto dikembalikan supaya file-nya bisa dihapus dari folder uploads
  async remove(id: number) {
    const photos = await prisma.taskPhoto.findMany({ where: { noteId: id } });
    await prisma.note.delete({ where: { id } });
    return photos.map(function toUrl(photo) {
      return photo.url;
    });
  },
};
