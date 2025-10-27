import { getToken, clearToken, apiFetch } from '/js/api.js';

if (!getToken()) location.href = '/html/login.html';

const monthPicker = document.getElementById('monthPicker');
const msg = (t) => document.getElementById('msg').textContent = t || '';

document.getElementById('logoutBtn').onclick = () => { clearToken(); location.href='/html/login.html'; };
document.getElementById('loadBtn').onclick = () => loadStats();

monthPicker.value = new Date().toISOString().slice(0,7);

let pieChart;

// 원형 차트
function renderPie(summary){
  const counts = { POS:0, NEU:0, NEG:0 };
  (summary||[]).forEach(s => { counts[s.sentiment] = Number(s.cnt)||0; });
  const total = counts.POS + counts.NEU + counts.NEG;
  document.getElementById('pieHint').textContent = total ? `총 ${total}건` : '데이터가 없습니다.';

  const cfg = {
    type: 'doughnut',
    data: {
      labels: ['긍정(POS)','중립(NEU)','부정(NEG)'],
      datasets: [{ data: [counts.POS, counts.NEU, counts.NEG] }]
    },
    options: {
		responsive:true,
		plugins:{ legend:{ position:'bottom' } } }
  };
  if (pieChart) pieChart.destroy();
  pieChart = new Chart(document.getElementById('pie'), cfg);
}

// 캘린더 히트맵
function renderCalendar(daily, yyyyMM){
  const cal = document.getElementById('calendar');
  cal.innerHTML = '';

  // 요일 헤더
  const dows = ['일','월','화','수','목','금','토'];
  dows.forEach(k => {
    const h = document.createElement('div');
    h.className = 'dow';
    h.textContent = k;
    cal.appendChild(h);
  });

  // 데이터 맵: date(YYYY-MM-DD) -> score [-1..1] & total
  const map = new Map();
  (daily||[]).forEach(d => {
    const total = (Number(d.total)||0);
    const pos = Number(d.pos)||0;
    const neg = Number(d.neg)||0;
    // -1(완전 부정) ~ +1(완전 긍정)
    const score = total ? (pos - neg) / total : 0;
    map.set(d.date, { score, total });
  });

  // 달
  const [y,m] = yyyyMM.split('-').map(n=>Number(n));
  const first = new Date(y, m-1, 1);
  const last  = new Date(y, m, 0);
  const firstDow = first.getDay();
  const days = last.getDate();

  // 빈 칸 (첫 주 앞쪽)
  for (let i=0;i<firstDow;i++){
    const cell = document.createElement('div');
    cell.className = 'cell empty';
    cal.appendChild(cell);
  }

  // 날짜 채우기
  for (let day=1; day<=days; day++){
    const iso = `${yyyyMM}-${String(day).padStart(2,'0')}`;
    const info = map.get(iso);

    const cell = document.createElement('div');
    cell.className = 'cell';

    const num = document.createElement('div');
    num.className = 'num';
    num.textContent = String(day);

    const box = document.createElement('div');
    box.className = 'box';
    if (info){
      box.style.background = heatColor(info.score);
      box.title = `${iso}\n긍정-부정 점수: ${info.score.toFixed(2)} / 총 ${info.total}건`;
    }

    cell.appendChild(num);
    cell.appendChild(box);
    cal.appendChild(cell);
  }

  // 마지막 주 뒤쪽 빈 칸
  const filled = firstDow + days;
  const remain = (7 - (filled % 7)) % 7;
  for (let i=0;i<remain;i++){
    const cell = document.createElement('div');
    cell.className = 'cell empty';
    cal.appendChild(cell);
  }

  document.getElementById('calHint').textContent =
    daily && daily.length ? '' : '이 달에는 데이터가 없습니다.';
}

// 빨강(부정)~회색(중립)~초록(긍정) 그라데이션
function heatColor(score){ // score in [-1..1]
  const s = Math.max(-1, Math.min(1, score));
  const mid = { r:229, g:231, b:235 };
  const neg = { r:239, g:68,  b:68  };
  const pos = { r:34,  g:197, b:94  };
  const to = s >= 0 ? pos : neg;
  const t = Math.abs(s); // 0..1
  const r = Math.round(mid.r + (to.r - mid.r) * t);
  const g = Math.round(mid.g + (to.g - mid.g) * t);
  const b = Math.round(mid.b + (to.b - mid.b) * t);
  return `rgb(${r},${g},${b})`;
}

async function loadStats(){
  msg('');
  const yyyyMM = monthPicker.value;
  try{
    const data = await apiFetch(`/api/stats/monthly?yyyyMM=${encodeURIComponent(yyyyMM)}`);
    renderPie(data.summary || []);
    renderCalendar(data.daily || [], yyyyMM);
  }catch(e){ msg('통계 조회 실패: '+e.message); }
}

loadStats();
