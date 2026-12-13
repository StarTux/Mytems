package com.cavetale.mytems.block;

import java.lang.reflect.Proxy;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public final class BlockTickerTest {
    private static void rotate(final BlockTicker ticker, final Instant now) {
        for (int i = 0; i < 200; i += 1) ticker.tick(now);
    }

    @Test
    public void rotatesAcrossChunksAndRoots() {
        final World world = world();
        final Chunk farm = chunk(world, 0);
        final Chunk neighbor = chunk(world, 1);
        final List<Block> called = new ArrayList<>();
        final BlockTicker ticker = new BlockTicker(placement -> true);
        final BlockType type = type(called);
        final List<Block> farmRoots = new ArrayList<>();
        for (int i = 0; i < 65; i += 1) {
            final Block block = block(farm, i % 16, i / 16);
            farmRoots.add(block);
            ticker.track(new PlacedBlock(block, type));
        }
        final Block neighborRoot = block(neighbor, 0, 0);
        ticker.track(new PlacedBlock(neighborRoot, type));

        for (int i = 0; i < 100; i += 1) ticker.tick(Instant.EPOCH);
        assertEquals(farmRoots.subList(0, 33), called);
        for (int i = 0; i < 100; i += 1) ticker.tick(Instant.EPOCH);
        farmRoots.add(neighborRoot);
        assertEquals(farmRoots, called);

        called.clear();
        rotate(ticker, Instant.EPOCH.plusSeconds(10));
        assertEquals(farmRoots, called);
    }

    @Test
    public void nearbyRootsRespectRadiusBehaviorWorldAndUnload() {
        final World world = world();
        final Chunk west = chunk(world, -1);
        final Chunk east = chunk(world, 0);
        final BlockType type = type(new ArrayList<>());
        final Block edge = block(west, 8, 0);
        final Block stale = block(east, 1, 0);
        final BlockTicker ticker = new BlockTicker(placement -> placement.block() != stale);
        ticker.track(new PlacedBlock(edge, type));
        ticker.track(new PlacedBlock(block(west, 8, 1), type));
        ticker.track(new PlacedBlock(stale, type));
        ticker.track(new PlacedBlock(block(east, 2, 0), type(new ArrayList<>())));
        ticker.track(new PlacedBlock(block(chunk(world(), 0), 0, 0), type));
        final Location center = new Location(world, 0.5, 0.5, 0.5);
        assertEquals(List.of(edge), ticker.nearbyRoots(type.behavior(), center, 8));
        assertEquals(List.of(), ticker.nearbyRoots(type.behavior(), center.clone().add(0, 1, 0), 8));
        ticker.untrack(west);
        assertEquals(List.of(), ticker.nearbyRoots(type.behavior(), center, 8));
    }

    @Test
    public void capsVisitsPerTick() {
        final World world = world();
        final List<Block> called = new ArrayList<>();
        final BlockTicker ticker = new BlockTicker(placement -> true);
        final BlockType type = type(called);
        for (int i = 0; i < 52; i += 1) {
            final Chunk chunk = chunk(world, i);
            for (int j = 0; j < 256; j += 1) {
                ticker.track(new PlacedBlock(block(chunk, j % 16, j / 16), type));
            }
        }
        ticker.tick(Instant.EPOCH);
        assertEquals(64, called.size());
    }

    @Test
    public void skipsMarkerChecksDuringIndividualCooldowns() {
        final Chunk farm = chunk(world(), 0);
        final Block slow = block(farm, 0, 0);
        final Block fast = block(farm, 1, 0);
        final List<Block> checked = new ArrayList<>();
        final BlockTicker ticker = new BlockTicker(placement -> checked.add(placement.block()));
        final BlockBehavior.Ticking behavior = (placement, now) -> placement.block() == slow
            ? Duration.ofMinutes(1) : Duration.ZERO;
        final BlockType type = new BlockType("test", behavior, BlockType.EditPolicy.ALLOW);
        ticker.track(new PlacedBlock(slow, type));
        ticker.track(new PlacedBlock(fast, type));
        rotate(ticker, Instant.EPOCH);
        rotate(ticker, Instant.EPOCH.plusSeconds(10));
        rotate(ticker, Instant.EPOCH.plusSeconds(60));
        assertEquals(List.of(slow, fast, fast, slow, fast), checked);
        ticker.untrack(farm);
        ticker.track(new PlacedBlock(slow, type));
        checked.clear();
        rotate(ticker, Instant.EPOCH.plusSeconds(70));
        assertEquals(List.of(slow), checked);
    }

    @Test
    public void evictsUnmarkedRootsAndUnloadedChunks() {
        final World world = world();
        final Chunk farm = chunk(world, 0);
        final Chunk neighbor = chunk(world, 1);
        final Block stale = block(farm, 0, 0);
        final Block live = block(farm, 1, 0);
        final List<Block> called = new ArrayList<>();
        final List<Block> checked = new ArrayList<>();
        // Simulate a marker that disappeared without the ticker being notified.
        final BlockTicker ticker = new BlockTicker(placement -> {
                checked.add(placement.block());
                return placement.block() != stale;
            });
        final BlockType type = type(called);
        ticker.track(new PlacedBlock(stale, type));
        ticker.track(new PlacedBlock(live, type));
        ticker.track(new PlacedBlock(block(neighbor, 0, 0), type));
        // Simulate unloading the neighboring chunk before the next tick.
        ticker.untrack(neighbor);

        rotate(ticker, Instant.EPOCH);
        rotate(ticker, Instant.EPOCH.plusSeconds(10));
        // Removing the stale root halfway through the first rotation halves the visit rate.
        for (int i = 0; i < 100; i += 1) ticker.tick(Instant.EPOCH.plusSeconds(15));
        // The stale root is checked once and dropped. Only the live root ticks.
        assertEquals(List.of(live, live), called);
        assertEquals(List.of(stale, live, live), checked);

        called.clear();
        // Unloading the world also drops the last remaining chunk.
        ticker.untrackWorld(world.getUID());
        rotate(ticker, Instant.EPOCH.plusSeconds(20));
        assertEquals(List.of(), called);
    }

    private static BlockType type(final List<Block> called) {
        final BlockBehavior.Ticking behavior = (placement, now) -> {
            called.add(placement.block());
            return Duration.ZERO;
        };
        return new BlockType("test", behavior, BlockType.EditPolicy.ALLOW);
    }

    private static World world() {
        final UUID id = UUID.randomUUID();
        return stub(World.class, method -> switch (method) {
        case "getUID" -> id;
        case "getMinHeight" -> 0;
        case "getMaxHeight" -> 16;
        default -> throw new AssertionError(method);
        });
    }

    private static Chunk chunk(final World world, final int x) {
        return stub(Chunk.class, method -> switch (method) {
        case "getWorld" -> world;
        case "getX" -> x;
        case "getZ" -> 0;
        case "isLoaded" -> true;
        case "getLoadLevel" -> Chunk.LoadLevel.ENTITY_TICKING;
        default -> throw new AssertionError(method);
        });
    }

    private static Block block(final Chunk chunk, final int x, final int z) {
        return stub(Block.class, method -> switch (method) {
        case "getChunk" -> chunk;
        case "getLocation" -> new Location(chunk.getWorld(), chunk.getX() * 16 + x, 0, z);
        case "getWorld" -> chunk.getWorld();
        case "getX" -> chunk.getX() * 16 + x;
        case "getZ" -> z;
        default -> throw new AssertionError(method);
        });
    }

    private static <T> T stub(final Class<T> type, final Function<String, Object> methods) {
        return type.cast(
            Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[] {type},
                (proxy, method, args) -> switch (method.getName()) {
                case "equals" -> proxy == args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                case "toString" -> type.getSimpleName() + " stub";
                default -> methods.apply(method.getName());
                }
            )
        );
    }
}
