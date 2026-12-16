import { z } from 'zod';

export const idParam = z.coerce.number({ error: 'must be a number' }).int('must be a whole number').positive('must be greater than 0');

export function requiredText(field: string) {
  return z.string({ error: `${field} is required and must be text` }).trim().min(1, `${field} cannot be empty`);
}
