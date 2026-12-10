// ============================================================================
// BOP-GAMES 2026 — PRO TELEMETRY & LIVE RACE ENGINE
// ============================================================================

const ROTEIRO_ETAPAS = [
  { numero: 1, nome: "Prólogo de Bogotá", terreno: "Contrarrelógio", distanciaKm: 18.5, altMax: 2640 },
  { numero: 2, nome: "Circuito das Savanas", terreno: "Plana", distanciaKm: 176.0, altMax: 920 },
  { numero: 3, nome: "Vale do Cauca", terreno: "Plana", distanciaKm: 192.4, altMax: 1050 },
  { numero: 4, nome: "Serra de Quito", terreno: "Ondulada", distanciaKm: 158.0, altMax: 2150 },
  { numero: 5, nome: "Rota do Pacífico", terreno: "Plana", distanciaKm: 204.5, altMax: 640 },
  { numero: 6, nome: "Passo do Cotopaxi", terreno: "Alta Montanha", distanciaKm: 165.2, altMax: 3680 },
  { numero: 7, nome: "Cânion Andino", terreno: "Ondulada", distanciaKm: 171.8, altMax: 1980 },
  { numero: 8, nome: "Planície Costeira", terreno: "Plana", distanciaKm: 188.0, altMax: 410 },
  { numero: 9, nome: "Cordilheira Branca", terreno: "Alta Montanha", distanciaKm: 154.6, altMax: 3890 },
  { numero: 10, nome: "CRI de Lima", terreno: "Contrarrelógio", distanciaKm: 36.0, altMax: 310 },
  { numero: 11, nome: "Travessia do Atacama", terreno: "Plana", distanciaKm: 198.0, altMax: 1180 },
  { numero: 12, nome: "Quebrada de Humahuaca", terreno: "Ondulada", distanciaKm: 162.5, altMax: 2420 },
  { numero: 13, nome: "Subida de Mendoza", terreno: "Alta Montanha", distanciaKm: 149.0, altMax: 3250 },
  { numero: 14, nome: "Etapa Rainha — Aconcágua", terreno: "Alta Montanha", distanciaKm: 182.3, altMax: 4120 },
  { numero: 15, nome: "Pampas Argentinos", terreno: "Plana", distanciaKm: 210.0, altMax: 520 },
  { numero: 16, nome: "Colinas do Uruguai", terreno: "Ondulada", distanciaKm: 167.4, altMax: 1140 },
  { numero: 17, nome: "Serra do Rio do Rastro", terreno: "Alta Montanha", distanciaKm: 143.8, altMax: 2840 },
  { numero: 18, nome: "Litoral Catarinense", terreno: "Plana", distanciaKm: 185.0, altMax: 390 },
  { numero: 19, nome: "Mantiqueira Clássica", terreno: "Ondulada", distanciaKm: 159.2, altMax: 2060 },
  { numero: 20, nome: "CRI da Pampulha", terreno: "Contrarrelógio", distanciaKm: 31.5, altMax: 860 },
  { numero: 21, nome: "Grande Final — São Paulo", terreno: "Plana", distanciaKm: 125.0, altMax: 790 },
];

const PALETA_ATLETAS = [
  "#facc15", "#22d3ee", "#fb7185", "#34d399",
  "#a78bfa", "#fb923c", "#38bdf8", "#f472b6", "#a3e635", "#2dd4bf"
];

const TITULOS_VIEWS = {
  "view-dashboard": "Visão Geral & Classificação da Volta",
  "view-live": "Transmissão & Replay Ao Vivo — 21 Etapas",
  "view-duelo": "Telemetria & Confronto Direto (Head-to-Head)",
  "view-etapas": "Altimetria & Resultados Oficiais por Etapa",
  "view-gestao": "Central de Inscrições & Cronometragem Manual",
};

let ciclistas = [];
let filtroTexto = "";
let filtroEquipe = "";
let liveEtapaAtual = 1;
let liveTimer = null;

// ============================================================================
// UTILITÁRIOS DE TEMPO, FORMATAÇÃO E CORES
// ============================================================================

function formatarCompleto(seg) {
  const abs = Math.abs(Math.round(seg));
  const h = Math.floor(abs / 3600);
  const m = Math.floor((abs % 3600) / 60);
  const s = abs % 60;
  return `${String(h).padStart(2, "0")}h ${String(m).padStart(2, "0")}m ${String(s).padStart(2, "0")}s`;
}

function formatarHMS(seg) {
  const abs = Math.abs(Math.round(seg));
  const h = Math.floor(abs / 3600);
  const m = Math.floor((abs % 3600) / 60);
  const s = abs % 60;
  return `${String(h).padStart(2, "0")}:${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`;
}

function formatarMinSeg(seg) {
  const abs = Math.abs(Math.round(seg));
  const min = Math.floor(abs / 60);
  const s = abs % 60;
  return `${min} min e ${String(s).padStart(2, "0")} seg`;
}

function somarHoraChegada(horaIniStr, duracaoSeg) {
  const partes = (horaIniStr || "11:30:00").split(":").map(Number);
  const baseSeg = (partes[0] || 0) * 3600 + (partes[1] || 0) * 60 + (partes[2] || 0);
  const chegada = (baseSeg + duracaoSeg) % 86400;
  return formatarHMS(chegada);
}

function iniciais(nome) {
  return nome
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0].toUpperCase())
    .join("");
}

function corAtleta(numero) {
  return PALETA_ATLETAS[numero % PALETA_ATLETAS.length];
}

function mostrarToast(mensagem) {
  const box = document.getElementById("toastContainer");
  const el = document.createElement("div");
  el.className = "toast";
  el.textContent = mensagem;
  box.appendChild(el);
  setTimeout(() => el.remove(), 3400);
}

function jerseySvg(corPrimaria, polka = false) {
  const dots = polka
    ? `<circle cx="12" cy="10" r="1.4" fill="#fff"/><circle cx="8.5" cy="14" r="1.4" fill="#fff"/><circle cx="15.5" cy="14" r="1.4" fill="#fff"/><circle cx="12" cy="18" r="1.4" fill="#fff"/>`
    : "";
  return `
    <svg width="28" height="28" viewBox="0 0 24 24" fill="${corPrimaria}" stroke="rgba(255,255,255,0.45)" stroke-width="1">
      <path d="M16 3l5 3-2 4-3-1v12H8V9L5 10 3 6l5-3c1 1.6 2.4 2.4 4 2.4S15 4.6 16 3z"/>
      ${dots}
    </svg>
  `;
}

// ============================================================================
// CÁLCULOS DE DOMÍNIO
// ============================================================================

function tempoTotalCiclista(c, ateEtapa = 21) {
  let soma = 0;
  for (let n = 1; n <= ateEtapa; n++) {
    if (c.etapas[n]) soma += c.etapas[n].duracaoSeg;
  }
  return soma;
}

function distanciaTotalCiclista(c, ateEtapa = 21) {
  let soma = 0;
  for (let n = 1; n <= ateEtapa; n++) {
    if (c.etapas[n]) soma += c.etapas[n].distanciaKm;
  }
  return soma;
}

function etapasConcluidas(c, ateEtapa = 21) {
  let qtd = 0;
  for (let n = 1; n <= ateEtapa; n++) {
    if (c.etapas[n]) qtd++;
  }
  return qtd;
}

function velocidadeMediaGeral(c) {
  const seg = tempoTotalCiclista(c);
  if (seg <= 0) return 0;
  return distanciaTotalCiclista(c) / (seg / 3600);
}

