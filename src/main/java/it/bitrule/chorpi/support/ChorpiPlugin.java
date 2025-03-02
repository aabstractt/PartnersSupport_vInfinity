package it.bitrule.chorpi.support;

import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import cn.nukkit.utils.TextFormat;
import com.google.common.collect.ImmutableMap;
import it.bitrule.chorpi.Chorpi;
import it.bitrule.chorpi.support.command.SupportCommand;
import it.bitrule.chorpi.support.listener.PlayerAsyncPreLoginListener;
import it.bitrule.chorpi.support.listener.PlayerQuitListener;
import it.bitrule.chorpi.support.listener.ServerResetListener;
import it.bitrule.chorpi.support.menu.MainSupportMenu;
import it.bitrule.chorpi.support.object.ProfileModel;
import it.bitrule.chorpi.support.object.Support;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.ConcurrentObjectCache;
import it.bitrule.stray.common.utils.concurrency.ObjectCache;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicInteger;

@Getter
public final class ChorpiPlugin extends PluginBase {

    private static @Nullable ChorpiPlugin instance;

    public static @NonNull ChorpiPlugin getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Plugin not enabled yet");
        }

        return instance;
    }

    private final @NonNull ObjectCache<String, ProfileModel> profileModelObjectCache = new ConcurrentObjectCache<>();
    private final @NonNull ObjectCache<String, Support> supportObjectCache = new ConcurrentObjectCache<>();

    private final @NonNull MainSupportMenu mainSupportMenu = new MainSupportMenu();

    @Override
    public void onEnable() {
        instance = this;

        this.saveResource("supports.yml");

        Miwiklark.addRepository(
                ProfileModel.class,
                Chorpi.getInstance().getConfig().getString("mongo-dbname"),
                "support"
        );

        this.getServer().getPluginManager().registerEvents(new PlayerAsyncPreLoginListener(), this);
        this.getServer().getPluginManager().registerEvents(new ServerResetListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);

        this.getServer().getCommandMap().register("support", new SupportCommand("support", "Open the support menu."));

        Config config = new Config(this.getDataFolder() + "/supports.yml", Config.YAML);

        for (String supportName : config.getKeys(false)) {
            ConfigSection mainSection = config.getSection(supportName);
            if (mainSection == null) continue;

            Support support = new Support(
                    supportName,
                    TextFormat.colorize(mainSection.getString("display-name")),
                    mainSection.getStringList("reward-commands")
            );
            support.setSlot(mainSection.getInt("slot"));
            support.setClickCount(mainSection.getInt("clicks"));

            this.supportObjectCache.add(supportName.toLowerCase(), support);
        }

        this.mainSupportMenu.load();
    }

    @Override
    public void onDisable() {
        this.saveSupports();
    }

    public void saveSupports() {
        Config config = new Config(this.getDataFolder() + "/supports.yml", Config.YAML);

        AtomicInteger counter = new AtomicInteger(this.supportObjectCache.size());
        for (Support support : this.supportObjectCache.values()) {
            try {
                config.set(support.getName(), ImmutableMap.<String, Object>builder()
                        .put("slot", support.getSlot())
                        .put("clicks", support.getClickCount())
                        .put("display-name", support.getColouredName())
                        .put("reward-commands", support.getRewardCommands())
                        .build()
                );

                config.save();
            } finally {
                counter.decrementAndGet();
            }
        }

        while (counter.get() > 0) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException e) {
                e.printStackTrace(System.err);
            }
        }
    }
}