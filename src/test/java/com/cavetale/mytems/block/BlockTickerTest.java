package com.cavetale.mytems.block;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public final class BlockTickerTest {
    // At this speed every root in the test chunks will get a turn within a full pass.
    private static final int TICK_SPEED = Integer.MAX_VALUE;

    @Test
    public void rotatesAcrossChunksAndRootsAtTheCallbackLimit() {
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

        ticker.tick(ignored -> TICK_SPEED);
        assertEquals(farmRoots.subList(0, 64), called);

        called.clear();
        ticker.tick(ignored -> TICK_SPEED);
        assertEquals(64, called.size());
        assertEquals(neighborRoot, called.get(0));
        assertEquals(farmRoots.get(64), called.get(1));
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

        // A random tick speed of zero skips marker checks altogether.
        ticker.tick(ignored -> 0);
        assertEquals(List.of(), checked);

        ticker.tick(ignored -> TICK_SPEED);
        ticker.tick(ignored -> TICK_SPEED);
        // The stale root is checked once and dropped. Only the live root ticks.
        assertEquals(List.of(live, live), called);
        assertEquals(List.of(stale, live, live), checked);

        called.clear();
        // Unloading the world also drops the last remaining chunk.
        ticker.untrackWorld(world.getUID());
        ticker.tick(ignored -> TICK_SPEED);
        assertEquals(List.of(), called);
    }

    private static BlockType type(final List<Block> called) {
        final BlockBehavior.RandomTicking behavior = (placement, now) -> called.add(placement.block());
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
