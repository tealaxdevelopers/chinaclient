package me.itsmahir.traceware.client.modules.impl.client;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.utils.system.MathUtils;
import me.itsmahir.traceware.api.utils.system.Timer;
import meteordevelopment.discordipc.DiscordIPC;
import meteordevelopment.discordipc.RichPresence;

@RegisterModule(name = "RPC", description = "Enabled the discord presence for the client.", category = Module.Category.CLIENT)
public class RPCModule extends Module {

    public ModeSetting imageMode = new ModeSetting("Image", "The mode for the discord presence image.", "Random", new String[]{"gojo", "miyamoto", "pup", "thorfinn", "totoro", "yuta", "Random"});

    private final RichPresence rpc = new RichPresence();
    private final Timer imageTimer = new Timer();
    private int ticks = 0;

    @Override
    public void onEnable() {
        DiscordIPC.start(1521515200652771368L, null);
        rpc.setStart(TraceWare.UPTIME/1000);
        setImage();
    }

    @Override
    public void onDisable() {
        DiscordIPC.stop();
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if(ticks > 0) {
            ticks--;
            return;
        }

        if (imageMode.getValue().equals("Random")) {
            if(imageTimer.hasTimeElapsed(600000)) {
                setImage();
                imageTimer.reset();
            }
        } else {
            setImage();
        }

        DiscordIPC.setActivity(rpc);
        ticks = 200;
    }

    private void setImage() {
        String image = imageMode.getValue();
        if (image.equals("Random")) {
            String[] images = {"gojo", "miyamoto", "pup", "thorfinn", "totoro", "yuta"};
            image = images[(int) MathUtils.random(images.length, 0)];
        }
        rpc.setLargeImage(image, TraceWare.MOD_NAME);
        rpc.setSmallImage("traceware", TraceWare.MOD_VERSION);
    }
}