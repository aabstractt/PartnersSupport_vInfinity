package it.bitrule.chorpi.support.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.EventPriority;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerLoginEvent;
import it.bitrule.chorpi.support.ChorpiPlugin;
import it.bitrule.chorpi.support.object.ProfileModel;
import it.bitrule.miwiklark.common.Miwiklark;

public final class PlayerAsyncPreLoginListener implements Listener {

    @EventHandler (priority = EventPriority.MONITOR)
    public void onPlayerAsyncPreLoginEvent(PlayerLoginEvent ev) {
        if (ev.isCancelled()) return;

        String xuid = ev.getPlayer().getLoginChainData().getXUID();
        Miwiklark.getRepository(ProfileModel.class)
                .findOne(xuid)
                .ifPresent(profileModel -> ChorpiPlugin.getInstance().getProfileModelObjectCache().add(xuid, profileModel));
    }
}