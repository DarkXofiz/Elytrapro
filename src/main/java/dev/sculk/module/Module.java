package dev.sculk.module;

import dev.sculk.module.setting.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
   private final String name;
   private final String description;
   private final Category category;
   private final List<Setting<?>> settings = new ArrayList<>();
   private boolean enabled;
   private int key = -1;
   private boolean keyHeld;

   protected Module(String name, String description, Category category) {
      this.name = name;
      this.description = description;
      this.category = category;
   }

   protected void addSettings(Setting<?>... added) {
      Collections.addAll(this.settings, added);
   }

   public String getName() {
      return this.name;
   }

   public String getDescription() {
      return this.description;
   }

   public Category getCategory() {
      return this.category;
   }

   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean enabled) {
      if (this.enabled == enabled) return;
      this.enabled = enabled;
      if (enabled) this.onEnable();
      else this.onDisable();
   }

   /** GLFW key code that toggles the module, -1 = no key. */
   public int getKey() {
      return this.key;
   }

   public void setKey(int key) {
      this.key = key;
   }

   public boolean isKeyHeld() {
      return this.keyHeld;
   }

   public void setKeyHeld(boolean keyHeld) {
      this.keyHeld = keyHeld;
   }

   public void toggle() {
      this.setEnabled(!this.enabled);
   }

   protected void onEnable() {
   }

   protected void onDisable() {
   }

   protected MinecraftClient getMC() {
      return MinecraftClient.getInstance();
   }
}
