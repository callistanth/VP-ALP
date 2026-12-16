import { Router } from 'express';
import * as controller from '../controllers/subject.controller';

const router = Router();
router.get('/', controller.list);
router.post('/', controller.create);
router.post('/join', controller.joinByCode); // gabung pakai kode
router.get('/:id', controller.get);
router.patch('/:id', controller.update);
router.delete('/:id', controller.remove);
router.post('/:id/share', controller.createInvite);
router.delete('/:id/share', controller.removeInvite);
router.get('/:id/members', controller.members);
router.delete('/:id/members/me', controller.leave);

export default router;
