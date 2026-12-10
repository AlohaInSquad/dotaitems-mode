package com.example.dotaitems.item;

import com.example.dotaitems.combat.DamageTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class BlinkDaggerItem extends Item {
    public static final double MAX_RANGE = 24.0D;
    public static final int COOLDOWN_TICKS = 300;
    public static final int DAMAGE_LOCK_TICKS = 60;
    public static final int DURABILITY = 256;
    private static final int MAX_VERTICAL_SEARCH = 6;

    public BlinkDaggerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        
        if (DamageTracker.ticksSinceLastHurt(player, level.getGameTime()) < DAMAGE_LOCK_TICKS) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("item.dotaitems.blink_dagger.locked"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        
        ServerPlayer serverPlayer = (ServerPlayer) player;
        ServerLevel serverLevel = serverPlayer.serverLevel();
        HitResult hit = player.pick(MAX_RANGE, 1.0F, false);
        Vec3 target = hit.getLocation();
        
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hit;
            target = target.add(Vec3.atLowerCornerOf(blockHit.getDirection().getNormal()).scale(0.6D));
        }
        
        target = new Vec3(
                target.x,
                Mth.clamp(target.y, serverLevel.getMinBuildHeight() + 1, serverLevel.getMaxBuildHeight() - 2),
                target.z
        );
        
        if (!serverLevel.isLoaded(BlockPos.containing(target))) {
            return InteractionResultHolder.fail(stack);
        }
        
        AABB destination = findFreeSpot(serverLevel, player,
                player.getBoundingBox().move(target.subtract(player.position())));
        
        if (destination == null) {
            return InteractionResultHolder.fail(stack);
        }
        
        double x = (destination.minX + destination.maxX) / 2.0D;
        double y = destination.minY;
        double z = (destination.minZ + destination.maxZ) / 2.0D;
        
        if (player.isPassenger()) {
            player.stopRiding();
        }
        
        serverLevel.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0D, player.getZ(),
                40, 0.3D, 0.6D, 0.3D, 0.1D);
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 1.4F);
        
        serverPlayer.connection.teleport(x, y, z, serverPlayer.getYRot(), serverPlayer.getXRot());
        serverPlayer.resetFallDistance();
        
        serverLevel.sendParticles(ParticleTypes.PORTAL, x, y + 1.0D, z, 40, 0.3D, 0.6D, 0.3D, 0.1D);
        serverLevel.playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        
        return InteractionResultHolder.consume(stack);
    }

    @Nullable
    private static AABB findFreeSpot(Level level, Player player, AABB start) {
        if (level.noCollision(player, start)) {
            return start;
        }
        
        for (int i = 1; i <= MAX_VERTICAL_SEARCH; i++) {
            AABB up = start.move(0.0D, i, 0.0D);
            if (level.noCollision(player, up)) {
                return up;
            }
            
            AABB down = start.move(0.0D, -i, 0.0D);
            if (level.noCollision(player, down)) {
                return down;
            }
        }
        
        return null;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Items.ENDER_PEARL) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dotaitems.blink_dagger.desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.dotaitems.blink_dagger.stats",
                (int) MAX_RANGE, COOLDOWN_TICKS / 20, DAMAGE_LOCK_TICKS / 20).withStyle(ChatFormatting.DARK_GRAY));
    }
}
