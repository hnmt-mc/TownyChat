package com.palmergames.bukkit.TownyChat.mention;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatMentionSettingsTest {
	private static final String SOUND = "minecraft:entity.experience_orb.pickup";

	@Test
	void 正しい値から設定を作れる() {
		var settings = ChatMentionSettings.of(true, "#112233", false, SOUND, 0.5f, 2f);
		assertEquals("#112233", settings.color());
		assertEquals(false, settings.soundOn());
		assertEquals(ChatMentionSettings.defaults(), ChatMentionSettings.of(true, "#FFD54F", true, SOUND, 0.6f, 1.2f));
	}

	@Test
	void 正しくない値は項目名つきで断る() {
		assertTrue(assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.of(true, "gold", true, SOUND, 1f, 1f)).getMessage().contains("color"));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.of(true, null, true, SOUND, 1f, 1f));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.of(true, "#FFD54", true, SOUND, 1f, 1f));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.of(true, "#FFD54F", true, "Bad Name", 1f, 1f));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.of(true, "#FFD54F", true, null, 1f, 1f));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.of(true, "#FFD54F", true, SOUND, 2f, 1f));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.of(true, "#FFD54F", true, SOUND, Float.NaN, 1f));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.of(true, "#FFD54F", true, SOUND, 1f, 0.1f));
	}
}
