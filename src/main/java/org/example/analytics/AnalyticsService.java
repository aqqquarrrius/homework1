package org.example.analytics;

import org.example.logging.LogExecutionTime;
import org.example.model.TransactionType;
import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.model.User;
import org.example.logging.ExecutionTimeLogger;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class AnalyticsService {
    @LogExecutionTime
    public BigDecimal getMonthlySpendingByCategory(
        BankAccount bankAccount, String category) {
        Supplier<BigDecimal> action = () -> {
            if (bankAccount == null || category == null || category.isBlank()) {
                return BigDecimal.ZERO;
            }

            LocalDateTime now = LocalDateTime.now();
            LocalDateTime oneMonthAgo = now.minusMonths(1);
            List<Transaction> transactions = bankAccount.getTransactions();
            return transactions.stream()
                .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
                .filter(transaction -> Objects.equals(transaction.getCategory(), category))
                .filter(transaction -> !transaction.getDate().isBefore(oneMonthAgo) && !transaction.getDate().isAfter(now))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        };
        try {
            Method method = AnalyticsService.class.getMethod(
                "getMonthlySpendingByCategory", BankAccount.class, String.class);
            return new ExecutionTimeLogger().execute(method, action);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Не удалось найти метод аналитики", e);
        }
    }

    public Map<String, BigDecimal> getMonthlySpendingByCategories(User user, Set<String> categories) {
        if (user == null || categories == null || categories.isEmpty()) {
            return new HashMap<>();
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneMonthAgo = now.minusMonths(1);

        return user.getAccounts().stream()
            .flatMap(account -> account.getTransactions().stream())
            .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
            .filter(transaction -> categories.contains(transaction.getCategory()))
            .filter(transaction -> !transaction.getDate().isBefore(oneMonthAgo) && !transaction.getDate().isAfter(now))
            .collect(Collectors.groupingBy(
                Transaction::getCategory,
                Collectors.reducing(
                    BigDecimal.ZERO,
                    Transaction::getAmount,
                    BigDecimal::add
                )
            ));
    }

    public LinkedHashMap<String, List<Transaction>> getTransactionHistorySortedByAmount(User user) {
        if (user == null) {
            return new LinkedHashMap<>();
        }

        return user.getAccounts().stream()
            .flatMap(account -> account.getTransactions().stream())
            .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
            .collect(Collectors.groupingBy(
                Transaction::getCategory,
                LinkedHashMap::new,
                Collectors.collectingAndThen(
                    Collectors.toList(),
                    list -> {
                        list.sort(
                            Comparator.comparing(Transaction::getAmount).reversed()
                        );
                        return list;
                    }
                )
            ));
    }

    public List<Transaction> getLastNTransactions(User user, int n) {
        if (user == null || n <= 0) {
            return new ArrayList<>();
        }

        return user.getAccounts().stream()
            .flatMap(account -> account.getTransactions().stream())
            .sorted(Comparator.comparing(Transaction::getDate).reversed())
            .limit(n)
            .toList();
    }

    @LogExecutionTime
    public PriorityQueue<Transaction> getTopNLargestTransactions(User user, int n) {
        Supplier<PriorityQueue<Transaction>> action = () -> {
            if (user == null || n <= 0) {
                return new PriorityQueue<>();
            }
            return user.getAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
                .collect(
                    () -> new PriorityQueue<>(
                        Comparator.comparing(Transaction::getAmount)
                    ),
                    (queue, transaction) -> {
                        queue.add(transaction);

                        if (queue.size() > n) {
                            queue.poll();
                        }
                    },
                    (queue1, queue2) -> {
                        queue1.addAll(queue2);

                        while (queue1.size() > n) {
                            queue1.poll();
                        }
                    }
                );
        };
        try {
            Method method = AnalyticsService.class.getMethod(
                "getTopNLargestTransactions", User.class, int.class);
            return new ExecutionTimeLogger().execute(method, action);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Не удалось найти метод аналитики", e);
        }
    }

    public void analyzePerformance(User user) {
        if(user == null){
            throw new IllegalArgumentException("User cannot be null");
        }
        List<Transaction> transactions = user.getAccounts().stream()
            .flatMap(account -> account.getTransactions().stream())
            .toList();

        long start = System.nanoTime();
        long sequentialCount = transactions.stream()
            .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
            .count();
        long end = System.nanoTime();
        long sequentialTime = end - start;

        long start2 = System.nanoTime();
        List<Transaction> sequentialSorted = transactions.stream()
            .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
            .sorted(Comparator.comparing(Transaction::getAmount))
            .toList();
        long end2 = System.nanoTime();
        long sequentialSortTime = end2 - start2;

        long start3 = System.nanoTime();
        long transactionCount = transactions.stream()
            .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
            .filter(transaction -> transaction.getAmount().compareTo(new BigDecimal("10000"))> 0)
            .count();
        long end3 = System.nanoTime();
        long transactionCountTime = end3 - start3;


        long parallelStart = System.nanoTime();
        long parallelStreamCount = transactions.parallelStream()
            .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
            .count();
        long parallelEnd = System.nanoTime();
        long parallelStreamTime = parallelEnd - parallelStart;

        long parallelStart2 = System.nanoTime();
        List<Transaction> parallelSorted = transactions.parallelStream()
            .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
            .sorted(Comparator.comparing(Transaction::getAmount))
            .toList();
        long parallelEnd2 = System.nanoTime();
        long parallelSortTime = parallelEnd2 - parallelStart2;

        long parallelStart3 = System.nanoTime();
        long parallelTransactionCount = transactions.parallelStream()
            .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
            .filter(transaction -> transaction.getAmount().compareTo(new BigDecimal("10000"))> 0)
            .count();
        long parallelEnd3 = System.nanoTime();
        long parallelTransactionCountTime = parallelEnd3 - parallelStart3;

        if(sequentialCount != parallelStreamCount) {
            throw new IllegalStateException("Results are different");
        }
        if (!sequentialSorted.equals(parallelSorted)) {
            throw new IllegalStateException("Sorted results are different");
        }
        if (transactionCount != parallelTransactionCount) {
            throw new IllegalStateException("Transaction counts are different");
        }

        System.out.println("Количество платежей: " + sequentialCount);

        System.out.println("Подсчёт платежей:");
        System.out.println("Sequential: " + sequentialTime + " ns");
        System.out.println("Parallel: " + parallelStreamTime + " ns");

        System.out.println("Сортировка платежей:");
        System.out.println("Sequential: " + sequentialSortTime + " ns");
        System.out.println("Parallel: " + parallelSortTime + " ns");

        System.out.println("Подсчёт платежей свыше 10000:");
        System.out.println("Количество: " + transactionCount);
        System.out.println("Sequential: " + transactionCountTime + " ns");
        System.out.println("Parallel: " + parallelTransactionCountTime + " ns");
    }

    public List<Transaction> filterTransactions(User user, Predicate<Transaction> predicate){
        if (user == null || predicate == null) {
            return List.of();
        }
        return user.getAccounts().stream()
            .flatMap(account -> account.getTransactions().stream())
            .filter(predicate)
            .toList();
    }

    public List<String> transformTransactions(User user, Function<Transaction, String> function) {
        if(user == null || function == null){
            return List.of();
        }
        return user.getAccounts().stream()
            .flatMap(account -> account.getTransactions().stream())
            .map(function)
            .toList();
    }

    public void processTransactions(User user, Consumer<Transaction> consumer) {
        if(user == null || consumer == null) {
            throw new IllegalArgumentException();
        }
        user.getAccounts().stream()
            .flatMap(account -> account.getTransactions().stream())
            .forEach(consumer);
    }

    public List<Transaction> createTransactionList(Supplier<List<Transaction>> supplier) {
        if(supplier == null) {
            throw new IllegalArgumentException("Supplier cannot be null");
        }
            return supplier.get();
    }

    public List<Transaction> mergeTransactionLists(List<Transaction> list1, List<Transaction> list2,
                                                  BiFunction<List<Transaction>, List<Transaction>, List<Transaction>> function) {
        if(list1 == null || list2 == null || function == null) {
            throw new IllegalArgumentException("Function cannot be null");
        }
        return function.apply(list1, list2);
    }
}