package com.migz.optimizer;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MigzOptimizer implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("Migz Optimizer");

	@Override
	public void onInitializeClient() {
		ClientLifecycleEvents.CLIENT_STARTED.register(MigzOptimizer::applyOnce);
	}

	private static void applyOnce(Minecraft client) {
		Path marker = FabricLoader.getInstance().getConfigDir().resolve("migz_optimizer.applied");
		if (Files.exists(marker)) {
			return;
		}

		Object o = client.options;

		set(o, "graphicsMode", "FAST");
		set(o, "renderDistance", 8);
		set(o, "simulationDistance", 6);
		set(o, "particles", "DECREASED");
		set(o, "cloudStatus", "OFF");
		set(o, "entityShadows", false);
		set(o, "ambientOcclusion", false);
		set(o, "biomeBlendRadius", 0);
		set(o, "entityDistanceScaling", 0.75D);
		set(o, "enableVsync", false);
		set(o, "framerateLimit", 260);

		set(o, "bobView", false);
		set(o, "damageTiltStrength", 0.0D);

		try {
			o.getClass().getMethod("save").invoke(o);
			Files.writeString(marker, "Delete this file to re-apply Migz Optimizer settings on next launch.\n");
			LOGGER.info("Migz Optimizer settings applied.");
		} catch (Exception e) {
			LOGGER.warn("Migz Optimizer could not save options: {}", e.toString());
		}
	}

	private static void set(Object options, String name, Object value) {
		try {
			Object option = options.getClass().getMethod(name).invoke(options);
			Object current = option.getClass().getMethod("get").invoke(option);

			Object v = value;
			if (current instanceof Enum<?> e && value instanceof String s) {
				v = null;
				for (Object c : e.getDeclaringClass().getEnumConstants()) {
					if (((Enum<?>) c).name().equals(s)) {
						v = c;
						break;
					}
				}
				if (v == null) {
					throw new IllegalArgumentException("no enum constant " + s);
				}
			}

			for (Method m : option.getClass().getMethods()) {
				if (m.getName().equals("set") && m.getParameterCount() == 1) {
					m.invoke(option, v);
					return;
				}
			}
			throw new NoSuchMethodException("set");
		} catch (Throwable t) {
			LOGGER.warn("Migz Optimizer skipped option '{}': {}", name, t.toString());
		}
	}
}
