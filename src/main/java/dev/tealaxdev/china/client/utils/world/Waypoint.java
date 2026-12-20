package dev.tealaxdev.china.client.utils.world;

import dev.tealaxdev.china.client.utils.chat.ChatUtils;

import dev.tealaxdev.china.client.managers.CommandRegistry;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.utils.math.MathUtils;

import com.google.gson.annotations.SerializedName;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.phys.Vec3;

public class Waypoint implements NamedEntry {
   @SerializedName("x")
   private final double x;
   @SerializedName("y")
   private final double y;
   @SerializedName("z")
   private final double z;
   @SerializedName("name")
   private final String name;
   @SerializedName("dimension")
   private final String dimension;
   @SerializedName("server")
   private final String server;
   @SerializedName("toggled")
   private boolean toggled;
   private transient Vec3 cachedPosition;

   public Vec3 getPosition() {
      if (this.cachedPosition == null) {
         this.cachedPosition = new Vec3(
            this.x,
            this.y,
            this.z
         );
      }

      return this.cachedPosition;
   }

   public double distanceTo(Vec3 position) {
      Vec3 waypointPosition = this.getPosition();
      return position.distanceTo(waypointPosition);
   }

   public String getDimension() {
      return this.dimension;
   }

   private int getDisplayColor() {
      int color;
      if (this.isToggled()) {
         color = -1;
      } else {
         Integer disabledColor = ChatFormatting.GRAY.getColor();
         color = disabledColor;
      }

      return color;
   }

   public double roundCoordinate(double coordinate) {
      byte decimalPlaces = 1;
      return MathUtils.floorToDecimals(coordinate, decimalPlaces);
   }

   public String getServer() {
      return this.server;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public Waypoint(String name, double x, double y, double z, String dimension, String server) {
      this.x = this.roundCoordinate(x);
      this.y = this.roundCoordinate(y);
      this.z = this.roundCoordinate(z);
      this.dimension = dimension;
      this.server = server;
      this.name = name;
      // Cache the rounded values that are persisted, not the raw arguments:
      // otherwise the immediate position differed from the one restored
      // after a config reload and aim/click targets drifted by up to 0.05m.
      this.cachedPosition = new Vec3(this.x, this.y, this.z);
      this.toggled = true;
   }

   public Waypoint(String name, Vec3 position, String dimension, String server) {
      this(name, position.x, position.y, position.z, dimension, server);
   }

   public boolean isToggled() {
      return this.toggled;
   }

   public double getZ() {
      return this.z;
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }

   public void setToggled(boolean toggled) {
      this.toggled = toggled;
   }

   @Override
   public Component getDisplayComponent() {

      Object[] infoArguments = new Object[7];
      infoArguments[0] = this.name;
      double infoX = this.x;
      infoArguments[1] = infoX;
      double infoY = this.y;
      infoArguments[2] = infoY;
      double infoZ = this.z;
      infoArguments[3] = infoZ;

      infoArguments[4] = this.dimension;

      infoArguments[5] = this.server;
      boolean infoToggled = this.toggled;
      infoArguments[6] = infoToggled;
      Object[] infoFormatArguments = infoArguments;
      String infoFormat = "%s's info:\nx: %.1f\ny: %.1f\nz: %.1f\ndimension: %s\nserver: %s\ntoggled: %b";
      String infoText = String.format(infoFormat, infoFormatArguments);
      Object[] commandArguments = new Object[2];

      commandArguments[0] = CommandRegistry.getPrefix();
      commandArguments[1] = quoteArgument(this.getName());
      Object[] commandFormatArguments = commandArguments;
      String commandFormat = "%swaypoints toggle %s";
      String toggleCommand = commandFormat.formatted(commandFormatArguments);
      ShowText hoverEvent = new ShowText(Component.literal(infoText).withStyle((UnaryOperator<Style>)(hoverStyle -> {
         ChatFormatting hoverFormatting = ChatFormatting.GRAY;
         return hoverStyle.applyFormat(hoverFormatting);
      })));
      RunCommand clickEvent = new RunCommand(toggleCommand);
      String displayName = this.name;
      return Component.literal(displayName).withStyle((UnaryOperator<Style>)nameStyle -> {

         Style hoveredStyle = nameStyle.withHoverEvent(hoverEvent);
         Style clickedStyle = hoveredStyle.withClickEvent(clickEvent);
         return ChatUtils.withDynamicColor(clickedStyle, (Supplier<Integer>)this::getDisplayColor);
      });
   }

   /**
    * Case-insensitive lookup used by the walk/elytra commands. The remove,
    * rename and toggle command branches and the registry's duplicate check all
    * compare names ignoring case, so a case-sensitive match here made
    * ";waypoints walk My Base" fail for a waypoint created as "my base".
    */
   public boolean matches(String requestedName, String requestedServer) {
      String waypointName = this.getName();
      if (waypointName == null || requestedName == null || !waypointName.equalsIgnoreCase(requestedName)) {
         return false;
      }
      String waypointServer = this.getServer();
      return waypointServer != null && requestedServer != null && waypointServer.equalsIgnoreCase(requestedServer);
   }

   /**
    * Wraps a value in quotes when it needs it to survive as a single Brigadier
    * token in the click command, escaping backslashes and the chosen quote.
    * Mirrors {@code dev.tealaxdev.china.client.commands.Command#quoteArgument}.
    */
   private static String quoteArgument(String value) {
      if (value == null || value.isEmpty()) {
         return "";
      }
      char quote = value.indexOf('"') >= 0 && value.indexOf('\'') < 0 ? '\'' : '"';
      if (value.chars().noneMatch(Character::isWhitespace)
         && value.indexOf('"') < 0
         && value.indexOf('\'') < 0
         && value.indexOf('\\') < 0) {
         return value;
      }
      // Brigadier's StringReader treats backslashes as escapes (inside and
      // outside quotes) and starts a quoted segment on any quote character, so
      // the backslash and the chosen quote must be escaped to round-trip.
      String escaped = value.replace("\\", "\\\\").replace(String.valueOf(quote), "\\" + quote);
      return quote + escaped + quote;
   }

}
