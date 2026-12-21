package model;

import java.util.Date;

/**
 * Representa um registro de abastecimento compatível com Java 8,
 * DAO e tela principal.
 */
public class Abastecimento {

    private int id;
    private String veiculoPlacaDoCarro;
    private Integer postoId;
    private Date dataDeAbastecimento;
    private String tipoCombustivel;
    private double kmInicial;
    private double kmFinal;
    private double precoLitro;
    private double precoPago;
    private double quantidadeDeLitros;
    private double distanciaPercorrida;
    private double mediaPorLitro;
    private double custoPorKm;
    private int diasDesdeUltimo;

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

    public double getKmInicial() {
        return kmInicial;
    }

    public void setKmInicial(double kmInicial) {
        this.kmInicial = kmInicial;
    }

    public double getKmFinal() {
        return kmFinal;
    }

    public void setKmFinal(double kmFinal) {
        this.kmFinal = kmFinal;
    }

    public double getPrecoLitro() {
        return precoLitro;
    }

    public void setPrecoLitro(double precoLitro) {
        this.precoLitro = precoLitro;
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

    public double getCustoPorKm() {
        return custoPorKm;
    }

    public void setCustoPorKm(double custoPorKm) {
        this.custoPorKm = custoPorKm;
    }

    public int getDiasDesdeUltimo() {
        return diasDesdeUltimo;
    }

    public void setDiasDesdeUltimo(int diasDesdeUltimo) {
        this.diasDesdeUltimo = diasDesdeUltimo;
    }
}