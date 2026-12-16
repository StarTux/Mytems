package com.cavetale.mytems.farming.inspection;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import static net.kyori.adventure.text.Component.join;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.JoinConfiguration.separator;
import static net.kyori.adventure.text.format.NamedTextColor.*;

/** Complete diagnostics for the admin command. Never shown by Green Thumb. */
public final class PlantDebug {
    private final List<Component> lines = new ArrayList<>();

    public PlantDebug(final String name) {
        lines.add(text(name, GREEN));
    }

    public static Component field(final String label, final Object value) {
        return textOfChildren(
            text(label + " ", GRAY),
            text(String.valueOf(value), WHITE)
        );
    }

    /** One line of related fields. */
    public PlantDebug row(final Component... fields) {
        lines.add(join(separator(text(" · ", DARK_GRAY)), fields));
        return this;
    }

    /** A condition worth noticing, such as the reason for a stall. */
    public PlantDebug note(final String value) {
        lines.add(text(value, YELLOW));
        return this;
    }

    public List<Component> lines() {
        return List.copyOf(lines);
    }
}
