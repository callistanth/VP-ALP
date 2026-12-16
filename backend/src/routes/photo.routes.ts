import { Router } from 'express';
import * as controller from '../controllers/photo.controller';
import { upload } from '../middleware/upload';

const router = Router();
// multipart, field "photos", maksimal 10 file
router.post('/tasks/:id/photos', upload.array('photos', 10), controller.upload);
router.delete('/photos/:id', controller.remove);

export default router;
