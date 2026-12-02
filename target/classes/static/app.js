// URL base da API (Spring Boot). Altere se usar outra porta.
const API_URL = 'http://localhost:8080';

// O backend pagina de 10 em 10. Aqui o front busca tudo, ordena e pagina sozinho.
const POR_PAGINA = 10;

const estado = { pagina: 0, totalPaginas: 1, tarefas: [] };
let buscaAtual = 0; // identifica a busca mais recente (ignora respostas antigas)
const $ = (id) => document.getElementById(id);

/* ---------- Utilitários ---------- */

async function api(caminho, opcoes = {}) {
    let resposta;
    try {
        resposta = await fetch(API_URL + caminho, opcoes);
    } catch (e) {
        throw new Error(
            'Não foi possível conectar à API em ' + API_URL +
            '. Verifique se ela está rodando e se o CORS está liberado.'
        );
    }
    const texto = await resposta.text();
    if (!resposta.ok) {
        throw new Error(texto || 'A API respondeu com erro ' + resposta.status + ' em ' + caminho + '.');
    }
    return texto ? JSON.parse(texto) : null;
}

function idsMarcados(painel) {
    return [...painel.querySelectorAll('input:checked')].map((c) => c.value);
}

// Todo feedback de resultado (sucesso ou erro) é exibido com Toastify.
// tipo: "ok" (padrão) ou "erro".
function mostrarToast(mensagem, tipo = 'ok') {
    if (typeof Toastify === 'undefined') {
        console.warn('Toastify não carregou (verifique a conexão com a CDN):', mensagem);
        return;
    }

    const opcoes = {
        text: mensagem,
        duration: tipo === 'erro' ? 5000 : 3000,
        gravity: 'top',
        position: 'right',
        close: true,
        stopOnFocus: true,
        style: {
            background: tipo === 'erro' ? 'var(--erro)' : 'var(--ok)',
            borderRadius: '6px',
            fontWeight: '600',
        },
    };

    // Um <dialog> aberto com showModal() fica na "camada superior" do navegador e
    // cobre qualquer elemento do <body>. Por isso, com um modal aberto o toast é
    // anexado dentro dele para continuar visível.
    const modalAberto = document.querySelector('dialog[open]');
    if (modalAberto) opcoes.selector = modalAberto;

    Toastify(opcoes).showToast();
}

function mostrarErro(erro) {
    mostrarToast(erro.message, 'erro');
}

/* ---------- Atributos ---------- */

// Mostra "(2 marcados)" ao lado do título, útil quando o painel está recolhido.
function atualizarContagem(painel) {
    const alvo = $('contagem-' + painel.id);
    if (!alvo) return;
    const n = idsMarcados(painel).length;
    alvo.textContent = n === 0 ? '' : '(' + n + (n === 1 ? ' marcado)' : ' marcados)');
}

function desmarcarTodos(painel) {
    painel.querySelectorAll('input:checked').forEach((c) => (c.checked = false));
    atualizarContagem(painel);
}

// Desenha a lista de checkboxes em um painel, preservando o que já estava marcado.
function desenharAtributos(painel, atributos) {
    const marcados = new Set(idsMarcados(painel));
    painel.replaceChildren();

    if (!atributos || atributos.length === 0) {
        const vazio = document.createElement('p');
        vazio.className = 'vazio';
        vazio.textContent = 'Nenhum atributo cadastrado ainda.';
        painel.appendChild(vazio);
        atualizarContagem(painel);
        return;
    }

    for (const atributo of atributos) {
        const linha = document.createElement('div');
        linha.className = 'atributo-linha';

        const rotulo = document.createElement('label');
        const caixa = document.createElement('input');
        caixa.type = 'checkbox';
        caixa.value = atributo.id;
        caixa.checked = marcados.has(atributo.id);
        rotulo.append(caixa, document.createTextNode(atributo.nome));

        const excluir = document.createElement('button');
        excluir.type = 'button';
        excluir.className = 'icone excluir-atributo';
        excluir.textContent = '×';
        excluir.title = 'Excluir atributo';
        excluir.setAttribute('aria-label', 'Excluir atributo ' + atributo.nome);
        excluir.addEventListener('click', () => excluirAtributo(atributo, excluir));

        linha.append(rotulo, excluir);
        painel.appendChild(linha);
    }
    atualizarContagem(painel);
}

