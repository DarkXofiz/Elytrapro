package dev.sculk.module.setting;

public abstract class Setting<T> {
   private final String name;
   private String description = "";
   private T value;

   protected Setting(String name, T defaultValue) {
      this.name = name;
      this.value = defaultValue;
   }

   public Setting<T> describe(String description) {
      this.description = description;
      return this;
   }

   public String getName() {
      return this.name;
   }

   public String getDescription() {
      return this.description;
   }

   public T get() {
      return this.value;
   }

   public void set(T value) {
      this.value = value;
   }

   /** Value as text for the config file. */
   public abstract String asString();

   /** Reads a value written by asString(); bad input is ignored. */
   public abstract void fromString(String text);
}
