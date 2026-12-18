package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gerencia a conexão JDBC com o banco de dados local SQLite.
 * Ativa o suporte a chaves estrangeiras (PRAGMA foreign_keys = ON)
 * a cada conexão aberta para preservar a integridade referencial.
 */
public class ConexaoSQLite {

    /** Caminho JDBC do arquivo local do banco SQLite na raiz do projeto. */
    private static final String URL = "jdbc:sqlite:controle_abastecimento.db";

    /**
     * Abre e retorna uma conexão ativa com o banco SQLite.
     *
     * @return instância de {@link Connection} configurada
     * @throws SQLException se ocorrer falha ao abrir a conexão ou executar o PRAGMA
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }
}