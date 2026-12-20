package fbanna.serverpassword.dialog;


import fbanna.serverpassword.config.Config;
import fbanna.serverpassword.state.LoginState;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.dialog.Dialog;

import java.util.Optional;
import java.util.UUID;

import static fbanna.serverpassword.ServerPassword.*;
import static fbanna.serverpassword.ServerPassword.WATCHEDPLAYERS;


// note for if packwright is not maintained - https://gist.github.com/sylvxa/4e3b18cd6957c49315e74f1dc0101c92

public class LoginDialog {

    private static Identifier modResource(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static Holder.Direct<Dialog> GetDialogHolder(UUID player) {

        return new DialogBuilder(Component.literal("Login"))
                .actionButton(modResource("login_event"), Component.literal("Login"), (data) -> {

                    if (!WATCHEDPLAYERS.containsKey(player)){
                        return; // fail
                    }

                    LoginState state = WATCHEDPLAYERS.get(player);

                    if (!state.isWaitingResponse()) {
                        return; // fail
                    }


                    Optional<String> pass = data.getString("password");

                    if (pass.isEmpty()) {

                        state.onResponse(false);
                        return;
                    }

                    if(!Config.comparePassword(pass.get())){

                        state.onResponse(false);
                        return;
                    }

                    state.onResponse(true);
                })

                .actionButton(modResource("leave_event"), Component.literal("Leave"), (data) -> {

                    if (!WATCHEDPLAYERS.containsKey(player)){
                        return; // fail
                    }

                    LoginState state = WATCHEDPLAYERS.get(player);

                    if (!state.isWaitingResponse()) {
                        return; // fail
                    }

                    state.onResponse(false);
                })
                .textInput("password", Component.literal("Enter Password"))
                .bodyText(Component.literal(Config.MESSAGE))
                .closeOnEsc(false)
                .getHolder(player);

    }
}
