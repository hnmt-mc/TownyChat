package com.palmergames.bukkit.TownyChat.mention;

import com.palmergames.bukkit.TownyChat.Chat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;

/**
 * 同じサーバーのチャットで名前を呼ばれた人にだけ、色付きの {@code @名前} に書き換えた文を届けます。
 *
 * <p>TownyChat 自身がチャンネルの書式と宛先を決め終わったあとに動かすため、{@link EventPriority#MONITOR} で受けます。
 * 宛先は TownyChat が決めた人だけを見るので、町・国・範囲のチャンネルの外へは届きません。
 * 呼ばれた人は宛先から外し、書き換えた文を自分で送ります。ほかの人の宛先と書式は変えません。
 * 書式に本文（{@code %2$s}）が1つだけあるときだけ働きます。
 */
public final class ChatMentionListener implements Listener {
	/** 書式に本文の代わりに入れる目印。私用領域の文字で挟み、リスナーごとの乱数を入れて、プレイヤーが同じ並びを作れないようにする。 */
	private final String mark = "" + java.util.UUID.randomUUID() + "";

	private final ChatMention mention;
	private final BiConsumer<Player, Runnable> onPlayerThread;

	/**
	 * @param mention        名前を呼ぶ機能
	 * @param onPlayerThread プレイヤーに触る処理（音）を、そのプレイヤーを扱えるスレッドへ渡す手段
	 */
	public ChatMentionListener(ChatMention mention, BiConsumer<Player, Runnable> onPlayerThread) {
		this.mention = mention;
		this.onPlayerThread = onPlayerThread;
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onChat(AsyncPlayerChatEvent event) {
		if (!mention.enabled()) return;
		String format = event.getFormat();
		if (format == null || count(format, "%2$s") != 1) return;
		String full;
		try {
			full = String.format(Locale.ROOT, format, event.getPlayer().getDisplayName(), mark);
		} catch (RuntimeException invalidFormat) {
			return;   // 書式を読めないときは何もしない（チャット自体は止めない）
		}
		// 目印が1つだけ見つかるときだけ働く（表示名などに同じ並びが混ざっていたら、本文の位置を取り違えるため）。
		int at = full.indexOf(mark);
		if (at < 0 || at != full.lastIndexOf(mark)) return;
		String before = full.substring(0, at);
		String after = full.substring(at + mark.length());
		String message = event.getMessage();
		List<Player> mentioned = new ArrayList<>();
		for (Player recipient : new ArrayList<>(event.getRecipients())) {
			if (recipient.getUniqueId().equals(event.getPlayer().getUniqueId())) continue;
			String line = mention.renderFor(before, message, after, recipient.getName());
			if (line == null) continue;
			event.getRecipients().remove(recipient);
			recipient.sendMessage(line);
			mentioned.add(recipient);
		}
		for (Player player : mentioned) onPlayerThread.accept(player, () -> mention.notify(player));
	}

	private static int count(String text, String part) {
		int found = 0;
		for (int index = text.indexOf(part); index >= 0; index = text.indexOf(part, index + part.length())) found++;
		return found;
	}
}
