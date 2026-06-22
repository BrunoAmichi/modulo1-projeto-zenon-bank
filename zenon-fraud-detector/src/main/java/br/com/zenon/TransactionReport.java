package br.com.zenon;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {

    public static final Statistics ZERO = new Statistics(0, 0, BigDecimal.ZERO);

    private record ReportTransaction(BigDecimal amount, boolean isFraud){
    }

    public record Statistics(long totalTransaction, long totalFrauds, BigDecimal totalAmount){

        private Statistics addReportTransaction( ReportTransaction rt) {
            return new Statistics(
                    totalTransaction + 1,
                    totalFrauds + (rt.isFraud ? 1 : 0),
                    totalAmount.add(rt.amount));
        }

        private Statistics add(Statistics other){
            return new Statistics( totalTransaction + other.totalTransaction,
                    totalFrauds + other.totalFrauds,
                    totalAmount.add(other.totalAmount));
        }
    }


    public Statistics generateReport(String filename) {
        Path path = Path.of(filename);
        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .skip(1)
                    .map(this::parseTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .reduce(
                            ZERO, Statistics::addReportTransaction, Statistics::add);
        } catch (Exception ex) {
            throw new RuntimeException("Erro ao ler o arquivo: " + filename, ex);

        }
    }


    private Optional<ReportTransaction> parseTransaction(String line) {
        try {
            String[] chunks = line.split(",");

            if (chunks[2] == null || chunks[2].trim().isEmpty()) throw new IllegalArgumentException("O valor amount nao pode ser nulo ou vazio");
            BigDecimal amount = new BigDecimal(chunks[2]);

            boolean isFraud = "1".equals(chunks[9]);

            return Optional.of(new ReportTransaction(amount,isFraud));
        }catch (Exception e){
            System.err.println("Erro ao fazer parse: " + line + "|" + e);
            return Optional.empty();
        }
    }
}
