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
        String sql = "INSERT INTO postos (veiculo_placa, nome, localizacao) VALUES (?, ?, ?)";
        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String placa = posto.getVeiculoPlacaDoCarro();
            if (placa == null || placa.trim().isEmpty()) {
                stmt.setNull(1, Types.VARCHAR);
            } else {
                stmt.setString(1, placa.trim().toUpperCase());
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
        String sql = "SELECT id, veiculo_placa, nome, localizacao FROM postos ORDER BY nome";
        List<Posto> lista = new ArrayList<>();
        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Posto p = new Posto();
                p.setId(rs.getInt("id"));
                p.setVeiculoPlacaDoCarro(rs.getString("veiculo_placa"));
                p.setNome(rs.getString("nome"));
                p.setLocalizacao(rs.getString("localizacao"));
                lista.add(p);
            }
        }
        return lista;
    }
}