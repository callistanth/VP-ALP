import bcrypt from 'bcryptjs';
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
  await prisma.$executeRawUnsafe('TRUNCATE TABLE "activity_days", "subject_members", "notes", "task_photos", "tasks", "subjects", "users" RESTART IDENTITY CASCADE');

  // Akun contoh (password semua: studyfolder123)
  const passwordHash = await bcrypt.hash('studyfolder123', 10);
  const michelle = await prisma.user.create({ data: { name: 'Michelle', email: 'michelle@studyfolder.app', passwordHash } });
  const callista = await prisma.user.create({ data: { name: 'Callista', email: 'callista@studyfolder.app', passwordHash } });
  await prisma.user.create({ data: { name: 'Angel', email: 'angel@studyfolder.app', passwordHash } });

  // Semua folder contoh milik Michelle
  const owner = { members: { create: { userId: michelle.id, role: 'owner' } } };
  const kalkulus = await prisma.subject.create({ data: { name: 'Kalkulus 1', color: 'Lime', ...owner } });
  const basisData = await prisma.subject.create({ data: { name: 'Basis Data', color: 'Pink', ...owner } });
  const mobile = await prisma.subject.create({ data: { name: 'Pemrograman Mobile', color: 'Lavender', ...owner } });
  const inggris = await prisma.subject.create({ data: { name: 'Bahasa Inggris', color: 'Yellow', ...owner } });

  // createdAt dan doneAt dibuat mundur beberapa hari supaya streak di layar Progres langsung terisi
  // Contoh bagikan folder: Basis Data punya kode undangan, dan Callista sudah gabung (bisa menambah)
  await prisma.subject.update({ where: { id: basisData.id }, data: { inviteCode: 'BASDAT', shareRole: 'editor' } });
  await prisma.subjectMember.create({ data: { subjectId: basisData.id, userId: callista.id, role: 'editor' } });

  await prisma.task.createMany({
    data: [
      { subjectId: basisData.id, title: 'Laporan Praktikum ERD', deadline: at(0, 7, 0), createdAt: at(-3, 10, 0) },
      { subjectId: kalkulus.id, title: 'Latihan Integral Bab 3', deadline: at(0, 23, 59), note: 'Nomor ganjil saja', createdAt: at(-2, 19, 0) },
      { subjectId: inggris.id, title: 'Essay Opinion Writing', deadline: at(1, 21, 0), createdAt: at(-1, 15, 0) },
      { subjectId: mobile.id, title: 'UI Mockup Aplikasi', deadline: at(3, 10, 0), createdAt: at(0, 8, 0) },
      { subjectId: inggris.id, title: 'Vocab Unit 5', deadline: at(9, 8, 0), createdAt: at(0, 9, 0) },
      { subjectId: kalkulus.id, title: 'Kuis Limit', deadline: at(-2, 9, 0), isDone: true, createdAt: at(-4, 9, 0), doneAt: at(-3, 20, 0) },
    ],
  });

  await prisma.note.createMany({
    data: [
      { subjectId: kalkulus.id, title: 'Rumus turunan dasar', content: 'd/dx x^n = n x^(n-1)\nd/dx sin x = cos x\nd/dx cos x = -sin x', createdAt: at(-2, 20, 0) },
      { subjectId: basisData.id, title: 'Normalisasi', content: '1NF: atribut atomik\n2NF: tidak ada ketergantungan parsial\n3NF: tidak ada ketergantungan transitif', createdAt: at(-1, 16, 0) },
      { subjectId: mobile.id, title: 'Ide fitur', content: 'Kamera, folder warna-warni, pengingat deadline', createdAt: at(0, 10, 0) },
    ],
  });

  // Hari buka aplikasi 2 hari terakhir (streak)
  const day = function day(back: number) {
    const date = at(-back, 12, 0);
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const dd = String(date.getDate()).padStart(2, '0');
    return `${date.getFullYear()}-${month}-${dd}`;
  };
  await prisma.activityDay.createMany({ data: [{ userId: michelle.id, date: day(2) }, { userId: michelle.id, date: day(1) }] });

  console.log('Seed selesai: 3 akun (password studyfolder123), 4 folder, 6 tugas, 3 catatan');
}

main()
  .catch(function onError(error) {
    console.error(error);
    process.exit(1);
  })
  .finally(function onFinally() {
    return prisma.$disconnect();
  });
