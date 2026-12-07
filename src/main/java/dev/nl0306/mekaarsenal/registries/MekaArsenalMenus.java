package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.turret.TurretMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekaArsenalMenus {

    private MekaArsenalMenus() {
    }

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MekaArsenal.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<TurretMenu>> TURRET =
          MENUS.register("turret", () -> new MenuType<>(TurretMenu::new, FeatureFlags.VANILLA_SET));
}
