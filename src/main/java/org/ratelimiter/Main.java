package org.ratelimiter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        TokenBucket tokenBucket=new TokenBucket(100,10);
        RateLimitingStrategy strategy= new TokenBucketStrategy(tokenBucket);
        RateLimiterService rateLimiterService=new RateLimiterService(strategy);

        ExecutorService executorService= Executors.newFixedThreadPool(10);
        AtomicInteger allowedCount = new AtomicInteger(0);

        for(int i=0;i<10;i++){
            executorService.submit(()->{
                for (int j = 0; j < 20; j++) {
                    if (rateLimiterService.allowRequest()) {
                        allowedCount.incrementAndGet();
                    }
                }
            });
        }
        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("Allowed requests: " + allowedCount.get());
        System.out.println("Tokens remaining: " + tokenBucket.getTokens());

    }
}