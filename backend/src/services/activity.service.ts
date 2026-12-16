import { prisma } from '../prisma';

// Hari buka aplikasi, dicatat per akun
export const activityService = {
  list(userId: number) {
    return prisma.activityDay.findMany({ where: { userId }, orderBy: { date: 'asc' } });
  },
  // upsert: kalau hari itu sudah tercatat, tidak dobel
  mark(userId: number, date: string) {
    return prisma.activityDay.upsert({
      where: { userId_date: { userId, date } },
      create: { userId, date },
      update: {},
    });
  },
};
