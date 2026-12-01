package com.universalblock;

import com.universalblock.api.BlockAPI;
import com.universalblock.commands.BlockCommand;
import com.universalblock.commands.UnblockCommand;
import com.universalblock.listeners.ChatListener;
import com.universalblock.listeners.ClaimListener;
import com.universalblock.listeners.CommandListener;
import com.universalblock.listeners.ContainerListener;
import com.universalblock.listeners.DeathListener;
import com.universalblock.listeners.GUIListener;
import com.universalblock.listeners.JoinListener;
import com.universalblock.listeners.MovementListener;
import com.universalblock.listeners.PreLoginListener;
import com.universalblock.listeners.PlayerInteractionListener;
import com.universalblock.listeners.QuitListener;
import com.universalblock.listeners.VisibilityListener;
import com.universalblock.managers.BlockManager;
import com.universalblock.managers.ChatManager;
import com.universalblock.managers.EffectManager;
import com.universalblock.managers.GUIManager;
import com.universalblock.managers.HookManager;
import com.universalblock.managers.TabListManager;
import com.universalblock.managers.VisibilityManager;
import com.universalblock.managers.VoiceManager;
import com.universalblock.storage.CacheManager;
import com.universalblock.storage.SQLiteStorage;
import com.universalblock.util.Messages;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

/**
 * Plugin entry point. It only wires things up, the actual work lives in the managers and listeners.
 */
public final class UniversalBlock extends JavaPlugin {

    private SQLiteStorage storage;
    private CacheManager cache;
    private BlockManager blockManager;
    private VisibilityManager visibilityManager;
    private TabListManager tabListManager;
    private ChatManager chatManager;
    private VoiceManager voiceManager;
    private HookManager hookManager;
    private EffectManager effectManager;
    private GUIManager guiManager;
    private Messages messages;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.messages = new Messages(this);

        if (!getDataFolder().exists() && !getDataFolder().mkdirs()) {
            getLogger().warning("Não foi possível criar a pasta de dados do plugin.");
        }
        String dbName = getConfig().getString("banco.arquivo", "bloqueios.db");
        File dbFile;
        try {
            File dataFolder = getDataFolder().getCanonicalFile();
            dbFile = new File(dataFolder, dbName).getCanonicalFile();
            if (!dbFile.toPath().startsWith(dataFolder.toPath()) || dbFile.isDirectory()) {
                throw new IOException("caminho fora da pasta do plugin");
            }
        } catch (IOException | RuntimeException invalidPath) {
            getLogger().severe("banco.arquivo inválido; use um arquivo dentro da pasta UniversalBlock.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        this.storage = new SQLiteStorage(dbFile, getLogger());
        try {
            storage.init();
        } catch (Exception e) {
            getLogger().severe("Falha ao inicializar o banco de dados. Desabilitando o plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.cache = new CacheManager();
        this.blockManager = new BlockManager(this, storage, cache);
        this.visibilityManager = new VisibilityManager(this, blockManager);
        this.tabListManager = new TabListManager(this, blockManager);
        this.chatManager = new ChatManager(blockManager);
        this.voiceManager = new VoiceManager(blockManager);
        this.hookManager = new HookManager(this);
        this.hookManager.detectAll();
        this.effectManager = new EffectManager(
                this, visibilityManager, tabListManager, hookManager, blockManager);
        this.guiManager = new GUIManager(this);

        BlockAPI.init(blockManager);

        registerCommands();
        registerListeners();

        // Covers /reload: load whoever is already online.
        for (Player online : Bukkit.getOnlinePlayers()) {
            blockManager.loadPlayer(online.getUniqueId(), () -> {
                visibilityManager.applyForViewer(online);
                tabListManager.applyForViewer(online);
                hookManager.onPlayerReady(online);
            });
            visibilityManager.applyForTarget(online);
            tabListManager.applyForTarget(online);
        }

        getLogger().info("UniversalBlock habilitado.");
    }

    @Override
    public void onDisable() {
        if (hookManager != null) {
            hookManager.disableAll();
        }
        if (visibilityManager != null) {
            visibilityManager.shutdown();
        }
        if (tabListManager != null) {
            tabListManager.shutdown();
        }
        BlockAPI.shutdown();
        if (blockManager != null) {
            blockManager.shutdown();
        }
        if (cache != null) {
            cache.clear();
        }
        if (storage != null) {
            storage.close();
        }
        getLogger().info("UniversalBlock desabilitado.");
    }

    private void registerCommands() {
        PluginCommand block = getCommand("block");
        if (block != null) {
            BlockCommand executor = new BlockCommand(this);
            block.setExecutor(executor);
            block.setTabCompleter(executor);
        }
        PluginCommand unblock = getCommand("unblock");
        if (unblock != null) {
            UnblockCommand executor = new UnblockCommand(this);
            unblock.setExecutor(executor);
            unblock.setTabCompleter(executor);
        }
    }

    private void registerListeners() {
        var pm = getServer().getPluginManager();
        pm.registerEvents(new GUIListener(this), this);
        pm.registerEvents(new PreLoginListener(this), this);
        pm.registerEvents(new PlayerInteractionListener(this), this);
        pm.registerEvents(new ChatListener(this), this);
        pm.registerEvents(new JoinListener(this), this);
        pm.registerEvents(new QuitListener(this), this);
        pm.registerEvents(new DeathListener(this), this);
        pm.registerEvents(new CommandListener(this), this);
        pm.registerEvents(new ContainerListener(this), this);
        pm.registerEvents(new ClaimListener(this), this);
        pm.registerEvents(new MovementListener(this), this);
        pm.registerEvents(new VisibilityListener(this), this);
    }

    public BlockManager getBlockManager() {
        return blockManager;
    }

    public VisibilityManager getVisibilityManager() {
        return visibilityManager;
    }

    public TabListManager getTabListManager() {
        return tabListManager;
    }

    public ChatManager getChatManager() {
        return chatManager;
    }

    public VoiceManager getVoiceManager() {
        return voiceManager;
    }

    public HookManager getHookManager() {
        return hookManager;
    }

    public EffectManager getEffectManager() {
        return effectManager;
    }

    public GUIManager getGuiManager() {
        return guiManager;
    }

    public Messages getMessages() {
        return messages;
    }
}
