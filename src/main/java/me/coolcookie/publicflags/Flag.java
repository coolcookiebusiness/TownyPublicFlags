package me.coolcookie.publicflags;

import org.bukkit.Material;

public enum Flag {
	CONTAINERS("Containers", Material.CHEST),
	SHULKERS("Shulker Boxes", Material.SHULKER_BOX),
	HOPPERS("Hoppers", Material.HOPPER),
	FURNACES("Furnaces", Material.FURNACE),
	DISPENSERS("Dispensers and Droppers", Material.DISPENSER),
	BREWING("Brewing Stands", Material.BREWING_STAND),
	CRAFTERS("Crafters", Material.CRAFTER),
	DOORS("Doors", Material.OAK_DOOR),
	TRAPDOORS("Trapdoors", Material.OAK_TRAPDOOR),
	GATES("Fence Gates", Material.OAK_FENCE_GATE),
	BUTTONS("Buttons", Material.STONE_BUTTON),
	LEVERS("Levers", Material.LEVER),
	PLATES("Pressure Plates", Material.STONE_PRESSURE_PLATE),
	SHELVES("Shelves", Material.OAK_SHELF),
	POTS("Decorated Pots", Material.DECORATED_POT),
	JUKEBOXES("Jukeboxes", Material.JUKEBOX),
	VEHICLES("Boats and Minecarts", Material.MINECART),
	OTHER("Other Switches", Material.BELL);

	private final String title;
	private final Material icon;

	Flag(String title, Material icon) {
		this.title = title;
		this.icon = icon;
	}

	public String title() {
		return title;
	}

	public Material icon() {
		return icon;
	}

	public static Flag of(Material material) {
		String name = material.name();
		if (name.endsWith("CHEST") && material != Material.ENDER_CHEST)
			return CONTAINERS;
		if (name.equals("BARREL") || name.equals("CHEST_MINECART") || name.endsWith("_CHEST_BOAT") || name.endsWith("_CHEST_RAFT"))
			return CONTAINERS;
		if (name.endsWith("SHULKER_BOX"))
			return SHULKERS;
		if (name.startsWith("HOPPER"))
			return HOPPERS;
		if (name.equals("FURNACE") || name.equals("BLAST_FURNACE") || name.equals("SMOKER"))
			return FURNACES;
		if (name.equals("DISPENSER") || name.equals("DROPPER"))
			return DISPENSERS;
		if (name.equals("BREWING_STAND"))
			return BREWING;
		if (name.equals("CRAFTER"))
			return CRAFTERS;
		if (name.endsWith("_TRAPDOOR"))
			return TRAPDOORS;
		if (name.endsWith("_DOOR"))
			return DOORS;
		if (name.endsWith("_FENCE_GATE"))
			return GATES;
		if (name.endsWith("_BUTTON"))
			return BUTTONS;
		if (name.equals("LEVER"))
			return LEVERS;
		if (name.endsWith("_PRESSURE_PLATE"))
			return PLATES;
		if (name.endsWith("_SHELF") || name.equals("CHISELED_BOOKSHELF"))
			return SHELVES;
		if (name.equals("DECORATED_POT"))
			return POTS;
		if (name.equals("JUKEBOX"))
			return JUKEBOXES;
		if (name.endsWith("MINECART") || name.endsWith("_BOAT") || name.endsWith("_RAFT"))
			return VEHICLES;
		return OTHER;
	}
}
