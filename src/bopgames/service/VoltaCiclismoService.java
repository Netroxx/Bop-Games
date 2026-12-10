package bopgames.service;

import bopgames.model.Ciclista;
import bopgames.model.Data;
import bopgames.model.Duracao;
import bopgames.model.Etapa;
import bopgames.model.Etapa.TipoTerreno;
import bopgames.model.Hora;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Serviço central responsável por gerenciar a Volta de Ciclismo do BOP-GAMES:
 * inscrições, classificação geral (Camisa Amarela), Rei da Montanha, Pontos por Sprint,
 * classificação por equipes, confrontos diretos, simulação realista e exportação/importação CSV.
 */
public class VoltaCiclismoService {
    private final String nomeEdicao;
    private final Map<Integer, Ciclista> ciclistasPorNumero;

    public VoltaCiclismoService(String nomeEdicao) {
        this.nomeEdicao = (nomeEdicao == null || nomeEdicao.trim().isEmpty())
                ? "BOP-GAMES - Volta Internacional da América Latina"
                : nomeEdicao.trim();
        this.ciclistasPorNumero = new LinkedHashMap<>();
    }

    public String getNomeEdicao() {
        return nomeEdicao;
    }

    public void inscreverCiclista(Ciclista ciclista) {
        if (ciclista == null) {
            throw new IllegalArgumentException("Ciclista não pode ser nulo.");
        }
        if (ciclistasPorNumero.containsKey(ciclista.getNumero())) {
            throw new IllegalArgumentException(
                "Já existe um ciclista inscrito com o número #" + ciclista.getNumero()
            );
        }
        ciclistasPorNumero.put(ciclista.getNumero(), ciclista);
    }

    public boolean removerCiclista(int numero) {
        return ciclistasPorNumero.remove(numero) != null;
    }

    public Ciclista buscarPorNumero(int numero) {
        return ciclistasPorNumero.get(numero);
    }

    public List<Ciclista> listarInscritos() {
        return new ArrayList<>(ciclistasPorNumero.values());
    }

    public int getTotalInscritos() {
        return ciclistasPorNumero.size();
    }

    public void limparCompeticao() {
        ciclistasPorNumero.clear();
    }

    /**
     * Retorna a Classificação Geral (Camisa Amarela) ordenada por etapas concluídas e menor tempo total.
     */
    public List<Ciclista> obterClassificacaoGeral() {
        List<Ciclista> ranking = new ArrayList<>(ciclistasPorNumero.values());
        Collections.sort(ranking);
        return ranking;
    }

    /**
     * Retorna a classificação de uma etapa específica (1 a 21), ordenada pelo menor tempo na etapa.
     */
    public List<Ciclista> obterClassificacaoDaEtapa(int numeroEtapa) {
        List<Ciclista> participantesEtapa = new ArrayList<>();
        for (Ciclista c : ciclistasPorNumero.values()) {
            if (c.getEtapaPorNumero(numeroEtapa) != null) {
                participantesEtapa.add(c);
            }
        }
        participantesEtapa.sort(Comparator.comparingInt(
                c -> c.getEtapaPorNumero(numeroEtapa).getDuracao().getTotalSegundos()
        ));
        return participantesEtapa;
    }

