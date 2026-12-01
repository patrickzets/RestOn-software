package br.edu.reston.cardapio;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.reston.auditoria.AuditoriaService;
import br.edu.reston.auth.FuncionarioDetalhes;
import br.edu.reston.cardapio.dto.CategoriaRequest;
import br.edu.reston.cardapio.dto.CategoriaResposta;
import br.edu.reston.erro.ConflitoException;
import br.edu.reston.erro.NaoEncontradoException;
import br.edu.reston.erro.RegraDeNegocioException;

// Serviço que cuida do cadastro e organização das categorias do cardápio.
@Service
public class CategoriaService {

    private final CategoriaRepository repositorio;
    private final ProdutoRepository produtos;
    private final AuditoriaService auditoria;

    // Recebe os repositorios e o serviço de auditoria que serão utilizados aqui.
    public CategoriaService(CategoriaRepository repositorio, ProdutoRepository produtos, AuditoriaService auditoria) {
        this.repositorio = repositorio;
        this.produtos = produtos;
        this.auditoria = auditoria;
    }

    // Busca as categorias junto com a quantidade de produtos ativos em cada uma.
    @Transactional(readOnly = true)
    public List<CategoriaResposta> listar() {

        // Guarda o ID da categoria e a quantidade de produtos encontrados.
        Map<Long, Long> quantidades = new HashMap<>();
        for (Object[] linha : produtos.contarAtivosPorCategoria()) {
            quantidades.put((Long) linha[0], (Long) linha[1]);
        }

        // Monta a resposta de cada categoria.
        return repositorio.findAllByOrderByOrdemAscNomeAsc().stream()
                .map(c -> CategoriaResposta.de(c, quantidades.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    // Cadastra uma nova categoria no cardápio.
    @Transactional
    public CategoriaResposta criar(CategoriaRequest dados, FuncionarioDetalhes autor) {

        // Remove espaços desnecessários antes de salvar o nome.
        String nome = dados.nome().trim();

        // Não permite duas categorias com o mesmo nome, mesmo maiusculas ou minusculas sejam diferentes
        if (repositorio.existsByNomeIgnoreCase(nome)) {
            throw new ConflitoException("Já existe a categoria " + nome + ".");
        }

        // Define a posição da nova categoria com base na quantidade já cadastrada.
        int proximaOrdem = (int) repositorio.count();
        Categoria categoria = repositorio.save(new Categoria(nome, proximaOrdem));

        registrar(autor, "CATEGORIA_CRIADA", categoria, "nome=" + nome);
        return CategoriaResposta.de(categoria, 0);
    }

    // Altera o nome de uma categoria que já existe.
    @Transactional
    public CategoriaResposta renomear(Long id, CategoriaRequest dados, FuncionarioDetalhes autor) {
        Categoria categoria = buscar(id);
        String nome = dados.nome().trim();

        // Confere se o novo nome já está sendo usado por outra categoria.
        if (repositorio.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ConflitoException("Já existe a categoria " + nome + ".");
        }

        // Guarda o nome antigo para registrar o que foi alterado na auditoria.
        String antes = categoria.getNome();
        categoria.setNome(nome);

        registrar(autor, "CATEGORIA_ALTERADA", categoria, antes + " -> " + nome);
        return CategoriaResposta.de(categoria, 0);
    }

    // direcao -1 move pra cima e +1 move pra baixo na lista.
    @Transactional
    public List<CategoriaResposta> mover(Long id, int direcao, FuncionarioDetalhes autor) {

        // Busca todas as categorias na ordem atual.
        List<Categoria> lista = repositorio.findAllByOrderByOrdemAscNomeAsc();
        int posicao = -1;

        // Descobre em qual posição está a categoria que queremos mover.
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equals(id)) posicao = i;
        }

        if (posicao < 0) {
            throw new NaoEncontradoException("Categoria não encontrada.");
        }

        // Calcula a nova posição de acordo com a direção informada.
        int destino = posicao + direcao;

        // Só realiza a mudança se a posição de destino estiver dentro da lista.
        if (destino >= 0 && destino < lista.size()) {
            Categoria movida = lista.remove(posicao);
            lista.add(destino, movida);

            // Atualiza a ordem de todas as categorias depois da movimentação.
            for (int i = 0; i < lista.size(); i++) {
                lista.get(i).setOrdem(i);
            }

            registrar(autor, "CATEGORIA_REORDENADA", movida, "nome=" + movida.getNome());
        }

        // Retorna a lista já com a nova ordem.
        return listar();
    }

    // Exclui uma categoria, mas antes verifica se ainda existem produtos vinculados a ela.
    @Transactional
    public void excluir(Long id, FuncionarioDetalhes autor) {
        Categoria categoria = buscar(id);

        // Não deixa excluir uma categoria que ainda está sendo utilizada por produtos.
        if (produtos.existsByCategoriaId(id)) {
            throw new RegraDeNegocioException("Esta categoria tem produtos. Mude os produtos de categoria antes de excluir.");
        }

        repositorio.delete(categoria);
        registrar(autor, "CATEGORIA_EXCLUIDA", categoria, "nome=" + categoria.getNome());
    }

    // Procura uma categoria pelo ID. Caso não encontre, retorna o erro correspondente.
    private Categoria buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() -> new NaoEncontradoException("Categoria não encontrada."));
    }

    private void registrar(FuncionarioDetalhes autor, String acao, Categoria categoria, String detalhes) {
        auditoria.registrar(autor.getId(), autor.getUsername(), acao, "categoria", String.valueOf(categoria.getId()), detalhes);
    }
}