package fbanna.serverpassword.dialog;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.dialog.*;
import net.minecraft.server.dialog.body.DialogBody;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.injection.struct.InjectorGroupInfo;
import oshi.hardware.common.platform.mac.MacUsbDevice;

import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;

public class DialogBuilder {

    private final ServerPlayer player;
    private final Component title;

    private boolean closeOnEsc = false;
    private boolean pause = false;
    private int columns = 1;

    private final ArrayList<DialogBody> body = new ArrayList<>();


    private final ArrayList<Input> inputs = new ArrayList<>();
    private final ArrayList<ActionButton> buttons = new ArrayList<>();

    public DialogBuilder(ServerPlayer player, Component text) {
        this.player = player;
        this.title = text;
    }

    public Dialog build() {

        CommonDialogData data = new CommonDialogData(this.title, Optional.empty(), this.closeOnEsc, this.pause, DialogAction.CLOSE, this.body, this.inputs);

        return new MultiActionDialog(data, buttons, Optional.empty(), this.columns);
    }

    public void open(ServerPlayer player) {
        player.openDialog(new Holder.Direct<>(this.build(), DataComponentMap.EMPTY));
    }



}
