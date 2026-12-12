package com.palmergames.bukkit.TownyChat.mention;

import java.util.regex.Pattern;

/**
 * 名前を呼ばれたときの設定です。
 *
 * <p>TownyChat は設定のファイルを持ちません。値は hnmt-core が自分の設定（config.yml・sounds.yml）から読み、
 * {@code Chat#configureMention} で渡します。渡されるまでは {@link #defaults()} で動きます。
 *
 * @param enabled     機能の有効・無効
 * @param color       呼ばれた名前の色（{@code #RRGGBB}）
 * @param soundOn     音を鳴らすか
 * @param soundName   音の名前（{@code minecraft:...}）
 * @param soundVolume 音量（0〜1）
 * @param soundPitch  高さ（0.5〜2）
 */
public record ChatMentionSettings(boolean enabled, String color, boolean soundOn, String soundName,
                                  float soundVolume, float soundPitch) {
	private static final Pattern COLOR = Pattern.compile("#[0-9a-fA-F]{6}");
	private static final Pattern SOUND = Pattern.compile("[a-z0-9._-]+:[a-z0-9/._-]+");

	/** 設定が渡される前に使う既定の設定。 */
	public static ChatMentionSettings defaults() {
		return new ChatMentionSettings(true, "#FFD54F", true, "minecraft:entity.experience_orb.pickup", 0.6f, 1.2f);
	}

	/**
	 * 値を確かめて設定を作ります。
	 *
	 * @throws IllegalArgumentException 値が正しくないとき（どの項目かを含みます）
	 */
	public static ChatMentionSettings of(boolean enabled, String color, boolean soundOn, String soundName,
	                                     float soundVolume, float soundPitch) {
		if (color == null || !COLOR.matcher(color).matches()) {
			throw new IllegalArgumentException("color は #RRGGBB で指定してください");
		}
		if (soundName == null || !SOUND.matcher(soundName).matches()) {
			throw new IllegalArgumentException("soundName の音の名前が正しくありません");
		}
		if (!(soundVolume >= 0 && soundVolume <= 1)) {
			throw new IllegalArgumentException("soundVolume は 0 から 1 の間で指定してください");
		}
		if (!(soundPitch >= 0.5f && soundPitch <= 2)) {
			throw new IllegalArgumentException("soundPitch は 0.5 から 2 の間で指定してください");
		}
		return new ChatMentionSettings(enabled, color, soundOn, soundName, soundVolume, soundPitch);
	}
}
