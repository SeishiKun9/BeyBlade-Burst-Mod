package com.beybladeburst.mod.registry;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.menu.BeybladeWorkbenchMenu;
import com.beybladeburst.mod.menu.LauncherWorkbenchMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, BeybladeBurstMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<BeybladeWorkbenchMenu>> BEYBLADE_WORKBENCH =
            MENUS.register("beyblade_workbench", () -> IMenuTypeExtension.create(BeybladeWorkbenchMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<LauncherWorkbenchMenu>> BEY_LAUNCHER_WORKBENCH =
            MENUS.register("bey_launcher_workbench", () -> IMenuTypeExtension.create(LauncherWorkbenchMenu::new));

    private ModMenus() {}
}
