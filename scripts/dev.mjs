// npm run dev — API 서버(3000)와 화면(5173)을 함께 띄운다. Ctrl+C 로 둘 다 끝난다.
import { spawn } from 'node:child_process';

const win = process.platform === 'win32';
const procs = [
  spawn(win ? 'gradlew.bat' : './gradlew', ['bootRun'], { stdio: 'inherit', shell: win }),
  spawn('npm', ['run', 'dev:web'], { stdio: 'inherit', shell: win }),
];
const stop = () => procs.forEach((p) => p.kill());
process.on('SIGINT', stop);
process.on('SIGTERM', stop);
procs.forEach((p) => p.on('exit', (code) => { if (code) stop(); }));
