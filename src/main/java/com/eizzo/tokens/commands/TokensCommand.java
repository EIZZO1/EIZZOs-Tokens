package com.eizzo.tokens.commands;
import com.eizzo.tokens.gui.TokenGUI;
import com.eizzo.tokens.managers.TokenManager;
import com.eizzo.tokens.models.TokenType;
import com.eizzo.tokens.utils.ChatUtils;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
public class TokensCommand implements CommandExecutor {
    private final TokenManager tokenManager;
    private final TokenGUI gui;
    public TokensCommand(TokenManager tokenManager, TokenGUI gui) {
        this.tokenManager = tokenManager;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player) {
                gui.openMainMenu((Player) sender);
            } else {
                sender.sendMessage("Console must use arguments.");
            }
            return true;
        }
        if (args[0].equalsIgnoreCase("help")) {
            sendHelp(sender);
            return true;
        }
        if (args[0].equalsIgnoreCase("balance")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Console cannot have tokens.");
                return true;
            }
            if (args.length < 2) {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<gradient:#ffaa00:#ffff55><b>Your Balances:</b></gradient>"));
                for (TokenType type : tokenManager.getTokenTypes()) {
                    tokenManager.getBalance(player.getUniqueId(), type.getId()).thenAccept(balance -> {
                        player.sendMessage(MiniMessage.miniMessage().deserialize("<gray> - " + type.getDisplayName() + ": <yellow>" + String.format("%.2f", balance)));
                    });
                }
            } else {
                TokenType type = tokenManager.getTokenType(args[1]);
                if (type == null) {
                    ChatUtils.sendMessage(player, "<red>Invalid Token ID.");
                    return true;
                }
                tokenManager.getBalance(player.getUniqueId(), type.getId()).thenAccept(balance -> {
                    player.sendMessage(MiniMessage.miniMessage().deserialize("<gray>Your " + type.getDisplayName() + " balance: <yellow>" + String.format("%.2f", balance)));
                });
            }
            return true;
        }
        if (args[0].equalsIgnoreCase("admin")) {
            if (sender instanceof Player && sender.hasPermission("eizzotokens.admin")) {
                gui.openAdminMenu((Player) sender);
            } else {
                ChatUtils.sendMessage(sender, "<red>No permission.");
            }
            return true;
        }
        if (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("take")) {
            if (!sender.hasPermission("eizzotokens.admin")) {
                ChatUtils.sendMessage(sender, "<red>No permission.");
                return true;
            }
            if (args.length < 4) {
                ChatUtils.sendMessage(sender, "Usage: /tokens <give/take> <player> <token_id> <amount>");
                return true;
            }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                ChatUtils.sendMessage(sender, "<red>Player not found.");
                return true;
            }
            TokenType type = tokenManager.getTokenType(args[2]);
            if (type == null) {
                ChatUtils.sendMessage(sender, "<red>Invalid Token ID.");
                return true;
            }
            double amount;
            try {
                amount = Double.parseDouble(args[3]);
            } catch (NumberFormatException e) {
                ChatUtils.sendMessage(sender, "<red>Invalid amount.");
                return true;
            }
            if (args[0].equalsIgnoreCase("give")) {
                tokenManager.addBalance(target.getUniqueId(), type.getId(), amount);
                ChatUtils.sendMessage(sender, "Gave <yellow>" + amount + " " + type.getDisplayName() + "</yellow> to <yellow>" + target.getName() + "</yellow>");
            } else {
                tokenManager.removeBalance(target.getUniqueId(), type.getId(), amount);
                ChatUtils.sendMessage(sender, "Took <yellow>" + amount + " " + type.getDisplayName() + "</yellow> from <yellow>" + target.getName() + "</yellow>");
            }
            return true;
        }
        ChatUtils.sendMessage(sender, "Unknown subcommand. Type <yellow>/token help</yellow> for help.");
        return true;
    }

    private void sendHelp(CommandSender sender) {
        ChatUtils.sendHelpHeader(sender);
        ChatUtils.sendHelpMessage(sender, "balance [id]", "Check your token balance.");
        if (sender.hasPermission("eizzotokens.admin")) {
            ChatUtils.sendHelpMessage(sender, "admin", "Open admin token manager.");
            ChatUtils.sendHelpMessage(sender, "give <player> <id> <amount>", "Give tokens to a player.");
            ChatUtils.sendHelpMessage(sender, "take <player> <id> <amount>", "Remove tokens from a player.");
        }
        ChatUtils.sendHelpMessage(sender, "help", "Show this help menu.");
    }

}

