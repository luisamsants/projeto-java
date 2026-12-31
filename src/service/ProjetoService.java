package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import dao.ProjetoCSV;
import model.Projeto;

public class ProjetoService {

    private volatile List<Projeto> projetos;
    private final ProjetoCSV dao;

    public ProjetoService() {
        projetos = new CopyOnWriteArrayList<>();
        dao = new ProjetoCSV();
    }

    public synchronized void carregar() throws Exception {
        projetos = new CopyOnWriteArrayList<>(dao.listar());
    }

    public synchronized void salvar() throws Exception {
        dao.salvar(projetos);
    }

    public String getCaminhoArquivo() {
        return dao.getCaminho().toString();
    }

    // -- ADICIONAR --

    public boolean adicionar(Projeto projeto) {
        if (projeto.getNome() == null ||
                projeto.getNome().isBlank()) {
            return false;
        }
        if (buscarPorId(projeto.getId()) != null) {
            return false;
        }

        projetos.add(projeto);
        return true;
    }

    // Sugestão de ID para o próximo cadastro (maior ID atual + 1)
    public int proximoId() {
        int maior = 0;
        for (Projeto projeto : projetos) {
            maior = Math.max(maior, projeto.getId());
        }
        return maior + 1;
    }

    // -- ALTERAR --

    public boolean alterarProjeto(Projeto projetoAtualizado) {
        Projeto projeto = buscarPorId(projetoAtualizado.getId());
        if (projeto == null) {
            return false;
        }
        projeto.setNome(projetoAtualizado.getNome());
        projeto.setDescricao(projetoAtualizado.getDescricao());
        projeto.setCategoria(projetoAtualizado.getCategoria());
        projeto.setStatus(projetoAtualizado.getStatus());
        return true;
    }

    public boolean alterarNome(int id, String novoNome) {
        Projeto projeto = buscarPorId(id);
        if (projeto == null) {
            return false;
        }
        projeto.setNome(novoNome);
        return true;
    }

    public boolean alterarDescricao(int id, String novaDescricao) {
        Projeto projeto = buscarPorId(id);
        if (projeto == null) {
            return false;
        }
        projeto.setDescricao(novaDescricao);
        return true;
    }

    public boolean alterarCategoria(int id, String novaCategoria) {
        Projeto projeto = buscarPorId(id);
        if (projeto == null) {
            return false;
        }
        projeto.setCategoria(novaCategoria);
        return true;
    }

    public boolean alterarStatus(int id, String novoStatus) {
        Projeto projeto = buscarPorId(id);
        if (projeto == null) {
            return false;
        }
        projeto.setStatus(novoStatus);
        return true;
    }

    // -- BUSCAR E LISTAR --

    // Somente leitura: quem chama não consegue alterar a lista interna sem passar pelo service
    public List<Projeto> listar() {
        return Collections.unmodifiableList(projetos);
    }

    public Projeto buscarPorId(int id) {
        for (Projeto projeto : projetos) {
            if (projeto.getId() == id) {
                return projeto;
            }
        }
        return null;
    }

    public List<Projeto> buscarPorNome(String texto) {
        List<Projeto> resultado = new ArrayList<>();
        for (Projeto projeto : projetos) {
            if (projeto.getNome().toLowerCase().contains(texto.toLowerCase())) {
                resultado.add(projeto);
            }
        }
        return resultado;
    }

    public List<Projeto> buscarPorCategoria(String categoria) {
        List<Projeto> resultado = new ArrayList<>();
        for (Projeto projeto : projetos) {
            if (projeto.getCategoria().equalsIgnoreCase(categoria)) {
                resultado.add(projeto);
            }
        }
        return resultado;
    }

    public List<Projeto> buscarPorStatus(String status) {
        List<Projeto> resultado = new ArrayList<>();
        for (Projeto projeto : projetos) {
            if (projeto.getStatus().equalsIgnoreCase(status)) {
                resultado.add(projeto);
            }
        }
        return resultado;
    }

    public int contarPorCategoria(String categoria) {
        return buscarPorCategoria(categoria).size();
    }

    // -- REMOVER --

    public boolean removerPorId(int id) {
        Projeto projeto = buscarPorId(id);
        if (projeto != null) {
            projetos.remove(projeto);
            return true;
        }
        return false;
    }
}
