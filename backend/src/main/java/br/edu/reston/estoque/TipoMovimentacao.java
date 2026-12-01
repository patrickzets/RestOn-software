package br.edu.reston.estoque;

// Origem da alteração de saldo: reposição, contagem física, venda ou estorno por cancelamento
public enum TipoMovimentacao {
    ENTRADA, AJUSTE, SAIDA_PEDIDO, DEVOLUCAO
}
