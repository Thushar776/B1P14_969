import java.util.*;

public class DistributedRateLimiter {

    static class TokenBucket {
        int tokens;
        int maxTokens;
        long lastRefillTime;

        TokenBucket(int maxTokens) {
            this.maxTokens = maxTokens;
            this.tokens = maxTokens;
            this.lastRefillTime = System.currentTimeMillis();
        }

        void refill() {
            long now = System.currentTimeMillis();
            if (now - lastRefillTime >= 3600000) {
                tokens = maxTokens;
                lastRefillTime = now;
            }
        }
    }

    static HashMap<String, TokenBucket> clients = new HashMap<>();

    public static synchronized String checkRateLimit(String clientId) {

        clients.putIfAbsent(clientId, new TokenBucket(1000));

        TokenBucket bucket = clients.get(clientId);
        bucket.refill();

        if (bucket.tokens > 0) {
            bucket.tokens--;
            return "Allowed (" + bucket.tokens + " requests remaining)";
        } else {
            long retry = (3600000 - (System.currentTimeMillis() - bucket.lastRefillTime)) / 1000;
            return "Denied (0 requests remaining, retry after " + retry + "s)";
        }
    }

    public static String getRateLimitStatus(String clientId) {

        TokenBucket bucket = clients.get(clientId);
        if (bucket == null) {
            return "Client not found";
        }

        int used = bucket.maxTokens - bucket.tokens;
        long reset = (bucket.lastRefillTime + 3600000) / 1000;

        return "{used: " + used + ", limit: " + bucket.maxTokens + ", reset: " + reset + "}";
    }

    public static void main(String[] args) {

        String client = "abc123";

        System.out.println(checkRateLimit(client));
        System.out.println(checkRateLimit(client));
        System.out.println(checkRateLimit(client));

        System.out.println(getRateLimitStatus(client));
    }
}