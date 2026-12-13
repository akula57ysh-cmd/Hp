package com.example.heartsabove.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.example.heartsabove.HeartsHolder;

import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.text.Text;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements HeartsHolder {

    @Unique private Text heartsabove$text;
    @Unique private float heartsabove$height;

    @Override
    public Text heartsabove$getText() {
        return heartsabove$text;
    }

    @Override
    public void heartsabove$setText(Text text) {
        this.heartsabove$text = text;
    }

    @Override
    public float heartsabove$getHeight() {
        return heartsabove$height;
    }

    @Override
    public void heartsabove$setHeight(float height) {
        this.heartsabove$height = height;
    }
}
