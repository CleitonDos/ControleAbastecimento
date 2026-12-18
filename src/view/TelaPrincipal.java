package view;

import com.toedter.calendar.JDateChooser;
import dao.AbastecimentoDAO;
import dao.PostoDAO;
import dao.VeiculoDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Abastecimento;
import model.Posto;
import model.Veiculo;

/**
 *
 * @author Cleiton Reis
 */

public class TelaPrincipal extends javax.swing.JFrame {

    // Paleta do layout
    private static final Color BG_MAIN = new Color(0x0B, 0x11, 0x20);
    private static final Color BG_SURFACE = new Color(0x11, 0x18, 0x27);
    private static final Color BG_CARD = new Color(0x1E, 0x29, 0x3B);
    private static final Color BG_INPUT = new Color(0x0F, 0x17, 0x2A);
    private static final Color BG_HEADER_TBL = new Color(0x16, 0x20, 0x32);
    private static final Color BORDER_COLOR = new Color(0x33, 0x41, 0x55);
    private static final Color TEXT_PRIMARY = new Color(0xF8, 0xFA, 0xFC);
    private static final Color TEXT_SECONDARY = new Color(0x94, 0xA3, 0xB8);
    private static final Color ACCENT = new Color(0x0E, 0xA5, 0xE9);
    private static final Color ACCENT_LIGHT = new Color(0x38, 0xBD, 0xF8);
    private static final Color SUCCESS = new Color(0x10, 0xB9, 0x81);
    private static final Color WARNING_CLR = new Color(0xFB, 0xBF, 0x24);
    private static final Color DIESEL_CLR = new Color(0x81, 0x8C, 0xF8);