    /**
     * Recalcula automaticamente os pontos de Sprint (Camisa Verde) e Rei da Montanha (Camisa de Bolinhas)
     * com base nas colocações em cada uma das 21 etapas registradas.
     */
    public void recalcularPontuacoesSecundarias() {
        for (Ciclista c : ciclistasPorNumero.values()) {
            c.resetarPontos();
        }

        int[] tabelaSprint = {25, 20, 16, 13, 10, 8, 6, 4, 2, 1};
        int[] tabelaMontanha = {20, 15, 12, 10, 8, 6, 4, 2};

        for (int numEtapa = Etapa.MIN_ETAPA; numEtapa <= Etapa.MAX_ETAPA; numEtapa++) {
            List<Ciclista> ordem = obterClassificacaoDaEtapa(numEtapa);
            if (ordem.isEmpty()) continue;

            TipoTerreno terreno = ordem.get(0).getEtapaPorNumero(numEtapa).getTipoTerreno();

            for (int pos = 0; pos < ordem.size(); pos++) {
                Ciclista c = ordem.get(pos);
                // Pontos de sprint (etapas planas/onduladas valem 100%, outras 50%)
                if (pos < tabelaSprint.length) {
                    int ptsSprint = tabelaSprint[pos];
                    if (terreno == TipoTerreno.MONTANHA || terreno == TipoTerreno.CONTRARRELOGIO) {
                        ptsSprint = Math.max(1, ptsSprint / 2);
                    }
                    c.adicionarPontosSprint(ptsSprint);
                }

                // Pontos de montanha (apenas etapas de Alta Montanha ou Onduladas)
                if (terreno == TipoTerreno.MONTANHA && pos < tabelaMontanha.length) {
                    c.adicionarPontosMontanha(tabelaMontanha[pos]);
                } else if (terreno == TipoTerreno.ONDULADA && pos < 5) {
                    c.adicionarPontosMontanha(tabelaMontanha[pos] / 2);
                }
            }
        }
    }

    public List<Ciclista> obterRankingMontanha() {
        recalcularPontuacoesSecundarias();
        List<Ciclista> lista = new ArrayList<>(ciclistasPorNumero.values());
        lista.sort((a, b) -> {
            if (b.getPontosMontanha() != a.getPontosMontanha()) {
                return Integer.compare(b.getPontosMontanha(), a.getPontosMontanha());
            }
            return a.compareTo(b);
        });
        return lista;
    }

    public List<Ciclista> obterRankingSprint() {
        recalcularPontuacoesSecundarias();
        List<Ciclista> lista = new ArrayList<>(ciclistasPorNumero.values());
        lista.sort((a, b) -> {
            if (b.getPontosSprint() != a.getPontosSprint()) {
                return Integer.compare(b.getPontosSprint(), a.getPontosSprint());
            }
            return a.compareTo(b);
        });
        return lista;
    }