function gerarEtapasParaAtleta(numero, equipe, talento = 1.0, especialidade = "allrounder") {
  const etapas = {};
  const dataBase = new Date(2026, 6, 5);

  ROTEIRO_ETAPAS.forEach((rot, idx) => {
    const d = new Date(dataBase);
    d.setDate(dataBase.getDate() + idx + (idx >= 9 ? 1 : 0) + (idx >= 15 ? 1 : 0));
    const dataFmt = d.toLocaleDateString("pt-BR");

    let velBase = 44.2;
    if (rot.terreno === "Contrarrelógio") velBase = 49.5;
    else if (rot.terreno === "Alta Montanha") velBase = 34.8;
    else if (rot.terreno === "Ondulada") velBase = 40.5;

    let bonus = 1.0;
    if (rot.terreno === "Alta Montanha" && (equipe.includes("Condor") || especialidade === "climber")) bonus = 0.986;
    else if (rot.terreno === "Plana" && (equipe.includes("Pampa") || especialidade === "sprinter")) bonus = 0.989;
    else if (rot.terreno === "Contrarrelógio" && (equipe.includes("Andes") || especialidade === "tt")) bonus = 0.985;

    const segIdeal = (rot.distanciaKm / velBase) * 3600;
    const oscilacao = 0.989 + Math.random() * 0.023;
    const duracaoSeg = Math.max(60, Math.round(segIdeal * talento * bonus * oscilacao));

    const horaInicial = rot.terreno === "Contrarrelógio"
      ? `14:${String((numero % 10) * 4).padStart(2, "0")}:00`
      : "11:30:00";

    etapas[rot.numero] = {
      numero: rot.numero,
      data: dataFmt,
      horaInicial,
      terreno: rot.terreno,
      distanciaKm: rot.distanciaKm,
      duracaoSeg,
    };
  });

  return etapas;
}

function simularCompeticao(notificar = false) {
  const plantel = [
    { nome: "Pedro Marçal", numero: 101, cidade: "Belo Horizonte - Brasil", equipe: "Andes Pro Cycling", talento: 0.991, esp: "tt" },
    { nome: "Mateo Rojas", numero: 102, cidade: "Bogotá - Colômbia", equipe: "Condor Escaladores", talento: 0.990, esp: "climber" },
    { nome: "Valentín Gómez", numero: 103, cidade: "Mendoza - Argentina", equipe: "Pampa Sprint Team", talento: 0.995, esp: "sprinter" },
    { nome: "Lucas Ferreira", numero: 104, cidade: "Curitiba - Brasil", equipe: "Andes Pro Cycling", talento: 1.001, esp: "allrounder" },
    { nome: "Santiago Silva", numero: 105, cidade: "Santiago - Chile", equipe: "Pacífico Sul Cycling", talento: 0.996, esp: "allrounder" },
    { nome: "Diego Vargas", numero: 106, cidade: "Quito - Equador", equipe: "Condor Escaladores", talento: 0.993, esp: "climber" },
    { nome: "Martín Cáceres", numero: 107, cidade: "Montevidéu - Uruguai", equipe: "Pampa Sprint Team", talento: 1.004, esp: "sprinter" },
    { nome: "Emiliano Cruz", numero: 108, cidade: "Guadalajara - México", equipe: "Azteca Racing", talento: 0.999, esp: "allrounder" },
  ];

  ciclistas = plantel.map((atleta) => ({
    nome: atleta.nome,
    numero: atleta.numero,
    cidade: atleta.cidade,
    equipe: atleta.equipe,
    pontosMontanha: 0,
    pontosSprint: 0,
    vitoriasEtapa: 0,
    etapas: gerarEtapasParaAtleta(atleta.numero, atleta.equipe, atleta.talento, atleta.esp),
  }));

  recalcularPontuacoes();
  atualizarTodaInterface();
  if (notificar) {
    mostrarToast("🎲 Nova temporada oficial das 21 etapas simulada!");
  }
}

function obterClassificacaoGeral(ateEtapa = 21) {
  return [...ciclistas].sort((a, b) => {
    const ea = etapasConcluidas(a, ateEtapa);
    const eb = etapasConcluidas(b, ateEtapa);
    if (eb !== ea) return eb - ea;
    return tempoTotalCiclista(a, ateEtapa) - tempoTotalCiclista(b, ateEtapa);
  });
}

function obterClassificacaoEtapa(numEtapa) {
  return ciclistas
    .filter((c) => c.etapas[numEtapa])
    .sort((a, b) => a.etapas[numEtapa].duracaoSeg - b.etapas[numEtapa].duracaoSeg);
}

function recalcularPontuacoes() {
  ciclistas.forEach((c) => {
    c.pontosMontanha = 0;
    c.pontosSprint = 0;
    c.vitoriasEtapa = 0;
  });

  const tabSprint = [25, 20, 16, 13, 10, 8, 6, 4, 2, 1];
  const tabMontanha = [20, 15, 12, 10, 8, 6, 4, 2];

  for (let n = 1; n <= 21; n++) {
    const ordem = obterClassificacaoEtapa(n);
    if (!ordem.length) continue;
    ordem[0].vitoriasEtapa += 1;
    const terreno = ordem[0].etapas[n].terreno;

    ordem.forEach((c, idx) => {
      if (idx < tabSprint.length) {
        let pts = tabSprint[idx];
        if (terreno === "Alta Montanha" || terreno === "Contrarrelógio") {
          pts = Math.max(1, Math.floor(pts / 2));
        }
        c.pontosSprint += pts;
      }
      if (terreno === "Alta Montanha" && idx < tabMontanha.length) {
        c.pontosMontanha += tabMontanha[idx];
      } else if (terreno === "Ondulada" && idx < 5) {
        c.pontosMontanha += Math.floor(tabMontanha[idx] / 2);
      }
    });
  }
}

function obterRankingEquipes() {
  const mapa = {};
  obterClassificacaoGeral().forEach((c) => {
    if (etapasConcluidas(c) === 0) return;
    if (!mapa[c.equipe]) mapa[c.equipe] = [];
    mapa[c.equipe].push(tempoTotalCiclista(c));
  });

  return Object.entries(mapa)
    .map(([equipe, tempos]) => {
      const top2 = tempos.slice(0, 2);
      const soma = top2.length === 2 ? top2[0] + top2[1] : top2[0] * 2;
      return { equipe, atletas: tempos.length, tempoRef: soma };
    })
    .sort((a, b) => a.tempoRef - b.tempoRef);
}

// ============================================================================
// RENDERIZAÇÃO DE COMPONENTES VISUAIS PREMIUM
// ============================================================================

function renderizarKpisSidebar() {
  const kmRoteiro = ROTEIRO_ETAPAS.reduce((acc, r) => acc + r.distanciaKm, 0);
  document.getElementById("kpiTotalKm").textContent = `${kmRoteiro.toFixed(1)} km`;

  let maxVel = 0;
  ciclistas.forEach((c) => {
    Object.values(c.etapas).forEach((e) => {
      const v = e.distanciaKm / (e.duracaoSeg / 3600);
      if (v > maxVel) maxVel = v;
    });
  });
  document.getElementById("kpiMaxSpeed").textContent = maxVel > 0 ? `${maxVel.toFixed(2)} km/h` : "--";
}

function renderizarCamisas() {
  const geral = obterClassificacaoGeral();
  const montanha = [...ciclistas].sort((a, b) => b.pontosMontanha - a.pontosMontanha);
  const sprint = [...ciclistas].sort((a, b) => b.pontosSprint - a.pontosSprint);
  const equipes = obterRankingEquipes();
  const grid = document.getElementById("jerseysGrid");

  if (!geral.length) {
    grid.innerHTML = "";
    return;
  }

  grid.innerHTML = `
    <div class="j-card j-yellow" data-rider="${geral[0].numero}">
      <div class="jersey-svg-wrap">${jerseySvg("#facc15")}</div>
      <div class="j-info">
        <div class="j-eyebrow">Camisa Amarela • Líder Geral</div>
        <div class="j-name">${geral[0].nome}</div>
        <div class="j-sub">#${geral[0].numero} • ${formatarCompleto(tempoTotalCiclista(geral[0]))}</div>
      </div>
    </div>

    <div class="j-card j-polka" data-rider="${montanha[0].numero}">
      <div class="jersey-svg-wrap">${jerseySvg("#fb7185", true)}</div>
      <div class="j-info">
        <div class="j-eyebrow">Camisa de Bolinhas • Montanha</div>
        <div class="j-name">${montanha[0].nome}</div>
        <div class="j-sub">${montanha[0].pontosMontanha} PTS • ${montanha[0].equipe}</div>
      </div>
    </div>

    <div class="j-card j-green" data-rider="${sprint[0].numero}">
      <div class="jersey-svg-wrap">${jerseySvg("#34d399")}</div>
      <div class="j-info">
        <div class="j-eyebrow">Camisa Verde • Velocista</div>
        <div class="j-name">${sprint[0].nome}</div>
        <div class="j-sub">${sprint[0].pontosSprint} PTS • ${sprint[0].vitoriasEtapa} vitórias</div>
      </div>
    </div>

    <div class="j-card j-cyan">
      <div class="jersey-svg-wrap">${jerseySvg("#22d3ee")}</div>
      <div class="j-info">
        <div class="j-eyebrow">Melhor Equipe da Volta</div>
        <div class="j-name">${equipes[0]?.equipe || "-"}</div>
        <div class="j-sub">${equipes[0] ? formatarCompleto(equipes[0].tempoRef) : "-"}</div>
      </div>
    </div>
  `;

  grid.querySelectorAll("[data-rider]").forEach((card) => {
    card.addEventListener("click", () => abrirModalCiclista(Number(card.dataset.rider)));
  });
}

