package com.cameratweaks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CameraTweaksClient implements ClientModInitializer {
	public static final String MOD_ID = "cameratweaks";

	private static KeyMapping toggleKey;
	private static KeyMapping upKey;
	private static KeyMapping downKey;

	@Override
	public void onInitializeClient() {
		CameraConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		// All keys are rebindable in Options > Controls > Key Binds > "Camera Tweaks".
		toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.cameratweaks.bobbing", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));
		upKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.cameratweaks.bobbing_up", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, category));
		downKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.cameratweaks.bobbing_down", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_BRACKET, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.consumeClick()) {
				CameraConfig.setEnabled(!CameraConfig.isEnabled());
				show(client);
			}
			while (upKey.consumeClick()) {
				CameraConfig.changeStrength(CameraConfig.STEP);
				show(client);
			}
			while (downKey.consumeClick()) {
				CameraConfig.changeStrength(-CameraConfig.STEP);
				show(client);
			}
		});
	}

	private static void show(Minecraft client) {
		if (client.player == null) {
			return;
		}
		String state = CameraConfig.isEnabled() ? "ON" : "OFF";
		client.gui.hud.setOverlayMessage(
				Component.literal("Camera Bobbing: " + state + " (" + String.format("%.1f", CameraConfig.strength()) + ")"),
				false);
	}
}
