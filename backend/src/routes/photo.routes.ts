import { Router } from 'express';
import * as controller from '../controllers/photo.controller';
import { authenticate } from '../middleware/auth';
import { upload } from '../middleware/upload';

const router = Router();
// multipart, field "photos", maksimal 10 file
router.post('/tasks/:id/photos', authenticate, upload.array('photos', 10), controller.uploadForTask);
router.post('/notes/:id/photos', authenticate, upload.array('photos', 10), controller.uploadForNote);
router.post('/subjects/:id/photos', authenticate, upload.array('photos', 10), controller.uploadForSubject);
router.get('/subjects/:id/photos', authenticate, controller.listForSubject);
router.delete('/photos/:id', authenticate, controller.remove);

export default router;
