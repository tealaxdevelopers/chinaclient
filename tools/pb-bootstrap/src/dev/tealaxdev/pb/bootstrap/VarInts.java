package dev.tealaxdev.pb.bootstrap;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

final class VarInts {
   private VarInts() {
   }

   static int read(DataInputStream input) throws IOException {
      int value = 0;
      int position = 0;
      while (true) {
         byte current = input.readByte();
         value |= (current & 0x7F) << position;
         if ((current & 0x80) == 0) {
            return value;
         }
         position += 7;
         if (position >= 32) {
            throw new IOException("VarInt too big");
         }
      }
   }

   static void write(OutputStream output, int value) throws IOException {
      while ((value & 0xFFFFFF80) != 0) {
         output.write(value & 0x7F | 0x80);
         value >>>= 7;
      }
      output.write(value);
   }

   static String readString(DataInputStream input) throws IOException {
      int length = read(input);
      if (length < 0 || length > 32767) {
         throw new IOException("String too long");
      }
      byte[] bytes = new byte[length];
      input.readFully(bytes);
      return new String(bytes, StandardCharsets.UTF_8);
   }

   static void writeString(OutputStream output, String value) throws IOException {
      byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
      write(output, bytes.length);
      output.write(bytes);
   }
}