    /**
     * Classificação por Equipes: soma dos tempos acumulados dos ciclistas de cada equipe
     * (considera a média ou soma dos 2 melhores ciclistas da equipe quando houver >= 2).
     */
    public Map<String, Integer> obterClassificacaoEquipes() {
        Map<String, List<Ciclista>> porEquipe = new HashMap<>();
        for (Ciclista c : ciclistasPorNumero.values()) {
            if (c.getQuantidadeEtapasConcluidas() == 0) continue;
            porEquipe.computeIfAbsent(c.getEquipe(), k -> new ArrayList<>()).add(c);
        }

        List<Map.Entry<String, Integer>> entradas = new ArrayList<>();
        for (Map.Entry<String, List<Ciclista>> entry : porEquipe.entrySet()) {
            List<Ciclista> membros = entry.getValue();
            Collections.sort(membros);
            // Soma até os 2 melhores tempos da equipe (padrão compacto para pelotões variados)
            int limite = Math.min(2, membros.size());
            if (limite == 0) continue;
            int soma = 0;
            for (int i = 0; i < limite; i++) {
                soma += membros.get(i).calcularTempoTotalSegundos();
            }
            // Normaliza caso alguma equipe tenha apenas 1 ciclista vs 2, ou exibe apenas equipes com >= 2
            int tempoReferencia = (limite == 2) ? soma : soma * 2;
            entradas.add(Map.entry(entry.getKey() + " (" + membros.size() + " atl.)", tempoReferencia));
        }

        entradas.sort(Comparator.comparingInt(Map.Entry::getValue));
        Map<String, Integer> resultado = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : entradas) {
            resultado.put(e.getKey(), e.getValue());
        }
        return resultado;
    }

    /**
     * Gera uma simulação completa e realista da Volta de Ciclismo do BOP-GAMES (21 etapas)
     * com ciclistas latino-americanos, terrenos variados, distâncias oficiais e tempos disputados.
     */
    public void carregarSimulacaoCompleta(long seed) {
        limparCompeticao();
        Random rng = (seed == 0) ? new Random() : new Random(seed);

        Object[][] dadosAtletas = {
            {"Pedro Marçal", 101, "Belo Horizonte - Brasil", "Andes Pro Cycling", 0.992},
            {"Mateo Rojas", 102, "Bogotá - Colômbia", "Condor Escaladores", 0.990},
            {"Valentín Gómez", 103, "Mendoza - Argentina", "Pampa Sprint Team", 0.996},
            {"Lucas Ferreira", 104, "Curitiba - Brasil", "Andes Pro Cycling", 1.002},
            {"Santiago Silva", 105, "Santiago - Chile", "Pacífico Sul Cycling", 0.998},
            {"Diego Vargas", 106, "Quito - Equador", "Condor Escaladores", 0.994},
            {"Martín Cáceres", 107, "Montevidéu - Uruguai", "Pampa Sprint Team", 1.006},
            {"Emiliano Cruz", 108, "Guadalajara - México", "Azteca Racing", 1.001}
        };

        TipoTerreno[] roteiroTerrenos = {
            TipoTerreno.CONTRARRELOGIO, // E01 - Prólogo
            TipoTerreno.PLANA,          // E02
            TipoTerreno.PLANA,          // E03
            TipoTerreno.ONDULADA,       // E04
            TipoTerreno.PLANA,          // E05
            TipoTerreno.MONTANHA,       // E06
            TipoTerreno.ONDULADA,       // E07
            TipoTerreno.PLANA,          // E08
            TipoTerreno.MONTANHA,       // E09
            TipoTerreno.CONTRARRELOGIO, // E10
            TipoTerreno.PLANA,          // E11
            TipoTerreno.ONDULADA,       // E12
            TipoTerreno.MONTANHA,       // E13
            TipoTerreno.MONTANHA,       // E14 - Etapa Rainha
            TipoTerreno.PLANA,          // E15
            TipoTerreno.ONDULADA,       // E16
            TipoTerreno.MONTANHA,       // E17
            TipoTerreno.PLANA,          // E18
            TipoTerreno.ONDULADA,       // E19
            TipoTerreno.CONTRARRELOGIO, // E20
            TipoTerreno.PLANA           // E21 - Chegada Final
        };

        double[] distanciasPadraoKm = {
            18.5, 176.0, 192.4, 158.0, 204.5, 165.2, 171.8,
            188.0, 154.6, 36.0, 198.0, 162.5, 149.0, 182.3,
            210.0, 167.4, 143.8, 185.0, 159.2, 31.5, 125.0
        };

        Data dataInicial = new Data(5, 7, 2026);

        for (Object[] linha : dadosAtletas) {
            String nome = (String) linha[0];
            int numero = (Integer) linha[1];
            String cidade = (String) linha[2];
            String equipe = (String) linha[3];
            double fatorTalento = (Double) linha[4];

            Ciclista ciclista = new Ciclista(nome, numero, cidade, equipe);

            for (int i = 0; i < Ciclista.TOTAL_ETAPAS; i++) {
                int numEtapa = i + 1;
                TipoTerreno terreno = roteiroTerrenos[i];
                double distKm = distanciasPadraoKm[i];
                // Dias de descanso após etapas 9 e 15
                int diasCorridos = i + (i >= 9 ? 1 : 0) + (i >= 15 ? 1 : 0);
                Data dataEtapa = dataInicial.adicionarDias(diasCorridos);

                Hora largada = (terreno == TipoTerreno.CONTRARRELOGIO)
                        ? new Hora(14, (numero % 10) * 4, 0)
                        : new Hora(11, 30, 0);

                double velBaseKmh;
                switch (terreno) {
                    case CONTRARRELOGIO:
                        velBaseKmh = 49.5;
                        break;
                    case MONTANHA:
                        velBaseKmh = 34.8;
                        break;
                    case ONDULADA:
                        velBaseKmh = 40.5;
                        break;
                    default:
                        velBaseKmh = 44.2;
                        break;
                }

                // Especialidade por equipe + variação diária realista
                double bonusTerreno = 1.0;
                if (terreno == TipoTerreno.MONTANHA && equipe.contains("Condor")) {
                    bonusTerreno = 0.988;
                } else if (terreno == TipoTerreno.PLANA && equipe.contains("Pampa")) {
                    bonusTerreno = 0.991;
                } else if (terreno == TipoTerreno.CONTRARRELOGIO && equipe.contains("Andes")) {
                    bonusTerreno = 0.987;
                }

                double segundosIdeais = (distKm / velBaseKmh) * 3600.0;
                double oscilacaoDiaria = 0.990 + (rng.nextDouble() * 0.022); // +- 1.1%
                int segundosFinais = Math.max(60, (int) Math.round(segundosIdeais * fatorTalento * bonusTerreno * oscilacaoDiaria));

                Hora tempoCronometrado = Hora.deSegundosTotais(segundosFinais);
                Duracao duracao = new Duracao(tempoCronometrado, distKm);
                Etapa etapa = new Etapa(numEtapa, dataEtapa, largada, duracao, terreno);
                ciclista.registrarEtapa(etapa);
            }

            inscreverCiclista(ciclista);
        }

        recalcularPontuacoesSecundarias();
    }

    /**
     * Exporta todos os ciclistas e etapas registradas para um arquivo CSV estruturado.
     */
    public void exportarParaCsv(String caminhoArquivo) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(caminhoArquivo))) {
            writer.write("numero_ciclista;nome;cidade;equipe;etapa;terreno;data;hora_inicial;duracao_seg;distancia_km");
            writer.newLine();

            for (Ciclista c : ciclistasPorNumero.values()) {
                if (c.getQuantidadeEtapasConcluidas() == 0) {
                    writer.write(String.format(Locale.US, "%d;%s;%s;%s;0;-;-;-;0;0.0",
                            c.getNumero(), c.getNome(), c.getCidade(), c.getEquipe()));
                    writer.newLine();
                } else {
                    for (Etapa e : c.getEtapas()) {
                        writer.write(String.format(Locale.US, "%d;%s;%s;%s;%d;%s;%s;%s;%d;%.2f",
                                c.getNumero(),
                                c.getNome(),
                                c.getCidade(),
                                c.getEquipe(),
                                e.getNumero(),
                                e.getTipoTerreno().name(),
                                e.getData().toString(),
                                e.getHoraInicial().toString(),
                                e.getDuracao().getTotalSegundos(),
                                e.getDuracao().getDistanciaKm()
                        ));
                        writer.newLine();
                    }
                }
            }
        }
    }

    /**
     * Importa ciclistas e resultados de etapas a partir de um arquivo CSV exportado pelo sistema.
     */
    public int importarDeCsv(String caminhoArquivo) throws IOException {
        limparCompeticao();
        int linhasLidas = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha = reader.readLine(); // cabeçalho
            while ((linha = reader.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;

                String[] partes = linha.split(";");
                if (partes.length < 10) continue;

                int numCiclista = Integer.parseInt(partes[0]);
                String nome = partes[1];
                String cidade = partes[2];
                String equipe = partes[3];
                int numEtapa = Integer.parseInt(partes[4]);

                Ciclista ciclista = buscarPorNumero(numCiclista);
                if (ciclista == null) {
                    ciclista = new Ciclista(nome, numCiclista, cidade, equipe);
                    inscreverCiclista(ciclista);
                }

                if (numEtapa >= Etapa.MIN_ETAPA && numEtapa <= Etapa.MAX_ETAPA) {
                    TipoTerreno terreno = TipoTerreno.valueOf(partes[5]);
                    String[] dStr = partes[6].split("/");
                    Data data = new Data(Integer.parseInt(dStr[0]), Integer.parseInt(dStr[1]), Integer.parseInt(dStr[2]));

                    String[] hStr = partes[7].split(":");
                    Hora largada = new Hora(Integer.parseInt(hStr[0]), Integer.parseInt(hStr[1]), Integer.parseInt(hStr[2]));

                    int duracaoSeg = Integer.parseInt(partes[8]);
                    double distKm = Double.parseDouble(partes[9]);

                    Duracao duracao = new Duracao(Hora.deSegundosTotais(duracaoSeg), distKm);
                    ciclista.registrarEtapa(new Etapa(numEtapa, data, largada, duracao, terreno));
                }
                linhasLidas++;
            }
        }
        recalcularPontuacoesSecundarias();
        return linhasLidas;
    }
}
