Bundled mods for the Minecraft 1.21.5 build (jar-in-jar). Both jars are committed
in this folder and are nested into the output jar by build.gradle:

  ViaFabricPlus-4.1.5.jar              (Modrinth release for Minecraft 1.21.5, ~13 MB)
  baritone-meteor-1.21.5-SNAPSHOT.jar  (Meteor Maven 1.21.5-SNAPSHOT build 20250518.131358-1, ~1.6 MB)

To use other releases, replace the files and update the names in build.gradle and
resources/src/main/resources/fabric.mod.json ("jars" and "suggests").
The release workflow skips the 1.21.5 target if this folder has no .jar files.
