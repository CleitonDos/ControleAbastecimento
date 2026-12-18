package dao;

import config.ConexaoSQLite;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Posto;

/**
 * Operações de acesso a dados (DAO) para a entidade {@link Posto}.
 */
public class PostoDAO {

    /**
     * Insere um novo posto de combustível no banco SQLite.
     *
     * @param posto dados do posto a cadastrar
     * @throws SQLException se ocorrer erro na inserção
     */
    public void inserir(Posto posto) throws SQLException {
        String sql = "INSERT INTO Posto (veiculo_placaDoCarro, nome, localizacao) VALUES (?, ?, ?)";
        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (posto.getVeiculoPlacaDoCarro() == null || posto.getVeiculoPlacaDoCarro().isBlank()) {
                stmt.setNull(1, Types.VARCHAR);
            } else {
                stmt.setString(1, posto.getVeiculoPlacaDoCarro().trim().toUpperCase());
            }
            stmt.setString(2, posto.getNome().trim());
            stmt.setString(3, posto.getLocalizacao());
            stmt.executeUpdate();
        }
    }

    /**
     * Lista todos os postos cadastrados ordenados por nome.
     *
     * @return lista de {@link Posto}
     * @throws SQLException se ocorrer erro na consulta
     */
    public List<Posto> listarTodos() throws SQLException {
        String sql = "SELECT id, veiculo_placaDoCarro, nome, localizacao FROM Posto ORDER BY nome";
        List<Posto> lista = new ArrayList<>();
        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Posto p = new Posto();
                p.setId(rs.getInt("id"));
                p.setVeiculoPlacaDoCarro(rs.getString("veiculo_placaDoCarro"));
                p.setNome(rs.getString("nome"));
                p.setLocalizacao(rs.getString("localizacao"));
                lista.add(p);
            }
        }
        return lista;
    }
}