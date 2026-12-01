package br.edu.reston.relatorio;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.reston.relatorio.Relatorios.Painel;
import br.edu.reston.relatorio.Relatorios.Vendas;

// Endpoints gerenciais para indicadores operacionais em tempo real e relatórios de faturamento
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
public class RelatorioController {

    private final RelatorioService servico;

    public RelatorioController(RelatorioService servico) {
        this.servico = servico;
    }

    // Retorna o resumo operacional do momento para o painel da gerência
    @GetMapping("/painel")
    public Painel painel() {
        return servico.painel();
    }

    // Consolida o faturamento e o desempenho de vendas dentro do intervalo de datas informado
    @GetMapping("/relatorios/vendas")
    public Vendas vendas(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {
        return servico.vendas(de, ate);
    }
}