function renderizarPodio() {
  const geral = obterClassificacaoGeral();
  const stage = document.getElementById("podiumStage");
  if (geral.length < 3) {
    stage.innerHTML = `<p class="muted">Inscreva ao menos 3 ciclistas para visualizar o pódio 3D.</p>`;
    return;
  }

  const t1 = tempoTotalCiclista(geral[0]);
  const ordemPodio = [
    { c: geral[1], pos: "2º", cls: "p-second", gap: `+${formatarMinSeg(tempoTotalCiclista(geral[1]) - t1)}` },
    { c: geral[0], pos: "1º", cls: "p-first", gap: "CAMPEÃO GERAL" },
    { c: geral[2], pos: "3º", cls: "p-third", gap: `+${formatarMinSeg(tempoTotalCiclista(geral[2]) - t1)}` },
  ];

  stage.innerHTML = ordemPodio
    .map(
      (item) => `
      <div class="podium-pillar ${item.cls}" data-rider="${item.c.numero}">
        <div class="p-avatar" style="background:${corAtleta(item.c.numero)}22; color:${corAtleta(item.c.numero)}">
          ${iniciais(item.c.nome)}
        </div>
        <div class="p-name">${item.c.nome}</div>
        <div class="p-time">${formatarCompleto(tempoTotalCiclista(item.c))}</div>
        <div class="p-pedestal">
          <span>${item.pos}</span>
          <span class="p-gap-pill">${item.gap}</span>
        </div>
      </div>
    `
    )
    .join("");

  stage.querySelectorAll("[data-rider]").forEach((el) => {
    el.addEventListener("click", () => abrirModalCiclista(Number(el.dataset.rider)));
  });
}

function renderizarGraficoEvolucaoGC() {
  const geral = obterClassificacaoGeral().slice(0, 5);
  const container = document.getElementById("gcEvolutionChart");
  const legend = document.getElementById("gcEvolutionLegend");

  if (geral.length < 2) {
    container.innerHTML = "";
    legend.innerHTML = "";
    return;
  }

  // Calcula o gap acumulado em relação ao líder de cada etapa (1..21)
  const series = geral.map((c) => ({ ciclista: c, cor: corAtleta(c.numero), gaps: [] }));
  let maxGap = 30;

  for (let n = 1; n <= 21; n++) {
    let menorAcumulado = Infinity;
    geral.forEach((c) => {
      const t = tempoTotalCiclista(c, n);
      if (t > 0 && t < menorAcumulado) menorAcumulado = t;
    });

    series.forEach((s) => {
      const t = tempoTotalCiclista(s.ciclista, n);
      const gap = menorAcumulado < Infinity && t > 0 ? t - menorAcumulado : 0;
      if (gap > maxGap) maxGap = gap;
      s.gaps.push(gap);
    });
  }

  const W = 680;
  const H = 185;
  const padL = 44;
  const padR = 16;
  const padT = 14;
  const padB = 26;
  const plotW = W - padL - padR;
  const plotH = H - padT - padB;

  const xFor = (idx) => padL + (idx / 20) * plotW;
  // Topo (y = padT) é 0s de atraso (Líder no topo!)
  const yFor = (gap) => padT + (gap / maxGap) * plotH;

  const gridLines = [0, 0.5, 1].map((frac) => {
    const y = padT + frac * plotH;
    const val = Math.round(frac * maxGap);
    const label = val === 0 ? "LÍDER" : `+${Math.floor(val / 60)}m${String(val % 60).padStart(2, "0")}s`;
    return `
      <line x1="${padL}" y1="${y}" x2="${W - padR}" y2="${y}" stroke="rgba(255,255,255,0.07)" stroke-dasharray="4 4"/>
      <text x="${padL - 6}" y="${y + 4}" text-anchor="end" fill="#64748b" font-size="10" font-family="JetBrains Mono">${label}</text>
    `;
  }).join("");

  const stageTicks = [1, 5, 10, 14, 18, 21].map((st) => {
    const x = xFor(st - 1);
    return `<text x="${x}" y="${H - 5}" text-anchor="middle" fill="#64748b" font-size="10" font-family="JetBrains Mono">E${String(st).padStart(2, "0")}</text>`;
  }).join("");

  const polylines = series.map((s, idx) => {
    const pts = s.gaps.map((g, i) => `${xFor(i).toFixed(1)},${yFor(g).toFixed(1)}`).join(" ");
    const lastY = yFor(s.gaps[s.gaps.length - 1]);
    return `
      <polyline fill="none" stroke="${s.cor}" stroke-width="${idx === 0 ? 3 : 2}" stroke-linecap="round" stroke-linejoin="round" points="${pts}" opacity="0.92"/>
      <circle cx="${xFor(20)}" cy="${lastY}" r="4" fill="${s.cor}"/>
    `;
  }).join("");

  container.innerHTML = `
    <svg viewBox="0 0 ${W} ${H}" preserveAspectRatio="none">
      ${gridLines}
      ${stageTicks}
      ${polylines}
    </svg>
  `;

  legend.innerHTML = series
    .map(
      (s, i) => `
      <span class="legend-item">
        <span class="legend-swatch" style="background:${s.cor}"></span>
        <strong>${i + 1}º ${s.ciclista.nome}</strong>
      </span>
    `
    )
    .join("");
}

