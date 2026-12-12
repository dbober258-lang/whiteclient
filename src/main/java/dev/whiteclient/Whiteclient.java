package dev.whiteclient;

import dev.whiteclient.module.Module;
import dev.whiteclient.module.impl.CoordinatesModule;
import dev.whiteclient.setting.BoolSetting;
import dev.whiteclient.setting.NumberSetting;
import dev.whiteclient.setting.Setting;
import dev.whiteclient.ui.ClickGuiScreen;
import dev.whiteclient.util.CoordMath;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class Whiteclient implements ModInitializer {
	public static final String MOD_ID = "whiteclient";

	public static final ClientCore CORE = new ClientCore();

	private static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("whiteclient.json");

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private boolean rightShiftPressed = false;
	private boolean fullbrightApplied = false;

	@Override
	public void onInitialize() {
		CoordinatesModule coordinates = (CoordinatesModule) CORE.getModules().getByName("Coordinates");
		if (coordinates != null) {
			coordinates.setEnabled(true);
		}

		// Client-only features (HUD, keybinds, ClickGUI) must not load on a dedicated server.
		if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) {
			return;
		}

		Module armorHud = CORE.getModules().getByName("ArmorHUD");
		Module fullbright = CORE.getModules().getByName("Fullbright");
		Module triggerBot = CORE.getModules().getByName("TriggerBot");
		Module autoSprint = CORE.getModules().getByName("AutoSprint");

		HudRenderCallback.EVENT.register((guiGraphics, deltaTracker) -> {
			Minecraft minecraft = Minecraft.getInstance();
			LocalPlayer player = minecraft.player;
			if (player == null) {
				return;
			}

			if (coordinates != null && coordinates.isEnabled()) {
				renderCoordinates(guiGraphics, minecraft, player, coordinates);
			}
			if (armorHud != null && armorHud.isEnabled()) {
				renderArmor(guiGraphics, minecraft, player, armorHud);
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			boolean down = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;

			if (down && !rightShiftPressed) {
				if (client.screen == null) {
					client.setScreen(new ClickGuiScreen(CORE, CONFIG_FILE));
				} else if (client.screen instanceof ClickGuiScreen) {
					client.setScreen(null);
				}
			}

			rightShiftPressed = down;

			boolean fullbrightEnabled = fullbright != null && fullbright.isEnabled();
			if (fullbrightEnabled && client.player != null) {
				client.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
				fullbrightApplied = true;
			} else if (fullbrightApplied && client.player != null) {
				client.player.removeEffect(MobEffects.NIGHT_VISION);
				fullbrightApplied = false;
			}

			if (triggerBot != null) {
				handleTriggerBot(client, triggerBot);
			}

			if (autoSprint != null) {
				handleAutoSprint(client, autoSprint);
			}
		});

		LOGGER.info("Hello Fabric world!");
	}

	private static void renderCoordinates(GuiGraphics guiGraphics, Minecraft minecraft, LocalPlayer player, CoordinatesModule coordinates) {
		double x = player.getX();
		double y = player.getY();
		double z = player.getZ();

		String xyz = "XYZ: "
			+ CoordMath.format(x) + ", "
			+ CoordMath.format(y) + ", "
			+ CoordMath.format(z);
		guiGraphics.drawString(minecraft.font, xyz, 6, 6, 0xFFFFFFFF);

		BoolSetting nether = findBool(coordinates, "Nether");
		if (nether == null || !nether.getValue()) {
			return;
		}

		boolean inNether = player.level().dimension() == Level.NETHER;
		double[] converted = inNether
			? CoordMath.netherToOverworld(x, z)
			: CoordMath.overworldToNether(x, z);
		String convertedLine = (inNether ? "Overworld: " : "Nether: ")
			+ CoordMath.format(converted[0]) + ", "
			+ CoordMath.format(converted[1]);
		guiGraphics.drawString(minecraft.font, convertedLine, 6, 16, 0xFFFFFFFF);
	}

	private static BoolSetting findBool(Module module, String name) {
		for (Setting setting : module.getSettings()) {
			if (setting instanceof BoolSetting bool && setting.getName().equals(name)) {
				return bool;
			}
		}
		return null;
	}

	private static NumberSetting findNumber(Module module, String name) {
		for (Setting setting : module.getSettings()) {
			if (setting instanceof NumberSetting number && setting.getName().equals(name)) {
				return number;
			}
		}
		return null;
	}

	private static void handleTriggerBot(Minecraft minecraft, Module triggerBot) {
		if (!triggerBot.isEnabled() || minecraft.screen != null || minecraft.player == null || minecraft.gameMode == null) {
			return;
		}

		if (!(minecraft.crosshairPickEntity instanceof LivingEntity target) || !target.isAlive() || target == minecraft.player) {
			return;
		}

		BoolSetting playersOnly = findBool(triggerBot, "PlayersOnly");
		if (playersOnly != null && playersOnly.getValue() && !(target instanceof Player)) {
			return;
		}

		BoolSetting ignoreFriends = findBool(triggerBot, "IgnoreFriends");
		if (target instanceof Player playerTarget
			&& ignoreFriends != null && ignoreFriends.getValue()
			&& CORE.getFriends().isFriend(playerTarget.getGameProfile().name())) {
			return;
		}

		NumberSetting minCooldown = findNumber(triggerBot, "MinCooldown");
		double required = minCooldown != null ? minCooldown.getValue() : 0.0;
		if (minecraft.player.getAttackStrengthScale(0.0f) < required) {
			return;
		}

		minecraft.gameMode.attack(minecraft.player, target);
		minecraft.player.swing(InteractionHand.MAIN_HAND);
	}

	private static void handleAutoSprint(Minecraft minecraft, Module autoSprint) {
		if (!autoSprint.isEnabled() || minecraft.screen != null || minecraft.player == null) {
			return;
		}

		LocalPlayer player = minecraft.player;
		if (minecraft.options.keyUp.isDown()
			&& !player.isShiftKeyDown()
			&& !player.horizontalCollision
			&& !player.isUsingItem()) {
			player.setSprinting(true);
		}
	}

	private static void renderArmor(GuiGraphics guiGraphics, Minecraft minecraft, LocalPlayer player, Module armorHud) {
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		BoolSetting durability = findBool(armorHud, "Durability");

		int step = 18;
		int startX = guiGraphics.guiWidth() / 2 + 91 - slots.length * step;
		int y = guiGraphics.guiHeight() - 58;

		for (int i = 0; i < slots.length; i++) {
			ItemStack stack = player.getItemBySlot(slots[i]);
			if (stack.isEmpty()) {
				continue;
			}

			int x = startX + i * step;
			guiGraphics.renderItem(stack, x, y);
			guiGraphics.renderItemDecorations(minecraft.font, stack, x, y);

			if (durability != null && durability.getValue() && stack.isDamageableItem()) {
				int maxDamage = stack.getMaxDamage();
				if (maxDamage > 0) {
					int percent = (maxDamage - stack.getDamageValue()) * 100 / maxDamage;
					guiGraphics.drawString(minecraft.font, percent + "%", x, y - 8, 0xFFFFFFFF);
				}
			}
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
