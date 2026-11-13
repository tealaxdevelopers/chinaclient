package me.itsmahir.traceware.api.utils.network;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.itsmahir.traceware.TraceWare;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Service for communicating with the TraceWare Cloudflare Worker API.
 * Handles user registration and checking asynchronously with caching.
 */
public class TraceWareAPIService {

    private static final String API_BASE_URL = "https://traceware-api.yangatto43.workers.dev";
    private static final int TIMEOUT_MS = 5000;
    private static final long CACHE_TTL_MS = TimeUnit.MINUTES.toMillis(15); // Cache for 15 minutes
    private static final long HEARTBEAT_INTERVAL_MS = TimeUnit.MINUTES.toMillis(10); // Heartbeat every 10 minutes

    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Map<String, CachedResult> cache = new ConcurrentHashMap<>();
    private final Set<String> pendingChecks = ConcurrentHashMap.newKeySet();
    
    private String localUsername = null;
    private long lastHeartbeat = 0;
    private boolean enabled = false;

    /**
     * Cached result for a username check
     */
    private static class CachedResult {
        final boolean isTraceWareUser;
        final long timestamp;

        CachedResult(boolean isTraceWareUser) {
            this.isTraceWareUser = isTraceWareUser;
            this.timestamp = System.currentTimeMillis();
        }

        boolean isExpired() {
            return (System.currentTimeMillis() - timestamp) > CACHE_TTL_MS;
        }
    }

    /**
     * Enable or disable the API service
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            cache.clear();
            pendingChecks.clear();
            localUsername = null;
            lastHeartbeat = 0;
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Register the local player's username with the API
     * This should be called when the player joins a world
     */
    public void registerLocalPlayer(String username) {
        if (!enabled || username == null || username.isEmpty()) return;
        
        localUsername = username;
        lastHeartbeat = System.currentTimeMillis();
        
        executor.submit(() -> {
            try {
                performRegister(username);
                TraceWare.LOGGER.info("[TraceWare API] Registered player: {}", username);
            } catch (Exception e) {
                TraceWare.LOGGER.warn("[TraceWare API] Failed to register player: {}", e.getMessage());
            }
        });
    }

    /**
     * Send heartbeat to refresh the local player's registration
     * Should be called periodically (e.g., every 10 minutes)
     */
    public void heartbeat() {
        if (!enabled || localUsername == null) return;
        
        long now = System.currentTimeMillis();
        if (now - lastHeartbeat < HEARTBEAT_INTERVAL_MS) return;
        
        lastHeartbeat = now;
        executor.submit(() -> {
            try {
                performRegister(localUsername);
                TraceWare.LOGGER.debug("[TraceWare API] Heartbeat sent for: {}", localUsername);
            } catch (Exception e) {
                TraceWare.LOGGER.warn("[TraceWare API] Heartbeat failed: {}", e.getMessage());
            }
        });
    }

    /**
     * Check if a username is a TraceWare user
     * Returns cached result if available, otherwise performs async check
     * Prevents duplicate pending requests for the same username
     * 
     * @param username The username to check
     * @return true if the user is confirmed to be using TraceWare, false if unknown or not using
     */
    public boolean isTraceWareUser(String username) {
        if (!enabled || username == null || username.isEmpty()) return false;
        
        // Check cache first
        CachedResult cached = cache.get(username);
        if (cached != null && !cached.isExpired()) {
            return cached.isTraceWareUser;
        }
        
        // If not in cache or expired, schedule async check (only if not already pending)
        if ((cached == null || cached.isExpired()) && !pendingChecks.contains(username)) {
            pendingChecks.add(username);
            executor.submit(() -> {
                try {
                    boolean result = performCheck(username);
                    cache.put(username, new CachedResult(result));
                } catch (Exception e) {
                    TraceWare.LOGGER.debug("[TraceWare API] Check failed for {}: {}", username, e.getMessage());
                    // On error, cache as false to avoid spam
                    cache.put(username, new CachedResult(false));
                } finally {
                    pendingChecks.remove(username);
                }
            });
        }
        
        // Return cached value or false while loading
        return cached != null && cached.isTraceWareUser;
    }

    /**
     * Clear the username from cache (e.g., when player leaves)
     */
    public void clearCache(String username) {
        if (username != null) {
            cache.remove(username);
        }
    }

    /**
     * Clear all cached data
     */
    public void clearAllCache() {
        cache.clear();
        pendingChecks.clear();
    }

    /**
     * Called when leaving world - stops all operations but keeps the service ready
     */
    public void onWorldLeave() {
        if (!enabled) return;
        
        TraceWare.LOGGER.debug("[TraceWare API] World leave - clearing cache");
        cache.clear();
        pendingChecks.clear();
        localUsername = null;
        lastHeartbeat = 0;
        // Note: We don't call /unregister - server-side TTL will handle cleanup
    }

    /**
     * Shutdown the service and cleanup resources
     */
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
        cache.clear();
        pendingChecks.clear();
    }

    /**
     * Perform actual HTTP POST /register
     */
    private void performRegister(String username) throws Exception {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(API_BASE_URL + "/register");
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setDoOutput(true);

            // Build JSON body
            JsonObject json = new JsonObject();
            json.addProperty("username", username);
            String jsonString = json.toString();

            // Send request
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            // Check response
            int responseCode = connection.getResponseCode();
            if (responseCode == 200) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }
                    
                    JsonObject responseJson = JsonParser.parseString(response.toString()).getAsJsonObject();
                    if (responseJson.has("success") && responseJson.get("success").getAsBoolean()) {
                        // Successfully registered
                        return;
                    }
                }
            } else if (responseCode == 429) {
                TraceWare.LOGGER.warn("[TraceWare API] Rate limited (429)");
                throw new Exception("Rate limited");
            }
            
            throw new Exception("Register failed with code: " + responseCode);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Perform actual HTTP GET /check
     */
    private boolean performCheck(String username) throws Exception {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(API_BASE_URL + "/check?username=" + username);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);

            int responseCode = connection.getResponseCode();
            if (responseCode == 200) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }
                    
                    JsonObject responseJson = JsonParser.parseString(response.toString()).getAsJsonObject();
                    if (responseJson.has("traceware")) {
                        return responseJson.get("traceware").getAsBoolean();
                    }
                }
            } else if (responseCode == 429) {
                TraceWare.LOGGER.warn("[TraceWare API] Rate limited (429)");
            }
            
            return false;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
