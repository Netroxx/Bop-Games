package bopgames.ui;

/**
 * Utilitário de estilo ANSI avançado (pódio visual, barras de progresso e telemetria) para o terminal.
 */
public final class ConsoleTheme {
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String DIM = "\u001B[2m";

    public static final String YELLOW = "\u001B[38;5;220m";
    public static final String GREEN = "\u001B[38;5;48m";
    public static final String CYAN = "\u001B[38;5;45m";
    public static final String RED = "\u001B[38;5;196m";
    public static final String MAGENTA = "\u001B[38;5;205m";
    public static final String WHITE = "\u001B[97m";
    public static final String GRAY = "\u001B[38;5;245m";
    public static final String BG_DARK = "\u001B[48;5;235m";

    private ConsoleTheme() {}

    public static void exibirBanner(String subtitulo, int totalCiclistas) {
        System.out.println();
        System.out.println(YELLOW + BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(YELLOW + BOLD + "║" + CYAN + "   ____   ___  ____         ____    _    __  __ _____ ____                          " + YELLOW + "║" + RESET);
        System.out.println(YELLOW + BOLD + "║" + CYAN + "  | __ ) / _ \\|  _ \\       / ___|  / \\  |  \\/  | ____/ ___|   " + WHITE + "🚴 CENTRO OFICIAL DE" + YELLOW + "  ║" + RESET);
        System.out.println(YELLOW + BOLD + "║" + CYAN + "  |  _ \\| | | | |_) |_____| |  _  / _ \\ | |\\/| |  _| \\___ \\   " + YELLOW + "   TELEMETRIA & PROVA" + YELLOW + " ║" + RESET);
        System.out.println(YELLOW + BOLD + "║" + CYAN + "  | |_) | |_| |  __/|_____| |_| |/ ___ \\| |  | | |___ ___) |  " + GRAY + "   VOLTA • 21 ETAPAS" + YELLOW + "  ║" + RESET);
        System.out.println(YELLOW + BOLD + "║" + CYAN + "  |____/ \\___/|_|          \\____/_/   \\_\\_|  |_|_____|____/                         " + YELLOW + "║" + RESET);
        System.out.println(YELLOW + BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + RESET);
        String info = String.format("  📡 Edição: %-47s │ Pelotão: %2d atletas ", truncar(subtitulo, 47), totalCiclistas);
        System.out.println(YELLOW + BOLD + "║" + BG_DARK + WHITE + String.format("%-84s", info) + RESET + YELLOW + BOLD + "║" + RESET);
        System.out.println(YELLOW + BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + RESET);
    }

    public static void tituloSecao(String icone, String titulo) {
        System.out.println();
        System.out.println(CYAN + BOLD + "┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓" + RESET);
        String texto = " " + icone + "  " + titulo.toUpperCase();
        System.out.println(CYAN + BOLD + "┃" + WHITE + String.format("%-84s", truncar(texto, 83)) + CYAN + BOLD + "┃" + RESET);
        System.out.println(CYAN + BOLD + "┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛" + RESET);
    }

    public static void exibirPodioAscii(String primero, String tempo1, String segundo, String gap2, String terceiro, String gap3) {
        String p1 = centralizar(truncar(primero, 20), 22);
        String t1 = centralizar(tempo1, 22);
        String p2 = centralizar(truncar(segundo, 20), 22);
        String g2 = centralizar(gap2, 22);
        String p3 = centralizar(truncar(terceiro, 20), 22);
        String g3 = centralizar(gap3, 22);

        System.out.println();
        System.out.println("                           " + YELLOW + BOLD + "🥇 " + p1.trim() + RESET);
        System.out.println("                         " + YELLOW + t1 + RESET);
        System.out.println("   " + WHITE + BOLD + "🥈 " + p2.trim() + RESET + "   " + YELLOW + BOLD + "╔══════════════════════╗" + RESET);
        System.out.println(" " + GRAY + g2 + RESET + "   " + YELLOW + BOLD + "║      1º LUGAR        ║" + RESET + "   " + MAGENTA + BOLD + "🥉 " + p3.trim() + RESET);
        System.out.println("  " + WHITE + "╔══════════════════════╗" + YELLOW + BOLD + "║    CAMISA AMARELA    ║" + RESET + " " + GRAY + g3 + RESET);
        System.out.println("  " + WHITE + "║       2º LUGAR       ║" + YELLOW + BOLD + "║                      ║" + MAGENTA + "╔══════════════════════╗" + RESET);
        System.out.println("  " + WHITE + "║                      ║" + YELLOW + BOLD + "║                      ║" + MAGENTA + "║       3º LUGAR       ║" + RESET);
        System.out.println("  " + WHITE + "╚══════════════════════╝" + YELLOW + BOLD + "╚══════════════════════╝" + MAGENTA + "╚══════════════════════╝" + RESET);
        System.out.println();
    }

    public static String barraProgresso(int valor, int maximo, int largura, String cor) {
        if (maximo <= 0) maximo = 1;
        int preenchidos = Math.max(0, Math.min(largura, (int) Math.round(((double) valor / maximo) * largura)));
        StringBuilder sb = new StringBuilder();
        sb.append(cor);
        for (int i = 0; i < preenchidos; i++) sb.append("█");
        sb.append(GRAY);
        for (int i = preenchidos; i < largura; i++) sb.append("░");
        sb.append(RESET);
        return sb.toString();
    }

    public static String barraCaboDeGuerra(int deltaSegundos, int maxDelta) {
        int meio = 12;
        if (maxDelta <= 0) maxDelta = 1;
        int tam = Math.min(meio, (int) Math.round((Math.abs(deltaSegundos) / (double) maxDelta) * meio));

        StringBuilder esq = new StringBuilder();
        for (int i = 0; i < meio - (deltaSegundos < 0 ? tam : 0); i++) esq.append(GRAY).append("·");
        if (deltaSegundos < 0) {
            esq.append(CYAN);
            for (int i = 0; i < tam; i++) esq.append("◄");
        }

        StringBuilder dir = new StringBuilder();
        if (deltaSegundos > 0) {
            dir.append(MAGENTA);
            for (int i = 0; i < tam; i++) dir.append("►");
        }
        for (int i = 0; i < meio - (deltaSegundos > 0 ? tam : 0); i++) dir.append(GRAY).append("·");

        return esq.toString() + WHITE + "│" + dir.toString() + RESET;
    }

    public static String centralizar(String s, int largura) {
        if (s == null) s = "";
        if (s.length() >= largura) return s.substring(0, largura);
        int padEsq = (largura - s.length()) / 2;
        int padDir = largura - s.length() - padEsq;
        return " ".repeat(padEsq) + s + " ".repeat(padDir);
    }

    public static void sucesso(String msg) {
        System.out.println(GREEN + BOLD + "  ✔ " + RESET + GREEN + msg + RESET);
    }

    public static void erro(String msg) {
        System.out.println(RED + BOLD + "  ✖ " + RESET + RED + msg + RESET);
    }

    public static void aviso(String msg) {
        System.out.println(YELLOW + BOLD + "  ⚠ " + RESET + YELLOW + msg + RESET);
    }

    public static String truncar(String texto, int max) {
        if (texto == null) return "";
        if (texto.length() <= max) return texto;
        return texto.substring(0, max - 1) + "…";
    }

    public static String medalhaPosicao(int posicao) {
        switch (posicao) {
            case 1: return YELLOW + BOLD + "1º 🥇" + RESET;
            case 2: return WHITE + BOLD + "2º 🥈" + RESET;
            case 3: return MAGENTA + BOLD + "3º 🥉" + RESET;
            default: return GRAY + String.format("%2dº  ", posicao) + RESET;
        }
    }
}
