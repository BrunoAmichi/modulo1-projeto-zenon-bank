package br.com.zenon;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private ConnectionFactory(){}

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection("jdbc:postgresql://postgres.zenon.orb.local:5432/zenon_frauds?rewriteBatchedStatements=true", "zenon", "senha123");
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar ao BD", e);
        }
    }

}
