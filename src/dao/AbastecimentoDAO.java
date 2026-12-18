package dao;

import config.ConexaoSQLite;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import model.Abastecimento;

/**
 * Operações de acesso a dados (DAO) e cálculo de média para {@link Abastecimento}.
 */
public class AbastecimentoDAO {

    /** Formato ISO usado para armazenar datas em coluna TEXT no SQLite. */
    private static final SimpleDateFormat ISO_DATE = new SimpleDateFormat("yyyy-MM-dd");

    /**
     * Calcula a média de distância por litro.
     *
     * @param distancia distância percorrida
     * @param litros quantidade de litros abastecidos
     * @return média calculada ou {@code 0.0} se litros for menor ou igual a zero
     */
    public double calcularMedia(double distancia, double litros) {
        if (litros <= 0) {
            return 0.0;
        }
        return distancia / litros;
    }

    /**
     * Persiste um abastecimento calculando previamente {@code mediaPorLitro}.
     *
     * @param ab entidade de abastecimento preenchida
     * @throws SQLException se ocorrer erro na inserção
     */
    public void inserir(Abastecimento ab) throws SQLException {
        double media = calcularMedia(ab.getDistanciaPercorrida(), ab.getQuantidadeDeLitros());
        ab.setMediaPorLitro(media);

        String sql = """
            INSERT INTO Abastecimento (
                veiculo_placaDoCarro, posto_id, dataDeAbastecimento,
                tipoCombustivel, precoPago, quantidadeDeLitros,
                distanciaPercorrida, mediaPorLitro
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ab.getVeiculoPlacaDoCarro().trim().toUpperCase());
            if (ab.getPostoId() == null) {
                stmt.setNull(2, Types.INTEGER);
            } else {
                stmt.setInt(2, ab.getPostoId());
            }
            stmt.setString(3, ISO_DATE.format(ab.getDataDeAbastecimento()));
            stmt.setString(4, ab.getTipoCombustivel());
            stmt.setDouble(5, ab.getPrecoPago());
            stmt.setDouble(6, ab.getQuantidadeDeLitros());
            stmt.setDouble(7, ab.getDistanciaPercorrida());
            stmt.setDouble(8, media);
            stmt.executeUpdate();
        }
    }

    /**
     * Retorna linhas consolidadas de veículos, postos e abastecimentos para JTable.
     *
     * @return lista de linhas formatadas para exibição
     * @throws SQLException se ocorrer erro na consulta
     */
    public List<Object[]> listarRelatorio() throws SQLException {
        String sql = """
            SELECT v.placaDoCarro, v.modeloDoCarro, v.anoDoCarro,
                   COALESCE(p.nome, '-') AS posto,
                   a.dataDeAbastecimento, a.tipoCombustivel,
                   a.precoPago, a.quantidadeDeLitros,
                   a.distanciaPercorrida, a.mediaPorLitro
            FROM Abastecimento a
            JOIN Veiculo v ON v.placaDoCarro = a.veiculo_placaDoCarro
            LEFT JOIN Posto p ON p.id = a.posto_id
            ORDER BY a.dataDeAbastecimento DESC, a.id DESC
            """;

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