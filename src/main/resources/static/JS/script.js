
/* ==========================================================================
   1. CONFIGURAÇÕES GLOBAIS E VARIÁVEIS DE ESTADO
   ========================================================================== */
let questaoIndex = 0;
let atividadeAtual = {};
let idTurmaEdicao = null;
let alunoEncontradoId = null;
let dadosDesempenhoAtual = [];
let turmaSelecionadaId = null;
let todasAtividadesCache = [];
let meuChart = null;

/* ==========================================================================
   2. INICIALIZAÇÃO ÚNICA DO SISTEMA (DOMContentLoaded)
   ========================================================================== */
document.addEventListener('DOMContentLoaded', async () => {
    console.log("Sistema Inicializado...");

    // 1. GESTÃO DE USUÁRIO E NOMES
    let nomeSalvo = localStorage.getItem('nomeUsuario');
    if (nomeSalvo === "undefined" || nomeSalvo === "null") nomeSalvo = null;

    const displayNomeAluno = document.getElementById('nomeAluno');
    const displayNomeProf = document.getElementById('nomeProfessor');
    const displayNomeHeader = document.getElementById('nomeProfLogado');

    if (nomeSalvo) {
        if (displayNomeAluno) displayNomeAluno.innerText = nomeSalvo;
        if (displayNomeProf) displayNomeProf.innerText = nomeSalvo;
        if (displayNomeHeader) displayNomeHeader.innerText = nomeSalvo;
    }

    // 2. CONFIGURAÇÕES GERAIS DE UI
    // Chamamos com segurança: só executa se a função existir abaixo
    configurarLimiteDataMinima();

    // 3. LÓGICA DE ROTEAMENTO (Carrega apenas o necessário para a página atual)

    // Tela de CRIAÇÃO DE ATIVIDADE (Professor)
    if (document.getElementById('atiTurma')) {
        await carregarTurmas();
        await carregarDisciplinas();
    }

    // Tela de GESTÃO DE ATIVIDADES (Professor)
    if (document.getElementById('listaAtividadesProfessor')) {
        await carregarAtividadesDoProfessor();
    }

    // Tela de LISTAGEM DE TURMAS
    if (document.getElementById('gridTurmas')) {
        await carregarTurmasDoProfessor();
    }

    // Tela de DESEMPENHO/RELATÓRIOS
    if (document.getElementById('gridDesempenho')) {
        carregarTurmasParaDesempenho();
    }

    // TELA DO ALUNO (SUAS ATIVIDADES)
    const gridAtividadesAluno = document.getElementById('gridAtividadesAluno');
    if (gridAtividadesAluno) {
        const params = new URLSearchParams(window.location.search);
        const turmaId = params.get('turmaId');
        const alunoId = localStorage.getItem('usuarioId');

    if (turmaId && turmaId !== "null") {
            carregarAtividadesDoAluno(turmaId);
        } else if (alunoId) {
            // Chama a nova função global para o aluno
            carregarTodasAtividadesGeral(alunoId);
        }
        }
    if (document.getElementById('gridTurmasAluno')) {
            await carregarTurmasDoAluno();
        }
    if (document.getElementById('gridDesempenhoAluno')) {
            console.log("Iniciando carregamento de desempenho..."); // Adicione este log para testar
            carregarDesempenhoAluno();
        }
});

/* ==========================================================================
   3. FUNÇÕES DE UTILITÁRIOS E UI
   ========================================================================== */

function configurarLimiteDataMinima() {
    const hoje = new Date().toISOString().split("T")[0];
    const campoCriacao = document.getElementById('atiPrazo');
    const campoEdicao = document.getElementById('editPrazo');

    if (campoCriacao) campoCriacao.setAttribute('min', hoje);
    if (campoEdicao) campoEdicao.setAttribute('min', hoje);
}

/* ==========================================================================
   SISTEMA DE LOGIN E CADASTRO
   ========================================================================== */
function abrirLogin() {
    fecharTudo();
    document.getElementById('botaoIniciar').style.display = 'none';
    document.getElementById('caixaLogin').style.display = 'block';
    document.querySelector('.video-container').classList.add('video-blur');
}

function selecionarTipo(tipo) {
    document.getElementById('tipoUsuario').value = tipo;
    const btnAlu = document.getElementById('btnAluno');
    const btnProfessor = document.getElementById('btnProfessor');

    if (tipo === 'PROFESSOR') {
        btnProfessor.classList.add('active');
        btnAlu.classList.remove('active');
    } else {
        btnAlu.classList.add('active');
        btnProfessor.classList.remove('active');
    }
}

function voltarParaLogin() {
    abrirLogin();
}

function fecharTudo() {
    const ids = ['caixaLogin', 'caixaEsqueci', 'caixaCadastro'];
    ids.forEach(id => {
        const el = document.getElementById(id);
        if (el) el.style.display = 'none';
    });
    document.getElementById('botaoIniciar').style.display = 'block';
    const video = document.querySelector('.video-container');
    if (video) video.classList.remove('video-blur');
}

function abrirCadastro() {
    fecharTudo();
    document.getElementById('botaoIniciar').style.display = 'none';
    document.getElementById('caixaCadastro').style.display = 'block';
    document.querySelector('.video-container').classList.add('video-blur');
}

function abrirEsqueci() {
    fecharTudo();
    document.getElementById('botaoIniciar').style.display = 'none';
    document.getElementById('caixaEsqueci').style.display = 'block';
    document.querySelector('.video-container').classList.add('video-blur');
}

async function enviarLogin(event) {
    event.preventDefault();
    const login = document.getElementById('loginUsuario').value;
    const senha = document.getElementById('loginSenha').value;

    try {
        const response = await fetch('http://localhost:8080/api/usuarios/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ login, senha })
        });

        if (response.ok) {
            const usuario = await response.json();
            console.log("Dados do usuário logado:", usuario);

            localStorage.setItem('nomeUsuario', usuario.nome);
            localStorage.setItem('tipoUsuario', usuario.tipo);

            const idEncontrado = usuario.id || usuario.usuarioId || usuario.pro_id;

            if (idEncontrado) {
                localStorage.setItem('usuarioId', idEncontrado);
                window.location.href = (usuario.tipo === 'PROFESSOR') ? "professor.html" : "aluno.html";
            } else {
                console.error("ERRO CRÍTICO: O servidor não enviou um ID válido!", usuario);
                alert("Erro interno: ID do usuário não encontrado na resposta.");
            }
        } else {
            const erroMsg = await response.text();
            alert(erroMsg);
        }
    } catch (error) {
        console.error("Erro na conexão:", error);
        alert("Erro ao conectar com o servidor.");
    }
}

async function enviarCadastro(event) {
    event.preventDefault();
    const dados = {
        nome: document.getElementById('cadNome').value,
        login: document.getElementById('cadLogin').value,
        senha: document.getElementById('cadSenha').value,
        email: document.getElementById('cadEmail').value,
        documento: document.getElementById('cadDocumento').value,
        dataNascimento: document.getElementById('cadNascimento').value,
        tipo: document.getElementById('tipoUsuario').value
    };

    try {
        const response = await fetch('http://localhost:8080/api/usuarios/cadastrar', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(dados)
        });

        if (response.ok) {
            alert("✨ Cadastro realizado com sucesso!");

            // --- LIMPEZA DOS DADOS ---
            // 1. Reseta todos os campos de texto do formulário
            document.getElementById('formCadastro').reset();

            // 2. Reseta o seletor de tipo para o padrão (ALUNO)
            selecionarTipo('ALUNO');

            fecharTudo();
            abrirLogin();
        } else {
            const erroTexto = await response.text();
            alert("Ops! Não conseguimos concluir: " + (erroTexto || "Verifique se os dados já estão cadastrados."));
        }
    } catch (error) {
        console.error("Erro na requisição:", error);
        alert("Não foi possível conectar ao servidor.");
    }
}

function logout() {
    if (confirm("Você tem certeza que deseja desembarcar do Expresso?")) {
        localStorage.clear();
        sessionStorage.clear();
        window.location.href = 'index.html';
    }
}

// Função auxiliar para o olho da senha (caso não estivesse no seu arquivo enviado)
function toggleSenha(idInput, idIcone) {
    const input = document.getElementById(idInput);
    if (input.type === 'password') {
        input.type = 'text';
    } else {
        input.type = 'password';
    }
}

/* ==========================================================================
   GERADOR DE ATIVIDADES (ESTILO GOOGLE FORMS)
   ========================================================================== */
