// Coloque aqui o endereço da sua API (ex.: 'http://localhost:8080/api/projetos').
// Vazio = usa dados de exemplo, que somem ao recarregar a página.
const API_URL = 'http://localhost:7070/api/projetos';

const CORES = ['#820263','#04a777','#d9aacf','#016b50','#f1b33c','#5b5b9f'];
const $ = id => document.getElementById(id);
let projetos = [], selecionado = null, editando = null;

let exemplo = [
  [1,'Sistema Academico','Software','Sistema para gestão acadêmica','Em desenvolvimento',77],
  [2,'Site Institucional','Web','Site de uma instituição','Concluído',114],
  [3,'Aplicativo Mobile','Mobile','Aplicativo de serviços','Planejado',61],
  [4,'Sistema de Eventos','Web','Sistema de gerenciamento de eventos','Em desenvolvimento',98],
  [5,'Sistema Financeiro','Software','Sistema para gestão financeira','Concluído',45],
  [7,'Projeto 2.0','Software','Testando os métodos','Concluído',119],
  [8,'oi','Mobile','oi','Planejado',68],
  [9,'projetin','Mobile','projeto intensivo','Concluído',102]
].map(([id,nome,categoria,descricao,status,horasEstimadas]) => ({id,nome,categoria,descricao,status,horasEstimadas}));

// Toda a comunicação com o servidor passa por esta função
async function api(metodo, id, dados) {
  if (!API_URL) {
    if (metodo === 'POST') exemplo.push({ ...dados, id: Math.max(0, ...exemplo.map(p => p.id)) + 1 });
    if (metodo === 'PUT') exemplo = exemplo.map(p => p.id === id ? { ...dados, id } : p);
    if (metodo === 'DELETE') exemplo = exemplo.filter(p => p.id !== id);
    return exemplo;
  }
  const resposta = await fetch(id == null ? API_URL : `${API_URL}/${id}`, {
    method: metodo,
    headers: { 'Content-Type': 'application/json' },
    body: dados && JSON.stringify(dados)
  });
  if (!resposta.ok) {
    const corpo = await resposta.json().catch(() => null);
    throw new Error(corpo?.erros?.join(' ') || `erro ${resposta.status}`);
  }
  return metodo === 'GET' ? resposta.json() : null;
}

async function executar(acao) {
  $('aviso').textContent = '';
  try {
    if (acao) await acao();
    projetos = await api('GET');
    selecionado = null;
    desenhar();
  } catch (e) {
    $('aviso').textContent = `Não foi possível concluir: ${e.message}`;
  }
}

// Cria elementos com textContent, para evitar injeção de HTML
function el(tag, texto = '', classe = '') {
  const e = document.createElement(tag);
  e.textContent = texto;
  e.className = classe;
  return e;
}

function contar(campo) {
  const total = {};
  projetos.forEach(p => total[p[campo]] = (total[p[campo]] || 0) + 1);
  return Object.entries(total);
}

function circulo(alvo, dados, furo) {
  const soma = dados.reduce((s, [, v]) => s + Number(v), 0);
  let inicio = 0;
  const fatias = [], lista = el('ul');
  dados.forEach(([nome, valor], i) => {
    const cor = CORES[i % CORES.length];
    const parte = soma ? valor / soma * 100 : 0;
    fatias.push(`${cor} ${inicio}% ${inicio += parte}%`);
    const li = el('li'), marca = el('i');
    marca.style.background = cor;
    li.append(marca, `${nome} (${valor} - ${Math.round(parte)}%)`);
    lista.append(li);
  });
  const c = el('div', '', furo ? 'circulo furo' : 'circulo');
  c.style.background = soma ? `conic-gradient(${fatias})` : '#ddd';
  c.dataset.total = soma;
  $(alvo).replaceChildren(c, lista);
}

function desenhar() {
  $('linhas').replaceChildren(...projetos.map(p => {
    const tr = el('tr');
    tr.tabIndex = 0;
    [p.id, p.nome, p.categoria, p.descricao, p.status].forEach(v => tr.append(el('td', v)));
    tr.onclick = () => {
      selecionado = p;
      document.querySelectorAll('tbody tr').forEach(l => l.classList.toggle('selecionada', l === tr));
      $('alterar').disabled = $('excluir').disabled = false;
    };
    tr.onkeydown = e => { if (e.key === 'Enter') tr.click(); };
    return tr;
  }));
  $('alterar').disabled = $('excluir').disabled = true;

  const status = contar('status');
  const maior = Math.max(1, ...status.map(([, v]) => v));
  $('barras').replaceChildren(...status.map(([nome, v], i) => {
    const div = el('div', '', 'barra'), barra = el('i');
    barra.style.cssText = `height:${v / maior * 85}px;background:${CORES[i % CORES.length]}`;
    div.append(el('div', v), barra, el('div', nome));
    return div;
  }));
  circulo('rosca', contar('categoria'), true);
  const horas = projetos.filter(p => p.horasEstimadas != null);
  if (horas.length) circulo('pizza', horas.map(p => [p.nome, p.horasEstimadas]), false);
  else $('pizza').textContent = 'A API ainda não envia as horas estimadas.';
}

function abrirModal(projeto) {
  editando = projeto;
  const f = $('form');
  f.reset();
  // O próximo Id é só uma prévia: o definitivo é gerado pela API
  f.elements.id.value = projeto ? projeto.id : Math.max(0, ...projetos.map(p => p.id)) + 1;
  $('titulo').textContent = projeto ? 'Alterar projeto' : 'Novo projeto';
  $('salvar').textContent = projeto ? 'Alterar' : 'Cadastrar';
  if (projeto) for (const nome of ['nome', 'descricao', 'categoria', 'status'])
    f.elements[nome].value = projeto[nome];
  $('modal').showModal();
}

$('novo').onclick = () => abrirModal(null);
$('alterar').onclick = () => abrirModal(selecionado);
$('cancelar').onclick = $('fechar').onclick = () => $('modal').close();
$('limpar').onclick = () => {
  const id = $('form').elements.id.value;
  $('form').reset();
  $('form').elements.id.value = id;
};
$('form').onsubmit = () => {
  const { id, ...dados } = Object.fromEntries(new FormData($('form')));
  const alvo = editando;
  executar(() => alvo
    ? api('PUT', alvo.id, { ...alvo, ...dados })
    : api('POST', null, dados));
};
$('excluir').onclick = () => {
  const { id, nome } = selecionado;
  if (confirm(`Excluir o projeto "${nome}"?`)) executar(() => api('DELETE', id));
};

function navegar() {
  const tela = location.hash === '#dashboard' ? 'dashboard' : 'projetos';
  $('projetos').hidden = tela !== 'projetos';
  $('dashboard').hidden = tela !== 'dashboard';
  document.querySelectorAll('nav a').forEach(a => a.classList.toggle('ativo', a.hash === '#' + tela));
}
window.onhashchange = navegar;
navegar();
executar();