package dev.whiteclient;

import dev.whiteclient.config.ConfigManager;
import dev.whiteclient.friend.FriendManager;
import dev.whiteclient.module.ModuleManager;
import dev.whiteclient.module.impl.ArmorHudModule;
import dev.whiteclient.module.impl.CoordinatesModule;
import dev.whiteclient.module.impl.FullbrightModule;
import dev.whiteclient.module.impl.NoRenderModule;
import dev.whiteclient.module.impl.StorageEspModule;
import dev.whiteclient.module.impl.TriggerBotModule;

import java.io.IOException;
import java.nio.file.Path;

public class ClientCore {
    private final ModuleManager modules = new ModuleManager();
    private final FriendManager friends = new FriendManager();
    private final ConfigManager config = new ConfigManager();

    public ClientCore() {
        modules.register(new CoordinatesModule());
        modules.register(new FullbrightModule());
        modules.register(new NoRenderModule());
        modules.register(new ArmorHudModule());
        modules.register(new StorageEspModule());
        modules.register(new TriggerBotModule());
    }

    public ModuleManager getModules() {
        return modules;
    }

    public FriendManager getFriends() {
        return friends;
    }

    public void saveConfig(Path file) throws IOException {
        config.save(file, modules);
    }

    public void loadConfig(Path file) throws IOException {
        config.load(file, modules);
    }
}
