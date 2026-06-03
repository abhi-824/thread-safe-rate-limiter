package org.ratelimiter;

import java.util.concurrent.locks.ReentrantLock;

public class TokenBucketStrategy implements RateLimitingStrategy{
    private final TokenBucket tokenBucket;
    private final ReentrantLock lock = new ReentrantLock();

    public TokenBucketStrategy(TokenBucket tokenBucket) {
        this.tokenBucket = tokenBucket;
    }


    @Override
    public boolean allowRequest() {
        lock.lock();
        try{
            tokenBucket.refill();
            if(tokenBucket.getTokens()>0){
                tokenBucket.decreementToken();
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }

    }
}
