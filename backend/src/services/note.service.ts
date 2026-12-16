import { prisma } from '../prisma';
import type { z } from 'zod';
import type { note, updateNote } from '../validations/note.validation';

export const noteService = {
  list(subjectId?: number) {
    return prisma.note.findMany({
      where: subjectId ? { subjectId } : {},
      orderBy: [{ updatedAt: 'desc' }, { id: 'desc' }],
    });
  },
  get(id: number) {
    return prisma.note.findUnique({ where: { id } });
  },
  create(data: z.infer<typeof note>) {
    return prisma.note.create({ data });
  },
  update(id: number, data: z.infer<typeof updateNote>) {
    return prisma.note.update({ where: { id }, data });
  },
  remove(id: number) {
    return prisma.note.delete({ where: { id } });
  },
};
