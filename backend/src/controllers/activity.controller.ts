import { NextFunction, Request, Response } from 'express';
import { activityService as service } from '../services/activity.service';
import { activity } from '../validations/activity.validation';
import { badRequest } from './helpers';

// Hari buka aplikasi untuk streak (fitur #16, Angel)

async function dates(userId: number): Promise<string[]> {
  return (await service.list(userId)).map(function toDate(day) {
    return day.date;
  });
}

// GET /activity -> ["2026-12-14", "2026-12-15", ...]
export async function list(_req: Request, res: Response, next: NextFunction) {
  try {
    res.json(await dates(res.locals.userId));
  } catch (error) {
    next(error);
  }
}

// POST /activity { "date": "2026-12-16" } -> catat hari ini, lalu kirim semua tanggal
export async function mark(req: Request, res: Response, next: NextFunction) {
  const input = activity.safeParse(req.body);
  if (!input.success) {
    return badRequest(res, input.error);
  }
  try {
    await service.mark(res.locals.userId, input.data.date);
    return res.json(await dates(res.locals.userId));
  } catch (error) {
    return next(error);
  }
}
