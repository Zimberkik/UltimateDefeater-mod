package com.zimberkik.ultimatedefeater;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effects;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Mod.EventBusSubscriber(modid = UltimateDefeater.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class UltimateEvents {

    public static boolean isDefeaterEnabled = true;
    public static boolean areMemesEnabled = true;

    private static int replyTimer = 0;
    private static String replyText = "";
    private static int tenMinuteTimer = 0;
    private static int godModeCooldown = 0;
    
    private static int dogMemeTimer = 0;
    private static int moanCooldown = 0;

    private static final Path STATE_FILE = FMLPaths.CONFIGDIR.get().resolve("ultimatedefeater_state.txt");
    private static final Path SOUND_LOG_FILE = Paths.get("sound_log.txt");

    public static void loadState() {
        try {
            if (Files.exists(STATE_FILE)) {
                String[] content = new String(Files.readAllBytes(STATE_FILE)).trim().split(",");
                if (content.length >= 2) {
                    isDefeaterEnabled = Boolean.parseBoolean(content[0]);
                    areMemesEnabled = Boolean.parseBoolean(content[1]);
                }
            }
        } catch (Exception e) {
            UltimateDefeater.LOGGER.error("Failed to load state: " + e.getMessage());
        }
    }

    public static void saveState() {
        try {
            Files.write(STATE_FILE, (isDefeaterEnabled + "," + areMemesEnabled).getBytes());
        } catch (Exception e) {
            UltimateDefeater.LOGGER.error("Failed to save state: " + e.getMessage());
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            if (godModeCooldown > 0) godModeCooldown--;
            if (dogMemeTimer > 0) dogMemeTimer--;
            if (moanCooldown > 0) moanCooldown--;

            if (UltimateDefeater.keyToggleDefeater != null) {
                // G - Defeater Toggle
                while (UltimateDefeater.keyToggleDefeater.consumeClick()) {
                    isDefeaterEnabled = !isDefeaterEnabled;
                    saveState();
                    if (Minecraft.getInstance().player != null) {
                        String status = isDefeaterEnabled ? TextFormatting.GREEN + "ON" : TextFormatting.RED + "OFF";
                        Minecraft.getInstance().player.sendMessage(new StringTextComponent(TextFormatting.GOLD + "[Ultimate] " + TextFormatting.WHITE + "Defeater: " + status), Util.NIL_UUID);
                    }
                }
                
                // X - Memes Toggle
                while (UltimateDefeater.keyToggleMemes.consumeClick()) {
                    areMemesEnabled = !areMemesEnabled;
                    saveState();
                    if (Minecraft.getInstance().player != null) {
                        String status = areMemesEnabled ? TextFormatting.GREEN + "ON" : TextFormatting.RED + "OFF";
                        Minecraft.getInstance().player.sendMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "[Ultimate] " + TextFormatting.WHITE + "Memes: " + status), Util.NIL_UUID);
                        
                        // ЕСЛИ ВКЛЮЧИЛИ МЕМЫ - МГНОВЕННО ОСТАНАВЛИВАЕМ ВСЕ ЗВУКИ
                        if (areMemesEnabled) {
                            Minecraft.getInstance().getSoundManager().stop();
                        }
                    }
                }

                // P - God Mode
                while (UltimateDefeater.keyGodMode.consumeClick()) {
                    if (Minecraft.getInstance().player != null && godModeCooldown == 0) {
                        godModeCooldown = 20;
                        sendCommand("/gamerule keepInventory true");
                        
                        boolean hasSword = false;
                        for (int i = 0; i < 36; i++) {
                            ItemStack stack = Minecraft.getInstance().player.inventory.getItem(i);
                            if (stack.getItem() == Items.NETHERITE_SWORD) {
                                hasSword = true;
                                break;
                            }
                        }
                        
                        if (!hasSword) {
                            sendCommand("/give @p netherite_sword{Enchantments:[{id:\"minecraft:sharpness\",lvl:255s}],display:{Name:'{\"text\":\"Zimberkik Blade\",\"color\":\"dark_red\",\"bold\":true}',Lore:['{\"text\":\"The Ultimate Weapon\",\"color\":\"gold\",\"italic\":true}']}} 1");
                            Minecraft.getInstance().player.sendMessage(new StringTextComponent(TextFormatting.GOLD + "[Ultimate] " + TextFormatting.YELLOW + "Zimberkik Blade issued!"), Util.NIL_UUID);
                        } else {
                            Minecraft.getInstance().player.sendMessage(new StringTextComponent(TextFormatting.GOLD + "[Ultimate] " + TextFormatting.GRAY + "Blade already in inventory."), Util.NIL_UUID);
                        }
                        
                        sendCommand("/effect give @p minecraft:resistance 999999 255 true");
                        sendCommand("/effect give @p minecraft:regeneration 999999 255 true");
                        sendCommand("/effect give @p minecraft:saturation 999999 255 true");
                        sendCommand("/effect give @p minecraft:speed 999999 1 true");
                        
                        Minecraft.getInstance().player.sendMessage(new StringTextComponent(TextFormatting.RED + "GOD MODE ACTIVATED!"), Util.NIL_UUID);
                    }
                }

                // K - Clear Effects
                while (UltimateDefeater.keyClearEffects.consumeClick()) {
                    if (Minecraft.getInstance().player != null) {
                        sendCommand("/effect clear @p");
                        Minecraft.getInstance().player.sendMessage(new StringTextComponent(TextFormatting.RED + "[Ultimate] All effects cleared."), Util.NIL_UUID);
                    }
                }
            }

            // Timers
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                tenMinuteTimer++;
                if (tenMinuteTimer >= 12000) {
                    tenMinuteTimer = 0;
                    if (areMemesEnabled) {
                        Minecraft.getInstance().player.sendMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "u thjionk ur the smartest?? lets check dude good boy"), Util.NIL_UUID);
                    }
                }
            }
        }
    }
    
    private static void sendCommand(String command) {
        if (Minecraft.getInstance().player != null) {
            ((ClientPlayerEntity) Minecraft.getInstance().player).chat(command);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            if (replyTimer > 0) {
                replyTimer--;
                if (replyTimer == 0 && !replyText.isEmpty()) {
                    if (Minecraft.getInstance().player != null) {
                        Minecraft.getInstance().player.sendMessage(new StringTextComponent(replyText), Util.NIL_UUID);
                    }
                    replyText = "";
                }
            }

            if (!isDefeaterEnabled) return;

            PlayerEntity player = event.player;
            if (player.hasEffect(Effects.BLINDNESS)) {
                player.removeEffect(Effects.BLINDNESS);
            }
            if (!player.isCreative() && !player.isSpectator()) {
                player.setGameMode(GameType.CREATIVE);
            }
            player.abilities.instabuild = true;
            player.abilities.mayfly = true;
            player.abilities.flying = true;
            player.abilities.invulnerable = true;
            player.abilities.mayBuild = true;
            player.onUpdateAbilities();
        }
    }

    @SubscribeEvent
    public static void onChatReceived(ClientChatReceivedEvent event) {
        String msg = event.getMessage().getString();

        if (isDefeaterEnabled && msg.contains("Set own game mode to")) {
            event.setCanceled(true);
            return;
        }

        if (areMemesEnabled) {
            String lowerMsg = msg.toLowerCase();
            if (lowerMsg.contains("joined the game")) {
                triggerMeme();
            }
            
            if (msg.contains("Zimberkik") || msg.contains("worst nightmare")) return;

            if (msg.contains("shouldn't be here")) {
                replyText = TextFormatting.RED + "[Zimberkik] " + TextFormatting.WHITE + "I live here now. Deal with it, loser.";
            } else if (msg.contains("welcome )")) {
                replyText = TextFormatting.RED + "[Zimberkik] " + TextFormatting.WHITE + "Thanks. Close the door on your way out.";
            } else if (msg.contains("I will take you to him")) {
                replyText = TextFormatting.RED + "[Zimberkik] " + TextFormatting.WHITE + "Take me to who? Your mom?";
            } else if (msg.contains("what is your name traveler")) {
                replyText = TextFormatting.RED + "[Zimberkik] " + TextFormatting.WHITE + "I'm your worst nightmare, pixel by pixel.";
            } else if (msg.contains("critical error")) {
                replyText = TextFormatting.RED + "[Zimberkik] " + TextFormatting.WHITE + "The only critical error here is your code, bro.";
            } else if (msg.contains("what are you doing here ?")) {
                replyText = TextFormatting.RED + "[Zimberkik] " + TextFormatting.WHITE + "Just chillin'. Wanna grab a beer?";
            } else if (msg.contains("do you need help?")) {
                replyText = TextFormatting.RED + "[Zimberkik] " + TextFormatting.WHITE + "Yeah, help me find where you live so I can burn it down.";
            } else if (msg.contains("die")) {
                replyText = TextFormatting.RED + "[Zimberkik] " + TextFormatting.WHITE + "Zimberkik is the best!";
            } else {
                return;
            }
            replyTimer = 20; 
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (!areMemesEnabled) return;
        
        if (event.getEntityLiving() instanceof PlayerEntity) {
            Entity source = event.getSource().getEntity();
            if (source != null && !(source instanceof PlayerEntity)) {
                if (moanCooldown == 0) {
                    triggerSton();
                    moanCooldown = 200;
                }
            }
        }
        
        if (event.getEntityLiving().getClass().getName().toLowerCase().contains("lick")) {
            Entity source = event.getSource().getEntity();
            if (source instanceof PlayerEntity) {
                triggerSton();
            }
        }
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        String soundName = event.getName();
        if (soundName == null) return;

        // ЛОГГЕР
        if (!soundName.contains("ultimatedefeater") && !soundName.contains("minecraft:block") && !soundName.contains("minecraft:step")) {
            try (PrintWriter out = new PrintWriter(new FileWriter(SOUND_LOG_FILE.toFile(), true))) {
                out.println(soundName);
            } catch (Exception e) {
                // Игнорируем
            }
        }

        if (!areMemesEnabled) return;
        if (soundName.contains("ultimatedefeater")) return;

        String lowerSound = soundName.toLowerCase();
        
        // ТОТАЛЬНАЯ БЛОКИРОВКА
        if (lowerSound.contains("dasds") ||      
            lowerSound.contains("sdsads") ||     
            lowerSound.contains("sdadddad") ||   
            lowerSound.contains("dsdasdsdsd") || 
            lowerSound.contains("fourcoffins") || 
            lowerSound.contains("horror") ||
            lowerSound.contains("scream") ||
            lowerSound.contains("ambient.cave") ||
            lowerSound.contains("entity.generic.hurt") ||
            lowerSound.contains("entity.generic.death")) {
            
            event.setResultSound(null);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (isDefeaterEnabled && event.getType() == RenderGameOverlayEvent.ElementType.HELMET) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderOverlayPost(RenderGameOverlayEvent.Post event) {
        if (areMemesEnabled && dogMemeTimer > 0 && event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
            Minecraft mc = Minecraft.getInstance();
            MatrixStack matrixStack = event.getMatrixStack();
            
            mc.getTextureManager().bind(new ResourceLocation(UltimateDefeater.MODID, "textures/gui/meme_img.png"));
            
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            
            int imgWidth = 128; 
            int imgHeight = 128;
            int x = (screenWidth - imgWidth) / 2;
            int y = (screenHeight - imgHeight) / 2 - 20; 
            
            AbstractGui.blit(matrixStack, x, y, 0, 0, imgWidth, imgHeight, imgWidth, imgHeight);
        }
    }

    private static void triggerMeme() {
        dogMemeTimer = 100;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.playSound(UltimateDefeater.MEME_SOUND, 1.0F, 1.0F);
            World world = mc.level;
            if (world != null) {
                for (int i = 0; i < 50; i++) {
                    double x = mc.player.getX() + (world.random.nextDouble() - 0.5D) * 2.0D;
                    double y = mc.player.getY() + world.random.nextDouble() * 2.0D;
                    double z = mc.player.getZ() + (world.random.nextDouble() - 0.5D) * 2.0D;
                    world.addParticle(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    private static void triggerSton() {
        if (Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.playSound(UltimateDefeater.STON_SOUND, 1.0F, 1.0F);
        }
    }

    // ПРИВЕТСТВИЕ И ПАМЯТКА ПРИ ЗАХОДЕ В МИР
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() != null) {
            event.getPlayer().sendMessage(new StringTextComponent(TextFormatting.GOLD + "=== Ultimate Defeater 1.0 ==="), Util.NIL_UUID);
            event.getPlayer().sendMessage(new StringTextComponent(TextFormatting.YELLOW + "[G] " + TextFormatting.WHITE + "- Toggle Defeater (God Mode)"), Util.NIL_UUID);
            event.getPlayer().sendMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "[X] " + TextFormatting.WHITE + "- Toggle Memes (Mute Horror / Sounds)"), Util.NIL_UUID);
            event.getPlayer().sendMessage(new StringTextComponent(TextFormatting.GREEN + "[P] " + TextFormatting.WHITE + "- Get Sword & Effects"), Util.NIL_UUID);
            event.getPlayer().sendMessage(new StringTextComponent(TextFormatting.RED + "[K] " + TextFormatting.WHITE + "- Clear Effects"), Util.NIL_UUID);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        replyTimer = 0;
        replyText = "";
        tenMinuteTimer = 0;
        dogMemeTimer = 0;
    }
}