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
