package br.edu.ifsp.carteiras.cotacoes.client;

public class ServicoCotacoesIndisponivelException extends RuntimeException {
    public ServicoCotacoesIndisponivelException(String message, Throwable cause) {
        super(message, cause);
    }
}