function adicionarQuestaoForms() {
    questaoIndex++;
    const container = document.getElementById('containerQuestoesGoogle');
    const novoId = `q-card-${questaoIndex}`;

    const questaoHTML = `
        <div class="card-questao-forms" id="${novoId}" style="position: relative; padding-bottom: 20px;">

            <button type="button" class="btn-remover-questao" onclick="document.getElementById('${novoId}').remove()">
                <span class="material-symbols-outlined">delete</span>
            </button>

            <button type="button" class="btn-gerar-ia" onclick="gerarQuestaoIA('${novoId}', ${questaoIndex})"
                    style="position: absolute; top: 15px; right: 50px; background: none; border: none; color: #7b2cbf; cursor: pointer;" title="Gerar com IA">
                <span class="material-symbols-outlined">psychology</span>
            </button>

            <div class="campo-assunto" style="margin-bottom: 10px;">
                <input type="text" class="input-assunto" placeholder="Assunto (ex: Revolução Industrial)"
                       style="width: 100%; border: none; border-bottom: 1px solid #ddd; font-size: 13px; color: #d4ad7c; outline: none; background: transparent;">
            </div>

            <input type="text" class="input-enunciado" placeholder="Digite o enunciado ou use a IA ao lado...">

            <div class="opcoes-container" id="opcoes-${questaoIndex}">
                <button type="button" class="btn-add-opcao" onclick="addOpcao(${questaoIndex})">+ Adicionar alternativa</button>
            </div>

            <div style="display: flex; justify-content: space-between; align-items: flex-end; margin-top: 15px; gap: 10px; flex-wrap: wrap;">

                <p style="font-size: 11px; color: #888; margin: 0; flex: 1; min-width: 180px;">
                    * Selecione a bola ao lado da alternativa para definir o gabarito.
                </p>

                <div style="display: flex; align-items: center; gap: 15px;">
                    <div style="display: flex; align-items: center; gap: 5px; cursor: pointer;">
                        <input type="checkbox" class="check-salvar-acervo" id="acervo-new-${questaoIndex}"
                               style="accent-color: #7b2cbf; cursor: pointer;">
                        <label for="acervo-new-${questaoIndex}" style="font-size: 11px; color: #888; cursor: pointer; white-space: nowrap;">Salvar no Acervo</label>
                    </div>

                    <div class="pontuacao-questao" style="display: flex; align-items: center; gap: 5px;">
                        <label style="font-size: 11px; color: #7b2cbf;">Pontos:</label>
                        <input type="number" class="input-pontos" step="0.1" min="0" value="0"
                               style="width: 50px; border: 1px solid #ddd; border-radius: 4px; text-align: center;">
                    </div>
                </div>
            </div>

            <input type="hidden" class="gerada-ia" value="false">
        </div>
    `;

    container.insertAdjacentHTML('beforeend', questaoHTML);
    const novoCard = document.getElementById(novoId);
    if (novoCard) novoCard.scrollIntoView({ behavior: 'smooth', block: 'center' });
}

function addOpcao(qId) {
    const container = document.getElementById(`opcoes-${qId}`);
    if (!container) return; // Segurança contra IDs inexistentes

    const html = `
        <div class="linha-opcao">
            <input type="radio" name="gabarito-${qId}">
            <input type="text" class="txt-opcao" placeholder="Opção">
            <span class="material-symbols-outlined" style="cursor:pointer; color:#999" onclick="this.parentElement.remove()">close</span>
        </div>
    `;

    const btn = container.querySelector('.btn-add-opcao');
    if (btn) {
        btn.insertAdjacentHTML('beforebegin', html);
    } else {
        // Fallback: se o botão não existir por algum motivo, adiciona no final do container
        container.insertAdjacentHTML('beforeend', html);
    }
}

async function gerarQuestaoIA(cardId, qIdx) {
    const card = document.getElementById(cardId);
    const assunto = card.querySelector('.input-assunto').value;
    const selectDisciplina = document.getElementById('atiDisciplina');
    const disciplina = selectDisciplina.options[selectDisciplina.selectedIndex].text;

    // CORREÇÃO: Não usamos mais o "|| 1". Se não tiver ID, paramos aqui.
    const professorId = localStorage.getItem('usuarioId');

    if (!professorId) {
        alert("Sua sessão expirou ou você não está logado corretamente. Por favor, faça login novamente.");
        window.location.href = 'index.html'; // Redireciona para segurança
        return;
    }

    if (!assunto || disciplina === "Selecione a Disciplina") {
        alert("Por favor, preencha a Disciplina e o Assunto antes de gerar.");
        return;
    }

    const btnIA = card.querySelector('.btn-gerar-ia');
    btnIA.style.opacity = "0.5";
    btnIA.disabled = true;

    try {
        const url = `http://localhost:8080/api/questoes/gerar-ia?assunto=${encodeURIComponent(assunto)}&disciplina=${encodeURIComponent(disciplina)}&professorId=${professorId}`;
        const response = await fetch(url);
        if (!response.ok) throw new Error("Erro na resposta do servidor");

        const data = await response.json();
        card.querySelector('.input-enunciado').value = data.enunciado;

        const container = document.getElementById(`opcoes-${qIdx}`);
        container.querySelectorAll('.linha-opcao').forEach(el => el.remove());

        data.alternativas.forEach(alt => {
            addOpcaoComDados(qIdx, alt.descricao, alt.correta);
        });

        card.dataset.questaoId = data.id;
        card.querySelector('.gerada-ia').value = "true";

    } catch (error) {
        console.error(error);
        alert("Erro ao gerar questão com IA.");
    } finally {
        btnIA.style.opacity = "1";
        btnIA.disabled = false;
    }
}

function addOpcaoComDados(qId, texto, ehCorreta) {
    const container = document.getElementById(`opcoes-${qId}`);
    if (!container) {
        console.error(`Erro: Container opcoes-${qId} não encontrado!`);
        return;
    }

    const html = `
        <div class="linha-opcao">
            <input type="radio" name="gabarito-${qId}" ${ehCorreta ? 'checked' : ''}>
            <input type="text" class="txt-opcao" placeholder="Opção" value="${texto}">
            <span class="material-symbols-outlined" style="cursor:pointer; color:#999" onclick="this.parentElement.remove()">close</span>
        </div>
    `;

    const btn = container.querySelector('.btn-add-opcao');
    if (btn) {
        btn.insertAdjacentHTML('beforebegin', html);
    } else {
        container.insertAdjacentHTML('beforeend', html);
    }
}

/* ==========================================================================
   CARREGAMENTO DE DADOS E ENVIO (BACKEND)
   ========================================================================== */
async function carregarTurmas() {
    try {
        const response = await fetch('http://localhost:8080/api/turmas/listarTodos');
        const turmas = await response.json();
        const select = document.getElementById('atiTurma');
        if (!select) return;
        select.innerHTML = '<option value="">Selecione a Turma</option>';
        turmas.forEach(t => select.innerHTML += `<option value="${t.id}">${t.nome}</option>`);
    } catch (e) { console.error("Erro turmas:", e); }
}

async function carregarDisciplinas() {
    try {
        const response = await fetch('http://localhost:8080/api/disciplinas/listarTodas');
        const disciplinas = await response.json();
        const select = document.getElementById('atiDisciplina');
        if (!select) return;
        select.innerHTML = '<option value="">Selecione a Disciplina</option>';
        disciplinas.forEach(d => select.innerHTML += `<option value="${d.id}">${d.descricao}</option>`);
    } catch (e) { console.error("Erro disciplinas:", e); }
}

async function lancarAtividadeCompleta() {
    const professorId = localStorage.getItem('usuarioId');
    if (!professorId) {
        alert("Sessão expirada. Faça login novamente.");
        return;
    }

    const tituloInput = document.getElementById('atiTitulo');
    const prazoValue = document.getElementById('atiPrazo').value;
    const notaMaxAtividade = parseFloat(document.getElementById('atiNotaMax')?.value || 0);

    // --- VALIDAÇÃO DE DATA ---
    if (prazoValue) {
        const [ano, mes, dia] = prazoValue.split('-').map(Number);
        const dataSelecionada = new Date(ano, mes - 1, dia);
        const hoje = new Date();
        hoje.setHours(0, 0, 0, 0);

        if (dataSelecionada < hoje) {
            alert("❌ O prazo não pode ser menor que o dia atual!");
            return;
        }
    }

    const atividadeDTO = {
        titulo: tituloInput ? tituloInput.value : "Atividade Sem Título",
        prazo: prazoValue,
        notaMax: notaMaxAtividade,
        dificuldade: document.getElementById('atiDificuldade').value,
        turmaId: document.getElementById('atiTurma').value,
        disciplinaId: document.getElementById('atiDisciplina').value,
        professorId: parseInt(professorId),
        questoes: []
    };

    if (!atividadeDTO.titulo || !atividadeDTO.prazo || !atividadeDTO.turmaId || !atividadeDTO.disciplinaId) {
        alert("Preencha todos os campos do cabeçalho.");
        return;
    }

    const cardsQuestao = document.querySelectorAll('.card-questao-forms');
    if (cardsQuestao.length === 0) {
        alert("Adicione pelo menos uma questão.");
        return;
    }

    let validacaoGabarito = true;
    let somaPontosGeral = 0;

    cardsQuestao.forEach((card, index) => {
        const assunto = card.querySelector('.input-assunto').value;
        const enunciado = card.querySelector('.input-enunciado').value;
        const geradaIAValue = card.querySelector('.gerada-ia') ? card.querySelector('.gerada-ia').value : "false";

        // --- CAPTURA DO NOVO CAMPO: SALVAR NO ACERVO ---
        const salvarNoAcervo = card.querySelector('.check-salvar-acervo')?.checked || false;

        const pontosQuestao = parseFloat(card.querySelector('.input-pontos')?.value || 0);
        somaPontosGeral += pontosQuestao;

        if (!assunto.trim() || !enunciado.trim()) {
            alert(`Questão ${index + 1} incompleta.`);
            validacaoGabarito = false;
            return;
        }

        const questao = {
            id: card.dataset.questaoId ? parseInt(card.dataset.questaoId) : null,
            assunto,
            enunciado,
            pontos: pontosQuestao,
            tipoQuestao: true,
            geradaPorIA: geradaIAValue === "true",
            salvarNoAcervo: salvarNoAcervo, // <--- ENVIANDO PARA O JAVA
            alternativas: []
        };

        let temCorreta = false;
        card.querySelectorAll('.linha-opcao').forEach(linha => {
            const radio = linha.querySelector('input[type="radio"]');
            const desc = linha.querySelector('.txt-opcao').value;
            if (radio.checked) temCorreta = true;
            questao.alternativas.push({ descricao: desc, correta: radio.checked });
        });

        if (questao.alternativas.length < 2 || !temCorreta) {
            alert(`Verifique as alternativas e o gabarito da questão ${index + 1}.`);
            validacaoGabarito = false;
        }
        atividadeDTO.questoes.push(questao);
    });

    if (Math.abs(somaPontosGeral - notaMaxAtividade) > 0.01) {
        alert(`⚠️ Erro na pontuação!\nA soma (${somaPontosGeral.toFixed(2)}) deve ser igual à nota máxima (${notaMaxAtividade.toFixed(2)}).`);
        return;
    }

    if (!validacaoGabarito) return;

    try {
        const response = await fetch('http://localhost:8080/api/atividades/salvar', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(atividadeDTO)
        });

        if (response.ok) {
            alert("🚀 Atividade lançada com sucesso!");
            window.location.href = "gerenciar-atividades.html";
        } else {
            const erroRaw = await response.text();
            alert("⚠️ Erro: " + erroRaw);
        }
    } catch (e) {
        console.error(e);
        alert("Erro de conexão.");
    }
}

