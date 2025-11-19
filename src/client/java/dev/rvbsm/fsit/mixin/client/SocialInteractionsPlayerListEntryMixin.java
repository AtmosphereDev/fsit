package dev.rvbsm.fsit.mixin.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.SocialInteractionsPlayerListEntry;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.network.SocialInteractionsManager;
import net.minecraft.text.Text;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.rvbsm.fsit.FSitMod;
import dev.rvbsm.fsit.client.FSitModClient;

import java.util.List;
import java.util.UUID;

@Mixin(SocialInteractionsPlayerListEntry.class)
public abstract class SocialInteractionsPlayerListEntryMixin extends ElementListWidget.Entry<SocialInteractionsPlayerListEntry> {

    //? if <=1.20.1 {
    /*@Unique
    private static final net.minecraft.util.Identifier RESTRICT_TEXTURE = FSitMod.id("textures/gui/restrict_button.png");
    *///?} else if >=1.20.2 {
    @Unique
    private static final net.minecraft.client.gui.screen.ButtonTextures RESTRICT_TEXTURE = new net.minecraft.client.gui.screen.ButtonTextures(FSitMod.id("social_interactions/restrict_button"), FSitMod.id("social_interactions/restrict_button_disabled"), FSitMod.id("social_interactions/restrict_button_highlighted"));
    @Unique
    private static final net.minecraft.client.gui.screen.ButtonTextures ALLOW_TEXTURE = new net.minecraft.client.gui.screen.ButtonTextures(FSitMod.id("social_interactions/allow_button"), FSitMod.id("social_interactions/allow_button_disabled"), FSitMod.id("social_interactions/allow_button_highlighted"));
    //?}
    @Unique
    private static final Text RESTRICT_BUTTON = FSitMod.translatable("gui", "socialInteractions.restrict");
    @Unique
    private static final Text ALLOW_BUTTON = FSitMod.translatable("gui", "socialInteractions.allow");
    @Unique
    private static final Text DISABLED_BUTTON = FSitMod.translatable("gui", "socialInteractions.disabled");

    @Shadow
    private @Final List<ClickableWidget> buttons;
    @Shadow
    private @Final UUID uuid;
    @Unique
    private ButtonWidget restrictButton;
    @Unique
    private ButtonWidget allowButton;

    @Inject(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
            shift = At.Shift.AFTER,
            ordinal = 1))
    protected void restrictButtons(CallbackInfo ci, @Local SocialInteractionsManager socialInteractionsManager) {
        if (FSitModClient.INSTANCE.isServerFSitCompatible()) {
            //? if <=1.20.1 {
            /*this.restrictButton = new TexturedButtonWidget(0, 0, 20, 20, 0, 0, 20, RESTRICT_TEXTURE, this::restrict);
            this.allowButton = new TexturedButtonWidget(0, 0, 20, 20, 20, 0, 20, RESTRICT_TEXTURE, this::allow);
            *///?} else if >=1.20.2 {
            this.restrictButton = new TexturedButtonWidget(20, 20, RESTRICT_TEXTURE, this::restrict, RESTRICT_BUTTON);
            this.allowButton = new TexturedButtonWidget(20, 20, ALLOW_TEXTURE, this::allow, ALLOW_BUTTON);
            //?}

            final boolean isHidden = socialInteractionsManager.isPlayerHidden(uuid);

            this.restrictButton.active = !isHidden && FSitMod.getConfig().getOnUse().getRiding();
            this.restrictButton.setTooltip(Tooltip.of(this.restrictButton.active ? RESTRICT_BUTTON : DISABLED_BUTTON));

            this.allowButton.active = !isHidden && FSitMod.getConfig().getOnUse().getRiding();
            this.allowButton.setTooltip(Tooltip.of(this.allowButton.active ? ALLOW_BUTTON : DISABLED_BUTTON));

            buttons.add(this.restrictButton);
            setAllowButtonVisible(FSitModClient.isRestricted(uuid));
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    public void renderRestrictButtons(
        CallbackInfo ci,
        @Local(argsOnly = true) DrawContext context,
        //? if <=1.21.8 {
        @Local(argsOnly = true, ordinal = 1) int y,
        @Local(argsOnly = true, ordinal = 2) int x,
        @Local(argsOnly = true, ordinal = 3) int entryWidth,
        @Local(argsOnly = true, ordinal = 4) int entryHeight,
        @Local(argsOnly = true, ordinal = 5) int mouseX,
        @Local(argsOnly = true, ordinal = 6) int mouseY,
        //?} else {
        /*@Local(argsOnly = true, ordinal = 0) int mouseX,
        @Local(argsOnly = true, ordinal = 1) int mouseY,
        *///?}
        @Local(argsOnly = true) boolean hovered,
        @Local(argsOnly = true) float tickDelta
    ) {
        if (this.restrictButton != null && this.allowButton != null) {
            //? if >=1.21.9 {
            /*final int x = this.getContentX();
            final int y = this.getContentY();
            final int entryWidth = this.getContentWidth();
            final int entryHeight = this.getContentHeight();
            *///?}

            int visibleSize = 0;
            for (final var button : this.buttons) {
                if (button.visible) {
                    visibleSize += 1;
                }
            }
            final int offset = 24 * (visibleSize - 1);

            this.restrictButton.setX(x + (entryWidth - this.restrictButton.getWidth() - 4) - offset);
            this.restrictButton.setY(y + (entryHeight - this.restrictButton.getHeight()) / 2);
            this.restrictButton.render(context, mouseX, mouseY, tickDelta);
            this.allowButton.setX(x + (entryWidth - this.allowButton.getWidth() - 4) - offset);
            this.allowButton.setY(y + (entryHeight - this.allowButton.getHeight()) / 2);
            this.allowButton.render(context, mouseX, mouseY, tickDelta);
        }
    }

    @Inject(method = "setShowButtonVisible", at = @At("TAIL"))
    private void setRestrictionButtonVisible(boolean showButtonVisible, CallbackInfo ci) {
        if (FSitModClient.INSTANCE.isServerFSitCompatible()) {
            this.restrictButton.active = !showButtonVisible;
            this.allowButton.active = !showButtonVisible;
        }
    }

    @Unique
    private void setAllowButtonVisible(boolean allowButtonVisible) {
        this.allowButton.visible = allowButtonVisible;
        this.restrictButton.visible = !allowButtonVisible;
        final int index = this.buttons.indexOf(allowButtonVisible ? this.restrictButton : this.allowButton);
        this.buttons.set(index, allowButtonVisible ? this.allowButton : this.restrictButton);
    }

    @Unique
    private void restrict(ButtonWidget button) {
        FSitModClient.restrictInteractionsFor(uuid);
        this.setAllowButtonVisible(true);
    }

    @Unique
    private void allow(ButtonWidget button) {
        FSitModClient.allowInteractionsFor(uuid);
        this.setAllowButtonVisible(false);
    }
}
