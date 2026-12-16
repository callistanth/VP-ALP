import { prisma } from '../prisma';

export const photoService = {
  taskExists(taskId: number) {
    return prisma.task.findUnique({ where: { id: taskId } });
  },
  createMany(taskId: number, fileNames: string[]) {
    return prisma.$transaction(
      fileNames.map(function create(fileName) {
        return prisma.taskPhoto.create({ data: { taskId, url: `/uploads/${fileName}` } });
      }),
    );
  },
  remove(id: number) {
    return prisma.taskPhoto.delete({ where: { id } });
  },
};
