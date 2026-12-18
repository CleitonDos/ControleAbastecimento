package model;

/**
 * Representa um veículo cadastrado no sistema de controle de abastecimento.
 */
public class Veiculo {

    /** Placa identificadora do veículo (chave primária). */
    private String placaDoCarro;

    /** Modelo ou descrição do veículo. */
    private String modeloDoCarro;

    /** Ano de fabricação do veículo. */
    private int anoDoCarro;

    /** Construtor padrão. */
    public Veiculo() {
    }

    /**
     * Construtor completo do veículo.
     *
     * @param placaDoCarro placa do veículo
     * @param modeloDoCarro modelo do veículo
     * @param anoDoCarro ano de fabricação
     */
    public Veiculo(String placaDoCarro, String modeloDoCarro, int anoDoCarro) {
        this.placaDoCarro = placaDoCarro;
        this.modeloDoCarro = modeloDoCarro;
        this.anoDoCarro = anoDoCarro;
    }

    public String getPlacaDoCarro() {
        return placaDoCarro;
    }

    public void setPlacaDoCarro(String placaDoCarro) {
        this.placaDoCarro = placaDoCarro;
    }

    public String getModeloDoCarro() {
        return modeloDoCarro;
    }

    public void setModeloDoCarro(String modeloDoCarro) {
        this.modeloDoCarro = modeloDoCarro;
    }

    public int getAnoDoCarro() {
        return anoDoCarro;
    }

    public void setAnoDoCarro(int anoDoCarro) {
        this.anoDoCarro = anoDoCarro;
    }

    /**
     * Formata a exibição do veículo em componentes como {@code JComboBox}.
     *
     * @return placa e modelo concatenados
     */
    @Override
    public String toString() {
        return placaDoCarro + " - " + modeloDoCarro;
    }
}