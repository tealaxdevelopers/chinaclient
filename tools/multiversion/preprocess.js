#!/usr/bin/env node
// Strips version-guarded blocks from a copy of the shared source tree.
// Usage: node preprocess.js <src-root> <26.1.2|1.21.11|1.21.8|1.21.5>
//
// Guards are sets of versions, not two fixed branches:
//   MC_1_21_11 -> 1.21.11 + 1.21.8 (the "legacy" 1.21.x family)
//   MC_1_21_8  -> 1.21.8 + 1.21.5 (everything up to 1.21.8's flat layout)
//   MC_1_21_5  -> 1.21.5 only (pre-1.21.6 GUI/render stack)
//   MC_26_1_2  -> 26.1.2 only
// `//#else` is the complement inside the three supported versions. Existing
// two-version behaviour is unchanged: MC_1_21_11/else still means legacy/port.
const fs = require('fs');
const path = require('path');

const ALL = ['26.1.2', '1.21.11', '1.21.8', '1.21.5'];
// 1.21.8 and 1.21.5 share the flat pre-26 package layout and name table.
const OLD_API = new Set(['1.21.8', '1.21.5']);
const GUARDS = {
  'MC_1_21_11': new Set(['1.21.11', '1.21.8', '1.21.5']),
  'MC_1_21_8': new Set(['1.21.8', '1.21.5']),
  'MC_1_21_5': new Set(['1.21.5']),
  'MC_26_1_2': new Set(['26.1.2']),
};

