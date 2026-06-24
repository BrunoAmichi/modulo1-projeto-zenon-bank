package br.com.zenon;

import java.util.List;

public class IngestionMain {
    void main() {

        var repository = new TransactionSQLRepository();

        var transactionIngestor = new EfficientTransactionIngestor();

        long startTimeSave = System.nanoTime();

        transactionIngestor.readAsBatch("data/PS_20174392719_1491204439457_log.csv",
                repository::saveAll);

        long endTimeSave = System.nanoTime();

        IO.println("Tempo de injestao no BD - (ms) " + (endTimeSave - startTimeSave) / 1_000_000.0);
    }
}
