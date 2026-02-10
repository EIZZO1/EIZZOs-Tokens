package com.eizzo.tokens.utils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
public class ChatUtils {
    private static final MiniMessage mm = MiniMessage.miniMessage();
    private static final String PREFIX = "<gradient:#FF55FF:#FF00FF><b>[EIZZOs-Tokens]</b></gradient> <gray>» </gray>";
    public static void sendMessage(CommandSender sender, String message) {
        sender.sendMessage(mm.deserialize(PREFIX + "<white>" + message));
    }

    public static void sendHelpHeader(CommandSender sender) {
        sender.sendMessage(mm.deserialize("<gradient:#FF55FF:#FF00FF><b>--- EIZZOs-Tokens ---</b></gradient>"));
    }

    public static void sendHelpMessage(CommandSender sender, String command, String description) {
         sender.sendMessage(mm.deserialize("<gradient:#FF55FF:#FF00FF><b>»</b></gradient> <light_purple>/tokens " + command + "</light_purple> <gray>-- " + description));
    }

    public static Component format(String message) {
        return mm.deserialize(message);
    }

}
