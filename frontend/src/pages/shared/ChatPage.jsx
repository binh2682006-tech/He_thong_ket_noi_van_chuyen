import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { tinNhanApi } from '../../api/tinNhanApi';
import { useAuth } from '../../context/AuthContext';

export default function ChatPage() {
  const { user } = useAuth();
  const [params] = useSearchParams();
  const [conversations, setConversations] = useState([]);
  const [active, setActive] = useState(() => {
    const maBD = params.get('maBD');
    const maBG = params.get('maBG');
    const doiTacId = params.get('doiTacId');
    return maBD && doiTacId ? { maBD: Number(maBD), maBG: maBG ? Number(maBG) : null, doiTacId: Number(doiTacId) } : null;
  });
  const [messages, setMessages] = useState([]);
  const [text, setText] = useState('');

  useEffect(() => {
    tinNhanApi.getConversations().then((list) => setConversations(list || [])).catch(() => {});
  }, []);

  useEffect(() => {
    if (!active) return;
    const load = () => {
      tinNhanApi.getMessages(active).then((res) => setMessages(res || [])).catch(() => {});
    };
    load();
    const t = setInterval(load, 3000);
    return () => clearInterval(t);
  }, [active]);

  const handleSend = async (e) => {
    e.preventDefault();
    if (!text.trim() || !active) return;
    await tinNhanApi.send({
      maBD: active.maBD,
      maBG: active.maBG,
      maNguoiNhan: active.doiTacId,
      noiDung: text.trim(),
    });
    setText('');
    const updated = await tinNhanApi.getMessages(active);
    setMessages(updated || []);
  };

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold text-slate-800">Chat thương lượng 1-1 (MH09)</h1>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4 h-[520px]">
        <div className="bg-white rounded-xl border border-slate-200 overflow-y-auto divide-y">
          {conversations.map((c, idx) => (
            <button
              key={idx}
              onClick={() => setActive({ maBD: c.maBD, maBG: c.maBG, doiTacId: c.doiTacId })}
              className="w-full text-left p-3 hover:bg-slate-50"
            >
              <div className="font-semibold text-sm">{c.tenDoiTac} — Đơn #{c.maBD}</div>
              <div className="text-xs text-slate-500 truncate">{c.tinNhanCuoi}</div>
            </button>
          ))}
          {conversations.length === 0 && <div className="p-4 text-sm text-slate-400">Chưa có hội thoại nào</div>}
        </div>

        <div className="md:col-span-2 bg-white rounded-xl border border-slate-200 flex flex-col">
          <div className="flex-1 p-4 overflow-y-auto space-y-2">
            {messages.map((m) => {
              const isMe = m.maNguoiGui === user?.maTK;
              return (
                <div key={m.maTN} className={`flex ${isMe ? 'justify-end' : 'justify-start'}`}>
                  <div className={`max-w-xs px-3 py-2 rounded-xl text-sm ${isMe ? 'bg-blue-600 text-white' : 'bg-slate-100 text-slate-800'}`}>
                    {m.noiDung}
                  </div>
                </div>
              );
            })}
          </div>
          <form onSubmit={handleSend} className="p-3 border-t flex gap-2">
            <input
              value={text}
              onChange={(e) => setText(e.target.value)}
              placeholder="Nhập tin nhắn thương lượng..."
              className="flex-1 border rounded-lg px-3 py-2 text-sm"
            />
            <button className="px-4 py-2 bg-blue-600 text-white rounded-lg text-sm font-semibold">Gửi</button>
          </form>
        </div>
      </div>
    </div>
  );
}
