package bopgames.model;

/**
 * Representa uma das 21 etapas da Volta de Ciclismo do BOP-GAMES.
 * Contém número (1 a 21), data, hora inicial, duração cronometrada e tipo de terreno.
 */
public class Etapa implements Comparable<Etapa> {
    public static final int MIN_ETAPA = 1;
    public static final int MAX_ETAPA = 21;

    public enum TipoTerreno {
        PLANA("Plana"),
        ONDULADA("Ondulada"),
        MONTANHA("Alta Montanha"),
        CONTRARRELOGIO("Contrarrelógio");

        private final String descricao;

        TipoTerreno(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
    }

    private int numero;
    private Data data;
    private Hora horaInicial;
    private Duracao duracao;
    private TipoTerreno tipoTerreno;

    public Etapa(int numero, Data data, Hora horaInicial, Duracao duracao, TipoTerreno tipoTerreno) {
        validarNumero(numero);
        if (data == null || horaInicial == null || duracao == null) {
            throw new IllegalArgumentException("Data, hora inicial e duração são obrigatórias na etapa.");
        }
        this.numero = numero;
        this.data = data;
        this.horaInicial = horaInicial;
        this.duracao = duracao;
        this.tipoTerreno = tipoTerreno != null ? tipoTerreno : TipoTerreno.PLANA;
    }

    public Etapa(int numero, Data data, Hora horaInicial, Duracao duracao) {
        this(numero, data, horaInicial, duracao, TipoTerreno.PLANA);
    }

    private void validarNumero(int numero) {
        if (numero < MIN_ETAPA || numero > MAX_ETAPA) {
            throw new IllegalArgumentException(
                "O número da etapa deve estar entre " + MIN_ETAPA + " e " + MAX_ETAPA + " (recebido: " + numero + ")."
            );
        }
    }

    public Hora getHoraChegadaEstimada() {
        return horaInicial.somarSegundos(duracao.getTotalSegundos());
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        validarNumero(numero);
        this.numero = numero;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        if (data == null) throw new IllegalArgumentException("Data não pode ser nula.");
        this.data = data;
    }

    public Hora getHoraInicial() {
        return horaInicial;
    }

    public void setHoraInicial(Hora horaInicial) {
        if (horaInicial == null) throw new IllegalArgumentException("Hora inicial não pode ser nula.");
        this.horaInicial = horaInicial;
    }

    public Duracao getDuracao() {
        return duracao;
    }

    public void setDuracao(Duracao duracao) {
        if (duracao == null) throw new IllegalArgumentException("Duração não pode ser nula.");
        this.duracao = duracao;
    }

    public TipoTerreno getTipoTerreno() {
        return tipoTerreno;
    }

    public void setTipoTerreno(TipoTerreno tipoTerreno) {
        this.tipoTerreno = tipoTerreno != null ? tipoTerreno : TipoTerreno.PLANA;
    }

    @Override
    public int compareTo(Etapa outra) {
        return Integer.compare(this.numero, outra.numero);
    }

    @Override
    public String toString() {
        return String.format(
            "Etapa %02d [%s] - Data: %s | Largada: %s | Chegada: %s | %s",
            numero,
            tipoTerreno.getDescricao(),
            data,
            horaInicial,
            getHoraChegadaEstimada(),
            duracao.relatorio()
        );
    }
}
