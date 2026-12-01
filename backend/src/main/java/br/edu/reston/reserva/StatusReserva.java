package br.edu.reston.reserva;

import java.util.List;

// Estados do ciclo de vida de uma reserva desde o agendamento até o desfecho
public enum StatusReserva {
    ATIVA,
    CHEGOU,
    CONCLUIDA,
    CANCELADA,
    NAO_COMPARECEU;

    // Estados em que a reserva ainda ocupa a agenda da mesa; os demais já encerraram ou foram cancelados
    public static final List<StatusReserva> QUE_SEGURAM_A_MESA = List.of(ATIVA, CHEGOU);
}
