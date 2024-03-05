package it.bitrule.chorpi.support.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.EventPriority;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerAsyncPreLoginEvent;
import it.bitrule.chorpi.support.ChorpiPlugin;
import it.bitrule.chorpi.support.object.ProfileModel;
import it.bitrule.miwiklark.common.Miwiklark;

public final class PlayerAsyncPreLoginListener implements Listener {

    @EventHandler (priority = EventPriority.MONITOR)
    public void onPlayerAsyncPreLoginEvent(PlayerAsyncPreLoginEvent ev) {
        if (!ev.getLoginResult().equals(PlayerAsyncPreLoginEvent.LoginResult.SUCCESS)) return;

        Miwiklark.getRepository(ProfileModel.class)
                .findOne(ev.getXuid())
                .ifPresent(profileModel -> ChorpiPlugin.getInstance().getProfileModelObjectCache().add(ev.getXuid(), profileModel));
    }
}