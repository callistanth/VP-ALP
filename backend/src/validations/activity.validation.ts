import { z } from 'zod';

// Tanggal dikirim dari HP dalam format YYYY-MM-DD (tanggal lokal HP, bukan UTC)
export const activity = z.object({
  date: z.iso.date({ error: 'date must use YYYY-MM-DD format, e.g. 2026-12-16' }),
}).strict();