function toggleSenha(idCampo, idIcone) {
    const campo = document.getElementById(idCampo);
    const icone = document.getElementById(idIcone);
    if (campo.type === "password") {
        campo.type = "text";
        icone.src = "./assets/olhoaberto.png";
    } else {
        campo.type = "password";
        icone.src = "./assets/olhofechado.png";
    }
}

/* ==========================================================================
   SISTEMA DE BANCO DE QUESTÕES COMPARTILHADO
   ========================================================================== */
async function abrirBancoQuestoes() {
    document.getElementById('modalBanco').style.display = 'flex';
    document.getElementById('buscaTermo').value = '';
    filtrarBanco();
}

function fecharBanco() {
    document.getElementById('modalBanco').style.display = 'none';
}

async function filtrarBanco() {
    const termo = document.getElementById('buscaTermo').value;
    const container = document.getElementById('listaResultadosBanco');

    try {
        const response = await fetch(`http://localhost:8080/api/questoes/buscar?termo=${encodeURIComponent(termo)}`);
        const questoes = await response.json();

        if (questoes.length === 0) {
            container.innerHTML = '<p style="color:#888; text-align:center;">Nenhuma questão encontrada.</p>';
            return;
        }

        // --- LÓGICA PARA REMOVER DUPLICADOS ---
        // Filtramos a lista para manter apenas questões com enunciados únicos
        const questoesUnicas = [];
        const enunciadosVistos = new Set();

        questoes.forEach(q => {
            const enunciadoNormalizado = q.enunciado.trim().toLowerCase();
            if (!enunciadosVistos.has(enunciadoNormalizado)) {
                enunciadosVistos.add(enunciadoNormalizado);
                questoesUnicas.push(q);
            }
        });
        // --------------------------------------

        container.innerHTML = questoesUnicas.map(q => `
            <div class="item-busca-questao">
                <div style="display: flex; justify-content: space-between;">
                    <div style="flex: 1;">
                        <span style="font-size: 10px; color: #d4ad7c;">${q.disciplina || 'Geral'}</span>
                        <h4>${q.assunto}</h4>
                        <p>${q.enunciado}</p>
                    </div>
                    <button class="btn-importar-mini" onclick="buscarEImportar(${q.id})">IMPORTAR</button>
                </div>
            </div>
        `).join('');
    } catch (e) { console.error(e); }
}

async function buscarEImportar(id) {
    try {
        // Forçamos o método GET para evitar o erro 405
        const response = await fetch(`http://localhost:8080/api/questoes/${id}`, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' }
        });

        if (!response.ok) {
            throw new Error(`Erro no servidor: ${response.status}`);
        }

        const questao = await response.json();

        // Verificação de segurança antes de prosseguir
        if (!questao || !questao.alternativas) {
            throw new Error("Questão retornada sem alternativas ou inválida.");
        }

        importarQuestaoParaAtividade(questao);
    } catch (e) {
        console.error("Erro ao buscar questão para importação:", e);
        alert("Não foi possível importar esta questão. Verifique o console.");
    }
}

function importarQuestaoParaAtividade(questao) {
    // 1. Adicionar o novo card no formulário (Levanta a estrutura)
    adicionarQuestaoForms();

    // 2. Usamos um setTimeout de 0 ou 10ms.
    // Isso "espera" o navegador renderizar o HTML antes de tentar preenchê-lo.
    setTimeout(() => {
        // 3. Agora sim, localizamos o card que acabou de ser criado
        const cards = document.querySelectorAll('.card-questao-forms');
        const ultimoCard = cards[cards.length - 1];

        if (!ultimoCard) return; // Segurança extra

        const qIdx = ultimoCard.id.split('-')[2];

        // 4. Preencher os campos básicos
        ultimoCard.querySelector('.input-assunto').value = questao.assunto || "";
        ultimoCard.querySelector('.input-enunciado').value = questao.enunciado || "";
        ultimoCard.querySelector('.input-pontos').value = questao.pontos || 0;
        ultimoCard.dataset.questaoId = questao.id;

        // 5. Localizar o container de opções
        const containerOpcoes = document.getElementById(`opcoes-${qIdx}`);

        if (containerOpcoes) {
            // Removemos qualquer lixo ou opção padrão que o adicionarQuestaoForms tenha criado
            // Deixamos apenas o botão "+ Adicionar alternativa"
            containerOpcoes.querySelectorAll('.linha-opcao').forEach(el => el.remove());

            // 6. Adicionar as alternativas reais do banco
            if (questao.alternativas && Array.isArray(questao.alternativas)) {
                questao.alternativas.forEach(alt => {
                    addOpcaoComDados(qIdx, alt.descricao, alt.correta);
                });
            }
        }

        fecharBanco();
        // Feedback visual movido para dentro do timeout
        console.log("✅ Questão importada com sucesso!");
    }, 50); // 50 milissegundos é imperceptível para o usuário, mas vital para o navegador
}

/* ==========================================================================
   GERENCIAMENTO DE MISSÕES (PROFESSOR) - ATUALIZADO
   ========================================================================== */
async function carregarAtividadesDoProfessor() {
    const professorId = localStorage.getItem('usuarioId');
    const container = document.getElementById('listaAtividadesProfessor');

    if (!container || !professorId) return;

    try {
        const response = await fetch(`http://localhost:8080/api/atividades/professor/${professorId}`);
        if (!response.ok) throw new Error(`Erro no servidor: ${response.status}`);

        const atividades = await response.json();

        if (!Array.isArray(atividades)) return;

        if (atividades.length === 0) {
            container.innerHTML = "<p style='color: white; grid-column: 1/-1; text-align: center; opacity: 0.6;'>Nenhuma atividade detectada no registro.</p>";
            return;
        }

        container.innerHTML = atividades.map(ati => `
            <div class="card-missao">
                <div class="card-header">
                    <span class="tag-dificuldade">${ati.dificuldade ? ati.dificuldade.toUpperCase() : 'MÉDIA'}</span>
                    <span class="material-symbols-outlined" style="color: var(--cor-dourada);">history_edu</span>
                </div>
                <h3>${ati.titulo || 'Missão sem Título'}</h3>
                <p>Turma: ${ati.labelTurma || 'N/A'} | Disciplina: ${ati.labelDisciplina || 'Geral'}</p>
                <div class="card-footer">
                    <span>Prazo: ${ati.prazo ? new Date(ati.prazo).toLocaleDateString('pt-BR') : 'Sem prazo'}</span>
                    <button class="btn-detalhes" onclick="verDetalhesAtividade(${ati.id})">VER DETALHES</button>
                </div>
            </div>
        `).join('');

    } catch (e) {
        console.error("Erro ao carregar atividades:", e);
    }
}

async function verDetalhesAtividade(id) {
    try {
        const response = await fetch(`http://localhost:8080/api/atividades/${id}`);
        if (!response.ok) throw new Error("Erro ao buscar atividade.");

        atividadeAtual = await response.json();

        // 1. Preenche campos básicos
        const campoId = document.getElementById('editAtividadeId');
        const campoTitulo = document.getElementById('editTitulo');
        const campoPrazo = document.getElementById('editPrazo');
        const campoNotaMax = document.getElementById('editNotaMax'); // NOVO CAMPO

        if (campoId) campoId.value = atividadeAtual.id;
        if (campoTitulo) campoTitulo.value = atividadeAtual.titulo || "";
        if (campoNotaMax) campoNotaMax.value = atividadeAtual.notaMax || 0; // Preenche a nota total

        if (campoPrazo && atividadeAtual.prazo) {
            campoPrazo.value = atividadeAtual.prazo.substring(0, 10);
        }

        // 2. Renderização das Questões
        const container = document.getElementById('containerQuestoesEdicao');
        if (container) {
            container.innerHTML = '';
            if (atividadeAtual.questoes && atividadeAtual.questoes.length > 0) {
                atividadeAtual.questoes.forEach((q, index) => {
                    // Passamos a questão inteira para a função auxiliar
                    container.innerHTML += criCardQuestaoEdicao(q, index);
                });
            } else {
                container.innerHTML = '<p style="color: #888; font-size: 12px; text-align:center;">Nenhuma questão vinculada.</p>';
            }
        }
        setTimeout(() => {
                validarSomaEmTempoReal(); // Calcula a soma inicial das questões carregadas
            }, 100);

        document.getElementById('modalDetalhesAtividade').style.display = 'flex';

    } catch (e) {
        console.error(e);
        alert("Erro ao carregar detalhes: " + e.message);
    }
}

