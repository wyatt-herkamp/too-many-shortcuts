package dev.kingtux.tms.mixin;

import dev.kingtux.tms.compat.ClientCompat;
import dev.kingtux.tms.compat.InputCompat;
import dev.kingtux.tms.shortcuts.TmsShortcuts;
import net.fabricmc.api.EnvType;
import net.minecraft.client.gui.screens.Screen;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(MouseHandler.class)
@Debug(export = true)
public class MixinMouse {
    @Inject(
            method = "onButton",
            cancellable = true,
            at = @At(value = "HEAD")
    )
    public void modifyMouseButton(long window, MouseButtonInfo button, int action, CallbackInfo ci) {
        // If the alternative keybinding is pressed. Then we need to cancel the event and call either the screen or the open menu
        if (TmsShortcuts.INSTANCE.getEscapeKeyBinding().matchesMouse(new MouseButtonEvent(
                0, 0, button
        )) && (action == InputCompat.pressAction() || action == InputCompat.repeatAction())) {
            Minecraft client = Minecraft.getInstance();
            Screen currentScreen = ClientCompat.getScreen(client);
            if (currentScreen != null) {
                currentScreen.keyPressed(
                    InputCompat.keyEvent(
                            InputCompat.escape(),
                            button.button(),
                            0)
                );
            } else {
                client.pauseGame(false);
            }
            ci.cancel();
        }
    }
}