function renderizarTabelaGeralESidebar() {
  const geralCompleto = obterClassificacaoGeral();
  const tempoLider = geralCompleto[0] ? tempoTotalCiclista(geralCompleto[0]) : 0;
  const etapasLider = geralCompleto[0] ? etapasConcluidas(geralCompleto[0]) : 21;

  // Atualizar filtro de equipes
  const selEq = document.getElementById("selFiltroEquipe");
  const equipesUnicas = [...new Set(ciclistas.map((c) => c.equipe))].sort();
  const valorAtualEq = selEq.value;
  selEq.innerHTML = `<option value="">Todas as Equipes (${equipesUnicas.length})</option>` +
    equipesUnicas.map((eq) => `<option value="${eq}">${eq}</option>`).join("");
  if (equipesUnicas.includes(valorAtualEq)) selEq.value = valorAtualEq;

  const filtrados = geralCompleto.filter((c) => {
    if (filtroEquipe && c.equipe !== filtroEquipe) return false;
    if (!filtroTexto) return true;
    const q = filtroTexto.toLowerCase();
    return (
      c.nome.toLowerCase().includes(q) ||
      c.cidade.toLowerCase().includes(q) ||
      c.equipe.toLowerCase().includes(q) ||
      String(c.numero).includes(q)
    );
  });

  document.getElementById("totalAtletasPill").textContent = `${filtrados.length} de ${geralCompleto.length} atletas`;

  const tbody = document.querySelector("#tabelaGeral tbody");
  if (!filtrados.length) {
    tbody.innerHTML = `<tr><td colspan="8" class="muted">Nenhum ciclista corresponde aos filtros aplicados.</td></tr>`;
  } else {
    tbody.innerHTML = filtrados
      .map((c) => {
        const posReal = geralCompleto.indexOf(c) + 1;
        const rankCls = posReal === 1 ? "rank-1" : posReal === 2 ? "rank-2" : posReal === 3 ? "rank-3" : "";
        const t = tempoTotalCiclista(c);
        const ec = etapasConcluidas(c);
        const pct = Math.round((ec / 21) * 100);
        const cor = corAtleta(c.numero);

        let gapHtml = `<span class="gap-leader">LÍDER 💛</span>`;
        if (posReal > 1) {
          gapHtml = ec < etapasLider
            ? `<span class="muted">-${etapasLider - ec} etapa(s)</span>`
            : `<span class="gap-time">+${formatarMinSeg(t - tempoLider)}</span>`;
        }

        return `
          <tr data-rider="${c.numero}">
            <td><span class="rank-pill ${rankCls}">${posReal}º</span></td>
            <td>
              <div class="rider-cell">
                <div class="avatar-sm" style="background:${cor}">${iniciais(c.nome)}</div>
                <div>
                  <div class="rider-title">
                    <span>${c.nome}</span>
                    <span class="dorsal-tag">#${c.numero}</span>
                  </div>
                  <div class="rider-origin">${c.cidade}</div>
                </div>
              </div>
            </td>
            <td>${c.equipe}</td>
            <td>
              <div class="mono" style="font-size:0.78rem">${ec}/21 etapas</div>
              <div class="progress-mini"><span style="width:${pct}%"></span></div>
            </td>
            <td class="mono"><strong>${formatarCompleto(t)}</strong></td>
            <td>${gapHtml}</td>
            <td class="mono">${velocidadeMediaGeral(c).toFixed(2)} km/h</td>
            <td>
              <div class="mini-badges">
                ${c.vitoriasEtapa > 0 ? `<span class="mini-b" style="color:#facc15">🏁 ${c.vitoriasEtapa} vit</span>` : ""}
                <span class="mini-b" style="color:#fb7185">⛰️ ${c.pontosMontanha}</span>
                <span class="mini-b" style="color:#34d399">⚡ ${c.pontosSprint}</span>
              </div>
            </td>
          </tr>
        `;
      })
      .join("");

    tbody.querySelectorAll("tr[data-rider]").forEach((tr) => {
      tr.addEventListener("click", () => abrirModalCiclista(Number(tr.dataset.rider)));
    });
  }

  // Side Bar Rankings com Barras Proporcionais
  const montanha = [...ciclistas].sort((a, b) => b.pontosMontanha - a.pontosMontanha).slice(0, 5);
  const maxM = Math.max(1, montanha[0]?.pontosMontanha || 1);
  document.getElementById("listaMontanha").innerHTML = montanha
    .map(
      (c, idx) => `
      <div class="bar-row">
        <div class="bar-row-top">
          <span><strong>${idx + 1}º</strong> ${c.nome}</span>
          <strong class="mono" style="color:#fb7185">${c.pontosMontanha} pts</strong>
        </div>
        <div class="bar-track">
          <div class="bar-fill" style="width:${(c.pontosMontanha / maxM) * 100}%; background:linear-gradient(90deg,#fb7185,#f43f5e)"></div>
        </div>
      </div>
    `
    )
    .join("");

  const sprint = [...ciclistas].sort((a, b) => b.pontosSprint - a.pontosSprint).slice(0, 5);
  const maxS = Math.max(1, sprint[0]?.pontosSprint || 1);
  document.getElementById("listaSprint").innerHTML = sprint
    .map(
      (c, idx) => `
      <div class="bar-row">
        <div class="bar-row-top">
          <span><strong>${idx + 1}º</strong> ${c.nome}</span>
          <strong class="mono" style="color:#34d399">${c.pontosSprint} pts</strong>
        </div>
        <div class="bar-track">
          <div class="bar-fill" style="width:${(c.pontosSprint / maxS) * 100}%; background:linear-gradient(90deg,#34d399,#10b981)"></div>
        </div>
      </div>
    `
    )
    .join("");

  const equipes = obterRankingEquipes().slice(0, 5);
  const minEq = equipes[0]?.tempoRef || 1;
  document.getElementById("listaEquipes").innerHTML = equipes
    .map((eq, idx) => {
      const diff = idx === 0 ? "LÍDER" : `+${formatarMinSeg(eq.tempoRef - minEq)}`;
      const w = Math.max(60, 100 - idx * 9);
      return `
        <div class="bar-row">
          <div class="bar-row-top">
            <span><strong>${idx + 1}º</strong> ${eq.equipe}</span>
            <strong class="mono" style="color:#22d3ee">${diff}</strong>
          </div>
          <div class="bar-track">
            <div class="bar-fill" style="width:${w}%; background:linear-gradient(90deg,#22d3ee,#0284c7)"></div>
          </div>
        </div>
      `;
    })
    .join("");
}

// ============================================================================
// VIEW 2: REPLAY AO VIVO DAS 21 ETAPAS
// ============================================================================

function renderizarReplayAoVivo() {
  const rot = ROTEIRO_ETAPAS[liveEtapaAtual - 1];
  document.getElementById("liveCurrentNum").textContent = String(liveEtapaAtual).padStart(2, "0");
  document.getElementById("liveStageTitle").textContent =
    `Etapa ${String(liveEtapaAtual).padStart(2, "0")} de 21 — ${rot.nome} (${rot.terreno} • ${rot.distanciaKm} km)`;

  // Stepper das 21 etapas
  const stepper = document.getElementById("liveStageStepper");
  stepper.innerHTML = ROTEIRO_ETAPAS.map((r) => {
    const cls = r.numero === liveEtapaAtual ? "current" : r.numero < liveEtapaAtual ? "done" : "";
    return `<button class="step-node ${cls}" data-st="${r.numero}" title="Etapa ${r.numero}: ${r.nome}">E${String(r.numero).padStart(2, "0")}</button>`;
  }).join("");

  stepper.querySelectorAll("[data-st]").forEach((btn) => {
    btn.addEventListener("click", () => {
      pausarLive();
      liveEtapaAtual = Number(btn.dataset.st);
      renderizarReplayAoVivo();
    });
  });

  // Ranking acumulado até liveEtapaAtual
  const rankingParcial = obterClassificacaoGeral(liveEtapaAtual);
  const lanes = document.getElementById("liveRaceLanes");
  if (!rankingParcial.length) {
    lanes.innerHTML = "";
    return;
  }

  const tLider = tempoTotalCiclista(rankingParcial[0], liveEtapaAtual);
  const tUltimo = tempoTotalCiclista(rankingParcial[rankingParcial.length - 1], liveEtapaAtual);
  const spread = Math.max(60, tUltimo - tLider);

  lanes.innerHTML = rankingParcial
    .map((c, idx) => {
      const t = tempoTotalCiclista(c, liveEtapaAtual);
      const gap = t - tLider;
      // Líder fica com barra mais à frente (98%), demais proporcionalmente atrás
      const progressoVisual = Math.max(42, 98 - (gap / spread) * 46);
      const cor = idx === 0 ? "#facc15" : corAtleta(c.numero);
      const gapTxt = idx === 0 ? "CAMISA AMARELA" : `+${formatarMinSeg(gap)}`;

      return `
        <div class="race-lane">
          <div class="lane-rider">${idx + 1}º ${c.nome} <span class="muted">#${c.numero}</span></div>
          <div class="lane-bar-bg">
            <div class="lane-bar-fill" style="width:${progressoVisual.toFixed(1)}%; background:linear-gradient(90deg, ${cor}33, ${cor})">
              🚴
            </div>
          </div>
          <div class="lane-telemetry">
            <strong>${formatarCompleto(t)}</strong>
            <div style="color:${idx === 0 ? "#facc15" : "#fb7185"}; font-size:0.72rem">${gapTxt}</div>
          </div>
        </div>
      `;
    })
    .join("");

  // Destaques da etapa atual
  const ordemEtapa = obterClassificacaoEtapa(liveEtapaAtual);
  const vencEtapa = ordemEtapa[0];
  const segColocado = ordemEtapa[1];
  const hl = document.getElementById("liveStageHighlights");

  if (vencEtapa) {
    const tempoVenc = vencEtapa.etapas[liveEtapaAtual].duracaoSeg;
    const vantagemEtapa = segColocado
      ? formatarMinSeg(segColocado.etapas[liveEtapaAtual].duracaoSeg - tempoVenc)
      : "0 min e 00 seg";

    hl.innerHTML = `
      <div class="hl-box">
        <span>🏁 Vencedor da Etapa ${String(liveEtapaAtual).padStart(2, "0")}</span>
        <strong style="color:#34d399">${vencEtapa.nome} (${formatarHMS(tempoVenc)})</strong>
      </div>
      <div class="hl-box">
        <span>⏱️ Margem de Vitória na Etapa</span>
        <strong>+${vantagemEtapa} sobre ${segColocado ? segColocado.nome : "-"}</strong>
      </div>
      <div class="hl-box">
        <span>💛 Líder Geral Após a Etapa ${String(liveEtapaAtual).padStart(2, "0")}</span>
        <strong style="color:#facc15">${rankingParcial[0].nome} (${rankingParcial[0].equipe})</strong>
      </div>
      <div class="hl-box">
        <span>⛰️ Altitude Máxima da Etapa</span>
        <strong>${rot.altMax} m (${rot.terreno})</strong>
      </div>
    `;
  }
}

