package nl.cainerietbroek.terraform.Helpers;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.entity.Player;

import java.net.URI;
import java.util.Objects;

public final class OpenWebsites {
    private OpenWebsites() {}

    public static void open(Player player, String url) {
        open(player, url, Component.text("Open website"));
    }

    public static void open(Player player, String url, Component title) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(title, "title");
        URI uri = URI.create(Objects.requireNonNull(url, "url"));
        if (!"https".equalsIgnoreCase(uri.getScheme())
                && !"http".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalArgumentException("Only HTTP and HTTPS URLs are supported");
        }
        if (uri.getHost() == null || uri.getRawUserInfo() != null) {
            throw new IllegalArgumentException("URL must contain a host and no credentials");
        }

        ActionButton open = ActionButton.builder(Component.text("Open website"))
                .action(DialogAction.staticAction(ClickEvent.openUrl(uri.toASCIIString())))
                .build();
        ActionButton cancel = ActionButton.builder(Component.text("Return to game"))
                .build();

        player.showDialog(Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(title).build())
                .type(DialogType.confirmation(open, cancel))));
    }
}
