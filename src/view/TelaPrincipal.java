package view;

import com.toedter.calendar.JDateChooser;
import dao.AbastecimentoDAO;
import dao.PostoDAO;
import dao.VeiculoDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Abastecimento;
import model.Posto;
import model.Veiculo;

/**
 *
 * @author Cleiton Reis
 */

public class TelaPrincipal extends javax.swing.JFrame {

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

    /**
     * Creates new form TelaPrincipal
     */
    public TelaPrincipal() {
        initComponents();
        setTitle("Controle de Abastecimento de Veículos");
        setSize(960, 560);
        setLocationRelativeTo(null);
        montarInterface();
        inicializarBancoECarregar();

    }

    /**
     * Monta o JTabbedPane com as quatro abas principais do sistema.
     */
    private void montarInterface() {
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Veículos", criarAbaVeiculos());
        abas.addTab("Postos", criarAbaPostos());
        abas.addTab("Abastecimentos", criarAbaAbastecimentos());
        abas.addTab("Listagem", criarAbaListagem());

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(abas, BorderLayout.CENTER);
    }

    /**
     * Cria a aba de cadastro e listagem de veículos.
     */
    private JPanel criarAbaVeiculos() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        txtPlaca = new JTextField();
        txtModelo = new JTextField();
        txtAno = new JTextField();
        JButton btnSalvar = new JButton("Salvar Veículo");

        form.add(new JLabel("Placa:"));
        form.add(new JLabel("Modelo:"));
        form.add(new JLabel("Ano:"));
        form.add(new JLabel(""));
        form.add(txtPlaca);
        form.add(txtModelo);
        form.add(txtAno);
        form.add(btnSalvar);

        modeloTabelaVeiculos = new DefaultTableModel(new Object[]{"Placa", "Modelo", "Ano"}, 0);
        JTable tabela = new JTable(modeloTabelaVeiculos);

        btnSalvar.addActionListener(e -> salvarVeiculo());

        painel.add(form, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    /**
     * Cria a aba de cadastro e listagem de postos.
     */
    private JPanel criarAbaPostos() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        cmbVeiculoPosto = new JComboBox<>();
        txtNomePosto = new JTextField();
        txtLocalPosto = new JTextField();
        JButton btnSalvar = new JButton("Salvar Posto");

        form.add(new JLabel("Veículo (opcional):"));
        form.add(new JLabel("Nome do Posto:"));
        form.add(new JLabel("Localização:"));
        form.add(new JLabel(""));
        form.add(cmbVeiculoPosto);
        form.add(txtNomePosto);
        form.add(txtLocalPosto);
        form.add(btnSalvar);

        modeloTabelaPostos = new DefaultTableModel(new Object[]{"ID", "Placa", "Nome", "Localização"}, 0);
        JTable tabela = new JTable(modeloTabelaPostos);

        btnSalvar.addActionListener(e -> salvarPosto());

        painel.add(form, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    /**
     * Cria a aba de registro de abastecimentos com seletor de data
     * (JDateChooser).
     */
    private JPanel criarAbaAbastecimentos() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(8, 2, 8, 8));
        cmbVeiculoAbast = new JComboBox<>();
        cmbPostoAbast = new JComboBox<>();
        dateChooserAbast = new JDateChooser();
        dateChooserAbast.setDateFormatString("dd/MM/yyyy");
        cmbCombustivel = new JComboBox<>(new String[]{"Gasolina", "Etanol", "Diesel", "GNV"});
        txtPreco = new JTextField();
        txtLitros = new JTextField();
        txtDistancia = new JTextField();
        lblMediaCalculada = new JLabel("0.00");

        form.add(new JLabel("Veículo:"));
        form.add(cmbVeiculoAbast);
        form.add(new JLabel("Posto:"));
        form.add(cmbPostoAbast);
        form.add(new JLabel("Data do Abastecimento:"));
        form.add(dateChooserAbast);
        form.add(new JLabel("Tipo de Combustível:"));
        form.add(cmbCombustivel);
        form.add(new JLabel("Preço Pago:"));
        form.add(txtPreco);
        form.add(new JLabel("Quantidade de Litros:"));
        form.add(txtLitros);
        form.add(new JLabel("Distância Percorrida:"));
        form.add(txtDistancia);
        form.add(new JLabel("Média por Litro:"));
        form.add(lblMediaCalculada);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCalcular = new JButton("Calcular Média");
        JButton btnSalvar = new JButton("Salvar Abastecimento");
        acoes.add(btnCalcular);
        acoes.add(btnSalvar);

        btnCalcular.addActionListener(e -> atualizarPreviewMedia());
        btnSalvar.addActionListener(e -> salvarAbastecimento());

        painel.add(form, BorderLayout.NORTH);
        painel.add(acoes, BorderLayout.SOUTH);
        return painel;
    }

