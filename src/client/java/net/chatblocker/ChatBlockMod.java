// SPDX-License-Identifier: MIT
package net.chatblocker;

import net.chatblocker.command.ChatBlockCommand;
import net.chatblocker.config.ChatBlockConfig;
import net.chatblocker.event.ChatMessageHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Mod 客户端入口：加载配置并注册事件监听。 */
public class ChatBlockMod implements ClientModInitializer {

    /** Mod ID */
    public static final String MOD_ID = "chatblocker";

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("ChatBlocker starting");

        // 配置文件位于 .minecraft/config/chatblocker.json
        ChatBlockConfig.INSTANCE.setFilePath(
                FabricLoader.getInstance().getConfigDir().resolve("chatblocker.json"));
        ChatBlockConfig.INSTANCE.loadFromDisk();

        // 注册消息过滤事件
        ChatMessageHandler.register();

        // 注册客户端命令
        ChatBlockCommand.register();

        LOGGER.info("ChatBlocker initialized");
    }
}
