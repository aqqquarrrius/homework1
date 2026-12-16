package org.example;

import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.model.User;
import org.example.analytics.AnalyticsService;
import org.example.account.BankService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        User user = new User("user1", "John Doe");

        BankService bankService = new BankService();
        AnalyticsService analyticsService = new AnalyticsService();

        BankAccount acc1 = bankService.createAccount(user, "ACC123");
        BankAccount acc2 = bankService.createAccount(user, "ACC456");

        acc1.deposit(new BigDecimal("50000"));
        acc2.deposit(new BigDecimal("30000"));

        Transaction payment1 = Transaction.builder()
            .id(UUID.randomUUID().toString())
            .amount(new BigDecimal("5000"))
            .type(TransactionType.PAYMENT)
            .category("Food")
            .date(LocalDateTime.now())
            .sourceAccount(acc1)
            .build();

        Transaction payment2 = Transaction.builder()
            .id(UUID.randomUUID().toString())
            .amount(new BigDecimal("15000"))
            .type(TransactionType.PAYMENT)
            .category("Shopping")
            .date(LocalDateTime.now())
            .sourceAccount(acc1)
            .build();

        Transaction payment3 = Transaction.builder()
            .id(UUID.randomUUID().toString())
            .amount(new BigDecimal("25000"))
            .type(TransactionType.PAYMENT)
            .category("Travel")
            .date(LocalDateTime.now())
            .sourceAccount(acc2)
            .build();

        acc1.addTransaction(payment1);
        acc1.addTransaction(payment2);
        acc2.addTransaction(payment3);

        bankService.transfer(acc1, acc2, new BigDecimal("500"));

        acc1.withdraw(new BigDecimal("1000"));

//        analyticsService.analyzePerformance(user);

        List<Transaction> filteredTransactions = analyticsService.filterTransactions(user,
            transaction -> transaction.getAmount().compareTo(new BigDecimal("10000"))> 0
        && transaction.getType() == TransactionType.PAYMENT);
        System.out.println(filteredTransactions);

        List<String> transformedTransactions = analyticsService.transformTransactions(user,
            transaction -> "Категория: " + transaction.getCategory()
                + ", сумма: " + transaction.getAmount());
        System.out.println(transformedTransactions);

        analyticsService.processTransactions(user,
            transaction -> System.out.println("Транзакция: " + transaction.getCategory()
                + ", сумма: " + transaction.getAmount()));

        List<Transaction> createdTransactionList =
            analyticsService.createTransactionList(ArrayList::new);
        System.out.println(createdTransactionList);

        List<Transaction> anotherList = new ArrayList<>();
        anotherList.add(payment1);
        anotherList.add(payment2);
        List<Transaction> mergedTransactionLists = analyticsService.mergeTransactionLists(anotherList, filteredTransactions,
            (list1, list2) -> {
            List<Transaction> result = new ArrayList<>(list1);
            result.addAll(list2);
            return result;
            }
        );
        System.out.println(mergedTransactionLists);
    }
}