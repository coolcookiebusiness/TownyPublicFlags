package me.coolcookie.publicflags;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import com.palmergames.bukkit.towny.TownySettings;
import com.palmergames.bukkit.towny.object.Town;
import com.palmergames.bukkit.towny.object.TownyPermission.ActionType;
import com.palmergames.bukkit.towny.object.TownyPermission.PermLevel;
import com.palmergames.bukkit.towny.object.Translatable;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

public class FlagMenu implements InventoryHolder {
	enum Page { MAIN, SWITCHES, ADVANCED, BLOCKS, CONFIRM_TOWN, CONFIRM_BLOCKS }

	static final int[] ACTION_SLOTS = {21, 23, 30, 32};
	static final int[] FLAG_SLOTS = {
			10, 11, 12, 13, 14, 15, 16,
			19, 20, 21, 22, 23, 24, 25,
			29, 30, 32, 33};
	static final int YES_SLOT = 21;
	static final int NO_SLOT = 23;
	static final int WARNING_SLOT = 4;
	static final int PAGE_SIZE = 45;
	static final int PREVIOUS_SLOT = 45;
	static final int SWITCHES_SLOT = 48;
	static final int RETURN_SLOT = 49;
	static final int BACK_SLOT = 50;
	static final int ADVANCED_SLOT = 50;
	static final int NEXT_SLOT = 53;

	private final UUID townId;
	private final PermLevel level;
	private final Page page;
	private final ActionType action;
	private final List<Material> materials = new ArrayList<>();
	private final Inventory inventory;
	private int number;

	public FlagMenu(Player player, Town town, PermLevel level, Page page, ActionType action) {
		this.townId = town.getUUID();
		this.level = level;
		this.page = page;
		this.action = action;
		this.inventory = Bukkit.createInventory(this, 54, Translatable.of("permission_gui_header").component(player.locale())
				.append(Component.text(" - " + level.name().charAt(0) + level.name().substring(1).toLowerCase(Locale.ROOT))));
		if (page == Page.BLOCKS)
			loadMaterials(town);
		draw(town);
	}

	private void loadMaterials(Town town) {
		Collection<Material> source = switch (action) {
			case SWITCH -> TownySettings.getSwitchMaterials();
			case ITEM_USE -> TownySettings.getItemUseMaterials();
			default -> Arrays.asList(Material.values());
		};
		boolean building = action == ActionType.BUILD || action == ActionType.DESTROY;
		Map<Material, String> rules = Rules.blocks(town, level, action);
		source.stream()
				.filter(material -> !material.name().startsWith("LEGACY_") && !material.isAir() && (!building || material.isBlock()))
				.sorted(Comparator.<Material, Boolean>comparing(material -> !rules.containsKey(material))
						.thenComparing(Material::name))
				.forEach(materials::add);
	}

	public void draw(Town town) {
		inventory.clear();
		switch (page) {
			case MAIN -> {
				for (ActionType type : ActionType.values()) {
					boolean on = town.getPermissions().getPerm(level, type);
					inventory.setItem(ACTION_SLOTS[type.getIndex()], state(type.getCommonName(), on ? "allow" : "deny"));
				}
				inventory.setItem(SWITCHES_SLOT, item(Material.LEVER, gold("Switch Blocks"), null));
				inventory.setItem(ADVANCED_SLOT, item(Material.NAME_TAG, gold("Advanced"), "Change single blocks"));
			}
			case SWITCHES -> {
				for (Flag flag : Flag.values())
					inventory.setItem(FLAG_SLOTS[flag.ordinal()], state(flag.title(), Rules.getState(town, Rules.key(level, flag))));
				inventory.setItem(BACK_SLOT, back());
			}
			case ADVANCED -> {
				for (ActionType type : ActionType.values())
					inventory.setItem(ACTION_SLOTS[type.getIndex()], item(Material.GRAY_WOOL, gold(type.getCommonName()),
							Rules.blocks(town, level, type).size() + " changed"));
				inventory.setItem(BACK_SLOT, back());
			}
			case BLOCKS -> drawBlocks(town);
			case CONFIRM_TOWN, CONFIRM_BLOCKS -> {
				inventory.setItem(WARNING_SLOT, item(Material.TNT, Component.text("Are you sure?", NamedTextColor.DARK_RED, TextDecoration.BOLD),
						"If you allow destroy, " + who() + " may be able to:\n"
								+ "- Break your builds\n"
								+ "- Break chests and take the items\n"
								+ "- Break farms, doors and redstone\n"
								+ "Towny may not be able to undo this"));
				inventory.setItem(YES_SLOT, item(Material.LIME_WOOL, Component.text("Yes", NamedTextColor.GREEN, TextDecoration.BOLD), null));
				inventory.setItem(NO_SLOT, item(Material.RED_WOOL, Component.text("No", NamedTextColor.DARK_RED, TextDecoration.BOLD), null));
			}
		}
	}

