package com.cameratweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Tiny JSON config stored in {@code config/camera-tweaks.json}. */
public final class CameraConfig {
	public static final float MIN = 0.0f;
	public static final float MAX = 5.0f;
	public static final float STEP = 0.1f;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** Fields are named like a camera setting on purpose. */
	private static final class Data {
		boolean bobbing = false;
		float bobbingStrength = 0.5f;
	}

	private static Data data = new Data();

	private CameraConfig() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("camera-tweaks.json");
	}

	public static void load() {
		Path file = file();
		if (!Files.exists(file)) {
			save();
			return;
		}
		try (Reader reader = Files.newBufferedReader(file)) {
			Data loaded = GSON.fromJson(reader, Data.class);
			if (loaded != null) {
				data = loaded;
				data.bobbingStrength = clamp(data.bobbingStrength);
			}
		} catch (Exception e) {
			data = new Data();
		}
	}

	public static void save() {
		try {
			Files.createDirectories(file().getParent());
			try (Writer writer = Files.newBufferedWriter(file())) {
				GSON.toJson(data, writer);
			}
		} catch (IOException ignored) {
		}
	}

	public static boolean isActive() {
		return data.bobbing && data.bobbingStrength > 0.0f;
	}

	public static boolean isEnabled() {
		return data.bobbing;
	}

	public static void setEnabled(boolean enabled) {
		data.bobbing = enabled;
		save();
	}

	public static float strength() {
		return data.bobbingStrength;
	}

	public static void changeStrength(float delta) {
		float value = Math.round((data.bobbingStrength + delta) * 10.0f) / 10.0f;
		data.bobbingStrength = clamp(value);
		save();
	}

	private static float clamp(float value) {
		return Math.max(MIN, Math.min(MAX, value));
	}
}
