package pl.kiwi.easyeq;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;

public class EasyEq implements ModInitializer {
    public static final String MOD_ID = "easyeq";

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("full-eq")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    openSelection(player);
                    return Command.SINGLE_SUCCESS;
                })
            )
        );
    }

    private static void openSelection(ServerPlayer player) {
        SimpleContainer buttons = new SimpleContainer(27);
        buttons.setItem(11, named(Items.DIAMOND_CHESTPLATE, "§bDIAMOND FULL EQ", "§7Kliknij, aby odebrać diamentowy zestaw"));
        buttons.setItem(15, named(Items.NETHERITE_CHESTPLATE, "§5NETHERITE FULL EQ", "§7Kliknij, aby odebrać netherytowy zestaw"));
        player.openMenu(new SimpleMenuProvider((syncId, inventory, owner) ->
            new ChestMenu(MenuType.GENERIC_9x3, syncId, inventory, buttons, 3) {
                @Override
                public void clicked(int slotId, int button, ClickType clickType, Player clicker) {
                    if (slotId == 11) {
                        giveSet((ServerPlayer) clicker, false);
                        clicker.closeHandledScreen();
                        return;
                    }
                    if (slotId == 15) {
                        giveSet((ServerPlayer) clicker, true);
                        clicker.closeHandledScreen();
                        return;
                    }
                    super.clicked(slotId, button, clickType, clicker);
                }
            }, Component.literal("§6✦ easyEq — wybierz zestaw ✦")));
    }

    private static ItemStack named(Item item, String name, String lore) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return stack;
    }

    private static void giveSet(ServerPlayer player, boolean netherite) {
        Item helmet = netherite ? Items.NETHERITE_HELMET : Items.DIAMOND_HELMET;
        Item chest = netherite ? Items.NETHERITE_CHESTPLATE : Items.DIAMOND_CHESTPLATE;
        Item legs = netherite ? Items.NETHERITE_LEGGINGS : Items.DIAMOND_LEGGINGS;
        Item boots = netherite ? Items.NETHERITE_BOOTS : Items.DIAMOND_BOOTS;
        Item pickaxe = netherite ? Items.NETHERITE_PICKAXE : Items.DIAMOND_PICKAXE;
        Item axe = netherite ? Items.NETHERITE_AXE : Items.DIAMOND_AXE;
        Item shovel = netherite ? Items.NETHERITE_SHOVEL : Items.DIAMOND_SHOVEL;
        Item hoe = netherite ? Items.NETHERITE_HOE : Items.DIAMOND_HOE;

        add(player, helmet, chest, legs, boots, pickaxe, axe, shovel, hoe,
             Items.ELYTRA, Items.GOLDEN_APPLE, Items.GOLDEN_APPLE, Items.TOTEM_OF_UNDYING);
    }

    private static void add(ServerPlayer player, Item... items) {
        for (Item item : items) {
            ItemStack stack = new ItemStack(item);
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
    }
}
