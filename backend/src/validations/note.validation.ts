import { z } from 'zod';
import { requiredText } from './common.validation';

export const note = z.object({
  subjectId: z.number({ error: 'subjectId is required and must be a number' }).int().positive(),
  title: requiredText('title').max(80, 'title is too long (max 80 characters)'),
  content: z.string({ error: 'content must be text' }).max(5000, 'content is too long (max 5000 characters)'),
}).strict();
export const updateNote = note.partial().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'Send at least one field: subjectId, title or content');

export const noteQuery = z.object({
  subjectId: z.coerce.number().int().positive().optional(),
});