	private void drawBlocks(Town town) {
		Map<Material, String> rules = Rules.blocks(town, level, action);
		for (int slot = 0; slot < PAGE_SIZE && number * PAGE_SIZE + slot < materials.size(); slot++) {
			Material material = materials.get(number * PAGE_SIZE + slot);
			String state = rules.getOrDefault(material, "default");
			inventory.setItem(slot, item(material.isItem() ? material : Material.PAPER,
					Component.text(material.name(), color(state)), action.getCommonName() + ": " + label(state)));
		}
		inventory.setItem(PREVIOUS_SLOT, item(Material.ARROW, gold("Back"), null));
		inventory.setItem(RETURN_SLOT, back());
		inventory.setItem(NEXT_SLOT, item(Material.ARROW, gold("Next"), null));
	}

	private String who() {
		return switch (level) {
			case RESIDENT -> "residents";
			case NATION -> "nation members";
			case ALLY -> "allies";
			case OUTSIDER -> "outsiders";
		};
	}

	public PermLevel level() {
		return level;
	}

	public void turn(Town town, int step) {
		int last = Math.max(0, (materials.size() - 1) / PAGE_SIZE);
		number = Math.max(0, Math.min(last, number + step));
		draw(town);
	}

	public boolean jumpTo(Town town, Material material) {
		int index = materials.indexOf(material);
		if (index < 0)
			return false;
		number = index / PAGE_SIZE;
		draw(town);
		return true;
	}

	public Material materialAt(int slot) {
		int index = number * PAGE_SIZE + slot;
		return slot >= 0 && slot < PAGE_SIZE && index < materials.size() ? materials.get(index) : null;
	}

	private static ItemStack state(String name, String state) {
		Material wool = state.equals("allow") ? Material.LIME_WOOL : state.equals("deny") ? Material.RED_WOOL : Material.GRAY_WOOL;
		return item(wool, Component.text(name, color(state)), label(state));
	}

	private static NamedTextColor color(String state) {
		return state.equals("allow") ? NamedTextColor.DARK_GREEN : state.equals("deny") ? NamedTextColor.DARK_RED : NamedTextColor.DARK_GRAY;
	}

	private static String label(String state) {
		return state.equals("allow") ? "Allowed" : state.equals("deny") ? "Denied" : "Default";
	}

	private static Component gold(String text) {
		return Component.text(text, NamedTextColor.GOLD);
	}

	private static ItemStack back() {
		return item(Material.RED_WOOL, Component.text("Back", NamedTextColor.DARK_RED, TextDecoration.BOLD), null);
	}

	private static ItemStack item(Material material, Component name, String lore) {
		ItemStack item = new ItemStack(material);
		item.editMeta(meta -> {
			meta.displayName(name.decoration(TextDecoration.ITALIC, false));
			if (lore != null)
				meta.lore(lore.lines()
						.map(line -> Component.text(line, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
						.toList());
		});
		return item;
	}

	public void open(Player player) {
		player.openInventory(inventory);
	}

	public UUID townId() {
		return townId;
	}

	public Page page() {
		return page;
	}

	public ActionType action() {
		return action;
	}

	@Override
	public Inventory getInventory() {
		return inventory;
	}
}
