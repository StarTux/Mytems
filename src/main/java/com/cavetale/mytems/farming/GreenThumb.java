package com.cavetale.mytems.farming;

import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.tree.FruitTree;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.core.font.Unicode.tiny;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.util.Items.tooltip;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.GRAY;
import static net.kyori.adventure.text.format.NamedTextColor.GREEN;

@Getter
@RequiredArgsConstructor
public final class GreenThumb implements Mytem {
    private final Mytems key;
    private final Component displayName = text("Green Thumb", GREEN);
    private ItemStack prototype;

    @Override
    public void enable() {
        prototype = new ItemStack(key.material);
        tooltip(
            prototype,
            displayName,
            textOfChildren(
                Mytems.MOUSE_RIGHT,
                text(tiny(" inspect plant"), GRAY)
            )
        );
        key.markItemStack(prototype);
    }

    @Override
    public ItemStack createItemStack() {
        return prototype.clone();
    }

    @Override
    public void onPlayerRightClick(final PlayerInteractEvent event, final Player player, final ItemStack item) {
        final Block block = event.getClickedBlock();
        final PlacedBlock part = block == null ? null : blockRegistry().getPlacements().findAt(block);
        showInspection(player, part, event);
    }

    public static void showInspection(final Player player, final PlacedBlock part, final Cancellable event) {
        final List<String> lines = part == null ? List.of() : inspect(part, Instant.now(), false);
        if (lines.isEmpty()) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, SoundCategory.MASTER, 0.6f, 0.7f);
            return;
        }
        event.setCancelled(true);
        player.playSound(player.getLocation(), Sound.ITEM_BONE_MEAL_USE, SoundCategory.MASTER, 0.7f, 1.2f);
        for (final String line : lines) {
            player.sendMessage(text(line, GREEN));
        }
    }

    public static List<String> inspect(final PlacedBlock part, final Instant now, final boolean detailed) {
        final List<String> lines = switch (part.type().behavior()) {
        case PlantSegments.Column column -> column.inspect(part);
        case FruitTree tree -> tree.inspect(part, now, detailed);
        case CropBlock plant -> inspectCrop(plant, part.root(), now);
        default -> List.of();
        };
        if (lines.isEmpty()) return lines;
        final Block root = part.root();
        if (root != null && GrowthLock.isLocked(root)) {
            return List.of(lines.getFirst(), "Growth locked · Breaking this plant drops nothing.");
        }
        return lines;
    }

    private static List<String> inspectCrop(final CropBlock plant, final Block soil, final Instant now) {
        if (soil == null || !plant.getRules().accepts(soil.getType())) return List.of("The soil is unavailable.");
        final PersistentDataContainer tag = blockRegistry().getPlacements().getTag(soil);
        if (tag == null) return List.of("The crop is unavailable.");
        final CropRules rules = plant.getRules();
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        final int stage = plant.stageIndex(tag);
        final List<String> lines = new ArrayList<>();
        lines.add(plant.getVariety().getDisplayName() + " · Stage " + (stage + 1) + "/" + plant.getStages().size()
                  + " · " + age + "/" + rules.growthDays() + " growth days");
        if (rules instanceof DragonbloomRules) {
            lines.add(DragonbloomRules.moonInfo(soil.getWorld()));
            if (plant.isRipe(tag)) {
                lines.add(DragonbloomRules.blooms(soil.getWorld())
                          ? "Right-click the sand to harvest."
                          : "Mature · Waiting for midnight under a full moon.");
            } else if (soil.getRelative(0, 1, 0).getLightFromSky() < CropTick.MINIMUM_SKY_LIGHT) {
                lines.add("Needs more daylight.");
            } else if (stage < 2 && !plant.getStages().get(2).canPlace(soil)) {
                lines.add("Needs two blocks of space above the sand.");
            }
            return lines;
        }
        if (rules instanceof SpicyFigRules) {
            if (plant.isRipe(tag)) lines.add("Right-click the nylium to harvest.");
            return lines;
        }
        if (rules instanceof EndStoneRules) {
            if (plant.isRipe(tag)) {
                lines.add(rules.doesRegrow() ? "Right-click the end stone to harvest." : "Left-click the end stone to harvest.");
            }
            return lines;
        }
        if (rules instanceof GlowrootRules glowroot) {
            final Block above = soil.getRelative(0, 1, 0);
            final int sky = above.getLightFromSky();
            final int light = above.getLightFromBlocks();
            lines.add("Skylight " + sky + " · Block light " + light + " · Emits " + glowroot.emittedLight(stage));
            if (plant.isRipe(tag)) {
                lines.add("Ready to harvest with a left-click.");
            } else {
                if (sky > 0) lines.add("Block all skylight to grow.");
                if (light < glowroot.minBlockLight()) lines.add("Needs block light of at least " + glowroot.minBlockLight() + ".");
            }
            return lines;
        }
        if (rules instanceof NetherWartRules wart) {
            if (plant.isRipe(tag)) {
                lines.add("Ready to harvest with a left-click.");
            } else if (!wart.habitat().allows(soil)) {
                lines.add("Needs " + wart.habitat().description() + ".");
            } else {
                lines.add(NetherWartRules.hasLavaSource(soil) ? "Warm enough." : "Needs a lava source next to the soul sand. Diagonals count.");
            }
            return lines;
        }
        final SeasonalCropRules seasonal = (SeasonalCropRules) rules;
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) {
            lines.add("Waiting for the farming season.");
            return lines;
        }
        final Climate climate = Climate.of(soil);
        final CropLifetime lifetime = seasonal.lifetime();
        if (plant.expired(tag, soil, now)) {
            lines.add("This plant has reached the end of its life.");
            return lines;
        }
        if (lifetime.limitedPerennial()) {
            lines.add("Off-seasons survived " + FarmingKeys.DORMANCIES.getInt(tag, 0) + "/" + lifetime.maxDormancies());
        }
        if (rules.doesRegrow()) {
            final int used = FarmingKeys.REGROWTHS.getInt(tag, 0);
            if (!lifetime.canRegrow(used, climate)) {
                lines.add("Final harvest. Replant after picking.");
            } else if (lifetime.maxRegrowths() != CropLifetime.UNLIMITED) {
                lines.add("Harvests remaining " + (1 + lifetime.maxRegrowths() - used));
            }
        }
        if (plant.getVariety() == PlantVariety.CANDY_GRAPE) {
            final int sugar = CandyGrape.sugar(tag);
            lines.add("Sugar " + sugar + "/" + CandyGrape.CAPACITY
                      + " · " + CandyGrape.COST + " per harvest");
            if (stage == plant.getStages().size() - 2 && sugar < CandyGrape.COST) {
                lines.add("Needs sugar to fruit. Right-click the farmland with sugar.");
            }
        } else if (plant.getVariety() == PlantVariety.TURBO_COFFEE) {
            final int charge = TurboCoffee.charge(tag);
            lines.add("Lightning charge " + charge + "/" + TurboCoffee.CAPACITY + " · 1 per harvest");
            if (stage == plant.getStages().size() - 2 && charge == 0) {
                lines.add("Needs a lightning strike within " + TurboCoffee.RADIUS + " blocks to fruit.");
            }
        } else if (plant.getVariety() == PlantVariety.SUNSET_TEA) {
            final long stored = SunsetTea.stored(tag);
            final long cost = SunsetTea.PER_HARVEST.toMillis();
            lines.add("Rain charges " + stored / cost + "/" + SunsetTea.CAPACITY + " · 1 per harvest");
            if (stored < cost * SunsetTea.CAPACITY) {
                lines.add("Rain toward next charge " + (stored % cost) / 1000 + "/" + SunsetTea.PER_HARVEST.toSeconds() + " seconds");
            }
            if (stage == plant.getStages().size() - 2 && stored < cost) lines.add("Needs rain to produce tea leaves.");
        }
        final boolean growing = seasonal.canGrow(climate, season.season());
        lines.add(climate.getDisplayName() + " · " + season.season().getDisplayName()
                  + (growing ? " · Growing season" : " · Dormant"));
        final Block above = soil.getRelative(0, 1, 0);
        if (rules instanceof MushroomRules mushroom) {
            final int sky = above.getLightFromSky();
            final int artificial = above.getLightFromBlocks();
            lines.add("Light " + Math.max(sky, artificial) + " (sky " + sky + ", block " + artificial
                      + ") · Maximum " + mushroom.maxLight()
                      + (mushroom.allowsLight(sky, artificial) ? "" : " · Too bright"));
        }
        if (!growing) return lines;
        if (plant.canHarvest(tag, soil, now)) {
            lines.add(rules.doesRegrow() ? "Ready to harvest with a right-click." : "Ready to harvest with a left-click.");
            return lines;
        }
        if (!seasonal.perennial() && plant.skippedOffSeason(tag, climate, now)) {
            lines.add("Growth will restart on the next tick.");
            return lines;
        }
        if (rules instanceof PitayaRules pitaya) {
            lines.add(pitaya.allowsLight(above.getLightFromSky(), above.getLightFromBlocks()) ? "Enough daylight" : "Needs more daylight");
        }
        if (rules instanceof FarmlandRules field && soil.getBlockData() instanceof Farmland farmland) {
            final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(tag)
                && now.isBefore(FarmingKeys.LAST_DRINK.getInstant(tag).plus(field.watering().getDrinkInterval()));
            final boolean watered = farmland.getMoisture() == farmland.getMaximumMoisture();
            lines.add((hydrated ? "Hydrated" : watered ? "Water available" : "Needs water") + " · "
                      + (field.allowsLight(above.getLightFromSky(), above.getLightFromBlocks()) ? "Enough daylight" : "Needs more daylight"));
        }
        final int next = plant.stageForAge(soil, age + 1);
        if (next != stage && !plant.getStages().get(next).canPlace(soil)) lines.add("The next stage needs more room.");
        return lines;
    }
}
