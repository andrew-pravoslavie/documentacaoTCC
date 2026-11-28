package br.edu.securedesk.governanca.adapter.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Armazenamento em disco dos arquivos de evidência enviados nas tarefas de remediação.
 * O nome gravado (prefixo "tarefa{id}_") coincide com o caminho "/uploads/{nome}" registrado
 * pelo caso de uso, mantendo banco e disco consistentes.
 */
@Component
public class EvidenciaFileStorage {

    private static final int TAMANHO_MAXIMO_NOME = 180;
    private static final Set<String> EXTENSOES_PERMITIDAS = Set.of(
            ".pdf", ".png", ".jpg", ".jpeg", ".webp",
            ".txt", ".csv", ".doc", ".docx", ".xls", ".xlsx"
    );

    private final Path diretorioBase;

    public EvidenciaFileStorage(@Value("${securedesk.uploads.dir:uploads}") String diretorio) {
        this.diretorioBase = Paths.get(diretorio).toAbsolutePath().normalize();
    }

    /**
     * Grava o arquivo e devolve o nome definitivo (sanitizado e prefixado com a tarefa).
     *
     * @throws IllegalArgumentException se o arquivo for vazio, tiver extensão não permitida ou já existir evidência de mesmo nome na tarefa
     * @throws IllegalStateException    se houver falha de E/S
     */
    public String armazenar(Long tarefaId, MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new IllegalArgumentException("Selecione um arquivo para anexar como evidência.");
        }
        String nome = nomeDefinitivo(tarefaId, arquivo.getOriginalFilename());
        validarExtensao(nome);
        try {
            Files.createDirectories(diretorioBase);
            try (InputStream in = arquivo.getInputStream()) {
                Files.copy(in, resolver(nome));
            }
            return nome;
        } catch (FileAlreadyExistsException ex) {
            throw new IllegalArgumentException(
                    "Já existe uma evidência com o nome '" + nome + "' nesta tarefa. Renomeie o arquivo e tente novamente.");
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível gravar o arquivo de evidência.", ex);
        }
    }

    public Resource carregar(String nomeArquivo) {
        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            throw new NoSuchElementException("Arquivo de evidência não encontrado no servidor.");
        }
        Path caminho = resolver(nomeArquivo);
        if (!Files.isRegularFile(caminho)) {
            throw new NoSuchElementException("Arquivo de evidência não encontrado no servidor.");
        }
        try {
            return new UrlResource(caminho.toUri());
        } catch (MalformedURLException ex) {
            throw new IllegalStateException("Não foi possível carregar o arquivo de evidência.", ex);
        }
    }

    public void remover(String nomeArquivo) {
        try {
            Files.deleteIfExists(resolver(nomeArquivo));
        } catch (IOException | IllegalArgumentException ignored) {
            // Remoção física é best-effort: o registro no banco já foi tratado pelo caso de uso.
        }
    }

    private static void validarExtensao(String nomeArquivo) {
        int ponto = nomeArquivo.lastIndexOf('.');
        String extensao = ponto >= 0 ? nomeArquivo.substring(ponto).toLowerCase(Locale.ROOT) : "";
        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new IllegalArgumentException(
                    "Tipo de arquivo não permitido. Formatos aceitos: PDF, PNG, JPG, WEBP, TXT, CSV, DOC, DOCX, XLS e XLSX.");
        }
    }

    private Path resolver(String nome) {
        Path destino = diretorioBase.resolve(nome).normalize();
        if (!destino.startsWith(diretorioBase) || destino.equals(diretorioBase)) {
            throw new IllegalArgumentException("Nome de arquivo inválido.");
        }
        return destino;
    }

    static String nomeDefinitivo(Long tarefaId, String nomeOriginal) {
        String base = nomeOriginal == null ? "" : nomeOriginal.replace('\\', '/');
        base = base.substring(base.lastIndexOf('/') + 1).replaceAll("[^\\p{L}\\p{N}._() -]", "_").trim();
        if (base.isEmpty() || base.chars().allMatch(c -> c == '.')) {
            base = "evidencia";
        }
        String prefixo = "tarefa" + tarefaId + "_";
        int limite = TAMANHO_MAXIMO_NOME - prefixo.length();
        if (base.length() > limite) {
            int ponto = base.lastIndexOf('.');
            String extensao = (ponto > 0 && base.length() - ponto <= 10) ? base.substring(ponto) : "";
            base = base.substring(0, limite - extensao.length()) + extensao;
        }
        return prefixo + base;
    }
}
