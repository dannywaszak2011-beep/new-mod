package de.pvpfarben;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class PvpFarben implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("pvpfarben", "main"));
        // Standard: B (GLFW-Code 66), in den Steuerungsoptionen aenderbar
        KeyMapping open = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.pvpfarben.open", InputConstants.Type.KEYSYM, 66, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) {
                if (client.screen == null) client.setScreen(new MenuScreen());
            }
        });
    }
}
