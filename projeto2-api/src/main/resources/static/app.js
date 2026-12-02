"use strict";

// ---------- IDIOMA ----------
const textos = {
  "pt-BR": {
    titulo: "Ataques Cibernéticos", sair: "Sair", entrar: "Entrar",
    usuario: "Usuário", senha: "Senha",
    ataques: "Ataques", tipoAtaque: "Tipo de ataque", severidade: "Severidade",
    protocolo: "Protocolo", de: "De", ate: "Até", todos: "(todos)",
    filtrar: "Filtrar", limpar: "Limpar", data: "Data",
    ipOrigem: "IP de origem", ipDestino: "IP de destino", anomalia: "Anomalia",
    anterior: "Anterior", proxima: "Próxima", pagina: "Página", registros: "registros",
    estatisticas: "Estatísticas por tipo de ataque", total: "Total",
    percentual: "%", mediaAnomalia: "Anomalia média",
    relatorio: "Relatório", gerarRelatorio: "Gerar relatório", baixar: "Baixar",
    excluir: "Excluir", confirmarExclusao: "Excluir o registro {0}?",
    semResultados: "Nenhum registro encontrado.",
    credenciaisInvalidas: "Usuário ou senha inválidos.",
    sessaoExpirada: "Sessão inválida. Entre novamente.",
    erroGenerico: "Não foi possível concluir a operação.",
    statusPENDENTE: "Na fila...", statusPROCESSANDO: "Processando...",
    statusCONCLUIDO: "Pronto.", statusERRO: "O relatório falhou."
  },
  "en": {
    titulo: "Cyber Attacks", sair: "Sign out", entrar: "Sign in",
    usuario: "Username", senha: "Password",
    ataques: "Attacks", tipoAtaque: "Attack type", severidade: "Severity",
    protocolo: "Protocol", de: "From", ate: "To", todos: "(all)",
    filtrar: "Filter", limpar: "Clear", data: "Date",
    ipOrigem: "Source IP", ipDestino: "Destination IP", anomalia: "Anomaly",
    anterior: "Previous", proxima: "Next", pagina: "Page", registros: "records",
    estatisticas: "Statistics by attack type", total: "Total",
    percentual: "%", mediaAnomalia: "Average anomaly",
    relatorio: "Report", gerarRelatorio: "Generate report", baixar: "Download",
    excluir: "Delete", confirmarExclusao: "Delete record {0}?",
    semResultados: "No records found.",
    credenciaisInvalidas: "Invalid username or password.",
    sessaoExpirada: "Invalid session. Please sign in again.",
    erroGenerico: "The operation could not be completed.",
    statusPENDENTE: "Queued...", statusPROCESSANDO: "Processing...",
    statusCONCLUIDO: "Done.", statusERRO: "The report failed."
  }
};

let idioma = navigator.language.startsWith("pt") ? "pt-BR" : "en";

function t(chave, ...argumentos) {
  let texto = textos[idioma][chave] ?? chave;
  argumentos.forEach((valor, i) => { texto = texto.replace(`{${i}}`, valor); });
  return texto;
}

function aplicarIdioma() {
  document.documentElement.lang = idioma;
  document.querySelectorAll("[data-i18n]").forEach(el => {
    el.textContent = t(el.dataset.i18n);
  });
  document.getElementById("idioma").value = idioma;
}

// ---------- ACESSO À API ----------
let credencial = null;

function basicAuth(usuario, senha) {
  const bytes = new TextEncoder().encode(usuario + ":" + senha);
  let binario = "";
  bytes.forEach(b => { binario += String.fromCharCode(b); });
  return "Basic " + btoa(binario);
}

async function api(caminho, opcoes = {}) {
  const cabecalhos = { "Accept-Language": idioma };
  if (credencial) cabecalhos["Authorization"] = credencial;
  if (opcoes.body) cabecalhos["Content-Type"] = "application/json";

  const resposta = await fetch(caminho, { ...opcoes, headers: cabecalhos });

  if (!resposta.ok) {
    let detalhe = "";
    try {
      const corpo = await resposta.json();
      detalhe = corpo.detail || corpo.title || "";
    } catch (_) { /* resposta sem corpo */ }

    const erro = new Error(detalhe || t("erroGenerico"));
    erro.status = resposta.status;
    throw erro;
  }
  return resposta.status === 204 ? null : resposta.json();
}

// ---------- MENSAGENS ----------
function mostrarMensagem(texto, tipo = "erro") {
  const caixa = document.getElementById("mensagem");
  caixa.textContent = texto;
  caixa.className = tipo;
  caixa.hidden = false;
}

function limparMensagem() {
  document.getElementById("mensagem").hidden = true;
}

function tratarErro(erro) {
  if (erro.status === 401 && credencial) {
    sair();
    mostrarMensagem(t("sessaoExpirada"));
  } else {
    mostrarMensagem(erro.message);
  }
}

// ---------- SESSÃO ----------
let sessao = null;

async function entrar(usuario, senha) {
  credencial = basicAuth(usuario, senha);
  try {
    const eu = await api("/api/me");
    sessao = { usuario: eu.usuario, admin: eu.perfis.includes("ROLE_ADMIN") };
    limparMensagem();
    mostrarApp();
  } catch (erro) {
    credencial = null;
    mostrarMensagem(erro.status === 401 ? t("credenciaisInvalidas") : erro.message);
  }
}

