import { z } from 'zod';
import { requiredText } from './common.validation';

export const COLORS = ['Lime', 'Pink', 'Lavender', 'Yellow'] as const;

export const subject = z.object({
  name: requiredText('name').max(100, 'name is too long (max 100 characters)'),
  color: z.enum(COLORS, { error: `color must be one of ${COLORS.join(', ')}` }),
}).strict();
export const updateSubject = subject.partial().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'Send at least one field: name or color');

// Bagikan folder (fitur #15): pemilik memilih akses teman
export const share = z.object({
  role: z.enum(['viewer', 'editor'], { error: 'role must be viewer (bisa lihat) or editor (bisa menambah)' }),
}).strict();

export const join = z.object({
  code: z.string({ error: 'code is required' }).trim().min(4, 'code is too short').max(12).toUpperCase(),
}).strict();
