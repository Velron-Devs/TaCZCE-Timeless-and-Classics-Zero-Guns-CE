package velrondevs.tacz.guns.mixin.client;

import velrondevs.tacz.guns.client.gui.menu.MainMenuController;
import velrondevs.tacz.guns.client.gui.menu.MainMenuRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    @Shadow
    @Nullable
    private SplashRenderer splash;
    @Shadow
    @Nullable
    private RealmsNotificationsScreen realmsNotificationsScreen;
    @Shadow
    private boolean fading;

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    /**
     * Draws the custom title screen instead of the vanilla one. The widgets stay the vanilla ones, so
     * tooltips, narration and the screen events of other mods keep working.
     */
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void tacz$renderCustomMenu(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        TitleScreen self = (TitleScreen) (Object) this;
        if (!MainMenuController.isCustomized(self)) {
            return;
        }
        this.fading = false;
        this.renderPanorama(graphics, partialTick);
        MainMenuRenderer.render(self, graphics, mouseX, mouseY, partialTick, this.splash, this.realmsNotificationsScreen);
        ci.cancel();
    }
}
