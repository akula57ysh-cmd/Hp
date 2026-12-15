package com.example.heartsabove.mixin;

import java.util.HashMap;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.heartsabove.HeartsHolder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Unique private static final Map<Long, Text> HA_CACHE = new HashMap<>();
    @Unique private static final String HEART = "\u2665";
    @Unique private static final int RED = 0xFF0000;
    @Unique private static final int HALF = 0x990000;
    @Unique private static final int EMPTY = 0x555555;
    @Unique private static final int GOLD = 0xFFAA00;
    @Unique private static final int GOLD_HALF = 0xFFD27F;

    @Inject(
        method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
        at = @At("TAIL")
    )
    private void ha_update(LivingEntity entity, LivingEntityRenderState state, float tickDelta, CallbackInfo ci) {
        HeartsHolder holder = (HeartsHolder) (Object) state;
        holder.heartsabove$setText(null);

        if (!(entity instanceof PlayerEntity player)) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || player == mc.player) return;
        if (player.isInvisible() || player.isSpectator()) return;
        if (mc.player.squaredDistanceTo(player) > 1024.0) return;

        int hp = (int) Math.ceil(player.getHealth());
        int max = (int) Math.ceil(player.getMaxHealth());
        int abs = (int) Math.ceil(player.getAbsorptionAmount());

        long key = ((long) hp << 40) | ((long) max << 20) | (long) abs;
        Text t = HA_CACHE.get(key);
        if (t == null) {
            if (HA_CACHE.size() > 512) HA_CACHE.clear();
            t = ha_build(hp, max, abs);
            HA_CACHE.put(key, t);
        }

        holder.heartsabove$setText(t);
        holder.heartsabove$setHeight(player.getHeight());
    }

    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
        at = @At("TAIL")
    )
    private void ha_render(LivingEntityRenderState state, MatrixStack matrices, VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        HeartsHolder holder = (HeartsHolder) (Object) state;
        Text text = holder.heartsabove$getText();
        if (text == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = mc.textRenderer;

        matrices.push();
        // 1.1 = высота над головой. Больше число - выше от ника
        matrices.translate(0.0, holder.heartsabove$getHeight() + 1.1, 0.0);
        matrices.multiply(mc.gameRenderer.getCamera().getRotation());
        matrices.scale(0.025f, -0.025f, 0.025f);
        tr.draw(text, -tr.getWidth(text) / 2f, 0f, 0xFFFFFFFF, true,
                matrices.peek().getPositionMatrix(), vcp,
                TextRenderer.TextLayerType.NORMAL, 0x66000000, 0xF000F0);
        matrices.pop();
    }

    @Unique
    private static Text ha_build(int hp, int max, int abs) {
        int maxHearts = (max + 1) / 2;
        int absHearts = (abs + 1) / 2;

        // Слишком много сердец - показываем числом
        if (maxHearts + absHearts > 20) {
            MutableText t = Text.literal(HEART + " " + hp).setStyle(Style.EMPTY.withColor(RED));
            if (abs > 0) {
                t.append(Text.literal(" +" + abs).setStyle(Style.EMPTY.withColor(GOLD)));
            }
            return t;
        }

        int full = hp / 2;
        boolean half = hp % 2 == 1;
        int empty = Math.max(0, maxHearts - full - (half ? 1 : 0));

        MutableText t = Text.empty();
        if (full > 0) t.append(Text.literal(HEART.repeat(full)).setStyle(Style.EMPTY.withColor(RED)));
        if (half) t.append(Text.literal(HEART).setStyle(Style.EMPTY.withColor(HALF)));
        if (empty > 0) t.append(Text.literal(HEART.repeat(empty)).setStyle(Style.EMPTY.withColor(EMPTY)));

        if (abs > 0) {
            int aFull = abs / 2;
            boolean aHalf = abs % 2 == 1;
            if (aFull > 0) t.append(Text.literal(HEART.repeat(aFull)).setStyle(Style.EMPTY.withColor(GOLD)));
            if (aHalf) t.append(Text.literal(HEART).setStyle(Style.EMPTY.withColor(GOLD_HALF)));
        }
        return t;
    }
}
