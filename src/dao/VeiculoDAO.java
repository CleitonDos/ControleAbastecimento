package dao;

import config.ConexaoSQLite;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Veiculo;

/**
 * Operações de acesso a dados (DAO) para a entidade {@link Veiculo}
 * e inicialização do esquema base no banco SQLite.
 */
public class VeiculoDAO {

    /**
     * Cria as tabelas do sistema no SQLite se ainda não existirem.
     *
     * @throws SQLException se ocorrer erro ao executar o DDL
     */
    public void inicializarTabelas() throws SQLException {
        String sqlVeiculo = "CREATE TABLE IF NOT EXISTS veiculos ("
                + "placa VARCHAR(20) PRIMARY KEY, "
                + "modelo VARCHAR(100) NOT NULL, "
                + "ano INT NOT NULL"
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
                + "preco_pago DOUBLE NOT NULL, "
                + "quantidade_litros DOUBLE NOT NULL, "
                + "distancia_percorrida DOUBLE NOT NULL, "
                + "media_por_litro DOUBLE NOT NULL, "
                + "FOREIGN KEY (veiculo_placa) REFERENCES veiculos(placa), "
                + "FOREIGN KEY (posto_id) REFERENCES postos(id)"
                + ")";

        try (Connection conn = ConexaoSQLite.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlVeiculo);
            stmt.execute(sqlPosto);
            stmt.execute(sqlAbastecimento);
        }
    }

    /**
     * Insere um novo veículo no banco de dados.
     *
     * @param veiculo entidade preenchida com placa, modelo e ano
     * @throws SQLException se houver falha na persistência
     */
    public void inserir(Veiculo veiculo) throws SQLException {
        String sql = "INSERT INTO veiculos (placa, modelo, ano) VALUES (?, ?, ?)";
        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, veiculo.getPlacaDoCarro().trim().toUpperCase());
            stmt.setString(2, veiculo.getModeloDoCarro().trim());
            stmt.setInt(3, veiculo.getAnoDoCarro());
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
        String sql = "SELECT placa, modelo, ano FROM veiculos ORDER BY placa";
        List<Veiculo> lista = new ArrayList<>();
        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Veiculo(
                    rs.getString("placa"),
                    rs.getString("modelo"),
                    rs.getInt("ano")
                ));
            }
        }
        return lista;
    }
}