package bopgames.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa um ciclista participante da Volta de Ciclismo (21 etapas) do BOP-GAMES.
 */
public class Ciclista extends Participante implements Comparable<Ciclista> {
    public static final int TOTAL_ETAPAS = 21;

    private final Map<Integer, Etapa> etapasPorNumero;
    private int pontosMontanha;
    private int pontosSprint;

    public Ciclista(String nome, int numero, String cidade, String equipe) {
        super(nome, numero, cidade, equipe);
        this.etapasPorNumero = new LinkedHashMap<>();
        this.pontosMontanha = 0;
        this.pontosSprint = 0;
    }

    public Ciclista(String nome, int numero, String cidade) {
        this(nome, numero, cidade, "Independente");
    }

    @Override
    public String getModalidade() {
        return "Volta de Ciclismo (21 Etapas)";
    }

    /**
     * Registra ou atualiza o resultado de uma etapa (1 a 21) para o ciclista.
     */
    public void registrarEtapa(Etapa etapa) {
        if (etapa == null) {
            throw new IllegalArgumentException("Etapa não pode ser nula.");
        }
        if (!etapasPorNumero.containsKey(etapa.getNumero()) && etapasPorNumero.size() >= TOTAL_ETAPAS) {
            throw new IllegalStateException("Limite máximo de " + TOTAL_ETAPAS + " etapas já atingido.");
        }
        etapasPorNumero.put(etapa.getNumero(), etapa);
    }

    public Etapa getEtapaPorNumero(int numeroEtapa) {
        return etapasPorNumero.get(numeroEtapa);
    }

    public List<Etapa> getEtapas() {
        List<Etapa> lista = new ArrayList<>(etapasPorNumero.values());
        Collections.sort(lista);
        return Collections.unmodifiableList(lista);
    }

    public int getQuantidadeEtapasConcluidas() {
        return etapasPorNumero.size();
    }

    public boolean completouProva() {
        return etapasPorNumero.size() == TOTAL_ETAPAS;
    }

    public int calcularTempoTotalSegundos() {
        int total = 0;
        for (Etapa e : etapasPorNumero.values()) {
            total += e.getDuracao().getTotalSegundos();
        }
        return total;
    }

    public double calcularDistanciaTotalKm() {
        double total = 0.0;
        for (Etapa e : etapasPorNumero.values()) {
            total += e.getDuracao().getDistanciaKm();
        }
        return total;
    }

    public double calcularVelocidadeMediaGeralKmh() {
        int seg = calcularTempoTotalSegundos();
        if (seg == 0) return 0.0;
        return calcularDistanciaTotalKm() / (seg / 3600.0);
    }

    public Etapa getMelhorEtapaPorVelocidade() {
        Etapa melhor = null;
        for (Etapa e : etapasPorNumero.values()) {
            if (melhor == null || e.getDuracao().getVelocidadeMediaKmh() > melhor.getDuracao().getVelocidadeMediaKmh()) {
                melhor = e;
            }
        }
        return melhor;
    }

    public Etapa getEtapaMaisRapida() {
        Etapa maisRapida = null;
        for (Etapa e : etapasPorNumero.values()) {
            if (maisRapida == null || e.getDuracao().getTotalSegundos() < maisRapida.getDuracao().getTotalSegundos()) {
                maisRapida = e;
            }
        }
        return maisRapida;
    }

    /**
     * Compara o tempo total acumulado entre este ciclista e outro, retornando quem está à frente
     * e a diferença exata em minutos e segundos (conforme especificação do BOP-GAMES).
     */
    public String compararGeralCom(Ciclista outro) {
        if (outro == null) {
            throw new IllegalArgumentException("Ciclista para comparação não pode ser nulo.");
        }
        int meuTempo = this.calcularTempoTotalSegundos();
        int tempoOutro = outro.calcularTempoTotalSegundos();
        int diferenca = Math.abs(meuTempo - tempoOutro);
        String diffMinSeg = Duracao.formatarMinutosESegundos(diferenca);

        if (meuTempo < tempoOutro) {
            return String.format("%s terminou à frente de %s com vantagem de %s (%s vs %s).",
                    this.getNome(), outro.getNome(), diffMinSeg,
                    Duracao.formatarCompleto(meuTempo), Duracao.formatarCompleto(tempoOutro));
        } else if (tempoOutro < meuTempo) {
            return String.format("%s terminou à frente de %s com vantagem de %s (%s vs %s).",
                    outro.getNome(), this.getNome(), diffMinSeg,
                    Duracao.formatarCompleto(tempoOutro), Duracao.formatarCompleto(meuTempo));
        } else {
            return String.format("Empate técnico geral! %s e %s acumulam exatamente %s.",
                    this.getNome(), outro.getNome(), Duracao.formatarCompleto(meuTempo));
        }
    }

