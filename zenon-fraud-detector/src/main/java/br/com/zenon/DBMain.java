package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;

import static br.com.zenon.TransactionType.CASH_OUT;
import static br.com.zenon.TransactionType.PAYMENT;

public class DBMain {
    void main() {
        ConnectionFactory.getConnection();

        IO.println("Conexao com o BD criada! :)");

        var repository = new TransactionSQLRepository();

//        repository.findByOriginName("C1000001").ifPresentOrElse(IO::println, () -> IO.println("Origin name nao encontrado"));
//        repository.findByOriginName("C1234").ifPresentOrElse(IO::println, () -> IO.println("Origin name nao encontrado"));


//        Transaction t1 = new Transaction(1, PAYMENT, new BigDecimal("9838.64"),
//                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
//                new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
//                false,
//                false
//        );
//
//        Transaction t2 = new Transaction(743, CASH_OUT, new BigDecimal("850002.52"),
//                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
//                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
//                true,
//                false
//        );
//
//        repository.save(t1);
//        repository.save(t2);

        TransactionIngestor transactionIngestor = new TransactionIngestor();
        List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");

        long startTimeSave = System.nanoTime();
        IO.println("Iniciando injestao do bd");

        transactions.forEach(repository::save);

        long endTimeSave = System.nanoTime();

        IO.println("Tempo de busca - List (ms) " + (endTimeSave - startTimeSave) / 1_000_000.0);

    }
}
