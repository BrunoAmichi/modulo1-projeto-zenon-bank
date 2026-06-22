package br.com.zenon;

import br.com.zenon.TransactionReport.Statistics;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {

    void main(String[] args) {
        String language = (args.length >= 1 ? args[0] : "pt");
        Locale locale = Locale.of(language);

        NumberFormat integerInstance = NumberFormat.getIntegerInstance(locale);
        NumberFormat currencyInstance = DecimalFormat.getCurrencyInstance(locale);
        currencyInstance.setCurrency(Currency.getInstance("USD"));
        ResourceBundle resourceBundle = ResourceBundle.getBundle("report", locale);

        var transactionReport = new TransactionReport();
        Statistics statistics = transactionReport.generateReport("data/PS_20174392719_1491204439457_log.csv");

        String fmtTotalTransactions = integerInstance.format(statistics.totalTransaction());
        String fmtTotalFrauds = integerInstance.format(statistics.totalFrauds());
        String totalAmount = currencyInstance.format(statistics.totalAmount());

        String msgTotalTransactions = resourceBundle.getString("label.total.transactions");
        String msgTotalFrauds = resourceBundle.getString("label.total.frauds");
        String msgTotalAmount = resourceBundle.getString("label.total.amount");



        IO.println("""
                %s: %s
                %s: %s
                %s: %s
                """.formatted(
                        msgTotalTransactions,
                        fmtTotalTransactions,
                        msgTotalFrauds,
                        fmtTotalFrauds,
                        msgTotalAmount,
                        totalAmount));
    }
}
