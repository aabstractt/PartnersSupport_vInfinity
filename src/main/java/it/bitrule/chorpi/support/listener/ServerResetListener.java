package it.bitrule.chorpi.support.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import it.bitrule.chorpi.event.ServerResetEvent;
import it.bitrule.chorpi.support.ChorpiPlugin;
import it.bitrule.chorpi.support.object.ProfileModel;
import it.bitrule.chorpi.support.object.Support;
import it.bitrule.miwiklark.common.Miwiklark;
import lombok.NonNull;

public final class ServerResetListener implements Listener {

    @EventHandler
    public void onServerResetEvent(@NonNull ServerResetEvent ev) {
        Miwiklark.getRepository(ProfileModel.class).drop();

        ChorpiPlugin.getInstance().getProfileModelObjectCache().clear();

        for (Support support : ChorpiPlugin.getInstance().getSupportObjectCache().values()) {
            support.setClickCount(0);
        }
    }
}