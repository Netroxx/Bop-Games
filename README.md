# 🚴 BOP-GAMES — Volta de Ciclismo (21 Etapas)

Sistema oficial de gestão, cronometragem e estatísticas da **Volta de Ciclismo do BOP-GAMES**, evento multiesportivo da América Latina.

O projeto foi completamente refatorado, corrigido e expandido com **arquitetura limpa em Java** (CLI interativa estilizada com tabelas ANSI) e um **Dashboard Web Interativo** para acompanhamento visual das 21 etapas.

---

## ✨ Principais Melhorias e Novas Funcionalidades

### 🔧 Correções Estruturais no Código Original
- **Pacotes Java válidos**: substituição do identificador inválido `package Bop-Code;` por pacotes padronizados (`bopgames`, `bopgames.model`, `bopgames.service`, `bopgames.ui`).
- **Correção de erros de compilação**:
  - Removida a declaração duplicada `public class Etapa` aninhada dentro de `Etapa.java`.
  - Removida a chave `}` extra no final de `Participante.java`.
  - Renomeado `PedroMarcal` para `BopGamesApp.java` com instanciação válida de `Duracao` e gerenciamento seguro de `Scanner`.
- **Requisitos completos do enunciado**:
  - Adicionado o atributo obrigatório **`horaInicial`** em `Etapa` (além de número de 1 a 21, data, duração cronometrada e horário estimado de chegada).
  - Comparação entre dois ciclistas na classificação geral informando quem terminou à frente e a diferença exata em **minutos e segundos**, além de horas totais.
  - Confronto direto entre dois ciclistas em uma **etapa específica escolhida pelo usuário**, tratando empates e etapas ainda não registradas.

### 🚀 Novas Funcionalidades Adicionadas
1. **Pelotão Completo (N Ciclistas)**: suporte ilimitado a ciclistas inscritos com validação de número único, cidade de origem e equipe.
2. **Classificação Geral — Camisa Amarela 💛**: tabela ordenada automaticamente por etapas concluídas e menor tempo acumulado nas 21 etapas, exibindo gap para o líder e velocidade média em `km/h`.
3. **Classificações Secundárias Oficiais**:
   - **Rei da Montanha (Camisa de Bolinhas 🔴)**: pontuação automática nas etapas Onduladas e de Alta Montanha.
   - **Classificação por Pontos / Sprint (Camisa Verde 💚)**: pontuação automática para os mais rápidos de cada etapa.
   - **Ranking Geral por Equipes 🛡️**: tempo acumulado das equipes participantes.
4. **Tipos de Terreno e Telemetria**: etapas categorizadas em *Plana*, *Ondulada*, *Alta Montanha* e *Contrarrelógio*, com cálculo de velocidade média por etapa e geral, além de identificação da etapa mais veloz de cada atleta.
5. **Simulador Realista de 21 Etapas 🎲**: gera instantaneamente uma competição completa com 8 ciclistas latino-americanos e 21 etapas realistas para testar todas as funcionalidades sem precisar digitar 42+ etapas manualmente.
6. **Persistência em CSV 💾**: exportação e importação completa dos ciclistas e tempos das 21 etapas (`bop_games_resultados.csv`).
7. **Dashboard Web Interativo 🌐**: interface moderna em `web/index.html` com cartões das camisas de líderes, tabelas dinâmicas, duelo visual etapa a etapa, inscrição de atletas e exportação CSV direto no navegador.

---

## 📂 Estrutura do Projeto

```text
Bop-Games/
├── src/
│   └── bopgames/
│       ├── BopGamesApp.java                 # Aplicação CLI interativa principal
│       ├── model/
│       │   ├── Participante.java            # Classe abstrata base (nome, número, cidade, equipe)
│       │   ├── Ciclista.java                # Ciclista com gestão das 21 etapas e confrontos diretos
│       │   ├── Etapa.java                   # Etapa (1..21), data, hora inicial, duração e terreno
│       │   ├── Duracao.java                 # Tempo cronometrado, distância (km) e velocidade média
│       │   ├── Data.java                    # Validação de calendário e anos bissextos
│       │   └── Hora.java                    # Horários formatados (HH:mm:ss) e aritmética de segundos
│       ├── service/
│       │   └── VoltaCiclismoService.java    # Rankings, camisas, equipes, simulador e CSV
│       └── ui/
│           └── ConsoleTheme.java            # Tema visual ANSI, banners e medalhas no terminal
├── web/
│   ├── index.html                           # Dashboard Web Interativo
│   ├── styles.css                           # Tema escuro esportivo responsivo
│   └── app.js                               # Motor de simulação, rankings e duelos no navegador
└── README.md
```

---

## ▶️ Como Executar

### Opção 1: Aplicação Java no Terminal (CLI)
Certifique-se de possuir o **JDK 11+** instalado e execute na raiz do projeto:

```bash
javac -encoding UTF-8 -d out src/bopgames/model/*.java src/bopgames/service/*.java src/bopgames/ui/*.java src/bopgames/BopGamesApp.java
java -cp out bopgames.BopGamesApp
```

### Opção 2: Dashboard Web Interativo
Basta abrir o arquivo `web/index.html` diretamente em qualquer navegador moderno (Chrome, Edge, Firefox) para visualizar a competição, simular novas edições das 21 etapas, comparar dois ciclistas e cadastrar novos tempos!