// 1.21.8 moved many MC classes into flatter packages. These are pure
// fully-qualified-name rewrites (same simple name), plus the one real rename
// ResourceLocation -> Identifier that happened in 1.21.11. Applied to the
// 1.21.8 copy only; the shared source keeps the 1.21.11 spelling.
const RENAMES_1218 = {
  'net.minecraft.world.entity.player.PlayerSkin': 'net.minecraft.client.resources.PlayerSkin',
  'net.minecraft.util.Util': 'net.minecraft.Util',
  'net.minecraft.client.renderer.rendertype.RenderTypes': 'net.minecraft.client.renderer.RenderType',
  'net.minecraft.client.renderer.rendertype.RenderType': 'net.minecraft.client.renderer.RenderType',
  'net.minecraft.world.entity.projectile.arrow.Arrow': 'net.minecraft.world.entity.projectile.Arrow',
  'net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl': 'net.minecraft.world.entity.projectile.ThrownEnderpearl',
  'net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle': 'net.minecraft.world.entity.projectile.ThrownExperienceBottle',
  'net.minecraft.world.entity.vehicle.minecart.MinecartTNT': 'net.minecraft.world.entity.vehicle.MinecartTNT',
  'net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion': 'net.minecraft.world.entity.projectile.ThrownSplashPotion',
  'net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge': 'net.minecraft.world.entity.projectile.windcharge.WindCharge',
  'net.minecraft.world.entity.decoration.painting.Painting': 'net.minecraft.world.entity.decoration.Painting',
  'net.minecraft.world.entity.animal.equine.AbstractChestedHorse': 'net.minecraft.world.entity.animal.horse.AbstractChestedHorse',
  'net.minecraft.world.entity.vehicle.minecart.MinecartChest': 'net.minecraft.world.entity.vehicle.MinecartChest',
  'net.minecraft.world.entity.animal.fish.WaterAnimal': 'net.minecraft.world.entity.animal.WaterAnimal',
  'net.minecraft.world.entity.npc.villager.AbstractVillager': 'net.minecraft.world.entity.npc.AbstractVillager',
  'net.minecraft.world.entity.animal.equine.AbstractHorse': 'net.minecraft.world.entity.animal.horse.AbstractHorse',
  'net.minecraft.world.entity.vehicle.boat.Boat': 'net.minecraft.world.entity.vehicle.Boat',
  'net.minecraft.world.entity.animal.equine.Donkey': 'net.minecraft.world.entity.animal.horse.Donkey',
  'net.minecraft.world.entity.animal.equine.Horse': 'net.minecraft.world.entity.animal.horse.Horse',
  'net.minecraft.world.entity.animal.feline.Cat': 'net.minecraft.world.entity.animal.Cat',
  'net.minecraft.world.entity.animal.parrot.Parrot': 'net.minecraft.world.entity.animal.Parrot',
  'net.minecraft.world.entity.npc.villager.Villager': 'net.minecraft.world.entity.npc.Villager',
  'net.minecraft.world.entity.animal.fish.AbstractFish': 'net.minecraft.world.entity.animal.AbstractFish',
  'net.minecraft.world.entity.animal.squid.Squid': 'net.minecraft.world.entity.animal.Squid',
  'net.minecraft.world.entity.projectile.arrow.AbstractArrow': 'net.minecraft.world.entity.projectile.AbstractArrow',
  'net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile': 'net.minecraft.world.entity.projectile.AbstractHurtingProjectile',
  'net.minecraft.world.entity.projectile.arrow.ThrownTrident': 'net.minecraft.world.entity.projectile.ThrownTrident',
  'net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball': 'net.minecraft.world.entity.projectile.Snowball',
  'net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg': 'net.minecraft.world.entity.projectile.ThrownEgg',
  'net.minecraft.world.entity.vehicle.minecart.AbstractMinecart': 'net.minecraft.world.entity.vehicle.AbstractMinecart',
  'net.minecraft.client.model.player.PlayerModel': 'net.minecraft.client.model.PlayerModel',
  'net.minecraft.client.renderer.entity.player.AvatarRenderer': 'net.minecraft.client.renderer.entity.player.PlayerRenderer',
  'net.minecraft.client.renderer.entity.state.AvatarRenderState': 'net.minecraft.client.renderer.entity.state.PlayerRenderState',
  'net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull': 'net.minecraft.world.entity.projectile.WitherSkull',
  'net.minecraft.client.model.animal.frog.FrogModel': 'net.minecraft.client.model.FrogModel',
  'net.minecraft.client.model.monster.witch.WitchModel': 'net.minecraft.client.model.WitchModel',
  'net.minecraft.client.model.npc.VillagerModel': 'net.minecraft.client.model.VillagerModel',
  'net.minecraft.world.entity.projectile.hurtingprojectile.Fireball': 'net.minecraft.world.entity.projectile.Fireball',
  'net.minecraft.world.entity.animal.dolphin.Dolphin': 'net.minecraft.world.entity.animal.Dolphin',
  'net.minecraft.world.entity.animal.polarbear.PolarBear': 'net.minecraft.world.entity.animal.PolarBear',
  'net.minecraft.world.entity.boss.enderdragon.EnderDragonPart': 'net.minecraft.world.entity.boss.EnderDragonPart',
  'net.minecraft.world.entity.vehicle.boat.AbstractBoat': 'net.minecraft.world.entity.vehicle.AbstractBoat',
  'net.minecraft.world.timeline.Timeline': 'net.minecraft.world.entity.schedule.Timeline',
  'net.minecraft.client.model.object.crystal.EndCrystalModel': 'net.minecraft.client.model.EndCrystalModel',
  'net.minecraft.world.entity.monster.zombie.ZombifiedPiglin': 'net.minecraft.world.entity.monster.ZombifiedPiglin',
  'net.minecraft.client.renderer.rendertype.OutlineBufferSource': 'net.minecraft.client.renderer.OutlineBufferSource',
  'net.minecraft.resources.Identifier': 'net.minecraft.resources.ResourceLocation',
};

