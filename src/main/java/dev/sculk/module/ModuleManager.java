package dev.sculk.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.elytrapro.client.ElytraProClient;
import dev.sculk.module.modules.combat.NoVelocity;
import dev.sculk.module.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
   private static final List<Module> MODULES = new ArrayList<>();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   private ModuleManager() {
   }

   public static void init() {
      MODULES.clear();
      MODULES.add(new NoVelocity());
      load();
   }

   public static List<Module> all() {
      return MODULES;
   }

   public static List<Module> inCategory(Category category) {
      List<Module> result = new ArrayList<>();
      for (Module module : MODULES) {
         if (module.getCategory() == category) result.add(module);
      }
      return result;
   }

   public static <T extends Module> T get(Class<T> type) {
      for (Module module : MODULES) {
         if (type.isInstance(module)) return type.cast(module);
      }
      return null;
   }

   private static Path file() {
      return FabricLoader.getInstance().getConfigDir().resolve("elytrapro-clickgui.json");
   }

   public static void save() {
      Map<String, Map<String, String>> data = new LinkedHashMap<>();
      for (Module module : MODULES) {
         Map<String, String> values = new LinkedHashMap<>();
         values.put("enabled", Boolean.toString(module.isEnabled()));
         values.put("key", Integer.toString(module.getKey()));
         for (Setting<?> setting : module.getSettings()) values.put(setting.getName(), setting.asString());
         data.put(module.getName(), values);
      }
      try {
         Files.writeString(file(), GSON.toJson(data), StandardCharsets.UTF_8);
      } catch (IOException e) {
         ElytraProClient.LOGGER.error("Could not save clickgui config", e);
      }
   }

   private static void load() {
      Path file = file();
      if (!Files.exists(file)) return;
      try {
         Map<String, Map<String, String>> data = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8),
               new TypeToken<Map<String, Map<String, String>>>() { }.getType());
         if (data == null) return;
         for (Module module : MODULES) {
            Map<String, String> values = data.get(module.getName());
            if (values == null) continue;
            for (Setting<?> setting : module.getSettings()) {
               String text = values.get(setting.getName());
               if (text != null) setting.fromString(text);
            }
            try {
               String key = values.get("key");
               if (key != null) module.setKey(Integer.parseInt(key));
            } catch (NumberFormatException ignored) {
               module.setKey(-1);
            }
            module.setEnabled("true".equalsIgnoreCase(values.get("enabled")));
         }
      } catch (Exception e) {
         ElytraProClient.LOGGER.error("Could not read clickgui config", e);
      }
   }
}
