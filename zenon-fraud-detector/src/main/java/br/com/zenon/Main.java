package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class Main {

    void main(){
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
//        IO.println(t1);
//        IO.println(t2);
//
//        IO.println("------------------------------------");
//
        TransactionIngestor transactionIngestor = new TransactionIngestor();
        List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
//
//        transactions.stream().limit(10).forEach(IO::println);
//        IO.println(transactions.size());

//        IO.println("------------------------------------");
//
//        List<Transaction> transactionsBadData = transactionIngestor.read("data/arquivo_com_erros.csv");
//        IO.println(transactionsBadData.size());
//
//        transactionsBadData.forEach(IO::println);

        IO.println("------------------------------------");

        var fraudAnalyzer = new FraudAnalyzer(transactions);

        long totalFraudes = fraudAnalyzer.countFrauds();
        IO.println("Total de fraudes: " + totalFraudes);

        List<BigDecimal> highestValueFrauds = fraudAnalyzer.findHighestValueFraudsAmounts(3);
        IO.println("Top 3 fraudes de maior valor: ");
        highestValueFrauds.forEach(amount -> IO.println("- %.2f".formatted(amount)));

        List<String> suspiciousClients = fraudAnalyzer.findTopSuspiciousClients(5);
        IO.println("Top 5 clientes suspeitos: ");
        suspiciousClients.forEach(IO::println);


        BigDecimal totalFraudLoss = fraudAnalyzer.totalFraudLoss();
        IO.println("Prejuizo total: " + totalFraudLoss);

        Map<TransactionType, Long> fraudContByType = fraudAnalyzer.countFraudsByType();
        IO.println("Fraudes por tipo :");
        fraudContByType.forEach((type, count) -> IO.println("- %s: %d".formatted(type,count)));

        IO.println("------------------------------------");

 //       TransactionListRepository transactionListRepository = new TransactionListRepository(transactions);
//        String notFoundOriginName = "C12345";
//        transactionListRepository.findByOriginName(notFoundOriginName).ifPresentOrElse(IO::println, () -> IO.println("Origin name nao encontrado"));
//
//        String existingOriginName = "C1231006815";
//        transactionListRepository.findByOriginName(existingOriginName).ifPresentOrElse(IO::println, () -> IO.println("Origin name nao encontrado"));

        TransactionRepository transactionRepository;


        transactionRepository = new TransactionListRepository(transactions);

        long startTimeList = System.nanoTime();
        String lastExistingOriginName = "C1868032458";
        transactionRepository.findByOriginName(lastExistingOriginName).ifPresentOrElse(IO::println, () -> IO.println("Origin name nao encontrado"));
        long endTimeList = System.nanoTime();

        IO.println("Tempo de busca - List (ms) " + (endTimeList - startTimeList) / 1_000_000.0);



        transactionRepository = new TransactionMapRepository(transactions);
        startTimeList = System.nanoTime();
        transactionRepository.findByOriginName(lastExistingOriginName).ifPresentOrElse(IO::println, () -> IO.println("Origin name nao encontrado"));
        endTimeList = System.nanoTime();

        IO.println("Tempo de busca - Map (ms) " + (endTimeList - startTimeList) / 1_000_000.0);

    }
}
