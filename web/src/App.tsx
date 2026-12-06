import { useEffect, useState, type FormEvent } from 'react';

type Status = 'todo' | 'doing' | 'done';
interface Task {
  id: number;
  title: string;
  due?: string;
  status: Status;
  // 마감일 판정은 서버가 계산한다 — 마감 알림 메일(notify)과 같은 마감일 판정을 쓴다.
  daysLeft?: number;
  overdue: boolean;
}

const STATUS_LABEL: Record<Status, string> = { todo: '할 일', doing: '진행 중', done: '완료' };

export function App() {
  const [tasks, setTasks] = useState<Task[]>([]);
  const [title, setTitle] = useState('');
  const [due, setDue] = useState('');
  const [error, setError] = useState('');

  async function load() {
    const res = await fetch('/api/tasks');
    setTasks(await res.json());
  }

  useEffect(() => {
    load();
  }, []);

  async function add(e: FormEvent) {
    e.preventDefault();
    setError('');
    const res = await fetch('/api/tasks', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title, due: due || undefined }),
    });
    if (!res.ok) {
      setError((await res.json()).error ?? '저장하지 못했습니다');
      return;
    }
    setTitle('');
    setDue('');
    load();
  }

  async function changeStatus(id: number, status: Status) {
    await fetch(`/api/tasks/${id}/status`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status }),
    });
    load();
  }

  return (
    <main>
      <h1>할 일 게시판</h1>
      <form onSubmit={add}>
        <input value={title} onChange={(e) => setTitle(e.target.value)} placeholder="제목 (1~100자)" />
        <input type="date" value={due} onChange={(e) => setDue(e.target.value)} />
        <button type="submit">추가</button>
      </form>
      {error && <p className="error">{error}</p>}
      <ul>
        {tasks.map((t) => (
          <li key={t.id}>
            <span className="title">{t.title}</span>
            <span className="due">
              {t.due ? `${t.due} (D${formatLeft(t.daysLeft ?? 0)})` : '마감일 없음'}
            </span>
            {t.overdue && <span className="badge">기한 지남</span>}
            <select value={t.status} onChange={(e) => changeStatus(t.id, e.target.value as Status)}>
              {(Object.keys(STATUS_LABEL) as Status[]).map((s) => (
                <option key={s} value={s}>
                  {STATUS_LABEL[s]}
                </option>
              ))}
            </select>
          </li>
        ))}
      </ul>
    </main>
  );
}

function formatLeft(n: number): string {
  if (n === 0) return '-day';
  return n > 0 ? `-${n}` : `+${-n}`;
}
