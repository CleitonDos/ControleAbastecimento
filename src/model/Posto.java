package model;

/**
 * Representa um posto de combustível onde os abastecimentos são realizados.
 */
public class Posto {

    /** Identificador único do posto no banco de dados. */
    private int id;

    /** Placa do veículo associada ao registro (conforme estrutura inicial). */
    private String veiculoPlacaDoCarro;

    /** Nome comercial do posto. */
    private String nome;

    /** Endereço ou referência de localização do posto. */
    private String localizacao;

    /** Construtor padrão. */
    public Posto() {
    }

    /**
     * Construtor com dados principais do posto.
     *
     * @param id identificador do posto
     * @param veiculoPlacaDoCarro placa do veículo vinculada
     * @param nome nome do posto
     * @param localizacao localização do posto
     */
    public Posto(int id, String veiculoPlacaDoCarro, String nome, String localizacao) {
        this.id = id;
        this.veiculoPlacaDoCarro = veiculoPlacaDoCarro;
        this.nome = nome;
        this.localizacao = localizacao;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getVeiculoPlacaDoCarro() {
        return veiculoPlacaDoCarro;
    }

    public void setVeiculoPlacaDoCarro(String veiculoPlacaDoCarro) {
        this.veiculoPlacaDoCarro = veiculoPlacaDoCarro;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    /**
     * Formata o nome do posto para exibição em listas e combos.
     *
     * @return nome e localização (quando informada)
     */
    @Override
    public String toString() {
        if (localizacao == null || localizacao.trim().isEmpty()) {
            return nome;
        }
        return nome + " (" + localizacao + ")";
    }
}