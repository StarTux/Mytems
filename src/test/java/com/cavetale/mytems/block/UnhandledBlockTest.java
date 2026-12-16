package com.cavetale.mytems.block;

import java.lang.reflect.Proxy;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public final class UnhandledBlockTest {
    private final BlockRegistry registry = new BlockRegistry();
    private final BlockPlacements placements = registry.getPlacements();
    private final Map<Integer, Block> blocks = new HashMap<>();
    private final World world = world();
    private final Map<Block, PersistentDataContainer> tags = new HashMap<>();

    /** Records callbacks and checks that the whole plant is available in each of them. */
    private final class Plant implements BlockBehavior.Ticking {
        private final List<Block> loaded = new ArrayList<>();
        private final List<Block> unloaded = new ArrayList<>();

        @Override
        public Duration tick(final PlacedBlock placement, final Instant now) {
            return Duration.ZERO;
        }

        @Override
        public void onLoad(final PlacedBlock placement) {
            assertNotNull(placement.root());
            loaded.add(placement.block());
        }

        @Override
        public void onUnload(final PlacedBlock placement) {
            assertNotNull(placement.root());
            unloaded.add(placement.block());
        }
    }

    @Test
    public void unknownBlocksAreLockedUntilTheirTypeRegisters() {
        // The part sits across the chunk border from its root.
        final Block root = load(15, "plant");
        final Block part = load(16, "plant", -1);
        final Block other = load(20, "other");
        final PlacedBlock locked = placements.findAt(root);
        assertFalse(locked.type().isHandled());
        assertEquals(BlockType.EditPolicy.PROTECT, locked.type().editPolicy());
        assertEquals("plant", locked.type().id());
        assertEquals(root, placements.findAt(part).root());

        final Plant plant = new Plant();
        final BlockType type = registry.register("plant", plant, BlockType.EditPolicy.ALLOW);
        assertSame("Constructors may register before they are complete", locked, placements.findAt(root));
        assertTrue(plant.loaded.isEmpty());

        placements.adoptRegistered();
        assertSame(type, placements.findAt(root).type());
        assertSame(type, placements.findAt(part).type());
        assertSame(tags.get(root), placements.findAt(root).getTag());
        assertEquals(2, plant.loaded.size());
        assertEquals(List.of(root), placements.nearbyRoots(plant, new Location(world, 15.5, 0.5, 0.5), 4));
        assertFalse(placements.findAt(other).type().isHandled());

        placements.adoptRegistered();
        assertEquals(2, plant.loaded.size());
    }

    @Test
    public void disablingTheOwnerLocksItsBlocks() {
        final Plugin owner = plugin();
        final Plant plant = new Plant();
        final Plant core = new Plant();
        registry.register(owner, "plant", plant, BlockType.EditPolicy.ALLOW);
        final BlockType coreType = registry.register("core", core, BlockType.EditPolicy.ALLOW);
        final Block root = load(15, "plant");
        final Block part = load(16, "plant", -1);
        final Block other = load(20, "core");

        registry.unregisterAll(plugin());
        assertTrue(placements.findAt(root).type().isHandled());

        registry.unregisterAll(owner);
        assertEquals(2, plant.unloaded.size());
        assertFalse(placements.findAt(root).type().isHandled());
        assertEquals(root, placements.findAt(part).root());
        assertSame(tags.get(root), placements.findAt(root).getTag());
        assertEquals(List.of(), placements.nearbyRoots(plant, new Location(world, 15.5, 0.5, 0.5), 4));
        assertSame(coreType, placements.findAt(other).type());
        assertTrue(core.unloaded.isEmpty());

        // The same plugin can come back.
        final Plant again = new Plant();
        registry.register(owner, "plant", again, BlockType.EditPolicy.ALLOW);
        placements.adoptRegistered();
        assertEquals(2, again.loaded.size());
    }

    @Test
    public void clearedMarkersUnlock() {
        final Block block = load(3, "removed_feature");
        placements.forget(placements.findAt(block));
        assertNull(placements.findAt(block));
    }

    private Block load(final int x, final String id) {
        return load(x, id, 0);
    }

    private Block load(final int x, final String id, final int parent) {
        final Block block = block(x);
        final PersistentDataContainer tag = tag();
        if (parent != 0) {
            tag.set(NamespacedKey.fromString("mytems:parent"), PersistentDataType.INTEGER_ARRAY, new int[] {parent, 0, 0});
        }
        tags.put(block, tag);
        placements.load(new LinkedHashMap<>(Map.of(block, id)), tags::get);
        return block;
    }

    private Block block(final int x) {
        return blocks.computeIfAbsent(x, ignored -> {
                final Chunk chunk = chunk(x >> 4);
                return stub(Block.class, (method, args) -> switch (method) {
                    case "getWorld" -> world;
                    case "getChunk" -> chunk;
                    case "getLocation" -> new Location(world, x, 0, 0);
                    case "getX" -> x;
                    case "getY", "getZ" -> 0;
                    default -> throw new AssertionError(method);
                    });
            });
    }

    private World world() {
        final UUID id = UUID.randomUUID();
        return stub(World.class, (method, args) -> switch (method) {
            case "getUID" -> id;
            case "getMinHeight" -> 0;
            case "getMaxHeight" -> 16;
            case "getBlockAt" -> block((int) args[0]);
            default -> throw new AssertionError(method);
            });
    }

    private Chunk chunk(final int x) {
        return stub(Chunk.class, (method, args) -> switch (method) {
            case "getWorld" -> world;
            case "getX" -> x;
            case "getZ" -> 0;
            case "isLoaded" -> true;
            default -> throw new AssertionError(method);
            });
    }

    private static PersistentDataContainer tag() {
        final Map<Object, Object> values = new HashMap<>();
        return stub(PersistentDataContainer.class, (method, args) -> switch (method) {
            case "get" -> values.get(args[0]);
            case "set" -> values.put(args[0], args[2]);
            default -> throw new AssertionError(method);
            });
    }

    private static Plugin plugin() {
        return stub(Plugin.class, (method, args) -> {
                throw new AssertionError(method);
            });
    }

    private static <T> T stub(final Class<T> type, final BiFunction<String, Object[], Object> methods) {
        return type.cast(
            Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[] {type},
                (proxy, method, args) -> switch (method.getName()) {
                case "equals" -> proxy == args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                case "toString" -> type.getSimpleName() + " stub";
                default -> methods.apply(method.getName(), args);
                }
            )
        );
    }
}
