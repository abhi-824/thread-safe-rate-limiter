package org.ratelimiter;

public class RateLimiterService {
    private final RateLimitingStrategy rateLimitingStrategy;

    public RateLimiterService(RateLimitingStrategy rateLimitingStrategy) {
        this.rateLimitingStrategy = rateLimitingStrategy;
    }

    public boolean allowRequest(){
        return this.rateLimitingStrategy.allowRequest();
    }

}
