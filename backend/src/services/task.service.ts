import { prisma } from '../prisma';
import type { z } from 'zod';
import type { task, updateTask } from '../validations/task.validation';

// Setiap tugas dikirim bersama daftar fotonya
const withPhotos = { photos: { orderBy: { id: 'asc' as const } } };

export const taskService = {
  // Hanya tugas di folder tempat user jadi anggota
  list(userId: number, subjectId?: number) {
    return prisma.task.findMany({
      where: { subject: { members: { some: { userId } } }, ...(subjectId ? { subjectId } : {}) },
      orderBy: [{ deadline: 'asc' }, { id: 'asc' }],
      include: withPhotos,
    });
  },
  get(id: number) {
    return prisma.task.findUnique({ where: { id }, include: withPhotos });
  },
  create(data: z.infer<typeof task>) {
    return prisma.task.create({ data, include: withPhotos });
  },
  update(id: number, data: z.infer<typeof updateTask>) {
    // Saat dicentang, simpan waktunya (dipakai streak dan XP). Saat batal centang, kosongkan lagi.
    const doneAt = data.isDone === undefined ? {} : { doneAt: data.isDone ? new Date() : null };
    return prisma.task.update({ where: { id }, data: { ...data, ...doneAt }, include: withPhotos });
  },
  // URL foto dikembalikan supaya file-nya bisa dihapus dari folder uploads
  async remove(id: number) {
    const photos = await prisma.taskPhoto.findMany({ where: { taskId: id } });
    await prisma.task.delete({ where: { id } });
    return photos.map(function toUrl(photo) {
      return photo.url;
    });
  },
};
