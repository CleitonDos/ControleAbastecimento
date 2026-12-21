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
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Abastecimento;
import model.Posto;
import model.Veiculo;

/**
 * Janela principal criada 100% em código (sem JFrame Form / .form).
 * Compatível com Java 8 e tema escuro fiel ao protótipo.
 *
 * @author Cleiton Reis
 */
public class TelaPrincipal extends JFrame {

    // Paleta Dark Mode
    private static final Color BG_MAIN = new Color(0x0B, 0x11, 0x20);
    private static final Color BG_SURFACE = new Color(0x11, 0x18, 0x27);
    private static final Color BG_CARD = new Color(0x1E, 0x29, 0x3B);
    private static final Color BG_INPUT = new Color(0x0F, 0x17, 0x2A);
    private static final Color BG_HEADER_TBL = new Color(0x16, 0x20, 0x32);
    private static final Color BG_ROW_ALT = new Color(0x1A, 0x24, 0x36);
    private static final Color BORDER_COLOR = new Color(0x33, 0x41, 0x55);
    private static final Color TEXT_PRIMARY = new Color(0xF8, 0xFA, 0xFC);
    private static final Color TEXT_SECONDARY = new Color(0x94, 0xA3, 0xB8);
    private static final Color TEXT_PLACEHOLDER = new Color(0x64, 0x74, 0x8B);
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
        setTitle("Controle de Abastecimento de Veículos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 690);
        setMinimumSize(new Dimension(960, 580));
        setLocationRelativeTo(null);

        montarInterface();
        inicializarBancoECarregar();
    }

