import cors from 'cors';
import express, { Request, Response } from 'express';
import { errorHandler } from './middleware/error-handler';
import { requireJson } from './middleware/require-json';
import { UPLOAD_DIR } from './middleware/upload';
import photoRoutes from './routes/photo.routes';
import subjectRoutes from './routes/subject.routes';
import { authenticate } from './middleware/auth';
import activityRoutes from './routes/activity.routes';
import authRoutes from './routes/auth.routes';
import noteRoutes from './routes/note.routes';
import taskRoutes from './routes/task.routes';
import { ErrorResponse } from './models/error.response';

const app = express();

app.use(cors());
app.use(requireJson);
app.use(express.json({ limit: '100kb' }));
// File foto bisa dibuka lewat http://<ip-laptop>:3000/uploads/<nama-file>
app.use('/uploads', express.static(UPLOAD_DIR));
app.get('/', function root(_req: Request, res: Response) {
  res.json({ message: 'StudyFolder API is running' });
});
app.use('/auth', authRoutes); // Angel: daftar, masuk
// Semua route di bawah ini butuh login (header Authorization: Bearer <token>)
app.use('/subjects', authenticate, subjectRoutes); // Callista
app.use('/tasks', authenticate, taskRoutes); // Angel
app.use('/notes', authenticate, noteRoutes); // Michelle: catatan teks
app.use('/activity', authenticate, activityRoutes); // Angel: hari buka aplikasi untuk streak
app.use('/', photoRoutes); // Michelle: foto tugas, catatan, folder (authenticate dipasang di tiap route)
app.use(function notFound(_req: Request, res: Response) {
  res.status(404).json({ error: 'Route not found' } satisfies ErrorResponse);
});

app.use(errorHandler);

export default app;
