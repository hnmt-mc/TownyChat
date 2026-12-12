package com.palmergames.bukkit.TownyChat.mention;

import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * チャットで名前を呼ばれた人にだけ、名前を色付きの {@code @名前} に書き換えて見せ、音で知らせます。
 *
 * <p>ほかの人には元の文のまま届けます。書き換えるのは発言の本文だけで、発言者の名前や称号にある同じ綴りには触りません。
 * 本文の前に付いていた色や書式は、名前のあとで元に戻します。
 *
 * <p>同じサーバーの発言は {@link ChatMentionListener} が、ほかのサーバーから届いた発言は
 * hnmt-core の中継が {@code Chat#renderMention} と {@code Chat#notifyMention} を通して、同じ処理を使います。
 */
public final class ChatMention {
	private volatile ChatMentionSettings settings;

	public ChatMention(ChatMentionSettings settings) {
		this.settings = settings;
	}

	public ChatMentionSettings settings() {
		return settings;
	}

	/** 設定を差し替えます（hnmt-core が再読み込みのたびに渡します）。 */
	public void configure(ChatMentionSettings settings) {
		this.settings = settings;
	}

	public boolean enabled() {
		return settings.enabled();
	}

	/**
	 * 呼ばれた人へ見せる1行を作ります。
	 *
	 * @param before        本文より前の部分（称号や発言者名など）
	 * @param message       発言の本文
	 * @param after         本文より後の部分
	 * @param recipientName 呼ばれたかを調べる人の名前
	 * @return 書き換えた1行。無効のとき、または名前が出ていないときは {@code null}
	 */
	public String renderFor(String before, String message, String after, String recipientName) {
		var current = settings;
		if (!current.enabled()) return null;
		return render(before, message, after, recipientName, current.color());
	}

	/** 呼ばれた人に音を鳴らします。プレイヤーを扱えるスレッドから呼んでください。 */
	public void notify(Player player) {
		var current = settings;
		if (!current.enabled() || !current.soundOn()) return;
		Sound sound = Registry.SOUNDS.get(org.bukkit.NamespacedKey.fromString(current.soundName()));
		if (sound == null) return;
		player.playSound(player.getLocation(), sound, current.soundVolume(), current.soundPitch());
	}

	/**
	 * 本文の中の名前を、色付きの {@code @名前} に書き換えた1行を返します。
	 *
	 * @return 書き換えた1行。名前が出ていなければ {@code null}
	 */
	public static String render(String before, String message, String after, String name, String color) {
		if (name == null || name.isEmpty() || message == null || message.isEmpty()) return null;
		Matcher matcher = Pattern.compile("(?<![A-Za-z0-9_])@?(" + Pattern.quote(name) + ")(?![A-Za-z0-9_])",
				Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(message);
		String mention = legacyColor(color);
		StringBuilder body = new StringBuilder();
		int last = 0;
		boolean found = false;
		while (matcher.find()) {
			found = true;
			body.append(message, last, matcher.start());
			// 名前のあとで元の色に戻すため、本文の途中で変わった色も数える。
			String active = activeStyle(before + body);
			body.append(mention).append('@').append(matcher.group(1)).append("§r").append(active);
			last = matcher.end();
		}
		if (!found) return null;
		body.append(message, last, message.length());
		return before + body + after;
	}

	/** {@code #RRGGBB} を {@code §x§R§R§G§G§B§B} にします。 */
	static String legacyColor(String color) {
		StringBuilder text = new StringBuilder("§x");
		for (char digit : color.substring(1).toLowerCase(Locale.ROOT).toCharArray()) {
			text.append('§').append(Character.toUpperCase(digit));
		}
		return text.toString();
	}

	/**
	 * 文の終わりの時点で効いている色と書式（{@code §} の並び）を返します。
	 * 色は書式を打ち消し、{@code §r} は全部を戻します。
	 */
	static String activeStyle(String text) {
		String color = "";
		StringBuilder formats = new StringBuilder();
		for (int i = 0; i < text.length() - 1; i++) {
			if (text.charAt(i) != '§') continue;
			char code = Character.toLowerCase(text.charAt(i + 1));
			if (code == 'x' && isHex(text, i)) {
				color = text.substring(i, i + 14);
				formats.setLength(0);
				i += 13;
			} else if ((code >= '0' && code <= '9') || (code >= 'a' && code <= 'f')) {
				color = "§" + code;
				formats.setLength(0);
				i++;
			} else if (code == 'r') {
				color = "";
				formats.setLength(0);
				i++;
			} else if ("klmno".indexOf(code) >= 0) {
				formats.append('§').append(code);
				i++;
			}
		}
		return color + formats;
	}

	private static boolean isHex(String text, int start) {
		if (start + 14 > text.length()) return false;
		for (int i = 2; i < 14; i += 2) {
			if (text.charAt(start + i) != '§' || Character.digit(text.charAt(start + i + 1), 16) < 0) return false;
		}
		return true;
	}
}