    private void montarInterface() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(BG_MAIN);
        raiz.add(criarHeader(), BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane(JTabbedPane.TOP);
        abas.setFont(FONT_BOLD);
        abas.setBackground(BG_SURFACE);
        abas.setForeground(TEXT_SECONDARY);
        abas.setFocusable(false);
        abas.setBorder(new EmptyBorder(0, 0, 0, 0));
        abas.setUI(new DarkTabbedPaneUI());

        abas.addTab("Veículos", envolverAba(criarAbaVeiculos()));
        abas.addTab("Postos", envolverAba(criarAbaPostos()));
        abas.addTab("Abastecimentos", envolverAba(criarAbaAbastecimentos()));
        abas.addTab("Listagem", envolverAba(criarAbaListagem()));

        raiz.add(abas, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private JPanel envolverAba(JPanel conteudo) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_MAIN);
        wrapper.setBorder(new EmptyBorder(22, 48, 24, 48));
        wrapper.add(conteudo, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel criarHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_SURFACE);
        header.setBorder(new EmptyBorder(14, 48, 10, 48));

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
        icone.setPreferredSize(new Dimension(34, 34));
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
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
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
        PlaceholderTextField txt = new PlaceholderTextField(placeholder);
        txt.setBackground(BG_INPUT);
        txt.setForeground(TEXT_PRIMARY);
        txt.setCaretColor(ACCENT_LIGHT);
        txt.setFont(FONT_BASE);
        txt.setPreferredSize(new Dimension(0, 38));
        txt.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_COLOR, 10),
                new EmptyBorder(6, 12, 6, 12)
        ));
        return txt;
    }

    private <T> JComboBox<T> criarCombo() {
        JComboBox<T> cmb = new JComboBox<T>();
        cmb.setBackground(BG_INPUT);
        cmb.setForeground(TEXT_PRIMARY);
        cmb.setFont(FONT_BASE);
        cmb.setPreferredSize(new Dimension(0, 38));
        cmb.setBorder(new RoundedBorder(BORDER_COLOR, 10));
        cmb.setUI(new DarkComboBoxUI());
        cmb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                lbl.setOpaque(true);
                lbl.setBackground(isSelected ? ACCENT : BG_INPUT);
                lbl.setForeground(isSelected ? Color.WHITE : (value == null ? TEXT_PLACEHOLDER : TEXT_PRIMARY));
                lbl.setFont(FONT_BASE);
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                return lbl;
            }
        });
        return cmb;
    }

    private void estilizarDateChooser(final JDateChooser chooser) {
        chooser.setBackground(BG_INPUT);
        chooser.setForeground(TEXT_PRIMARY);
        chooser.setOpaque(true);
        chooser.setBorder(new RoundedBorder(BORDER_COLOR, 10));

        Component comp = chooser.getDateEditor().getUiComponent();
        if (comp instanceof JTextField) {
            final JTextField txtData = (JTextField) comp;
            txtData.setBackground(BG_INPUT);
            txtData.setForeground(TEXT_PRIMARY);
            txtData.setCaretColor(ACCENT_LIGHT);
            txtData.setFont(FONT_BASE);
            txtData.setOpaque(true);
            txtData.setBorder(new EmptyBorder(6, 12, 6, 6));
            txtData.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    txtData.setBackground(BG_INPUT);
                    txtData.setForeground(TEXT_PRIMARY);
                }

                @Override
                public void focusLost(FocusEvent e) {
                    txtData.setBackground(BG_INPUT);
                    txtData.setForeground(TEXT_PRIMARY);
                }
            });
        }

        JButton btnCalendario = chooser.getCalendarButton();
        if (btnCalendario != null) {
            btnCalendario.setBackground(BG_HEADER_TBL);
            btnCalendario.setForeground(TEXT_SECONDARY);
            btnCalendario.setBorder(new EmptyBorder(0, 8, 0, 8));
            btnCalendario.setFocusPainted(false);
            btnCalendario.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    private JButton criarBotao(String texto, Color fundo, Color textoCor, boolean outline) {
        final Color corFundo = fundo;
        final boolean isOutline = outline;
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isOutline) {
                    g2.setColor(getModel().isRollover() ? new Color(0x28, 0x35, 0x48) : BG_CARD);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(BORDER_COLOR);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                } else {
                    g2.setColor(getModel().isRollover() ? corFundo.darker() : corFundo);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setForeground(textoCor);
        btn.setFont(FONT_BOLD);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(190, 40));
        return btn;
    }

    private JTable criarTabela(DefaultTableModel modelo, boolean destacarRelatorio) {
        JTable tabela = new JTable(modelo);
        tabela.setBackground(BG_CARD);
        tabela.setForeground(TEXT_PRIMARY);
        tabela.setFont(FONT_BASE);
        tabela.setRowHeight(36);
        tabela.setGridColor(BORDER_COLOR);
        tabela.setSelectionBackground(new Color(0x0E, 0xA5, 0xE9, 70));
        tabela.setSelectionForeground(TEXT_PRIMARY);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setFillsViewportHeight(true);

        JTableHeader header = tabela.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(BG_HEADER_TBL);
                lbl.setForeground(TEXT_SECONDARY);
                lbl.setFont(FONT_LABEL);
                lbl.setText(value != null ? value.toString().toUpperCase() : "");
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(destacarRelatorio && column >= 6
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                        new EmptyBorder(0, 14, 0, 14)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? BG_CARD : BG_ROW_ALT);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                lbl.setFont(column == 0 ? FONT_BOLD : FONT_BASE);
                lbl.setHorizontalAlignment(destacarRelatorio && column >= 6
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);
                lbl.setBorder(new EmptyBorder(0, 14, 0, 14));

                if (destacarRelatorio) {
                    if (column == 5 && value != null) {
                        String comb = value.toString();
                        if ("Gasolina".equalsIgnoreCase(comb)) lbl.setForeground(WARNING_CLR);
                        else if ("Etanol".equalsIgnoreCase(comb)) lbl.setForeground(SUCCESS);
                        else if ("Diesel".equalsIgnoreCase(comb)) lbl.setForeground(DIESEL_CLR);
                        else lbl.setForeground(ACCENT_LIGHT);
                        lbl.setFont(FONT_BOLD);
                    }
                    if (column == 9) {
                        lbl.setForeground(SUCCESS);
                        lbl.setFont(FONT_BOLD);
                    }
                }
                return lbl;
            }
        };

        for (int i = 0; i < tabela.getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        return tabela;
    }

    private JScrollPane envolverTabela(JTable tabela) {
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBackground(BG_CARD);
        scroll.setBorder(new RoundedBorder(BORDER_COLOR, 12));
        return scroll;
    }

    private JPanel criarAbaVeiculos() {
        JPanel painel = new JPanel(new BorderLayout(0, 18));
        painel.setBackground(BG_MAIN);

        JPanel card = criarCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(criarTituloCard("Cadastrar Novo Veículo"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 4, 14, 6));
        form.setOpaque(false);
        txtPlaca = criarInput("Ex: ABC-1D23");
        txtModelo = criarInput("Ex: Corolla XEi");
        txtAno = criarInput("Ex: 2023");
        JButton btnSalvar = criarBotao("Salvar Veículo", ACCENT, Color.WHITE, false);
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
        JPanel painel = new JPanel(new BorderLayout(0, 18));
        painel.setBackground(BG_MAIN);

        JPanel card = criarCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(criarTituloCard("Cadastrar Posto"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 4, 14, 6));
        form.setOpaque(false);
        cmbVeiculoPosto = criarCombo();
        txtNomePosto = criarInput("Ex: Posto Shell Centro");
        txtLocalPosto = criarInput("Ex: Av. Brasil, 1200");
        JButton btnSalvar = criarBotao("Salvar Posto", ACCENT, Color.WHITE, false);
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

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 18);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        JPanel cardForm = criarCard();
        cardForm.setLayout(new BorderLayout(0, 12));
        cardForm.add(criarTituloCard("Registrar Abastecimento"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(8, 2, 14, 8));
        form.setOpaque(false);

        cmbVeiculoAbast = criarCombo();
        cmbPostoAbast = criarCombo();
        dateChooserAbast = new JDateChooser();
        dateChooserAbast.setDateFormatString("dd/MM/yyyy");
        estilizarDateChooser(dateChooserAbast);

        cmbCombustivel = criarCombo();
        cmbCombustivel.setModel(new DefaultComboBoxModel<String>(
                new String[]{"Gasolina", "Etanol", "Diesel", "GNV"}));
        txtPreco = criarInput("0,00");
        txtLitros = criarInput("0,00");
        txtDistancia = criarInput("Ex: 420.5");

        form.add(criarLabelCampo("Veículo"));
        form.add(criarLabelCampo("Posto"));
        form.add(cmbVeiculoAbast);
        form.add(cmbPostoAbast);
        form.add(criarLabelCampo("Data do Abastecimento"));
        form.add(criarLabelCampo("Tipo de Combustível"));
        form.add(dateChooserAbast);
        form.add(cmbCombustivel);
        form.add(criarLabelCampo("Preço Pago (R$)"));
        form.add(criarLabelCampo("Quantidade de Litros (L)"));
        form.add(txtPreco);
        form.add(txtLitros);
        form.add(criarLabelCampo("Distância Percorrida (km)"));
        form.add(new JLabel(""));
        form.add(txtDistancia);
        form.add(new JLabel(""));

        cardForm.add(form, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.64;
        grid.add(cardForm, gbc);

        JPanel cardMedia = criarCard();
        cardMedia.setLayout(new BorderLayout(0, 16));

        JPanel topoMedia = new JPanel(new BorderLayout(0, 6));
        topoMedia.setOpaque(false);
        topoMedia.add(criarTituloCard("Resumo do Cálculo"), BorderLayout.NORTH);
        JLabel desc = new JLabel("<html>Informe a distância e os litros para calcular o consumo médio.</html>");
        desc.setForeground(TEXT_SECONDARY);
        desc.setFont(FONT_BASE);
        topoMedia.add(desc, BorderLayout.CENTER);

        JPanel boxMedia = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x0E, 0xA5, 0xE9, 25));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(0x38, 0xBD, 0xF8, 120));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        boxMedia.setOpaque(false);
        boxMedia.setBorder(new EmptyBorder(24, 12, 24, 12));

        JLabel lblMediaTitulo = criarLabelCampo("Média por Litro");
        lblMediaTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblMediaCalculada = new JLabel("0.00 km/L", SwingConstants.CENTER);
        lblMediaCalculada.setFont(new Font("SansSerif", Font.BOLD, 30));
        lblMediaCalculada.setForeground(ACCENT_LIGHT);

        boxMedia.add(lblMediaTitulo, BorderLayout.NORTH);
        boxMedia.add(lblMediaCalculada, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new GridLayout(2, 1, 0, 10));
        acoes.setOpaque(false);
        JButton btnCalcular = criarBotao("Calcular Média", BG_CARD, TEXT_PRIMARY, true);
        JButton btnSalvar = criarBotao("Salvar Abastecimento", SUCCESS, Color.WHITE, false);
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
        JPanel painel = new JPanel(new BorderLayout(0, 16));
        painel.setBackground(BG_MAIN);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        JLabel h2 = new JLabel("Histórico Completo de Abastecimentos");
        h2.setFont(new Font("SansSerif", Font.BOLD, 16));
        h2.setForeground(TEXT_PRIMARY);
        JLabel sub = new JLabel("Visualize todos os registros consolidados");
        sub.setFont(FONT_BASE);
        sub.setForeground(TEXT_SECONDARY);
        textos.add(h2);
        textos.add(sub);

        JButton btnAtualizar = criarBotao("↻ Atualizar Listagem", ACCENT, Color.WHITE, false);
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

        DefaultComboBoxModel<Veiculo> modelPosto = new DefaultComboBoxModel<Veiculo>();
        DefaultComboBoxModel<Veiculo> modelAbast = new DefaultComboBoxModel<Veiculo>();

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

        DefaultComboBoxModel<Posto> modelPosto = new DefaultComboBoxModel<Posto>();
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

    // ---- Classes auxiliares de visual ----

    private static class DarkComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton btn = new JButton("▼");
            btn.setFont(new Font("SansSerif", Font.PLAIN, 10));
            btn.setForeground(TEXT_SECONDARY);
            btn.setBackground(BG_HEADER_TBL);
            btn.setBorder(new EmptyBorder(0, 8, 0, 8));
            btn.setFocusPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(true);
            return btn;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(BG_INPUT);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            Object item = comboBox.getSelectedItem();
            String texto = item != null ? item.toString() : "";
            g.setColor(BG_INPUT);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            g.setFont(comboBox.getFont());
            g.setColor(comboBox.isEnabled() ? TEXT_PRIMARY : TEXT_PLACEHOLDER);
            FontMetrics fm = g.getFontMetrics();
            int y = bounds.y + ((bounds.height - fm.getHeight()) / 2) + fm.getAscent();
            g.drawString(texto, bounds.x + 10, y);
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            g.setColor(BG_INPUT);
            g.fillRect(0, 0, c.getWidth(), c.getHeight());
            super.paint(g, c);
        }
    }

    private static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }

    private static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner() && placeholder != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(TEXT_PLACEHOLDER);
                g2.setFont(getFont());
                Insets ins = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                int y = ins.top + ((getHeight() - ins.top - ins.bottom - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(placeholder, ins.left, y);
                g2.dispose();
            }
        }
    }

    private static class DarkTabbedPaneUI extends BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabAreaInsets = new Insets(0, 48, 0, 0);
            contentBorderInsets = new Insets(1, 0, 0, 0);
            tabInsets = new Insets(10, 18, 10, 18);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
        }

        @Override
        protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {
            g.setColor(BG_SURFACE);
            g.fillRect(0, 0, tabPane.getWidth(), calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight));
            super.paintTabArea(g, tabPlacement, selectedIndex);
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                int x, int y, int w, int h, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            if (isSelected) {
                g2.setColor(new Color(0x0E, 0xA5, 0xE9, 28));
                g2.fillRect(x, y, w, h);
                g2.setColor(ACCENT);
                g2.fillRect(x, y + h - 3, w, 3);
            } else {
                g2.setColor(BG_SURFACE);
                g2.fillRect(x, y, w, h);
            }
            g2.dispose();
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                int tabIndex, String title, Rectangle textRect, boolean isSelected) {
            g.setFont(font);
            g.setColor(isSelected ? ACCENT_LIGHT : TEXT_SECONDARY);
            g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                int x, int y, int w, int h, boolean isSelected) {
            // Sem bordas padrão cinzentas
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
            // Sem retângulo pontilhado de foco
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            g.setColor(BORDER_COLOR);
            int top = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight);
            g.fillRect(0, top, tabPane.getWidth(), 1);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("ComboBox.background", BG_INPUT);
            UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
            UIManager.put("ComboBox.disabledBackground", BG_INPUT);
            UIManager.put("ComboBox.disabledForeground", TEXT_PLACEHOLDER);
            UIManager.put("TextField.inactiveBackground", BG_INPUT);
            UIManager.put("TextField.inactiveForeground", TEXT_PLACEHOLDER);
        } catch (Exception ex) {
            // Mantém o LAF padrão se não conseguir trocar
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new TelaPrincipal().setVisible(true);
            }
        });
    }
}