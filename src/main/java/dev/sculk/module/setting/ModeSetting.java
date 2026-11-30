package dev.sculk.module.setting;

public final class ModeSetting<E extends Enum<E>> extends Setting<E> {
   private final E[] values;

   public ModeSetting(String name, E defaultValue) {
      super(name, defaultValue);
      this.values = defaultValue.getDeclaringClass().getEnumConstants();
   }

   @Override
   public ModeSetting<E> describe(String description) {
      super.describe(description);
      return this;
   }

   /** Next value, wraps around at the end. */
   public void cycle() {
      this.set(this.values[(this.get().ordinal() + 1) % this.values.length]);
   }

   @Override
   public String asString() {
      return this.get().name();
   }

   @Override
   public void fromString(String text) {
      for (E value : this.values) {
         if (value.name().equalsIgnoreCase(text)) {
            this.set(value);
            return;
         }
      }
   }
}