function alternarPlayLive() {
  if (liveTimer) {
    pausarLive();
    return;
  }
  if (liveEtapaAtual >= 21) liveEtapaAtual = 1;
  const btn = document.getElementById("btnLivePlay");
  btn.textContent = "⏸ Pausar Transmissão";
  const delay = Number(document.getElementById("selLiveSpeed").value) || 750;

  renderizarReplayAoVivo();
  liveTimer = setInterval(() => {
    if (liveEtapaAtual < 21) {
      liveEtapaAtual++;
      renderizarReplayAoVivo();
    } else {
      pausarLive();
      mostrarToast("🏆 Chegada Final em São Paulo! Volta das 21 etapas concluída.");
    }
  }, delay);
}

function pausarLive() {
  if (liveTimer) {
    clearInterval(liveTimer);
    liveTimer = null;
  }
  const btn = document.getElementById("btnLivePlay");
  if (btn) btn.textContent = "▶ Iniciar Transmissão";
}

// ============================================================================
// VIEW 3: CONFRONTO DIRETO (HEAD-TO-HEAD), RADAR SVG & TUG OF WAR
// ============================================================================

function popularSelectsCiclistas() {
  const selA = document.getElementById("selCiclistaA");
  const selB = document.getElementById("selCiclistaB");
  const selCad = document.getElementById("selCiclistaCadastro");

  const prevA = selA.value;
  const prevB = selB.value;

  const opts = ciclistas
    .map((c) => `<option value="${c.numero}">#${c.numero} — ${c.nome} (${c.equipe})</option>`)
    .join("");

  selA.innerHTML = opts;
  selB.innerHTML = opts;
  selCad.innerHTML = opts;

  if (prevA && ciclistas.some((c) => String(c.numero) === prevA)) selA.value = prevA;
  if (prevB && ciclistas.some((c) => String(c.numero) === prevB)) {
    selB.value = prevB;
  } else if (ciclistas.length > 1) {
    selB.selectedIndex = 1;
  }
}

function renderizarConfrontoDireto() {
  const numA = Number(document.getElementById("selCiclistaA").value);
  const numB = Number(document.getElementById("selCiclistaB").value);
  const numEtapa = Number(document.getElementById("selEtapaDuelo").value);

  const cA = ciclistas.find((c) => c.numero === numA);
  const cB = ciclistas.find((c) => c.numero === numB);
  if (!cA || !cB) return;

  const tA = tempoTotalCiclista(cA);
  const tB = tempoTotalCiclista(cB);

  const renderFighterStats = (c, t) => `
    <div class="f-kpi"><span>TEMPO TOTAL</span><strong>${formatarCompleto(t)}</strong></div>
    <div class="f-kpi"><span>VEL. MÉDIA</span><strong>${velocidadeMediaGeral(c).toFixed(2)} km/h</strong></div>
    <div class="f-kpi"><span>MONTANHA / SPRINT</span><strong>${c.pontosMontanha} / ${c.pontosSprint}</strong></div>
  `;
  document.getElementById("cardFighterA").innerHTML = renderFighterStats(cA, tA);
  document.getElementById("cardFighterB").innerHTML = renderFighterStats(cB, tB);

  // 1) Veredito Geral (Requisito BOP-GAMES: quem terminou à frente + diferença em minutos e segundos)
  const diffGeral = Math.abs(tA - tB);
  const boxGeral = document.getElementById("vereditoGeralBox");
  if (tA < tB) {
    boxGeral.innerHTML = `
      <h4>🏆 Resultado Geral — Soma das 21 Etapas</h4>
      <p class="verdict-headline"><strong style="color:#22d3ee">${cA.nome}</strong> terminou a competição à frente de <strong>${cB.nome}</strong>.</p>
      <div class="verdict-gap-big">Vantagem: ${formatarMinSeg(diffGeral)}</div>
    `;
  } else if (tB < tA) {
    boxGeral.innerHTML = `
      <h4>🏆 Resultado Geral — Soma das 21 Etapas</h4>
      <p class="verdict-headline"><strong style="color:#fb7185">${cB.nome}</strong> terminou a competição à frente de <strong>${cA.nome}</strong>.</p>
      <div class="verdict-gap-big">Vantagem: ${formatarMinSeg(diffGeral)}</div>
    `;
  } else {
    boxGeral.innerHTML = `
      <h4>🏆 Resultado Geral — Soma das 21 Etapas</h4>
      <p class="verdict-headline">Empate técnico absoluto entre <strong>${cA.nome}</strong> e <strong>${cB.nome}</strong>!</p>
      <div class="verdict-gap-big">0 min e 00 seg</div>
    `;
  }

  // 2) Veredito da Etapa Escolhida
  const eA = cA.etapas[numEtapa];
  const eB = cB.etapas[numEtapa];
  const boxEtapa = document.getElementById("vereditoEtapaBox");
  const rot = ROTEIRO_ETAPAS[numEtapa - 1];

  if (!eA || !eB) {
    boxEtapa.innerHTML = `<h4>🏁 Confronto na Etapa ${numEtapa}</h4><p class="muted">Um dos atletas não possui tempo registrado nesta etapa.</p>`;
  } else {
    const diffEt = Math.abs(eA.duracaoSeg - eB.duracaoSeg);
    const vencedorNome = eA.duracaoSeg < eB.duracaoSeg ? cA.nome : eB.duracaoSeg < eA.duracaoSeg ? cB.nome : null;
    const corVenc = eA.duracaoSeg < eB.duracaoSeg ? "#22d3ee" : "#fb7185";

    boxEtapa.innerHTML = `
      <h4>🏁 Confronto na Etapa ${String(numEtapa).padStart(2, "0")} (${rot.terreno})</h4>
      <p class="verdict-headline">
        ${
          vencedorNome
            ? `<strong style="color:${corVenc}">${vencedorNome}</strong> terminou a Etapa ${numEtapa} à frente (${formatarHMS(eA.duracaoSeg)} vs ${formatarHMS(eB.duracaoSeg)}).`
            : `Empate exato na Etapa ${numEtapa} (${formatarHMS(eA.duracaoSeg)})!`
        }
      </p>
      <div class="verdict-gap-big">Diferença: ${formatarMinSeg(diffEt)}</div>
    `;
  }

  // 3) Radar SVG de 4 Eixos (Montanha, Sprint, Contrarrelógio, Regularidade)
  renderizarRadarDuelo(cA, cB);

  // 4) Gráfico Cabo de Guerra (Tug of War) das 21 Etapas
  let maxDelta = 15;
  const deltas = [];
  for (let n = 1; n <= 21; n++) {
    const stA = cA.etapas[n];
    const stB = cB.etapas[n];
    if (!stA || !stB) {
      deltas.push({ n, delta: 0, disp: false });
      continue;
    }
    // delta negativo => A foi mais rápido; positivo => B foi mais rápido
    const d = stA.duracaoSeg - stB.duracaoSeg;
    if (Math.abs(d) > maxDelta) maxDelta = Math.abs(d);
    deltas.push({ n, delta: d, disp: true, terreno: stA.terreno });
  }

  const tug = document.getElementById("tugOfWarChart");
  tug.innerHTML = deltas
    .map((item) => {
      if (!item.disp) return "";
      const pct = Math.min(100, (Math.abs(item.delta) / maxDelta) * 100);
      const aVenceu = item.delta < 0;
      const bVenceu = item.delta > 0;
      const labelVenc = aVenceu
        ? `<span style="color:#22d3ee">${cA.nome.split(" ")[0]} +${formatarMinSeg(Math.abs(item.delta))}</span>`
        : bVenceu
        ? `<span style="color:#fb7185">${cB.nome.split(" ")[0]} +${formatarMinSeg(Math.abs(item.delta))}</span>`
        : `<span class="muted">Empate</span>`;

      return `
        <div class="tug-row ${item.n === numEtapa ? "selected" : ""}" data-st="${item.n}">
          <div class="mono" style="font-size:0.76rem">
            <strong>E${String(item.n).padStart(2, "0")}</strong> <span class="muted">${item.terreno.slice(0, 8)}</span>
          </div>
          <div class="tug-axis">
            <div class="tug-half-left">
              ${aVenceu ? `<div class="tug-bar-a" style="width:${pct}%"></div>` : ""}
            </div>
            <div class="tug-center-line"></div>
            <div class="tug-half-right">
              ${bVenceu ? `<div class="tug-bar-b" style="width:${pct}%"></div>` : ""}
            </div>
          </div>
          <div class="mono" style="font-size:0.73rem; text-align:right">${labelVenc}</div>
        </div>
      `;
    })
    .join("");

  tug.querySelectorAll("[data-st]").forEach((row) => {
    row.addEventListener("click", () => {
      document.getElementById("selEtapaDuelo").value = row.dataset.st;
      renderizarConfrontoDireto();
    });
  });
}

