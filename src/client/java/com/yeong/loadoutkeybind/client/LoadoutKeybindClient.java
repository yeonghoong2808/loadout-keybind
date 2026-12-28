package com.yeong.loadoutkeybind.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.yeong.loadoutkeybind.LoadoutKeybind;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class LoadoutKeybindClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(LoadoutKeybind.id("main"));
	private static final Map<Integer, Integer> LOADOUT_SCREEN_KEYS = Map.ofEntries(
			Map.entry(InputConstants.KEY_1, 14),
			Map.entry(InputConstants.KEY_2, 15),
			Map.entry(InputConstants.KEY_3, 16),
			Map.entry(InputConstants.KEY_4, 23),
			Map.entry(InputConstants.KEY_5, 24),
			Map.entry(InputConstants.KEY_6, 25),
			Map.entry(InputConstants.KEY_7, 32),
			Map.entry(InputConstants.KEY_8, 33),
			Map.entry(InputConstants.KEY_9, 34),
			Map.entry(InputConstants.KEY_0, 41),
			Map.entry(InputConstants.KEY_MINUS, 42),
			Map.entry(InputConstants.KEY_EQUALS, 43),
			Map.entry(InputConstants.KEY_Q, 17),
			Map.entry(InputConstants.KEY_E, 44)
	);
	private static final Set<Integer> HELD_LOADOUT_SCREEN_KEYS = new HashSet<>();

	private static KeyMapping openLoadoutKey;

	@Override
	public void onInitializeClient() {
		openLoadoutKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key." + LoadoutKeybind.MOD_ID + ".open_loadout",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_R,
				CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			pruneHeldLoadoutScreenKeys(client);

			while (openLoadoutKey.consumeClick()) {
				openLoadout(client);
			}
		});
	}

	public static boolean handleLoadoutsScreenKey(int keyCode) {
		Integer slot = LOADOUT_SCREEN_KEYS.get(keyCode);
		if (slot == null) {
			return false;
		}

		Minecraft minecraft = Minecraft.getInstance();
		if (!isLoadoutsScreen(minecraft)) {
			return false;
		}

		if (!HELD_LOADOUT_SCREEN_KEYS.add(keyCode)) {
			return true;
		}

		clickSlot(minecraft, slot);
		return true;
	}

	private static void openLoadout(Minecraft minecraft) {
		if (minecraft.gui.screen() != null || minecraft.player == null || minecraft.getConnection() == null) {
			return;
		}

		minecraft.getConnection().sendCommand("loadout");
	}

	private static boolean isLoadoutsScreen(Minecraft minecraft) {
		return minecraft.gui.screen() instanceof AbstractContainerScreen<?> screen
				&& screen.getTitle().getString().contains("Loadouts");
	}

	private static void pruneHeldLoadoutScreenKeys(Minecraft minecraft) {
		if (!isLoadoutsScreen(minecraft)) {
			HELD_LOADOUT_SCREEN_KEYS.clear();
			return;
		}

		HELD_LOADOUT_SCREEN_KEYS.removeIf(keyCode -> !InputConstants.isKeyDown(keyCode));
	}

	private static void clickSlot(Minecraft minecraft, int slot) {
		if (minecraft.player == null || minecraft.gameMode == null) {
			return;
		}

		minecraft.gameMode.handleContainerInput(
				minecraft.player.containerMenu.containerId,
				slot,
				0,
				ContainerInput.PICKUP,
				minecraft.player
		);
	}
}
