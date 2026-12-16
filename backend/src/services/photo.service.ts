import { prisma } from '../prisma';

// Pemilik foto: tugas, catatan, atau langsung folder
export type PhotoOwner = 'task' | 'note' | 'subject';

export const photoService = {
  /** id folder milik tugas / catatan / folder itu sendiri, atau null kalau tidak ada. */
  async subjectIdOf(owner: PhotoOwner, id: number): Promise<number | null> {
    if (owner === 'task') return (await prisma.task.findUnique({ where: { id } }))?.subjectId ?? null;
    if (owner === 'note') return (await prisma.note.findUnique({ where: { id } }))?.subjectId ?? null;
    return (await prisma.subject.findUnique({ where: { id } }))?.id ?? null;
  },
  /** id folder tempat sebuah foto berada. */
  async subjectIdOfPhoto(photoId: number): Promise<number | null> {
    const photo = await prisma.taskPhoto.findUnique({ where: { id: photoId }, include: { task: true, note: true } });
    if (!photo) return null;
    return photo.subjectId ?? photo.task?.subjectId ?? photo.note?.subjectId ?? null;
  },
  createMany(owner: PhotoOwner, id: number, fileNames: string[]) {
    const ownerField = owner === 'task' ? { taskId: id } : owner === 'note' ? { noteId: id } : { subjectId: id };
    return prisma.$transaction(
      fileNames.map(function create(fileName) {
        return prisma.taskPhoto.create({ data: { ...ownerField, url: `/uploads/${fileName}` } });
      }),
    );
  },
  // Semua foto di satu folder: foto saja + foto tugas + foto catatan
  listForSubject(subjectId: number) {
    return prisma.taskPhoto.findMany({
      where: { OR: [{ subjectId }, { task: { subjectId } }, { note: { subjectId } }] },
      orderBy: [{ createdAt: 'desc' }, { id: 'desc' }],
    });
  },
  remove(id: number) {
    return prisma.taskPhoto.delete({ where: { id } });
  },
};
