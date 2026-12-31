import api.Api;
import service.ProjetoService;

public class Main {

    public static void main(String[] args) {
        ProjetoService service = new ProjetoService();

        try {
            service.carregar();
        } catch (Exception e) {
            System.err.println("Não foi possível ler " + service.getCaminhoArquivo()
                + ": " + e.getMessage());
            return;
        }

        // false = não relê o CSV a cada requisição, usa a lista em memória compartilhada com a tela
        Api.iniciar(service, false);
        TelaProjetos.abrir(service);
    }
}