function mostrarApp() {
  document.getElementById("painel-login").hidden = true;
  document.getElementById("painel-app").hidden = false;
  document.getElementById("btn-sair").hidden = false;

  const rotulo = document.getElementById("usuario-logado");
  rotulo.textContent = sessao.usuario;
  rotulo.hidden = false;

  document.querySelectorAll(".col-admin").forEach(el => { el.hidden = !sessao.admin; });
  carregarTudo();
}

function sair() {
  credencial = null;
  sessao = null;
  clearInterval(intervaloRelatorio);
  document.getElementById("painel-login").hidden = false;
  document.getElementById("painel-app").hidden = true;
  document.getElementById("btn-sair").hidden = true;
  document.getElementById("usuario-logado").hidden = true;
  document.querySelector("#tabela-ataques tbody").replaceChildren();
}

function carregarTudo() {
  carregarAtaques().catch(tratarErro);
  carregarEstatisticas().catch(tratarErro);
}

// ---------- LISTAGEM ----------
const estado = { pagina: 0, tamanho: 20 };

function lerFiltros() {
  const params = new URLSearchParams();
  for (const [campo, valor] of new FormData(document.getElementById("form-filtros"))) {
    if (valor !== "") params.set(campo, valor);
  }
  return params;
}

async function carregarAtaques() {
  const params = lerFiltros();
  params.set("page", estado.pagina);
  params.set("size", estado.tamanho);
  params.set("sort", "timestamp,desc");

  const pagina = await api("/api/ataques?" + params);

  if (pagina.conteudo.length === 0 && estado.pagina > 0) {
    estado.pagina--;
    return carregarAtaques();
  }
  desenharTabela(pagina.conteudo);
  desenharPaginacao(pagina);
}

function celula(texto) {
  const td = document.createElement("td");
  td.textContent = texto ?? "";
  return td;
}

function desenharTabela(ataques) {
  const corpo = document.querySelector("#tabela-ataques tbody");
  corpo.replaceChildren();

  if (ataques.length === 0) {
    const tr = document.createElement("tr");
    const td = celula(t("semResultados"));
    td.colSpan = 9;
    tr.append(td);
    corpo.append(tr);
    return;
  }

  for (const a of ataques) {
    const tr = document.createElement("tr");
    tr.append(
      celula(a.id),
      celula(a.timestamp.replace("T", " ")),
      celula(a.ipOrigem),
      celula(a.ipDestino),
      celula(a.protocolo),
      celula(a.tipoAtaque),
      celula(a.nivelSeveridade),
      celula(a.pontuacaoAnomalia)
    );

    if (sessao.admin) {
      const td = document.createElement("td");
      const botao = document.createElement("button");
      botao.textContent = t("excluir");
      botao.addEventListener("click", () => excluir(a.id));
      td.append(botao);
      tr.append(td);
    }
    corpo.append(tr);
  }
}

function desenharPaginacao(pagina) {
  const total = Math.max(pagina.totalPaginas, 1);
  document.getElementById("info-pagina").textContent =
      `${t("pagina")} ${pagina.pagina + 1} / ${total}  (${pagina.totalElementos} ${t("registros")})`;
  document.getElementById("btn-anterior").disabled = pagina.pagina <= 0;
  document.getElementById("btn-proxima").disabled = pagina.pagina >= total - 1;
}

// ---------- EXCLUSÃO ----------
async function excluir(id) {
  if (!confirm(t("confirmarExclusao", id))) return;

  try {
    await api(`/api/ataques/${id}`, { method: "DELETE" });
    limparMensagem();
    carregarTudo();
  } catch (erro) {
    tratarErro(erro);
  }
}

// ---------- ESTATÍSTICAS ----------
async function carregarEstatisticas() {
  const itens = await api("/api/estatisticas/tipos-ataque");

  const corpo = document.querySelector("#tabela-estatisticas tbody");
  corpo.replaceChildren();

  for (const item of itens) {
    const tr = document.createElement("tr");

    const tdPercentual = celula(item.percentual);        // o número, em texto
    const barra = document.createElement("div");         // a barra visual (só CSS)
    barra.className = "barra";
    barra.style.width = item.percentual + "%";
    tdPercentual.append(barra);

    tr.append(
      celula(item.tipoAtaque),
      celula(item.total),
      tdPercentual,
      celula(item.mediaAnomalia)
    );
    corpo.append(tr);
  }
}

// ---------- PROVISÓRIO (serão escritos nos próximos passos) ----------
let intervaloRelatorio = null;

// ---------- EVENTOS ----------
document.getElementById("form-login").addEventListener("submit", evento => {
  evento.preventDefault();
  const dados = new FormData(evento.target);
  entrar(dados.get("usuario"), dados.get("senha"));
});

document.getElementById("btn-sair").addEventListener("click", sair);

aplicarIdioma();

document.getElementById("idioma").addEventListener("change", evento => {
  idioma = evento.target.value;
  aplicarIdioma();
  if (credencial) carregarTudo();
});

document.getElementById("form-filtros").addEventListener("submit", evento => {
  evento.preventDefault();
  estado.pagina = 0;
  carregarAtaques().catch(tratarErro);
});

document.getElementById("form-filtros").addEventListener("reset", () => {
  estado.pagina = 0;
  setTimeout(() => carregarAtaques().catch(tratarErro));
});

document.getElementById("btn-anterior").addEventListener("click", () => {
  estado.pagina--;
  carregarAtaques().catch(tratarErro);
});

document.getElementById("btn-proxima").addEventListener("click", () => {
  estado.pagina++;
  carregarAtaques().catch(tratarErro);
});