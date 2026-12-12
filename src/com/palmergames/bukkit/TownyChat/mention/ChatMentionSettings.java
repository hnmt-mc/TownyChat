package com.palmergames.bukkit.TownyChat.mention;

import org.bukkit.configuration.file.YamlConfiguration;

import java.util.regex.Pattern;

/**
 * 名前を呼ばれたときの設定です。{@code plugins/TownyChat/mention.yml} から読みます。
 * Towny の有無にかかわらず同じファイルを使うので、スタンドアロンのサーバーでも動きます。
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

	/** 既定の設定。ファイルが無いときに書き出す内容と同じです。 */
	public static ChatMentionSettings defaults() {
		return new ChatMentionSettings(true, "#FFD54F", true, "minecraft:entity.experience_orb.pickup", 0.6f, 1.2f);
	}

	/**
	 * 設定を読みます。足りない項目は既定値で補い、正しくない値は例外にします。
	 *
	 * @throws IllegalArgumentException 値が正しくないとき（どの項目かを含みます）
	 */
	public static ChatMentionSettings load(YamlConfiguration config) {
		var base = defaults();
		boolean enabled = bool(config, "enabled", base.enabled());
		String color = config.get("color", base.color()) instanceof String text ? text : null;
		if (color == null || !COLOR.matcher(color).matches()) {
			throw new IllegalArgumentException("mention.yml: color は #RRGGBB で書いてください");
		}
		boolean soundOn = bool(config, "sound.enabled", base.soundOn());
		String name = config.get("sound.name", base.soundName()) instanceof String text ? text : null;
		if (name == null || !SOUND.matcher(name).matches()) {
			throw new IllegalArgumentException("mention.yml: sound.name の音の名前が正しくありません");
		}
		return new ChatMentionSettings(enabled, color, soundOn, name,
				number(config, "sound.volume", base.soundVolume(), 0, 1),
				number(config, "sound.pitch", base.soundPitch(), 0.5, 2));
	}

	/** 初めて起動したときに書き出す {@code mention.yml}。 */
	static final String DEFAULT_FILE = """
			# チャットで名前を呼ばれたときの設定です。変更後は /townychat reload を実行してください。
			# 自分の名前が発言に出たとき、その人の画面だけ名前を色付きの @名前 にして、音を鳴らします。
			# ほかの人には、元の文のまま届きます。自分の発言には反応しません。
			enabled: true
			# 呼ばれた名前の色（#RRGGBB）。
			color: '#FFD54F'
			sound:
			  enabled: true
			  # 音の名前。
			  name: minecraft:entity.experience_orb.pickup
			  # 音量は 0〜1、高さは 0.5〜2。
			  volume: 0.6
			  pitch: 1.2
			""";

	/**
	 * {@code mention.yml} を読みます。ファイルが無ければ既定の内容で作ります。
	 * 読めないときや値が正しくないときは、理由をログに書いて既定の設定で動かします。
	 */
	public static ChatMentionSettings loadFile(java.io.File file, java.util.logging.Logger log) {
		try {
			if (!file.exists()) {
				java.nio.file.Files.writeString(file.toPath(), DEFAULT_FILE);
			}
			var config = new YamlConfiguration();
			config.load(file);
			return load(config);
		} catch (java.io.IOException | org.bukkit.configuration.InvalidConfigurationException | IllegalArgumentException error) {
			log.warning("mention.yml を読めなかったので、既定の設定で動かします: " + error.getMessage());
			return defaults();
		}
	}

	private static boolean bool(YamlConfiguration config, String path, boolean fallback) {
		if (!(config.get(path, fallback) instanceof Boolean value)) {
			throw new IllegalArgumentException("mention.yml: " + path + " は true か false で書いてください");
		}
		return value;
	}

	private static float number(YamlConfiguration config, String path, float fallback, double min, double max) {
		if (!(config.get(path, fallback) instanceof Number value) || !Double.isFinite(value.doubleValue())
				|| value.doubleValue() < min || value.doubleValue() > max) {
			throw new IllegalArgumentException("mention.yml: " + path + " は " + min + " から " + max + " の間で書いてください");
		}
		return value.floatValue();
	}
}
