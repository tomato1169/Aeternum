package aeternum.players;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.body.ItemDialogBody;
import io.papermc.paper.registry.data.dialog.body.PlainMessageDialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.dialog.DialogLike;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.swing.text.AttributeSet;
import javax.swing.text.Style;
import java.util.List;

public class guidePlayer {

    public static void onGuided(Player p){

        Component row = Component.text("\uE001   \uE001   \uE001")
                .font(Key.key("minecraft:default"));



        List<DialogBody> bodies = List.of(
                DialogBody.plainMessage(row)
        );
        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(row)
                        .body(List.of(
                                DialogBody.plainMessage(row)
                                //DialogBody.item()
                        ))
                        .build()
                )
                .type(DialogType.confirmation(
                        ActionButton.create(
                                Component.text("Волчья броня"),
                                Component.text("Нажми, чтобы взять"),
                                100,null
                        ),
                        ActionButton.create(
                                Component.text("Алмазный меч"),
                                Component.text("Нажми, чтобы взять"),
                                100, null
                        )
                ))
        );
        p.showDialog(dialog);
    }
}
