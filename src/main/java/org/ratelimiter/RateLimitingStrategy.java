package org.ratelimiter;

public interface RateLimitingStrategy {
    boolean allowRequest();
}