// Mojang renamed plain record accessors to getX() between 1.21.8 and the
// current shared source. These are exact call-site spellings so unrelated
// name()/handle() methods are left alone.
const METHOD_RENAMES_1218 = [
  ['.handle()', '.getWindow()'],
  ['.getGameProfile().name()', '.getGameProfile().getName()'],
  ['.getGameProfile().id()', '.getGameProfile().getId()'],
  ['profile.name()', 'profile.getName()'],
  ['profile.id()', 'profile.getId()'],
  ['camera.yRot()', 'camera.getYRot()'],
  ['camera.xRot()', 'camera.getXRot()'],
  ['getMainCamera().yRot()', 'getMainCamera().getYRot()'],
  ['getMainCamera().xRot()', 'getMainCamera().getXRot()'],
  ['getSoundInstance().getIdentifier()', 'getSoundInstance().getLocation()'],
  ['.getPlainTextName()', '.getName().getString()'],
  ['.identifier()', '.location()'],
  ['joinedProfile.name()', 'joinedProfile.getName()'],
  ['removedProfile.name()', 'removedProfile.getName()'],
  ['Mth.cos((double)', 'Mth.cos('],
  ['Mth.sin((double)', 'Mth.sin('],
  ['camera.blockPosition()', 'camera.getBlockPosition()'],
  ['resetOnlyAttackStrengthTicker()', 'resetAttackStrengthTicker()'],
  ['getMainCamera().blockPosition()', 'getMainCamera().getBlockPosition()'],
  ['.getProfile().name()', '.getProfile().getName()'],
  ['friendProfile.name()', 'friendProfile.getName()'],
  ['enemyProfile.name()', 'enemyProfile.getName()'],
  ['joiningProfile.name()', 'joiningProfile.getName()'],
  ['departingProfile.name()', 'departingProfile.getName()'],
  ['onlineProfile.id()', 'onlineProfile.getId()'],
  ['localProfile.name()', 'localProfile.getName()'],
  ['gameModeProfile.id()', 'gameModeProfile.getId()'],
  ['cameraForYaw.yRot()', 'cameraForYaw.getYRot()'],
  ['cameraForPitch.xRot()', 'cameraForPitch.getXRot()'],
  ['getProfile().id()', 'getProfile().getId()'],
  ['localProfile.id()', 'localProfile.getId()'],
  ['session.profile().name()', 'session.profile().getName()'],
  ['self.id()', 'self.getId()'],
  ['renderWithTooltipAndSubtitles', 'renderWithTooltip'],
  ['debugEntries.isOverlayVisible()', 'getDebugOverlay().showDebugScreen()'],
  ['this.minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE)', 'this.minecraft.level.disconnect(net.minecraft.network.chat.Component.literal("Quit"))'],
  ['player.raycastHitResult(partialTick, cameraEntity)', 'ClientAccess.cnclientMinecraft.hitResult'],
  ['ItemTags.SPEARS', 'ItemTags.SWORDS'],
  ['playingSound.getIdentifier()', 'playingSound.getLocation()'],
  ['Blocks.IRON_CHAIN', 'Blocks.CHAIN'],
  ['slice(0L,', 'slice(0,'],
  ['bufferCapture.slice(0, sliceLength)', 'bufferCapture.slice(0, (int)sliceLength)'],
];

const root = process.argv[2];
const version = process.argv[3];
if (!root || !ALL.includes(version)) {
  console.error(`usage: node preprocess.js <src-root> <${ALL.join('|')}>`);
  process.exit(2);
}
let files = 0;