    private static final Font FONT_BASE = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 11);

    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final PostoDAO postoDAO = new PostoDAO();
    private final AbastecimentoDAO abastecimentoDAO = new AbastecimentoDAO();

    // Aba Veículos
    private JTextField txtPlaca;
    private JTextField txtModelo;
    private JTextField txtAno;
    private DefaultTableModel modeloTabelaVeiculos;

    // Aba Postos
    private JComboBox<Veiculo> cmbVeiculoPosto;
    private JTextField txtNomePosto;
    private JTextField txtLocalPosto;
    private DefaultTableModel modeloTabelaPostos;

    // Aba Abastecimentos
    private JComboBox<Veiculo> cmbVeiculoAbast;
    private JComboBox<Posto> cmbPostoAbast;
    private JDateChooser dateChooserAbast;
    private JComboBox<String> cmbCombustivel;
    private JTextField txtPreco;
    private JTextField txtLitros;
    private JTextField txtDistancia;
    private JLabel lblMediaCalculada;

    // Aba Listagem
    private DefaultTableModel modeloTabelaRelatorio;

    public TelaPrincipal() {
        initComponents();
        setTitle("Controle de Abastecimento de Veículos");
        setSize(1160, 680);
        setMinimumSize(new Dimension(920, 560));
        setLocationRelativeTo(null);
        aplicarTemaBase();
        montarInterface();
        inicializarBancoECarregar();
    }

    private void aplicarTemaBase() {
        getContentPane().setBackground(BG_MAIN);
        UIManager.put("TabbedPane.background", BG_SURFACE);
        UIManager.put("TabbedPane.foreground", TEXT_SECONDARY);
        UIManager.put("TabbedPane.selected", BG_CARD);
        UIManager.put("TabbedPane.contentAreaColor", BG_MAIN);
        UIManager.put("TabbedPane.borderHightlightColor", BORDER_COLOR);
        UIManager.put("TabbedPane.darkShadow", BG_MAIN);
        UIManager.put("TabbedPane.focus", ACCENT);
    }

    private void montarInterface() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(BG_MAIN);

        raiz.add(criarHeader(), BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(FONT_BOLD);
        abas.setBackground(BG_SURFACE);
        abas.setForeground(TEXT_PRIMARY);
        abas.setBorder(new EmptyBorder(12, 16, 16, 16));

        abas.addTab("Veículos", criarAbaVeiculos());
        abas.addTab("Postos", criarAbaPostos());
        abas.addTab("Abastecimentos", criarAbaAbastecimentos());
        abas.addTab("Listagem", criarAbaListagem());

        raiz.add(abas, BorderLayout.CENTER);

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(raiz, BorderLayout.CENTER);
    }

    private JPanel criarHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);

        JLabel icone = new JLabel("⛽", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, ACCENT, getWidth(), getHeight(), new Color(0x63, 0x66, 0xF1)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        icone.setPreferredSize(new Dimension(36, 36));
        icone.setForeground(Color.WHITE);
        icone.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel titulo = new JLabel("Controle de Abastecimento de Veículos");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setForeground(TEXT_PRIMARY);

        brand.add(icone);
        brand.add(titulo);
        header.add(brand, BorderLayout.WEST);
        return header;
    }

    private JPanel criarCard() {
        JPanel card = new JPanel();
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(18, 18, 18, 18)
        ));
        return card;
    }

    private JLabel criarTituloCard(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private JLabel criarLabelCampo(String texto) {
        JLabel lbl = new JLabel(texto.toUpperCase());
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    private JTextField criarInput(String placeholder) {
        JTextField txt = new JTextField();
        txt.setBackground(BG_INPUT);
        txt.setForeground(TEXT_PRIMARY);
        txt.setCaretColor(ACCENT_LIGHT);
        txt.setFont(FONT_BASE);
        txt.setPreferredSize(new Dimension(0, 38));
        txt.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        txt.setToolTipText(placeholder);
        return txt;
    }

    private <T> JComboBox<T> criarCombo() {
        JComboBox<T> cmb = new JComboBox<>();
        cmb.setBackground(BG_INPUT);
        cmb.setForeground(TEXT_PRIMARY);
        cmb.setFont(FONT_BASE);
        cmb.setPreferredSize(new Dimension(0, 38));
        cmb.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        return cmb;
    }

    private JButton criarBotao(String texto, Color fundo, Color textoCor) {
    JButton btn = new JButton(texto);
    boolean transparente = fundo == null || fundo.getAlpha() == 0;
    btn.setContentAreaFilled(!transparente);
    btn.setBackground(transparente ? BG_CARD : fundo);
    btn.setForeground(textoCor);
    btn.setFont(FONT_BOLD);
    btn.setFocusPainted(false);
    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    btn.setPreferredSize(new Dimension(180, 40));
    btn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(transparente ? BORDER_COLOR : fundo, 1, true),
            new EmptyBorder(8, 16, 8, 16)
    ));
    return btn;
}

    private JTable criarTabela(DefaultTableModel modelo, boolean destacarRelatorio) {
        JTable tabela = new JTable(modelo);
        tabela.setBackground(BG_CARD);
        tabela.setForeground(TEXT_PRIMARY);
        tabela.setFont(FONT_BASE);
        tabela.setRowHeight(32);
        tabela.setGridColor(BORDER_COLOR);
        tabela.setSelectionBackground(new Color(0x0E, 0xA5, 0xE9, 60));
        tabela.setSelectionForeground(TEXT_PRIMARY);
        tabela.setShowVerticalLines(false);

        tabela.getTableHeader().setBackground(BG_HEADER_TBL);
        tabela.getTableHeader().setForeground(TEXT_SECONDARY);
        tabela.getTableHeader().setFont(FONT_LABEL);
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tabela.getTableHeader().setBorder(new LineBorder(BORDER_COLOR, 1));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_CARD : new Color(0x18, 0x22, 0x34));
                    c.setForeground(TEXT_PRIMARY);
                }
                setHorizontalAlignment(SwingConstants.LEFT);

                if (destacarRelatorio) {
                    if (column >= 6) {
                        setHorizontalAlignment(SwingConstants.RIGHT);
                    }
                    if (column == 5 && value != null) {
                        String comb = value.toString();
                        if ("Gasolina".equalsIgnoreCase(comb)) c.setForeground(WARNING_CLR);
                        else if ("Etanol".equalsIgnoreCase(comb)) c.setForeground(SUCCESS);
                        else if ("Diesel".equalsIgnoreCase(comb)) c.setForeground(DIESEL_CLR);
                        else c.setForeground(ACCENT_LIGHT);
                    }
                    if (column == 9) {
                        c.setForeground(SUCCESS);
                        c.setFont(FONT_BOLD);
                    }
                }
                return c;
            }
        };

        for (int i = 0; i < tabela.getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        return tabela;
    }

    private JScrollPane envolverTabela(JTable tabela) {
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        return scroll;
    }

    private JPanel criarAbaVeiculos() {
        JPanel painel = new JPanel(new BorderLayout(0, 16));
        painel.setBackground(BG_MAIN);
        painel.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel card = criarCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(criarTituloCard("Cadastrar Novo Veículo"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 4, 12, 6));
        form.setOpaque(false);
        txtPlaca = criarInput("Ex: ABC-1D23");
        txtModelo = criarInput("Ex: Corolla XEi");
        txtAno = criarInput("Ex: 2023");
        JButton btnSalvar = criarBotao("Salvar Veículo", ACCENT, Color.WHITE);
        btnSalvar.addActionListener(e -> salvarVeiculo());

        form.add(criarLabelCampo("Placa"));
        form.add(criarLabelCampo("Modelo"));
        form.add(criarLabelCampo("Ano"));
        form.add(new JLabel(""));
        form.add(txtPlaca);
        form.add(txtModelo);
        form.add(txtAno);
        form.add(btnSalvar);

        card.add(form, BorderLayout.CENTER);

        modeloTabelaVeiculos = new DefaultTableModel(new Object[]{"Placa", "Modelo", "Ano"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabela = criarTabela(modeloTabelaVeiculos, false);

        painel.add(card, BorderLayout.NORTH);
        painel.add(envolverTabela(tabela), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarAbaPostos() {
        JPanel painel = new JPanel(new BorderLayout(0, 16));
        painel.setBackground(BG_MAIN);
        painel.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel card = criarCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(criarTituloCard("Cadastrar Posto"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 4, 12, 6));
        form.setOpaque(false);
        cmbVeiculoPosto = criarCombo();
        txtNomePosto = criarInput("Ex: Posto Shell Centro");
        txtLocalPosto = criarInput("Ex: Av. Brasil, 1200");
        JButton btnSalvar = criarBotao("Salvar Posto", ACCENT, Color.WHITE);
        btnSalvar.addActionListener(e -> salvarPosto());

        form.add(criarLabelCampo("Veículo (opcional)"));
        form.add(criarLabelCampo("Nome do Posto"));
        form.add(criarLabelCampo("Localização"));
        form.add(new JLabel(""));
        form.add(cmbVeiculoPosto);
        form.add(txtNomePosto);
        form.add(txtLocalPosto);
        form.add(btnSalvar);

        card.add(form, BorderLayout.CENTER);

        modeloTabelaPostos = new DefaultTableModel(new Object[]{"ID", "Placa", "Nome", "Localização"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabela = criarTabela(modeloTabelaPostos, false);

        painel.add(card, BorderLayout.NORTH);
        painel.add(envolverTabela(tabela), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarAbaAbastecimentos() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(BG_MAIN);
        painel.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 16);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Coluna esquerda: formulário
        JPanel cardForm = criarCard();
        cardForm.setLayout(new GridLayout(8, 2, 12, 10));

        cmbVeiculoAbast = criarCombo();
        cmbPostoAbast = criarCombo();
        dateChooserAbast = new JDateChooser();
        dateChooserAbast.setDateFormatString("dd/MM/yyyy");
        dateChooserAbast.setBackground(BG_INPUT);
        dateChooserAbast.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        cmbCombustivel = criarCombo();
        cmbCombustivel.setModel(new DefaultComboBoxModel<>(new String[]{"Gasolina", "Etanol", "Diesel", "GNV"}));
        txtPreco = criarInput("0,00");
        txtLitros = criarInput("0,00");
        txtDistancia = criarInput("Ex: 420.5");

        cardForm.add(criarLabelCampo("Veículo"));
        cardForm.add(criarLabelCampo("Posto"));
        cardForm.add(cmbVeiculoAbast);
        cardForm.add(cmbPostoAbast);
        cardForm.add(criarLabelCampo("Data do Abastecimento"));
        cardForm.add(criarLabelCampo("Tipo de Combustível"));
        cardForm.add(dateChooserAbast);
        cardForm.add(cmbCombustivel);
        cardForm.add(criarLabelCampo("Preço Pago (R$)"));
        cardForm.add(criarLabelCampo("Quantidade de Litros (L)"));
        cardForm.add(txtPreco);
        cardForm.add(txtLitros);
        cardForm.add(criarLabelCampo("Distância Percorrida (km)"));
        cardForm.add(new JLabel(""));
        cardForm.add(txtDistancia);
        cardForm.add(new JLabel(""));

        gbc.gridx = 0;
        gbc.weightx = 0.64;
        grid.add(cardForm, gbc);

        // Coluna direita: card de média + ações
        JPanel cardMedia = criarCard();
        cardMedia.setLayout(new BorderLayout(0, 16));

        JPanel topoMedia = new JPanel(new BorderLayout(0, 6));
        topoMedia.setOpaque(false);
        topoMedia.add(criarTituloCard("Resumo do Cálculo"), BorderLayout.NORTH);
        JLabel desc = new JLabel("<html>Informe a distância e os litros para calcular o consumo médio.</html>");
        desc.setForeground(TEXT_SECONDARY);
        desc.setFont(FONT_BASE);
        topoMedia.add(desc, BorderLayout.CENTER);

        JPanel boxMedia = new JPanel(new BorderLayout());
        boxMedia.setBackground(new Color(0x0E, 0xA5, 0xE9, 22));
        boxMedia.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_LIGHT, 1, true),
                new EmptyBorder(20, 12, 20, 12)
        ));

        JLabel lblMediaTitulo = criarLabelCampo("Média por Litro");
        lblMediaTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblMediaCalculada = new JLabel("0.00 km/L", SwingConstants.CENTER);
        lblMediaCalculada.setFont(new Font("SansSerif", Font.BOLD, 30));
        lblMediaCalculada.setForeground(ACCENT_LIGHT);

        boxMedia.add(lblMediaTitulo, BorderLayout.NORTH);
        boxMedia.add(lblMediaCalculada, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new GridLayout(2, 1, 0, 10));
        acoes.setOpaque(false);
        JButton btnCalcular = criarBotao("Calcular Média", BG_CARD, TEXT_PRIMARY);
        JButton btnSalvar = criarBotao("Salvar Abastecimento", SUCCESS, Color.WHITE);
        btnCalcular.addActionListener(e -> atualizarPreviewMedia());
        btnSalvar.addActionListener(e -> salvarAbastecimento());
        acoes.add(btnCalcular);
        acoes.add(btnSalvar);

        cardMedia.add(topoMedia, BorderLayout.NORTH);
        cardMedia.add(boxMedia, BorderLayout.CENTER);
        cardMedia.add(acoes, BorderLayout.SOUTH);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.weightx = 0.36;
        grid.add(cardMedia, gbc);

        painel.add(grid, BorderLayout.NORTH);
        return painel;
    }

    private JPanel criarAbaListagem() {
        JPanel painel = new JPanel(new BorderLayout(0, 14));
        painel.setBackground(BG_MAIN);
        painel.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        JLabel h2 = new JLabel("Histórico Completo de Abastecimentos");
        h2.setFont(new Font("SansSerif", Font.BOLD, 16));
        h2.setForeground(TEXT_PRIMARY);
        JLabel sub = new JLabel("Visualize todos os registros consolidados");
        sub.setFont(FONT_BASE);
        sub.setForeground(TEXT_SECONDARY);
        textos.add(h2);
        textos.add(sub);

        JButton btnAtualizar = criarBotao("↻ Atualizar Listagem", ACCENT, Color.WHITE);
        btnAtualizar.addActionListener(e -> carregarRelatorio());

        topo.add(textos, BorderLayout.WEST);
        topo.add(btnAtualizar, BorderLayout.EAST);

        modeloTabelaRelatorio = new DefaultTableModel(
                new Object[]{
                    "Placa", "Modelo", "Ano", "Posto", "Data",
                    "Combustível", "Preço", "Litros", "Distância", "Média/L"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabela = criarTabela(modeloTabelaRelatorio, true);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(envolverTabela(tabela), BorderLayout.CENTER);
        return painel;
    }

    private void inicializarBancoECarregar() {
        try {
            veiculoDAO.inicializarTabelas();
            carregarVeiculos();
            carregarPostos();
            carregarRelatorio();
        } catch (SQLException ex) {
            mostrarErro("Erro ao inicializar banco SQLite: " + ex.getMessage());
        }
    }

    private void salvarVeiculo() {
        try {
            String placa = txtPlaca.getText().trim();
            String modelo = txtModelo.getText().trim();
            int ano = Integer.parseInt(txtAno.getText().trim());

            if (placa.isEmpty() || modelo.isEmpty()) {
                mostrarErro("Preencha placa e modelo.");
                return;
            }

            veiculoDAO.inserir(new Veiculo(placa, modelo, ano));
            txtPlaca.setText("");
            txtModelo.setText("");
            txtAno.setText("");
            carregarVeiculos();
            JOptionPane.showMessageDialog(this, "Veículo salvo com sucesso.");
        } catch (NumberFormatException ex) {
            mostrarErro("Ano inválido.");
        } catch (SQLException ex) {
            mostrarErro("Erro ao salvar veículo: " + ex.getMessage());
        }
    }

    private void salvarPosto() {
        try {
            String nome = txtNomePosto.getText().trim();
            if (nome.isEmpty()) {
                mostrarErro("Informe o nome do posto.");
                return;
            }

            Posto p = new Posto();
            p.setNome(nome);
            p.setLocalizacao(txtLocalPosto.getText().trim());

            Veiculo selecionado = (Veiculo) cmbVeiculoPosto.getSelectedItem();
            if (selecionado != null) {
                p.setVeiculoPlacaDoCarro(selecionado.getPlacaDoCarro());
            }

            postoDAO.inserir(p);
            txtNomePosto.setText("");
            txtLocalPosto.setText("");
            carregarPostos();
            JOptionPane.showMessageDialog(this, "Posto salvo com sucesso.");
        } catch (SQLException ex) {
            mostrarErro("Erro ao salvar posto: " + ex.getMessage());
        }
    }

    private void atualizarPreviewMedia() {
        try {
            double litros = Double.parseDouble(txtLitros.getText().replace(",", ".").trim());
            double distancia = Double.parseDouble(txtDistancia.getText().replace(",", ".").trim());
            double media = abastecimentoDAO.calcularMedia(distancia, litros);
            lblMediaCalculada.setText(String.format("%.2f km/L", media));
        } catch (NumberFormatException ex) {
            mostrarErro("Informe números válidos para litros e distância.");
        }
    }

    private void salvarAbastecimento() {
        try {
            Veiculo veiculo = (Veiculo) cmbVeiculoAbast.getSelectedItem();
            if (veiculo == null) {
                mostrarErro("Cadastre e selecione um veículo primeiro.");
                return;
            }

            Date data = dateChooserAbast.getDate();
            if (data == null) {
                mostrarErro("Selecione a data do abastecimento.");
                return;
            }

            double preco = Double.parseDouble(txtPreco.getText().replace(",", ".").trim());
            double litros = Double.parseDouble(txtLitros.getText().replace(",", ".").trim());
            double distancia = Double.parseDouble(txtDistancia.getText().replace(",", ".").trim());

            if (litros <= 0) {
                mostrarErro("A quantidade de litros deve ser maior que zero.");
                return;
            }

            Posto posto = (Posto) cmbPostoAbast.getSelectedItem();

            Abastecimento ab = new Abastecimento();
            ab.setVeiculoPlacaDoCarro(veiculo.getPlacaDoCarro());
            ab.setPostoId(posto != null ? posto.getId() : null);
            ab.setDataDeAbastecimento(data);
            ab.setTipoCombustivel((String) cmbCombustivel.getSelectedItem());
            ab.setPrecoPago(preco);
            ab.setQuantidadeDeLitros(litros);
            ab.setDistanciaPercorrida(distancia);

            abastecimentoDAO.inserir(ab);
            lblMediaCalculada.setText(String.format("%.2f km/L", ab.getMediaPorLitro()));
            txtPreco.setText("");
            txtLitros.setText("");
            txtDistancia.setText("");
            dateChooserAbast.setDate(null);

            carregarRelatorio();
            JOptionPane.showMessageDialog(this, "Abastecimento salvo com sucesso.");
        } catch (NumberFormatException ex) {
            mostrarErro("Verifique preço, litros e distância.");
        } catch (SQLException ex) {
            mostrarErro("Erro ao salvar abastecimento: " + ex.getMessage());
        }
    }

    private void carregarVeiculos() throws SQLException {
        List<Veiculo> lista = veiculoDAO.listarTodos();
        modeloTabelaVeiculos.setRowCount(0);

        DefaultComboBoxModel<Veiculo> modelPosto = new DefaultComboBoxModel<>();
        DefaultComboBoxModel<Veiculo> modelAbast = new DefaultComboBoxModel<>();

        for (Veiculo v : lista) {
            modeloTabelaVeiculos.addRow(new Object[]{
                v.getPlacaDoCarro(), v.getModeloDoCarro(), v.getAnoDoCarro()
            });
            modelPosto.addElement(v);
            modelAbast.addElement(v);
        }

        cmbVeiculoPosto.setModel(modelPosto);
        cmbVeiculoAbast.setModel(modelAbast);

        boolean temVeiculos = !lista.isEmpty();
        cmbVeiculoPosto.setEnabled(temVeiculos);
        cmbVeiculoAbast.setEnabled(temVeiculos);
    }

    private void carregarPostos() throws SQLException {
        List<Posto> lista = postoDAO.listarTodos();
        modeloTabelaPostos.setRowCount(0);

        DefaultComboBoxModel<Posto> modelPosto = new DefaultComboBoxModel<>();
        for (Posto p : lista) {
            modeloTabelaPostos.addRow(new Object[]{
                p.getId(), p.getVeiculoPlacaDoCarro(), p.getNome(), p.getLocalizacao()
            });
            modelPosto.addElement(p);
        }

        cmbPostoAbast.setModel(modelPosto);
        cmbPostoAbast.setEnabled(!lista.isEmpty());
    }

    private void carregarRelatorio() {
        try {
            List<Object[]> linhas = abastecimentoDAO.listarRelatorio();
            modeloTabelaRelatorio.setRowCount(0);
            for (Object[] linha : linhas) {
                modeloTabelaRelatorio.addRow(linha);
            }
        } catch (SQLException ex) {
            mostrarErro("Erro ao carregar listagem: " + ex.getMessage());
        }
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

   
    
    
    
    
    
    
    
    
    
    
    
    
//=======================================================================
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(TelaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TelaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TelaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TelaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TelaPrincipal().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
