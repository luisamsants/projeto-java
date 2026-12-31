import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import model.Projeto;
import service.ProjetoService;

/**
 * Tela principal: visual do "Sisteminha" (menu lateral, tabela, dashboard)
 * ligada ao ProjetoService / ProjetoCSV (dados reais em dados/projetos.csv).
 *
 * Estrutura pensada para o WindowBuilder: initialize() só tem componentes simples;
 * o que depende do service e o desenho customizado é montado em conectar(),
 * que só roda ao executar o programa.
 */
public class TelaProjetos {

    // Paleta
    private static final Color ROXO = new Color(130, 2, 99);
    private static final Color ROSA = new Color(215, 170, 206);
    private static final Color VERDE = new Color(4, 167, 119);
    private static final Color VERDE_ESCURO = new Color(2, 108, 80);
    private static final Color CREME = new Color(248, 243, 233);
    private static final Color VERMELHO = new Color(190, 50, 70);

    // Opções dos formulários (as mesmas da tela original)
    private static final String[] CATEGORIAS = { "Web", "Software", "Mobile", "Outro" };
    private static final String[] STATUS = { "Planejado", "Em desenvolvimento", "Concluído" };

    private JFrame frame;
    private JPanel conteudo;
    private JPanel dashboard;
    private JTable tabelaProjetos;
    private DefaultTableModel modelo;

    private ProjetoService service;

    public TelaProjetos() {
        initialize();
    }

    // =====================================================================
    // Estrutura da janela (parte que o WindowBuilder lê)
    // =====================================================================

    private void initialize() {

        // ================= Janela =================
        frame = new JFrame();
        frame.setTitle("Sistema de Projetos");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 545);
        frame.setMinimumSize(new Dimension(600, 475));
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setLayout(new BorderLayout(0, 0));

        // ================= Nav =================
        JPanel panel_1 = new JPanel();
        panel_1.setBackground(ROXO);
        panel_1.setPreferredSize(new Dimension(0, 80));
        panel_1.setLayout(null);
        frame.getContentPane().add(panel_1, BorderLayout.NORTH);

        JLabel lblSistema = new JLabel("Sistema de");
        lblSistema.setForeground(Color.WHITE);
        lblSistema.setFont(new Font("Segoe Print", Font.ITALIC, 18));
        lblSistema.setBounds(10, 2, 220, 30);
        panel_1.add(lblSistema);

        JLabel lblProjetos = new JLabel("Projetos");
        lblProjetos.setForeground(Color.WHITE);
        lblProjetos.setFont(new Font("Segoe Print", Font.BOLD, 22));
        lblProjetos.setBounds(34, 28, 260, 46);
        panel_1.add(lblProjetos);

        // ================= Aside =================
        JPanel panel = new JPanel();
        panel.setBackground(ROSA);
        panel.setPreferredSize(new Dimension(100, 0));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        frame.getContentPane().add(panel, BorderLayout.WEST);

        JButton btnProjetos = new JButton("Projetos");
        estilizarMenu(btnProjetos);
        panel.add(btnProjetos);

        JButton btnDashboard = new JButton("Dashboard");
        estilizarMenu(btnDashboard);
        panel.add(btnDashboard);

        // ================= Main (CardLayout) =================
        conteudo = new JPanel();
        conteudo.setLayout(new CardLayout(0, 0));
        frame.getContentPane().add(conteudo, BorderLayout.CENTER);

        // ================= Tela Projetos =================
        JPanel projetos = new JPanel();
        projetos.setBackground(CREME);
        projetos.setLayout(new BorderLayout(0, 0));
        conteudo.add(projetos, "PROJETOS");

        JPanel topoProjetos = new JPanel();
        topoProjetos.setBackground(CREME);
        topoProjetos.setLayout(new BorderLayout(0, 0));
        projetos.add(topoProjetos, BorderLayout.NORTH);

