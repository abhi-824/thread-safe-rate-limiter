package org.ratelimiter;

public class TokenBucketStrategy implements RateLimitingStrategy{
    private final TokenBucket tokenBucket;

    public TokenBucketStrategy(TokenBucket tokenBucket) {
        this.tokenBucket = tokenBucket;
    }


    @Override
    public boolean allowRequest() {
        tokenBucket.refill();
        if(tokenBucket.getTokens()>0){
            tokenBucket.decreementToken();
            return true;
        }
        return false;
    }
}
