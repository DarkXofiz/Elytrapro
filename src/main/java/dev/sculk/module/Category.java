package dev.sculk.module;

public enum Category {
   COMBAT("Combat");

   private final String displayName;

   Category(String displayName) {
      this.displayName = displayName;
   }

   public String getDisplayName() {
      return this.displayName;
   }
}
