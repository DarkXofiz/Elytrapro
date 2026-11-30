package dev.sculk.module.setting;

public final class BooleanSetting extends Setting<Boolean> {
   public BooleanSetting(String name, boolean defaultValue) {
      super(name, defaultValue);
   }

   @Override
   public BooleanSetting describe(String description) {
      super.describe(description);
      return this;
   }

   public void toggle() {
      this.set(!this.get());
   }

   @Override
   public String asString() {
      return Boolean.toString(this.get());
   }

   @Override
   public void fromString(String text) {
      if ("true".equalsIgnoreCase(text)) this.set(true);
      else if ("false".equalsIgnoreCase(text)) this.set(false);
   }
}
