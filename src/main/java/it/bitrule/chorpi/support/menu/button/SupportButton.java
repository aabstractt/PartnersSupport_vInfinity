package it.bitrule.chorpi.support.menu.button;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemSkull;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.support.ChorpiPlugin;
import it.bitrule.chorpi.support.object.ProfileModel;
import it.bitrule.chorpi.support.object.Support;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import it.bitrule.stray.common.utils.date.DateUtils;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class SupportButton implements Button, ButtonClickable {

    private final int slot;
    private final @NonNull Support support;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        Item item = new ItemSkull(ItemSkull.HEAD)
                .setCustomName(TextFormat.colorize(this.support.getColouredName()));

        String lore;

        ProfileModel profileModel = ChorpiPlugin.getInstance()
                .getProfileModelObjectCache()
                .findById(player.getLoginChainData().getXUID())
                .orElse(null);

        String supportedName = profileModel != null ? profileModel.getSupportedName() : null;
        long since = profileModel != null ? DateUtils.parseDate(profileModel.getSupportedAt()) : -1L;
        if (profileModel != null && supportedName != null && System.currentTimeMillis() - since < (86400L * 1000L)) {
            lore = "&r&cYour support is already used\n&r&cwith " + supportedName;
        } else {
            lore = "&r&7\n&r&6Click to support your\n&r&6favorite &d&lPartner&r&6!";
        }

        lore += "\n&d&r\n&7- &aSupports: &7" + this.support.getClickCount();
        item.setLore(TextFormat.colorize(lore));

        return item;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return true;

        ProfileModel profileModel = ChorpiPlugin.getInstance()
                .getProfileModelObjectCache()
                .findById(source.getLoginChainData().getXUID())
                .orElse(new ProfileModel(source.getLoginChainData().getXUID()));

        String supportedName = profileModel.getSupportedName();
        long since = DateUtils.parseDate(profileModel.getSupportedAt());

        if (supportedName != null && System.currentTimeMillis() - since < (86400L * 1000L)) {
            source.sendMessage(TextFormat.colorize("&r&cYou have already supported " + supportedName + " today!"));
            return true;
        }

        ChorpiPlugin.getInstance()
                .getProfileModelObjectCache()
                .add(source.getLoginChainData().getXUID(), profileModel);

        profileModel.setSupportedName(this.support.getName());
        profileModel.setSupportedAt(DateUtils.now());

        this.support.setClickCount(this.support.getClickCount() + 1);

        source.sendMessage(TextFormat.colorize("&r&6You have supported " + this.support.getColouredName() + "&r&6!"));

        Server.getInstance().broadcastMessage(TextFormat.colorize("&9&lSupport &8>&r &d" + source.getName() + "&a successfully supported to " + this.support.getColouredName()));

        ChorpiPlugin.getInstance().getMainSupportMenu().load();

        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

        for (String command : this.support.getRewardCommands()) {
            Server.getInstance().dispatchCommand(
                    Server.getInstance().getConsoleSender(),
                    command.replaceAll("<player>", source.getName())
            );
        }

        return true;
    }
}