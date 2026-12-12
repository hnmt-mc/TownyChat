package com.palmergames.bukkit.TownyChat.mention;

import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatMentionListenerTest {
	private static final String GOLD = "§x§F§F§D§5§4§F";

	/** 送られた文と、音を鳴らすよう頼まれた回数を覚えるだけの Player。 */
	private record Fake(Player player, List<String> received) { }

	private final List<Player> sounded = new ArrayList<>();
	private ChatMention mention;
	private ChatMentionListener listener;

	@BeforeEach
	void setUp() {
		sounded.clear();
		mention = new ChatMention(ChatMentionSettings.defaults());
		listener = new ChatMentionListener(mention, (player, task) -> sounded.add(player));
	}

	private static Fake fake(String name) {
		var received = new ArrayList<String>();
		UUID id = UUID.nameUUIDFromBytes(name.getBytes());
		Player player = (Player) Proxy.newProxyInstance(Player.class.getClassLoader(), new Class<?>[]{Player.class}, (proxy, method, args) -> {
			switch (method.getName()) {
				case "getName", "getDisplayName" -> { return name; }
				case "getUniqueId" -> { return id; }
				case "sendMessage" -> { if (args != null && args.length == 1 && args[0] instanceof String text) received.add(text); return null; }
				case "equals" -> { return proxy == args[0]; }
				case "hashCode" -> { return System.identityHashCode(proxy); }
				case "toString" -> { return name; }
				default -> throw new UnsupportedOperationException(method.getName());
			}
		});
		return new Fake(player, received);
	}

	private static AsyncPlayerChatEvent chat(Fake sender, String message, Fake... recipients) {
		Set<Player> set = new LinkedHashSet<>();
		for (Fake recipient : recipients) set.add(recipient.player());
		var event = new AsyncPlayerChatEvent(true, sender.player(), message, set);
		event.setFormat("§7[町] %1$s: §7%2$s");
		return event;
	}

	@Test
	void 呼ばれた人にだけ書き換えた文を送り宛先から外す() {
		var hanako = fake("Hanako");
		var taro = fake("Taro");
		var jiro = fake("Jiro");
		var event = chat(hanako, "Taro こんにちは", taro, jiro);

		listener.onChat(event);

		assertEquals(List.of("§7[町] Hanako: §7" + GOLD + "@Taro§r§7 こんにちは"), taro.received());
		assertTrue(jiro.received().isEmpty());
		assertEquals(Set.of(jiro.player()), event.getRecipients());
		assertEquals(List.of(taro.player()), sounded);
	}

	@Test
	void 宛先にいない人には送らない() {
		var taro = fake("Taro");
		var jiro = fake("Jiro");
		// TownyChat が町チャットの宛先から外した人（Taro）は、呼ばれても何も受け取らない。
		var event = chat(fake("Hanako"), "Taro", jiro);
		listener.onChat(event);
		assertTrue(taro.received().isEmpty());
		assertEquals(Set.of(jiro.player()), event.getRecipients());
		assertTrue(sounded.isEmpty());
	}

	@Test
	void 発言者の名前や称号にある同じ綴りは書き換えない() {
		var taro = fake("Taro");
		var jiro = fake("Jiro");
		var event = chat(taro, "こんにちは", taro, jiro);
		listener.onChat(event);
		assertEquals(Set.of(taro.player(), jiro.player()), event.getRecipients());
		assertTrue(sounded.isEmpty());
	}

	@Test
	void 自分の発言でも自分の名前に反応する() {
		var taro = fake("Taro");
		var event = chat(taro, "Taro は私です", taro);
		listener.onChat(event);
		assertEquals(1, taro.received().size());
		assertTrue(taro.received().get(0).contains("@Taro"));
		assertTrue(event.getRecipients().isEmpty());
		assertEquals(List.of(taro.player()), sounded);
	}

	@Test
	void 無効のときは何もしない() {
		mention = new ChatMention(new ChatMentionSettings(false, "#FFD54F", true, "minecraft:a:b", 1f, 1f));
		listener = new ChatMentionListener(mention, (player, task) -> sounded.add(player));
		var taro = fake("Taro");
		var event = chat(fake("Hanako"), "Taro", taro);
		listener.onChat(event);
		assertTrue(taro.received().isEmpty());
		assertEquals(Set.of(taro.player()), event.getRecipients());
	}

	@Test
	void 表示名に目印のような並びがあっても本文の位置を取り違えない() {
		var taro = fake("Taro");
		// 発言者の表示名に、書式の中へ入りうる私用領域の文字と、書式の記号を混ぜる。
		var sender = fake("townychat-mention %2$s");
		var event = chat(sender, "Taro こんにちは", taro);
		listener.onChat(event);
		assertEquals(1, taro.received().size());
		assertTrue(taro.received().get(0).endsWith(GOLD + "@Taro§r§7 こんにちは"));
	}

	@Test
	void 本文の位置が決まらない書式では何もしない() {
		var taro = fake("Taro");
		var event = chat(fake("Hanako"), "Taro", taro);
		event.setFormat("%2$s %2$s");
		listener.onChat(event);
		event.setFormat("本文なし %1$s");
		listener.onChat(event);
		assertTrue(taro.received().isEmpty());
		assertEquals(Set.of(taro.player()), event.getRecipients());
	}
}
