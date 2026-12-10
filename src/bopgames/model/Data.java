package bopgames.model;

/**
 * Representa uma data válida do calendário (dia/mês/ano).
 */
public class Data implements Comparable<Data> {
    private int dia;
    private int mes;
    private int ano;

    public Data(int dia, int mes, int ano) {
        validarData(dia, mes, ano);
        this.dia = dia;
        this.mes = mes;
        this.ano = ano;
    }

    private void validarData(int dia, int mes, int ano) {
        if (ano < 1900 || ano > 2100) {
            throw new IllegalArgumentException("Ano inválido: " + ano + " (deve estar entre 1900 e 2100).");
        }
        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("Mês inválido: " + mes + " (deve estar entre 1 e 12).");
        }
        int maxDias = diasNoMes(mes, ano);
        if (dia < 1 || dia > maxDias) {
            throw new IllegalArgumentException(
                String.format("Dia inválido: %d para o mês %02d/%d (máximo %d).", dia, mes, ano, maxDias)
            );
        }
    }

    public static boolean ehAnoBissexto(int ano) {
        return (ano % 4 == 0 && ano % 100 != 0) || (ano % 400 == 0);
    }

    public static int diasNoMes(int mes, int ano) {
        switch (mes) {
            case 2:
                return ehAnoBissexto(ano) ? 29 : 28;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            default:
                return 31;
        }
    }

    public Data adicionarDias(int diasExtras) {
        int d = this.dia;
        int m = this.mes;
        int a = this.ano;
        for (int i = 0; i < diasExtras; i++) {
            d++;
            if (d > diasNoMes(m, a)) {
                d = 1;
                m++;
                if (m > 12) {
                    m = 1;
                    a++;
                }
            }
        }
        return new Data(d, m, a);
    }

    public int getDia() {
        return dia;
    }

    public void setDia(int dia) {
        validarData(dia, this.mes, this.ano);
        this.dia = dia;
    }

    public int getMes() {
        return mes;
    }

    public void setMes(int mes) {
        validarData(this.dia, mes, this.ano);
        this.mes = mes;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        validarData(this.dia, this.mes, ano);
        this.ano = ano;
    }

    @Override
    public int compareTo(Data outra) {
        if (this.ano != outra.ano) return Integer.compare(this.ano, outra.ano);
        if (this.mes != outra.mes) return Integer.compare(this.mes, outra.mes);
        return Integer.compare(this.dia, outra.dia);
    }

    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d", dia, mes, ano);
    }
}
