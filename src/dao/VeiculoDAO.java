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
        String sqlVeiculo = """
            CREATE TABLE IF NOT EXISTS Veiculo (
                placaDoCarro TEXT PRIMARY KEY,
                modeloDoCarro TEXT NOT NULL,
                anoDoCarro INTEGER NOT NULL
            );
            """;

        String sqlPosto = """
            CREATE TABLE IF NOT EXISTS Posto (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                veiculo_placaDoCarro TEXT,
                nome TEXT NOT NULL,
                localizacao TEXT,
                FOREIGN KEY (veiculo_placaDoCarro) REFERENCES Veiculo(placaDoCarro)
            );
            """;

        String sqlAbastecimento = """
            CREATE TABLE IF NOT EXISTS Abastecimento (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                veiculo_placaDoCarro TEXT NOT NULL,
                posto_id INTEGER,
                dataDeAbastecimento TEXT NOT NULL,
                tipoCombustivel TEXT NOT NULL,
                precoPago REAL NOT NULL,
                quantidadeDeLitros REAL NOT NULL,
                distanciaPercorrida REAL NOT NULL,
                mediaPorLitro REAL NOT NULL,
                FOREIGN KEY (veiculo_placaDoCarro) REFERENCES Veiculo(placaDoCarro),
                FOREIGN KEY (posto_id) REFERENCES Posto(id)
            );
            """;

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
        String sql = "INSERT INTO Veiculo (placaDoCarro, modeloDoCarro, anoDoCarro) VALUES (?, ?, ?)";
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
        String sql = "SELECT placaDoCarro, modeloDoCarro, anoDoCarro FROM Veiculo ORDER BY placaDoCarro";
        List<Veiculo> lista = new ArrayList<>();
        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Veiculo(
                    rs.getString("placaDoCarro"),
                    rs.getString("modeloDoCarro"),
                    rs.getInt("anoDoCarro")
                ));
            }
        }
        return lista;
    }
}