package dao;

import config.ConexaoSQLite;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import model.Abastecimento;

/**
 * DAO de abastecimentos compatível com Java 8 e SQLite,
 * espelhando os cálculos e colunas da planilha de controle
 * com encadeamento automático de KM inicial / KM final.
 *
 * @author Cleiton Reis
 */
public class AbastecimentoDAO {

    private static final String[] MESES_PT = {
        "", "JANEIRO", "FEVEREIRO", "MARÇO", "ABRIL", "MAIO", "JUNHO",
        "JULHO", "AGOSTO", "SETEMBRO", "OUTUBRO", "NOVEMBRO", "DEZEMBRO"
    };

    private final VeiculoDAO veiculoDAO = new VeiculoDAO();

    public double calcularLitrosPorValor(double valorAbastecido, double precoLitro) {
        if (precoLitro <= 0 || valorAbastecido <= 0) {
            return 0.0;
        }
        return valorAbastecido / precoLitro;
    }

    public double calcularMedia(double distanciaPercorrida, double quantidadeDeLitros) {
        if (quantidadeDeLitros <= 0 || distanciaPercorrida <= 0) {
            return 0.0;
        }
        return distanciaPercorrida / quantidadeDeLitros;
    }

    public double calcularCustoPorKm(double custoTotal, double distanciaPercorrida) {
        if (distanciaPercorrida <= 0 || custoTotal <= 0) {
            return 0.0;
        }
        return custoTotal / distanciaPercorrida;
    }

