package dao;

import config.ConexaoSQLite;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.Veiculo;

/**
 * Operações de acesso a dados (DAO) para a entidade {@link Veiculo}
 * e inicialização do esquema base no banco SQLite (Java 8).
 */
public class VeiculoDAO {

    /**
     * Cria as tabelas do sistema no SQLite se ainda não existirem
     * e aplica migrações incrementais seguras em bases antigas.
     *
     * @throws SQLException se ocorrer erro ao executar o DDL
     */
    public void inicializarTabelas() throws SQLException {
        String sqlVeiculo = "CREATE TABLE IF NOT EXISTS veiculos ("
                + "placa VARCHAR(20) PRIMARY KEY, "
                + "modelo VARCHAR(100) NOT NULL, "
                + "ano INT NOT NULL, "
                + "km_atual DOUBLE NOT NULL DEFAULT 0"
                + ")";

        String sqlPosto = "CREATE TABLE IF NOT EXISTS postos ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "veiculo_placa VARCHAR(20), "
                + "nome VARCHAR(100) NOT NULL, "
                + "localizacao VARCHAR(150)"
                + ")";

        String sqlAbastecimento = "CREATE TABLE IF NOT EXISTS abastecimentos ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "veiculo_placa VARCHAR(20) NOT NULL, "
                + "posto_id INTEGER, "
                + "data_abastecimento DATE NOT NULL, "
                + "tipo_combustivel VARCHAR(30) NOT NULL, "
                + "km_inicial DOUBLE NOT NULL DEFAULT 0, "
                + "km_final DOUBLE NOT NULL DEFAULT 0, "
                + "preco_litro DOUBLE NOT NULL DEFAULT 0, "
                + "preco_pago DOUBLE NOT NULL, "
                + "quantidade_litros DOUBLE NOT NULL, "
                + "distancia_percorrida DOUBLE NOT NULL, "
                + "media_por_litro DOUBLE NOT NULL, "
                + "custo_por_km DOUBLE NOT NULL DEFAULT 0, "
                + "dias_desde_ultimo INT NOT NULL DEFAULT 0, "
                + "FOREIGN KEY (veiculo_placa) REFERENCES veiculos(placa), "
                + "FOREIGN KEY (posto_id) REFERENCES postos(id)"
                + ")";

        try (Connection conn = ConexaoSQLite.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlVeiculo);
            stmt.execute(sqlPosto);
            stmt.execute(sqlAbastecimento);

            migrarColunaSeNaoExistir(stmt, "veiculos", "km_atual DOUBLE NOT NULL DEFAULT 0");
            migrarColunaSeNaoExistir(stmt, "abastecimentos", "km_inicial DOUBLE NOT NULL DEFAULT 0");
            migrarColunaSeNaoExistir(stmt, "abastecimentos", "km_final DOUBLE NOT NULL DEFAULT 0");
            migrarColunaSeNaoExistir(stmt, "abastecimentos", "preco_litro DOUBLE NOT NULL DEFAULT 0");
            migrarColunaSeNaoExistir(stmt, "abastecimentos", "custo_por_km DOUBLE NOT NULL DEFAULT 0");
            migrarColunaSeNaoExistir(stmt, "abastecimentos", "dias_desde_ultimo INT NOT NULL DEFAULT 0");
        }
    }

    private void migrarColunaSeNaoExistir(Statement stmt, String tabela, String definicaoColuna) {
        String sql = "ALTER TABLE " + tabela + " ADD COLUMN " + definicaoColuna;
        try {
            stmt.execute(sql);
        } catch (SQLException ex) {
            String msg = ex.getMessage() != null ? ex.getMessage().toLowerCase(Locale.ROOT) : "";
            if (!msg.contains("duplicate column") && !msg.contains("already exists")) {
                // Ignora apenas conflito de coluna já existente em bancos antigos
            }
        }
    }

    /**
     * Insere um novo veículo no banco de dados com seu KM atual inicial.
     *
     * @param veiculo entidade preenchida com placa, modelo, ano e kmAtual
     * @throws SQLException se houver falha na persistência
     */
    public void inserir(Veiculo veiculo) throws SQLException {
        inicializarTabelas();
        String sql = "INSERT INTO veiculos (placa, modelo, ano, km_atual) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, veiculo.getPlacaDoCarro().trim().toUpperCase(Locale.ROOT));
            stmt.setString(2, veiculo.getModeloDoCarro().trim());
            stmt.setInt(3, veiculo.getAnoDoCarro());
            stmt.setDouble(4, Math.max(0.0, veiculo.getKmAtual()));
            stmt.executeUpdate();
        }
    }

    /**
     * Lista todos os veículos cadastrados ordenados pela placa.
     *
     * @return lista de {@link Veiculo}
     * @throws SQLException se ocorrer erro na consulta
     */
    public List<Veiculo> listarTodos() throws SQLException {
        String sql = "SELECT placa, modelo, ano, COALESCE(km_atual, 0) AS km_atual FROM veiculos ORDER BY placa";
        List<Veiculo> lista = new ArrayList<>();
        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Veiculo v = new Veiculo(
                        rs.getString("placa"),
                        rs.getString("modelo"),
                        rs.getInt("ano")
                );
                v.setKmAtual(rs.getDouble("km_atual"));
                lista.add(v);
            }
        }
        return lista;
    }

    /**
     * Atualiza o KM atual do veículo usando uma conexão já aberta
     * (ideal para participar da mesma transação do registro de abastecimento).
     */
    public void atualizarKmAtual(Connection conn, String placa, double kmAtual) throws SQLException {
        if (placa == null || placa.trim().isEmpty() || kmAtual < 0) {
            return;
        }
        String sql = "UPDATE veiculos SET km_atual = ? WHERE placa = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, kmAtual);
            stmt.setString(2, placa.trim().toUpperCase(Locale.ROOT));
            stmt.executeUpdate();
        }
    }

    /**
     * Atualiza o KM atual do veículo em conexão própria.
     */
    public void atualizarKmAtual(String placa, double kmAtual) throws SQLException {
        try (Connection conn = ConexaoSQLite.getConnection()) {
            atualizarKmAtual(conn, placa, kmAtual);
        }
    }
}