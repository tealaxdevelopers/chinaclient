package dev.tealaxdev.china.client.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.function.Predicate;

public final class NumberSetting<N extends Number> extends Setting<N> implements CyclingTextSetting {
   private String unit = "";

   @Override
   public boolean matchesText(String text) {
      N current = this.getValue();
      if (text == null || current == null) {
         return false;
      }
      try {
         double currentValue = current.doubleValue();
         return Double.compare(currentValue, Double.parseDouble(text)) == 0;
      } catch (NumberFormatException invalidNumber) {
         return false;
      }
   }

   public NumberSetting(String name, N defaultValue, N minimumValue, N maximumValue, Predicate<? super N> visibility) {
      super(name, defaultValue, minimumValue, maximumValue, visibility);
   }

   public NumberSetting(String name, N defaultValue, N minimumValue, N maximumValue) {
      super(name, defaultValue, minimumValue, maximumValue);
   }

   /**
    * The numeric type this setting was declared with.
    *
    * <p>The lower bound is used as the reference because it is set from the
    * declaration and never re-serialised, while the current value can be
    * corrupted by an old or hand-edited config (an Integer setting stored as
    * a Double), which would then poison every later conversion and make the
    * {@code (Integer) getValue()} casts at call sites crash.</p>
    */
   public Class<?> getDeclaredNumberType() {
      Number reference = this.getMinimumValue() != null ? this.getMinimumValue() : super.getValue();
      return reference != null ? reference.getClass() : Double.class;
   }

   @Override
   public N getValue() {
      N current = super.getValue();
      if (current == null || this.getDeclaredNumberType().isInstance(current)) {
         return current;
      }
      return this.convertToValueType(current);
   }

   @Override
   public void fromJson(JsonElement json) {
      if (json == null || !json.isJsonPrimitive()) {
         return;
      }
      try {
         this.setNumber(this.readNumber(
            json::getAsDouble,
            json::getAsInt,
            json::getAsFloat,
            json::getAsLong,
            json::getAsShort,
            json::getAsByte
         ));
      } catch (NumberFormatException | UnsupportedOperationException | IllegalStateException ignored) {
      }
   }

   @Override
   public JsonElement toJson() {
      N current = this.getValue();
      // Gson refuses to serialise NaN/Infinity, which would abort saving the whole config file.
      if (current != null && !Double.isFinite(current.doubleValue())) {
         current = this.getDefaultValue();
      }
      return new JsonPrimitive(current);
   }

   @Override
   public void setValueFromText(String text) {
      if (text == null) {
         return;
      }
      try {
         this.setNumber(this.readNumber(
            () -> Double.parseDouble(text),
            () -> Integer.parseInt(text),
            () -> Float.parseFloat(text),
            () -> Long.parseLong(text),
            () -> Short.parseShort(text),
            () -> Byte.parseByte(text)
         ));
      } catch (NumberFormatException invalidNumber) {
      }
   }

   /**
    * Runs only the parser that matches the declared numeric type.
    *
    * <p>Every candidate is a lazy supplier so a parser for an unrelated type
    * never runs (and can never reject a value the declared type accepts).</p>
    */
   private Number readNumber(
      NumberParser doubleValue,
      NumberParser intValue,
      NumberParser floatValue,
      NumberParser longValue,
      NumberParser shortValue,
      NumberParser byteValue
   ) {
      Class<?> type = this.getDeclaredNumberType();
      if (type == Double.class) {
         return doubleValue.parse();
      }
      if (type == Integer.class) {
         return intValue.parse();
      }
      if (type == Float.class) {
         return floatValue.parse();
      }
      if (type == Short.class) {
         return shortValue.parse();
      }
      if (type == Byte.class) {
         return byteValue.parse();
      }
      return longValue.parse();
   }

   @FunctionalInterface
   private interface NumberParser {
      Number parse();
   }

   public void setNumber(Number number) {
      if (number == null || this.getValue() == null || !Double.isFinite(number.doubleValue())) {
         return;
      }
      super.setValue(this.convertToValueType(number));
   }

   @SuppressWarnings("unchecked")
   private N convertToValueType(Number number) {
      Class<?> type = this.getDeclaredNumberType();
      Number converted;
      if (type == Double.class) {
         converted = number.doubleValue();
      } else if (type == Integer.class) {
         converted = number.intValue();
      } else if (type == Float.class) {
         converted = number.floatValue();
      } else if (type == Short.class) {
         converted = number.shortValue();
      } else if (type == Byte.class) {
         converted = number.byteValue();
      } else {
         converted = number.longValue();
      }
      // The runtime type was chosen from the declared type, so the erased cast
      // is safe: N is bound to that same type by the constructor arguments.
      return (N)converted;
   }

   public String getUnit() {
      return this.unit;
   }

   @Override
   public void parseValue(String text) {
      CyclingTextSetting.super.parseValue(text);
   }

   @Override
   public void setValue(N value) {
      this.setNumber(value);
   }

   public NumberSetting<N> withUnit(String unit) {
      this.unit = unit;
      return this;
   }
}
