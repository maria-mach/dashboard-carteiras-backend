package br.edu.ifsp.carteiras.carteiras.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "carteiras")
public class Carteira {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 200)
    private String objetivo;

    @Column(length = 40)
    private String prazo;

    @Column(name = "perfil_risco", length = 30)
    private String perfilRisco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusCarteira status = StatusCarteira.ATIVA;

    protected Carteira() {
    }

    public Carteira(String nome, String objetivo, String prazo, String perfilRisco) {
        this.nome = nome;
        this.objetivo = objetivo;
        this.prazo = prazo;
        this.perfilRisco = perfilRisco;
        this.status = StatusCarteira.ATIVA;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) {
        this.objetivo = objetivo;
    }

    public String getPrazo() {
        return prazo;
    }

    public void setPrazo(String prazo) {
        this.prazo = prazo;
    }

    public String getPerfilRisco() {
        return perfilRisco;
    }

    public void setPerfilRisco(String perfilRisco) {
        this.perfilRisco = perfilRisco;
    }

    public StatusCarteira getStatus() {
        return status;
    }

    public void setStatus(StatusCarteira status) {
        this.status = status;
    }
}
