// SPDX-License-Identifier: MIT
package net.chatblocker.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.chatblocker.config.ChatBlockConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

import java.util.List;

/** 客户端命令 /chatblocker add|remove|list|reload，用于维护屏蔽关键词。 */
public final class ChatBlockCommand {

    private ChatBlockCommand() {
    }

    /** 注册命令树（Mod 入口调用一次） */
    public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
				dispatcher.register(ClientCommandManager.literal("chatblocker")
						.executes(context -> {
							// 不带子命令时给出用法提示，而不是 Brigadier 的原始报错
							context.getSource().sendFeedback(
									Component.translatable("chatblocker.command.usage"));
							return 0;
						})
						.then(ClientCommandManager.literal("add")
								.then(ClientCommandManager.argument("keyword", StringArgumentType.greedyString())
										.executes(ChatBlockCommand::executeAdd)))
						.then(ClientCommandManager.literal("remove")
								.then(ClientCommandManager.argument("keyword", StringArgumentType.greedyString())
										.executes(ChatBlockCommand::executeRemove)))
						.then(ClientCommandManager.literal("list")
								.executes(ChatBlockCommand::executeList))
						.then(ClientCommandManager.literal("reload")
								.executes(ChatBlockCommand::executeReload))));
    }

    /** /chatblocker add <关键词>：添加关键词并立即写盘（忽略大小写去重） */
    private static int executeAdd(CommandContext<FabricClientCommandSource> context) {
        String keyword = StringArgumentType.getString(context, "keyword").trim();
        FabricClientCommandSource source = context.getSource();
        ChatBlockConfig config = ChatBlockConfig.INSTANCE;

        if (keyword.isEmpty()) {
            source.sendFeedback(Component.translatable("chatblocker.command.keyword_empty"));
            return 0;
        }
        if (!config.addKeyword(keyword)) {
            source.sendFeedback(Component.translatable("chatblocker.command.keyword_exists", keyword));
            return 0;
        }
        if (!config.saveToDisk()) {
            source.sendFeedback(
                    Component.translatable("chatblocker.command.keyword_added_unsaved", keyword));
            return 0;
        }
        source.sendFeedback(Component.translatable("chatblocker.command.keyword_added", keyword));
        return 1;
    }

    /** /chatblocker remove <关键词>：移除关键词并立即写盘（忽略大小写） */
    private static int executeRemove(CommandContext<FabricClientCommandSource> context) {
        String keyword = StringArgumentType.getString(context, "keyword").trim();
        FabricClientCommandSource source = context.getSource();
        ChatBlockConfig config = ChatBlockConfig.INSTANCE;

        if (keyword.isEmpty()) {
            source.sendFeedback(Component.translatable("chatblocker.command.keyword_empty"));
            return 0;
        }
        if (!config.removeKeyword(keyword)) {
            source.sendFeedback(Component.translatable("chatblocker.command.keyword_not_found", keyword));
            return 0;
        }
        if (!config.saveToDisk()) {
            source.sendFeedback(
                    Component.translatable("chatblocker.command.keyword_removed_unsaved", keyword));
            return 0;
        }
        source.sendFeedback(Component.translatable("chatblocker.command.keyword_removed", keyword));
        return 1;
    }

    /** /chatblocker list：列出当前全部关键词与启用状态 */
    private static int executeList(CommandContext<FabricClientCommandSource> context) {
        FabricClientCommandSource source = context.getSource();
        ChatBlockConfig config = ChatBlockConfig.INSTANCE;
        List<String> keywords = config.getKeywords();

        if (keywords.isEmpty()) {
            source.sendFeedback(Component.translatable("chatblocker.command.keyword_list_empty"));
        } else {
            // 分隔符统一用英文逗号 + 空格，避免英文客户端出现中文顿号
            String key = config.isEnabled()
                    ? "chatblocker.command.keyword_list_enabled"
                    : "chatblocker.command.keyword_list_disabled";
            source.sendFeedback(Component.translatable(
                    key, keywords.size(), String.join(", ", keywords)));
        }
        return 1;
    }

    /** /chatblocker reload：从磁盘重新加载配置 */
    private static int executeReload(CommandContext<FabricClientCommandSource> context) {
        FabricClientCommandSource source = context.getSource();
        boolean success = ChatBlockConfig.INSTANCE.loadFromDisk();

        if (success) {
            source.sendFeedback(Component.translatable("chatblocker.command.reload_success"));
            return 1;
        }
        source.sendFeedback(Component.translatable("chatblocker.command.reload_fail"));
        return 0;
    }
}