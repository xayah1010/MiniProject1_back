import { getToken, clearToken, apiFetch } from '/js/api.js';

if (!getToken()) location.href = '/html/login.html';

const $ = (s) => document.querySelector(s);
const listEl = $('#list');
const msg = (t) => $('#msg').textContent = t || '';

$('#logoutBtn').onclick = () => { clearToken(); location.href='/html/login.html'; };
$('#refreshBtn').onclick = load;
$('#saveBtn').onclick = save;

// 페이지 진입 시 날짜 기본값을 오늘로 설정
(function initDate() {
  const dateEl = $('#date');
  if (dateEl && !dateEl.value) {
    dateEl.value = new Date().toISOString().slice(0, 10);
  }
})();

// 저장
async function save(){
  msg('');
  const content = $('#content').value.trim();
  const dateEl = $('#date');
  let date = dateEl?.value || '';

  if (!content) return msg('내용을 입력해 주세요.');
  if (!date) date = new Date().toISOString().slice(0,10); // 기본: 오늘

  try{
    await apiFetch('/api/diaries', {
      method:'POST',
      body: JSON.stringify({ content, writtenDate: date })
    });
    $('#content').value = '';
    await load();
    msg('저장 완료! (AI 분석 포함)');
  }catch(e){ msg('저장 실패: '+e.message); }
}

// 삭제
async function remove(id){
  if (!confirm('삭제할까요?')) return;
  try{
    await apiFetch(`/api/diaries/${id}`, { method:'DELETE' });
    await load();
  }catch(e){ alert('삭제 실패: '+e.message); }
}

function sentimentPill(sent){
  const cls = sent === 'POS' ? 'tag tag--pos'
           : sent === 'NEU' ? 'tag tag--neu'
           : sent === 'NEG' ? 'tag tag--neg'
           : 'tag tag--na';
  const label = sent || 'N/A';
  const title = sent === 'POS' ? '긍정'
              : sent === 'NEU' ? '중립'
              : sent === 'NEG' ? '부정'
              : '분석 없음';
  return `<span class="${cls}" title="${title}">${label}</span>`;
}

// 렌더
function render(items){
  listEl.innerHTML = '';
  if (!items.length){
    listEl.innerHTML = '<div class="muted">작성된 일기가 없습니다.</div>';
    return;
  }
  for (const it of items){
    const li = document.createElement('div');
    li.className = 'row';
    const sent = it.analysis?.sentiment ?? null;
    li.innerHTML = `
      <header>
        <div class="meta">${it.date}</div>
        <div class="actions">
          <button data-id="${it.id}" class="del">삭제</button>
        </div>
      </header>
      <div style="margin-top:6px;white-space:pre-wrap">${it.content}</div>
      <div class="meta" style="margin-top:8px">감정: ${sentimentPill(sent)}</div>
    `;
    listEl.appendChild(li);
  }
  listEl.querySelectorAll('.del').forEach(btn => {
    btn.addEventListener('click', () => remove(btn.dataset.id));
  });
}

// 조회
async function load(){
  try{
    const yyyyMM = new Date().toISOString().slice(0,7);
    const items = await apiFetch(`/api/diaries?month=${yyyyMM}`);
    render(items);
  }catch(e){ msg('조회 실패: '+e.message); }
}

load();
