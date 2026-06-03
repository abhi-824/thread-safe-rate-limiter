package org.ratelimiter;

import java.util.concurrent.locks.ReentrantLock;

public class TokenBucket {
    private long tokens;
    private final long capacity;
    private final long refillRatePerSecond;
    private long lastTimeStampRefill;
    private final ReentrantLock lock = new ReentrantLock();

    public TokenBucket(long capacity,long refillRatePerSecond){
        this.capacity=capacity;
        this.refillRatePerSecond=refillRatePerSecond;
        this.tokens=capacity;
        this.lastTimeStampRefill= System.currentTimeMillis();
    }

    void refill(){
        long diff=System.currentTimeMillis()-lastTimeStampRefill;
        long tokensToBeAdded=refillRatePerSecond*diff/1000;
        this.tokens=Math.min(tokensToBeAdded+this.tokens,capacity);
        lastTimeStampRefill=System.currentTimeMillis();
    }

    public long getTokens(){
        return this.tokens;
    }
    public void decreementToken(){
        this.tokens--;
    }
    public ReentrantLock getLock(){
        return lock;
    }
}
