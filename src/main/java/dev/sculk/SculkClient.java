package dev.sculk;

import dev.sculk.gui.ClickGui;
import dev.sculk.module.Module;
import dev.sculk.module.ModuleManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** Sets up the modules and the ways to open the ClickGUI: the key (Right Shift) and the /clickgui command. */
public final class SculkClient {
   private SculkClient() {
   }

   public static void init() {
      ModuleManager.init();

      KeyBinding openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "ClickGUI", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "ElytraPro"));
      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         while (openKey.wasPressed()) {
            if (client.currentScreen == null && client.player != null) client.setScreen(new ClickGui());
         }
      });

      // module keys: one toggle per key press, only while no screen is open
      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         if (client.getWindow() == null) return;
         long window = client.getWindow().getHandle();
         boolean canToggle = client.currentScreen == null && client.player != null;
         for (Module module : ModuleManager.all()) {
            int key = module.getKey();
            boolean down = key >= 0 && InputUtil.isKeyPressed(window, key);
            if (down && !module.isKeyHeld() && canToggle) {
               module.toggle();
               ModuleManager.save();
            }
            module.setKeyHeld(down);
         }
      });

      ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("clickgui").executes(context -> {
               MinecraftClient mc = MinecraftClient.getInstance();
               mc.send(() -> mc.setScreen(new ClickGui()));
               return 1;
            })));
   }
}
