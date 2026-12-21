package dao;

import config.ConexaoSQLite;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Abastecimento;

/**
 * DAO de abastecimentos compatível com Java 8 e SQLite.
 *
 * @author Cleiton Reis
 */
public class AbastecimentoDAO {

    public double calcularMedia(double distanciaPercorrida, double quantidadeDeLitros) {
        if (quantidadeDeLitros <= 0) {
            return 0.0;
        }
        return distanciaPercorrida / quantidadeDeLitros;
    }

    public void inserir(Abastecimento ab) throws SQLException {
        double media = calcularMedia(ab.getDistanciaPercorrida(), ab.getQuantidadeDeLitros());
        ab.setMediaPorLitro(media);

        String sql = "INSERT INTO abastecimentos ("
                + "veiculo_placa, posto_id, data_abastecimento, tipo_combustivel, "
                + "preco_pago, quantidade_litros, distancia_percorrida, media_por_litro"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ab.getVeiculoPlacaDoCarro());
            if (ab.getPostoId() != null) {
                stmt.setInt(2, ab.getPostoId());
            } else {
                stmt.setNull(2, java.sql.Types.INTEGER);
            }
            stmt.setDate(3, new Date(ab.getDataDeAbastecimento().getTime()));
            stmt.setString(4, ab.getTipoCombustivel());
            stmt.setDouble(5, ab.getPrecoPago());
            stmt.setDouble(6, ab.getQuantidadeDeLitros());
            stmt.setDouble(7, ab.getDistanciaPercorrida());
            stmt.setDouble(8, media);
            stmt.executeUpdate();
        }
    }

    public List<Object[]> listarRelatorio() throws SQLException {
        String sql = "SELECT "
                + "v.placa AS placaDoCarro, "
                + "v.modelo AS modeloDoCarro, "
                + "v.ano AS anoDoCarro, "
                + "COALESCE(p.nome, '') AS posto, "
                + "a.data_abastecimento AS dataDeAbastecimento, "
                + "a.tipo_combustivel AS tipoCombustivel, "
                + "a.preco_pago AS precoPago, "
                + "a.quantidade_litros AS quantidadeDeLitros, "
                + "a.distancia_percorrida AS distanciaPercorrida, "
                + "a.media_por_litro AS mediaPorLitro "
                + "FROM abastecimentos a "
                + "INNER JOIN veiculos v ON v.placa = a.veiculo_placa "
                + "LEFT JOIN postos p ON p.id = a.posto_id "
                + "ORDER BY a.id DESC";

        List<Object[]> linhas = new ArrayList<>();
        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                linhas.add(new Object[]{
                    rs.getString("placaDoCarro"),
                    rs.getString("modeloDoCarro"),
                    rs.getInt("anoDoCarro"),
                    rs.getString("posto"),
                    rs.getString("dataDeAbastecimento"),
                    rs.getString("tipoCombustivel"),
                    String.format("%.2f", rs.getDouble("precoPago")),
                    String.format("%.2f", rs.getDouble("quantidadeDeLitros")),
                    String.format("%.2f", rs.getDouble("distanciaPercorrida")),
                    String.format("%.2f", rs.getDouble("mediaPorLitro"))
                });
            }
        }
        return linhas;
    }
}