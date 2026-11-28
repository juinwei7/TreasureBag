package org.weiwei.treasureBag.util;

import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.weiwei.treasureBag.Main;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

/**
 * 消息工具類，用於處理翻譯和玩家通信
 */
public enum Message {
    MESSAGE__PREFIX,
    MESSAGE__RELOAD_ALL,
    MESSAGE__RELOAD_SINGLE,
    MESSAGE__RELOAD_NULL,
    MESSAGE__NO_PERMISSION,
    MESSAGE__NO_PLAYER,
    MESSAGE__PLAYER_ONLY,
    MESSAGE__CONSOLE_ONLY,
    MESSAGE__LIMIT_COMMAND,
    MESSAGE__UNKNOWN_COMMAND,
    MESSAGE__UNKNOWN_SUBCOMMAND,
    MESSAGE__NOT_ENOUGH_MONEY,
    MESSAGE__NOT_ENOUGH_MONEY_TYPE,
    MESSAGE__MAIN_HAND_AIR,
    MESSAGE__FEATURE_NOT_ENABLED,
    MESSAGE__LIMIT_SERVER,
    MESSAGE__COOLDOWN_BAR,
    MESSAGE__INVALID_NUMBER,
    MESSAGE__INVALID_ARGS,
    MESSAGE__NOTIFICATION_MANGER,
    MESSAGE__TIME_FORMAT_ERROR,
    MESSAGE__PLUGIN_DISABLED,
    MESSAGE__ERROR,
    MESSAGE__SUCCESS,
    MESSAGE__BAG_FORCE_DROPPED,
    MESSAGE__BAG_OVERFLOW_NOTICE,
    MESSAGE__BAG_OVERFLOW_TAKEN,
    MESSAGE__BAG_OVERFLOW_NO_ROOM,
    MESSAGE__BAG_OVERFLOW_DROPPED,
    MESSAGE__BAG_OVERFLOW_DONE,
    MESSAGE__BAG_OVERFLOW_BACK_BLOCKED,
    MESSAGE__BAG_CONTAINER_FORBIDDEN,
    MESSAGE__BAG_TARGET_IN_USE,
    MESSAGE__DB_TYPE_CHANGED,
    MESSAGE__BAG_OWNER_IN_USE,
    MESSAGE__BAG_SAVE_PENDING,
    MESSAGE__BAG_SAVE_FAILED,
    MESSAGE__BAG_SAVE_RECOVERED,
    MESSAGE__BAG_READ_ONLY,
    MESSAGE__BAG_DEPOSITED,
    MESSAGE__BAG_DEPOSIT_NONE,
    MESSAGE__BAG_FULL,
    MESSAGE__BAG_RENAME_HINT,
    MESSAGE__BAG_RENAMED,
    MESSAGE__BAG_RENAME_CLEARED,
    MESSAGE__BAG_RENAME_TOO_LONG,
    MESSAGE__BAG_INVALID_PAGE,
    MESSAGE__BAG_LOG_HEADER,
    MESSAGE__BAG_LOG_EMPTY,
    MESSAGE__BAG_LOG_NEXT,
    MESSAGE__ORE_LOAD_FAILED,
    MESSAGE__ORE_FULL,
    MESSAGE__ORE_NO_ROOM,
    MESSAGE__ORE_WITHDRAWN,
    MESSAGE__ORE_WITHDRAWN_BLOCKS,
    MESSAGE__ORE_COMPRESS_NOT_ENOUGH,
    MESSAGE__ORE_COLLECT_ALL_ON,
    MESSAGE__ORE_COLLECT_ALL_OFF,
    MESSAGE__ORE_DEPOSITED,
    MESSAGE__ORE_DEPOSIT_NONE,
    MESSAGE__ORE_NOT_PLAIN,
    MESSAGE__ORE_FORBIDDEN,
    MESSAGE__ORE_TOO_MANY_KINDS,
    MESSAGE__ORE_REMOVED,
    MESSAGE__ORE_NOT_EMPTY,
    MESSAGE__ORE_UNKNOWN_ITEM,
    MESSAGE__ORE_ADMIN_ADDED,
    MESSAGE__ORE_ADMIN_TAKEN,
    MESSAGE__ORE_ADMIN_SPACE,
    MESSAGE__ORE_ADMIN_SPACE_DEFAULT,
    MESSAGE__ORE_ADMIN_USAGE,
    MESSAGE__ORE_IMPORT_RESULT,
    MESSAGE__VAULT_ITEM_MISSING,
    MESSAGE__MATERIAL_LOAD_FAILED,
    MESSAGE__MATERIAL_FULL,
    MESSAGE__MATERIAL_WITHDRAWN,
    MESSAGE__MATERIAL_DEPOSITED,
    MESSAGE__MATERIAL_FORBIDDEN,
    MESSAGE__MATERIAL_REMOVED,
    MESSAGE__MATERIAL_VIP_ONLY,
    MESSAGE__MATERIAL_HINT,
    MESSAGE__MATERIAL_UNKNOWN_ITEM,
    MESSAGE__MATERIAL_ADMIN_ADDED,
    MESSAGE__MATERIAL_ADMIN_TAKEN,
    MESSAGE__MATERIAL_ADMIN_SPACE,
    MESSAGE__MATERIAL_ADMIN_SPACE_DEFAULT,
    MESSAGE__MATERIAL_ADMIN_USAGE,

    FORMAT__TIME_S,
    FORMAT__TIME_M,
    FORMAT__TIME_H,
    FORMAT__TIME_D,
    FORMAT__TIME_Y,
    FORMAT__IS_NULL,

    COMMAND__OPEN,
    COMMAND__RELOAD,
    COMMAND__FORCE,
    COMMAND__NAME,
    COMMAND__LOG,
    COMMAND__ORE,
    COMMAND__ORE_ADMIN,
    COMMAND__MATERIAL,
    COMMAND__MATERIAL_ADMIN,