        JLabel lblTituloProjetos = new JLabel("Projetos");
        lblTituloProjetos.setFont(new Font("Source Code Pro", Font.BOLD, 20));
        lblTituloProjetos.setForeground(Color.BLACK);
        lblTituloProjetos.setBorder(BorderFactory.createEmptyBorder(4, 20, 0, 0));
        topoProjetos.add(lblTituloProjetos, BorderLayout.WEST);

        JPanel acoesTopo = new JPanel();
        acoesTopo.setBackground(CREME);
        acoesTopo.setLayout(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        topoProjetos.add(acoesTopo, BorderLayout.EAST);

        JButton btnNovo = new JButton("Novo +");
        estilizarBotaoAcao(btnNovo, VERDE);
        acoesTopo.add(btnNovo);

        // Tabela de Projetos (as linhas vêm do service, em conectar())
        modelo = criarModelo();

        tabelaProjetos = new JTable(modelo);
        tabelaProjetos.setFont(new Font("Source Code Pro", Font.PLAIN, 11));
        tabelaProjetos.setRowHeight(25);

        JScrollPane scrollTabela = new JScrollPane(tabelaProjetos);
        scrollTabela.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        scrollTabela.setBackground(CREME);
        scrollTabela.getViewport().setBackground(CREME);
        projetos.add(scrollTabela, BorderLayout.CENTER);

        // Botões Alterar / Excluir (abaixo da tabela)
        JPanel baseProjetos = new JPanel();
        baseProjetos.setBackground(CREME);
        baseProjetos.setLayout(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        projetos.add(baseProjetos, BorderLayout.SOUTH);

        JButton btnAlterar = new JButton("Alterar");
        estilizarBotaoAcao(btnAlterar, ROXO);
        baseProjetos.add(btnAlterar);

        JButton btnExcluir = new JButton("Excluir");
        estilizarBotaoAcao(btnExcluir, VERMELHO);
        baseProjetos.add(btnExcluir);

        // ================= Tela Dashboard (conteúdo montado em conectar) =================
        dashboard = new JPanel();
        dashboard.setBackground(CREME);
        dashboard.setLayout(new BorderLayout(0, 0));
        conteudo.add(dashboard, "DASHBOARD");

        // ================= Ações =================
        btnProjetos.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ((CardLayout) conteudo.getLayout()).show(conteudo, "PROJETOS");
            }
        });

        btnDashboard.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ((CardLayout) conteudo.getLayout()).show(conteudo, "DASHBOARD");
                dashboard.repaint(); // gráficos releem a tabela
            }
        });

        btnNovo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                novoProjeto();
            }
        });

        btnExcluir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                excluirSelecionado();
            }
        });

        btnAlterar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                alterarSelecionado();
            }
        });
    }

    private DefaultTableModel criarModelo() {
        String[] colunas = { "ID", "Nome", "Categoria", "Descrição", "Status" };

        return new DefaultTableModel(new Object[][] {}, colunas) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // =====================================================================
    // Ligação com o service (só em tempo de execução)
    // =====================================================================

    private void conectar(ProjetoService service) {
        this.service = service;

        // Cabeçalho verde-claro da tabela
        tabelaProjetos.getTableHeader().setDefaultRenderer(new CabecalhoRenderer());

        montarDashboard();
        carregarTabela();
    }

    private void montarDashboard() {

        // Título do Dashboard
        JLabel lblDashboard = new JLabel("Dashboard");
        lblDashboard.setFont(new Font("Source Code Pro", Font.BOLD, 20));
        lblDashboard.setForeground(Color.BLACK);
        lblDashboard.setBorder(BorderFactory.createEmptyBorder(6, 20, 0, 0));
        dashboard.add(lblDashboard, BorderLayout.NORTH);

        // 1) Barras: projetos por status
        Grafico gBarras = new Grafico(Grafico.Tipo.BARRA, "Projetos por status",
            () -> contar(modelo, 4));

        // 2) Donut: projetos por categoria
        Grafico gDonut = new Grafico(Grafico.Tipo.DONUT, "Projetos por categoria",
            () -> contar(modelo, 2));

        // 3) Pizza: horas estimadas por projeto (dados de exemplo: o projeto ainda não guarda horas)
        Grafico gPizza = new Grafico(Grafico.Tipo.PIZZA, "Horas estimadas por projeto",
            () -> horasPorProjeto(modelo));

        JPanel grade = new JPanel(new GridBagLayout());
        grade.setBackground(CREME);
        grade.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        // Grande (esquerda, em cima) - sombra roxa
        GridBagConstraints gbcBarras = new GridBagConstraints();
        gbcBarras.fill = GridBagConstraints.BOTH;
        gbcBarras.insets = new Insets(6, 6, 6, 6);
        gbcBarras.gridx = 0;
        gbcBarras.gridy = 0;
        gbcBarras.weightx = 0.62;
        gbcBarras.weighty = 0.55;
        grade.add(new Cartao(gBarras, ROXO, 10, 10), gbcBarras);

        // Pequeno (direita, em cima) - sombra rosa
        GridBagConstraints gbcDonut = new GridBagConstraints();
        gbcDonut.fill = GridBagConstraints.BOTH;
        gbcDonut.insets = new Insets(6, 6, 6, 6);
        gbcDonut.gridx = 1;
        gbcDonut.gridy = 0;
        gbcDonut.weightx = 0.38;
        gbcDonut.weighty = 0.55;
        grade.add(new Cartao(gDonut, ROSA, 10, 10), gbcDonut);

        // Largo (embaixo) - sombra verde (para cima, como no rascunho)
        GridBagConstraints gbcPizza = new GridBagConstraints();
        gbcPizza.fill = GridBagConstraints.BOTH;
        gbcPizza.insets = new Insets(6, 6, 6, 6);
        gbcPizza.gridx = 0;
        gbcPizza.gridy = 1;
        gbcPizza.gridwidth = 2;
        gbcPizza.weightx = 1;
        gbcPizza.weighty = 0.45;
        grade.add(new Cartao(gPizza, VERDE, 10, -10), gbcPizza);

        dashboard.add(grade, BorderLayout.CENTER);
    }

    // Preenche a tabela com o que está no service (lido do CSV)
    private void carregarTabela() {
        modelo.setRowCount(0);
        for (Projeto projeto : service.listar()) {
            modelo.addRow(new Object[] {
                projeto.getId(),
                projeto.getNome(),
                projeto.getCategoria(),
                projeto.getDescricao(),
                projeto.getStatus()
            });
        }
        dashboard.repaint();
    }

    // =====================================================================
    // Ações da tela Projetos
    // =====================================================================

    // "Novo +": abre o formulário de cadastro (Id, Nome, Descrição, Categoria, Status)
    private void novoProjeto() {
        Projeto projeto = solicitarProjeto("Novo projeto", null);
        if (projeto == null) {
            return;
        }

        if (!service.adicionar(projeto)) {
            aviso("Não foi possível cadastrar (ID já existe ou nome em branco).");
            return;
        }

        try {
            service.salvar();
        } catch (Exception ex) {
            service.removerPorId(projeto.getId()); // mantém memória e arquivo iguais
            erroAoSalvar(ex);
            return;
        }

        carregarTabela();
        JOptionPane.showMessageDialog(frame, "Projeto cadastrado com sucesso!");
    }

    private void alterarSelecionado() {
        int linha = tabelaProjetos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(frame,
                "Selecione um projeto na tabela.", "Alterar",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Projeto atual = service.buscarPorId(idDaLinha(linha));
        if (atual == null) {
            aviso("Esse projeto não existe mais.");
            carregarTabela();
            return;
        }

        // cópia para desfazer caso o arquivo não possa ser gravado
        Projeto antigo = new Projeto(atual.getId(), atual.getNome(), atual.getDescricao(),
            atual.getCategoria(), atual.getStatus());

        Projeto atualizado = solicitarProjeto("Alterar projeto", atual);
        if (atualizado == null) {
            return;
        }

        service.alterarProjeto(atualizado);

        try {
            service.salvar();
        } catch (Exception ex) {
            service.alterarProjeto(antigo);
            erroAoSalvar(ex);
            return;
        }

        carregarTabela();
    }

    private void excluirSelecionado() {
        int linha = tabelaProjetos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(frame,
                "Selecione um projeto na tabela.", "Excluir",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = idDaLinha(linha);
        Projeto projeto = service.buscarPorId(id);
        if (projeto == null) {
            aviso("Esse projeto não existe mais.");
            carregarTabela();
            return;
        }

        int op = JOptionPane.showConfirmDialog(frame,
            "Deseja excluir o projeto \"" + projeto.getNome() + "\" (ID " + id + ")?", "Excluir",
            JOptionPane.YES_NO_OPTION);
        if (op != JOptionPane.YES_OPTION) {
            return;
        }

        service.removerPorId(id);

        try {
            service.salvar();
        } catch (Exception ex) {
            service.adicionar(projeto); // desfaz a exclusão em memória
            erroAoSalvar(ex);
            return;
        }

        carregarTabela();
    }

    /**
     * Formulário de cadastro/alteração.
     * base == null  -> novo projeto (botões Cadastrar / Limpar / Cancelar; ID editável)
     * base != null  -> alteração   (botões Salvar / Cancelar; ID fixo, pois é a chave do projeto)
     * Devolve o projeto preenchido, ou null se o usuário cancelar.
     */
    private Projeto solicitarProjeto(String titulo, Projeto base) {
        boolean novo = (base == null);

        JTextField fId = new JTextField(String.valueOf(novo ? service.proximoId() : base.getId()));
        fId.setEditable(novo);
        JTextField fNome = new JTextField(novo ? "" : texto(base.getNome()));
        JTextField fDescricao = new JTextField(novo ? "" : texto(base.getDescricao()));
        JComboBox<String> cCategoria = criarCombo(CATEGORIAS, novo ? null : base.getCategoria());
        JComboBox<String> cStatus = criarCombo(STATUS, novo ? null : base.getStatus());

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Id:"));
        form.add(fId);
        form.add(new JLabel("Nome:"));
        form.add(fNome);
        form.add(new JLabel("Descrição:"));
        form.add(fDescricao);
        form.add(new JLabel("Categoria:"));
        form.add(cCategoria);
        form.add(new JLabel("Status:"));
        form.add(cStatus);

        Object[] opcoes = novo
            ? new Object[] { "Cadastrar", "Limpar", "Cancelar" }
            : new Object[] { "Salvar", "Cancelar" };

        while (true) {
            int op = JOptionPane.showOptionDialog(frame, form, titulo,
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);

            if (op == 0) { // Cadastrar / Salvar
                int id;
                try {
                    id = Integer.parseInt(fId.getText().trim());
                } catch (NumberFormatException ex) {
                    aviso("Informe um ID numérico.");
                    continue;
                }
                if (novo && service.buscarPorId(id) != null) {
                    aviso("Já existe um projeto com o ID " + id + ".");
                    continue;
                }

                String nome = fNome.getText().trim();
                if (nome.isBlank()) {
                    aviso("Informe o nome.");
                    continue;
                }

                return new Projeto(id, nome, fDescricao.getText().trim(),
                    String.valueOf(cCategoria.getSelectedItem()),
                    String.valueOf(cStatus.getSelectedItem()));
            }

            if (novo && op == 1) { // Limpar
                fId.setText(String.valueOf(service.proximoId()));
                fNome.setText("");
                fDescricao.setText("");
                cCategoria.setSelectedIndex(0);
                cStatus.setSelectedIndex(0);
                continue;
            }

            return null; // Cancelar ou janela fechada
        }
    }

    // ---------- Auxiliares ----------

    private int idDaLinha(int linha) {
        return Integer.parseInt(String.valueOf(modelo.getValueAt(linha, 0)));
    }

    private static String texto(String s) {
        return s == null ? "" : s;
    }

    // Combo com as opções padrão; se o valor atual (vindo do CSV) não estiver na lista,
    // ele é acrescentado, para não ser trocado sem querer ao alterar o projeto.
    private static JComboBox<String> criarCombo(String[] opcoes, String selecionado) {
        JComboBox<String> combo = new JComboBox<>(opcoes);
        if (selecionado != null && !selecionado.isBlank()) {
            boolean existe = false;
            for (String o : opcoes) {
                if (o.equals(selecionado)) {
                    existe = true;
                    break;
                }
            }
            if (!existe) {
                combo.addItem(selecionado);
            }
            combo.setSelectedItem(selecionado);
        }
        return combo;
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(frame, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private void erroAoSalvar(Exception ex) {
        JOptionPane.showMessageDialog(frame,
            "Não foi possível salvar em:\n" + service.getCaminhoArquivo()
                + "\n\n" + ex.getMessage(),
            "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
    }

    private void estilizarMenu(JButton b) {
        b.setFont(new Font("Source Code Pro", Font.BOLD, 12));
        b.setForeground(VERDE_ESCURO);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
    }

    private void estilizarBotaoAcao(JButton b, Color cor) {
        b.setFont(new Font("Source Code Pro Black", Font.PLAIN, 14));
        b.setBackground(cor);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
    }

    // ---------- Dados dos gráficos (lidos da tabela) ----------

    private static Map<String, Integer> contar(DefaultTableModel m, int coluna) {
        Map<String, Integer> r = new LinkedHashMap<>();
        for (int i = 0; i < m.getRowCount(); i++) {
            String chave = String.valueOf(m.getValueAt(i, coluna));
            r.merge(chave, 1, Integer::sum);
        }
        return r;
    }

    // Exemplo: horas fictícias (varia de forma estável conforme o ID)
    private static Map<String, Integer> horasPorProjeto(DefaultTableModel m) {
        Map<String, Integer> r = new LinkedHashMap<>();
        for (int i = 0; i < m.getRowCount(); i++) {
            int id = Integer.parseInt(String.valueOf(m.getValueAt(i, 0)));
            String nome = String.valueOf(m.getValueAt(i, 1));
            r.put(nome, 40 + (id * 37) % 90);
        }
        return r;
    }

    // =====================================================================
    // Inicialização
    // =====================================================================

    // Abre a tela usando um service já carregado (usado também pela classe Main)
    public static void abrir(ProjetoService service) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                TelaProjetos tela = new TelaProjetos();
                tela.conectar(service);
                tela.frame.setVisible(true);
            }
        });
    }

    // Executa só a tela (sem a API)
    public static void main(String[] args) {
        ProjetoService service = new ProjetoService();
        try {
            service.carregar();
        } catch (Exception ex) {
            // Se abrisse mesmo assim, o primeiro cadastro sobrescreveria o CSV com a lista vazia.
            JOptionPane.showMessageDialog(null,
                "Não foi possível ler o arquivo:\n" + service.getCaminhoArquivo()
                    + "\n\n" + ex.getMessage(),
                "Erro ao carregar", JOptionPane.ERROR_MESSAGE);
            return;
        }
        abrir(service);
    }

    // =====================================================================
    // Classes internas
    // =====================================================================

    /** Cabeçalho de tabela verde-claro (o Look and Feel ignora setBackground no header). */
    private static class CabecalhoRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setOpaque(true);
            setBackground(new Color(220, 255, 245));
            setForeground(VERDE_ESCURO);
            setFont(new Font("Source Code Pro", Font.BOLD, 11));
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(200, 200, 200)));
            return this;
        }
    }

    /** Painel com borda preta e sombra colorida deslocada (estilo do rascunho). */
    private static class Cartao extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int PAD = 10;

        private final Color sombra;
        private final int dx;
        private final int dy;

        Cartao(JComponent filho, Color sombra, int dx, int dy) {
            super(new BorderLayout());
            this.sombra = sombra;
            this.dx = dx;
            this.dy = dy;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(
                (dy < 0 ? PAD : 0) + 4,
                (dx < 0 ? PAD : 0) + 4,
                (dy > 0 ? PAD : 0) + 4,
                (dx > 0 ? PAD : 0) + 4));
            add(filho, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            int cx = dx < 0 ? PAD : 0;
            int cy = dy < 0 ? PAD : 0;
            int cw = getWidth() - PAD;
            int ch = getHeight() - PAD;

            g2.setColor(sombra);
            g2.fillRect(cx + dx, cy + dy, cw, ch);

            g2.setColor(new Color(255, 251, 243));
            g2.fillRect(cx, cy, cw, ch);

            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(cx + 1, cy + 1, cw - 2, ch - 2);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Gráfico simples desenhado com Java2D (sem bibliotecas externas). */
    private static class Grafico extends JPanel {
        private static final long serialVersionUID = 1L;

        enum Tipo { BARRA, PIZZA, DONUT }

        private static final Color[] CORES = {
            ROXO, VERDE, ROSA, VERDE_ESCURO,
            new Color(240, 180, 60), new Color(90, 90, 160)
        };
        private static final Color FUNDO_CARTAO = new Color(255, 251, 243);
        private static final Color TEXTO = new Color(40, 40, 40);

        private final Tipo tipo;
        private final String titulo;
        private final transient Supplier<Map<String, Integer>> fonte;

        Grafico(Tipo tipo, String titulo, Supplier<Map<String, Integer>> fonte) {
            this.tipo = tipo;
            this.titulo = titulo;
            this.fonte = fonte;
            setOpaque(false);
            setPreferredSize(new Dimension(200, 120));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(TEXTO);
            g2.setFont(new Font("Source Code Pro", Font.BOLD, 12));
            g2.drawString(titulo, 8, 18);

            Map<String, Integer> dados = fonte.get();
            int total = 0;
            for (int v : dados.values()) {
                total += v;
            }

            if (total == 0) {
                g2.setFont(new Font("Source Code Pro", Font.PLAIN, 11));
                g2.drawString("Sem dados", 8, 40);
                g2.dispose();
                return;
            }

            switch (tipo) {
                case BARRA:
                    desenharBarras(g2, dados, w, h);
                    break;
                case PIZZA:
                    desenharSetores(g2, dados, total, w, h, false);
                    break;
                case DONUT:
                    desenharSetores(g2, dados, total, w, h, true);
                    break;
            }
            g2.dispose();
        }

        private void desenharBarras(Graphics2D g2, Map<String, Integer> dados, int w, int h) {
            int esq = 30;
            int dir = 12;
            int topo = 34;
            int base = 28;
            int areaW = w - esq - dir;
            int areaH = h - topo - base;
            if (areaW <= 0 || areaH <= 0) {
                return;
            }

            int max = 1;
            for (int v : dados.values()) {
                max = Math.max(max, v);
            }

            int n = dados.size();
            int slot = areaW / n;
            int largura = (int) (slot * 0.55);

            g2.setFont(new Font("Source Code Pro", Font.PLAIN, 10));
            FontMetrics fm = g2.getFontMetrics();

            // eixos
            g2.setColor(new Color(120, 120, 120));
            g2.drawLine(esq, topo + areaH, esq + areaW, topo + areaH);
            g2.drawLine(esq, topo, esq, topo + areaH);

            int i = 0;
            for (Map.Entry<String, Integer> e : dados.entrySet()) {
                int altura = (int) ((double) e.getValue() / max * (areaH - 14));
                int x = esq + i * slot + (slot - largura) / 2;
                int y = topo + areaH - altura;

                g2.setColor(CORES[i % CORES.length]);
                g2.fillRect(x, y, largura, altura);

                g2.setColor(TEXTO);
                String val = String.valueOf(e.getValue());
                g2.drawString(val, x + (largura - fm.stringWidth(val)) / 2, y - 4);

                String rot = abreviar(e.getKey(), fm, slot - 4);
                g2.drawString(rot, esq + i * slot + (slot - fm.stringWidth(rot)) / 2,
                    topo + areaH + 15);
                i++;
            }
        }

        private void desenharSetores(Graphics2D g2, Map<String, Integer> dados, int total,
                int w, int h, boolean donut) {
            int topo = 30;
            int d = Math.min(h - topo - 10, (int) (w * 0.55));
            if (d <= 10) {
                return;
            }
            int x = 14;
            int y = topo + (h - topo - 10 - d) / 2;

            double inicio = 90;
            int i = 0;
            for (Map.Entry<String, Integer> e : dados.entrySet()) {
                double ext = 360.0 * e.getValue() / total;
                g2.setColor(CORES[i % CORES.length]);
                g2.fill(new Arc2D.Double(x, y, d, d, inicio, -ext, Arc2D.PIE));
                inicio -= ext;
                i++;
            }

            // separadores entre as fatias
            g2.setColor(FUNDO_CARTAO);
            g2.setStroke(new BasicStroke(2f));
            inicio = 90;
            for (int v : dados.values()) {
                double rad = Math.toRadians(inicio);
                int cxp = x + d / 2;
                int cyp = y + d / 2;
                g2.drawLine(cxp, cyp,
                    cxp + (int) (Math.cos(rad) * d / 2),
                    cyp - (int) (Math.sin(rad) * d / 2));
                inicio -= 360.0 * v / total;
            }

            if (donut) {
                int furo = (int) (d * 0.55);
                g2.setColor(FUNDO_CARTAO);
                g2.fill(new Ellipse2D.Double(x + (d - furo) / 2.0, y + (d - furo) / 2.0, furo, furo));

                g2.setColor(TEXTO);
                g2.setFont(new Font("Source Code Pro", Font.BOLD, 14));
                FontMetrics fmTotal = g2.getFontMetrics();
                String t = String.valueOf(total);
                g2.drawString(t, x + (d - fmTotal.stringWidth(t)) / 2,
                    y + d / 2 + fmTotal.getAscent() / 2 - 2);
            }

            // legenda
            g2.setFont(new Font("Source Code Pro", Font.PLAIN, 11));
            FontMetrics fm = g2.getFontMetrics();
            int lx = x + d + 18;
            int ly = y + Math.max(0, (d - dados.size() * 20) / 2);
            i = 0;
            for (Map.Entry<String, Integer> e : dados.entrySet()) {
                g2.setColor(CORES[i % CORES.length]);
                g2.fillRect(lx, ly + i * 20, 12, 12);
                g2.setColor(TEXTO);
                int pct = Math.round(100f * e.getValue() / total);
                String txt = abreviar(e.getKey(), fm, Math.max(20, w - lx - 80))
                    + " (" + e.getValue() + " - " + pct + "%)";
                g2.drawString(txt, lx + 18, ly + i * 20 + 11);
                i++;
            }
        }

        private String abreviar(String s, FontMetrics fm, int larguraMax) {
            if (fm.stringWidth(s) <= larguraMax) {
                return s;
            }
            String r = s;
            while (r.length() > 1 && fm.stringWidth(r + "…") > larguraMax) {
                r = r.substring(0, r.length() - 1);
            }
            return r + "…";
        }
    }
}
