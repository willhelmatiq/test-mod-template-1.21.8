package com.example;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class MessageCommand {
    private static int openDelay = -1;

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommandManager.literal("msgui")
                .executes(ctx -> {
                    System.out.println("[TEST-MOD] Command /msgui executed");

                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null) {
                        System.out.println("[TEST-MOD] Player is null — cannot open GUI yet!");
                        return 0;
                    }

                    Screen current = client.screen;
                    if (current != null) {
                        System.out.println("[TEST-MOD] Closing current screen: " + current.getClass().getSimpleName());
                        current.onClose();
                        client.setScreen(null);
                    }
                    openDelay = 3;
                    System.out.println("[TEST-MOD] GUI scheduled to open in 3 ticks");

                    return 1;
                }));
    }

    public static void tick(Minecraft client) {
        if (openDelay > 0) {
            openDelay--;
            if (openDelay == 0) {
                System.out.println("[TEST-MOD] Opening MessageScreen after delay...");
                client.setScreen(new MessageScreen(Component.literal("Send Message")));
            }
        }
    }
}