    /**
     * Retorna o vencedor de uma etapa específica em um confronto direto entre dois ciclistas,
     * ou null em caso de empate exato ou etapa não disputada por algum deles.
     */
    public Ciclista vencedorDaEtapa(Ciclista outro, int numeroEtapa) {
        if (outro == null) return null;
        Etapa minhaEtapa = this.getEtapaPorNumero(numeroEtapa);
        Etapa etapaOutro = outro.getEtapaPorNumero(numeroEtapa);

        if (minhaEtapa == null || etapaOutro == null) {
            return null;
        }
        int t1 = minhaEtapa.getDuracao().getTotalSegundos();
        int t2 = etapaOutro.getDuracao().getTotalSegundos();
        if (t1 < t2) return this;
        if (t2 < t1) return outro;
        return null; // empate exato
    }

    /**
     * Relatório detalhado do confronto direto em uma etapa específica.
     */
    public String compararEtapaCom(Ciclista outro, int numeroEtapa) {
        Etapa minhaEtapa = this.getEtapaPorNumero(numeroEtapa);
        Etapa etapaOutro = outro.getEtapaPorNumero(numeroEtapa);

        if (minhaEtapa == null && etapaOutro == null) {
            return "Nenhum dos dois ciclistas possui tempo registrado na Etapa " + numeroEtapa + ".";
        }
        if (minhaEtapa == null) {
            return this.getNome() + " não possui registro na Etapa " + numeroEtapa + ".";
        }
        if (etapaOutro == null) {
            return outro.getNome() + " não possui registro na Etapa " + numeroEtapa + ".";
        }

        int t1 = minhaEtapa.getDuracao().getTotalSegundos();
        int t2 = etapaOutro.getDuracao().getTotalSegundos();
        int diff = Math.abs(t1 - t2);

        if (t1 < t2) {
            return String.format("Etapa %02d: %s terminou à frente de %s por %s (%s vs %s).",
                    numeroEtapa, this.getNome(), outro.getNome(),
                    Duracao.formatarMinutosESegundos(diff),
                    minhaEtapa.getDuracao().getTempoGasto(),
                    etapaOutro.getDuracao().getTempoGasto());
        } else if (t2 < t1) {
            return String.format("Etapa %02d: %s terminou à frente de %s por %s (%s vs %s).",
                    numeroEtapa, outro.getNome(), this.getNome(),
                    Duracao.formatarMinutosESegundos(diff),
                    etapaOutro.getDuracao().getTempoGasto(),
                    minhaEtapa.getDuracao().getTempoGasto());
        } else {
            return String.format("Etapa %02d: Empate exato entre %s e %s (%s)!",
                    numeroEtapa, this.getNome(), outro.getNome(),
                    minhaEtapa.getDuracao().getTempoGasto());
        }
    }

    public int getPontosMontanha() {
        return pontosMontanha;
    }

    public void adicionarPontosMontanha(int pontos) {
        if (pontos > 0) this.pontosMontanha += pontos;
    }

    public void resetarPontos() {
        this.pontosMontanha = 0;
        this.pontosSprint = 0;
    }

    public int getPontosSprint() {
        return pontosSprint;
    }

    public void adicionarPontosSprint(int pontos) {
        if (pontos > 0) this.pontosSprint += pontos;
    }

    @Override
    public int compareTo(Ciclista outro) {
        // Prioriza quem tem mais etapas concluídas; em igualdade, menor tempo vence
        if (this.getQuantidadeEtapasConcluidas() != outro.getQuantidadeEtapasConcluidas()) {
            return Integer.compare(outro.getQuantidadeEtapasConcluidas(), this.getQuantidadeEtapasConcluidas());
        }
        return Integer.compare(this.calcularTempoTotalSegundos(), outro.calcularTempoTotalSegundos());
    }
}