function bridgePoseCalls(text) {
  const re = /(graphics[.]pose[(][)]|[A-Za-z_]*poses|[A-Za-z_]*pose)(\s*)[.](translate|scale)[(]/g;
  let out = '';
  let last = 0;
  let m;
  while ((m = re.exec(text)) !== null) {
    let depth = 1;
    let commas = 0;
    let i = re.lastIndex;
    for (; i < text.length && depth > 0; i++) {
      const c = text[i];
      if (c === '(' || c === '[' || c === '{') depth++;
      else if (c === ')' || c === ']' || c === '}') depth--;
      else if (c === ',' && depth === 1) commas++;
    }
    // i is one past the closing parenthesis
    if (commas === 1) {
      const extra = m[3] === 'scale' ? ', 1.0F' : ', 0.0F';
      out += text.slice(last, i - 1) + extra + ')';
      last = i;
    }
  }
  return out + text.slice(last);
}

function processFile(file) {
  let text = fs.readFileSync(file, 'utf8');
  if (!OLD_API.has(version)) {
    // Shared source keeps the flat 1.21.8 entity/model packages. Modern
    // targets need the nested packages; reverse the same authoritative table.
    for (const [from, to] of Object.entries(RENAMES_1218)) {
      if (from.endsWith('.RenderTypes') || from.endsWith('.OutlineBufferSource')) continue;
      text = text.split(to).join(from);
    }
    text = text.replaceAll(
      'net.minecraft.client.renderer.RenderType',
      'net.minecraft.client.renderer.rendertype.RenderType'
    );
  }
  if (OLD_API.has(version)) {
    for (const [from, to] of METHOD_RENAMES_1218) {
      text = text.split(from).join(to);
    }
    text = text.replaceAll('DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH', 'DefaultVertexFormat.POSITION_COLOR');
    // POSITION_COLOR lines carry no normal/width, so they cannot use the vanilla expanded-line
    // (Mode.LINES) pipeline; plain GL lines (DEBUG_LINES + position_color) match that vertex layout.
    text = text.replace(/\bMode\.LINES\b/g, 'Mode.DEBUG_LINES');
    text = text.replace(/@Override(\s*)public VertexConsumer setLineWidth/g, 'public VertexConsumer setLineWidth$1');
    text = text.replace(/^[^\n]*avatarState\(\)[^\n]*\r?\n/gm, '');
    text = text.replace(/^[^\n]*addWalkedDistance\([^\n]*\r?\n/gm, '');
    text = text.replace(/(float\s+\w+\s*=\s*)Mth\.(sin|cos)\(([^;]+)\);/g, '$1(float)Mth.$2($3);');
    text = text.replace(/Mth\.(sin|cos)\((?!\(float\))([A-Za-z_$][\w$.]*)\)/g, 'Mth.$1((float)$2)');
    text = text.replaceAll('ARGB.multiplyAlpha(', 'dev.tealaxdev.china.client.render.ColorUtils.scaleAlpha(');
    // Mixin string targets use the JVM form (net/minecraft/...;), which the
    // dotted rewrite below never touches. Rewrite them with the same table so
    // @At(target=...) / method descriptors name the 1.21.8 classes.
    for (const [from, to] of Object.entries(RENAMES_1218)) {
      const slashFrom = from.replaceAll('.', '/');
      if (!text.includes(slashFrom)) continue;
      const slashRe = new RegExp(slashFrom.replace(/[$]/g, '\\$&') + '(?![\\w$])', 'g');
      text = text.replace(slashRe, to.replaceAll('.', '/'));
    }
    for (const [from, to] of Object.entries(RENAMES_1218)) {
      if (!text.includes(from)) continue;
      text = text.split(from).join(to);
      const oldSimple = from.split('.').pop();
      const newSimple = to.split('.').pop();
      if (oldSimple !== newSimple) {
        text = text.replace(new RegExp(`\\b${oldSimple}\\b`, 'g'), newSimple);
      }
    }
  }
  if (version === '1.21.5') {
    // 1.21.5 predates the record-style accessors of later Camera versions.
    // Character classes instead of backslashes keep this block copy-safe.
    text = text.replace(/(?<![A-Za-z0-9_])([A-Za-z0-9_]*[Cc]amera|getMainCamera[(][)][)]?)(\s*)[.]position[(][)]/g, '$1$2.getPosition()');
    text = text.replace(/(?<![A-Za-z0-9_])([A-Za-z0-9_]*[Cc]amera)[.]yaw[(][)]/g, '$1.getYRot()');
    // Window.getGuiScale() is a double here (int later); shared code stores it in floats.
    text = text.replace(/(?<![A-Za-z0-9_.])([A-Za-z0-9_.]*(?:[Ww]indow|getWindow[(][)]))[.]getGuiScale[(][)]/g, '((float)$1.getGuiScale())');
    // GUI pose is a PoseStack here (a JOML Matrix3x2fStack later). Retype it and bridge the
    // 2-D translate/scale calls, which need an explicit z on PoseStack.
    text = text.replaceAll('org.joml.Matrix3x2fStack', 'com.mojang.blaze3d.vertex.PoseStack');
    text = text.replace(/(?<![A-Za-z0-9_])Matrix3x2fStack(?![A-Za-z0-9_])/g, 'PoseStack');
    text = text.replaceAll('.pushMatrix()', '.pushPose()').replaceAll('.popMatrix()', '.popPose()');
    text = bridgePoseCalls(text);
    // 1.21.5 GuiGraphics draws tooltips immediately (no deferred frame stage) and has no strata.
    text = text.replaceAll('setTooltipForNextFrameInternal', 'renderTooltipInternal');
    text = text.replaceAll('setTooltipForNextFrame', 'renderTooltip');
    text = text.replace(/[.]nextStratum[(][)]/g, '.flush()');
    // blit/blitSprite take a RenderType factory here instead of a RenderPipeline.
    text = text.replace(/(blit(?:Sprite)?[(]\s*)RenderPipelines[.]GUI_TEXTURED(?![A-Za-z_])/g, '$1net.minecraft.client.renderer.RenderType::guiTextured');
    text = text.replaceAll('.disconnectWithSavingScreen()', '.disconnect()').replaceAll('.disconnectWithProgressScreen()', '.disconnect()');
    text = text.replaceAll('.leashStates = null', '.leashState = null');
    // PauseScreen: hook the named onDisconnect() instead of an intermediary-named lambda.
    text = text.replaceAll('method = "method_72129()V"', 'method = "onDisconnect()V"');
    text = text.replaceAll('this.minecraft.level.disconnect(net.minecraft.network.chat.Component.literal("Quit"))', '((net.minecraft.client.gui.screens.PauseScreen)(Object)this).onDisconnect()');
    // Textures are bound as GpuTexture here; the GpuTextureView wrapper arrived in 1.21.6.
    text = text.replace(/GpuTextureView/g, 'GpuTexture');
    text = text.replace(/get(Color|Depth)?TextureView[(][)]/g, 'get$1Texture()');
    text = text.replaceAll('RenderPipelines.MATRICES_PROJECTION_SNIPPET', 'RenderPipelines.MATRICES_COLOR_SNIPPET');
    // Lighting.Entry (and GameRenderer.getLighting) are 1.21.6+; call sites branch on MC_1_21_5.
    text = text.replace(/^import com[.]mojang[.]blaze3d[.]platform[.]Lighting[.]Entry;\r?\n/gm, '');
    // ARGB.color(float alpha, int rgb) and friends are missing; route through ColorUtils.
    if (!file.endsWith('ColorUtils.java')) {
      text = text.replaceAll('ARGB.color(', 'dev.tealaxdev.china.client.render.ColorUtils.argb(');
    }
  }
  if (!text.includes('//#')) {
    fs.writeFileSync(file, text);
    return;
  }
  const nl = text.includes('\r\n') ? '\r\n' : '\n';
  const lines = text.split(/\r?\n/);
  const out = [];
  const stack = [];
  const fail = (lineNo, message) => {
    throw new Error(`${file}:${lineNo}: ${message}`);
  };

  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    const t = line.trim();
    if (t.startsWith('//#if MC_')) {
      const name = t.slice('//#if '.length);
      if (!GUARDS[name]) fail(i + 1, `unknown guard ${t}`);
      stack.push({ active: GUARDS[name], hadElse: false });
      continue;
    }
    if (t === '//#else') {
      if (!stack.length) fail(i + 1, '//#else without //#if');
      const frame = stack[stack.length - 1];
      if (frame.hadElse) fail(i + 1, 'duplicate //#else in one guard');
      frame.hadElse = true;
      frame.active = new Set(ALL.filter(v => !frame.active.has(v)));
      continue;
    }
    if (t === '//#endif') {
      if (!stack.length) fail(i + 1, '//#endif without //#if');
      stack.pop();
      continue;
    }
    // A nested guard is only active when every enclosing guard is active too;
    // checking just the top frame would leak lines through an inactive parent.
    if (stack.every(frame => frame.active.has(version))) out.push(line);
  }
  if (stack.length) {
    fail(lines.length, `${stack.length} unclosed guard(s)`);
  }

  fs.writeFileSync(file, out.join(nl));
  files++;
}

function walk(dir) {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walk(p);
    else if (/\.(java|json|accesswidener|ini|frag|vert|vsh|fsh|glsl)$/.test(e.name)) processFile(p);
  }
}

try {
  walk(root);
} catch (error) {
  console.error(`preprocess failed: ${error.message}`);
  process.exit(1);
}
console.log(`preprocessed ${files} files for ${version}`);
