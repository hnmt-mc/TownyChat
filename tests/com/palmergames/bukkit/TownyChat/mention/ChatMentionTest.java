package com.palmergames.bukkit.TownyChat.mention;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ChatMentionTest {
	private static final String GOLD = "§x§F§F§D§5§4§F";

	@Test
	void 名前を色とアットマークつきに書き換えて元の色へ戻す() {
		assertEquals("§7[町] §fHanako: §7こんにちは " + GOLD + "@Taro§r§7 さん",
				ChatMention.render("§7[町] §fHanako: §7", "こんにちは Taro さん", "", "Taro", "#FFD54F"));
	}

	@Test
	void 大文字小文字は区別せず入力のままの綴りを残す() {
		assertEquals("§ra " + GOLD + "@tARo§r ", ChatMention.render("§r", "a tARo", " ", "Taro", "#FFD54F"));
	}

	@Test
	void 前後が英数字や下線のときは一致にしない() {
		assertNull(ChatMention.render("", "Taro123 と my_Taro と TaroTaro", "", "Taro", "#FFD54F"));
	}

	@Test
	void すでにアットマークがついているときは重ねない() {
		assertEquals("やあ " + GOLD + "@Taro§r", ChatMention.render("", "やあ @Taro", "", "Taro", "#FFD54F"));
	}

	@Test
	void 一致がなければ空を返す() {
		assertNull(ChatMention.render("", "こんにちは", "", "Taro", "#FFD54F"));
		assertNull(ChatMention.render("", "", "", "Taro", "#FFD54F"));
		assertNull(ChatMention.render("", "Taro", "", "", "#FFD54F"));
	}

	@Test
	void 名前が複数回出たらすべて書き換える() {
		assertEquals(GOLD + "@Taro§r と " + GOLD + "@Taro§r", ChatMention.render("", "Taro と Taro", "", "Taro", "#FFD54F"));
	}

	@Test
	void 名前の記号は正規表現として扱わない() {
		assertEquals("やあ " + GOLD + "@.Ta+ro§r", ChatMention.render("", "やあ .Ta+ro", "", ".Ta+ro", "#FFD54F"));
		assertNull(ChatMention.render("", "やあ xTaxro", "", ".Ta+ro", "#FFD54F"));
	}

	@Test
	void 直前の書式を引き継ぐ() {
		String style = "§x§1§2§3§4§5§6§l";
		assertEquals(style + GOLD + "@Taro§r" + style + "!", ChatMention.render(style, "Taro!", "", "Taro", "#FFD54F"));
	}

	@Test
	void 本文の途中で変わった色も名前のあとで戻す() {
		assertEquals("§7§cabc " + GOLD + "@Taro§r§c", ChatMention.render("§7", "§cabc Taro", "", "Taro", "#FFD54F"));
	}

	@Test
	void 無効のときは書き換えない() {
		var off = new ChatMention(new ChatMentionSettings(false, "#FFD54F", true, "minecraft:a:b", 1f, 1f));
		assertNull(off.renderFor("", "Taro", "", "Taro"));
		var on = new ChatMention(ChatMentionSettings.defaults());
		assertEquals(GOLD + "@Taro§r", on.renderFor("", "Taro", "", "Taro"));
	}
}
