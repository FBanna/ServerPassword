package fbanna.serverpassword.dialog;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.dialog.*;
import net.minecraft.server.dialog.action.Action;
import net.minecraft.server.dialog.action.CustomAll;
import net.minecraft.server.dialog.body.DialogBody;
import net.minecraft.server.dialog.body.PlainMessage;
import net.minecraft.server.dialog.input.BooleanInput;
import net.minecraft.server.dialog.input.InputControl;
import net.minecraft.server.dialog.input.TextInput;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.struct.InjectorGroupInfo;

import java.util.*;
import java.util.function.Consumer;

public class DialogBuilder {

    private final Component title;

    private boolean closeOnEsc = false;
    private boolean pause = false;
    private int columns = 1;

    private final ArrayList<DialogBody> body = new ArrayList<>();
    private final ArrayList<Input> inputs = new ArrayList<>();
    private final ArrayList<ActionButton> buttons = new ArrayList<>();


    private final HashMap<Identifier, Consumer<CompoundTag>> actions = new HashMap<>();

    public DialogBuilder(Component text) {
        this.title = text;
    }


    public DialogBuilder closeOnEsc(boolean value) {
        this.closeOnEsc = value;
        return this;
    }

    public DialogBuilder columns(int value) {
        this.columns = value;
        return this;
    }

    public DialogBuilder bodyText(Component text) {
        this.body.add(new PlainMessage(text, PlainMessage.DEFAULT_WIDTH));
        return this;
    }

    public DialogBuilder input(String key, InputControl control) {
        this.inputs.add(new Input(key, control));
        return this;
    }

    public DialogBuilder textInput(String key, int width, Component label, String value, int maxLength, Optional<TextInput.MultilineOptions> multiline) {
        return this.input(key, new TextInput(width, label, !label.getString().isEmpty(), value, maxLength, multiline));
    }

    public DialogBuilder textInput(String key, Component label) {
        return this.textInput(key, 200, label, "", 100, Optional.empty());
    }


    public DialogBuilder actionButton(Identifier buttonId, Component text, @Nullable Component tooltip, Consumer<CompoundTag> callback, @Nullable CompoundTag extraData, @Nullable Integer buttonWidth) {
        Action action = new CustomAll(buttonId, Optional.ofNullable(extraData));
        ActionButton button = new ActionButton(new CommonButtonData(text, Optional.ofNullable(tooltip), buttonWidth == null ? Dialogs.BIG_BUTTON_WIDTH : buttonWidth), Optional.of(action));
        buttons.add(button);
        if (!actions.containsKey(buttonId))
            actions.put(buttonId, callback);

        return this;
    }

    public DialogBuilder actionButton(Identifier buttonId, Component text, Consumer<CompoundTag> callback) {
        return this.actionButton(buttonId, text, null, callback, null, 200);
    }

    public Dialog build(UUID recipient) {

        for (Map.Entry<Identifier, Consumer<CompoundTag>> entry : actions.entrySet()) {
            DialogManager.register(recipient, entry.getKey(), entry.getValue());
        }

        CommonDialogData data = new CommonDialogData(this.title, Optional.empty(), this.closeOnEsc, this.pause, DialogAction.CLOSE, this.body, this.inputs);

        return new MultiActionDialog(data, buttons, Optional.empty(), this.columns);
    }

    public Holder.Direct<Dialog> getHolder(UUID player) {
        return new Holder.Direct<>(this.build(player), DataComponentMap.EMPTY);
    }

}
