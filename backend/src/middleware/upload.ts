import fs from 'fs';
import multer from 'multer';
import path from 'path';

// Folder penyimpanan foto: backend/uploads
export const UPLOAD_DIR = path.join(__dirname, '..', '..', 'uploads');
fs.mkdirSync(UPLOAD_DIR, { recursive: true });

// BELUM DIAJARKAN: multer = middleware untuk menerima file dari form multipart
// (dikirim Retrofit dengan @Multipart dari Android)
export const upload = multer({
  storage: multer.diskStorage({
    destination: UPLOAD_DIR,
    filename: function fileName(_req, file, callback) {
      const ext = path.extname(file.originalname) || '.jpg';
      callback(null, `${Date.now()}-${Math.round(Math.random() * 1e6)}${ext}`);
    },
  }),
  limits: { fileSize: 10 * 1024 * 1024 }, // maksimal 10 MB per foto
  fileFilter: function onlyImages(_req, file, callback) {
    callback(null, file.mimetype.startsWith('image/'));
  },
});

// Hapus file foto dari folder uploads. File yang sudah tidak ada diabaikan.
export async function removePhotoFiles(urls: string[]): Promise<void> {
  for (const url of urls) {
    await fs.promises.rm(path.join(UPLOAD_DIR, path.basename(url)), { force: true });
  }
}
