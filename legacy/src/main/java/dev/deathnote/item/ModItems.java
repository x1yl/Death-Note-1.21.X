package dev.deathnote.item;

import dev.deathnote.DeathNote;
import dev.deathnote.item.custom.DeathNoteItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;

//? if >=1.9 {
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
//?}
import net.minecraft.item.FoodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

import java.util.Random;

public class ModItems {

    public static final Item SHINIGAMI_APPLE = registerItem(31000, "shinigami_apple", new ShinigamiAppleItem());
    public static final Item POTATO_CHIP = registerItem(31001, "potato_chip", new PotatoChipItem());
    public static final Item DEATH_NOTE_ITEM = registerItem(31002, "death_note_item", new DeathNoteItem());

    private static Item registerItem(int id, String name, Item item) {
        item.setTranslationKey("deathnote." + name);
        Item.REGISTRY.add(id, new net.minecraft.util.Identifier("deathnote", name), item);
        return item;
    }

    public static void registerModItems() {
        DeathNote.LOGGER.info("Registering Mod Items for " + DeathNote.MOD_ID);
    }

    private static class ShinigamiAppleItem extends FoodItem {
        private static final Random RANDOM = new Random();

        ShinigamiAppleItem() {
            super(2, 0.2F, false);
            alwaysEdible();
            setItemGroup(ItemGroup.MISC);
        }

        @Override
        public void eat(ItemStack stack, World world, PlayerEntity entity) {
            super.eat(stack, world, entity);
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
            super(4, 0.1F, false);
            setItemGroup(ItemGroup.MISC);
        }

        @Override
        public void eat(ItemStack stack, World world, PlayerEntity entity) {
            super.eat(stack, world, entity);
            if (!world.isClient) {
                //? if >=1.9 {
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 5 * 20, 0));
                //?} else {
                /*entity.addStatusEffect(new StatusEffectInstance(1, 5 * 20, 0));
                *///?}
            }
        }
    }
}
