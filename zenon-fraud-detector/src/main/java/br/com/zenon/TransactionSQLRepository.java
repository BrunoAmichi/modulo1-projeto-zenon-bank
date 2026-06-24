package br.com.zenon;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository {

    public static final int JDBC_BATH_SIZE = 1_000;

    @Override
    public void save(Transaction transaction) {
        String sql = """
                INSERT INTO transactions
                (step, "type", amount, 
                name_origin, old_balance_origin, new_balance_origin, 
                name_recipient, old_balance_recipient, new_balance_recipient, 
                is_fraud, is_flagged_fraud)
                VALUES( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;


        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, transaction.step());
            ps.setString(2, transaction.type().name());
            ps.setBigDecimal(3, transaction.amount());

            ps.setString(4, transaction.origin().name());
            ps.setBigDecimal(5, transaction.origin().oldBalance());
            ps.setBigDecimal(6, transaction.origin().newBalance());

            ps.setString(7, transaction.recipient().name());
            ps.setBigDecimal(8, transaction.recipient().newBalance());
            ps.setBigDecimal(9, transaction.recipient().newBalance());

            ps.setBoolean(10, transaction.isFraud());
            ps.setBoolean(11, transaction.isFlaggedFraud());

            ps.execute();

        } catch (SQLException e) {
            throw new RuntimeException("Error ao salvar transacao", e);
        }
    }

    public void saveAll(List<Transaction> transactions) {
        String sql = """
                INSERT INTO transactions
                (step, "type", amount, 
                name_origin, old_balance_origin, new_balance_origin, 
                name_recipient, old_balance_recipient, new_balance_recipient, 
                is_fraud, is_flagged_fraud)
                VALUES( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);

            int count = 0;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Transaction transaction : transactions) {

                    ps.setInt(1, transaction.step());
                    ps.setString(2, transaction.type().name());
                    ps.setBigDecimal(3, transaction.amount());

                    ps.setString(4, transaction.origin().name());
                    ps.setBigDecimal(5, transaction.origin().oldBalance());
                    ps.setBigDecimal(6, transaction.origin().newBalance());

                    ps.setString(7, transaction.recipient().name());
                    ps.setBigDecimal(8, transaction.recipient().newBalance());
                    ps.setBigDecimal(9, transaction.recipient().newBalance());

                    ps.setBoolean(10, transaction.isFraud());
                    ps.setBoolean(11, transaction.isFlaggedFraud());

                    ps.addBatch();
                    count++;

                    if (count % JDBC_BATH_SIZE == 0) {
                        IO.println("EXECUTANDO batch JDBC...");
                        ps.executeBatch();
                        conn.commit();
                    }
                }

                IO.println("EXECUTANDO batch final JDBC...");

                ps.executeBatch();
                conn.commit();
                conn.setAutoCommit(true);

            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException("Error ao rodar rollback", ex);

                }
                throw new RuntimeException("Error ao salvar transacao", e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error na conexao com o BD", e);

        }
    }


    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        String sql = """
                SELECT id, step, "type", amount, name_origin, old_balance_origin, new_balance_origin, name_recipient, old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud
                FROM public.transactions
                WHERE name_origin = ?
                ORDER BY step
                LIMIT 1
                """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, originName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    IO.println(rs.getString("name_origin"));
                    Transaction transaction = mapResultSetToTransaction(rs);

                    return Optional.of(transaction);
                } else {
                    IO.println("Transaction nao encontrado para: " + originName);
                }

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


        return Optional.empty();
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) {
        try {
            int step = rs.getInt("step");
            TransactionType type = TransactionType.valueOf(rs.getString("type"));
            BigDecimal amount = rs.getBigDecimal("amount");

            String nameOrigin = rs.getString("name_origin");
            BigDecimal oldBalanceOrigin = rs.getBigDecimal("old_balance_origin");
            BigDecimal newBalanceOrigin = rs.getBigDecimal("new_balance_origin");

            String nameRecipient = rs.getString("name_recipient");
            BigDecimal oldBalanceRecipient = rs.getBigDecimal("old_balance_recipient");
            BigDecimal newBalanceRecipient = rs.getBigDecimal("new_balance_recipient");

            Boolean isFraud = rs.getBoolean("is_fraud");
            Boolean isFlaggedFraud = rs.getBoolean("is_flagged_fraud");


            TransactionCustomer origin = new TransactionCustomer(nameOrigin, oldBalanceOrigin, newBalanceOrigin);
            TransactionCustomer recipient = new TransactionCustomer(nameRecipient, oldBalanceRecipient, newBalanceRecipient);


            return new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


    }
}
