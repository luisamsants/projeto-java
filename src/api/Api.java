package api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.javalin.Javalin;
import io.javalin.http.Context;
import model.Projeto;
import service.ProjetoService;

public class Api {

    private static final int PORTA = 7070;

    /** Executa só a API, sem a tela. */
    public static void main(String[] args) throws Exception {
        ProjetoService service = new ProjetoService();
        service.carregar();
        iniciar(service, true);
    }

    /** relerCsv = true relê o arquivo antes de cada requisição. */
    public static void iniciar(ProjetoService service, boolean relerCsv) {
        Javalin.create(config -> {
            // Libera o acesso do site. Só para desenvolvimento.
            config.bundledPlugins.enableCors(cors -> cors.addRule(regra -> regra.anyHost()));

            config.routes.get("/", ctx -> ctx.result("API Sistema de Projetos"));

            config.routes.get("/api/projetos", ctx -> {
                synchronized (service) {
                    if (relerCsv) service.carregar();
                    List<Map<String, Object>> lista = new ArrayList<>();
                    for (Projeto p : service.listar()) {
                        lista.add(paraJson(p));
                    }
                    ctx.json(lista);
                }
            });

            config.routes.get("/api/projetos/{id}", ctx -> {
                synchronized (service) {
                    if (relerCsv) service.carregar();
                    Projeto p = buscar(service, ctx);
                    if (p != null) ctx.json(paraJson(p));
                }
            });

            config.routes.post("/api/projetos", ctx -> {
                synchronized (service) {
                    if (relerCsv) service.carregar();
                    Projeto novo = lerCorpo(ctx, service.proximoId());
                    if (novo == null) return;

                    if (!service.adicionar(novo)) {
                        erro(ctx, 400, "Não foi possível cadastrar o projeto.");
                        return;
                    }
                    try {
                        service.salvar();
                    } catch (Exception e) {
                        service.removerPorId(novo.getId()); // desfaz
                        erro(ctx, 500, "Não foi possível salvar o arquivo.");
                        return;
                    }
                    ctx.status(201).json(paraJson(novo));
                }
            });

            config.routes.put("/api/projetos/{id}", ctx -> {
                synchronized (service) {
                    if (relerCsv) service.carregar();
                    Projeto atual = buscar(service, ctx);
                    if (atual == null) return;

                    // cópia para desfazer se a gravação falhar
                    Projeto antigo = new Projeto(atual.getId(), atual.getNome(),
                            atual.getDescricao(), atual.getCategoria(), atual.getStatus());
                    Projeto novo = lerCorpo(ctx, antigo.getId());
                    if (novo == null) return;

                    service.alterarProjeto(novo);
                    try {
                        service.salvar();
                    } catch (Exception e) {
                        service.alterarProjeto(antigo);
                        erro(ctx, 500, "Não foi possível salvar o arquivo.");
                        return;
                    }
                    ctx.json(paraJson(novo));
                }
            });

            config.routes.delete("/api/projetos/{id}", ctx -> {
                synchronized (service) {
                    if (relerCsv) service.carregar();
                    Projeto p = buscar(service, ctx);
                    if (p == null) return;

                    service.removerPorId(p.getId());
                    try {
                        service.salvar();
                    } catch (Exception e) {
                        service.adicionar(p); // desfaz
                        erro(ctx, 500, "Não foi possível salvar o arquivo.");
                        return;
                    }
                    ctx.status(204);
                }
            });
        }).start(PORTA);
    }

    /** Busca pelo {id} do endereço; se falhar, já responde o erro e devolve null. */
    private static Projeto buscar(ProjetoService service, Context ctx) {
        int id;
        try {
            id = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            erro(ctx, 400, "O ID deve ser um número inteiro.");
            return null;
        }
        Projeto p = service.buscarPorId(id);
        if (p == null) erro(ctx, 404, "Projeto não encontrado.");
        return p;
    }

    /** Lê o JSON recebido. O ID é definido pelo servidor, não pelo corpo. */
    private static Projeto lerCorpo(Context ctx, int id) {
        Map<?, ?> corpo;
        try {
            corpo = ctx.bodyAsClass(Map.class);
        } catch (Exception e) {
            corpo = null;
        }
        if (corpo == null) {
            erro(ctx, 400, "Envie um JSON válido.");
            return null;
        }
        String nome = texto(corpo.get("nome"));
        if (nome.isEmpty()) {
            erro(ctx, 400, "Informe o nome.");
            return null;
        }
        return new Projeto(id, nome, texto(corpo.get("descricao")),
                texto(corpo.get("categoria")), texto(corpo.get("status")));
    }

    private static String texto(Object valor) {
        return valor == null ? "" : String.valueOf(valor).strip();
    }

    private static void erro(Context ctx, int status, String mensagem) {
        ctx.status(status).json(Map.of("erros", List.of(mensagem)));
    }

    private static Map<String, Object> paraJson(Projeto p) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("id", p.getId());
        json.put("nome", p.getNome());
        json.put("descricao", p.getDescricao());
        json.put("categoria", p.getCategoria());
        json.put("status", p.getStatus());
        
        json.put("horasEstimadas", 40 + (p.getId() * 37) % 90);
        return json;
    }
}
