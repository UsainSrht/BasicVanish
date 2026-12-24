package me.usainsrht.basicVanish;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

public class VanishCommand implements BasicCommand {

    private static final String OTHERS_PERMISSION = "basicvanish.others";

    BasicVanish plugin;

    public VanishCommand(BasicVanish plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(@NotNull CommandSourceStack commandSourceStack, @NotNull String[] args) {
        CommandSender sender = commandSourceStack.getSender();

        if (args.length == 0) {
            if (sender instanceof Player player) {
                toggle(player);
            } else sender.sendMessage("only players");
            return;
        }

        if (!sender.hasPermission(OTHERS_PERMISSION)) {
            sender.sendMessage("You don't have permission to change other players' vanish.");
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayerIfCached(args[0]);
        if (target == null || (!target.isOnline() && !target.hasPlayedBefore())) {
            sender.sendMessage("Player " + args[0] + " has never played on this server.");
            return;
        }

        boolean vanished = toggle(target);
        String name = target.getName() != null ? target.getName() : args[0];
        sender.sendMessage(name + " is now " + (vanished ? "vanished" : "visible")
                + (target.isOnline() ? "." : " (offline, applies on next join)."));
    }

    /**
     * Toggles vanish for the given player. Online players are updated immediately;
     * offline players get the new state applied when they next join.
     *
     * @return true if the player is now vanished
     */
    private boolean toggle(OfflinePlayer target) {
        UUID uuid = target.getUniqueId();
        Player online = target.getPlayer();
        if (plugin.isVanished(uuid)) {
            plugin.vanishedPlayers.remove(uuid);
            if (online != null) plugin.leaveVanish(online);
            return false;
        } else {
            plugin.vanishedPlayers.add(uuid);
            if (online != null) plugin.enterVanish(online);
            return true;
        }
    }

    @Override
    public Collection<String> suggest(@NotNull CommandSourceStack commandSourceStack, @NotNull String[] args) {
        if (args.length > 1 || !commandSourceStack.getSender().hasPermission(OTHERS_PERMISSION)) {
            return Collections.emptyList();
        }
        String prefix = args.length == 0 ? "" : args[0].toLowerCase();
        return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(name -> name.toLowerCase().startsWith(prefix))
                .toList();
    }

    @Override
    public boolean canUse(@NotNull CommandSender sender) {
        return this.permission() == null || sender.hasPermission(this.permission());
    }

    @Override
    public @Nullable String permission() {
        return "basicvanish.use";
    }

}
