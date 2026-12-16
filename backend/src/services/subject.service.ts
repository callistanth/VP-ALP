import { prisma } from '../prisma';
import type { z } from 'zod';
import type { subject, updateSubject } from '../validations/subject.validation';

export const subjectService = {
  list() {
    return prisma.subject.findMany({ orderBy: { id: 'asc' } });
  },
  get(id: number) {
    return prisma.subject.findUnique({ where: { id } });
  },
  create(data: z.infer<typeof subject>) {
    return prisma.subject.create({ data });
  },
  update(id: number, data: z.infer<typeof updateSubject>) {
    return prisma.subject.update({ where: { id }, data });
  },
  // Tugas dan foto ikut terhapus (onDelete: Cascade). URL foto dikembalikan supaya file-nya bisa dihapus.
  async remove(id: number) {
    const photos = await prisma.taskPhoto.findMany({ where: { task: { subjectId: id } } });
    await prisma.subject.delete({ where: { id } });
    return photos.map(function toUrl(photo) {
      return photo.url;
    });
  },
};
