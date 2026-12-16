import { Router } from 'express';
import * as controller from '../controllers/activity.controller';

const router = Router();
router.get('/', controller.list);
router.post('/', controller.mark);

export default router;
