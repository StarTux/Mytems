package com.cavetale.mytems;

import com.cavetale.core.command.CommandNode;
import com.cavetale.core.command.CommandWarn;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.PlacedBlock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.*;

@RequiredArgsConstructor
public final class MytemsBlockCommand {
    private final CommandNode blockNode;

    public void enable() {
        blockNode.addChild("tick").denyTabCompletion()
            .description("Trigger random block tick")
            .playerCaller(this::tick);
    }

    private void tick(Player player) {
        final Block block = player.getTargetBlockExact((int) player.getAttribute(Attribute.BLOCK_INTERACTION_RANGE).getValue());
        if (block == null) {
            throw new CommandWarn("No target block");
        }
        final PlacedBlock placement = blockRegistry().getPlacements().findAt(block);
        if (placement == null) {
            throw new CommandWarn("No block entry: " + Vec3i.of(block));
        }
        if (!(placement.type().behavior() instanceof BlockBehavior.RandomTicking ticking)) {
            throw new CommandWarn("Block type has no random tick: " + placement.type().id());
        }
        requireEntitiesLoaded(block);
        ticking.randomTick(placement, Instant.now());
        player.sendMessage(textOfChildren(text("Block ticked: ", YELLOW),
                                          text("" + Vec3i.of(block), WHITE)));
    }

    private static void requireEntitiesLoaded(final Block block) {
        if (!block.getChunk().isEntitiesLoaded()) {
            throw new CommandWarn("Chunk entities are still loading at " + Vec3i.of(block));
        }
    }
}
