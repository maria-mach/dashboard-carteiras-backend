package br.edu.ifsp.carteiras.cotacoes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidade JPA interna do modulo de Cotacoes.
 * Regra HU19: restricao unica por (ticker, data_referencia) para evitar duplicidade historica.
 */
@Entity
@Table(
        name = "cotacoes",
        uniqueConstraints = @UniqueConstraint(name = "uk_cotacao_ticker_data", columnNames = {"ticker", "data_referencia"})
)
public class Cotacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 15)
    private String ticker;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false, length = 10)
    private String moeda = "BRL";

    @Column(name = "data_referencia", nullable = false)
    private LocalDate dataReferencia;

    @Column(name = "atualizada_em", nullable = false)
    private LocalDateTime atualizadaEm;

    @Column(nullable = false, length = 60)
    private String fonte;

    protected Cotacao() {
    }

    public Cotacao(String ticker, BigDecimal preco, String moeda, LocalDate dataReferencia, LocalDateTime atualizadaEm, String fonte) {
        this.ticker = ticker;
        this.preco = preco;
        this.moeda = moeda;
        this.dataReferencia = dataReferencia;
        this.atualizadaEm = atualizadaEm;
        this.fonte = fonte;
    }

    public Long getId() {
        return id;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public String getMoeda() {
        return moeda;
    }

    public void setMoeda(String moeda) {
        this.moeda = moeda;
    }

    public LocalDate getDataReferencia() {
        return dataReferencia;
    }

    public void setDataReferencia(LocalDate dataReferencia) {
        this.dataReferencia = dataReferencia;
    }

    public LocalDateTime getAtualizadaEm() {
        return atualizadaEm;
    }

    public void setAtualizadaEm(LocalDateTime atualizadaEm) {
        this.atualizadaEm = atualizadaEm;
    }

    public String getFonte() {
        return fonte;
    }

    public void setFonte(String fonte) {
        this.fonte = fonte;
    }
}
