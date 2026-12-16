/*
  Warnings:

  - A unique constraint covering the columns `[invite_code]` on the table `subjects` will be added. If there are existing duplicate values, this will fail.

*/
-- AlterTable
ALTER TABLE "subjects" ADD COLUMN     "invite_code" TEXT,
ADD COLUMN     "share_role" TEXT NOT NULL DEFAULT 'editor';

-- AlterTable
ALTER TABLE "task_photos" ADD COLUMN     "note_id" INTEGER,
ADD COLUMN     "subject_id" INTEGER,
ALTER COLUMN "task_id" DROP NOT NULL;

-- CreateTable
CREATE TABLE "users" (
    "id" SERIAL NOT NULL,
    "name" TEXT NOT NULL,
    "email" TEXT NOT NULL,
    "password_hash" TEXT NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "users_pkey" PRIMARY KEY ("id")
);

-- CreateTable
CREATE TABLE "subject_members" (
    "subject_id" INTEGER NOT NULL,
    "user_id" INTEGER NOT NULL,
    "role" TEXT NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "subject_members_pkey" PRIMARY KEY ("subject_id","user_id")
);

-- CreateTable
CREATE TABLE "activity_days" (
    "user_id" INTEGER NOT NULL,
    "date" TEXT NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "activity_days_pkey" PRIMARY KEY ("user_id","date")
);

-- CreateIndex
CREATE UNIQUE INDEX "users_email_key" ON "users"("email");

-- CreateIndex
CREATE INDEX "subject_members_user_id_idx" ON "subject_members"("user_id");

-- CreateIndex
CREATE UNIQUE INDEX "subjects_invite_code_key" ON "subjects"("invite_code");

-- CreateIndex
CREATE INDEX "task_photos_note_id_idx" ON "task_photos"("note_id");

-- CreateIndex
CREATE INDEX "task_photos_subject_id_idx" ON "task_photos"("subject_id");

-- AddForeignKey
ALTER TABLE "task_photos" ADD CONSTRAINT "task_photos_note_id_fkey" FOREIGN KEY ("note_id") REFERENCES "notes"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "task_photos" ADD CONSTRAINT "task_photos_subject_id_fkey" FOREIGN KEY ("subject_id") REFERENCES "subjects"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "subject_members" ADD CONSTRAINT "subject_members_subject_id_fkey" FOREIGN KEY ("subject_id") REFERENCES "subjects"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "subject_members" ADD CONSTRAINT "subject_members_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "users"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "activity_days" ADD CONSTRAINT "activity_days_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "users"("id") ON DELETE CASCADE ON UPDATE CASCADE;
