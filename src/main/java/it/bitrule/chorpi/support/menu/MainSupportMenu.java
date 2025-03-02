package it.bitrule.chorpi.support.menu;

import cn.nukkit.inventory.fake.FakeInventoryType;
import it.bitrule.chorpi.support.ChorpiPlugin;
import it.bitrule.chorpi.support.menu.button.SupportButton;
import it.bitrule.chorpi.support.object.Support;
import it.bitrule.menuapi.object.inventory.InventoryMenu;

public final class MainSupportMenu extends InventoryMenu {

    public MainSupportMenu() {
        super(FakeInventoryType.DOUBLE_CHEST, "Support");
    }

    public void load() {
        this.refresh(() -> {
            for (Support support : ChorpiPlugin.getInstance().getSupportObjectCache().values()) {
                this.addButton(new SupportButton(
                        support.getSlot(),
                        support
                ));
            }
        });
    }
}