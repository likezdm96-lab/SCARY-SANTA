package com.nightmaresanta.mod.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NightmareSantaEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Boolean> IS_ATTACKING =
        SynchedEntityData.defineId(NightmareSantaEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation IDLE_ANIM    = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation RUN_ANIM     = RawAnimation.begin().thenLoop("running");
    private static final RawAnimation JUMP_ANIM    = RawAnimation.begin().thenPlay("jump");
    private static final RawAnimation ATTACK_ANIM  = RawAnimation.begin().thenPlay("attack");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int attackAnimTicks = 0;

    public NightmareSantaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 500.0D)
            .add(Attributes.ATTACK_DAMAGE, 10.0D)
            // Scaled for smooth Minecraft gameplay (0.40 = fast aggressive horror boss; tweak in [0.20, 0.60])
            .add(Attributes.MOVEMENT_SPEED, 0.40D)
            .add(Attributes.FOLLOW_RANGE, 48.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(IS_ATTACKING, false);
    }

    public boolean isAttackingState() {
        return this.entityData.get(IS_ATTACKING);
    }

    public void setAttackingState(boolean attacking) {
        this.entityData.set(IS_ATTACKING, attacking);
    }

    public boolean isNightTime() {
        long time = this.level().getDayTime() % 24000L;
        return time >= 13000L && time < 23000L;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AggressiveNightMeleeGoal(this, 1.25D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // Aggressively hunt players & villagers at night
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
            this, Player.class, 10, true, false, e -> this.isNightTime()
        ));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
            this, AbstractVillager.class, 10, true, false, e -> this.isNightTime()
        ));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.attackAnimTicks > 0) {
                this.attackAnimTicks--;
                if (this.attackAnimTicks == 0) {
                    this.setAttackingState(false);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        this.setAttackingState(true);
        this.attackAnimTicks = 23; // matches 1.15s attack animation at 20 TPS
        return super.doHurtTarget(target);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 3, state -> {
            if (this.isAttackingState()) {
                return state.setAndContinue(ATTACK_ANIM);
            }
            if (!this.onGround() && this.getDeltaMovement().y > 0.08D) {
                return state.setAndContinue(JUMP_ANIM);
            }
            if (state.isMoving()) {
                return state.setAndContinue(RUN_ANIM);
            }
            return state.setAndContinue(IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    static class AggressiveNightMeleeGoal extends MeleeAttackGoal {
        private final NightmareSantaEntity santa;

        AggressiveNightMeleeGoal(NightmareSantaEntity santa, double speed, boolean followEvenIfNotSeen) {
            super(santa, speed, followEvenIfNotSeen);
            this.santa = santa;
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity enemy, double distToEnemySqr) {
            double reach = this.getAttackReachSqr(enemy) + 1.2D;
            if (distToEnemySqr <= reach && this.getTicksUntilNextAttack() <= 0) {
                this.resetAttackCooldown();
                this.santa.setAttackingState(true);
                this.santa.attackAnimTicks = 23;
                this.santa.doHurtTarget(enemy);
            }
        }
    }
}
