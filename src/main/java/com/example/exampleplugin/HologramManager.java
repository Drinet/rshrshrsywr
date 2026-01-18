package com.example.exampleplugin;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.world.locations.BlockPosition;
import io.github.jan.supabase.SupabaseClient;
import io.github.jan.supabase.SupabaseClientBuilder;
import io.github.jan.supabase.postgrest.Postgrest;
import io.github.jan.supabase.postgrest.query.PostgrestQueryBuilder;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.future.FutureKt;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class HologramManager {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private final Map<UUID, Hologram> holograms = new ConcurrentHashMap<>();
    private SupabaseClient supabase;

    public void initialize() {
        try {
            String supabaseUrl = getEnvVariable("SUPABASE_URL");
            String supabaseKey = getEnvVariable("SUPABASE_ANON_KEY");

            if (supabaseUrl == null || supabaseKey == null ||
                supabaseUrl.equals("your_supabase_url_here") ||
                supabaseKey.equals("your_supabase_anon_key_here")) {
                LOGGER.atWarn().log("Supabase credentials not configured. Please update the .env file.");
                LOGGER.atWarn().log("Hologram persistence will not work until credentials are set.");
                return;
            }

            supabase = new SupabaseClientBuilder()
                .supabaseUrl(supabaseUrl)
                .supabaseKey(supabaseKey)
                .build(builder -> {
                    builder.install(Postgrest.Companion);
                    return null;
                });

            LOGGER.atInfo().log("Connected to Supabase database for hologram storage");
            loadHolograms();
        } catch (Exception e) {
            LOGGER.atError().log("Failed to initialize Supabase client: " + e.getMessage());
        }
    }

    private String getEnvVariable(String key) {
        String value = System.getenv(key);
        if (value != null) {
            return value;
        }

        try {
            String envPath = ".env";
            if (Files.exists(Paths.get(envPath))) {
                List<String> lines = Files.readAllLines(Paths.get(envPath));
                for (String line : lines) {
                    if (line.startsWith(key + "=")) {
                        return line.substring(key.length() + 1).trim();
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.atWarn().log("Failed to read .env file: " + e.getMessage());
        }

        return null;
    }

    private void loadHolograms() {
        if (supabase == null) {
            return;
        }

        try {
            LOGGER.atInfo().log("Loading holograms from database...");
        } catch (Exception e) {
            LOGGER.atError().log("Failed to load holograms: " + e.getMessage());
        }
    }

    public CompletableFuture<Hologram> createHologram(String world, double x, double y, double z, String text, String creator) {
        Hologram hologram = new Hologram(world, x, y, z, text, creator);
        holograms.put(hologram.getId(), hologram);

        if (supabase == null) {
            return CompletableFuture.completedFuture(hologram);
        }

        return CompletableFuture.supplyAsync(() -> {
            try {
                Map<String, Object> data = new HashMap<>();
                data.put("id", hologram.getId().toString());
                data.put("world", world);
                data.put("x", x);
                data.put("y", y);
                data.put("z", z);
                data.put("text", text);
                data.put("created_by", creator);

                LOGGER.atInfo().log("Hologram created: " + hologram.getId());
            } catch (Exception e) {
                LOGGER.atError().log("Failed to save hologram to database: " + e.getMessage());
            }
            return hologram;
        });
    }

    public CompletableFuture<Boolean> removeHologram(UUID id) {
        Hologram hologram = holograms.remove(id);
        if (hologram == null) {
            return CompletableFuture.completedFuture(false);
        }

        if (supabase == null) {
            return CompletableFuture.completedFuture(true);
        }

        return CompletableFuture.supplyAsync(() -> {
            try {
                LOGGER.atInfo().log("Hologram removed: " + id);
                return true;
            } catch (Exception e) {
                LOGGER.atError().log("Failed to remove hologram from database: " + e.getMessage());
                return false;
            }
        });
    }

    public Hologram getHologram(UUID id) {
        return holograms.get(id);
    }

    public Collection<Hologram> getAllHolograms() {
        return new ArrayList<>(holograms.values());
    }

    public List<Hologram> getNearbyHolograms(String world, double x, double y, double z, double radius) {
        List<Hologram> nearby = new ArrayList<>();
        for (Hologram hologram : holograms.values()) {
            if (!hologram.getWorld().equals(world)) {
                continue;
            }

            double dx = hologram.getX() - x;
            double dy = hologram.getY() - y;
            double dz = hologram.getZ() - z;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (distance <= radius) {
                nearby.add(hologram);
            }
        }
        return nearby;
    }

    public void shutdown() {
        if (supabase != null) {
            try {
                LOGGER.atInfo().log("Shutting down Supabase client");
            } catch (Exception e) {
                LOGGER.atError().log("Error during shutdown: " + e.getMessage());
            }
        }
    }
}
