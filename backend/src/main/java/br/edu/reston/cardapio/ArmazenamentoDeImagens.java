package br.edu.reston.cardapio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import br.edu.reston.erro.NaoEncontradoException;
import br.edu.reston.erro.RegraDeNegocioException;

// Classe responsavel por guardar e recuperar as imagens dos produtos.
@Component
public class ArmazenamentoDeImagens {

    // guarda os bytes da imagem e o tipo do arquivo, para depois enviar ao frontend
    public record Imagem(byte[] bytes, MediaType tipo) {
    }

    // Caminho da pasta onde as imagens serão guardadas.
    private final Path pasta;

    public ArmazenamentoDeImagens(@Value("${reston.upload.diretorio}") String diretorio) {
        this.pasta = Path.of(diretorio).toAbsolutePath().normalize();
    }

    // Recebe a imagem enviada pelo usuario e salva na pasta configurada.
    public String salvar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraDeNegocioException("Escolha uma imagem.");
        }
        try {
            return salvar(arquivo.getBytes());
        } catch (IOException erro) {
            throw new IllegalStateException("Não consegui gravar a imagem.", erro);
        }
    }

    // Isso é utilizado nos dados de demonstração do sistema.
    public String salvar(byte[] bytes) {
        try {
            // Gera um nome aleatório para evitar arquivos com nomes repetidos.
            String nome = UUID.randomUUID() + "." + descobrirExtensao(bytes);

            // Cria a pasta caso ela ainda não exista e depois grava o arquivo.
            Files.createDirectories(pasta);
            Files.write(pasta.resolve(nome), bytes);
            return nome;
        } catch (IOException erro) {
            throw new IllegalStateException("Não consegui gravar a imagem.", erro);
        }
    }

    // Busca uma imagem pelo nome e retorna seu conteúdo junto com o formato.
    public Imagem ler(String nome) {
        Path arquivo = caminhoSeguro(nome);
        try {
            // Confere se o arquivo existe antes de tentar fazer a leitura.
            if (!Files.exists(arquivo)) {
                throw new NaoEncontradoException("Imagem não encontrada.");
            }
            return new Imagem(Files.readAllBytes(arquivo), tipoPelaExtensao(nome));
        } catch (IOException erro) {
            throw new IllegalStateException("Não consegui ler a imagem.", erro);
        }
    }

    // Exclui uma imagem da pasta de uploads
    public void apagar(String nome) {
        // Não tenta apagar nada quando o nome não foi informado.
        if (nome == null) return;
        try {
            Files.deleteIfExists(caminhoSeguro(nome));
        } catch (IOException erro) {
            // Se der algum problema na exclusão, o sistema continua normalmente.
        }
    }

    // Descobre o formato da imagem olhando os primeiros bytes do arquivo.
    private String descobrirExtensao(byte[] b) {

        // Verifica a assinatura de arquivos JPG.
        if (b.length > 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }

        // Verifica se o arquivo possui a assinatura de uma imagem PNG.
        if (b.length > 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "png";
        }

        // O formato possui uma assinatura própria, que é conferida aqui.
        if (b.length > 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "webp";
        }

        // Se não for nenhum dos formatos aceitos, a imagem não é salva.
        throw new RegraDeNegocioException("Use uma imagem JPG, PNG ou WebP.");
    }

    // Define o tipo da imagem que será utilizado na resposta.
    private MediaType tipoPelaExtensao(String nome) {
        if (nome.endsWith(".png")) return MediaType.IMAGE_PNG;
        if (nome.endsWith(".webp")) return MediaType.parseMediaType("image/webp");

        // Quando não for PNG ou WebP, considera como JPG.
        return MediaType.IMAGE_JPEG;
    }

    // Confere se o caminho informado realmente pertence à pasta de imagens.
    private Path caminhoSeguro(String nome) {
        Path arquivo = pasta.resolve(nome).normalize();

        if (!arquivo.startsWith(pasta)) {
            throw new NaoEncontradoException("Imagem não encontrada.");
        }
        return arquivo;
    }
}