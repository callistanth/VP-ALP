import { Prisma } from '@prisma/client';
import { ErrorRequestHandler, Request } from 'express';
import multer from 'multer';
import { ErrorResponse } from '../models/error.response';

// Nama resource diambil dari URL (/subjects/..., /tasks/... atau /photos/...)
function resourceName(req: Request): string {
  if (req.originalUrl.startsWith('/subjects')) return 'Subject';
  if (req.originalUrl.startsWith('/photos')) return 'Photo';
  if (req.originalUrl.startsWith('/notes')) return 'Note';
  return 'Task';
}

export const errorHandler: ErrorRequestHandler = function errorHandler(error, req, res, _next) {
  if (error instanceof Prisma.PrismaClientKnownRequestError) {
    if (error.code === 'P2025') {
      res.status(404).json({ error: `${resourceName(req)} not found` } satisfies ErrorResponse);
      return;
    }
    if (error.code === 'P2003') {
      res.status(400).json({ error: 'Related data does not exist (check subjectId)' } satisfies ErrorResponse);
      return;
    }
  }
  // Database mati / DATABASE_URL salah
  if (error instanceof Prisma.PrismaClientInitializationError) {
    console.error(error.message);
    res.status(503).json({ error: 'Database is not available, check that PostgreSQL is running and DATABASE_URL is correct' } satisfies ErrorResponse);
    return;
  }
  // Error dari multer, mis. foto lebih dari 10 MB
  if (error instanceof multer.MulterError) {
    res.status(400).json({ error: `Upload failed: ${error.message}` } satisfies ErrorResponse);
    return;
  }
  if (error instanceof SyntaxError && 'body' in error) {
    res.status(400).json({ error: 'Invalid JSON body' } satisfies ErrorResponse);
    return;
  }
  if (error?.type === 'entity.too.large') {
    res.status(413).json({ error: 'Request body is too large' } satisfies ErrorResponse);
    return;
  }
  console.error(error);
  res.status(500).json({ error: 'Internal server error' } satisfies ErrorResponse);
};