    private void garantirColunasPlanilha(Connection conn) {
        String[] alters = {
            "ALTER TABLE abastecimentos ADD COLUMN km_inicial DOUBLE NOT NULL DEFAULT 0",
            "ALTER TABLE abastecimentos ADD COLUMN km_final DOUBLE NOT NULL DEFAULT 0",
            "ALTER TABLE abastecimentos ADD COLUMN preco_litro DOUBLE NOT NULL DEFAULT 0",
            "ALTER TABLE abastecimentos ADD COLUMN custo_por_km DOUBLE NOT NULL DEFAULT 0",
            "ALTER TABLE abastecimentos ADD COLUMN dias_desde_ultimo INT NOT NULL DEFAULT 0"
        };

        for (String sql : alters) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
            } catch (SQLException ex) {
                String msg = ex.getMessage() != null ? ex.getMessage().toLowerCase(Locale.ROOT) : "";
                if (!msg.contains("duplicate column") && !msg.contains("already exists")) {
                    // Ignora apenas coluna já existente em bases criadas anteriormente
                }
            }
        }
    }

    /**
     * Retorna o KM inicial sugerido para o próximo abastecimento do veículo:
     * 1) Último km_final registrado (> 0) nos abastecimentos;
     * 2) Se não houver, o km_atual cadastrado na tabela veiculos.
     */
    public double buscarKmInicialSugerido(String placa) throws SQLException {
        if (placa == null || placa.trim().isEmpty()) {
            return 0.0;
        }
        String placaLimpa = placa.trim().toUpperCase(Locale.ROOT);

        try (Connection conn = ConexaoSQLite.getConnection()) {
            garantirColunasPlanilha(conn);

            String sqlUltimo = "SELECT km_final FROM abastecimentos "
                    + "WHERE UPPER(veiculo_placa) = ? AND km_final > 0 "
                    + "ORDER BY data_abastecimento DESC, id DESC LIMIT 1";
            try (PreparedStatement stmt = conn.prepareStatement(sqlUltimo)) {
                stmt.setString(1, placaLimpa);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getDouble("km_final");
                    }
                }
            }

            String sqlVeiculo = "SELECT COALESCE(km_atual, 0) AS km_atual "
                    + "FROM veiculos WHERE UPPER(placa) = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlVeiculo)) {
                stmt.setString(1, placaLimpa);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getDouble("km_atual");
                    }
                }
            }
        }
        return 0.0;
    }

    /**
     * Busca o último abastecimento ainda em aberto (km_final <= 0) do veículo.
     * Retorna array: [0] km_inicial, [1] quantidade_litros, [2] preco_pago.
     */
    public double[] buscarUltimoAbastecimentoAberto(String placa) throws SQLException {
        if (placa == null || placa.trim().isEmpty()) {
            return null;
        }
        String placaLimpa = placa.trim().toUpperCase(Locale.ROOT);
        String sql = "SELECT km_inicial, quantidade_litros, preco_pago "
                + "FROM abastecimentos "
                + "WHERE UPPER(veiculo_placa) = ? AND (km_final IS NULL OR km_final <= 0) "
                + "ORDER BY data_abastecimento DESC, id DESC LIMIT 1";

        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, placaLimpa);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new double[]{
                        rs.getDouble("km_inicial"),
                        rs.getDouble("quantidade_litros"),
                        rs.getDouble("preco_pago")
                    };
                }
            }
        }
        return null;
    }

    /**
     * Busca a última média por litro já consolidada (km_final > 0) do veículo.
     */
    public double buscarUltimaMediaConsolidada(String placa) throws SQLException {
        if (placa == null || placa.trim().isEmpty()) {
            return 0.0;
        }
        String placaLimpa = placa.trim().toUpperCase(Locale.ROOT);
        String sql = "SELECT media_por_litro "
                + "FROM abastecimentos "
                + "WHERE UPPER(veiculo_placa) = ? AND km_final > 0 AND media_por_litro > 0 "
                + "ORDER BY data_abastecimento DESC, id DESC LIMIT 1";

        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, placaLimpa);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("media_por_litro");
                }
            }
        }
        return 0.0;
    }

    private Date buscarUltimaDataAbastecimento(Connection conn, String placa) throws SQLException {
        String sql = "SELECT data_abastecimento FROM abastecimentos "
                + "WHERE UPPER(veiculo_placa) = ? "
                + "ORDER BY data_abastecimento DESC, id DESC LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, placa);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String raw = rs.getString("data_abastecimento");
                    java.util.Date parsed = parseDataSqlite(raw);
                    if (parsed != null) {
                        return new Date(parsed.getTime());
                    }
                    return rs.getDate("data_abastecimento");
                }
            }
        }
        return null;
    }

    private int calcularDiasEntre(Date anterior, Date atual) {
        if (anterior == null || atual == null) {
            return 0;
        }
        long diffMillis = atual.getTime() - anterior.getTime();
        if (diffMillis <= 0) {
            return 0;
        }
        return (int) TimeUnit.MILLISECONDS.toDays(diffMillis);
    }

    /**
     * Fecha o último abastecimento aberto (km_final <= 0) do veículo usando
     * o kmInicial do novo abastecimento, recalculando distância, média e custo/km.
     */
    private void fecharAbastecimentoAnteriorSeAberto(Connection conn, String placa, double kmFechamento)
            throws SQLException {
        if (kmFechamento <= 0) {
            return;
        }

        String sqlBusca = "SELECT id, km_inicial, preco_pago, quantidade_litros "
                + "FROM abastecimentos "
                + "WHERE UPPER(veiculo_placa) = ? AND (km_final IS NULL OR km_final <= 0) "
                + "ORDER BY data_abastecimento DESC, id DESC LIMIT 1";

        int idAnterior = -1;
        double kmInicialAnt = 0;
        double precoPagoAnt = 0;
        double litrosAnt = 0;

        try (PreparedStatement stmt = conn.prepareStatement(sqlBusca)) {
            stmt.setString(1, placa);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    idAnterior = rs.getInt("id");
                    kmInicialAnt = rs.getDouble("km_inicial");
                    precoPagoAnt = rs.getDouble("preco_pago");
                    litrosAnt = rs.getDouble("quantidade_litros");
                }
            }
        }

        if (idAnterior <= 0 || kmFechamento < kmInicialAnt) {
            return;
        }

        double distanciaAnt = kmFechamento - kmInicialAnt;
        double mediaAnt = calcularMedia(distanciaAnt, litrosAnt);
        double custoKmAnt = calcularCustoPorKm(precoPagoAnt, distanciaAnt);

        String sqlUpdate = "UPDATE abastecimentos SET "
                + "km_final = ?, "
                + "distancia_percorrida = ?, "
                + "media_por_litro = ?, "
                + "custo_por_km = ? "
                + "WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sqlUpdate)) {
            stmt.setDouble(1, kmFechamento);
            stmt.setDouble(2, distanciaAnt);
            stmt.setDouble(3, mediaAnt);
            stmt.setDouble(4, custoKmAnt);
            stmt.setInt(5, idAnterior);
            stmt.executeUpdate();
        }
    }

    public void inserir(Abastecimento ab) throws SQLException {
        String placa = ab.getVeiculoPlacaDoCarro().trim().toUpperCase(Locale.ROOT);
        double valorTotal = ab.getPrecoPago();
        double precoLitro = ab.getPrecoLitro();
        double litros = ab.getQuantidadeDeLitros();
        double kmInicial = ab.getKmInicial();
        double kmFinal = ab.getKmFinal();

        if (precoLitro > 0 && valorTotal > 0) {
            litros = calcularLitrosPorValor(valorTotal, precoLitro);
        }

        double distancia = 0.0;
        if (kmFinal > 0 && kmFinal >= kmInicial) {
            distancia = kmFinal - kmInicial;
        } else {
            distancia = Math.max(0.0, ab.getDistanciaPercorrida());
        }

        double media = calcularMedia(distancia, litros);
        double custoPorKm = calcularCustoPorKm(valorTotal, distancia);
        ab.setQuantidadeDeLitros(litros);
        ab.setDistanciaPercorrida(distancia);
        ab.setMediaPorLitro(media);
        ab.setCustoPorKm(custoPorKm);

        Date dataAtual = new Date(ab.getDataDeAbastecimento().getTime());

        String sqlInsert = "INSERT INTO abastecimentos ("
                + "veiculo_placa, posto_id, data_abastecimento, tipo_combustivel, "
                + "km_inicial, km_final, preco_litro, preco_pago, quantidade_litros, "
                + "distancia_percorrida, media_por_litro, custo_por_km, dias_desde_ultimo"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoSQLite.getConnection()) {
            garantirColunasPlanilha(conn);
            boolean autoCommitAnterior = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                Date dataAnterior = buscarUltimaDataAbastecimento(conn, placa);
                int dias = calcularDiasEntre(dataAnterior, dataAtual);

                fecharAbastecimentoAnteriorSeAberto(conn, placa, kmInicial);

                try (PreparedStatement stmt = conn.prepareStatement(sqlInsert)) {
                    stmt.setString(1, placa);
                    if (ab.getPostoId() != null) {
                        stmt.setInt(2, ab.getPostoId());
                    } else {
                        stmt.setNull(2, Types.INTEGER);
                    }
                    stmt.setDate(3, dataAtual);
                    stmt.setString(4, ab.getTipoCombustivel());
                    stmt.setDouble(5, kmInicial);
                    stmt.setDouble(6, kmFinal);
                    stmt.setDouble(7, precoLitro);
                    stmt.setDouble(8, valorTotal);
                    stmt.setDouble(9, litros);
                    stmt.setDouble(10, distancia);
                    stmt.setDouble(11, media);
                    stmt.setDouble(12, custoPorKm);
                    stmt.setInt(13, dias);
                    stmt.executeUpdate();
                }

                double novoKmAtual = Math.max(kmInicial, kmFinal);
                if (novoKmAtual > 0) {
                    veiculoDAO.atualizarKmAtual(conn, placa, novoKmAtual);
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(autoCommitAnterior);
            }
        }
    }

    /**
     * Retorna as linhas no formato da listagem (12 colunas):
     * DATA | POSTO | COMBUSTÍVEL | KM INICIAL | KM FINAL | KM RODADOS | LITRO |
     * CUSTO TOTAL | CUSTO/LITRO | KM/LITRO | CUSTO/KM | DIAS
     */
    public List<Object[]> listarRelatorio() throws SQLException {
        String sql = "SELECT "
                + "a.data_abastecimento, "
                + "COALESCE(p.nome, '') AS posto, "
                + "a.tipo_combustivel, "
                + "COALESCE(a.km_inicial, 0) AS km_inicial, "
                + "COALESCE(a.km_final, 0) AS km_final, "
                + "COALESCE(a.distancia_percorrida, 0) AS km_rodados, "
                + "COALESCE(a.quantidade_litros, 0) AS litros, "
                + "COALESCE(a.preco_pago, 0) AS custo_total, "
                + "COALESCE(a.preco_litro, 0) AS preco_litro, "
                + "COALESCE(a.media_por_litro, 0) AS km_por_litro, "
                + "COALESCE(a.custo_por_km, 0) AS custo_por_km, "
                + "COALESCE(a.dias_desde_ultimo, 0) AS dias "
                + "FROM abastecimentos a "
                + "LEFT JOIN postos p ON p.id = a.posto_id "
                + "ORDER BY a.data_abastecimento DESC, a.id DESC";

        List<Object[]> linhas = new ArrayList<>();
        try (Connection conn = ConexaoSQLite.getConnection()) {
            garantirColunasPlanilha(conn);

            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String dataStr = rs.getString("data_abastecimento");

                    double kmInicial = rs.getDouble("km_inicial");
                    double kmFinal = rs.getDouble("km_final");
                    double kmRodados = rs.getDouble("km_rodados");
                    double custoTotal = rs.getDouble("custo_total");
                    double litros = rs.getDouble("litros");
                    double precoLitro = rs.getDouble("preco_litro");
                    if (precoLitro <= 0 && litros > 0) {
                        precoLitro = custoTotal / litros;
                    }

                    double kmPorLitro = rs.getDouble("km_por_litro");
                    double custoPorKm = rs.getDouble("custo_por_km");
                    if (custoPorKm <= 0 && kmRodados > 0) {
                        custoPorKm = custoTotal / kmRodados;
                    }

                    String kmFinalStr = kmFinal > 0 ? String.format(Locale.US, "%.0f", kmFinal) : "";
                    String kmRodadosStr = kmRodados > 0 ? String.format(Locale.US, "%.0f", kmRodados) : "";
                    String kmPorLitroStr = kmPorLitro > 0 ? String.format("%.3f", kmPorLitro) : "";
                    String custoPorKmStr = custoPorKm > 0 ? String.format("R$ %.2f", custoPorKm) : "";

                    linhas.add(new Object[]{
                        formatarDataBr(dataStr),
                        rs.getString("posto"),
                        rs.getString("tipo_combustivel"),
                        String.format(Locale.US, "%.0f", kmInicial),
                        kmFinalStr,
                        kmRodadosStr,
                        String.format("%.3f", litros),
                        String.format("R$ %.2f", custoTotal),
                        String.format("R$ %.2f", precoLitro),
                        kmPorLitroStr,
                        custoPorKmStr,
                        rs.getInt("dias")
                    });
                }
            }
        }
        return linhas;
    }

    private java.util.Date parseDataSqlite(String valor) {
        if (valor == null) {
            return null;
        }
        String s = valor.trim();
        if (s.isEmpty()) {
            return null;
        }
        if (s.matches("-?\\d+")) {
            try {
                return new java.util.Date(Long.parseLong(s));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        String[] formatos = {"yyyy-MM-dd", "dd/MM/yyyy"};
        for (String formato : formatos) {
            try {
                String base = "yyyy-MM-dd".equals(formato) && s.length() >= 10 ? s.substring(0, 10) : s;
                return new SimpleDateFormat(formato).parse(base);
            } catch (ParseException e) {
                // tenta o próximo formato
            }
        }
        return null;
    }

    private String formatarDataBr(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return "";
        }
        java.util.Date d = parseDataSqlite(valor);
        return d != null ? new SimpleDateFormat("dd/MM/yyyy").format(d) : valor;
    }

    public String[] extrairMesAno(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return new String[]{"", ""};
        }
        java.util.Date d = parseDataSqlite(valor);
        if (d == null) {
            return new String[]{"", ""};
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(d);
        int mes = cal.get(Calendar.MONTH) + 1;
        int ano = cal.get(Calendar.YEAR);
        String nomeMes = (mes >= 1 && mes <= 12) ? MESES_PT[mes] : "";
        return new String[]{nomeMes, String.valueOf(ano)};
    }
    
    private String normalizarPlaca(String placa) {
        if (placa == null) {
            return "";
        }
        return placa.trim().toUpperCase(Locale.ROOT).replace("+", "-");
    }

    /**
     * Busca o último abastecimento do veículo com litros > 0 para calcular
     * prévia a partir do histórico guardado no banco.
     * Retorna: [0] km_inicial, [1] km_final, [2] quantidade_litros, [3] preco_pago, [4] media_por_litro.
     */
    public double[] buscarUltimoAbastecimentoReferencia(String placa) throws SQLException {
        String placaNorm = normalizarPlaca(placa);
        if (placaNorm.isEmpty()) {
            return null;
        }
        String sql = "SELECT km_inicial, km_final, quantidade_litros, preco_pago, media_por_litro "
                + "FROM abastecimentos "
                + "WHERE REPLACE(UPPER(veiculo_placa), '+', '-') = ? "
                + "ORDER BY data_abastecimento DESC, id DESC LIMIT 1";

        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, placaNorm);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new double[]{
                        rs.getDouble("km_inicial"),
                        rs.getDouble("km_final"),
                        rs.getDouble("quantidade_litros"),
                        rs.getDouble("preco_pago"),
                        rs.getDouble("media_por_litro")
                    };
                }
            }
        }
        return null;
    }
}