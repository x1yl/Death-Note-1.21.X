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

//? if <1.14 {
import net.minecraft.item.FoodItem;
//?}

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

//? if >=1.14 {
/*import net.minecraft.item.UseAction;
import net.minecraft.util.registry.Registry;
*///?} else if >=1.13 {
/*import net.minecraft.util.registry.Registry;
*///?}

import java.util.Random;

public class ModItems {

    //? if >=1.14 {
    /*public static final Item SHINIGAMI_APPLE = registerItem(0, "shinigami_apple", new ShinigamiAppleItem());
    public static final Item POTATO_CHIP = registerItem(0, "potato_chip", new PotatoChipItem());
    public static final Item DEATH_NOTE_ITEM = registerItem(0, "death_note_item", new DeathNoteItem());
    *///?} else {
    public static final Item SHINIGAMI_APPLE = registerItem(31000, "shinigami_apple", new ShinigamiAppleItem());
    public static final Item POTATO_CHIP = registerItem(31001, "potato_chip", new PotatoChipItem());
    public static final Item DEATH_NOTE_ITEM = registerItem(31002, "death_note_item", new DeathNoteItem());
    //?}

    private static Item registerItem(int id, String name, Item item) {
        //? if >=1.14 {
        /*Registry.register(Registry.ITEM, new Identifier("deathnote", name), item);
        *///?} else if >=1.13.1 {
        /*Registry.ITEM.register(new Identifier("deathnote", name), item);
        *///?} else {
        //? if <1.13 {
        item.setKey("deathnote." + name);
        //?}
        //? if <1.9 {
        /*Item.REGISTRY.register(id, new Identifier("deathnote:" + name), item);
        *///?} else {
        Item.REGISTRY.register(id, new Identifier("deathnote", name), item);
        //?}
        //?}
        return item;
    }

    public static void registerModItems() {
        DeathNote.LOGGER.info("Registering Mod Items for " + DeathNote.MOD_ID);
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
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.EAT;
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