function renderizarRadarDuelo(cA, cB) {
  const velPorTerreno = (c, tipo) => {
    const lista = Object.values(c.etapas).filter((e) => e.terreno === tipo);
    if (!lista.length) return 35;
    const km = lista.reduce((s, e) => s + e.distanciaKm, 0);
    const h = lista.reduce((s, e) => s + e.duracaoSeg, 0) / 3600;
    return km / h;
  };

  const metricas = [
    { label: "MONTANHA", a: Math.min(1, velPorTerreno(cA, "Alta Montanha") / 38), b: Math.min(1, velPorTerreno(cB, "Alta Montanha") / 38) },
    { label: "CRI", a: Math.min(1, velPorTerreno(cA, "Contrarrelógio") / 53), b: Math.min(1, velPorTerreno(cB, "Contrarrelógio") / 53) },
    { label: "SPRINT", a: Math.min(1, 0.35 + cA.pontosSprint / 260), b: Math.min(1, 0.35 + cB.pontosSprint / 260) },
    { label: "GERAL", a: Math.min(1, velocidadeMediaGeral(cA) / 45), b: Math.min(1, velocidadeMediaGeral(cB) / 45) },
  ];

  const cx = 115;
  const cy = 95;
  const R = 64;
  const angs = [-Math.PI / 2, 0, Math.PI / 2, Math.PI];

  const polyFor = (key) =>
    metricas
      .map((m, i) => {
        const r = Math.max(0.2, m[key]) * R;
        return `${(cx + Math.cos(angs[i]) * r).toFixed(1)},${(cy + Math.sin(angs[i]) * r).toFixed(1)}`;
      })
      .join(" ");

  const eixos = metricas
    .map((m, i) => {
      const x = cx + Math.cos(angs[i]) * R;
      const y = cy + Math.sin(angs[i]) * R;
      const lx = cx + Math.cos(angs[i]) * (R + 22);
      const ly = cy + Math.sin(angs[i]) * (R + 14);
      return `
        <line x1="${cx}" y1="${cy}" x2="${x}" y2="${y}" stroke="rgba(255,255,255,0.14)"/>
        <text x="${lx}" y="${ly + 3}" text-anchor="middle" fill="#94a3b8" font-size="9" font-family="JetBrains Mono">${m.label}</text>
      `;
    })
    .join("");

  document.getElementById("duelRadarSvg").innerHTML = `
    <svg width="230" height="190" viewBox="0 0 230 190">
      <circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="rgba(255,255,255,0.08)"/>
      <circle cx="${cx}" cy="${cy}" r="${R * 0.6}" fill="none" stroke="rgba(255,255,255,0.06)"/>
      ${eixos}
      <polygon points="${polyFor("a")}" fill="rgba(34,211,238,0.25)" stroke="#22d3ee" stroke-width="2"/>
      <polygon points="${polyFor("b")}" fill="rgba(251,113,133,0.25)" stroke="#fb7185" stroke-width="2"/>
    </svg>
  `;
}

// ============================================================================
// VIEW 4: ALTIMETRIA SVG & RESULTADOS POR ETAPA
// ============================================================================

function renderizarAltimetriaETabelaEtapa() {
  const numEtapa = Number(document.getElementById("selEtapaRanking").value) || 1;
  const rot = ROTEIRO_ETAPAS[numEtapa - 1];
  const ordem = obterClassificacaoEtapa(numEtapa);

  // Carrossel de cards das 21 etapas
  const carrossel = document.getElementById("stagesCarousel");
  carrossel.innerHTML = ROTEIRO_ETAPAS.map(
    (r) => `
    <div class="st-card ${r.numero === numEtapa ? "active" : ""}" data-st="${r.numero}">
      <div class="st-num">ETAPA ${String(r.numero).padStart(2, "0")}</div>
      <div class="st-type">${r.terreno}</div>
      <div class="st-km">${r.distanciaKm} km • ${r.altMax}m</div>
    </div>
  `
  ).join("");

  carrossel.querySelectorAll("[data-st]").forEach((el) => {
    el.addEventListener("click", () => {
      document.getElementById("selEtapaRanking").value = el.dataset.st;
      renderizarAltimetriaETabelaEtapa();
    });
  });

  const ref = ordem[0]?.etapas[numEtapa];
  document.getElementById("stageTerrainEyebrow").textContent = `ETAPA ${String(numEtapa).padStart(2, "0")} • ${rot.terreno.toUpperCase()}`;
  document.getElementById("tituloEtapaDetalhe").textContent = `${rot.nome} (${rot.distanciaKm} km)`;
  document.getElementById("metaEtapaDetalhe").textContent = ref
    ? `Data Oficial: ${ref.data} • Teto Altimétrico: ${rot.altMax} m acima do nível do mar`
    : `Distância: ${rot.distanciaKm} km`;

  // Gera curva SVG de altimetria realista conforme o terreno
  desenharPerfilAltimetricoSvg(rot);

  const tbody = document.querySelector("#tabelaEtapa tbody");
  if (!ordem.length) {
    tbody.innerHTML = `<tr><td colspan="9" class="muted">Nenhum tempo registrado para esta etapa.</td></tr>`;
    return;
  }

  const melhor = ordem[0].etapas[numEtapa].duracaoSeg;
  tbody.innerHTML = ordem
    .map((c, idx) => {
      const e = c.etapas[numEtapa];
      const vel = e.distanciaKm / (e.duracaoSeg / 3600);
      const chegada = somarHoraChegada(e.horaInicial, e.duracaoSeg);
      const diff = idx === 0
        ? `<span class="gap-leader">VENCEDOR 🏁</span>`
        : `<span class="gap-time">+${formatarMinSeg(e.duracaoSeg - melhor)}</span>`;

      return `
        <tr data-rider="${c.numero}">
          <td><span class="rank-pill ${idx < 3 ? `rank-${idx + 1}` : ""}">${idx + 1}º</span></td>
          <td class="mono">#${c.numero}</td>
          <td><strong>${c.nome}</strong></td>
          <td>${c.equipe}</td>
          <td class="mono">${e.horaInicial}</td>
          <td class="mono">${chegada}</td>
          <td class="mono"><strong>${formatarHMS(e.duracaoSeg)}</strong></td>
          <td>${diff}</td>
          <td class="mono">${vel.toFixed(2)} km/h</td>
        </tr>
      `;
    })
    .join("");

  tbody.querySelectorAll("tr[data-rider]").forEach((tr) => {
    tr.addEventListener("click", () => abrirModalCiclista(Number(tr.dataset.rider)));
  });
}

