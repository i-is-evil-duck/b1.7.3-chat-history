package com.rigumi.chathistory.mixin;

import com.rigumi.chathistory.ChatHistoryConfig;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    private static final int KEY_UP = 200;
    private static final int KEY_DOWN = 208;
    private static final int KEY_ENTER = 28;

    @Shadow
    protected String text;

    @Unique
    private static final List<String> rigumi$history = new ArrayList<>();

    @Unique
    private static int rigumi$index = -1;

    @Unique
    private static String rigumi$draft = "";

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void rigumi$onKeyPressed(char character, int keyCode, CallbackInfo ci) {
        if (keyCode == KEY_UP) {
            if (!rigumi$history.isEmpty()) {
                if (rigumi$index == -1) {
                    rigumi$draft = this.text == null ? "" : this.text;
                    rigumi$index = rigumi$history.size() - 1;
                } else if (rigumi$index > 0) {
                    rigumi$index--;
                }
                this.text = rigumi$history.get(rigumi$index);
            }
            ci.cancel();
            return;
        }

        if (keyCode == KEY_DOWN) {
            if (rigumi$index != -1) {
                if (rigumi$index < rigumi$history.size() - 1) {
                    rigumi$index++;
                    this.text = rigumi$history.get(rigumi$index);
                } else {
                    rigumi$index = -1;
                    this.text = rigumi$draft;
                }
            }
            ci.cancel();
            return;
        }

        if (keyCode == KEY_ENTER) {
            String current = this.text == null ? "" : this.text.trim();
            if (!current.isEmpty()) {
                int last = rigumi$history.size() - 1;
                if (last < 0 || !current.equals(rigumi$history.get(last))) {
                    rigumi$history.add(current);
                    int max = ChatHistoryConfig.getMaxHistory();
                    while (rigumi$history.size() > max) {
                        rigumi$history.remove(0);
                    }
                }
            }
            rigumi$index = -1;
            rigumi$draft = "";
            // Do not cancel: let vanilla send the message / close the screen.
        }
    }
}
