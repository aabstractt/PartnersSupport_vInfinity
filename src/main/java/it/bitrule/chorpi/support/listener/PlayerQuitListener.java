package it.bitrule.chorpi.support.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerQuitEvent;
import it.bitrule.chorpi.support.ChorpiPlugin;
import lombok.NonNull;

public final class PlayerQuitListener implements Listener {

    @EventHandler
    public void onPlayerQuitEvent(@NonNull PlayerQuitEvent ev) {
        ChorpiPlugin.getInstance().getProfileModelObjectCache().remove(ev.getPlayer().getLoginChainData().getXUID());
    }
}