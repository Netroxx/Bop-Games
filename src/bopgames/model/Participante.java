package bopgames.model;

/**
 * Classe base abstrata para todos os atletas inscritos no BOP-GAMES.
 */
public abstract class Participante {
    private String nome;
    private int numero;
    private String cidade;
    private String equipe;

    public Participante(String nome, int numero, String cidade, String equipe) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do participante não pode ser vazio.");
        }
        if (numero <= 0) {
            throw new IllegalArgumentException("O número de inscrição deve ser positivo.");
        }
        if (cidade == null || cidade.trim().isEmpty()) {
            throw new IllegalArgumentException("A cidade de origem não pode ser vazia.");
        }
        this.nome = nome.trim();
        this.numero = numero;
        this.cidade = cidade.trim();
        this.equipe = (equipe == null || equipe.trim().isEmpty()) ? "Independente" : equipe.trim();
    }

    public Participante(String nome, int numero, String cidade) {
        this(nome, numero, cidade, "Independente");
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome inválido.");
        }
        this.nome = nome.trim();
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("Número inválido.");
        }
        this.numero = numero;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        if (cidade == null || cidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Cidade inválida.");
        }
        this.cidade = cidade.trim();
    }

    public String getEquipe() {
        return equipe;
    }

    public void setEquipe(String equipe) {
        this.equipe = (equipe == null || equipe.trim().isEmpty()) ? "Independente" : equipe.trim();
    }

    public abstract String getModalidade();

    @Override
    public String toString() {
        return String.format("#%03d %s (%s) - Equipe: %s", numero, nome, cidade, equipe);
    }
}
