import 'dotenv/config';
import app from './app';

if (!process.env.JWT_SECRET) {
  throw new Error('JWT_SECRET is required (isi di file .env)');
}
const port = Number(process.env.PORT ?? 3000);
if (!Number.isInteger(port) || port < 1 || port > 65535) {
  throw new Error('PORT must be an integer between 1 and 65535');
}

// '0.0.0.0' supaya HP asli di Wi-Fi yang sama bisa mengakses laptop
const server = app.listen(port, '0.0.0.0', function onListening() {
  console.log(`StudyFolder API listening on http://localhost:${port}`);
});

server.on('error', function onServerError(error: NodeJS.ErrnoException) {
  if (error.code === 'EADDRINUSE') {
    console.error(`Port ${port} is already used by another program. Stop that server (Ctrl+C in its terminal) or change PORT in .env.`);
    process.exit(1);
  }
  throw error;
});
