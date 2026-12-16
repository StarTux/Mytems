package com.cavetale.mytems.block;

import com.cavetale.core.struct.Vec3i;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import static com.cavetale.mytems.MytemsPlugin.plugin;

/** Associates persistent renderer entities with their owning block marker in the same world. */
@RequiredArgsConstructor
public final class BlockRenderers implements Listener {
    private static final NamespacedKey ROOT = NamespacedKey.fromString("mytems:renderer_root");
    private static final NamespacedKey TYPE = NamespacedKey.fromString("mytems:renderer_type");
    private static final NamespacedKey PLACEMENT = NamespacedKey.fromString("mytems:placement_id");

    private final BlockPlacements placements;
    private final Map<OwnerChunk, Set<UUID>> deferred = new HashMap<>();

    void enable() {
        Bukkit.getPluginManager().registerEvents(this, plugin());
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                discoverLegacy(chunk);
            }
            for (Entity entity : world.getEntities()) validate(entity);
        }
    }

    void disable() {
        deferred.clear();
    }

    void prepare(final PlacedBlock placement) {
        placement.editTag(tag -> {
                if (tag.has(PLACEMENT, PersistentDataType.STRING)) return false;
                tag.set(PLACEMENT, PersistentDataType.STRING, UUID.randomUUID().toString());
                return true;
            });
    }

    public void bind(final Entity entity, final Block root) {
        final PlacedBlock placement = placements.findAt(root);
        if (placement == null || !root.equals(placement.root())) throw new IllegalArgumentException("Invalid renderer root: " + root);
        bind(entity, placement);
    }

    public void bindPart(final Entity entity, final PlacedBlock placement) {
        if (!(placement.type().behavior() instanceof BlockBehavior.RenderedParts)
            || placements.findAt(placement.block()) != placement) {
            throw new IllegalArgumentException("Invalid renderer part: " + placement);
        }
        bind(entity, placement);
    }

    private void bind(final Entity entity, final PlacedBlock placement) {
        final Block owner = placement.block();
        if (!owner.getWorld().equals(entity.getWorld())) throw new IllegalArgumentException("Renderer owner in a different world");
        prepare(placement);
        final PersistentDataContainer tag = entity.getPersistentDataContainer();
        tag.set(ROOT, PersistentDataType.INTEGER_ARRAY, Vec3i.of(owner).toArray());
        tag.set(TYPE, PersistentDataType.STRING, placement.type().id());
        tag.set(PLACEMENT, PersistentDataType.STRING, placementId(owner));
    }

    /**
     * Find owned renderers near their expected location. Adopt a legacy
     * renderer only when it is the sole match and has no owner tag.
     */
    public <T extends Entity> List<T> findNearby(final Block root, final Location center, final Class<T> entityClass,
                                                 final Predicate<T> matchesLegacy) {
        final PlacedBlock placement = placements.findAt(root);
        if (placement == null) return List.of();
        final String id = placementId(root);
        final Vec3i position = Vec3i.of(root);
        final List<T> owned = new ArrayList<>();
        final List<T> legacy = new ArrayList<>();
        for (T entity : center.getNearbyEntitiesByType(entityClass, 0.5)) {
            final Owner owner = Owner.of(entity);
            if (owner != null) {
                if (owner.position().equals(position) && owner.type().equals(placement.type().id()) && owner.placementId().equals(id)) {
                    owned.add(entity);
                }
            } else if (!entity.getPersistentDataContainer().has(ROOT) && matchesLegacy.test(entity)) {
                legacy.add(entity);
            }
        }
        if (owned.isEmpty() && legacy.size() == 1) {
            final T entity = legacy.get(0);
            bind(entity, root);
            return List.of(entity);
        }
        return owned;
    }

    public List<ItemDisplay> findItemDisplays(final Block root, final Location center, final Predicate<ItemDisplay> matchesLegacy) {
        return findNearby(root, center, ItemDisplay.class,
                          display -> display.getLocation().distanceSquared(center) < 0.0001 && matchesLegacy.test(display));
    }

    private String placementId(final Block block) {
        final PersistentDataContainer tag = placements.getTag(block);
        return tag != null ? tag.get(PLACEMENT, PersistentDataType.STRING) : null;
    }

    private void validate(final Entity entity) {
        if (!entity.isValid()) return;
        final Owner owner = Owner.of(entity);
        if (owner == null) return;
        final World world = entity.getWorld();
        final Vec3i position = owner.position();
        if (position.y < world.getMinHeight() || position.y >= world.getMaxHeight()) {
            entity.remove();
            return;
        }
        final OwnerChunk chunk = owner.chunk(world);
        if (!world.isChunkLoaded(chunk.x(), chunk.z())) {
            deferred.computeIfAbsent(chunk, ignored -> new HashSet<>()).add(entity.getUniqueId());
            return;
        }
        final Block root = position.toBlock(world);
        final PlacedBlock placement = placements.findAt(root);
        if (placement == null || !owner.type().equals(placement.type().id()) || !owner.placementId().equals(placementId(root))) {
            entity.remove();
        }
    }

    private void discoverLegacy(final Chunk chunk) {
        if (!chunk.isLoaded() || !chunk.isEntitiesLoaded()) return;
        placements.forEachPlacement(chunk, BlockRenderers::reconcile);
    }

    /** Catch up with a placement whose type was registered after its chunk was loaded. */
    void load(final PlacedBlock placement) {
        if (!(placement.type().behavior() instanceof BlockBehavior.Rendered)) return;
        if (placements.findAt(placement.block()) != placement || !placement.block().getChunk().isEntitiesLoaded()) return;
        reconcile(placement);
    }

    private static void reconcile(final PlacedBlock placement) {
        if (placement.type().behavior() instanceof BlockBehavior.Rendered rendered
            && (rendered instanceof BlockBehavior.RenderedParts || placement.block().equals(placement.root()))) {
            rendered.onRenderersLoad(placement);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onEntitiesLoad(final EntitiesLoadEvent event) {
        final Chunk chunk = event.getChunk();
        Bukkit.getScheduler().runTask(plugin(), () -> {
                discoverLegacy(chunk);
                for (Entity entity : event.getEntities()) validate(entity);
            });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onChunkLoad(final ChunkLoadEvent event) {
        final Chunk chunk = event.getChunk();
        Bukkit.getScheduler().runTask(plugin(), () -> {
                if (!chunk.isLoaded()) return;
                discoverLegacy(chunk);
                final World world = chunk.getWorld();
                final Set<UUID> entities = deferred.remove(new OwnerChunk(world, chunk.getX(), chunk.getZ()));
                if (entities != null) {
                    for (UUID uuid : entities) {
                        final Entity entity = world.getEntity(uuid);
                        if (entity != null) validate(entity);
                    }
                }
            });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onEntitiesUnload(final EntitiesUnloadEvent event) {
        for (Entity entity : event.getEntities()) {
            final Owner owner = Owner.of(entity);
            if (owner == null) continue;
            final OwnerChunk chunk = owner.chunk(entity.getWorld());
            final Set<UUID> entities = deferred.get(chunk);
            if (entities == null) continue;
            entities.remove(entity.getUniqueId());
            if (entities.isEmpty()) deferred.remove(chunk);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onWorldUnload(final WorldUnloadEvent event) {
        deferred.keySet().removeIf(chunk -> chunk.world().equals(event.getWorld()));
    }

    private record Owner(Vec3i position, String type, String placementId) {
        static Owner of(final Entity entity) {
            final PersistentDataContainer tag = entity.getPersistentDataContainer();
            final int[] coordinates = tag.get(ROOT, PersistentDataType.INTEGER_ARRAY);
            if (coordinates == null || coordinates.length != 3) return null;
            final String type = tag.get(TYPE, PersistentDataType.STRING);
            final String id = tag.get(PLACEMENT, PersistentDataType.STRING);
            return type != null && id != null ? new Owner(Vec3i.of(coordinates), type, id) : null;
        }

        OwnerChunk chunk(final World world) {
            return new OwnerChunk(world, position.x >> 4, position.z >> 4);
        }
    }

    private record OwnerChunk(World world, int x, int z) { }
}
