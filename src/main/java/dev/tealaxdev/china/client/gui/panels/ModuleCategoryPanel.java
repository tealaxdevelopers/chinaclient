package dev.tealaxdev.china.client.gui.panels;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.NamedFeature;
import dev.tealaxdev.china.client.gui.GuiElement;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.gui.components.ModuleComponent;
import dev.tealaxdev.china.client.render.TextUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.gui.components.EditBox;

public class ModuleCategoryPanel extends Panel implements ClientAccess {
   public ModuleCategory category;

   private void populateModules() {
      this.populateModules(module -> true);
   }

   private void populateModules(Predicate<Module> filter) {
      List<Module> modules = (List<Module>)ClientContext.moduleRegistry.getRegistry();
      modules.stream()
         .filter(module -> module.getCategory() == this.category && filter.test(module))
         .sorted(Comparator.comparing(NamedFeature::getName))
         .forEach(module -> {
            ModuleComponent component = new ModuleComponent(module, this, 0);
            this.children.add(component);
         });
   }

   public ModuleCategoryPanel(ModuleCategory category) {
      super(FontRenderer.capitalize(category.getName()));
      this.category = category;
      this.populateModules();
   }

   protected ModuleCategoryPanel(String name, ModuleCategory category, Predicate<Module> filter) {
      super(name);
      this.category = category;
      this.populateModules(filter);
   }

   @Override
   public void init() {
      this.updateLayout();
      super.init();
   }

   @Override
   public boolean isChildVisible(GuiElement child) {
      EditBox searchBox = ClientContext.getClickGui()
         .getSearchBox();
      if (searchBox == null) {
         return true;
      }

      if (child instanceof ModuleComponent moduleComponent && !searchBox.getValue().isEmpty()) {
         String searchValue = TextUtils.normalizeKeyboardLayout(searchBox.getValue());
         Module module = moduleComponent.getModule();
         // Modül adı ve alias'larının her ikisini de tara: kullanıcı modül
         // adını yazarak arama yaptığında da filtreleme çalışmalı.
         if (TextUtils.containsIgnoreCase(module.getName(), searchValue)) {
            return true;
         }
         for (String alias : module.getAliases()) {
            if (TextUtils.containsIgnoreCase(alias, searchValue)) {
               return true;
            }
         }
         return false;
      } else {
         return true;
      }
   }

}
