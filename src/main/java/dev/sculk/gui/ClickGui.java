package dev.sculk.gui;

import dev.sculk.module.Category;
import dev.sculk.module.Module;
import dev.sculk.module.ModuleManager;
import dev.sculk.module.setting.BooleanSetting;
import dev.sculk.module.setting.ModeSetting;
import dev.sculk.module.setting.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * One panel (Combat) with the modules inside it.
 * Tap a module to switch it on or off, tap the "&gt;" at its right edge to open its settings
 * (right click on the module does the same). Tap a setting to change it. Drag the header to move the panel.
 */
public final class ClickGui extends Screen {
   private static final int WIDTH = 140;
   private static final int HEADER_H = 18;
   private static final int ROW_H = 18;
   private static final int ARROW_W = 20;

   private static final int COL_DIM = 0x88000000;
   private static final int COL_HEADER = 0xFF6B3FA0;
   private static final int COL_ROW = 0xEE16161C;
   private static final int COL_ROW_HOVER = 0xEE24242E;
   private static final int COL_ON = 0xEE4B2C75;
   private static final int COL_SETTING = 0xEE101015;
   private static final int COL_TEXT = 0xFFFFFFFF;
   private static final int COL_TEXT_OFF = 0xFFB4B4C0;
   private static final int COL_ACCENT = 0xFFB98CFF;

   // panel position is kept while the game runs
   private static int panelX = 20;
   private static int panelY = 20;

   private final Set<Module> expanded = new HashSet<>();
   private boolean dragging;
   /** Module whose key is being chosen right now, null when no key is awaited. */
   private Module listening;

   private static final class Row {
      final int y;
      final Module module;
      final Setting<?> setting;
      final boolean keyRow;

      Row(int y, Module module, Setting<?> setting, boolean keyRow) {
         this.y = y;
         this.module = module;
         this.setting = setting;
         this.keyRow = keyRow;
      }
   }

   public ClickGui() {
      super(Text.literal("ClickGUI"));
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   @Override
   public void removed() {
      ModuleManager.save();
   }

   private List<Row> layout() {
      List<Row> rows = new ArrayList<>();
      int y = panelY + HEADER_H;
      for (Module module : ModuleManager.inCategory(Category.COMBAT)) {
         rows.add(new Row(y, module, null, false));
         y += ROW_H;
         if (this.expanded.contains(module)) {
            for (Setting<?> setting : module.getSettings()) {
               rows.add(new Row(y, module, setting, false));
               y += ROW_H;
            }
            rows.add(new Row(y, module, null, true));
            y += ROW_H;
         }
      }
      return rows;
   }

   private static boolean inside(double mx, double my, int x, int y, int w, int h) {
      return mx >= x && mx < x + w && my >= y && my < y + h;
   }

   private static String keyName(int key) {
      if (key < 0) return "NONE";
      try {
         return InputUtil.fromKeyCode(key, -1).getLocalizedText().getString();
      } catch (Exception e) {
         return "KEY " + key;
      }
   }

   private static String settingText(Setting<?> setting) {
      if (setting instanceof BooleanSetting b) return setting.getName() + ": " + (b.get() ? "ON" : "OFF");
      return setting.getName() + ": " + setting.asString();
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      context.fill(0, 0, this.width, this.height, COL_DIM);

      List<Row> rows = this.layout();
      int bottom = panelY + HEADER_H + rows.size() * ROW_H;

      context.fill(panelX, panelY, panelX + WIDTH, panelY + HEADER_H, COL_HEADER);
      context.drawText(this.textRenderer, Category.COMBAT.getDisplayName(), panelX + 6, panelY + 5, COL_TEXT, false);

      String hint = null;
      for (Row row : rows) {
         boolean hover = inside(mouseX, mouseY, panelX, row.y, WIDTH, ROW_H);
         int textY = row.y + 5;
         if (row.keyRow) {
            context.fill(panelX, row.y, panelX + WIDTH, row.y + ROW_H, hover ? COL_ROW_HOVER : COL_SETTING);
            context.fill(panelX, row.y, panelX + 2, row.y + ROW_H, COL_ACCENT);
            String text = this.listening == row.module ? "Key: press a key" : "Key: " + keyName(row.module.getKey());
            context.drawText(this.textRenderer, text, panelX + 10, textY,
                  this.listening == row.module ? COL_ACCENT : COL_TEXT, false);
            if (hover) hint = "Tap, then press a key. Backspace clears, Esc cancels";
         } else if (row.setting == null) {
            int bg = row.module.isEnabled() ? COL_ON : (hover ? COL_ROW_HOVER : COL_ROW);
            context.fill(panelX, row.y, panelX + WIDTH, row.y + ROW_H, bg);
            context.drawText(this.textRenderer, row.module.getName(), panelX + 6, textY,
                  row.module.isEnabled() ? COL_TEXT : COL_TEXT_OFF, false);
            {
               String arrow = this.expanded.contains(row.module) ? "v" : ">";
               context.drawText(this.textRenderer, arrow,
                     panelX + WIDTH - ARROW_W / 2 - this.textRenderer.getWidth(arrow) / 2, textY, COL_ACCENT, false);
            }
            if (hover) hint = row.module.getDescription();
         } else {
            context.fill(panelX, row.y, panelX + WIDTH, row.y + ROW_H, hover ? COL_ROW_HOVER : COL_SETTING);
            context.fill(panelX, row.y, panelX + 2, row.y + ROW_H, COL_ACCENT);
            context.drawText(this.textRenderer, settingText(row.setting), panelX + 10, textY, COL_TEXT, false);
            if (hover) hint = row.setting.getDescription();
         }
      }

      if (hint != null && !hint.isEmpty()) {
         context.drawText(this.textRenderer, hint, panelX, bottom + 4, COL_TEXT_OFF, true);
      }
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      this.listening = null;
      if (inside(mouseX, mouseY, panelX, panelY, WIDTH, HEADER_H)) {
         if (button == 0) this.dragging = true;
         return true;
      }
      for (Row row : this.layout()) {
         if (!inside(mouseX, mouseY, panelX, row.y, WIDTH, ROW_H)) continue;
         if (row.keyRow) {
            if (button == 0) this.listening = row.module;
         } else if (row.setting == null) {
            boolean arrow = mouseX >= panelX + WIDTH - ARROW_W;
            if (button == 1 || arrow) {
               if (!this.expanded.remove(row.module)) this.expanded.add(row.module);
            } else if (button == 0) {
               row.module.toggle();
               ModuleManager.save();
            }
         } else if (button == 0 || button == 1) {
            if (row.setting instanceof BooleanSetting b) b.toggle();
            else if (row.setting instanceof ModeSetting<?> m) m.cycle();
            ModuleManager.save();
         }
         return true;
      }
      return super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.listening != null) {
         if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
            this.listening.setKey(-1);
            ModuleManager.save();
         } else if (keyCode != GLFW.GLFW_KEY_ESCAPE) {
            this.listening.setKey(keyCode);
            ModuleManager.save();
         }
         this.listening = null;
         return true;
      }
      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   @Override
   public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
      if (this.dragging && button == 0) {
         panelX = (int) Math.max(0, Math.min(this.width - WIDTH, panelX + deltaX));
         panelY = (int) Math.max(0, Math.min(this.height - HEADER_H, panelY + deltaY));
         return true;
      }
      return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.dragging = false;
      return super.mouseReleased(mouseX, mouseY, button);
   }
}