// FUNÇÃO PARA CRIAR O CARD DE QUESTÃO DENTRO DO MODAL
function criCardQuestaoEdicao(questao, index) {
    // Verificamos se a questão já veio com a marcação de acervo ou iniciamos como false
    const isChecked = questao.salvarNoAcervo ? 'checked' : '';

    return `
        <div class="item-questao-edit card-questao-edicao" id="item-questao-${index}"
             style="background: rgba(255,255,255,0.03); border: 1px solid rgba(199,160,92,0.2); padding: 15px; margin-bottom: 10px; border-radius: 4px;">

            <div style="display: flex; justify-content: space-between; align-items: flex-start;">
                <div style="flex: 1;">
                    <span style="color: #d4ad7c; font-size: 11px; font-weight: bold;">QUESTÃO ${index + 1}</span>
                    <p style="color: white; margin: 5px 0; font-size: 14px;">${questao.enunciado}</p>

                    <div style="display: flex; align-items: center; gap: 15px; margin-top: 8px; flex-wrap: wrap;">
                        <small style="color: #888;">Assunto: ${questao.assunto}</small>

                        <div style="display: flex; align-items: center; gap: 5px;">
                            <label style="color: #d4ad7c; font-size: 11px; font-weight: bold;">PONTOS:</label>
                            <input type="number" class="edit-pontos-questao"
                                   step="0.1" min="0"
                                   value="${questao.pontos || 0}"
                                   style="background: rgba(0,0,0,0.3); border: 1px solid rgba(212,173,124,0.3); color: white; width: 50px; font-size: 12px; text-align: center; border-radius: 3px; outline: none;">
                        </div>

                        <div style="display: flex; align-items: center; gap: 6px; cursor: pointer;">
                            <input type="checkbox" class="check-salvar-acervo"
                                   id="acervo-${index}" ${isChecked}
                                   style="accent-color: #d4ad7c; cursor: pointer;">
                            <label for="acervo-${index}" style="color: #888; font-size: 11px; cursor: pointer;">
                                Salvar no meu acervo
                            </label>
                        </div>
                    </div>
                </div>

                <div style="display: flex; gap: 10px;">
                    <span class="material-symbols-outlined"
                          style="color: #d4ad7c; cursor: pointer; font-size: 20px;"
                          title="Editar esta questão"
                          onclick="prepararEdicaoQuestao(${index})">edit</span>

                    <span class="material-symbols-outlined"
                          style="color: #ff4444; cursor: pointer; font-size: 20px;"
                          title="Remover questão desta atividade"
                          onclick="removerQuestaoDaAtividade(${index})">link_off</span>
                </div>
            </div>
        </div>
    `;
}

async function salvarAtividadesAlteracoes() {
    const novoPrazo = document.getElementById('editPrazo').value;
    const novoTitulo = document.getElementById('editTitulo').value;
    const novaNotaMax = parseFloat(document.getElementById('editNotaMax')?.value || 0);

    // --- VALIDAÇÃO DE DATA ---
    if (novoPrazo) {
        const [ano, mes, dia] = novoPrazo.split('-').map(Number);
        const dataSelecionada = new Date(ano, mes - 1, dia);
        const hoje = new Date();
        hoje.setHours(0, 0, 0, 0);

        if (dataSelecionada < hoje) {
            alert("❌ O prazo não pode ser menor que o dia atual!");
            return;
        }
        atividadeAtual.prazo = novoPrazo + "T23:59:59";
    }

    atividadeAtual.titulo = novoTitulo;
    atividadeAtual.notaMax = novaNotaMax;

    // 3. RECONSTRUÇÃO SEGURA DO ARRAY DE QUESTÕES
    const cards = document.querySelectorAll('.item-questao-edit'); // Classe correta do container
    let somaPontosVerificacao = 0;

    const questoesAtualizadas = Array.from(cards).map((card) => {
        // Extraímos o index a partir do ID do elemento (item-questao-0, item-questao-1...)
        const index = parseInt(card.id.split('-').pop());

        const valorPonto = parseFloat(card.querySelector('.edit-pontos-questao')?.value || 0);

        // --- CAPTURA DO NOVO CAMPO DE ACERVO ---
        const salvarNoAcervo = card.querySelector('.check-salvar-acervo')?.checked || false;

        somaPontosVerificacao += valorPonto;

        // Pegamos a questão original do array global usando o index
        const questaoOriginal = atividadeAtual.questoes[index];

        return {
            ...questaoOriginal,
            pontos: valorPonto,
            salvarNoAcervo: salvarNoAcervo // Envia para o Java
        };
    });

    // --- VALIDAÇÃO MATEMÁTICA ---
    if (Math.abs(somaPontosVerificacao - novaNotaMax) > 0.01) {
        alert(`⚠️ Erro na pontuação!\nA soma (${somaPontosVerificacao.toFixed(2)}) deve ser igual à nota máxima (${novaNotaMax.toFixed(2)}).`);
        return;
    }

    // Atualizamos o objeto global antes do envio
    atividadeAtual.questoes = questoesAtualizadas;

    try {
        const response = await fetch(`http://localhost:8080/api/atividades/${atividadeAtual.id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(atividadeAtual)
        });

        if (response.ok) {
            alert("✅ Alterações salvas com sucesso!");
            fecharModalDetalhes();
            carregarAtividadesDoProfessor();
        } else {
            const erroRaw = await response.text();
            alert("⚠️ Erro no servidor: " + erroRaw);
        }
    } catch (e) {
        console.error("Erro na requisição:", e);
        alert("Erro de conexão.");
    }
}

// FUNÇÃO DE DELETAR ATIVIDADE (A PERGUNTA QUE VOCÊ QUERIA)
function confirmarExclusaoAtividade() {
    const id = document.getElementById('editAtividadeId').value;

    // Pergunta de confirmação
    if (confirm("⚠️ ALERTA DE SEGURANÇA:\n\nDeseja realmente deletar esta atividade?\nAs questões vinculadas permanecerão no banco de dados, mas o registro da atividade será apagado.")) {
        executarExclusaoAtividade(id);
    }
}

async function executarExclusaoAtividade(id) {
    try {
        const response = await fetch(`http://localhost:8080/api/atividades/${id}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            alert("✅ Atividade excluída com sucesso.");
            fecharModalDetalhes();
            carregarAtividadesDoProfessor(); // Atualiza a lista atrás
        } else {
            alert("Erro ao excluir atividade do servidor.");
        }
    } catch (error) {
        console.error(error);
        alert("Erro de conexão ao tentar deletar.");
    }
}

function removerQuestaoDaAtividade(index) {
    if (confirm("Deseja remover esta questão desta atividade?")) {

        // 1. SINCRONIZAÇÃO: Antes de deletar, salva o que o professor digitou nos outros cards
        const cards = document.querySelectorAll('.card-questao-edicao');
        cards.forEach((card, idx) => {
            const inputPonto = card.querySelector('.edit-pontos-questao');
            if (inputPonto && atividadeAtual.questoes[idx]) {
                atividadeAtual.questoes[idx].pontos = parseFloat(inputPonto.value || 0);
            }
        });

        // 2. Remove do array na memória
        atividadeAtual.questoes.splice(index, 1);

        // 3. Atualiza o HTML (Visual)
        const container = document.getElementById('containerQuestoesEdicao');
        if (!container) return;

        container.innerHTML = '';

        if (atividadeAtual.questoes.length > 0) {
            atividadeAtual.questoes.forEach((q, idx) => {
                container.innerHTML += criCardQuestaoEdicao(q, idx);
            });
        } else {
            container.innerHTML = '<p style="color: #888; text-align:center;">Nenhuma questão vinculada.</p>';
        }

        // 4. RECALCULA A SOMA: Mostra o novo total após a remoção
        if (typeof validarSomaEmTempoReal === "function") {
            validarSomaEmTempoReal();
        }

        console.log("Questão removida da lista temporária.");
    }
}

let indexQuestaoSendoEditada = null;

function prepararEdicaoQuestao(index) {
    indexQuestaoSendoEditada = index;
    const questao = atividadeAtual.questoes[index];

    document.getElementById('modalEditAssunto').value = questao.assunto;
    document.getElementById('modalEditEnunciado').value = questao.enunciado;

    const container = document.getElementById('modalEditContainerAlternativas');
    container.innerHTML = '';

    questao.alternativas.forEach((alt, i) => {
        container.innerHTML += `
            <div class="mq-linha-opcao" style="display: flex; align-items: center; gap: 10px; margin-bottom: 8px;">
                        <input type="radio" name="gabarito-modal" ${alt.correta ? 'checked' : ''}>
                        <input type="text" class="mq-input" value="${alt.descricao}" style="margin-bottom: 0; flex: 1;">
                        <span class="material-symbols-outlined" style="cursor:pointer; color:#ff4444" onclick="this.parentElement.remove()">delete</span>
            </div>
        `;
    });

    const modal = document.getElementById('modalEditarQuestao');
        if (modal) {
            modal.style.display = 'flex'; // Use FLEX para centralizar
        } else {
            console.error("ERRO: O elemento 'modalEditarQuestao' não foi encontrado no HTML!");
        }
}

function addOpcaoModalEdicao() {
    const container = document.getElementById('modalEditContainerAlternativas');
    container.insertAdjacentHTML('beforeend', `
        <div class="linha-opcao-modal" style="display: flex; align-items: center; gap: 10px; margin-bottom: 8px;">
            <input type="radio" name="gabarito-modal">
            <input type="text" class="txt-opcao-modal" placeholder="Nova opção..." style="flex: 1; background: rgba(0,0,0,0.2); border: 1px solid #444; color: white; padding: 5px;">
            <span class="material-symbols-outlined" style="cursor:pointer; color:#ff4444" onclick="this.parentElement.remove()">delete</span>
        </div>
    `);
}

