package com.cavetale.mytems.block;

import static java.util.Objects.requireNonNull;

/** The definition of a registered custom block type. */
public record BlockType(String id, BlockBehavior behavior, EditPolicy editPolicy) {
    public BlockType {
        if (requireNonNull(id, "id").isBlank()) {
            throw new IllegalArgumentException("Empty block type id");
        }
        requireNonNull(behavior, "behavior");
        requireNonNull(editPolicy, "editPolicy");
    }

    /** False while the plugin owning this type is absent. */
    public boolean isHandled() {
        return !(behavior instanceof UnhandledBlock);
    }

    /** Policy for the vanilla edits handled by the registry. */
    public enum EditPolicy {
        ALLOW,
        PROTECT,
        PROTECT_EXCEPT_BREAK;
    }
}
