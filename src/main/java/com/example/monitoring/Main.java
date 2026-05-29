package com.example.monitoring;

import com.example.monitoring.config.ChainConfig;
import com.example.monitoring.model.Transaction;
import com.example.monitoring.service.WhaleMonitoringService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class Main {

    public static void main(String[] args) {
        // 1. 初始化所有任务共享的服务和工具类实例
        WhaleMonitoringService monitoringService = new WhaleMonitoringService();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        System.out.println("Main thread: Submitting all asynchronous tasks...");

        // 2. 为每个链创建一个完整的、声明式的异步处理流水线
        CompletableFuture<Void> btcTask = createProcessingTask("BTC", Main::fetchBtcTransactions, monitoringService, gson);
        CompletableFuture<Void> ethTask = createProcessingTask("ETH", Main::fetchEthTransactions, monitoringService, gson);
        CompletableFuture<Void> solTask = createProcessingTask("SOL", Main::fetchSolTransactions, monitoringService, gson);
        CompletableFuture<Void> otherTask = createProcessingTask("Problematic Data", Main::fetchOtherProblematicTransactions, monitoringService, gson);

        // 3. 等待所有独立的 CompletableFuture 任务执行完毕
        CompletableFuture<Void> allTasks = CompletableFuture.allOf(btcTask, ethTask, solTask, otherTask);

        // a. join() 会阻塞主线程，直到 allTasks 完成。如果任何子任务异常，它会抛出异常。
        allTasks.join();

        System.out.println("Main thread: All tasks have completed. Program is exiting.");
    }

    /**
     * 创建一个完整的异步处理任务流水线
     *
     * @param taskName          任务名称，用于日志输出
     * @param fetcher           一个提供交易列表的函数 (Supplier)
     * @param monitoringService 监控服务实例
     * @param gson              Gson 实例
     * @return 一个代表整个异步流程的 CompletableFuture<Void>
     */
    private static CompletableFuture<Void> createProcessingTask(
            String taskName,
            Supplier<List<Transaction>> fetcher,
            WhaleMonitoringService monitoringService,
            Gson gson) {

        return CompletableFuture.supplyAsync(() -> {
                    // 第1阶段：异步获取数据
                    System.out.println(Thread.currentThread().getName() + ": Fetching " + taskName + " data...");
                    return fetcher.get();
                })
                .thenApply(transactions -> {
                    // 第2阶段：处理数据 (通常会在同一个后台线程中执行)
                    System.out.println(Thread.currentThread().getName() + ": Processing " + taskName + " data...");
                    return monitoringService.processBatch(transactions);
                })
                .thenAccept(results -> {
                    // 第3阶段：消费最终结果 (打印报告)
                    String jsonResult = gson.toJson(results);
                    // 为了防止多线程输出到控制台时内容交错，对打印操作进行同步
                    synchronized (System.out) {
                        System.out.println("===== " + taskName + " Results =====");
                        System.out.println(jsonResult);
                        System.out.println();
                    }
                })
                .exceptionally(ex -> {
                    // 异常处理：捕获流水线中任何环节的异常
                    synchronized (System.out) {
                        System.err.println("!!! ERROR in " + taskName + " task: " + ex.getMessage());
                    }
                    return null; // 返回 null 以表示此 exceptionally 块已处理异常
                });
    }


    // --- 以下 fetch 方法保持不变，它们是异步任务的起点 ---

    private static List<Transaction> fetchBtcTransactions() {
        try { Thread.sleep((long) (Math.random() * 100)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return List.of(
            new Transaction("BTC", "tx1", "1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa", "1BvBMSEYstWetqTFn5Au4m4GFg7xJaNVN2", new BigDecimal("600.5")),
            new Transaction("BTC", "tx6", "3J98t1WpEZ73CNmQviecrnyiWrnqRhWNLy", "bc1qar0srrr7xfkvy5l643lydnw9re59gtzzwf5mdq", new BigDecimal("10.0"))
        );
    }

    private static List<Transaction> fetchEthTransactions() {
        try { Thread.sleep((long) (Math.random() * 100)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return List.of(
            new Transaction("ETH", "tx2", "0xAb5801a7D398351b8bE11C439e05C5B3259aeC9B", ChainConfig.MY_MONITORED_ADDRESSES.get("ETH"), new BigDecimal("1500.0")),
            new Transaction("ETH", "tx3", "0xAb5801a7D398351b8bE11C439e05C5B3259aeC9B", "0x1Db3439a222C519ab44bb1144fC28167b4Fa6EE6", new BigDecimal("2000.0"))
        );
    }

    private static List<Transaction> fetchSolTransactions() {
        try { Thread.sleep((long) (Math.random() * 100)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return List.of(
            new Transaction("SOL", "tx4", ChainConfig.MY_MONITORED_ADDRESSES.get("SOL"), "GdnSy2q2BGt2y2s4g2o2g2s4g2o2g2s4g2o2g2s4g2o2", new BigDecimal("8000.0")),
            new Transaction("SOL", "tx5", "GdnSy2q2BGt2y2s4g2o2g2s4g2o2g2s4g2o2g2s4g2o2", ChainConfig.MY_MONITORED_ADDRESSES.get("SOL"), new BigDecimal("10000.0"))
        );
    }

    private static List<Transaction> fetchOtherProblematicTransactions() {
        try { Thread.sleep((long) (Math.random() * 100)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        // 模拟一个可能在获取数据时就失败的场景
        // if (true) throw new RuntimeException("Failed to connect to the data source for problematic transactions!");
        return List.of(
            new Transaction("ETH", "tx7", "invalid-eth-address", ChainConfig.MY_MONITORED_ADDRESSES.get("ETH"), new BigDecimal("50.0")),
            new Transaction("DOGE", "tx8", "D7ygrb3wgs5s2wL1UPv5t5yW4xP1Q2g3h4", "DAi2x3y4z5s6t7u8v9w0x1y2z3a4b5c6d7e8", new BigDecimal("1000000"))
        );
    }
}
