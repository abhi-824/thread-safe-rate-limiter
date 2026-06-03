package org.ratelimiter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        RateLimitingStrategy strategy= new TokenBucketStrategy(100,10);
        RateLimiterService rateLimiterService=new RateLimiterService(strategy);
        long start = System.currentTimeMillis();

        ExecutorService executorService= Executors.newFixedThreadPool(10);
        AtomicInteger allowedCount = new AtomicInteger(0);
        String[] userIds = {"user1", "user2", "user3", "user4"};

        for(int i=0;i<10000;i++){
            final String userId = userIds[i % 4];
            executorService.submit(()->{
                for (int j = 0; j < 1000; j++) {
                    if (rateLimiterService.allowRequest(userId)) {
                        allowedCount.incrementAndGet();
                    }
                }
            });
        }
        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("Allowed requests: " + allowedCount.get());
        long end = System.currentTimeMillis();
        System.out.println("Time taken: " + (end - start) + "ms");

    }
}