package com.palmergames.bukkit.TownyChat.mention;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ChatMentionConfigureTest {
	@Test
	void 渡された設定で色と有効を切り替える() {
		var mention = new ChatMention(ChatMentionSettings.defaults());
		assertEquals("§x§F§F§D§5§4§F@Taro§r", mention.renderFor("", "Taro", "", "Taro"));

		mention.configure(ChatMentionSettings.of(true, "#112233", true, "minecraft:a.b", 1f, 1f));
		assertEquals("§x§1§1§2§2§3§3@Taro§r", mention.renderFor("", "Taro", "", "Taro"));

		mention.configure(ChatMentionSettings.of(false, "#112233", true, "minecraft:a.b", 1f, 1f));
		assertNull(mention.renderFor("", "Taro", "", "Taro"));
	}
}
