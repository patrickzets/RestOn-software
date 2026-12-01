package br.edu.reston.pedido;

// Estados do ciclo de vida do pedido desde o lançamento até a entrega ou cancelamento
public enum StatusPedido {
    RECEBIDO,
    EM_PREPARO,
    PRONTO,
    ENTREGUE,
    CANCELADO;

    // Único passo seguinte permitido na esteira padrão de preparo; retorna nulo para estados terminais
    public StatusPedido proximo() {
        return switch (this) {
            case RECEBIDO -> EM_PREPARO;
            case EM_PREPARO -> PRONTO;
            case PRONTO -> ENTREGUE;
            default -> null;
        };
    }
}
