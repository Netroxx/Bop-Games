package bopgames;

import bopgames.model.Ciclista;
import bopgames.model.Data;
import bopgames.model.Duracao;
import bopgames.model.Etapa;
import bopgames.model.Etapa.TipoTerreno;
import bopgames.model.Hora;
import bopgames.service.VoltaCiclismoService;
import bopgames.ui.ConsoleTheme;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static bopgames.ui.ConsoleTheme.*;

/**
 * Ponto de entrada interativo da Volta de Ciclismo do BOP-GAMES.
 */
public class BopGamesApp {

    private static final String ARQUIVO_PADRAO_CSV = "bop_games_resultados.csv";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        VoltaCiclismoService service = new VoltaCiclismoService("BOP-GAMES América Latina 2026");

        // Carrega automaticamente uma simulação inicial pronta para uso imediato
        service.carregarSimulacaoCompleta(2026L);

        boolean executando = true;
        while (executando) {
            ConsoleTheme.exibirBanner(service.getNomeEdicao(), service.getTotalInscritos());
            exibirMenuPrincipal();

            int opcao = lerInteiro(sc, CYAN + BOLD + "  ➤ Escolha uma opção: " + RESET, 0, 10);
            System.out.println();

            try {
                switch (opcao) {
                    case 1:
                        exibirClassificacaoGeral(service);
                        break;
                    case 2:
                        exibirCamisasEspeciaisEEquipes(service);
                        break;
                    case 3:
                        confrontoDiretoGeral(sc, service);
                        break;
                    case 4:
                        confrontoDiretoPorEtapa(sc, service);
                        break;
                    case 5:
                        consultarResultadosDeUmaEtapa(sc, service);
                        break;
                    case 6:
                        exibirFichaCompletaCiclista(sc, service);
                        break;
                    case 7:
                        cadastrarCiclistaManual(sc, service);
                        break;
                    case 8:
                        registrarEtapaManual(sc, service);
                        break;
                    case 9:
                        gerarNovaSimulacao(service);
                        break;
                    case 10:
                        menuExportarImportarCsv(sc, service);
                        break;
                    case 0:
                        executando = false;
                        ConsoleTheme.sucesso("Encerrando sistema BOP-GAMES. Até a próxima volta!");
                        break;
                    default:
                        ConsoleTheme.aviso("Opção inválida.");
                }
            } catch (Exception ex) {
                ConsoleTheme.erro("Operação não concluída: " + ex.getMessage());
            }

            if (executando) {
                pausar(sc);
            }
        }
        sc.close();
    }

    private static void exibirMenuPrincipal() {
        System.out.println(WHITE + BOLD + "  CLASSIFICAÇÃO & ESTATÍSTICAS                  CONFRONTOS & CADASTRO" + RESET);
        System.out.println(YELLOW + "   [1]" + RESET + " 🏆 Classificação Geral (Camisa Amarela)   " + YELLOW + "[6]" + RESET + " 📋 Ficha Detalhada de Ciclista");
        System.out.println(YELLOW + "   [2]" + RESET + " ⛰️  Montanha, Sprint & Equipes            " + YELLOW + "[7]" + RESET + " ➕ Inscrever Novo Ciclista");
        System.out.println(YELLOW + "   [3]" + RESET + " ⚔️  Confronto Direto (Geral - 21 Etapas)  " + YELLOW + "[8]" + RESET + " ⏱️  Registrar/Editar Etapa de Ciclista");
        System.out.println(YELLOW + "   [4]" + RESET + " 🏁 Confronto Direto em Etapa Específica  " + YELLOW + "[9]" + RESET + " 🎲 Simular Nova Competição Completa");
        System.out.println(YELLOW + "   [5]" + RESET + " 📊 Pódio e Tempos de uma Etapa (1-21)    " + YELLOW + "[10]" + RESET + " 💾 Exportar / Importar Dados (CSV)");
        System.out.println(RED + "   [0]" + RESET + " 🚪 Sair");
        System.out.println();
    }

    private static void exibirClassificacaoGeral(VoltaCiclismoService service) {
        ConsoleTheme.tituloSecao("🏆", "Classificação Geral - Camisa Amarela (21 Etapas)");
        List<Ciclista> ranking = service.obterClassificacaoGeral();
        if (ranking.isEmpty()) {
            ConsoleTheme.aviso("Nenhum ciclista inscrito na competição.");
            return;
        }

        int tempoLider = ranking.get(0).calcularTempoTotalSegundos();
        int etapasLider = ranking.get(0).getQuantidadeEtapasConcluidas();

        if (ranking.size() >= 3) {
            Ciclista c1 = ranking.get(0);
            Ciclista c2 = ranking.get(1);
            Ciclista c3 = ranking.get(2);
            ConsoleTheme.exibirPodioAscii(
                c1.getNome(), Duracao.formatarCompleto(c1.calcularTempoTotalSegundos()),
                c2.getNome(), "+" + Duracao.formatarMinutosESegundos(c2.calcularTempoTotalSegundos() - tempoLider),
                c3.getNome(), "+" + Duracao.formatarMinutosESegundos(c3.calcularTempoTotalSegundos() - tempoLider)
            );
        }

        System.out.printf(BOLD + "  %-6s %-5s %-19s %-20s %-14s %-13s %-15s %-8s%n" + RESET,
                "POS", "Nº", "CICLISTA", "ORIGEM", "PROGRESSO", "TEMPO TOTAL", "DIFERENÇA", "MÉDIA");
        System.out.println(GRAY + "  ──────────────────────────────────────────────────────────────────────────────────────────────────────────" + RESET);

        for (int i = 0; i < ranking.size(); i++) {
            Ciclista c = ranking.get(i);
            int tempo = c.calcularTempoTotalSegundos();
            String gapStr;
            if (i == 0) {
                gapStr = YELLOW + "LÍDER 💛" + RESET;
            } else if (c.getQuantidadeEtapasConcluidas() < etapasLider) {
                gapStr = GRAY + "-" + (etapasLider - c.getQuantidadeEtapasConcluidas()) + " etapa(s)" + RESET;
            } else {
                gapStr = "+" + Duracao.formatarMinutosESegundos(tempo - tempoLider);
            }

            String barra = ConsoleTheme.barraProgresso(c.getQuantidadeEtapasConcluidas(), 21, 7, CYAN);
            System.out.printf("  %-15s #%-4d %-19s %-20s %s %2d/21  %-13s %-15s %5.2f km/h%n",
                    ConsoleTheme.medalhaPosicao(i + 1),
                    c.getNumero(),
                    ConsoleTheme.truncar(c.getNome(), 19),
                    ConsoleTheme.truncar(c.getCidade(), 20),
                    barra,
                    c.getQuantidadeEtapasConcluidas(),
                    Duracao.formatarCompleto(tempo),
                    gapStr,
                    c.calcularVelocidadeMediaGeralKmh());
        }
    }

    private static void exibirCamisasEspeciaisEEquipes(VoltaCiclismoService service) {
        if (service.getTotalInscritos() == 0) {
            ConsoleTheme.aviso("Nenhum ciclista cadastrado.");
            return;
        }

        ConsoleTheme.tituloSecao("⛰️", "Camisa de Bolinhas - Rei da Montanha (Top 5)");
        List<Ciclista> montanha = service.obterRankingMontanha();
        for (int i = 0; i < Math.min(5, montanha.size()); i++) {
            Ciclista c = montanha.get(i);
            System.out.printf("  %s  #%-3d %-22s (%-20s)  ➤ " + MAGENTA + BOLD + "%3d pts%n" + RESET,
                    ConsoleTheme.medalhaPosicao(i + 1), c.getNumero(), c.getNome(), c.getEquipe(), c.getPontosMontanha());
        }

        ConsoleTheme.tituloSecao("⚡", "Camisa Verde - Classificação por Pontos / Sprint (Top 5)");
        List<Ciclista> sprint = service.obterRankingSprint();
        for (int i = 0; i < Math.min(5, sprint.size()); i++) {
            Ciclista c = sprint.get(i);
            System.out.printf("  %s  #%-3d %-22s (%-20s)  ➤ " + GREEN + BOLD + "%3d pts%n" + RESET,
                    ConsoleTheme.medalhaPosicao(i + 1), c.getNumero(), c.getNome(), c.getEquipe(), c.getPontosSprint());
        }

        ConsoleTheme.tituloSecao("🛡️", "Classificação Geral por Equipes");
        Map<String, Integer> equipes = service.obterClassificacaoEquipes();
        int pos = 1;
        int tempoBase = -1;
        for (Map.Entry<String, Integer> entry : equipes.entrySet()) {
            if (tempoBase < 0) tempoBase = entry.getValue();
            String diff = (pos == 1) ? "LÍDER" : "+" + Duracao.formatarMinutosESegundos(entry.getValue() - tempoBase);
            System.out.printf("  %s  %-34s  Tempo Acumulado: %-13s (%s)%n",
                    ConsoleTheme.medalhaPosicao(pos++),
                    entry.getKey(),
                    Duracao.formatarCompleto(entry.getValue()),
                    diff);
        }
    }

    private static void confrontoDiretoGeral(Scanner sc, VoltaCiclismoService service) {
        ConsoleTheme.tituloSecao("⚔️", "Confronto Direto na Classificação Geral");
        if (service.getTotalInscritos() < 2) {
            ConsoleTheme.aviso("É necessário ter pelo menos 2 ciclistas inscritos.");
            return;
        }
        listarResumoCiclistas(service);

        Ciclista c1 = selecionarCiclista(sc, service, "Digite o Nº do primeiro ciclista: ");
        Ciclista c2 = selecionarCiclista(sc, service, "Digite o Nº do segundo ciclista: ");

        System.out.println();
        ConsoleTheme.sucesso(c1.compararGeralCom(c2));

        // Placar de etapas vencidas no mano-a-mano + Gráfico Cabo de Guerra
        int vitoriasC1 = 0;
        int vitoriasC2 = 0;
        int empates = 0;
        int maxDelta = 1;

        for (int e = Etapa.MIN_ETAPA; e <= Etapa.MAX_ETAPA; e++) {
            Etapa e1 = c1.getEtapaPorNumero(e);
            Etapa e2 = c2.getEtapaPorNumero(e);
            if (e1 != null && e2 != null) {
                int delta = Math.abs(e1.getDuracao().getTotalSegundos() - e2.getDuracao().getTotalSegundos());
                if (delta > maxDelta) maxDelta = delta;
                Ciclista venc = c1.vencedorDaEtapa(c2, e);
                if (venc == c1) vitoriasC1++;
                else if (venc == c2) vitoriasC2++;
                else empates++;
            }
        }
        System.out.printf("  📊 Placar Etapa a Etapa: " + CYAN + BOLD + "%s [%d]" + RESET + " x " + MAGENTA + BOLD + "[%d] %s" + RESET + " (Empates: %d)%n%n",
                c1.getNome(), vitoriasC1, vitoriasC2, c2.getNome(), empates);

        System.out.printf("  " + CYAN + BOLD + "%-18s" + WHITE + "   CABO DE GUERRA (21 ETAPAS)   " + MAGENTA + BOLD + "%18s%n" + RESET,
                "◄ " + ConsoleTheme.truncar(c1.getNome(), 16), ConsoleTheme.truncar(c2.getNome(), 16) + " ►");
        for (int e = Etapa.MIN_ETAPA; e <= Etapa.MAX_ETAPA; e++) {
            Etapa e1 = c1.getEtapaPorNumero(e);
            Etapa e2 = c2.getEtapaPorNumero(e);
            if (e1 != null && e2 != null) {
                int delta = e1.getDuracao().getTotalSegundos() - e2.getDuracao().getTotalSegundos();
                String barraDuelo = ConsoleTheme.barraCaboDeGuerra(delta, maxDelta);
                System.out.printf("    E%02d [%-14s]  %s  (%s)%n",
                        e,
                        e1.getTipoTerreno().getDescricao(),
                        barraDuelo,
                        Duracao.formatarMinutosESegundos(Math.abs(delta)));
            }
        }
    }

    private static void confrontoDiretoPorEtapa(Scanner sc, VoltaCiclismoService service) {
        ConsoleTheme.tituloSecao("🏁", "Confronto Direto em Etapa Escolhida");
        if (service.getTotalInscritos() < 2) {
            ConsoleTheme.aviso("É necessário ter pelo menos 2 ciclistas inscritos.");
            return;
        }
        listarResumoCiclistas(service);

        Ciclista c1 = selecionarCiclista(sc, service, "Digite o Nº do primeiro ciclista: ");
        Ciclista c2 = selecionarCiclista(sc, service, "Digite o Nº do segundo ciclista: ");
        int numEtapa = lerInteiro(sc, "  Digite o número da etapa (1 a 21): ", 1, 21);

        System.out.println();
        ConsoleTheme.sucesso(c1.compararEtapaCom(c2, numEtapa));
    }

    private static void consultarResultadosDeUmaEtapa(Scanner sc, VoltaCiclismoService service) {
        int numEtapa = lerInteiro(sc, "  Digite o número da etapa (1 a 21): ", 1, 21);
        List<Ciclista> ordem = service.obterClassificacaoDaEtapa(numEtapa);
        if (ordem.isEmpty()) {
            ConsoleTheme.aviso("Nenhum ciclista possui tempo registrado na Etapa " + numEtapa + ".");
            return;
        }

        Etapa ref = ordem.get(0).getEtapaPorNumero(numEtapa);
        ConsoleTheme.tituloSecao("📊", String.format("Resultado Oficial - Etapa %02d (%s | %.1f km | %s)",
                numEtapa, ref.getTipoTerreno().getDescricao(), ref.getDuracao().getDistanciaKm(), ref.getData()));

        int melhorSeg = ref.getDuracao().getTotalSegundos();
        System.out.printf(BOLD + "  %-6s %-5s %-22s %-20s %-11s %-15s %-10s%n" + RESET,
                "POS", "Nº", "CICLISTA", "EQUIPE", "TEMPO", "DIFERENÇA", "VEL. MÉDIA");
        System.out.println(GRAY + "  ──────────────────────────────────────────────────────────────────────────────────────────────" + RESET);

        for (int i = 0; i < ordem.size(); i++) {
            Ciclista c = ordem.get(i);
            Etapa e = c.getEtapaPorNumero(numEtapa);
            int seg = e.getDuracao().getTotalSegundos();
            String diff = (i == 0) ? GREEN + "VENCEDOR" + RESET : "+" + Duracao.formatarMinutosESegundos(seg - melhorSeg);

            System.out.printf("  %-15s #%-4d %-22s %-20s %-11s %-15s %5.2f km/h%n",
                    ConsoleTheme.medalhaPosicao(i + 1),
                    c.getNumero(),
                    ConsoleTheme.truncar(c.getNome(), 22),
                    ConsoleTheme.truncar(c.getEquipe(), 20),
                    e.getDuracao().getTempoGasto(),
                    diff,
                    e.getDuracao().getVelocidadeMediaKmh());
        }
    }

    private static void exibirFichaCompletaCiclista(Scanner sc, VoltaCiclismoService service) {
        if (service.getTotalInscritos() == 0) {
            ConsoleTheme.aviso("Nenhum ciclista inscrito.");
            return;
        }
        listarResumoCiclistas(service);
        Ciclista c = selecionarCiclista(sc, service, "Digite o Nº do ciclista para ver o histórico: ");

        service.recalcularPontuacoesSecundarias();
        ConsoleTheme.tituloSecao("📋", "Ficha Técnica - " + c.getNome() + " (#" + c.getNumero() + ")");
        System.out.printf("  Cidade: %-26s | Equipe: %s%n", c.getCidade(), c.getEquipe());
        System.out.printf("  Etapas Concluídas: %02d/21           | Distância Total: %.1f km%n",
                c.getQuantidadeEtapasConcluidas(), c.calcularDistanciaTotalKm());
        System.out.printf("  Tempo Acumulado: %-17s | Velocidade Média Geral: %.2f km/h%n",
                Duracao.formatarCompleto(c.calcularTempoTotalSegundos()), c.calcularVelocidadeMediaGeralKmh());
        System.out.printf("  Pontos Sprint: %-19d | Pontos Montanha: %d%n",
                c.getPontosSprint(), c.getPontosMontanha());

        Etapa melhorVel = c.getMelhorEtapaPorVelocidade();
        if (melhorVel != null) {
            System.out.printf("  Etapa Mais Veloz: Etapa %02d (%.2f km/h)%n",
                    melhorVel.getNumero(), melhorVel.getDuracao().getVelocidadeMediaKmh());
        }

        System.out.println(GRAY + "  ──────────────────────────────────────────────────────────────────────────────────────────────" + RESET);
        for (Etapa e : c.getEtapas()) {
            System.out.println("  " + e);
        }
    }

    private static void cadastrarCiclistaManual(Scanner sc, VoltaCiclismoService service) {
        ConsoleTheme.tituloSecao("➕", "Inscrever Novo Ciclista");
        System.out.print("  Nome completo: ");
        String nome = sc.nextLine().trim();
        int numero = lerInteiro(sc, "  Número de inscrição (1 a 999): ", 1, 999);
        System.out.print("  Cidade de origem: ");
        String cidade = sc.nextLine().trim();
        System.out.print("  Equipe (Enter para Independente): ");
        String equipe = sc.nextLine().trim();

        Ciclista novo = new Ciclista(nome, numero, cidade, equipe);
        service.inscreverCiclista(novo);
        ConsoleTheme.sucesso("Ciclista inscrito com sucesso: " + novo);
    }

    private static void registrarEtapaManual(Scanner sc, VoltaCiclismoService service) {
        ConsoleTheme.tituloSecao("⏱️", "Registrar / Atualizar Etapa de Ciclista");
        if (service.getTotalInscritos() == 0) {
            ConsoleTheme.aviso("Inscreva ao menos um ciclista primeiro.");
            return;
        }
        listarResumoCiclistas(service);
        Ciclista ciclista = selecionarCiclista(sc, service, "Digite o Nº do ciclista: ");

        int numEtapa = lerInteiro(sc, "  Número da Etapa (1 a 21): ", 1, 21);
        int dia = lerInteiro(sc, "  Dia da etapa (1-31): ", 1, 31);
        int mes = lerInteiro(sc, "  Mês da etapa (1-12): ", 1, 12);
        int ano = lerInteiro(sc, "  Ano da etapa (1900-2100): ", 1900, 2100);
        Data data = new Data(dia, mes, ano);

        int hIni = lerInteiro(sc, "  Hora de largada (0-23): ", 0, 23);
        int mIni = lerInteiro(sc, "  Minuto de largada (0-59): ", 0, 59);
        Hora largada = new Hora(hIni, mIni, 0);

        double distanciaKm = lerDoublePositivo(sc, "  Distância da etapa em km (ex: 165.5): ");
        int hDur = lerInteiro(sc, "  Duração - Horas (0-20): ", 0, 20);
        int mDur = lerInteiro(sc, "  Duração - Minutos (0-59): ", 0, 59);
        int sDur = lerInteiro(sc, "  Duração - Segundos (0-59): ", 0, 59);

        System.out.println("  Tipo de Terreno: [1] Plana  [2] Ondulada  [3] Alta Montanha  [4] Contrarrelógio");
        int tipoIdx = lerInteiro(sc, "  Escolha o terreno (1-4): ", 1, 4);
        TipoTerreno terreno = TipoTerreno.values()[tipoIdx - 1];

        Duracao duracao = new Duracao(hDur, mDur, sDur, distanciaKm);
        Etapa etapa = new Etapa(numEtapa, data, largada, duracao, terreno);
        ciclista.registrarEtapa(etapa);
        service.recalcularPontuacoesSecundarias();

        ConsoleTheme.sucesso("Etapa registrada! " + etapa);
    }

    private static void gerarNovaSimulacao(VoltaCiclismoService service) {
        service.carregarSimulacaoCompleta(System.currentTimeMillis());
        ConsoleTheme.sucesso("Nova simulação completa das 21 etapas gerada com 8 ciclistas latino-americanos!");
        exibirClassificacaoGeral(service);
    }

    private static void menuExportarImportarCsv(Scanner sc, VoltaCiclismoService service) throws IOException {
        ConsoleTheme.tituloSecao("💾", "Persistência de Dados CSV");
        System.out.println("  [1] Exportar competição atual para '" + ARQUIVO_PADRAO_CSV + "'");
        System.out.println("  [2] Importar competição a partir de '" + ARQUIVO_PADRAO_CSV + "'");
        int op = lerInteiro(sc, "  Escolha (1-2): ", 1, 2);

        if (op == 1) {
            service.exportarParaCsv(ARQUIVO_PADRAO_CSV);
            ConsoleTheme.sucesso("Dados exportados com sucesso para " + ARQUIVO_PADRAO_CSV);
        } else {
            int lidas = service.importarDeCsv(ARQUIVO_PADRAO_CSV);
            ConsoleTheme.sucesso("Importação concluída! " + lidas + " registros carregados.");
        }
    }

    private static void listarResumoCiclistas(VoltaCiclismoService service) {
        System.out.println(GRAY + "  Ciclistas inscritos:" + RESET);
        for (Ciclista c : service.listarInscritos()) {
            System.out.printf("    " + YELLOW + "#%-3d" + RESET + " %-22s (%s - %d/21 etapas)%n",
                    c.getNumero(), c.getNome(), c.getCidade(), c.getQuantidadeEtapasConcluidas());
        }
        System.out.println();
    }

    private static Ciclista selecionarCiclista(Scanner sc, VoltaCiclismoService service, String prompt) {
        while (true) {
            int num = lerInteiro(sc, "  " + prompt, 1, 9999);
            Ciclista encontrado = service.buscarPorNumero(num);
            if (encontrado != null) {
                return encontrado;
            }
            ConsoleTheme.aviso("Nenhum ciclista encontrado com o número #" + num + ". Tente novamente.");
        }
    }

    private static int lerInteiro(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String entrada = sc.nextLine().trim();
            try {
                int val = Integer.parseInt(entrada);
                if (val >= min && val <= max) {
                    return val;
                }
                ConsoleTheme.aviso("Informe um número entre " + min + " e " + max + ".");
            } catch (NumberFormatException e) {
                ConsoleTheme.aviso("Entrada inválida. Digite um número inteiro.");
            }
        }
    }

    private static double lerDoublePositivo(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String entrada = sc.nextLine().trim().replace(',', '.');
            try {
                double val = Double.parseDouble(entrada);
                if (val > 0) {
                    return val;
                }
                ConsoleTheme.aviso("O valor deve ser maior que zero.");
            } catch (NumberFormatException e) {
                ConsoleTheme.aviso("Entrada inválida. Digite um valor numérico (ex: 150.5).");
            }
        }
    }

    private static void pausar(Scanner sc) {
        System.out.println();
        System.out.print(GRAY + "  Pressione ENTER para voltar ao menu..." + RESET);
        sc.nextLine();
    }
}