    /**
     * Cria a aba consolidada de listagem de abastecimentos.
     */
    private JPanel criarAbaListagem() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(new EmptyBorder(12, 12, 12, 12));

        modeloTabelaRelatorio = new DefaultTableModel(
                new Object[]{
                    "Placa", "Modelo", "Ano", "Posto", "Data",
                    "Combustível", "Preço", "Litros", "Distância", "Média/L"
                }, 0
        );
        JTable tabela = new JTable(modeloTabelaRelatorio);

        JButton btnAtualizar = new JButton("Atualizar Listagem");
        btnAtualizar.addActionListener(e -> carregarRelatorio());

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topo.add(btnAtualizar);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    /**
     * Inicializa as tabelas do SQLite e carrega os dados iniciais das abas.
     */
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

    /**
     * Valida e persiste um novo veículo no SQLite.
     */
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

    /**
     * Valida e persiste um novo posto de combustível.
     */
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

    /**
     * Calcula e exibe a prévia da média de consumo por litro.
     */
    private void atualizarPreviewMedia() {
        try {
            double litros = Double.parseDouble(txtLitros.getText().replace(",", ".").trim());
            double distancia = Double.parseDouble(txtDistancia.getText().replace(",", ".").trim());
            double media = abastecimentoDAO.calcularMedia(distancia, litros);
            lblMediaCalculada.setText(String.format("%.2f", media));
        } catch (NumberFormatException ex) {
            mostrarErro("Informe números válidos para litros e distância.");
        }
    }

    /**
     * Valida os campos, salva o abastecimento no SQLite e atualiza a listagem.
     */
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
            lblMediaCalculada.setText(String.format("%.2f", ab.getMediaPorLitro()));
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

    /**
     * Atualiza a tabela e os combos de veículos.
     */
    private void carregarVeiculos() throws SQLException {
        List<Veiculo> lista = veiculoDAO.listarTodos();
        modeloTabelaVeiculos.setRowCount(0);
        cmbVeiculoPosto.removeAllItems();
        cmbVeiculoAbast.removeAllItems();

        for (Veiculo v : lista) {
            modeloTabelaVeiculos.addRow(new Object[]{v.getPlacaDoCarro(), v.getModeloDoCarro(), v.getAnoDoCarro()});
            cmbVeiculoPosto.addItem(v);
            cmbVeiculoAbast.addItem(v);
        }
    }

    /**
     * Atualiza a tabela e o combo de postos.
     */
    private void carregarPostos() throws SQLException {
        List<Posto> lista = postoDAO.listarTodos();
        modeloTabelaPostos.setRowCount(0);
        cmbPostoAbast.removeAllItems();

        for (Posto p : lista) {
            modeloTabelaPostos.addRow(new Object[]{p.getId(), p.getVeiculoPlacaDoCarro(), p.getNome(), p.getLocalizacao()});
            cmbPostoAbast.addItem(p);
        }
    }

    /**
     * Atualiza a tabela consolidada da aba Listagem.
     */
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

    /**
     * Exibe uma mensagem de aviso ao usuário.
     */
    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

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
