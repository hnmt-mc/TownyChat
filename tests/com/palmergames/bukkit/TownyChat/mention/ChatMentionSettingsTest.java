package com.palmergames.bukkit.TownyChat.mention;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatMentionSettingsTest {
	private static YamlConfiguration parse(String text) throws Exception {
		var config = new YamlConfiguration();
		config.loadFromString(text);
		return config;
	}

	@Test
	void 既定の内容のファイルは既定の設定になる() throws Exception {
		assertEquals(ChatMentionSettings.defaults(), ChatMentionSettings.load(parse(ChatMentionSettings.DEFAULT_FILE)));
	}

	@Test
	void 足りない項目は既定値で補う() throws Exception {
		assertEquals(ChatMentionSettings.defaults(), ChatMentionSettings.load(parse("")));
		assertEquals("#112233", ChatMentionSettings.load(parse("color: '#112233'")).color());
	}

	@Test
	void 正しくない値は項目名つきで断る() {
		assertTrue(assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.load(parse("color: gold"))).getMessage().contains("color"));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.load(parse("enabled: 'yes'")));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.load(parse("sound:\n  name: Bad Name")));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.load(parse("sound:\n  volume: 2")));
		assertThrows(IllegalArgumentException.class, () -> ChatMentionSettings.load(parse("sound:\n  pitch: 0.1")));
	}

	@Test
	void ファイルが無ければ既定の内容で作り_壊れていれば既定で動かす(@TempDir File directory) throws Exception {
		var file = new File(directory, "mention.yml");
		assertEquals(ChatMentionSettings.defaults(), ChatMentionSettings.loadFile(file, Logger.getAnonymousLogger()));
		assertEquals(ChatMentionSettings.DEFAULT_FILE, Files.readString(file.toPath()));
		Files.writeString(file.toPath(), "color: gold\n");
		assertEquals(ChatMentionSettings.defaults(), ChatMentionSettings.loadFile(file, Logger.getAnonymousLogger()));
		assertEquals("color: gold\n", Files.readString(file.toPath()));
	}
}
