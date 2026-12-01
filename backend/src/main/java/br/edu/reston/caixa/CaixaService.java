package br.edu.reston.caixa;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.reston.auditoria.AuditoriaService;
import br.edu.reston.auth.FuncionarioDetalhes;
import br.edu.reston.caixa.dto.TurnoResposta;
import br.edu.reston.erro.AcessoNegadoException;
import br.edu.reston.erro.ConflitoException;
import br.edu.reston.erro.NaoEncontradoException;
import br.edu.reston.erro.RegraDeNegocioException;
import br.edu.reston.funcionario.FuncionarioRepository;
import br.edu.reston.funcionario.Perfil;

// abertura, fechamento e consulta do histórico do turno de caixa
@Service
public class CaixaService {

    // Repositório dos turnos de caixa
    private final TurnoRepository repositorio;

    // Utilizado para consultar os pagamentos realizados em cada turno
    private final PagamentoRepository pagamentos;

    // Permite buscar os dados dos funcionários vinculados aos turnos,
    private final FuncionarioRepository funcionarios;

    // Serviço utilizado para registrar as operações realizadas no caixa.
    private final AuditoriaService auditoria;

    // Os serviços e repositórios são recebidos pelo construtor
    public CaixaService(TurnoRepository repositorio, PagamentoRepository pagamentos, FuncionarioRepository funcionarios,
                        AuditoriaService auditoria) {
        this.repositorio = repositorio;
        this.pagamentos = pagamentos;
        this.funcionarios = funcionarios;
        this.auditoria = auditoria;
    }

    // Abre um novo turno de caixa, o sistema não permite que exista mais de um caixa aberto ao mesmo tempo
    @Transactional
    public TurnoResposta abrir(BigDecimal valorInicial, FuncionarioDetalhes autor) {

        // Antes de abrir um novo turno, verifica se já existe algum aberto
        if (repositorio.findByStatus(StatusTurno.ABERTO).isPresent()) {
            throw new ConflitoException("Já existe um caixa aberto. Feche o turno atual antes de abrir outro.");
        }

        CaixaTurno turno;

        try {
            // Cria o turno com o ID do funcionário responsável e o valor inicial.
            turno = repositorio.saveAndFlush(new CaixaTurno(autor.getId(), valorInicial));
        } catch (DataIntegrityViolationException erro) {
            throw new ConflitoException("Já existe um caixa aberto. Feche o turno atual antes de abrir outro.");
        }

        // Registra na auditoria quem abriu o caixa e qual foi o valor inicial.
        auditoria.registrar(autor.getId(), autor.getUsername(), "TURNO_ABERTO", "caixa_turno", String.valueOf(turno.getId()),
                "valorInicial=" + valorInicial);

        return resposta(turno);
    }

    // Busca o turno que está aberto no momento.
    @Transactional(readOnly = true)
    public Optional<TurnoResposta> turnoAtual() {
        return repositorio.findByStatus(StatusTurno.ABERTO).map(this::resposta);
    }

    // Retorna os 30 turnos mais recentes, organizados pela data de abertura
    @Transactional(readOnly = true)
    public List<TurnoResposta> historico() {
        return repositorio.findTop30ByOrderByAbertoEmDesc().stream().map(this::resposta).toList();
    }

    // Realiza o fechamento de um turno, recebendo o valor contado no caixa e tbm os dados do funcionario responsavel
    @Transactional
    public TurnoResposta fechar(Long id, BigDecimal valorContado, FuncionarioDetalhes autor) {

        // Procura o turno pelo ID. Caso não encontre, informa que ele não existe
        CaixaTurno turno = repositorio.findById(id).orElseThrow(() -> new NaoEncontradoException("Turno não encontrado."));

        // Impede que um turno que já foi fechado passe pelo processo novamente
        if (turno.getStatus() != StatusTurno.ABERTO) {
            throw new RegraDeNegocioException("Este turno já foi fechado.");
        }

        // O operador só pode fechar o próprio caixa.
        if (autor.getPerfil() == Perfil.CAIXA && !turno.getOperadorId().equals(autor.getId())) {
            throw new AcessoNegadoException("Só quem abriu o caixa (ou um gerente) pode fechá-lo.");
        }

        // Atualiza os dados do turno com o valor contado no fechamento
        turno.fechar(valorContado);

        // Monta a resposta com os valores atualizados do caixa.
        TurnoResposta resposta = resposta(turno);

        // Guarda na auditoria quem realizou o fechamento e os valores
        auditoria.registrar(autor.getId(), autor.getUsername(), "TURNO_FECHADO", "caixa_turno", String.valueOf(id),
                "esperado=" + resposta.dinheiroEsperado() + ", contado=" + valorContado + ", diferenca=" + resposta.diferenca());

        return resposta;
    }

    //  calcula os totais recebidos em cada forma de pagamento
    private TurnoResposta resposta(CaixaTurno turno) {

        // Inicializa os valores de cada forma de pagamento com zero
        BigDecimal pix = BigDecimal.ZERO;
        BigDecimal cartao = BigDecimal.ZERO;
        BigDecimal dinheiro = BigDecimal.ZERO;

        // Guarda a quantidade total de pagamentos realizados no turno.
        long quantidade = 0;

        for (Object[] linha : pagamentos.totaisDoTurno(turno.getId())) {

            // contém a quantidade de registros encontrados.
            BigDecimal soma = (BigDecimal) linha[1];
            quantidade += (Long) linha[2];

            // Separa os valores de acordo com a forma de pagamento utilizada.
            switch ((MetodoPagamento) linha[0]) {
                case PIX -> pix = soma;
                case CARTAO -> cartao = soma;
                case DINHEIRO -> dinheiro = soma;
            }
        }

        // valor inicial somado aos pagamentos recebidos em dinheiro
        BigDecimal esperado = turno.getValorInicial().add(dinheiro);

        // Se o turno ainda não foi fechado, a diferença permanece nula.
        BigDecimal diferenca = turno.getValorContado() == null ? null : turno.getValorContado().subtract(esperado);

        // Busca o nome do funcionário responsável pela abertura do turno.
        String operador = funcionarios.findById(turno.getOperadorId()).map(f -> f.getNome()).orElse("—");

        // inlui os totais por forma de pagamento e a diferença do caixa.
        return new TurnoResposta(turno.getId(), turno.getOperadorId(), operador, turno.getAbertoEm(), turno.getFechadoEm(),
                turno.getValorInicial(), turno.getValorContado(), turno.getStatus(), pix, cartao, dinheiro,
                pix.add(cartao).add(dinheiro), quantidade, esperado, diferenca);
    }
}