function desenharPerfilAltimetricoSvg(rot) {
  const W = 820;
  const H = 140;
  const pts = [];
  const N = 28;

  for (let i = 0; i <= N; i++) {
    const t = i / N;
    let elevNorm = 0.2;
    if (rot.terreno === "Alta Montanha") {
      elevNorm = 0.2 + 0.35 * Math.sin(t * Math.PI * 2.2) ** 2 + 0.55 * Math.pow(t, 1.35);
    } else if (rot.terreno === "Ondulada") {
      elevNorm = 0.25 + 0.42 * Math.abs(Math.sin(t * Math.PI * 3.5 + rot.numero));
    } else if (rot.terreno === "Contrarrelógio") {
      elevNorm = 0.18 + 0.14 * Math.sin(t * Math.PI * 1.5);
    } else {
      elevNorm = 0.16 + 0.1 * Math.sin(t * Math.PI * 2 + rot.numero);
    }
    elevNorm = Math.min(0.92, Math.max(0.1, elevNorm));
    const x = 16 + t * (W - 32);
    const y = H - 22 - elevNorm * (H - 40);
    pts.push([x, y]);
  }

  const cor = rot.terreno === "Alta Montanha"
    ? "#fb7185"
    : rot.terreno === "Ondulada"
    ? "#facc15"
    : rot.terreno === "Contrarrelógio"
    ? "#22d3ee"
    : "#34d399";

  const linePath = pts.map((p, i) => `${i === 0 ? "M" : "L"}${p[0].toFixed(1)},${p[1].toFixed(1)}`).join(" ");
  const areaPath = `${linePath} L${pts[pts.length - 1][0].toFixed(1)},${H - 18} L${pts[0][0].toFixed(1)},${H - 18} Z`;

  document.getElementById("elevationProfileSvg").innerHTML = `
    <svg viewBox="0 0 ${W} ${H}" preserveAspectRatio="none">
      <defs>
        <linearGradient id="elevGrad" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="${cor}" stop-opacity="0.45"/>
          <stop offset="100%" stop-color="${cor}" stop-opacity="0.02"/>
        </linearGradient>
      </defs>
      <path d="${areaPath}" fill="url(#elevGrad)"/>
      <path d="${linePath}" fill="none" stroke="${cor}" stroke-width="2.6"/>
      <text x="20" y="16" fill="${cor}" font-size="11" font-family="JetBrains Mono" font-weight="700">
        PICO: ${rot.altMax}m • LARGADA 0 km → CHEGADA ${rot.distanciaKm} km
      </text>
    </svg>
  `;
}

// ============================================================================
// MODAL DE FICHA TÉCNICA & TELEMETRIA DO CICLISTA
// ============================================================================

function abrirModalCiclista(numero) {
  const c = ciclistas.find((x) => x.numero === numero);
  if (!c) return;

  const geral = obterClassificacaoGeral();
  const pos = geral.indexOf(c) + 1;
  const modal = document.getElementById("riderModal");
  const content = document.getElementById("riderModalContent");

  const etapasArr = Object.values(c.etapas).sort((a, b) => a.numero - b.numero);
  let melhorEtapa = null;
  etapasArr.forEach((e) => {
    const v = e.distanciaKm / (e.duracaoSeg / 3600);
    if (!melhorEtapa || v > melhorEtapa.vel) melhorEtapa = { numero: e.numero, vel: v };
  });

  content.innerHTML = `
    <span class="eyebrow">TELEMETRIA OFICIAL DO ATLETA</span>
    <h2>#${c.numero} ${c.nome} — ${pos}º na Classificação Geral</h2>
    <p class="muted">${c.cidade} • Equipe: <strong>${c.equipe}</strong></p>

    <div class="modal-kpi-grid">
      <div class="hl-box">
        <span>Tempo Acumulado</span>
        <strong class="mono">${formatarCompleto(tempoTotalCiclista(c))}</strong>
      </div>
      <div class="hl-box">
        <span>Distância Percorrida</span>
        <strong class="mono">${distanciaTotalCiclista(c).toFixed(1)} km</strong>
      </div>
      <div class="hl-box">
        <span>Velocidade Média Geral</span>
        <strong class="mono">${velocidadeMediaGeral(c).toFixed(2)} km/h</strong>
      </div>
      <div class="hl-box">
        <span>Etapa Mais Veloz</span>
        <strong class="mono">${melhorEtapa ? `E${String(melhorEtapa.numero).padStart(2, "0")} (${melhorEtapa.vel.toFixed(1)} km/h)` : "-"}</strong>
      </div>
    </div>

    <div class="table-container">
      <table class="pro-table">
        <thead>
          <tr>
            <th>Etapa</th>
            <th>Terreno</th>
            <th>Data</th>
            <th>Largada</th>
            <th>Distância</th>
            <th>Duração</th>
            <th>Vel. Média</th>
          </tr>
        </thead>
        <tbody>
          ${etapasArr
            .map((e) => {
              const v = e.distanciaKm / (e.duracaoSeg / 3600);
              return `
                <tr>
                  <td class="mono"><strong>Etapa ${String(e.numero).padStart(2, "0")}</strong></td>
                  <td>${e.terreno}</td>
                  <td class="mono">${e.data}</td>
                  <td class="mono">${e.horaInicial}</td>
                  <td class="mono">${e.distanciaKm.toFixed(1)} km</td>
                  <td class="mono"><strong>${formatarHMS(e.duracaoSeg)}</strong></td>
                  <td class="mono">${v.toFixed(2)} km/h</td>
                </tr>
              `;
            })
            .join("")}
        </tbody>
      </table>
    </div>
  `;

  modal.classList.remove("hidden");
}

// ============================================================================
// EXPORTAÇÃO & IMPORTAÇÃO CSV (COMPATÍVEL COM O BACKEND JAVA)
// ============================================================================

function mapTerrenoParaEnumJava(terreno) {
  if (terreno === "Alta Montanha") return "MONTANHA";
  if (terreno === "Contrarrelógio") return "CONTRARRELOGIO";
  if (terreno === "Ondulada") return "ONDULADA";
  return "PLANA";
}

function mapEnumJavaParaTerreno(val) {
  if (val === "MONTANHA" || val === "Alta Montanha") return "Alta Montanha";
  if (val === "CONTRARRELOGIO" || val === "Contrarrelógio") return "Contrarrelógio";
  if (val === "ONDULADA" || val === "Ondulada") return "Ondulada";
  return "Plana";
}

