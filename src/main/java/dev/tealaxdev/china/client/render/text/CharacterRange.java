package dev.tealaxdev.china.client.render.text;

import dev.tealaxdev.china.client.utils.inventory.CharacterConsumer;

import java.util.Collection;
import java.util.function.IntConsumer;

public interface CharacterRange {
   default void addTo(Collection characters) {
      this.forEachCharacter(characters::add);
   }

   /**
    * Visits the range as full Unicode code points.
    *
    * <p>The default keeps the legacy char-based contract: it is only correct
    * for BMP data. Ranges that can describe supplementary code points override
    * it so a code point above U+FFFF is not truncated by the {@code (char)}
    * cast in {@link #forEachCharacter(CharacterConsumer)}.
    *
    * @param consumer receives every code point in the range
    */
   default void forEachCodePoint(IntConsumer consumer) {
      this.forEachCharacter(character -> consumer.accept(character));
   }

   void forEachCharacter(CharacterConsumer consumer);
}
