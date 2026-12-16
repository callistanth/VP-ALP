import { z } from 'zod';
import { requiredText } from './common.validation';

export const credentials = z.object({
  email: z.string().trim().email('email is not valid').max(254).toLowerCase(),
  password: z.string().min(1, 'password is required'),
}).strict();

export const registration = credentials.extend({
  name: requiredText('name').max(50, 'name is too long (max 50 characters)'),
  password: z.string().min(8, 'password must be at least 8 characters'),
});