// Um único GET alimenta os dois painéis: o de "Nova tarefa" e o de filtro.
async function carregarAtributos() {
    const atributos = await api('/atributo');
    desenharAtributos($('painel-atributos'), atributos);
    desenharAtributos($('painel-filtro-atributos'), atributos);
}

async function salvarAtributo(evento) {
    evento.preventDefault();

    const campo = $('nome-atributo');
    const nome = campo.value.trim();
    if (!nome) return;

    const botao = evento.submitter;
    botao.disabled = true;
    try {
        // O backend recebe "nome" como @RequestParam (query string), não JSON.
        await api('/atributo?nome=' + encodeURIComponent(nome), { method: 'POST' });
        // O modal continua aberto: só limpa o campo para cadastrar o próximo atributo.
        campo.value = '';
        mostrarToast('Atributo ' + nome + ' criado!');
        await carregarAtributos();
    } catch (e) {
        mostrarErro(e);
    } finally {
        botao.disabled = false;
        campo.focus();
    }
}

async function excluirAtributo(atributo, botao) {
    if (!confirm('Excluir o atributo "' + atributo.nome + '"? Ele será removido de todas as tarefas que o usam.')) {
        return;
    }
    botao.disabled = true;
    try {
        await api('/atributo/' + atributo.id, { method: 'DELETE' });
        mostrarToast('Atributo ' + atributo.nome + ' excluído!');
        // Primeiro os painéis (some a seleção do atributo excluído), depois as tarefas.
        await carregarAtributos();
        await carregarTarefas();
    } catch (e) {
        mostrarErro(e);
    } finally {
        botao.disabled = false;
    }
}

/* ---------- Busca, filtro e ordenação ---------- */

// Busca TODAS as páginas do backend com os filtros atuais.
async function buscarTodasTarefas() {
    const params = new URLSearchParams();

    // Sem "Mostrar finalizadas": pede só as pendentes. Com ela marcada: não filtra.
    if (!$('filtro-finalizadas').checked) params.set('concluida', 'false');

    // O backend devolve só tarefas que tenham TODOS os atributos enviados.
    for (const id of idsMarcados($('painel-filtro-atributos'))) {
        params.append('atributos', id);
    }

    const todas = [];
    let pagina = 0;
    let totalPaginas = 1;
    while (pagina < totalPaginas) {
        params.set('pagina', pagina);
        const dados = await api('/tarefa?' + params.toString());
        todas.push(...(dados.content || []));
        // Spring Data pode serializar a Page de dois jeitos: campos na raiz ou dentro de "page".
        totalPaginas = dados.totalPages ?? dados.page?.totalPages ?? 0;
        pagina++;
    }
    return todas;
}

// Finalizadas por último; dentro de cada grupo, prioritárias primeiro.
// O backend não guarda data de criação, então o desempate é pelo texto (ordem estável).
function ordenar(tarefas) {
    return tarefas.sort((a, b) =>
        (Number(a.concluida) - Number(b.concluida)) ||
        (Number(b.prioridade) - Number(a.prioridade)) ||
        a.conteudo.localeCompare(b.conteudo, 'pt-BR')
    );
}

async function carregarTarefas(pagina = estado.pagina) {
    const busca = ++buscaAtual;
    const tarefas = ordenar(await buscarTodasTarefas());
    if (busca !== buscaAtual) return; // uma busca mais nova já foi disparada

    estado.tarefas = tarefas;
    mostrarPagina(pagina);
}

async function aplicarFiltros() {
    try {
        await carregarTarefas(0);
    } catch (e) {
        mostrarErro(e);
    }
}

