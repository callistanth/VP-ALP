import { z } from 'zod';
import { requiredText } from './common.validation';

// Deadline dikirim Android dalam format ISO UTC, mis. 2026-12-10T16:59:00Z
const deadline = z.iso.datetime({ error: 'deadline must use ISO format, e.g. 2026-12-10T16:59:00Z' })
  .transform(function toDate(value) {
    return new Date(value);
  });

export const task = z.object({
  subjectId: z.number({ error: 'subjectId is required and must be a number' }).int().positive(),
  title: requiredText('title').max(80, 'title is too long (max 80 characters)'),
  deadline,
  note: z.string().max(500, 'note is too long (max 500 characters)').nullable().optional(),
}).strict();

export const updateTask = z.object({
  title: requiredText('title').max(80, 'title is too long (max 80 characters)'),
  deadline,
  note: z.string().max(500, 'note is too long (max 500 characters)').nullable(),
  isDone: z.boolean({ error: 'isDone must be true or false' }),
  calendarEventId: z.string().nullable(),
}).partial().strict().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'Send at least one field: title, deadline, note, isDone or calendarEventId');

export const taskQuery = z.object({
  subjectId: z.coerce.number().int().positive().optional(),
});
