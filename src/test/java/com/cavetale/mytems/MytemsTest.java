package com.cavetale.mytems;

import com.cavetale.core.font.DefaultFont;
import com.cavetale.core.font.Font;
import com.cavetale.core.font.VanillaEffects;
import com.cavetale.core.font.VanillaItems;
import com.cavetale.core.font.VanillaPaintings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.junit.Test;

public final class MytemsTest {
    final Set<Character> characterSet = new HashSet<>();

    @Test
    public void test() {
        for (Mytems mytems : Mytems.values()) {
            if (mytems.material == null) {
                throw new IllegalStateException(mytems + ": material is null!");
            }
            if (mytems.character != (char) 0) {
                if (characterSet.contains(mytems.character)) {
                    int num = (int) mytems.character;
                    throw new IllegalStateException(mytems + ": duplicate character: " + num + " 0x" + Integer.toHexString(num));
                }
                characterSet.add(mytems.character);
            }
            for (Character it : mytems.characters) {
                if (it == null || it == (char) 0 || it == mytems.character) continue;
                if (characterSet.contains(it)) {
                    int num = (int) it;
                    throw new IllegalStateException(mytems + ": duplicate character: " + num + " 0x" + Integer.toHexString(num));
                }
                characterSet.add(it);
            }
        }
        testCore(DefaultFont.class);
        testCore(VanillaEffects.class);
        testCore(VanillaPaintings.class);
        testCore(VanillaItems.class);
        testCharacters();
    }

    /**
     * Check for clashes with Core.  Must be called after the
     * characterSet has been populated.
     */
    private <E extends Enum<E> & Font> void testCore(Class<E> clazz) {
        for (E font : clazz.getEnumConstants()) {
            char value = font.getCharacter();
            if (characterSet.contains(value)) {
                throw new IllegalStateException("Core Clash: " + clazz.getSimpleName() + "." + font.name() + ": " + strint((int) value));
            }
            characterSet.add(value);
        }
    }

    private void testCharacters() {
        // Character
        List<Character> characterList = new ArrayList<>(characterSet);
        Collections.sort(characterList);
        char min = characterList.get(0);
        char max = min;
        System.out.println("MIN " + strint(min));
        for (int i = 1; i < characterList.size(); i += 1) {
            char chr = characterList.get(i);
            if (chr == (max + (char) 1)) {
                max = chr;
            } else {
                System.out.println("Character Range " + strint((int) min)
                                   + "..." + strint((int) max)
                                   + " (" + ((int) max - (int) min + 1) + ")");
                min = chr;
                System.out.println("GAP " + ((int) chr - (int) max - 1));
                max = chr;
            }
        }
        System.out.println("Character Range " + strint((int) min)
                           + "..." + strint((int) max)
                           + " (" + ((int) max - (int) min + 1) + ")");
    }

    private String strint(int in) {
        return "0x" + Integer.toHexString(in).toUpperCase();
    }

    /**
     * Icons must be a glyph if they are part of a title or not square.
     */
    @Test
    public void testIcons() {
        for (Mytems mytems : Mytems.values()) {
            final boolean glyph = mytems.character != (char) 0;
            if (!glyph && (mytems.isEssential() || mytems.pixelWidth != 16)) {
                throw new IllegalStateException(mytems + ": character required");
            }
            if (glyph && !mytems.isEssential() && mytems.pixelWidth == 16) {
                throw new IllegalStateException(mytems + ": not essential, so it should be a sprite");
            }
            if (!mytems.hasModel && !mytems.component.equals(Component.empty())) {
                throw new IllegalStateException(mytems + ": icon without a model");
            }
            if (glyph && !(mytems.component instanceof TextComponent)) {
                throw new IllegalStateException(mytems + ": expected a glyph");
            }
            mytems.preprocessAnimationFrames();
            if (mytems.isAnimated() && !glyph) {
                throw new IllegalStateException(mytems + ": sprite with server side animation");
            }
        }
    }
}
