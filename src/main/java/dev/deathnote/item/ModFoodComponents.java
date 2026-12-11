package dev.deathnote.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;

//? if >=1.21.2 {
/*import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
*///?}

public class ModFoodComponents {
    //? if <1.19 {
    /*public static final FoodProperties SHINIGAMI_APPLE = new FoodProperties.Builder().nutrition(2).saturationMod(0.2f).alwaysEat()
            .effect(new MobEffectInstance(MobEffects.BLINDNESS, 10 * 20), 0.3f)
            .effect(new MobEffectInstance(MobEffects.HUNGER, 15 * 20, 5), 0.9f)
            .effect(new MobEffectInstance(MobEffects.CONFUSION, 15 * 20), 0.9f)
            .effect(new MobEffectInstance(MobEffects.GLOWING, 20 * 20), 1f)
            .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120 * 20, 5), 0.7f)
            .effect(new MobEffectInstance(MobEffects.JUMP, 30 * 20, 2), 0.6f)
            .effect(new MobEffectInstance(MobEffects.POISON, 5 * 20, 1), 0.6f)
            .build();

    public static final FoodProperties POTATO_CHIP = new FoodProperties.Builder().nutrition(4).saturationMod(0.1f)
            .fast()
            .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5 * 20), 1f)
            .build();
    *///?} else if <1.20.5 {
    /*public static final FoodProperties SHINIGAMI_APPLE = new FoodProperties.Builder().nutrition(2).saturationMod(0.2f).alwaysEat()
            .effect(new MobEffectInstance(MobEffects.BLINDNESS, 10 * 20), 0.3f)
            .effect(new MobEffectInstance(MobEffects.DARKNESS, 10 * 20), 0.6f)
            .effect(new MobEffectInstance(MobEffects.HUNGER, 15 * 20, 5), 0.9f)
            .effect(new MobEffectInstance(MobEffects.CONFUSION, 15 * 20), 0.9f)
            .effect(new MobEffectInstance(MobEffects.GLOWING, 20 * 20), 1f)
            .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120 * 20, 5), 0.7f)
            .effect(new MobEffectInstance(MobEffects.JUMP, 30 * 20, 2), 0.6f)
            .effect(new MobEffectInstance(MobEffects.POISON, 5 * 20, 1), 0.6f)
            .build();

    public static final FoodProperties POTATO_CHIP = new FoodProperties.Builder().nutrition(4).saturationMod(0.1f)
            .fast()
            .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5 * 20), 1f)
            .build();
    *///?} else if >=1.21.5 {
    /*public static final FoodProperties SHINIGAMI_APPLE = new FoodProperties.Builder().nutrition(2).saturationModifier(0.2f).alwaysEdible()
            .build();

    public static final Consumable SHINIGAMI_APPLE_CONSUMABLE = Consumable.builder()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.BLINDNESS, 10 * 20), 0.3f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.DARKNESS, 10 * 20), 0.6f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 15 * 20, 5), 0.9f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 15 * 20), 0.9f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 20), 1f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.STRENGTH, 120 * 20, 5), 0.7f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 30 * 20, 2), 0.6f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.POISON, 5 * 20, 1), 0.6f))
            .build();

    public static final FoodProperties POTATO_CHIP = new FoodProperties.Builder().nutrition(4).saturationModifier(0.1f)
            .build();

    public static final Consumable POTATO_CHIP_CONSUMABLE = Consumable.builder()
            .consumeSeconds(0.8f)
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 5 * 20), 1f))
            .build();
    *///?} else if >=1.21.2 {
    /*public static final FoodProperties SHINIGAMI_APPLE = new FoodProperties.Builder().nutrition(2).saturationModifier(0.2f).alwaysEdible()
            .build();

    public static final Consumable SHINIGAMI_APPLE_CONSUMABLE = Consumable.builder()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.BLINDNESS, 10 * 20), 0.3f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.DARKNESS, 10 * 20), 0.6f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 15 * 20, 5), 0.9f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.CONFUSION, 15 * 20), 0.9f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 20), 1f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120 * 20, 5), 0.7f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.JUMP, 30 * 20, 2), 0.6f))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.POISON, 5 * 20, 1), 0.6f))
            .build();

    public static final FoodProperties POTATO_CHIP = new FoodProperties.Builder().nutrition(4).saturationModifier(0.1f)
            .build();

    public static final Consumable POTATO_CHIP_CONSUMABLE = Consumable.builder()
            .consumeSeconds(0.8f)
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5 * 20), 1f))
            .build();
    *///?} else {
    public static final FoodProperties SHINIGAMI_APPLE = new FoodProperties.Builder().nutrition(2).saturationModifier(0.2f).alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.BLINDNESS, 10 * 20), 0.3f)
            .effect(new MobEffectInstance(MobEffects.DARKNESS, 10 * 20), 0.6f)
            .effect(new MobEffectInstance(MobEffects.HUNGER, 15 * 20, 5), 0.9f)
            .effect(new MobEffectInstance(MobEffects.CONFUSION, 15 * 20), 0.9f)
            .effect(new MobEffectInstance(MobEffects.GLOWING, 20 * 20), 1f)
            .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120 * 20, 5), 0.7f)
            .effect(new MobEffectInstance(MobEffects.JUMP, 30 * 20, 2), 0.6f)
            .effect(new MobEffectInstance(MobEffects.POISON, 5 * 20, 1), 0.6f)
            .build();

    public static final FoodProperties POTATO_CHIP = new FoodProperties.Builder().nutrition(4).saturationModifier(0.1f)
            .fast()
            .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5 * 20), 1f)
            .build();
    //?}
}
