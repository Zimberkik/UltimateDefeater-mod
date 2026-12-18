package com.zimberkik.ultimatedefeater;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;

@Mod(UltimateDefeater.MODID)
public class UltimateDefeater {
    public static final String MODID = "ultimatedefeater";
    public static final Logger LOGGER = LogManager.getLogger();

    // Кнопки
    public static KeyBinding keyToggleDefeater; // G
    public static KeyBinding keyToggleMemes;    // X
    public static KeyBinding keyGodMode;        // P
    public static KeyBinding keyClearEffects;   // K

    // Звуки
    public static final SoundEvent STON_SOUND = new SoundEvent(new ResourceLocation(MODID, "ston")).setRegistryName("ston");
    public static final SoundEvent MEME_SOUND = new SoundEvent(new ResourceLocation(MODID, "meme_sound")).setRegistryName("meme_sound");

    public UltimateDefeater() {
        LOGGER.info("Ultimate Defeater initialized.");
        UltimateEvents.loadState();
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
            event.getRegistry().register(STON_SOUND);
            event.getRegistry().register(MEME_SOUND);
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            keyToggleDefeater = new KeyBinding("key.ultimatedefeater.toggle", GLFW.GLFW_KEY_G, "key.categories.ultimatedefeater");
            keyToggleMemes = new KeyBinding("key.ultimatedefeater.memes", GLFW.GLFW_KEY_X, "key.categories.ultimatedefeater");
            keyGodMode = new KeyBinding("key.ultimatedefeater.god", GLFW.GLFW_KEY_P, "key.categories.ultimatedefeater");
            keyClearEffects = new KeyBinding("key.ultimatedefeater.clear", GLFW.GLFW_KEY_K, "key.categories.ultimatedefeater");
            
            ClientRegistry.registerKeyBinding(keyToggleDefeater);
            ClientRegistry.registerKeyBinding(keyToggleMemes);
            ClientRegistry.registerKeyBinding(keyGodMode);
            ClientRegistry.registerKeyBinding(keyClearEffects);
        }
    }
}