    ADMIN_MESSAGE__EDIT_DISABLED,

    MENU_TITLE__ADMIN_MENU,
    MENU_TITLE__VIEW_MENU,
    MENU_TITLE__BAG_MENU,
    MENU_TITLE__OVERFLOW_MENU,
    MENU_TITLE__ORE_MENU,
    MENU_TITLE__MATERIAL_MENU,

    MENU_ITEM__BROKEN_NAME,
    MENU_ITEM__BROKEN_LORE,

    HELP__FIRST_LINE,
    HELP__HOVER,


    ;


    private static final Tool tool = new Tool(); // 工具類，用於處理消息
    @Getter
    private static YamlConfiguration messages; // 消息配置文件

    /**
     * 加載消息配置文件
     */
    public static void loadMessage() {
        File file = new File(Main.getInst().getDataFolder(), "Message.yml");

        if (!file.exists()) {
            Main.getInst().getLogger().info("創建 Message.yml");
            Main.getInst().saveResource("Message.yml", true);
        }
        messages = YamlConfiguration.loadConfiguration(file);
        // 伺服器上的 Message.yml 只在不存在時才會寫出，新版加的訊息靠 jar 內建的預設值補上
        InputStream defaults = Main.getInst().getResource("Message.yml");
        if (defaults != null) {
            messages.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(defaults, StandardCharsets.UTF_8)));
        }
        tool.setConfig(messages);
    }

    /**
     * 獲取格式化的字串消息
     *
     * @param loc  消息的枚舉值
     * @param args 格式化參數
     * @return 格式化後的字串
     */
    public static String getMsg(Message loc, Object... args) {
        return tool.getString(loc.toString(), args);
    }

    /**
     * 獲取格式化的字串列表
     *
     * @param loc  消息的枚舉值
     * @param args 格式化參數
     * @return 格式化後的字串列表
     */
    public static List<String> getStringList(Message loc, Object... args) {
        return tool.getStringList(loc.toString(), args);
    }

    /**
     * 發送消息給實體（玩家或生物）
     *
     * @param sender 接收消息的實體
     * @param loc    消息的枚舉值
     * @param args   格式化參數
     */
    public static void send(CommandSender sender, Message loc, Object... args) {
        tool.send(sender, loc.toString(), args);
    }

    public static void sendPrefix(CommandSender sender, Message loc, Object... args) {
        tool.sendPrefix(sender, loc.toString(), args);
    }


    /**
     * 發送純文本消息給實體（玩家或生物）
     *
     * @param sender 接收消息的實體
     * @param loc    消息的枚舉值
     * @param args   格式化參數
     */
    public static void sendList(CommandSender sender, Message loc, Object... args) {
        List<String> list = tool.getStringList(loc.toString(), args);
        if (list == null || list.isEmpty()) return;
        list.forEach(sender::sendMessage);
    }


    @Override
    public String toString() {
        return name().replace("__", ".");
    }

    /**
     * 訊息處理工具類
     */
    @Setter
    public static class Tool {
        public static final Pattern HEX_PATTERN = Pattern.compile("&#(\\w{5}[0-9a-f])"); // HEX 顏色匹配模式
        private YamlConfiguration config; // 配置文件

        /**
         * 轉換文本中的十六進制顏色代碼
         *
         * @param textToTranslate 含有十六進制顏色代碼的文本
         * @return 轉換後的文本
         */
        public static String translateHexCodes(String textToTranslate) {
            if (textToTranslate == null) return "";

            Matcher matcher = HEX_PATTERN.matcher(textToTranslate);
            StringBuffer buffer = new StringBuffer();

            while (matcher.find()) {
                matcher.appendReplacement(buffer, ChatColor.of("#" + matcher.group(1)).toString());
            }

            return matcher.appendTail(buffer).toString();
        }

        /**
         * 從配置中獲取格式化的字串
         *
         * @param loc  配置鍵
         * @param args 格式化參數
         * @return 格式化後的字串
         */
        public String getString(String loc, Object... args) {
            // 不帶預設值的 getString 才會讀 setDefaults 補上的內容
            String message = config.getString(loc);
            if (message == null) message = "空消息: " + loc;
            return translateHexCodes(MessageFormat.format(message, args)).replace("&", "§");
        }

        /**
         * 從配置中獲取格式化的字串列表
         *
         * @param loc  配置鍵
         * @param args 格式化參數
         * @return 格式化後的字串列表
         */
        public List<String> getStringList(String loc, Object... args) {
            List<String> list = config.getStringList(loc);
            if (list.isEmpty()) return Collections.singletonList("空消息: " + loc);

            IntStream.range(0, list.size()).forEach(i -> list.set(i, translateHexCodes(MessageFormat.format(list.get(i), args)).replace("&", "§")));
            return list;
        }

        /**
         * 發送消息給實體（玩家或生物）
         *
         * @param sender 接收消息的實體
         * @param loc    配置鍵
         * @param args   格式化參數
         */
        public void send(CommandSender sender, String loc, Object... args) {
            if (sender != null) {
                sender.sendMessage(getString(loc, args));
            }
        }

        public void sendPrefix(CommandSender sender, String loc, Object... args) {
            if (sender != null) {
                sender.sendMessage(Message.getMsg(Message.MESSAGE__PREFIX) + getString(loc, args));
            }
        }

        /**
         * 發送純文本消息給實體（玩家或生物）
         *
         * @param sender  接收消息的實體
         * @param message 要發送的消息文本
         */
        public void send(CommandSender sender, String message) {
            if (sender != null) {
                sender.sendMessage(message);
            }
        }
    }
}
