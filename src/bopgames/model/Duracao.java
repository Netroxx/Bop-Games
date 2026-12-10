package bopgames.model;

/**
 * Representa a duração cronometrada e a distância percorrida em uma etapa.
 */
public class Duracao implements Comparable<Duracao> {
    private Hora tempoGasto;
    private double distanciaKm;

    public Duracao(Hora tempoGasto, double distanciaKm) {
        if (tempoGasto == null || tempoGasto.toSegundos() <= 0) {
            throw new IllegalArgumentException("A duração cronometrada deve ser maior que zero.");
        }
        if (distanciaKm <= 0) {
            throw new IllegalArgumentException("A distância deve ser maior que zero.");
        }
        this.tempoGasto = tempoGasto;
        this.distanciaKm = distanciaKm;
    }

    public Duracao(int horas, int minutos, int segundos, double distanciaKm) {
        this(new Hora(horas, minutos, segundos, false), distanciaKm);
    }

    public Hora getTempoGasto() {
        return tempoGasto;
    }

    public void setTempoGasto(Hora tempoGasto) {
        if (tempoGasto == null || tempoGasto.toSegundos() <= 0) {
            throw new IllegalArgumentException("Tempo inválido.");
        }
        this.tempoGasto = tempoGasto;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        if (distanciaKm <= 0) {
            throw new IllegalArgumentException("Distância inválida.");
        }
        this.distanciaKm = distanciaKm;
    }

    public int getTotalSegundos() {
        return tempoGasto.toSegundos();
    }

    /**
     * Calcula a velocidade média em km/h.
     */
    public double getVelocidadeMediaKmh() {
        double horasDecimais = getTotalSegundos() / 3600.0;
        return distanciaKm / horasDecimais;
    }

    /**
     * Formata uma diferença de segundos em minutos e segundos conforme especificação do BOP-GAMES,
     * ou inclui horas quando aplicável.
     */
    public static String formatarMinutosESegundos(int totalSegundos) {
        int abs = Math.abs(totalSegundos);
        int minutos = abs / 60;
        int segundos = abs % 60;
        return String.format("%d min e %02d seg", minutos, segundos);
    }

    public static String formatarCompleto(int totalSegundos) {
        int abs = Math.abs(totalSegundos);
        int h = abs / 3600;
        int m = (abs % 3600) / 60;
        int s = abs % 60;
        return String.format("%02dh %02dm %02ds", h, m, s);
    }

    public String relatorio() {
        return String.format("Tempo: %s | Distância: %.1f km | Média: %.2f km/h",
                tempoGasto.getHorasFormatadas(), distanciaKm, getVelocidadeMediaKmh());
    }

    @Override
    public int compareTo(Duracao outra) {
        return Integer.compare(this.getTotalSegundos(), outra.getTotalSegundos());
    }

    @Override
    public String toString() {
        return relatorio();
    }
}
