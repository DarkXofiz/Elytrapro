package dev.elytrapro.client;

import dev.elytrapro.gui.ElytraProScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ElytraProClient implements ClientModInitializer {
    public static final String MOD_ID = "elytrapro";
    /** Used for real errors only. */
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Opens the ClickGUI. Default Keypad *, and it can be changed under Options, Controls. */
    public static KeyBinding GUI_KEY;

    @Override
    public void onInitializeClient() {
        GUI_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.elytrapro.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_KP_MULTIPLY, "category.elytrapro"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (GUI_KEY.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ElytraProScreen(null));
            }
            AutoElytra.tick(mc);
        });
    }
}
