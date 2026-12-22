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
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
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
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.basic.BasicTableHeaderUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Abastecimento;
import model.Posto;
import model.Veiculo;

/**
 * Janela principal criada 100% em código (sem JFrame Form / .form). Compatível
 * com Java 8 e tema escuro fiel ao protótipo.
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
    private JTextField txtKmAtualVeiculo;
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
    private JTextField txtKmInicial;
    private JTextField txtKmFinal;
    private JTextField txtPrecoLitro;
    private JTextField txtValorAbastecido;
    private JTextField txtLitrosCalculados;
    private JLabel lblMediaCalculada;
    private JLabel lblDetalheCalculo;

    // Aba Listagem
    private JComboBox<String> cmbFiltroAno;
    private JComboBox<String> cmbFiltroMes;
    private JComboBox<String> cmbFiltroCombustivel;
    private JLabel lblTempoAcumulado;
    private JLabel lblMediaLitros;
    private JLabel lblMediaCustos;
    private JLabel lblMediaCustoLitro;
    private JLabel lblMediaKmLt;
    private JLabel lblMediaCustoKm;
    private JLabel lblGeralKmTotal;
    private JLabel lblGeralLitrosTotal;
    private JLabel lblGeralCustoTotal;
    private List<Object[]> cacheRelatorio = new ArrayList<Object[]>();
    private boolean atualizandoFiltros = false;
    private DefaultTableModel modeloTabelaRelatorio;

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new TelaPrincipal().setVisible(true);
            }
        });
    }

    public TelaPrincipal() {
        setTitle("Controle de Abastecimento de Veículos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 720);
        setMinimumSize(new Dimension(1000, 600));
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
        wrapper.setBorder(new EmptyBorder(22, 36, 24, 36));
        wrapper.add(conteudo, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel criarHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_SURFACE);
        header.setBorder(new EmptyBorder(14, 36, 10, 36));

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
        cmb.setOpaque(true);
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
            txtData.setDisabledTextColor(TEXT_PRIMARY);
            txtData.setCaretColor(ACCENT_LIGHT);
            txtData.setFont(FONT_BASE);
            txtData.setOpaque(true);
            txtData.setBorder(new EmptyBorder(6, 12, 6, 6));

            FocusAdapter forcarCor = new FocusAdapter() {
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
            };
            txtData.addFocusListener(forcarCor);

            chooser.addPropertyChangeListener("date", evt -> SwingUtilities.invokeLater(() -> {
                txtData.setBackground(BG_INPUT);
                txtData.setForeground(TEXT_PRIMARY);
            }));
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
        if (destacarRelatorio) {
            tabela.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        }

        JTableHeader header = tabela.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setOpaque(true);
        header.setBackground(BG_HEADER_TBL);
        header.setUI(new BasicTableHeaderUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                g.setColor(BG_HEADER_TBL);
                g.fillRect(0, 0, c.getWidth(), c.getHeight());
                super.paint(g, c);
            }
        });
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
                boolean alinharDireita = destacarRelatorio && column >= 3 && column <= 10;
                lbl.setHorizontalAlignment(alinharDireita ? SwingConstants.RIGHT : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                        new EmptyBorder(0, 12, 0, 12)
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
                boolean alinharDireita = destacarRelatorio && column >= 3 && column <= 10;
                lbl.setHorizontalAlignment(alinharDireita ? SwingConstants.RIGHT : SwingConstants.LEFT);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));

                if (destacarRelatorio) {
                    if (column == 2 && value != null) {
                        String comb = value.toString();
                        if ("Gasolina".equalsIgnoreCase(comb)) {
                            lbl.setForeground(WARNING_CLR);
                        } else if ("Etanol".equalsIgnoreCase(comb)) {
                            lbl.setForeground(SUCCESS);
                        } else if ("Diesel".equalsIgnoreCase(comb)) {
                            lbl.setForeground(DIESEL_CLR);
                        } else {
                            lbl.setForeground(ACCENT_LIGHT);
                        }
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

        int[] largurasPlanilha = {105, 145, 105, 95, 95, 105, 95, 115, 110, 105, 105};
        for (int i = 0; i < tabela.getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            if (destacarRelatorio && i < largurasPlanilha.length) {
                tabela.getColumnModel().getColumn(i).setPreferredWidth(largurasPlanilha[i]);
            }
        }
        return tabela;
    }

    private JScrollPane envolverTabela(JTable tabela) {
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBackground(BG_CARD);
        scroll.setBorder(new RoundedBorder(BORDER_COLOR, 12));

        JPanel cantoHeader = new JPanel();
        cantoHeader.setBackground(BG_HEADER_TBL);
        cantoHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, cantoHeader);

        JPanel cantoInferior = new JPanel();
        cantoInferior.setBackground(BG_CARD);
        scroll.setCorner(JScrollPane.LOWER_RIGHT_CORNER, cantoInferior);

        return scroll;
    }

    private JPanel criarAbaVeiculos() {
        JPanel painel = new JPanel(new BorderLayout(0, 18));
        painel.setBackground(BG_MAIN);

        JPanel card = criarCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(criarTituloCard("Cadastrar Novo Veículo"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 5, 14, 6));
        form.setOpaque(false);
        txtPlaca = criarInput("Ex: ABC-1D23");
        txtModelo = criarInput("Ex: Corolla XEi");
        txtAno = criarInput("Ex: 2023");
        txtKmAtualVeiculo = criarInput("Ex: 96569");
        JButton btnSalvar = criarBotao("Salvar Veículo", ACCENT, Color.WHITE, false);
        btnSalvar.addActionListener(e -> salvarVeiculo());

        form.add(criarLabelCampo("Placa"));
        form.add(criarLabelCampo("Modelo"));
        form.add(criarLabelCampo("Ano"));
        form.add(criarLabelCampo("KM Atual"));
        form.add(new JLabel(""));
        form.add(txtPlaca);
        form.add(txtModelo);
        form.add(txtAno);
        form.add(txtKmAtualVeiculo);
        form.add(btnSalvar);

        card.add(form, BorderLayout.CENTER);

        modeloTabelaVeiculos = new DefaultTableModel(new Object[]{"Placa", "Modelo", "Ano", "KM Atual"}, 0) {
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

        JPanel form = new JPanel(new GridLayout(10, 2, 14, 6));
        form.setOpaque(false);

        cmbVeiculoAbast = criarCombo();
        cmbVeiculoAbast.addActionListener(e -> preencherKmInicialDoVeiculo());

        cmbPostoAbast = criarCombo();
        dateChooserAbast = new JDateChooser();
        dateChooserAbast.setDateFormatString("dd/MM/yyyy");
        estilizarDateChooser(dateChooserAbast);

        cmbCombustivel = criarCombo();
        cmbCombustivel.setModel(new DefaultComboBoxModel<String>(
                new String[]{"Gasolina", "Etanol", "Diesel", "GNV"}));

        txtKmInicial = criarInput("Puxa do veículo / último KM final");
        txtKmFinal = criarInput("Opcional (preenche no próximo)");
        txtPrecoLitro = criarInput("Ex: 5,99");
        txtValorAbastecido = criarInput("Ex: 100,00");

        txtLitrosCalculados = criarInput("0,000");
        txtLitrosCalculados.setEditable(false);
        txtLitrosCalculados.setFocusable(false);
        txtLitrosCalculados.setBackground(BG_HEADER_TBL);

        DocumentListener recalcListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizarPreviewMedia();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizarPreviewMedia();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizarPreviewMedia();
            }
        };
        txtKmInicial.getDocument().addDocumentListener(recalcListener);
        txtKmFinal.getDocument().addDocumentListener(recalcListener);
        txtPrecoLitro.getDocument().addDocumentListener(recalcListener);
        txtValorAbastecido.getDocument().addDocumentListener(recalcListener);

        form.add(criarLabelCampo("Veículo"));
        form.add(criarLabelCampo("Posto"));
        form.add(cmbVeiculoAbast);
        form.add(cmbPostoAbast);

        form.add(criarLabelCampo("Data do Abastecimento"));
        form.add(criarLabelCampo("Tipo de Combustível"));
        form.add(dateChooserAbast);
        form.add(cmbCombustivel);

        form.add(criarLabelCampo("KM Inicial"));
        form.add(criarLabelCampo("KM Final (Opcional)"));
        form.add(txtKmInicial);
        form.add(txtKmFinal);

        form.add(criarLabelCampo("Preço do Combustível (R$/L)"));
        form.add(criarLabelCampo("Valor a Abastecer (R$)"));
        form.add(txtPrecoLitro);
        form.add(txtValorAbastecido);

        form.add(criarLabelCampo("Litros Abastecidos (Calculado)"));
        form.add(new JLabel(""));
        form.add(txtLitrosCalculados);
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
        JLabel desc = new JLabel(
                "<html>Informe preço do litro, valor abastecido e KM inicial. O KM final fecha o ciclo quando informado.</html>");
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
        boxMedia.setBorder(new EmptyBorder(20, 12, 20, 12));

        JLabel lblMediaTitulo = criarLabelCampo("Média por Litro");
        lblMediaTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblMediaCalculada = new JLabel("0.000 km/L", SwingConstants.CENTER);
        lblMediaCalculada.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblMediaCalculada.setForeground(ACCENT_LIGHT);

        lblDetalheCalculo = new JLabel("KM Rodados: 0 | Custo/KM: R$ 0,00", SwingConstants.CENTER);
        lblDetalheCalculo.setFont(FONT_BASE);
        lblDetalheCalculo.setForeground(TEXT_SECONDARY);

        boxMedia.add(lblMediaTitulo, BorderLayout.NORTH);
        boxMedia.add(lblMediaCalculada, BorderLayout.CENTER);
        boxMedia.add(lblDetalheCalculo, BorderLayout.SOUTH);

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
        JPanel painel = new JPanel(new BorderLayout(0, 14));
        painel.setBackground(BG_MAIN);

        JPanel painelFiltros = criarCard();
        painelFiltros.setLayout(new BorderLayout(16, 0));

        JPanel combos = new JPanel(new GridLayout(1, 6, 10, 0));
        combos.setOpaque(false);

        cmbFiltroAno = criarCombo();
        cmbFiltroMes = criarCombo();
        cmbFiltroCombustivel = criarCombo();
        cmbFiltroCombustivel.setModel(new DefaultComboBoxModel<String>(
                new String[]{"TODOS", "Gasolina", "Etanol", "Diesel", "GNV"}));

        ActionListener filtroListener = e -> {
            if (!atualizandoFiltros) {
                aplicarFiltrosEResumo();
            }
        };
        cmbFiltroAno.addActionListener(filtroListener);
        cmbFiltroMes.addActionListener(filtroListener);
        cmbFiltroCombustivel.addActionListener(filtroListener);

        combos.add(criarLabelCampo("Ano"));
        combos.add(cmbFiltroAno);
        combos.add(criarLabelCampo("Mês"));
        combos.add(cmbFiltroMes);
        combos.add(criarLabelCampo("Combustível"));
        combos.add(cmbFiltroCombustivel);

        lblTempoAcumulado = new JLabel("Registros: 0 | Dias: 0", SwingConstants.RIGHT);
        lblTempoAcumulado.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTempoAcumulado.setForeground(TEXT_PRIMARY);

        painelFiltros.add(combos, BorderLayout.CENTER);
        painelFiltros.add(lblTempoAcumulado, BorderLayout.EAST);

        JPanel resumoGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        resumoGrid.setOpaque(false);

        JPanel cardMedia = criarCard();
        cardMedia.setLayout(new GridLayout(6, 2, 8, 4));
        cardMedia.add(criarTituloCard("MEDIA"));
        cardMedia.add(new JLabel(""));
        lblMediaLitros = criarValorResumo("0,000");
        lblMediaCustos = criarValorResumo("R$ 0,00");
        lblMediaCustoLitro = criarValorResumo("R$ 0,00");
        lblMediaKmLt = criarValorResumo("0,000");
        lblMediaCustoKm = criarValorResumo("R$ 0,00");
        addLinhaResumo(cardMedia, "LITROS", lblMediaLitros);
        addLinhaResumo(cardMedia, "CUSTOS", lblMediaCustos);
        addLinhaResumo(cardMedia, "CUSTO/LITROS", lblMediaCustoLitro);
        addLinhaResumo(cardMedia, "KM/LT", lblMediaKmLt);
        addLinhaResumo(cardMedia, "CUSTO/KM", lblMediaCustoKm);

        JPanel cardGeral = criarCard();
        cardGeral.setLayout(new GridLayout(4, 2, 8, 6));
        cardGeral.add(criarTituloCard("GERAL"));
        cardGeral.add(new JLabel(""));
        lblGeralKmTotal = criarValorResumo("0");
        lblGeralLitrosTotal = criarValorResumo("0,000");
        lblGeralCustoTotal = criarValorResumo("R$ 0,00");
        addLinhaResumo(cardGeral, "KM TOTAL", lblGeralKmTotal);
        addLinhaResumo(cardGeral, "TOTAL DE LITRO COMBUSTIVEL", lblGeralLitrosTotal);
        addLinhaResumo(cardGeral, "CUSTO TOTAL COMBUSTIVEL", lblGeralCustoTotal);

        resumoGrid.add(cardMedia);
        resumoGrid.add(cardGeral);

        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setOpaque(false);
        topo.add(painelFiltros, BorderLayout.NORTH);
        topo.add(resumoGrid, BorderLayout.CENTER);

        modeloTabelaRelatorio = new DefaultTableModel(
                new Object[]{
                    "DATA", "POSTO", "COMBUSTIVEL", "KM INICIAL", "KM FINAL",
                    "KM RODADOS", "LITRO", "CUSTO TOTAL", "CUSTO/LITRO",
                    "KM/LITRO", "CUSTO/KM"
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

    private JLabel criarValorResumo(String texto) {
        JLabel lbl = new JLabel(texto, SwingConstants.RIGHT);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        lbl.setForeground(ACCENT_LIGHT);
        return lbl;
    }

    private void addLinhaResumo(JPanel card, String titulo, JLabel valor) {
        card.add(criarLabelCampo(titulo));
        card.add(valor);
    }

    private void carregarRelatorio() {
        try {
            cacheRelatorio = abastecimentoDAO.listarRelatorio();
            atualizarOpcoesFiltro();
            aplicarFiltrosEResumo();
        } catch (SQLException ex) {
            mostrarErro("Erro ao carregar listagem: " + ex.getMessage());
        }
    }

    private void atualizarOpcoesFiltro() {
        atualizandoFiltros = true;
        try {
            Set<String> anos = new TreeSet<String>(Collections.reverseOrder());
            Set<String> meses = new LinkedHashSet<String>();
            for (Object[] linha : cacheRelatorio) {
                String dataBr = linha[0] != null ? linha[0].toString() : "";
                if (dataBr.length() >= 10) {
                    String[] partes = dataBr.split("/");
                    if (partes.length == 3) {
                        anos.add(partes[2]);
                        String[] mesAno = abastecimentoDAO.extrairMesAno(partes[2] + "-" + partes[1] + "-" + partes[0]);
                        if (mesAno[0] != null && !mesAno[0].isEmpty()) {
                            meses.add(mesAno[0]);
                        }
                    }
                }
            }

            String anoAtual = (String) cmbFiltroAno.getSelectedItem();
            DefaultComboBoxModel<String> modelAno = new DefaultComboBoxModel<String>();
            modelAno.addElement("TODOS");
            for (String a : anos) {
                modelAno.addElement(a);
            }
            cmbFiltroAno.setModel(modelAno);
            if (anoAtual != null && anos.contains(anoAtual)) {
                cmbFiltroAno.setSelectedItem(anoAtual);
            }

            String mesAtual = (String) cmbFiltroMes.getSelectedItem();
            DefaultComboBoxModel<String> modelMes = new DefaultComboBoxModel<String>();
            modelMes.addElement("TODOS");
            for (String m : meses) {
                modelMes.addElement(m);
            }
            cmbFiltroMes.setModel(modelMes);
            if (mesAtual != null && meses.contains(mesAtual)) {
                cmbFiltroMes.setSelectedItem(mesAtual);
            }
        } finally {
            atualizandoFiltros = false;
        }
    }

    private void aplicarFiltrosEResumo() {
        if (modeloTabelaRelatorio == null) {
            return;
        }
        String anoSel = cmbFiltroAno != null ? (String) cmbFiltroAno.getSelectedItem() : "TODOS";
        String mesSel = cmbFiltroMes != null ? (String) cmbFiltroMes.getSelectedItem() : "TODOS";
        String combSel = cmbFiltroCombustivel != null ? (String) cmbFiltroCombustivel.getSelectedItem() : "TODOS";

        modeloTabelaRelatorio.setRowCount(0);

        double somaKm = 0.0;
        double somaLitros = 0.0;
        double somaCusto = 0.0;
        int countLinhas = 0;
        int somaDias = 0;

        for (Object[] linha : cacheRelatorio) {
            String dataBr = linha[0] != null ? linha[0].toString() : "";
            String posto = linha[1] != null ? linha[1].toString() : "";
            String comb = linha[2] != null ? linha[2].toString() : "";

            String anoLinha = "";
            String mesLinha = "";
            if (dataBr.length() >= 10) {
                String[] partes = dataBr.split("/");
                if (partes.length == 3) {
                    anoLinha = partes[2];
                    String[] mesAno = abastecimentoDAO.extrairMesAno(partes[2] + "-" + partes[1] + "-" + partes[0]);
                    mesLinha = mesAno[0];
                }
            }

            if (anoSel != null && !"TODOS".equals(anoSel) && !anoSel.equals(anoLinha)) {
                continue;
            }
            if (mesSel != null && !"TODOS".equals(mesSel) && !mesSel.equalsIgnoreCase(mesLinha)) {
                continue;
            }
            if (combSel != null && !"TODOS".equals(combSel) && !combSel.equalsIgnoreCase(comb)) {
                continue;
            }

            double kmRod = parseDecimalSeguro(linha[5]);
            double litros = parseDecimalSeguro(linha[6]);
            double custo = parseDecimalSeguro(linha[7]);
            int dias = linha.length > 11 && linha[11] instanceof Number ? ((Number) linha[11]).intValue() : 0;

            somaKm += kmRod;
            somaLitros += litros;
            somaCusto += custo;
            somaDias += dias;
            countLinhas++;

            modeloTabelaRelatorio.addRow(new Object[]{
                dataBr, posto, comb, linha[3], linha[4], linha[5],
                linha[6], linha[7], linha[8], linha[9], linha[10]
            });
        }

        double mediaLitros = countLinhas > 0 ? somaLitros / countLinhas : 0.0;
        double mediaCustos = countLinhas > 0 ? somaCusto / countLinhas : 0.0;
        double custoPorLitro = somaLitros > 0 ? somaCusto / somaLitros : 0.0;
        double kmPorLitro = somaLitros > 0 ? somaKm / somaLitros : 0.0;
        double custoPorKm = somaKm > 0 ? somaCusto / somaKm : 0.0;

        lblMediaLitros.setText(String.format("%.3f", mediaLitros));
        lblMediaCustos.setText(String.format("R$ %.2f", mediaCustos));
        lblMediaCustoLitro.setText(String.format("R$ %.2f", custoPorLitro));
        lblMediaKmLt.setText(String.format("%.3f", kmPorLitro));
        lblMediaCustoKm.setText(String.format("R$ %.2f", custoPorKm));

        lblGeralKmTotal.setText(String.format(Locale.US, "%.0f", somaKm));
        lblGeralLitrosTotal.setText(String.format("%.3f", somaLitros));
        lblGeralCustoTotal.setText(String.format("R$ %.2f", somaCusto));

        if (lblTempoAcumulado != null) {
            lblTempoAcumulado.setText("Registros: " + countLinhas + " | Dias: " + somaDias);
        }
    }

    private double parseDecimalSeguro(Object val) {
        if (val == null) {
            return 0.0;
        }
        String s = val.toString().replace("R$", "").replace(" ", "").replace(",", ".").trim();
        if (s.isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return 0.0;
        }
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
            Double kmAtual = parseDecimalOpcional(txtKmAtualVeiculo.getText());

            if (placa.isEmpty() || modelo.isEmpty()) {
                mostrarErro("Preencha placa e modelo.");
                return;
            }
            if (kmAtual == null || kmAtual < 0) {
                mostrarErro("Informe o KM atual do veículo.");
                return;
            }

            veiculoDAO.inserir(new Veiculo(placa, modelo, ano, kmAtual));
            txtPlaca.setText("");
            txtModelo.setText("");
            txtAno.setText("");
            txtKmAtualVeiculo.setText("");
            carregarVeiculos();
            JOptionPane.showMessageDialog(this, "Veículo salvo com sucesso.");
        } catch (NumberFormatException ex) {
            mostrarErro("Ano ou KM atual inválido.");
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

    private void preencherKmInicialDoVeiculo() {
        Veiculo selecionado = (Veiculo) cmbVeiculoAbast.getSelectedItem();
        if (selecionado == null) {
            return;
        }
        try {
            double kmSugerido = abastecimentoDAO.buscarKmInicialSugerido(selecionado.getPlacaDoCarro());
            txtKmInicial.setText(kmSugerido > 0 ? String.format("%.0f", kmSugerido) : "");
            txtKmFinal.setText("");
        } catch (SQLException ex) {
            txtKmInicial.setText(selecionado.getKmAtual() > 0
                    ? String.format("%.0f", selecionado.getKmAtual()) : "");
        }
        atualizarPreviewMedia();
    }

    private Double parseDecimalOpcional(String texto) {
        if (texto == null) {
            return null;
        }
        String limpo = texto.replace("R$", "").replace(" ", "").replace(",", ".").trim();
        if (limpo.isEmpty()) {
            return null;
        }
        return Double.parseDouble(limpo);
    }

    private void atualizarPreviewMedia() {
        try {
            Double precoLitro = parseDecimalOpcional(txtPrecoLitro.getText());
            Double valorTotal = parseDecimalOpcional(txtValorAbastecido.getText());
            Double kmIni = parseDecimalOpcional(txtKmInicial.getText());
            Double kmFim = parseDecimalOpcional(txtKmFinal.getText());

            double litrosDigitados = 0.0;
            if (precoLitro != null && valorTotal != null && precoLitro > 0 && valorTotal > 0) {
                litrosDigitados = abastecimentoDAO.calcularLitrosPorValor(valorTotal, precoLitro);
                txtLitrosCalculados.setText(String.format("%.3f", litrosDigitados));
            } else {
                txtLitrosCalculados.setText("0,000");
            }

            if (kmIni != null && kmFim != null && kmFim > 0 && kmFim >= kmIni && litrosDigitados > 0) {
                double kmRodados = kmFim - kmIni;
                double media = abastecimentoDAO.calcularMedia(kmRodados, litrosDigitados);
                double custoKm = (valorTotal != null)
                        ? abastecimentoDAO.calcularCustoPorKm(valorTotal, kmRodados)
                        : 0.0;

                lblMediaCalculada.setText(String.format("%.3f km/L", media));
                lblDetalheCalculo.setText(String.format(
                        "KM Rodados: %.0f | Custo/KM: R$ %.2f", kmRodados, custoKm
                ));
                return;
            }

            Veiculo veiculo = (Veiculo) cmbVeiculoAbast.getSelectedItem();
            if (veiculo != null && kmIni != null && kmIni > 0) {
                double[] aberto = abastecimentoDAO.buscarUltimoAbastecimentoAberto(veiculo.getPlacaDoCarro());
                if (aberto != null && kmIni >= aberto[0] && aberto[1] > 0) {
                    double kmRodadosBanco = kmIni - aberto[0];
                    double mediaBanco = abastecimentoDAO.calcularMedia(kmRodadosBanco, aberto[1]);
                    double custoKmBanco = abastecimentoDAO.calcularCustoPorKm(aberto[2], kmRodadosBanco);

                    lblMediaCalculada.setText(String.format("%.3f km/L", mediaBanco));
                    lblDetalheCalculo.setText(String.format(
                            "Fechando anterior | KM: %.0f | Custo/KM: R$ %.2f", kmRodadosBanco, custoKmBanco
                    ));
                    return;
                }

                double[] ref = abastecimentoDAO.buscarUltimoAbastecimentoReferencia(veiculo.getPlacaDoCarro());
                if (ref != null && ref[2] > 0) {
                    double baseKm = (ref[1] > 0 && kmIni > ref[1]) ? ref[1] : ref[0];
                    double kmRef = (kmIni > baseKm) ? (kmIni - baseKm) : (ref[1] - ref[0]);
                    if (kmRef > 0) {
                        double mediaRef = abastecimentoDAO.calcularMedia(kmRef, ref[2]);
                        double custoKmRef = abastecimentoDAO.calcularCustoPorKm(ref[3], kmRef);
                        if (mediaRef <= 0 && ref[4] > 0) {
                            mediaRef = ref[4];
                        }

                        lblMediaCalculada.setText(String.format("%.3f km/L", mediaRef));
                        lblDetalheCalculo.setText(String.format(
                                "Base banco | KM: %.0f | Custo/KM: R$ %.2f", kmRef, custoKmRef
                        ));
                        return;
                    }
                    if (ref[4] > 0) {
                        lblMediaCalculada.setText(String.format("%.3f km/L", ref[4]));
                        lblDetalheCalculo.setText("Última média no banco");
                        return;
                    }
                }

                double ultimaMedia = abastecimentoDAO.buscarUltimaMediaConsolidada(veiculo.getPlacaDoCarro());
                lblMediaCalculada.setText(String.format("%.3f km/L", ultimaMedia));
                lblDetalheCalculo.setText("Aguardando próximo KM para fechar ciclo");
                return;
            }

            lblMediaCalculada.setText("0.000 km/L");
            lblDetalheCalculo.setText("KM Rodados: 0 | Custo/KM: R$ 0,00");
        } catch (NumberFormatException ex) {
            txtLitrosCalculados.setText("0,000");
            lblMediaCalculada.setText("0.000 km/L");
            lblDetalheCalculo.setText("Verifique os números informados");
        } catch (SQLException ex) {
            lblMediaCalculada.setText("0.000 km/L");
            lblDetalheCalculo.setText("Erro ao consultar banco");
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

            Double precoLitro = parseDecimalOpcional(txtPrecoLitro.getText());
            Double valorTotal = parseDecimalOpcional(txtValorAbastecido.getText());
            Double kmIni = parseDecimalOpcional(txtKmInicial.getText());
            Double kmFim = parseDecimalOpcional(txtKmFinal.getText());

            if (precoLitro == null || precoLitro <= 0 || valorTotal == null || valorTotal <= 0) {
                mostrarErro("Informe preço do combustível e valor a abastecer maiores que zero.");
                return;
            }
            if (kmIni == null || kmIni < 0) {
                mostrarErro("Informe um KM Inicial válido.");
                return;
            }
            if (kmFim != null && kmFim > 0 && kmFim < kmIni) {
                mostrarErro("KM Final não pode ser menor que o KM Inicial.");
                return;
            }

            double litros = abastecimentoDAO.calcularLitrosPorValor(valorTotal, precoLitro);
            double kmFinalValor = (kmFim != null && kmFim > 0) ? kmFim : 0.0;
            double distancia = (kmFinalValor > 0) ? (kmFinalValor - kmIni) : 0.0;

            Posto posto = (Posto) cmbPostoAbast.getSelectedItem();

            Abastecimento ab = new Abastecimento();
            ab.setVeiculoPlacaDoCarro(veiculo.getPlacaDoCarro());
            ab.setPostoId(posto != null ? posto.getId() : null);
            ab.setDataDeAbastecimento(data);
            ab.setTipoCombustivel((String) cmbCombustivel.getSelectedItem());
            ab.setKmInicial(kmIni);
            ab.setKmFinal(kmFinalValor);
            ab.setPrecoLitro(precoLitro);
            ab.setPrecoPago(valorTotal);
            ab.setQuantidadeDeLitros(litros);
            ab.setDistanciaPercorrida(distancia);

            abastecimentoDAO.inserir(ab);

            double media = abastecimentoDAO.calcularMedia(distancia, litros);
            double custoKm = abastecimentoDAO.calcularCustoPorKm(valorTotal, distancia);
            lblMediaCalculada.setText(String.format("%.3f km/L", media));
            lblDetalheCalculo.setText(String.format(
                    "KM Rodados: %.0f | Custo/KM: R$ %.2f", distancia, custoKm
            ));

            txtKmFinal.setText("");
            txtPrecoLitro.setText("");
            txtValorAbastecido.setText("");
            txtLitrosCalculados.setText("0,000");
            dateChooserAbast.setDate(null);
            estilizarDateChooser(dateChooserAbast);

            carregarVeiculos();
            preencherKmInicialDoVeiculo();
            carregarRelatorio();
            JOptionPane.showMessageDialog(this, "Abastecimento salvo com sucesso.");
        } catch (NumberFormatException ex) {
            mostrarErro("Verifique KM, preço do litro e valor a abastecer.");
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
                v.getPlacaDoCarro(),
                v.getModeloDoCarro(),
                v.getAnoDoCarro(),
                String.format("%.0f", v.getKmAtual())
            });
            modelPosto.addElement(v);
            modelAbast.addElement(v);
        }

        cmbVeiculoPosto.setModel(modelPosto);
        cmbVeiculoAbast.setModel(modelAbast);

        boolean temVeiculos = !lista.isEmpty();
        cmbVeiculoPosto.setEnabled(temVeiculos);
        cmbVeiculoAbast.setEnabled(temVeiculos);

        if (temVeiculos) {
            preencherKmInicialDoVeiculo();
        }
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

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private static class PlaceholderTextField extends JTextField {

        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!isEditable() || getText().length() > 0 || placeholder == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(TEXT_PLACEHOLDER);
            g2.setFont(getFont());
            Insets ins = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            int y = ins.top + fm.getAscent() + ((getHeight() - ins.top - ins.bottom - fm.getHeight()) / 2);
            g2.drawString(placeholder, ins.left, y);
            g2.dispose();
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

    private static class DarkComboBoxUI extends BasicComboBoxUI {

        @Override
        protected JButton createArrowButton() {
            JButton btn = new JButton("▼");
            btn.setBackground(BG_INPUT);
            btn.setForeground(TEXT_SECONDARY);
            btn.setBorder(new EmptyBorder(0, 8, 0, 8));
            btn.setFocusPainted(false);
            return btn;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            g.setColor(BG_INPUT);
            g.fillRect(0, 0, c.getWidth(), c.getHeight());
            super.paint(g, c);
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(BG_INPUT);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);

            ListCellRenderer renderer = comboBox.getRenderer();
            Component c = renderer.getListCellRendererComponent(
                    listBox, comboBox.getSelectedItem(), -1, false, false);
            c.setFont(comboBox.getFont());
            if (c instanceof JComponent) {
                ((JComponent) c).setOpaque(true);
            }
            c.setBackground(BG_INPUT);
            c.setForeground(comboBox.getSelectedItem() == null ? TEXT_PLACEHOLDER : TEXT_PRIMARY);
            currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, true);
        }
    }

    private static class DarkTabbedPaneUI extends BasicTabbedPaneUI {

        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabAreaInsets = new Insets(8, 36, 0, 36);
            tabInsets = new Insets(10, 18, 10, 18);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                int x, int y, int w, int h, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isSelected ? BG_CARD : BG_SURFACE);
            g2.fillRoundRect(x, y, w, h, 10, 10);
            g2.dispose();
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                int x, int y, int w, int h, boolean isSelected) {
            if (isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(ACCENT);
                g2.fillRect(x + 4, y + h - 3, w - 8, 3);
                g2.dispose();
            }
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            // Sem borda padrão clara do Swing
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                int tabIndex, String title, Rectangle textRect, boolean isSelected) {
            g.setFont(font);
            g.setColor(isSelected ? TEXT_PRIMARY : TEXT_SECONDARY);
            g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
        }
    }
}