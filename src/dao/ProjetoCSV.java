package dao;

import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import model.Projeto;

public class ProjetoCSV {

    private static final String CABECALHO = "id;nome;descricao;categoria;status";

    private final Path caminho;

    public ProjetoCSV() {
        this(localizarArquivo());
    }

    public ProjetoCSV(Path caminho) {
        this.caminho = caminho;
    }

    public Path getCaminho() {
        return caminho;
    }

    private static Path localizarArquivo() {
        Path atual = Path.of("").toAbsolutePath();
        Path raiz = atual;

        Path nomePasta = atual.getFileName();
        if (nomePasta != null
                && nomePasta.toString().equalsIgnoreCase("src")
                && atual.getParent() != null) {
            raiz = atual.getParent();
        }
        return raiz.resolve("dados").resolve("projetos.csv");
    }

    public void salvar(List<Projeto> projetos) throws Exception {
        List<String> linhas = new ArrayList<>();
        linhas.add(CABECALHO);

        for (Projeto projeto : projetos) {
            String linha =
                projeto.getId() + ";" +
                limpar(projeto.getNome()) + ";" +
                limpar(projeto.getDescricao()) + ";" +
                limpar(projeto.getCategoria()) + ";" +
                limpar(projeto.getStatus());
            linhas.add(linha);
        }

        Path pasta = caminho.getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);
        }
        Files.write(caminho, linhas, StandardCharsets.UTF_8);
    }

    public List<Projeto> listar() throws Exception {
        List<Projeto> projetos = new ArrayList<>();

        if (!Files.exists(caminho)) {
            return projetos;
        }

        List<String> linhas = lerLinhas();

        for (int i = 1; i < linhas.size(); i++) { // linha 0 é o cabeçalho
            String linha = linhas.get(i);
            if (linha.isBlank()) {
                continue;
            }

            // -1 mantém colunas vazias no fim (ex.: descrição em branco)
            String[] dados = linha.split(";", -1);
            if (dados.length < 5) {
                System.err.println("Linha " + (i + 1) + " ignorada (faltam colunas): " + linha);
                continue;
            }

            try {
                int id = Integer.parseInt(dados[0].trim());
                String nome = dados[1].trim();
                String descricao = dados[2].trim();
                String categoria = dados[3].trim();
                String status = dados[4].trim();

                projetos.add(new Projeto(id, nome, descricao, categoria, status));
            } catch (NumberFormatException e) {
                System.err.println("Linha " + (i + 1) + " ignorada (ID inválido): " + linha);
            }
        }
        return projetos;
    }

    // CSV salvo pelo Excel em português costuma vir em windows-1252 e não em UTF-8
    private List<String> lerLinhas() throws Exception {
        try {
            return Files.readAllLines(caminho, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            return Files.readAllLines(caminho, Charset.forName("windows-1252"));
        }
    }

    // Evita que ";" ou quebras de linha 
    private static String limpar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(";", ",").replace("\r", " ").replace("\n", " ");
    }
} // não permite multiplos acessos
// precisa salvar toda hora
