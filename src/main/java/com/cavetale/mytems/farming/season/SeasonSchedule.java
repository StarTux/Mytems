package com.cavetale.mytems.farming.season;

import com.cavetale.mytems.farming.Climate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public record SeasonSchedule(Map<Climate, Set<SeasonWindow>> windows) {
    public SeasonSchedule {
        final Map<Climate, Set<SeasonWindow>> copy = new EnumMap<>(Climate.class);
        windows.forEach((climate, phases) -> copy.put(climate, Set.copyOf(phases)));
        windows = Collections.unmodifiableMap(copy);
    }

    public static SeasonSchedule of(final Set<Climate> climates, final Season... seasons) {
        return ofWindows(climates, SeasonWindow.forSeasons(seasons));
    }

    public static SeasonSchedule growth(final Season... seasons) {
        // Existing crops can finish even if their site is reclassified into a different climate.
        return ofWindows(Set.of(Climate.values()), SeasonWindow.growthWindows(seasons));
    }

    private static SeasonSchedule ofWindows(final Set<Climate> climates, final Set<SeasonWindow> phases) {
        final Map<Climate, Set<SeasonWindow>> windows = new EnumMap<>(Climate.class);
        for (Climate climate : climates) windows.put(climate, phases);
        return new SeasonSchedule(windows);
    }

    public boolean allows(final Climate climate, final SeasonWindow season) {
        return windows.getOrDefault(climate, Set.of()).contains(season);
    }

    public String describe(final Climate climate) {
        final Set<SeasonWindow> selected = windows.getOrDefault(climate, Set.of());
        final List<String> names = new ArrayList<>();
        for (Season season : Season.values()) {
            final Set<SeasonWindow> fullSeason = SeasonWindow.forSeasons(season);
            if (selected.containsAll(fullSeason)) {
                names.add(season.getDisplayName().toLowerCase(Locale.ROOT));
                continue;
            }
            for (SeasonWindow window : fullSeason) {
                if (selected.contains(window)) names.add(window.getDisplayName().toLowerCase(Locale.ROOT));
            }
        }
        return String.join(", ", names);
    }
}
