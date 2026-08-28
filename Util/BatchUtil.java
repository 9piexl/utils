package local.p9x.Util;



import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;


public class BatchUtil {


    private static final Logger logger = LogManager.getLogger(BatchUtil.class);





    /**
 * 批次處理工具方法 - 使用指定的最大線程數
 *
 * @param <T>                    處理列表中的元素類型
 * @param list                   需要處理的項目列表
 * @param batchSize              每個批次的大小
 * @param maxThreads             最大線程數量
 * @param jobToRun               每個批次需要執行的處理邏輯
 * @param onSingleThreadComplete 單個批次完成後執行的回調函數
 * @param onAllThreadsComplete   所有批次完成後執行的回調函數
 */

    public static <T> void batchProcessor(List<T> list, int batchSize, int maxThreads,
                                          Consumer<List<T>> jobToRun, Runnable onSingleThreadComplete, Runnable onAllThreadsComplete) {

        ExecutorService executor = Executors.newFixedThreadPool(maxThreads);
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (int i = 0; i < list.size(); i += batchSize) {
            int start = i;
            int end = Math.min(i + batchSize, list.size());
            // subList 是原始清單的視圖，這裡複製成新清單避免並行問題// avoid going out of bounds
            List<T> group = new ArrayList<>(batchSize > 1 ? list.subList(i, end) : Collections.singletonList(list.get(i)));
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                try {
//                    System.out.printf("Processing batch from %d to %d in thread %s%n",
//                            start, end, Thread.currentThread().getName());
                    jobToRun.accept(group);   // 模擬處理邏輯
                } catch (Exception e) {
                    System.err.println("⚠️ Job failed: " + e.getMessage());
                    throw e; // 保持失敗狀態
                } finally {
                    group.clear();   // ✅ 用完就清掉引用，讓 GC 可以回收
                }
            }, executor);
            futures.add(future);
            future.thenAcceptAsync(v -> {
                        onSingleThreadComplete.run();
                        System.out.printf("✅ Batch from %d to %d completed in thread %s%n", start, end, Thread.currentThread().getName());
                    }

            );

        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .whenComplete((v, e) -> {
                    try {
                        onAllThreadsComplete.run();
                    } catch (Exception ex) {
                        System.err.println("❌ onComplete threw exception: " + ex.getMessage());
                    }
                    if (e != null) {
                        System.err.println("⚠️ Some jobs failed: " + e.getMessage());
                        logger.error(e);
                    }
                    System.out.println("✅ All Jobs Done!");
                    // 停止接收新任務，等待已提交的任務完成
                    executor.shutdown();
                }).join();
    }
    /**
     * 批次處理工具方法 - 使用指定的最大線程數
     *
     * @param <T>                    處理列表中的元素類型
     * @param list                   需要處理的項目列表
     * @param batchSize              每個批次的大小
     * @param maxThreads             最大線程數量
     * @param jobToRun               每個批次需要執行的處理邏輯
     * @param onAllThreadsComplete   所有批次完成後執行的回調函數
     */
    public static <T> void batchProcessor(List<T> list, int batchSize, int maxThreads,
                                          Consumer<List<T>> jobToRun,Runnable onAllThreadsComplete) {
        batchProcessor(list, batchSize, Runtime.getRuntime().availableProcessors(), jobToRun, () -> {}, onAllThreadsComplete);
    }

    /**
     * 批次處理工具方法 - 自動使用系統可用處理器核心數量作為線程數
     *
     * @param <T>        處理列表中的元素類型
     * @param list       需要處理的項目列表
     * @param batchSize  每個批次的大小
     * @param jobToRun   每個批次需要執行的處理邏輯
     * @param onComplete 所有批次完成後執行的回調函數
     */
    public  <T> void batchProcessor(List<T> list, int batchSize,
                                          Consumer<List<T>> jobToRun, Runnable onComplete) {
        batchProcessor(list, batchSize, Runtime.getRuntime().availableProcessors(), jobToRun, () -> {}, onComplete);
    }

    /**
 * 批次處理工具方法 - 自動使用系統可用處理器核心數量作為線程數，無額外回調函數
 *
 * @param <T>        處理列表中的元素類型
 * @param list       需要處理的項目列表
 * @param batchSize  每個批次的大小
 * @param jobToRun   每個批次需要執行的處理邏輯
 */
    public  static <T> void batchProcessor(List<T> list, int batchSize,
                                          Consumer<List<T>> jobToRun) {
        batchProcessor(list, batchSize, Runtime.getRuntime().availableProcessors(), jobToRun, () -> {},()->{});
    }
}
