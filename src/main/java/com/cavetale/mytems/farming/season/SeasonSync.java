package com.cavetale.mytems.farming.season;

import com.cavetale.core.connect.Connect;
import com.cavetale.core.connect.KeyValueStore;
import com.cavetale.core.connect.NetworkServer;
import com.cavetale.core.connect.ServerGroup;
import com.cavetale.core.event.connect.ConnectMessageEvent;
import com.cavetale.core.util.Json;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Locale;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.Getter;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class SeasonSync implements Listener {
    private static final String CHANNEL = "mytems:season_changed";
    private static final long REFRESH_SECONDS = 30L;

    private final JavaPlugin plugin;
    private final ServerGroup group;
    private final NetworkServer manager;
    private final boolean authoritative;
    private final String key;
    private final Path file;
    @Getter private final SeasonCycle cycle;
    private final Queue<Runnable> completions = new ConcurrentLinkedQueue<>();
    private boolean diskLoaded;
    private boolean storageBusy;
    private long announcedRevision;
    private Instant nextRefresh = Instant.EPOCH;
    private Instant nextDiskRetry = Instant.EPOCH;

    public SeasonSync(final JavaPlugin plugin) {
        this.plugin = plugin;
        group = ServerGroup.current();
        final NetworkServer server = NetworkServer.current();
        final boolean synchronizedServer = server.isSurvival() && (group == ServerGroup.MAIN || group == ServerGroup.TESTING);
        manager = synchronizedServer ? server.getManager() : null;
        authoritative = manager != null && manager.isThisServer();
        final String namespace = group.name().toLowerCase(Locale.ROOT);
        key = "cavetale.mytems.farming." + namespace + ".season";
        file = plugin.getDataFolder().toPath().resolve("season-" + namespace + ".json");
        cycle = synchronizedServer ? new SeasonCycle(false, null) : new SeasonCycle(Instant.now());
    }

    public void enable() {
        if (manager == null) return;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        tick();
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
    }

    public SeasonCycle.Window set(final SeasonWindow season, final Instant now) {
        if (manager == null) return cycle.set(season, now);
        if (!authoritative) throw new IllegalStateException("Set the season on " + manager.registeredName + ".");
        if (!diskLoaded) throw new IllegalStateException("The saved season could not be loaded.");
        final SeasonCycle next = authorityCycle(now);
        final SeasonCycle.Window window = next.set(season, now);
        save(next.snapshot());
        publish(now);
        return window;
    }

    @EventHandler
    public void onConnectMessage(final ConnectMessageEvent event) {
        if (!authoritative && CHANNEL.equals(event.getChannel())
            && manager.registeredName.equals(event.getOriginServer()) && key.equals(event.getPayload())) {
            nextRefresh = Instant.EPOCH;
            refresh(Instant.now());
        }
    }

    private void tick() {
        for (Runnable completion; (completion = completions.poll()) != null;) completion.run();
        final Instant now = Instant.now();
        if (!authoritative) {
            refresh(now);
            return;
        }
        if (!now.isBefore(nextDiskRetry)) {
            try {
                if (!diskLoaded) load(now);
                if (cycle.current(now) == null) {
                    final SeasonCycle next = authorityCycle(now);
                    next.current(now);
                    save(next.snapshot());
                }
            } catch (IOException | RuntimeException error) {
                nextDiskRetry = now.plusSeconds(REFRESH_SECONDS);
                plugin.getLogger().log(Level.WARNING, "Could not load or save farming seasons at " + file, error);
            }
        }
        if (diskLoaded && cycle.snapshot() != null) publish(now);
    }

    private SeasonCycle authorityCycle(final Instant now) {
        final SeasonCycle.Snapshot previous = cycle.snapshot();
        return previous == null ? new SeasonCycle(now) : new SeasonCycle(true, previous);
    }

    private void load(final Instant now) throws IOException {
        final SeasonCycle.Snapshot saved = readCalendar(file, now, plugin.getLogger());
        if (saved != null) cycle.install(saved);
        diskLoaded = true;
    }

    /** Missing or invalid data triggers generation. Leave filesystem failures to the retry loop. */
    static SeasonCycle.Snapshot readCalendar(final Path file, final Instant now, final Logger logger) throws IOException {
        try {
            final SeasonCycle.Snapshot saved = decode(Files.readString(file));
            if (saved.startsAt() > now.toEpochMilli()) throw new IllegalArgumentException("Future season start");
            return saved;
        } catch (NoSuchFileException error) {
            return null;
        } catch (MalformedInputException | RuntimeException error) {
            logger.log(Level.WARNING, "Regenerating invalid farming calendar at " + file, error);
            return null;
        }
    }

    private void save(final SeasonCycle.Snapshot snapshot) {
        try {
            Files.createDirectories(file.getParent());
            final Path temporary = Files.createTempFile(file.getParent(), "season-", ".tmp");
            try {
                Files.writeString(temporary, Json.prettyPrint(snapshot));
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException error) {
            plugin.getLogger().log(Level.WARNING, "Could not save farming seasons at " + file, error);
            throw new IllegalStateException("Could not save the season to disk.", error);
        }
        cycle.install(snapshot);
        nextRefresh = Instant.EPOCH;
    }

    private void publish(final Instant now) {
        if (storageBusy || now.isBefore(nextRefresh)) return;
        final SeasonCycle.Snapshot snapshot = cycle.snapshot();
        storageBusy = true;
        nextRefresh = now.plusSeconds(REFRESH_SECONDS);
        KeyValueStore.get().setAsync(key, Json.serialize(snapshot), error -> completions.add(() -> {
                storageBusy = false;
                if (error != null) {
                    plugin.getLogger().log(Level.WARNING, "Could not publish farming season " + key, error);
                } else if (snapshot.revision() == cycle.snapshot().revision() && announcedRevision != snapshot.revision()) {
                    announcedRevision = snapshot.revision();
                    Connect.get().broadcastMessage(group, CHANNEL, key);
                }
            }));
    }

    private void refresh(final Instant now) {
        if (storageBusy || now.isBefore(nextRefresh)) return;
        storageBusy = true;
        nextRefresh = now.plusSeconds(REFRESH_SECONDS);
        KeyValueStore.get().getAsync(key, (value, error) -> completions.add(() -> {
                storageBusy = false;
                if (error != null) {
                    plugin.getLogger().log(Level.WARNING, "Could not read farming season " + key, error);
                    return;
                }
                if (value == null) return;
                try {
                    final SeasonCycle.Snapshot snapshot = decode(value);
                    if (cycle.snapshot() == null || snapshot.revision() > cycle.snapshot().revision()) cycle.install(snapshot);
                } catch (RuntimeException invalid) {
                    plugin.getLogger().log(Level.WARNING, "Invalid farming season snapshot at " + key, invalid);
                }
            }));
    }

    private static SeasonCycle.Snapshot decode(final String value) {
        final SeasonCycle.Snapshot result = Json.GSON.fromJson(value, SeasonCycle.Snapshot.class);
        if (result == null) throw new IllegalArgumentException("Empty season snapshot");
        return result;
    }
}
