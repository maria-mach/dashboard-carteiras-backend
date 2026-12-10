package br.edu.ifsp.carteiras.carteiras.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidade de transacao do modulo Carteiras.
 * Referencia o ativo exclusivamente pelo identificador ticker (sem relacionamento JPA entre modulos).
 */
@Entity
@Table(name = "transacoes")
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "carteira_id", nullable = false)
    private Long carteiraId;

    @Column(nullable = false, length = 15)
    private String ticker;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoTransacao tipo;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(name = "preco_unitario", nullable = false, precision = 15, scale = 2)
    private BigDecimal precoUnitario;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal taxas = BigDecimal.ZERO;

    @Column(name = "data_operacao", nullable = false)
    private LocalDate dataOperacao;

    protected Transacao() {
    }

    public Transacao(Long carteiraId, String ticker, TipoTransacao tipo, Integer quantidade,
                     BigDecimal precoUnitario, BigDecimal taxas, LocalDate dataOperacao) {
        this.carteiraId = carteiraId;
        this.ticker = ticker;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.taxas = taxas != null ? taxas : BigDecimal.ZERO;
        this.dataOperacao = dataOperacao;
    }

    public Long getId() {
        return id;
    }

    public Long getCarteiraId() {
        return carteiraId;
    }

    public String getTicker() {
        return ticker;
    }

    public TipoTransacao getTipo() {
        return tipo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public BigDecimal getTaxas() {
        return taxas;
    }

    public LocalDate getDataOperacao() {
        return dataOperacao;
    }
}
