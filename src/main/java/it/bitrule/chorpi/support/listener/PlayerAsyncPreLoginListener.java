package it.bitrule.chorpi.support.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.EventPriority;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerLoginEvent;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.support.ChorpiPlugin;
import it.bitrule.chorpi.support.object.ProfileModel;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;

public final class PlayerAsyncPreLoginListener implements Listener {

    @EventHandler (priority = EventPriority.MONITOR)
    public void onPlayerAsyncPreLoginEvent(PlayerLoginEvent ev) {
        if (ev.isCancelled()) return;

        Player player = ev.getPlayer();
        if (!player.isConnected()) return;

        String xuid = player.getLoginChainData().getXUID();
        Promise.supplyAsync(() -> Miwiklark.getRepository(ProfileModel.class).findOne(xuid).orElse(null))
                .whenComplete((profileModel, throwable) -> {
                    if (throwable != null) {
                        player.kick(TextFormat.RED + throwable.getMessage());
                    } else if (profileModel != null) {
                        ChorpiPlugin.getInstance()
                                .getProfileModelObjectCache()
                                .add(xuid, profileModel);
                    }
                });
    }
}