// Salva as mudanças da questão de volta no objeto atividadeAtual
function confirmarEdicaoQuestaoRapida() {
    const novasAlternativas = [];
    const linhas = document.querySelectorAll('.mq-linha-opcao, .linha-opcao-modal');

    let temGabarito = false;
    linhas.forEach(linha => {
        const radio = linha.querySelector('input[type="radio"]');
                const texto = linha.querySelector('input[type="text"]');

                if (radio && texto) {
                    const ehCorreta = radio.checked;
                    if (ehCorreta) temGabarito = true;

                    novasAlternativas.push({
                        descricao: texto.value,
                        correta: ehCorreta
                    });
                }
            });

    if(!temGabarito) {
        alert("Selecione qual alternativa é a correta!");
        return;
    }

    // Atualiza o objeto global na memória
        const q = atividadeAtual.questoes[indexQuestaoSendoEditada];
        q.assunto = document.getElementById('modalEditAssunto').value;
        q.enunciado = document.getElementById('modalEditEnunciado').value;
        q.alternativas = novasAlternativas; // Substitui a lista antiga pela nova (com a inclusão)

        console.log("Objeto atualizado na memória:", q); // Para você conferir no F12

        fecharModalEdicaoQuestao();

        // Atualiza o visual do modal de detalhes
        renderizarQuestoesNoModalDetalhes();
}

function fecharModalEdicaoQuestao() {
    document.getElementById('modalEditarQuestao').style.display = 'none';
}

function fecharModalDetalhes() {
    const modal = document.getElementById('modalDetalhesAtividade');
    if (modal) {
        modal.style.display = 'none';
    }
}

function renderizarQuestoesNoModalDetalhes() {
    const container = document.getElementById('containerQuestoesEdicao');
    if (!container) return;

    container.innerHTML = '';
    if (atividadeAtual.questoes && atividadeAtual.questoes.length > 0) {
        atividadeAtual.questoes.forEach((q, idx) => {
            container.innerHTML += criCardQuestaoEdicao(q, idx);
        });
    } else {
        container.innerHTML = '<p style="color: #888; text-align:center;">Nenhuma questão vinculada.</p>';
    }
}

/* ==========================================================================
   UTILITÁRIOS
   ========================================================================== */
function limparTodasQuestoes() {
    const container = document.getElementById('containerQuestoesGoogle');

    // Verifica se há algo para limpar
    if (!container || container.children.length === 0) {
        alert("Não há questões para remover.");
        return;
    }

    if (confirm("⚠️ Tem certeza? Isso apagará todas as questões criadas nesta tela.")) {
        // Adiciona uma pequena animação de saída se desejar, ou apenas limpa
        container.innerHTML = "";

        // Opcional: Manter o contador subindo evita IDs duplicados na mesma sessão
        // questaoIndex não precisa ser zerado obrigatoriamente
        console.log("Formulário de questões resetado.");
    }
}

/* ==========================================================================
   GESTÃO DE TURMAS (PROFESSOR)
   ========================================================================== */

function abrirModalTurma() {
    idTurmaEdicao = null; // Garante que é uma NOVA turma
    document.getElementById('nomeTurma').value = ""; // Limpa o campo
    const modal = document.getElementById('modalTurma');
    if (modal) modal.style.display = 'flex';
}

function fecharModalTurma() {
    const modal = document.getElementById('modalTurma');
    if (modal) modal.style.display = 'none';
}

async function salvarTurma() {
    const nome = document.getElementById('nomeTurma').value;
    const rawId = localStorage.getItem('usuarioId');

    if (!rawId || rawId === "null") {
        alert("❌ Sessão expirada.");
        return;
    }

    const turmaDTO = {
        id: idTurmaEdicao, // Se for null, o Java cria. Se tiver valor, o Java atualiza.
        nome: nome,
        professorId: parseInt(rawId)
    };

    try {
        const response = await fetch('http://localhost:8080/api/turmas/salvar', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(turmaDTO)
        });

        if (response.ok) {
            alert("✨ Turma salva com sucesso!");
            idTurmaEdicao = null; // Reseta após salvar
            fecharModalTurma();
            carregarTurmasDoProfessor();
            document.getElementById('nomeTurma').value = "";
        } else {
            alert("Erro ao salvar.");
        }
    } catch (error) {
        console.error(error);
    }
}

async function carregarTurmasDoProfessor() {
    const professorId = localStorage.getItem('usuarioId');
    const container = document.getElementById('gridTurmas');

    // 1. Verifica se o ID existe antes de fazer a requisição
    if (!professorId || professorId === "undefined") {
        console.warn("Aguardando ID do professor...");
        return;
    }

    try {
        const response = await fetch(`http://localhost:8080/api/turmas/professor/${professorId}`);

        if (!response.ok) {
            throw new Error("Erro na resposta do servidor");
        }

        const turmas = await response.json();

        // 2. Garante que 'turmas' é um array antes de usar o .map()
        if (!Array.isArray(turmas)) {
            console.error("Dados recebidos não são uma lista:", turmas);
            return;
        }

        if (turmas.length === 0) {
            container.innerHTML = `<p style="grid-column: 1/-1; text-align: center; opacity: 0.5;">Nenhuma turma encontrada.</p>`;
            return;
        }

        container.innerHTML = turmas.map(t => `
           <div class="grid-item turma-card" style="position: relative; cursor: default;">
                   <span class="material-symbols-outlined btn-excluir-turma"
                         onclick="event.stopPropagation(); deletarTurma(${t.id})"
                         style="position: absolute; top: 10px; right: 10px; cursor: pointer; color: #ff4444; font-size: 22px; z-index: 10; background: rgba(0,0,0,0.1); border-radius: 50%; padding: 2px;">
                         delete
                   </span>
                   <div class="item-icon">
                       <span class="material-symbols-outlined">meeting_room</span>
                   </div>
                   <span style="font-weight: bold;">${t.nome}</span>
                   <button onclick="abrirDetalhesTurma(${t.id}, '${t.nome}')"
                                   style="margin-top: 15px; background: #d4ad7c; color: #000; border: none; padding: 5px 10px; border-radius: 4px; font-size: 10px; cursor: pointer; font-weight: bold;">
                               VER DETALHES
                   </button>
                   <p style="font-size: 10px; color: var(--cor-dourada); margin-top: 5px;">CÓDIGO: #${t.id}</p>
               </div>
        `).join('');

    } catch (error) {
        console.error("Erro ao carregar turmas:", error);
    }
}

