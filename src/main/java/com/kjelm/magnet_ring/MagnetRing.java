package com.kjelm.magnet_ring;

import com.kjelm.magnet_ring.component.ModDataComponents;
import com.kjelm.magnet_ring.item.MagnetRingItem;
import com.kjelm.magnet_ring.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.tooltip.TooltipAppender;
import net.neoforged.neoforge.event.RegisterTooltipAppendersEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(MagnetRing.MODID)
public class MagnetRing {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "magnet_ring";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "magnet_ring" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "magnet_ring" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "magnet_ring" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Creates a creative tab with the id "magnet_ring:example_tab" for the example item, that is placed after the combat tab
    @SuppressWarnings("unused")
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAGNET_RING_TAB = CREATIVE_MODE_TABS.register("magnet_ring_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.magnet_ring")) //The language key for the title of your CreativeModeTab
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> ModItems.MAGNET_RING.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.MAGNET_RING.get());// Add the example item to the tab. For your own tabs, this method is preferred over the event
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public MagnetRing(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (magnet_ring) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        ModDataComponents.register(modEventBus);
        ModItems.register(modEventBus);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        modEventBus.addListener(this::registerTooltips);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.MAGNET_RING);
        }
    }

    private void registerTooltips(RegisterTooltipAppendersEvent event) {
        event.registerComponentAppenderBeforeAll(
                ModDataComponents.CHARGE,
                TooltipAppender.createComponentAppender(
                        ModDataComponents.CHARGE.get(),
                        charge -> (context, lines, flag, components) -> lines.accept(
                                Component.translatable("tooltip.magnet_ring.charge", charge, MagnetRingItem.MAX_CHARGE)
                                        .withStyle(ChatFormatting.GOLD)
                        )
                ));
        event.registerComponentAppenderBefore(
                ModDataComponents.ACTIVE,
                ModDataComponents.MODE.get(),
                TooltipAppender.createComponentAppender(
                        ModDataComponents.ACTIVE.get(),
                        active -> (context, lines, flag, components) -> lines.accept(
                                Component.translatable(active ? "tooltip.magnet_ring.on" : "tooltip.magnet_ring.off")
                                        .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.RED)
                        )
                ));
        event.registerComponentAppenderBefore(
                ModDataComponents.MODE,
                ModDataComponents.CHARGE.get(),
                TooltipAppender.createComponentAppender(
                        ModDataComponents.MODE.get(),
                        mode -> (context, lines, flag, components) -> lines.accept(
                                Component.translatable("message.magnet_ring.mode", mode.getDisplayName())
                                        .withStyle(ChatFormatting.AQUA)
                        )
                ));

    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();
        if (level.isClientSide()) return;
        if (level.getGameTime() % 20 != 0) return;
        var enderChest = player.getEnderChestInventory();

        for (int slot = 0; slot < enderChest.getContainerSize(); slot++) {
            ItemStack stack = enderChest.getItem(slot);
            if (stack.is(ModItems.MAGNET_RING.get())) {
                int charge = MagnetRingItem.getCharge(stack);
                boolean isActive = MagnetRingItem.isActive(stack);

                if (isActive) {
                    stack.set(ModDataComponents.ACTIVE.get(), false);
                }
                if (charge < MagnetRingItem.MAX_CHARGE) {
                    int chargeAmount = hasChargeItem(enderChest) ? 10 : 1;
                    stack.set(ModDataComponents.CHARGE.get(), Math.min(charge + chargeAmount, MagnetRingItem.MAX_CHARGE));
                }
            }
        }
    }

    public static boolean hasChargeItem(PlayerEnderChestContainer enderChest) {
        for (int slot = 0; slot < enderChest.getContainerSize(); slot++) {
            ItemStack stack = enderChest.getItem(slot);
            if (stack.is(Items.CREEPER_HEAD)) {
                return true;
            }
        }
        return false;
    }
}
