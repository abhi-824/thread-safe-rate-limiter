package org.ratelimiter;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

public class TokenBucket {
    private AtomicLong tokens;
    private final long capacity;
    private final long refillRatePerSecond;
    private AtomicLong lastTimeStampRefill;
    private final ReentrantLock lock = new ReentrantLock();

    public TokenBucket(long capacity,long refillRatePerSecond){
        this.capacity=capacity;
        this.refillRatePerSecond=refillRatePerSecond;
        this.tokens=new AtomicLong(capacity);
        this.lastTimeStampRefill= new AtomicLong(System.currentTimeMillis());
    }

    void refill(){
        long diff=System.currentTimeMillis()-lastTimeStampRefill.get();
        long now=System.currentTimeMillis();
        long tokensToBeAdded=refillRatePerSecond*diff/1000;
        long newTokens=Math.min(tokensToBeAdded+this.tokens.get(),capacity);
        if(lastTimeStampRefill.compareAndSet(lastTimeStampRefill.get(),now)){
            tokens.updateAndGet(current -> Math.min(current + tokensToBeAdded, capacity));
        }
    }

    public AtomicLong getTokens(){
        return this.tokens;
    }
    public ReentrantLock getLock(){
        return lock;
    }
    public AtomicLong getLastRefillTimestamp(){
        return this.lastTimeStampRefill;
    }
}
