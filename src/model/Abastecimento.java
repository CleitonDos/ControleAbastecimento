package model;

import java.util.Date;

/**
 * Representa um registro de abastecimento realizado por um veículo em um posto.
 */
public class Abastecimento {

    /** Identificador único do abastecimento. */
    private int id;

    /** Placa do veículo abastecido. */
    private String veiculoPlacaDoCarro;

    /** Identificador do posto utilizado (pode ser nulo se não informado). */
    private Integer postoId;

    /** Data em que o abastecimento ocorreu. */
    private Date dataDeAbastecimento;

    /** Tipo de combustível utilizado (ex.: Gasolina, Etanol, Diesel). */
    private String tipoCombustivel;

    /** Valor total pago no abastecimento. */
    private double precoPago;

    /** Quantidade de combustível abastecida em litros. */
    private double quantidadeDeLitros;

    /** Distância percorrida associada ao registro. */
    private double distanciaPercorrida;

    /** Média calculada de distância por litro. */
    private double mediaPorLitro;

    /** Construtor padrão. */
    public Abastecimento() {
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

    public Integer getPostoId() {
        return postoId;
    }

    public void setPostoId(Integer postoId) {
        this.postoId = postoId;
    }

    public Date getDataDeAbastecimento() {
        return dataDeAbastecimento;
    }

    public void setDataDeAbastecimento(Date dataDeAbastecimento) {
        this.dataDeAbastecimento = dataDeAbastecimento;
    }

    public String getTipoCombustivel() {
        return tipoCombustivel;
    }

    public void setTipoCombustivel(String tipoCombustivel) {
        this.tipoCombustivel = tipoCombustivel;
    }

    public double getPrecoPago() {
        return precoPago;
    }

    public void setPrecoPago(double precoPago) {
        this.precoPago = precoPago;
    }

    public double getQuantidadeDeLitros() {
        return quantidadeDeLitros;
    }

    public void setQuantidadeDeLitros(double quantidadeDeLitros) {
        this.quantidadeDeLitros = quantidadeDeLitros;
    }

    public double getDistanciaPercorrida() {
        return distanciaPercorrida;
    }

    public void setDistanciaPercorrida(double distanciaPercorrida) {
        this.distanciaPercorrida = distanciaPercorrida;
    }

    public double getMediaPorLitro() {
        return mediaPorLitro;
    }

    public void setMediaPorLitro(double mediaPorLitro) {
        this.mediaPorLitro = mediaPorLitro;
    }
}