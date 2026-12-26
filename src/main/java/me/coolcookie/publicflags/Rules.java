package me.coolcookie.publicflags;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;

import org.bukkit.Material;

import com.palmergames.bukkit.towny.object.Town;
import com.palmergames.bukkit.towny.object.TownyPermission.ActionType;
import com.palmergames.bukkit.towny.object.TownyPermission.PermLevel;
import com.palmergames.bukkit.towny.object.metadata.StringDataField;

final class Rules {
	private Rules() {}

	static String getState(Town town, String key) {
		StringDataField field = town.getMetadata(key, StringDataField.class);
		return field == null ? "default" : field.getValue();
	}

	static void setState(Town town, String key, String value) {
		town.removeMetaData(key, true);
		if (!value.equals("default") && !value.isEmpty())
			town.addMetaData(new StringDataField(key, value), true);
	}

	static Map<Material, String> blocks(Town town, PermLevel level, ActionType action) {
		Map<Material, String> rules = new EnumMap<>(Material.class);
		for (String entry : getState(town, key(level, action)).split(",")) {
			String[] parts = entry.split(":");
			if (parts.length != 2)
				continue;
			Material material = Material.getMaterial(parts[0]);
			if (material != null)
				rules.put(material, parts[1]);
		}
		return rules;
	}

	static void cycleBlock(Town town, PermLevel level, ActionType action, Material material) {
		Map<Material, String> rules = blocks(town, level, action);
		String next = next(rules.getOrDefault(material, "default"));
		if (next.equals("default"))
			rules.remove(material);
		else
			rules.put(material, next);

		StringJoiner joined = new StringJoiner(",");
		rules.forEach((block, state) -> joined.add(block.name() + ":" + state));
		setState(town, key(level, action), joined.toString());
	}

	static String next(String state) {
		return switch (state) {
			case "default" -> "allow";
			case "allow" -> "deny";
			default -> "default";
		};
	}

	static String key(PermLevel level, Flag flag) {
		return ("publicflags_" + level.name() + "_" + flag.name()).toLowerCase(Locale.ROOT);
	}

	private static String key(PermLevel level, ActionType action) {
		return ("publicflags_" + level.name() + "_blocks_" + action.name()).toLowerCase(Locale.ROOT);
	}
}
