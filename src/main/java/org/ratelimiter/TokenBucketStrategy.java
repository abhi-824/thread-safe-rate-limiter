package org.ratelimiter;

import java.util.concurrent.ConcurrentHashMap;

public class TokenBucketStrategy implements RateLimitingStrategy{
    ConcurrentHashMap<String, TokenBucket> tokenBucketConcurrentHashMap= new ConcurrentHashMap<>();
    private final long capacity, refillRate;
    public TokenBucketStrategy(long capacity, long refillRate) {
        this.refillRate=refillRate;
        this.capacity = capacity;
    }


    @Override
    public boolean allowRequest(String userId) {
        TokenBucket bucket = tokenBucketConcurrentHashMap.computeIfAbsent(userId, k -> new TokenBucket(capacity, refillRate));
        while (true) {
            long now = System.currentTimeMillis();
            long currentTokens = bucket.getTokens().get();
            long lastRefill = bucket.getLastRefillTimestamp().get();
            long diff = now - lastRefill;
            long tokensToAdd = refillRate * diff / 1000;
            long newTokens = Math.min(currentTokens + tokensToAdd, capacity);
            if (newTokens <= 0) return false;
            long afterConsume = newTokens - 1;
            if (bucket.getTokens().compareAndSet(currentTokens, afterConsume)) {
                bucket.getLastRefillTimestamp().compareAndSet(lastRefill, now);
                return true;
            }
        }
    }
}
