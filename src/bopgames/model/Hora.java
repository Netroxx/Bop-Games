package bopgames.model;

/**
 * Representa um horário do dia (00:00:00 até 23:59:59) ou tempo acumulado.
 */
public class Hora implements Comparable<Hora> {
    private int horas;
    private int minutos;
    private int segundos;

    public Hora(int horas, int minutos, int segundos) {
        this(horas, minutos, segundos, true);
    }

    public Hora(int horas, int minutos, int segundos, boolean limitar24h) {
        validar(horas, minutos, segundos, limitar24h);
        this.horas = horas;
        this.minutos = minutos;
        this.segundos = segundos;
    }

    private void validar(int h, int m, int s, boolean limitar24h) {
        if (h < 0 || (limitar24h && h > 23)) {
            throw new IllegalArgumentException("Hora inválida: " + h);
        }
        if (m < 0 || m > 59) {
            throw new IllegalArgumentException("Minutos inválidos: " + m + " (0 a 59).");
        }
        if (s < 0 || s > 59) {
            throw new IllegalArgumentException("Segundos inválidos: " + s + " (0 a 59).");
        }
    }

    public static Hora deSegundosTotais(int totalSegundos) {
        if (totalSegundos < 0) {
            throw new IllegalArgumentException("Segundos totais não podem ser negativos.");
        }
        int h = totalSegundos / 3600;
        int resto = totalSegundos % 3600;
        int m = resto / 60;
        int s = resto % 60;
        return new Hora(h, m, s, false);
    }

    public int toSegundos() {
        return (horas * 3600) + (minutos * 60) + segundos;
    }

    public Hora somarSegundos(int segExtras) {
        int novoTotal = (this.toSegundos() + segExtras) % 86400;
        if (novoTotal < 0) novoTotal += 86400;
        int h = novoTotal / 3600;
        int m = (novoTotal % 3600) / 60;
        int s = novoTotal % 60;
        return new Hora(h, m, s, true);
    }

    public int getHoras() {
        return horas;
    }

    public void setHoras(int horas) {
        validar(horas, this.minutos, this.segundos, false);
        this.horas = horas;
    }

    public int getMinutos() {
        return minutos;
    }

    public void setMinutos(int minutos) {
        validar(this.horas, minutos, this.segundos, false);
        this.minutos = minutos;
    }

    public int getSegundos() {
        return segundos;
    }

    public void setSegundos(int segundos) {
        validar(this.horas, this.minutos, segundos, false);
        this.segundos = segundos;
    }

    public String getHorasFormatadas() {
        return String.format("%02d:%02d:%02d", horas, minutos, segundos);
    }

    @Override
    public int compareTo(Hora outra) {
        return Integer.compare(this.toSegundos(), outra.toSegundos());
    }

    @Override
    public String toString() {
        return getHorasFormatadas();
    }
}