function limparFiltros() {
    $('filtro-finalizadas').checked = false;
    desmarcarTodos($('painel-filtro-atributos'));
    aplicarFiltros();
}

/* ---------- Ações sobre uma tarefa ---------- */

async function executarAcao(botao, caminho, metodo, mensagemOk) {
    botao.disabled = true;
    try {
        await api(caminho, { method: metodo });
        mostrarToast(mensagemOk);
        await carregarTarefas();
    } catch (e) {
        mostrarErro(e);
    } finally {
        botao.disabled = false;
    }
}

function criarBotaoAcao(texto, aoClicar, extra = '') {
    const botao = document.createElement('button');
    botao.type = 'button';
    botao.className = ('secundario ' + extra).trim();
    botao.textContent = texto;
    botao.addEventListener('click', () => aoClicar(botao));
    return botao;
}

function finalizar(tarefa, botao) {
    const vaiFinalizar = !tarefa.concluida;
    let mensagem = vaiFinalizar ? 'Tarefa finalizada.' : 'Tarefa reaberta.';
    if (vaiFinalizar && !$('filtro-finalizadas').checked) {
        mensagem += ' Marque "Mostrar tarefas finalizadas" para vê-la.';
    }
    return executarAcao(botao, '/tarefa/' + tarefa.id + '/finalizar', 'PATCH', mensagem);
}

function alternarPrioridade(tarefa, botao) {
    const mensagem = tarefa.prioridade ? 'Prioridade removida.' : 'Tarefa marcada como prioridade.';
    return executarAcao(botao, '/tarefa/' + tarefa.id + '/prioridade', 'PATCH', mensagem);
}

function excluir(tarefa, botao) {
    if (!confirm('Excluir esta tarefa? Essa ação não pode ser desfeita.')) return;
    return executarAcao(botao, '/tarefa/' + tarefa.id, 'DELETE', 'Tarefa excluída.');
}

/* ---------- Lista de tarefas ---------- */

function criarItemTarefa(tarefa) {
    const item = document.createElement('li');
    item.className = 'tarefa'
        + (tarefa.concluida ? ' concluida' : '')
        + (tarefa.prioridade ? ' prioritaria' : '');

    const conteudo = document.createElement('p');
    conteudo.className = 'conteudo';
    conteudo.textContent = tarefa.conteudo;
    item.appendChild(conteudo);

    const tags = document.createElement('div');
    tags.className = 'tags';

    if (tarefa.prioridade) {
        const t = document.createElement('span');
        t.className = 'tag prioridade';
        t.textContent = 'Prioridade';
        tags.appendChild(t);
    }
    if (tarefa.concluida) {
        const t = document.createElement('span');
        t.className = 'tag concluida';
        t.textContent = 'Concluída';
        tags.appendChild(t);
    }
    for (const atributo of tarefa.atributos || []) {
        const t = document.createElement('span');
        t.className = 'tag';
        t.textContent = atributo.nome;
        tags.appendChild(t);
    }
    if (tags.children.length > 0) item.appendChild(tags);

    const acoes = document.createElement('div');
    acoes.className = 'acoes';
    acoes.append(
        criarBotaoAcao(tarefa.concluida ? 'Reabrir' : 'Finalizar', (b) => finalizar(tarefa, b)),
        criarBotaoAcao(tarefa.prioridade ? 'Tirar prioridade' : 'Priorizar', (b) => alternarPrioridade(tarefa, b)),
        criarBotaoAcao('Excluir', (b) => excluir(tarefa, b), 'perigo')
    );
    item.appendChild(acoes);

    return item;
}

function textoListaVazia() {
    if (idsMarcados($('painel-filtro-atributos')).length > 0) {
        return 'Nenhuma tarefa com todos os atributos marcados.';
    }
    if (!$('filtro-finalizadas').checked) return 'Nenhuma tarefa pendente.';
    return 'Nenhuma tarefa cadastrada ainda.';
}

