package br.edu.reston.configuracao;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Lê e converte os parâmetros operacionais do sistema (falha se alguma chave obrigatória faltar no banco)
@Service
public class ConfiguracaoService {

    private final ConfiguracaoRepository repositorio;

    public ConfiguracaoService(ConfiguracaoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public int minutos(String chave) {
        Configuracao c = repositorio.findById(chave)
                .orElseThrow(() -> new IllegalStateException("Configuração não encontrada: " + chave));
        return Integer.parseInt(c.getValor());
    }

    // Percentual padrão da taxa de serviço aplicada sobre as comandas (chave: taxa_servico_percentual)
    public BigDecimal taxaDeServico() {
        Configuracao c = repositorio.findById("taxa_servico_percentual")
                .orElseThrow(() -> new IllegalStateException("Configuração não encontrada: taxa_servico_percentual"));
        return new BigDecimal(c.getValor());
    }

    // Tempo padrão de permanência usado para detectar conflito de horários entre reservas
    public int duracaoDaReserva() {
        return minutos("reserva_duracao_min");
    }

    // Tempo de atraso tolerado após o horário marcado antes de considerar no-show
    public int toleranciaDaReserva() {
        return minutos("reserva_tolerancia_min");
    }
}
