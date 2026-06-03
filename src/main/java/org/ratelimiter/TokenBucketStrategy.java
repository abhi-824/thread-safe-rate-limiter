package org.ratelimiter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class TokenBucketStrategy implements RateLimitingStrategy{
    ConcurrentHashMap<String, TokenBucket> tokenBucketConcurrentHashMap= new ConcurrentHashMap<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final long capacity, refillRate;
    public TokenBucketStrategy(long capacity, long refillRate) {
        this.refillRate=refillRate;
        this.capacity = capacity;
    }


    @Override
    public boolean allowRequest(String userId) {
        TokenBucket tokenBucket = tokenBucketConcurrentHashMap.computeIfAbsent(userId, k -> new TokenBucket(capacity, refillRate));
        tokenBucket.getLock().lock();
        try{
            tokenBucket.refill();
            if(tokenBucket.getTokens()>0){
                tokenBucket.decreementToken();
                return true;
            }
            return false;
        } finally {
            tokenBucket.getLock().unlock();
        }


    }
}