function exportarCsv() {
  const linhas = ["numero_ciclista;nome;cidade;equipe;etapa;terreno;data;hora_inicial;duracao_seg;distancia_km"];
  ciclistas.forEach((c) => {
    const lista = Object.values(c.etapas);
    if (!lista.length) {
      linhas.push(`${c.numero};${c.nome};${c.cidade};${c.equipe};0;-;-;-;0;0.0`);
    } else {
      lista.forEach((e) => {
        linhas.push(
          `${c.numero};${c.nome};${c.cidade};${c.equipe};${e.numero};${mapTerrenoParaEnumJava(e.terreno)};${e.data};${e.horaInicial};${e.duracaoSeg};${e.distanciaKm.toFixed(2)}`
        );
      });
    }
  });

  const blob = new Blob([linhas.join("\n")], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = "bop_games_resultados.csv";
  a.click();
  URL.revokeObjectURL(url);
  mostrarToast("💾 Arquivo bop_games_resultados.csv exportado!");
}

function importarCsvTexto(conteudo) {
  const linhas = conteudo.split(/\r?\n/).map((l) => l.trim()).filter(Boolean);
  if (linhas.length < 2) {
    mostrarToast("⚠️ Arquivo CSV vazio ou inválido.");
    return;
  }

  const mapa = new Map();
  for (let i = 1; i < linhas.length; i++) {
    const p = linhas[i].split(";");
    if (p.length < 10) continue;
    const numero = Number(p[0]);
    if (!numero) continue;

    if (!mapa.has(numero)) {
      mapa.set(numero, {
        nome: p[1],
        numero,
        cidade: p[2],
        equipe: p[3] || "Independente",
        pontosMontanha: 0,
        pontosSprint: 0,
        vitoriasEtapa: 0,
        etapas: {},
      });
    }

    const numEtapa = Number(p[4]);
    if (numEtapa >= 1 && numEtapa <= 21) {
      mapa.get(numero).etapas[numEtapa] = {
        numero: numEtapa,
        terreno: mapEnumJavaParaTerreno(p[5]),
        data: p[6],
        horaInicial: p[7],
        duracaoSeg: Number(p[8]),
        distanciaKm: Number(p[9]),
      };
    }
  }

  if (mapa.size > 0) {
    ciclistas = [...mapa.values()];
    recalcularPontuacoes();
    atualizarTodaInterface();
    mostrarToast(`✅ ${ciclistas.length} ciclistas importados com sucesso do CSV!`);
  }
}

function atualizarTodaInterface() {
  renderizarKpisSidebar();
  renderizarCamisas();
  renderizarPodio();
  renderizarGraficoEvolucaoGC();
  renderizarTabelaGeralESidebar();
  popularSelectsCiclistas();
  renderizarConfrontoDireto();
  renderizarAltimetriaETabelaEtapa();
  renderizarReplayAoVivo();
}

// ============================================================================
// BOOTSTRAP & LISTENERS
// ============================================================================

document.addEventListener("DOMContentLoaded", () => {
  // Popular selects das 21 etapas
  const optsEtapas = ROTEIRO_ETAPAS.map(
    (r) => `<option value="${r.numero}">Etapa ${String(r.numero).padStart(2, "0")} — ${r.nome} (${r.terreno})</option>`
  ).join("");
  document.getElementById("selEtapaDuelo").innerHTML = optsEtapas;
  document.getElementById("selEtapaRanking").innerHTML = optsEtapas;

  // Navegação da Sidebar
  document.querySelectorAll(".nav-item").forEach((btn) => {
    btn.addEventListener("click", () => {
      pausarLive();
      document.querySelectorAll(".nav-item").forEach((b) => b.classList.remove("active"));
      document.querySelectorAll(".view").forEach((v) => v.classList.remove("active"));

      btn.classList.add("active");
      const target = btn.dataset.view;
      document.getElementById(target).classList.add("active");
      document.getElementById("pageTitle").textContent = TITULOS_VIEWS[target] || "BOP-GAMES";
    });
  });

  // Busca global e filtro de equipe
  document.getElementById("inpBuscaGlobal").addEventListener("input", (e) => {
    filtroTexto = e.target.value.trim();
    renderizarTabelaGeralESidebar();
  });

  document.getElementById("selFiltroEquipe").addEventListener("change", (e) => {
    filtroEquipe = e.target.value;
    renderizarTabelaGeralESidebar();
  });

  // Ações principais
  document.getElementById("btnSimular").addEventListener("click", () => {
    pausarLive();
    simularCompeticao(true);
  });
  document.getElementById("btnExportCsv").addEventListener("click", exportarCsv);
  document.getElementById("inpImportCsv").addEventListener("change", (ev) => {
    const file = ev.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => importarCsvTexto(String(reader.result));
    reader.readAsText(file, "UTF-8");
    ev.target.value = "";
  });

  // Controles do Replay Ao Vivo
  document.getElementById("btnLivePlay").addEventListener("click", alternarPlayLive);
  document.getElementById("btnLivePrev").addEventListener("click", () => {
    pausarLive();
    liveEtapaAtual = Math.max(1, liveEtapaAtual - 1);
    renderizarReplayAoVivo();
  });
  document.getElementById("btnLiveNext").addEventListener("click", () => {
    pausarLive();
    liveEtapaAtual = Math.min(21, liveEtapaAtual + 1);
    renderizarReplayAoVivo();
  });
  document.getElementById("selLiveSpeed").addEventListener("change", () => {
    if (liveTimer) {
      pausarLive();
      alternarPlayLive();
    }
  });

  // Controles de Duelo e Etapas
  document.getElementById("selCiclistaA").addEventListener("change", renderizarConfrontoDireto);
  document.getElementById("selCiclistaB").addEventListener("change", renderizarConfrontoDireto);
  document.getElementById("selEtapaDuelo").addEventListener("change", renderizarConfrontoDireto);
  document.getElementById("selEtapaRanking").addEventListener("change", renderizarAltimetriaETabelaEtapa);

  // Modal
  document.getElementById("btnCloseModal").addEventListener("click", () => {
    document.getElementById("riderModal").classList.add("hidden");
  });
  document.getElementById("riderModal").addEventListener("click", (ev) => {
    if (ev.target.id === "riderModal") {
      document.getElementById("riderModal").classList.add("hidden");
    }
  });

  // Formulário: Novo Ciclista
  document.getElementById("formNovoCiclista").addEventListener("submit", (ev) => {
    ev.preventDefault();
    const nome = document.getElementById("inpNome").value.trim();
    const numero = Number(document.getElementById("inpNumero").value);
    const cidade = document.getElementById("inpCidade").value.trim();
    const equipe = document.getElementById("inpEquipe").value.trim() || "Independente";
    const esp = document.getElementById("inpEspecialidade").value;
    const auto = document.getElementById("chkGerarEtapasAuto").checked;

    if (ciclistas.some((c) => c.numero === numero)) {
      mostrarToast(`⚠️ Já existe um atleta inscrito com o dorsal #${numero}.`);
      return;
    }

    ciclistas.push({
      nome,
      numero,
      cidade,
      equipe,
      pontosMontanha: 0,
      pontosSprint: 0,
      vitoriasEtapa: 0,
      etapas: auto ? gerarEtapasParaAtleta(numero, equipe, 0.994, esp) : {},
    });

    recalcularPontuacoes();
    atualizarTodaInterface();
    ev.target.reset();
    document.getElementById("chkGerarEtapasAuto").checked = true;
    mostrarToast(`✅ ${nome} (#${numero}) inscrito oficialmente no pelotão!`);
  });

  // Formulário: Registrar Etapa
  document.getElementById("formRegistrarEtapa").addEventListener("submit", (ev) => {
    ev.preventDefault();
    const numCiclista = Number(document.getElementById("selCiclistaCadastro").value);
    const numEtapa = Number(document.getElementById("inpNumEtapa").value);
    const dataIso = document.getElementById("inpDataEtapa").value;
    const horaIni = document.getElementById("inpHoraInicial").value + ":00";
    const distanciaKm = Number(document.getElementById("inpDistancia").value);
    const terreno = document.getElementById("inpTerreno").value;
    const h = Number(document.getElementById("inpDurH").value);
    const m = Number(document.getElementById("inpDurM").value);
    const s = Number(document.getElementById("inpDurS").value);

    const duracaoSeg = h * 3600 + m * 60 + s;
    if (duracaoSeg <= 0) {
      mostrarToast("⚠️ A duração cronometrada deve ser maior que zero.");
      return;
    }

    const alvo = ciclistas.find((c) => c.numero === numCiclista);
    if (!alvo) return;

    const [ano, mes, dia] = dataIso.split("-");
    alvo.etapas[numEtapa] = {
      numero: numEtapa,
      data: `${dia}/${mes}/${ano}`,
      horaInicial: horaIni,
      terreno,
      distanciaKm,
      duracaoSeg,
    };

    recalcularPontuacoes();
    atualizarTodaInterface();
    mostrarToast(`⏱️ Etapa ${numEtapa} registrada para ${alvo.nome}!`);
  });

  simularCompeticao(false);
});