async function deletarTurma(id) {
    // Primeiro nível de confirmação
    if (!confirm("❗ Deseja realmente excluir esta turma?")) return;

    try {
        const response = await fetch(`http://localhost:8080/api/turmas/${id}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            alert("✅ Turma removida dos registros.");
            carregarTurmasDoProfessor(); // Recarrega a lista
        } else {
            // Aqui capturamos a mensagem de erro que definimos no Service
            const mensagemErro = await response.text();

            // Se o erro for 500 ou 400, provavelmente é o nosso erro de integridade
            alert(`⚠️ Ação Negada:\n${mensagemErro || "Existem vínculos ativos nesta turma que impedem a exclusão."}`);
        }
    } catch (e) {
        console.error("Erro na requisição:", e);
        alert("❌ Erve de conexão ao tentar excluir a turma.");
    }
}

async function abrirDetalhesTurma(id, nome) {
    turmaAtualId = id;
    document.getElementById('detalheNomeTurma').innerText = nome;
    document.getElementById('modalDetalhesTurma').style.display = 'flex';
    alternarAbaTurma('alunos'); // Abre sempre nos alunos por padrão
}

function fecharModalDetalhesTurma() {
    document.getElementById('modalDetalhesTurma').style.display = 'none';
}

function alternarAbaTurma(aba) {
    const btnAlunos = document.getElementById('tabAlunos');
    const btnAtividades = document.getElementById('tabAtividades');
    const contAlunos = document.getElementById('conteudoAlunos');
    const contAtividades = document.getElementById('conteudoAtividades');

    if (aba === 'alunos') {
        btnAlunos.classList.add('active'); btnAtividades.classList.remove('active');
        contAlunos.style.display = 'block'; contAtividades.style.display = 'none';
        carregarAlunosDaTurma(turmaAtualId);
    } else {
        btnAtividades.classList.add('active'); btnAlunos.classList.remove('active');
        contAtividades.style.display = 'block'; contAlunos.style.display = 'none';
        carregarAtividadesDaTurma(turmaAtualId);
    }
}

async function carregarAlunosDaTurma(id) {
    const container = document.getElementById('listaAlunosTurma');
    container.innerHTML = "<p style='color: #888;'>Buscando alunos...</p>";

    try {
        const response = await fetch(`http://localhost:8080/api/turmas/${id}/alunos`);
        const alunos = await response.json();

        if (alunos.length === 0) {
            container.innerHTML = "<p style='color: #666;'>Nenhum aluno matriculado nesta turma.</p>";
            return;
        }

        container.innerHTML = alunos.map(a => `
            <div class="det-item-linha">
                    <span>
                        <span class="material-symbols-outlined" style="vertical-align: middle; font-size: 18px; margin-right: 8px; color: #d4ad7c;">person</span>
                        ${a.nome}
                    </span>
                    <div style="display: flex; align-items: center; gap: 10px;">
                        <small style="color: #888; font-family: monospace;">ID: #${a.id}</small>
                        <span class="material-symbols-outlined btn-remover-aluno-turma"
                              onclick="desvincularAluno(${a.id})" title="Remover da Turma">
                            person_remove
                        </span>
                    </div>
                </div>
        `).join('');
    } catch (e) { container.innerHTML = "Erro ao carregar alunos."; }
}

async function carregarAtividadesDaTurma(id) {
    const container = document.getElementById('listaAtividadesTurma');
    container.innerHTML = "<p style='color: #888;'>Buscando atividades...</p>";

    try {
        const response = await fetch(`http://localhost:8080/api/atividades/turma/${id}`);
        const atividades = await response.json();

        if (atividades.length === 0) {
            container.innerHTML = "<p style='color: #666;'>Nenhuma atividade postada para esta turma.</p>";
            return;
        }

        container.innerHTML = atividades.map(ati => `
            <div class="det-item-linha">
                <div>
                    <span style="display: block;">${ati.titulo}</span>
                    <small style="color: #d4ad7c;">Prazo: ${new Date(ati.prazo).toLocaleDateString()}</small>
                </div>
                <span class="material-symbols-outlined" style="color: #888;">task</span>
            </div>
        `).join('');
    } catch (e) { container.innerHTML = "Erro ao carregar atividades."; }
}

// No seu JS
async function desvincularAluno(alunoId) {
    if (!confirm("Confirmar a remoção do aluno da turma?")) return;

    // turmaAtualId é a variável que você setou ao abrir o modal
    const url = `http://localhost:8080/api/turmas/${turmaAtualId}/alunos/${alunoId}`;

    try {
        const response = await fetch(url, { method: 'DELETE' });
        if (response.ok) {
            alert("✅ Vínculo removido!");
            carregarAlunosDaTurma(turmaAtualId); // Atualiza a lista na hora
        }
    } catch (e) {
        console.error("Erro ao desvincular:", e);
    }
}

function abrirBuscaAlunoMatricula() {
    document.getElementById('modalMatricula').style.display = 'flex';
    document.getElementById('emailBuscaAluno').value = "";
    document.getElementById('resultadoBuscaAluno').innerHTML = "";
    document.getElementById('btnConfirmarMatricula').style.display = 'none';
}

function fecharModalMatricula() {
    document.getElementById('modalMatricula').style.display = 'none';
}

async function buscarAlunoPorEmail() {
    const email = document.getElementById('emailBuscaAluno').value;
    const container = document.getElementById('resultadoBuscaAluno');

    if (!email) return alert("Digite um e-mail.");

    try {
        const response = await fetch(`http://localhost:8080/api/alunos/busca?email=${email}`);
        if (response.ok) {
            const aluno = await response.json();
            alunoEncontradoId = aluno.id;
            container.innerHTML = `
                <div style="background: rgba(40, 167, 69, 0.1); padding: 10px; border-radius: 8px; border: 1px solid #28a745;">
                    <p style="color: #fff; margin: 0;"><strong>Aluno:</strong> ${aluno.nome}</p>
                    <p style="color: #888; font-size: 11px; margin: 0;">ID: #${aluno.id}</p>
                </div>
            `;
            document.getElementById('btnConfirmarMatricula').style.display = 'flex';
        } else {
            container.innerHTML = "<p style='color: #ff4444;'>Aluno não encontrado.</p>";
            document.getElementById('btnConfirmarMatricula').style.display = 'none';
        }
    } catch (e) {
        alert("Erro ao buscar aluno.");
    }
}

async function confirmarMatricula() {
    if (!alunoEncontradoId || !turmaAtualId) return;

    try {
        const response = await fetch(`http://localhost:8080/api/turmas/${turmaAtualId}/matricular/${alunoEncontradoId}`, {
            method: 'POST'
        });

        if (response.ok) {
            alert("✅ Aluno matriculado com sucesso!");
            fecharModalMatricula();
            carregarAlunosDaTurma(turmaAtualId); // Atualiza a lista no modal de trás
        } else {
            const msg = await response.text();
            alert("⚠️ " + (msg || "Erro ao matricular."));
        }
    } catch (e) {
        alert("Erro na conexão.");
    }
}

/* ==========================================================================
   GESTÃO DE PONTOS DA ATIVIDADE
   ========================================================================== */

   document.addEventListener('input', (e) => {
       if (e.target.classList.contains('input-pontos') || e.target.id === 'atiNotaMax') {
           atualizarSomaVisual();
       }
   });

   function atualizarSomaVisual() {
       const notaMax = parseFloat(document.getElementById('atiNotaMax')?.value || 0);
       const inputs = document.querySelectorAll('.input-pontos');
       let soma = 0;
       inputs.forEach(i => soma += parseFloat(i.value || 0));

       // Exemplo: Mostrar em um elemento com id "feedbackSoma"
       const display = document.getElementById('feedbackSoma');
       if (display) {
           display.innerText = `Soma atual: ${soma.toFixed(2)} / Total: ${notaMax.toFixed(2)}`;
           display.style.color = soma.toFixed(2) === notaMax.toFixed(2) ? "green" : "red";
       }
   }

   function validarSomaEmTempoReal() {
       const notaMax = parseFloat(document.getElementById('editNotaMax')?.value || 0);
       const inputsPontos = document.querySelectorAll('.edit-pontos-questao');
       const feedback = document.getElementById('feedbackSomaEdicao');

       let somaTotal = 0;
       inputsPontos.forEach(input => {
           somaTotal += parseFloat(input.value || 0);
       });

       if (feedback) {
           feedback.innerText = `Soma das questões: ${somaTotal.toFixed(2)} / ${notaMax.toFixed(2)}`;

           // Se a conta fechar, fica verde. Se estiver errado, fica vermelho.
           if (somaTotal.toFixed(2) === notaMax.toFixed(2)) {
               feedback.style.color = "#44ff44"; // Verde
           } else {
               feedback.style.color = "#ff4444"; // Vermelho
           }
       }
   }

/* ==========================================================================
   SISTEMA DE DESEMPENHO DO PROFESSOR
   ========================================================================== */

   async function carregarTurmasParaDesempenho() {
       const professorId = localStorage.getItem('usuarioId');
       const container = document.getElementById('gridDesempenho');

       if (!professorId) return;

       try {
           const response = await fetch(`http://localhost:8080/api/turmas/professor/${professorId}`);
           const turmas = await response.json();

           if (turmas.length === 0) {
               container.innerHTML = `<p style="grid-column: 1/-1; text-align: center; color: #888;">Nenhuma turma para analisar.</p>`;
               return;
           }

           container.innerHTML = turmas.map(t => `
               <div class="grid-item turma-card" onclick="verEstatisticasTurma(${t.id}, '${t.nome}')">
                   <div class="item-icon">
                       <span class="material-symbols-outlined" style="color: var(--cor-dourada);">analytics</span>
                   </div>
                   <span style="font-weight: bold; display: block; margin-bottom: 5px;">${t.nome}</span>
                   <p style="font-size: 11px; color: #888;">Clique para ver estatísticas de notas.</p>

                   <div style="margin-top: 15px; width: 100%; height: 4px; background: #333; border-radius: 2px; overflow: hidden;">
                       <div style="width: 100%; height: 100%; background: var(--cor-dourada); opacity: 0.5;"></div>
                   </div>
               </div>
           `).join('');

       } catch (error) {
           console.error("Erro ao carregar desempenho:", error);
       }
   }

   async function verEstatisticasTurma(turmaId, nomeTurma) {
       turmaSelecionadaId = turmaId;
       document.getElementById('estatisticaNomeTurma').innerText = nomeTurma;
       document.getElementById('modalEstatisticas').style.display = 'flex';
       document.getElementById('listaDesempenhoAlunos').innerHTML = "<p style='text-align: center; color: #666;'>Selecione uma atividade para ver as notas.</p>";

       const select = document.getElementById('selectAtividadesDesempenho');
       select.innerHTML = "<option value=''>Carregando atividades...</option>";

       try {
           // Aproveitamos o endpoint de listar atividades da turma que já criamos antes!
           const response = await fetch(`http://localhost:8080/api/atividades/turma/${turmaId}`);
           const atividades = await response.json();

           select.innerHTML = "<option value=''>Escolha uma atividade...</option>";
           atividades.forEach(ati => {
               select.innerHTML += `<option value="${ati.id}">${ati.titulo}</option>`;
           });
       } catch (e) {
           select.innerHTML = "<option value=''>Erro ao carregar atividades</option>";
       }
   }

   function renderizarListaDesempenho(lista) {
       const container = document.getElementById('listaDesempenhoAlunos');
       const corDourada = "#D4AF37"; // O tom de ouro do Expresso

       container.innerHTML = lista.map(item => {
           // Garantimos que 'item.nota' é o valor que veio do cálculo real do Java
           const notaFinal = (item.nota !== null && item.nota !== undefined) ? item.nota : 0.0;

           return `
               <div class="det-item-linha" style="display: flex; justify-content: space-between; align-items: center; padding: 10px; border-bottom: 1px solid rgba(212, 175, 55, 0.2);">
                   <span style="color: white; display: flex; align-items: center; gap: 8px;">
                       <span class="material-symbols-outlined" style="color: ${corDourada}; font-size: 20px;">person</span>
                       ${item.alunoNome}
                   </span>
                   <span style="color: ${corDourada}; border: 1px solid ${corDourada}; padding: 2px 10px; border-radius: 4px; font-family: monospace; font-weight: bold; background: rgba(212, 175, 55, 0.1);">
                       NOTA: ${notaFinal.toFixed(1)}
                   </span>
               </div>
           `;
       }).join('');
   }

   function ordenarDesempenho(tipo) {
       if (tipo === 'nome') {
           dadosDesempenhoAtual.sort((a, b) => a.alunoNome.localeCompare(b.alunoNome));
       } else if (tipo === 'notaDesc') {
           dadosDesempenhoAtual.sort((a, b) => b.nota - a.nota);
       } else if (tipo === 'notaAsc') {
           dadosDesempenhoAtual.sort((a, b) => a.nota - b.nota);
       }
       renderizarListaDesempenho(dadosDesempenhoAtual);
   }

   function fecharModalEstatisticas() {
       document.getElementById('modalEstatisticas').style.display = 'none';
   }

   async function carregarNotasDaAtividade() {
       const atividadeId = document.getElementById('selectAtividadesDesempenho').value;
       const container = document.getElementById('listaDesempenhoAlunos');

       if (!atividadeId) return;

       container.innerHTML = "<p style='color: #888; text-align: center;'>Buscando notas dos alunos...</p>";

       try {
           // Novo endpoint: busca o cruzamento de Alunos da Turma X com Notas da Atividade Y
           const response = await fetch(`http://localhost:8080/api/desempenho/turma/${turmaSelecionadaId}/atividade/${atividadeId}`);
           dadosDesempenhoAtual = await response.json();

           renderizarListaDesempenho(dadosDesempenhoAtual);
       } catch (e) {
           container.innerHTML = "<p style='color: #ff4444; text-align: center;'>Erro ao carregar dados.</p>";
       }
   }

/* ==========================================================================
   SISTEMA DE ATIVIDADE DO ALUNO
   ========================================================================== */

   async function carregarTodasAtividadesGeral(alunoId) {
       const container = document.getElementById('gridAtividadesAluno');
       try {
           // Certifique-se de que este endpoint existe no seu Java Controller!
           const response = await fetch(`http://localhost:8080/api/atividades/aluno/${alunoId}/todas`);

           if (!response.ok) throw new Error("Erro ao buscar atividades globais");

           todasAtividadesCache = await response.json();
           console.log("Atividades globais carregadas:", todasAtividadesCache);

           // Renderiza a aba de pendentes por padrão
           const abaPendentes = document.querySelector('.tab-aluno');
           if (abaPendentes) {
               filtrarAtividades('pendentes', abaPendentes);
           }
       } catch (e) {
           console.error("Erro no fetch global:", e);
           if (container) container.innerHTML = "<p>Não foi possível carregar suas atividades.</p>";
       }
   }

   function filtrarAtividades(status, element) {
       // Atualiza visual das abas
       document.querySelectorAll('.tab-aluno').forEach(btn => btn.classList.remove('active'));
       element.classList.add('active');

       const container = document.getElementById('gridAtividadesAluno');
       const agora = new Date();

       const filtradas = todasAtividadesCache.filter(at => {
           const prazo = new Date(at.prazo);
           if (status === 'pendentes') return !at.concluida && prazo >= agora;
           if (status === 'concluidas') return at.concluida;
           if (status === 'expiradas') return !at.concluida && prazo < agora;
       });

       if (filtradas.length === 0) {
           container.innerHTML = `<p style="color: #666; grid-column: 1/-1; text-align: center; margin-top: 50px;">Nenhuma atividade nesta categoria.</p>`;
           return;
       }

       container.innerHTML = filtradas.map(at => {
           let acaoHtml = '';
           let statusCor = 'var(--cor-dourada)';

           if (status === 'pendentes') {
               acaoHtml = `<button class="btn-acao-aluno btn-iniciar" onclick="iniciarAtividade(${at.id})">
                               <span class="material-symbols-outlined">play_arrow</span> INICIAR DESAFIO
                           </button>`;
           } else if (status === 'concluidas') {
               statusCor = '#28a745';
               acaoHtml = `<button class="btn-acao-aluno btn-revisar" onclick="revisarAtividade(${at.id})">
                               <span class="material-symbols-outlined">visibility</span> REVISAR RESPOSTAS
                           </button>`;
           } else if (status === 'expiradas') {
               statusCor = '#ff4444';
               acaoHtml = `<div class="msg-expirada"><span class="material-symbols-outlined">lock</span> PRAZO ENCERRADO</div>`;
           }

           // AQUI ESTÁ A CORREÇÃO: Tudo dentro da div 'card-atividade'
           return `
               <div class="card-atividade" style="border-left-color: ${statusCor}">
                   <div style="display: flex; justify-content: space-between; align-items: flex-start;">
                       <div>
                           <div style="color: ${statusCor}; font-size: 10px; font-weight: bold; text-transform: uppercase; margin-bottom: 4px; letter-spacing: 1px;">
                               ${at.labelTurma || 'Geral'}
                           </div>

                           <h3 style="color: #fff; margin: 0; font-size: 18px;">${at.titulo}</h3>

                           <small style="color: rgba(255,255,255,0.6); text-transform: uppercase; letter-spacing: 1px; font-size: 10px;">
                               ${at.dificuldade}
                           </small>
                       </div>

                       <span class="material-symbols-outlined" style="color: ${statusCor}; opacity: 0.6">
                           ${status === 'concluidas' ? 'verified_user' : (status === 'expiradas' ? 'block' : 'timer')}
                       </span>
                   </div>

                   <div style="margin-top: 15px; font-size: 12px; color: #aaa; font-family: monospace; display: flex; align-items: center; gap: 5px;">
                       <span class="material-symbols-outlined" style="font-size: 16px;">calendar_month</span>
                       ${status === 'expiradas' ? 'ENCERRADO EM' : 'PRAZO ATÉ'}: ${new Date(at.prazo).toLocaleString('pt-BR')}
                   </div>

                   <div style="margin-top: 20px;">
                       ${acaoHtml}
                   </div>
               </div>
           `;
       }).join('');
   }

   async function iniciarAtividade(id) {
       const modal = document.getElementById('expResModalFullscreen');
       const container = document.getElementById('expResListaQuestoes');

       modal.style.display = 'flex';
       document.body.style.overflow = 'hidden';

       try {
           const response = await fetch(`http://localhost:8080/api/atividades/${id}/detalhes`);
           const atividade = await response.json();

           document.getElementById('expResTitulo').innerText = atividade.titulo;
           document.getElementById('expResPrazo').innerText = `📅 Prazo: ${new Date(atividade.prazo).toLocaleString('pt-BR')}`;
           document.getElementById('expResDificuldade').innerText = `Dificuldade: ${atividade.dificuldade}`;

           container.innerHTML = atividade.questoes.map((q, idx) => `
               <div class="exp-res-card-pergunta">
                   <div style="color: var(--cor-dourada); font-size: 12px; font-weight: bold; margin-bottom: 15px;">
                       QUESTÃO ${idx + 1}
                   </div>
                   <div class="exp-res-enunciado">${q.enunciado}</div>

                   <div class="exp-res-alternativas">
                       ${q.alternativas.map(alt => `
                           <label class="exp-res-opcao">
                               <input type="radio" name="pergunta_${q.id}" value="${alt.id}">
                               <span>${alt.texto || alt.descricao || "Erro ao carregar texto"}</span>
                           </label>
                       `).join('')}
                   </div>
               </div>
           `).join('');

       } catch (e) {
           console.error(e);
           alert("Erro ao carregar os dados do desafio.");
           fecharModalResolucao();
       }
   }

   async function revisarAtividade(id) {
       const modal = document.getElementById('expRevModalFullscreen');
       const container = document.getElementById('expRevListaQuestoes');
       const alunoId = localStorage.getItem('usuarioId');

       modal.style.display = 'flex';
       document.body.style.overflow = 'hidden';

       try {
           const response = await fetch(`http://localhost:8080/api/atividades/${id}/revisao/${alunoId}`);
           if (!response.ok) throw new Error("Erro ao carregar dados de revisão.");

           const dados = await response.json();
           console.log("Dados de revisão recebidos:", dados);

           // CORREÇÃO DO ERRO toFixed: Verificamos se notaFinal existe
           const notaExibicao = (dados.notaFinal !== undefined && dados.notaFinal !== null)
                                ? dados.notaFinal.toFixed(1)
                                : "0.0";

           document.getElementById('expRevTitulo').innerText = `REVISÃO: ${dados.titulo || "Atividade"}`;
           document.getElementById('expRevNota').innerText = `SUA NOTA: ${notaExibicao}`;

           if (!dados.questoes || dados.questoes.length === 0) {
               container.innerHTML = "<p style='color: white; text-align: center;'>Nenhum detalhe disponível para esta revisão.</p>";
               return;
           }

           container.innerHTML = dados.questoes.map((q, idx) => {
               return `
                   <div class="exp-res-card-pergunta">
                       <div style="color: #888; font-size: 12px; margin-bottom: 10px;">QUESTÃO ${idx + 1}</div>
                       <div class="exp-res-enunciado" style="color: white;">${q.enunciado}</div>

                       <div class="exp-res-alternativas">
                           ${q.alternativas.map(alt => {
                               let classeExtra = '';
                               let badge = '';

                               const eARespostaDoAluno = alt.id === q.respostaAlunoId;
                               const eOGabarito = alt.correta === true;

                               if (eARespostaDoAluno) {
                                   if (eOGabarito) {
                                       classeExtra = 'exp-rev-correta';
                                   } else {
                                       classeExtra = 'exp-rev-errada';
                                   }
                               } else if (eOGabarito) {
                                   classeExtra = 'exp-rev-correta';
                               }

                               return `
                                   <div class="exp-res-opcao ${classeExtra}" style="cursor: default; display: flex; align-items: center; gap: 10px; margin-bottom: 8px;">
                                       <span class="material-symbols-outlined" style="font-size: 18px; color: white;">
                                           ${eOGabarito ? 'check_circle' : (eARespostaDoAluno ? 'cancel' : 'radio_button_unchecked')}
                                       </span>
                                       <span style="color: white;">${alt.texto || alt.descricao}</span>
                                       ${badge}
                                   </div>
                               `;
                           }).join('')}
                       </div>
                   </div>
               `;
           }).join('');

       } catch (e) {
           console.error(e);
           alert("Erro ao carregar revisão: " + e.message);
           fecharModalRevisao();
       }
   }

   async function finalizarAtividade() {
       const alunoId = localStorage.getItem('usuarioId');
       const params = new URLSearchParams(window.location.search);
       const atividadeId = document.getElementById('expResModalFullscreen').dataset.atividadeId; // Guarde o ID no modal ao abrir

       const questoesCards = document.querySelectorAll('.exp-res-card-pergunta');
       const payload = {
           alunoId: parseInt(alunoId),
           atividadeId: parseInt(atividadeId),
           respostas: []
       };

       questoesCards.forEach(card => {
           // Pega o ID da questão pelo atributo name do rádio
           const inputRadio = card.querySelector('input[type="radio"]');
           if (inputRadio) {
               const questaoId = inputRadio.name.split('_')[1];
               const selecionada = card.querySelector('input[type="radio"]:checked');

               if (selecionada) {
                   payload.respostas.push({
                       questaoId: parseInt(questaoId),
                       alternativaId: parseInt(selecionada.value)
                   });
               }
           }
       });

       if (payload.respostas.length === 0) {
           alert("Por favor, responda pelo menos uma questão antes de finalizar.");
           return;
       }

       try {
           const response = await fetch('http://localhost:8080/api/atividades/finalizar', {
               method: 'POST',
               headers: { 'Content-Type': 'application/json' },
               body: JSON.stringify(payload)
           });

           if (response.ok) {
               alert("Atividade finalizada com sucesso!");
               location.reload(); // Recarrega para atualizar os filtros (Pendentes -> Concluídas)
           } else {
               alert("Erro ao enviar respostas.");
           }
       } catch (e) {
           console.error("Erro na requisição:", e);
       }
   }

   function fecharModalResolucao() {
       const modal = document.getElementById('expResModalFullscreen');
       if (modal) {
           modal.style.display = 'none';
           document.body.style.overflow = 'auto'; // Devolve o scroll à página
       }
   }

   function fecharModalRevisao() {
       const modal = document.getElementById('expRevModalFullscreen');
       if (modal) {
           modal.style.display = 'none';
           document.body.style.overflow = 'auto';
       }
   }

   // Opcional: Função para salvar rascunho (para evitar erro se clicar no botão)
   function salvarRascunho() {
       alert("Rascunho salvo localmente!");
   }

   /* ==========================================================================
      SISTEMA DE TURMAS DO ALUNO (EXCLUSIVO)
      ========================================================================== */

   async function carregarTurmasDoAluno() {
       const alunoId = localStorage.getItem('usuarioId');
       const container = document.getElementById('gridTurmasAluno');
       if (!container || !alunoId) return;

       try {
           const response = await fetch(`http://localhost:8080/api/turmas/aluno/${alunoId}`);
           const turmas = await response.json();

           if (turmas.length === 0) {
               container.innerHTML = `<p style="color: #888; grid-column: 1/-1; text-align: center;">Você não está matriculado em nenhuma turma.</p>`;
               return;
           }

           container.innerHTML = turmas.map(t => `
               <div class="card-atividade" style="cursor: pointer; border-left-color: var(--cor-dourada);"
                    onclick="abrirDetalhesTurmaAluno(${t.id}, '${t.nome}', '${t.professorNome}')">
                   <div style="display: flex; justify-content: space-between;">
                       <div>
                           <h3 style="color: #fff; margin: 0;">${t.nome}</h3>
                           <small style="color: var(--cor-dourada); text-transform: uppercase;">
                               Prof. ${t.professorNome || 'Não atribuído'}
                           </small>
                       </div>
                       <span class="material-symbols-outlined" style="color: var(--cor-dourada); opacity: 0.5;">school</span>
                   </div>
               </div>
           `).join('');
       } catch (e) {
           console.error("Erro:", e);
       }
   }

   // MUDAMOS O NOME DA FUNÇÃO AQUI
   async function abrirDetalhesTurmaAluno(turmaId, nomeTurma, nomeProf) {
       const modal = document.getElementById('modalDetalhesTurmaAluno'); // ID Novo
       const lista = document.getElementById('listaColegasTurma');

       // Verificação de segurança para não quebrar o código
       const elProf = document.getElementById('nomeProfessorResponsavel');
       const elTurma = document.getElementById('nomeDaTurmaSelecionada');

       if (elProf) elProf.innerText = nomeProf;
       if (elTurma) elTurma.innerText = nomeTurma;

       if (modal) {
           modal.style.display = 'flex';
           document.body.style.overflow = 'hidden';
       }

       try {
           const response = await fetch(`http://localhost:8080/api/turmas/${turmaId}/alunos`);
           const alunos = await response.json();

           lista.innerHTML = alunos.map(aluno => `
               <div style="display: flex; align-items: center; gap: 10px; padding: 10px; border-bottom: 1px solid rgba(255,255,255,0.05); color: #fff;">
                   <span class="material-symbols-outlined" style="color: var(--cor-dourada); font-size: 20px;">person</span>
                   <span>${aluno.nome} ${aluno.id == localStorage.getItem('usuarioId') ? '<small>(Você)</small>' : ''}</span>
               </div>
           `).join('');
       } catch (e) {
           if (lista) lista.innerHTML = "Erro ao carregar colegas.";
       }
   }

   function fecharModalTurmaAluno() {
       const modal = document.getElementById('modalDetalhesTurmaAluno');
       if (modal) modal.style.display = 'none';
       document.body.style.overflow = 'auto';
   }

   /* ==========================================================================
      SISTEMA DE DESEMPENHO DO ALUNO (GRÁFICOS)
      ========================================================================== */

   async function carregarDesempenhoAluno() {
       const alunoId = localStorage.getItem('usuarioId');
       const container = document.getElementById('gridDesempenhoAluno');
       if (!container) return;

       try {
           // Reutilizamos o endpoint que lista atividades do aluno (que já tem a flag 'concluida')
           const response = await fetch(`http://localhost:8080/api/atividades/aluno/${alunoId}`);
           const atividades = await response.json();

           // Filtramos apenas as que ele já terminou
           const concluidas = atividades.filter(a => a.concluida);

           if (concluidas.length === 0) {
               container.innerHTML = `<p style="color: #888; grid-column: 1/-1; text-align: center;">Resolva atividades para ver seu gráfico de desempenho.</p>`;
               return;
           }

           container.innerHTML = concluidas.map(a => `
               <div class="card-atividade" onclick="abrirModalGrafico(${a.id}, '${a.titulo}', '${a.labelDisciplina}', '${a.labelProfessor || 'Professor'}', ${a.turmaId})">
                   <h3 style="color: #fff; margin: 0;">${a.titulo}</h3>
                   <p style="color: var(--cor-dourada); font-size: 12px; margin: 5px 0;">TURMA: ${a.labelTurma}</p>
                   <div style="text-align: right;"><span class="material-symbols-outlined" style="color: var(--cor-dourada);">bar_chart</span></div>
               </div>
           `).join('');
       } catch (e) { console.error(e); }
   }

   async function abrirModalGrafico(idAti, titulo, disciplina, prof, idTurma) {
       const alunoId = localStorage.getItem('usuarioId');
       document.getElementById('graficoTituloAtividade').innerText = titulo;
       document.getElementById('graficoDisciplina').innerText = disciplina;
       document.getElementById('graficoProfessor').innerText = prof;
       document.getElementById('modalGraficoDesempenho').style.display = 'flex';

       try {
           // Buscamos a nota do aluno e a média da turma (vamos criar esse endpoint no Java)
           const resNota = await fetch(`http://localhost:8080/api/desempenho/aluno/${alunoId}/atividade/${idAti}`);
           const notaAluno = await resNota.json();

           const resMedia = await fetch(`http://localhost:8080/api/desempenho/turma/${idTurma}/atividade/${idAti}/media`);
           const mediaTurma = await resMedia.json();

           renderizarGrafico(notaAluno, mediaTurma);
       } catch (e) { console.error("Erro ao buscar dados do gráfico", e); }
   }

   function renderizarGrafico(nota, media) {
       const canvas = document.getElementById('chartNotas');
       if (!canvas) return;

       const ctx = canvas.getContext('2d');

       // Destrói o gráfico anterior com segurança para não dar erro na primeira vez
       if (meuChart) {
           meuChart.destroy();
       }

       meuChart = new Chart(ctx, {
           type: 'bar',
           data: {
               labels: ['Sua Nota', 'Média da Turma'],
               datasets: [{
                   label: 'Desempenho',
                   data: [nota, media],
                   backgroundColor: ['#D4AF37', 'rgba(255, 255, 255, 0.2)'],
                   borderColor: ['#FFF', '#D4AF37'],
                   borderWidth: 1
               }]
           },
           options: {
               indexAxis: 'x', // Barras verticais conforme sua imagem
               responsive: true,
               maintainAspectRatio: false, // Permite que você controle o tamanho pelo CSS do modal
               plugins: {
                   legend: { display: false }
               },
               scales: {
                   y: {
                       beginAtZero: true,
                       grid: { color: 'rgba(255, 255, 255, 0.05)' },
                       ticks: { color: '#FFF' }
                   },
                   x: {
                       ticks: { color: '#D4AF37', font: { weight: 'bold' } }
                   }
               }
           }
       });
   }

   function fecharModalDesempenho() {
       document.getElementById('modalGraficoDesempenho').style.display = 'none';
   }