package dev.tealaxdev.china.client.modules.render;

import java.io.DataOutput;
import org.jetbrains.annotations.NotNull;

public class CountingDataOutput implements DataOutput {
   private int byteCount;

   public int getByteCount() {
      return this.byteCount;
   }

   @Override
   public void write(int value) {
      this.byteCount++;
   }

   @Override
   public void write(byte[] bytes) {
      this.byteCount += bytes.length;
   }

   @Override
   public void write(byte @NotNull [] bytes, int offset, int length) {
      this.byteCount += length;
   }

   @Override
   public void writeBoolean(boolean value) {
      this.byteCount++;
   }

   @Override
   public void writeByte(int value) {
      this.byteCount++;
   }

   @Override
   public void writeShort(int value) {
      int previousCount = this.byteCount;
      this.byteCount = previousCount
         + 2;
   }

   @Override
   public void writeChar(int value) {
      int previousCount = this.byteCount;
      this.byteCount = previousCount + 2;
   }

   @Override
   public void writeInt(int value) {
      int previousCount = this.byteCount;
      this.byteCount = previousCount + 4;
   }

   @Override
   public void writeLong(long value) {
      int previousCount = this.byteCount;
      this.byteCount = previousCount
         + 8;
   }

   @Override
   public void writeFloat(float value) {
      int previousCount = this.byteCount;
      this.byteCount = previousCount + 4;
   }

   @Override
   public void writeDouble(double value) {
      int previousCount = this.byteCount;
      this.byteCount = previousCount + 8;
   }

   @Override
   public void writeBytes(String value) {
      int previousCount = this.byteCount;
      String text = value;
      this.byteCount = previousCount + text.length();
   }

   @Override
   public void writeChars(String value) {
      int previousCount = this.byteCount;
      this.byteCount = previousCount + value.length() * 2;
   }

   @Override
   public void writeUTF(@NotNull String value) {
      // DataOutput.writeUTF uses modified UTF-8: NUL takes two bytes and each
      // UTF-16 code unit of a surrogate pair takes three, so a plain UTF-8
      // length undercounts both.
      int utfLength = 0;
      for (int index = 0; index < value.length(); index++) {
         char character = value.charAt(index);
         if (character >= 0x0001 && character <= 0x007F) {
            utfLength += 1;
         } else if (character <= 0x07FF) {
            utfLength += 2;
         } else {
            utfLength += 3;
         }
      }
      this.byteCount += utfLength + 2;
   }

}
