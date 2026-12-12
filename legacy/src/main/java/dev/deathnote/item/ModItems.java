package dev.deathnote.item;

import dev.deathnote.DeathNote;
import dev.deathnote.item.custom.DeathNoteItem;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;

//? if >=1.9 {
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffects;
//?}

import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.items.api.ItemEvents;
import net.ornithemc.osl.items.api.ItemRegistry;
import net.ornithemc.osl.items.impl.ItemRegistryImpl;

//? if <1.14 {
import net.minecraft.item.FoodItem;
//?}

import java.util.Random;

public class ModItems {

    public static Item SHINIGAMI_APPLE;
    public static Item POTATO_CHIP;
    public static Item DEATH_NOTE_ITEM;

    private static <T extends Item> T register(String name, T item) {
        //? if <1.13 {
        item.setKey("deathnote." + name);
        //?}
        return ItemRegistry.register(NamespacedIdentifiers.from("deathnote", name), item);
    }

    public static void registerModItems() {
        DeathNote.LOGGER.info("Registering Mod Items for " + DeathNote.MOD_ID);

        // OSL unlocks its item registry while vanilla items are registered
        // and fires REGISTER_ITEMS when that is done. The entrypoint can run
        // after vanilla registration but still see the registry locked, so
        // when it already holds the vanilla items, clear the flag and
        // register directly. If it is still empty, wait for the event.
        try {
            if (!ItemRegistry.identifierSet().isEmpty()) {
                ItemRegistryImpl.unlock();
            }

            registerAll();
        } catch (IllegalStateException e) {
            ItemEvents.REGISTER_ITEMS.register(ModItems::registerAll);
        }
    }

    private static void registerAll() {
        if (SHINIGAMI_APPLE != null) {
            return;
        }

        SHINIGAMI_APPLE = register("shinigami_apple", new ShinigamiAppleItem());
        POTATO_CHIP = register("potato_chip", new PotatoChipItem());
        DEATH_NOTE_ITEM = register("death_note_item", new DeathNoteItem());
    }

    //? if >=1.14 {
    /*private static class ModFoodItem extends Item {
        private final int hunger;
        private final float saturation;

        ModFoodItem(Item.Properties settings, int hunger, float saturation) {
            super(settings);
            this.hunger = hunger;
            this.saturation = saturation;
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity entity) {
            if (entity instanceof PlayerEntity && !world.isClient) {
                ((PlayerEntity) entity).getHungerManager().add(hunger, saturation);
                stack.split(1);
            }
            return stack;
        }

        @Override
        public int getUseDuration(ItemStack stack) {
            return 32;
        }

        @Override
        public net.minecraft.item.UseAction getUseAction(ItemStack stack) {
            return net.minecraft.item.UseAction.EAT;
        }
    }

    private static class ShinigamiAppleItem extends ModFoodItem {
        private static final Random RANDOM = new Random();

        ShinigamiAppleItem() {
            super(new Item.Properties().creativeModeTab(CreativeModeTab.MISC), 2, 0.2F);
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity entity) {
            ItemStack result = super.finishUsing(stack, world, entity);
            if (!world.isClient) {
                apply(entity, StatusEffects.BLINDNESS, 10 * 20, 0, 0.3);
                apply(entity, StatusEffects.HUNGER, 15 * 20, 5, 0.9);
                apply(entity, StatusEffects.NAUSEA, 15 * 20, 0, 0.9);
                apply(entity, StatusEffects.GLOWING, 20 * 20, 0, 1.0);
                apply(entity, StatusEffects.STRENGTH, 120 * 20, 5, 0.7);
                apply(entity, StatusEffects.JUMP_BOOST, 30 * 20, 2, 0.6);
                apply(entity, StatusEffects.POISON, 5 * 20, 1, 0.6);
            }
            return result;
        }

        private static void apply(LivingEntity entity, StatusEffect effect, int duration, int amplifier, double chance) {
            if (RANDOM.nextDouble() < chance) {
                entity.addStatusEffect(new StatusEffectInstance(effect, duration, amplifier));
            }
        }
    }

    private static class PotatoChipItem extends ModFoodItem {
        PotatoChipItem() {
            super(new Item.Properties().creativeModeTab(CreativeModeTab.MISC), 4, 0.1F);
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity entity) {
            ItemStack result = super.finishUsing(stack, world, entity);
            if (!world.isClient) {
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 5 * 20, 0));
            }
            return result;
        }
    }
    *///?} else {
    private static class ShinigamiAppleItem extends FoodItem {
        private static final Random RANDOM = new Random();

        ShinigamiAppleItem() {
            //? if >=1.13 {
            /*super(2, 0.2F, false, new Item.Properties().creativeModeTab(CreativeModeTab.MISC));
            *///?} else {
            super(2, 0.2F, false);
            setCreativeModeTab(CreativeModeTab.MISC);
            //?}
            setAlwaysEdible();
        }

        @Override
        public void addEatEffects(ItemStack stack, World world, PlayerEntity entity) {
            super.addEatEffects(stack, world, entity);
            if (world.isClient) {
                return;
            }
            //? if >=1.9 {
            apply(entity, StatusEffects.BLINDNESS, 10 * 20, 0, 0.3);
            apply(entity, StatusEffects.HUNGER, 15 * 20, 5, 0.9);
            apply(entity, StatusEffects.NAUSEA, 15 * 20, 0, 0.9);
            apply(entity, StatusEffects.GLOWING, 20 * 20, 0, 1.0);
            apply(entity, StatusEffects.STRENGTH, 120 * 20, 5, 0.7);
            apply(entity, StatusEffects.JUMP_BOOST, 30 * 20, 2, 0.6);
            apply(entity, StatusEffects.POISON, 5 * 20, 1, 0.6);
            //?} else {
            /*applyId(entity, 15, 10 * 20, 0, 0.3);
            applyId(entity, 17, 15 * 20, 5, 0.9);
            applyId(entity, 9, 15 * 20, 0, 0.9);
            applyId(entity, 5, 120 * 20, 5, 0.7);
            applyId(entity, 8, 30 * 20, 2, 0.6);
            applyId(entity, 19, 5 * 20, 1, 0.6);
            *///?}
        }

        //? if >=1.9 {
        private static void apply(LivingEntity entity, StatusEffect effect, int duration, int amplifier, double chance) {
            if (RANDOM.nextDouble() < chance) {
                entity.addStatusEffect(new StatusEffectInstance(effect, duration, amplifier));
            }
        }
        //?} else {
        /*private static void applyId(LivingEntity entity, int effectId, int duration, int amplifier, double chance) {
            if (RANDOM.nextDouble() < chance) {
                entity.addStatusEffect(new StatusEffectInstance(effectId, duration, amplifier));
            }
        }
        *///?}
    }

    private static class PotatoChipItem extends FoodItem {
        PotatoChipItem() {
            //? if >=1.13 {
            /*super(4, 0.1F, false, new Item.Properties().creativeModeTab(CreativeModeTab.MISC));
            *///?} else {
            super(4, 0.1F, false);
            setCreativeModeTab(CreativeModeTab.MISC);
            //?}
        }

        @Override
        public void addEatEffects(ItemStack stack, World world, PlayerEntity entity) {
            super.addEatEffects(stack, world, entity);
            if (!world.isClient) {
                //? if >=1.9 {
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 5 * 20, 0));
                //?} else {
                /*entity.addStatusEffect(new StatusEffectInstance(1, 5 * 20, 0));
                *///?}
            }
        }
    }
    //?}
}
