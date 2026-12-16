import { PrismaClient } from '@prisma/client';

const prisma = new PrismaClient();

// Waktu relatif dari sekarang, supaya Beranda selalu punya tugas "Hari ini", "Minggu ini", dst.
function at(days: number, hour: number, minute: number): Date {
  const date = new Date();
  date.setDate(date.getDate() + days);
  date.setHours(hour, minute, 0, 0);
  return date;
}

async function main() {
  // Kosongkan tabel dan reset auto-increment supaya ID selalu mulai dari 1
  await prisma.$executeRawUnsafe('TRUNCATE TABLE "task_photos", "tasks", "subjects" RESTART IDENTITY CASCADE');

  const kalkulus = await prisma.subject.create({ data: { name: 'Kalkulus 1', color: 'Lime' } });
  const basisData = await prisma.subject.create({ data: { name: 'Basis Data', color: 'Pink' } });
  const mobile = await prisma.subject.create({ data: { name: 'Pemrograman Mobile', color: 'Lavender' } });
  const inggris = await prisma.subject.create({ data: { name: 'Bahasa Inggris', color: 'Yellow' } });

  await prisma.task.createMany({
    data: [
      { subjectId: basisData.id, title: 'Laporan Praktikum ERD', deadline: at(0, 7, 0) },
      { subjectId: kalkulus.id, title: 'Latihan Integral Bab 3', deadline: at(0, 23, 59), note: 'Nomor ganjil saja' },
      { subjectId: inggris.id, title: 'Essay Opinion Writing', deadline: at(1, 21, 0) },
      { subjectId: mobile.id, title: 'UI Mockup Aplikasi', deadline: at(3, 10, 0) },
      { subjectId: inggris.id, title: 'Vocab Unit 5', deadline: at(9, 8, 0) },
      { subjectId: kalkulus.id, title: 'Kuis Limit', deadline: at(-2, 9, 0), isDone: true },
    ],
  });

  console.log('Seed selesai: 4 folder, 6 tugas');
}

main()
  .catch(function onError(error) {
    console.error(error);
    process.exit(1);
  })
  .finally(function onFinally() {
    return prisma.$disconnect();
  });
