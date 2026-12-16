package com.cavetale.mytems.block;

/**
 * Stands in for a marked block while the plugin owning its type is absent.
 * The marker, its data and its renderers stay untouched until the type is registered.
 */
final class UnhandledBlock implements BlockBehavior {
    private static final UnhandledBlock INSTANCE = new UnhandledBlock();

    private UnhandledBlock() { }

    static BlockType type(final String id) {
        return new BlockType(id, INSTANCE, BlockType.EditPolicy.PROTECT);
    }
}