// Mostra uma página da lista já ordenada (sem nova chamada à API).
function mostrarPagina(pagina) {
    const total = estado.tarefas.length;
    estado.totalPaginas = Math.max(Math.ceil(total / POR_PAGINA), 1);
    estado.pagina = Math.min(Math.max(pagina, 0), estado.totalPaginas - 1);

    const inicio = estado.pagina * POR_PAGINA;
    const visiveis = estado.tarefas.slice(inicio, inicio + POR_PAGINA);

    const lista = $('lista-tarefas');
    lista.replaceChildren();

    if (visiveis.length === 0) {
        const vazio = document.createElement('li');
        vazio.className = 'vazio';
        vazio.textContent = textoListaVazia();
        lista.appendChild(vazio);
    } else {
        for (const tarefa of visiveis) lista.appendChild(criarItemTarefa(tarefa));
    }

    atualizarPaginacao();
}

function atualizarPaginacao() {
    $('info-pagina').textContent = 'Página ' + (estado.pagina + 1) + ' de ' + estado.totalPaginas;
    $('btn-anterior').disabled = estado.pagina <= 0;
    $('btn-proxima').disabled = estado.pagina >= estado.totalPaginas - 1;
}

function mudarPagina(delta) {
    mostrarPagina(estado.pagina + delta);
}

async function salvarTarefa(evento) {
    evento.preventDefault();

    const campo = $('conteudo-tarefa');
    const conteudo = campo.value.trim();
    if (!conteudo) return;

    const atributosIds = idsMarcados($('painel-atributos'));

    const botao = evento.submitter;
    botao.disabled = true;
    try {
        await api('/tarefa', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ conteudo, atributosIds }),
        });
        campo.value = '';
        desmarcarTodos($('painel-atributos'));
        $('modal-tarefa').close();
        mostrarToast('Tarefa criada!');
        await carregarTarefas();
    } catch (e) {
        mostrarErro(e);
    } finally {
        botao.disabled = false;
    }
}

/* ---------- Modais ---------- */

// Abre pelo botão; fecha pelo "x", pelo Esc (nativo) ou clicando fora do modal.
function configurarModal(dialog, botaoAbrir) {
    botaoAbrir.addEventListener('click', () => dialog.showModal());

    dialog.querySelector('.fechar').addEventListener('click', () => dialog.close());

    // O clique no "fundo" tem o próprio <dialog> como alvo (o conteúdo fica em
    // .modal-conteudo). Exige que o mouse também tenha sido pressionado no fundo,
    // para não fechar ao selecionar texto e soltar o mouse fora.
    let pressionouNoFundo = false;
    dialog.addEventListener('mousedown', (e) => {
        pressionouNoFundo = e.target === dialog;
    });
    dialog.addEventListener('click', (e) => {
        if (e.target === dialog && pressionouNoFundo) dialog.close();
    });
}

/* ---------- Inicialização ---------- */

configurarModal($('modal-atributo'), $('btn-abrir-atributo'));
configurarModal($('modal-tarefa'), $('btn-abrir-tarefa'));

$('form-atributo').addEventListener('submit', salvarAtributo);
$('form-tarefa').addEventListener('submit', salvarTarefa);
$('btn-anterior').addEventListener('click', () => mudarPagina(-1));
$('btn-proxima').addEventListener('click', () => mudarPagina(1));

// Filtros: qualquer mudança refaz a busca (os checkboxes do painel são recriados,
// por isso o evento fica no painel e não em cada checkbox).
$('filtro-finalizadas').addEventListener('change', aplicarFiltros);
$('painel-filtro-atributos').addEventListener('change', () => {
    atualizarContagem($('painel-filtro-atributos'));
    aplicarFiltros();
});
$('painel-atributos').addEventListener('change', () => atualizarContagem($('painel-atributos')));
$('btn-limpar-filtros').addEventListener('click', limparFiltros);

atualizarPaginacao();
Promise.all([carregarAtributos(), carregarTarefas(0)]).catch((e) => {
    $('painel-atributos').replaceChildren();
    $('painel-filtro-atributos').replaceChildren();
    mostrarErro(e);
});