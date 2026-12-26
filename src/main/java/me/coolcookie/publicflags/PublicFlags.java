package me.coolcookie.publicflags;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import com.palmergames.bukkit.towny.TownyAPI;
import com.palmergames.bukkit.towny.event.actions.TownyActionEvent;
import com.palmergames.bukkit.towny.event.actions.TownyBuildEvent;
import com.palmergames.bukkit.towny.event.actions.TownyDestroyEvent;
import com.palmergames.bukkit.towny.event.actions.TownyItemuseEvent;
import com.palmergames.bukkit.towny.event.actions.TownySwitchEvent;
import com.palmergames.bukkit.towny.object.Resident;
import com.palmergames.bukkit.towny.object.Town;
import com.palmergames.bukkit.towny.object.TownBlock;
import com.palmergames.bukkit.towny.object.TownyPermission.ActionType;
import com.palmergames.bukkit.towny.object.TownyPermission.PermLevel;

public class PublicFlags extends JavaPlugin implements Listener {
	private static final Pattern COMMAND = Pattern.compile("^/(towny:)?(t|town) set perm (resident|friend|town|nation|ally|outsider)\\s*$", Pattern.CASE_INSENSITIVE);
	private static final String TOWNY_PERMISSION = "towny.command.town.set.perm";
	private static final String PERMISSION = "townypublicflags.use";

	@Override
	public void onEnable() {
		getServer().getPluginManager().registerEvents(this, this);
	}

	@EventHandler(ignoreCancelled = true)
	public void onCommand(PlayerCommandPreprocessEvent event) {
		Matcher match = COMMAND.matcher(event.getMessage());
		if (!match.matches())
			return;
		Player player = event.getPlayer();
		Town town = TownyAPI.getInstance().getTown(player);
		if (town == null || !canUse(player))
			return;
		event.setCancelled(true);
		PermLevel level = switch (match.group(3).toLowerCase(Locale.ROOT)) {
			case "resident", "friend" -> PermLevel.RESIDENT;
			case "town", "nation" -> PermLevel.NATION;
			case "ally" -> PermLevel.ALLY;
			default -> PermLevel.OUTSIDER;
		};
		new FlagMenu(player, town, level, FlagMenu.Page.MAIN, null).open(player);
	}

	@EventHandler
	public void onClick(InventoryClickEvent event) {
		if (!(event.getView().getTopInventory().getHolder() instanceof FlagMenu menu))
			return;
		event.setCancelled(true);
		if (!(event.getWhoClicked() instanceof Player player) || !event.isLeftClick()
				|| event.getClickedInventory() == null)
			return;

		Town town = TownyAPI.getInstance().getTown(player);
		if (town == null || !town.getUUID().equals(menu.townId()) || !canUse(player)) {
			getServer().getScheduler().runTask(this, () -> player.closeInventory());
			return;
		}

		boolean inMenu = event.getClickedInventory() == menu.getInventory();
		if (!inMenu) {
			ItemStack item = event.getCurrentItem();
			if (menu.page() == FlagMenu.Page.BLOCKS && item != null && menu.jumpTo(town, item.getType())) {
				Rules.cycleBlock(town, menu.level(), menu.action(), item.getType());
				refresh(player, menu, town);
			}
			return;
		}

		int slot = event.getSlot();
		switch (menu.page()) {
			case MAIN -> {
				if (slot == FlagMenu.SWITCHES_SLOT)
					show(player, town, menu.level(), FlagMenu.Page.SWITCHES, null);
				else if (slot == FlagMenu.ADVANCED_SLOT)
					show(player, town, menu.level(), FlagMenu.Page.ADVANCED, null);
				for (ActionType action : ActionType.values()) {
					if (slot != FlagMenu.ACTION_SLOTS[action.getIndex()])
						continue;
					boolean on = town.getPermissions().getPerm(menu.level(), action);
					if (action == ActionType.DESTROY && !on) {
						show(player, town, menu.level(), FlagMenu.Page.CONFIRM_TOWN, action);
						continue;
					}
					setTownFlag(player, menu.level(), action, !on);
					refresh(player, menu, town);
				}
			}
			case SWITCHES -> {
				if (slot == FlagMenu.BACK_SLOT)
					show(player, town, menu.level(), FlagMenu.Page.MAIN, null);
				for (Flag flag : Flag.values()) {
					if (slot != FlagMenu.FLAG_SLOTS[flag.ordinal()])
						continue;
					String key = Rules.key(menu.level(), flag);
					Rules.setState(town, key, Rules.next(Rules.getState(town, key)));
					refresh(player, menu, town);
				}
			}
			case ADVANCED -> {
				if (slot == FlagMenu.BACK_SLOT)
					show(player, town, menu.level(), FlagMenu.Page.MAIN, null);
				for (ActionType action : ActionType.values()) {
					if (slot == FlagMenu.ACTION_SLOTS[action.getIndex()])
						show(player, town, menu.level(), action == ActionType.DESTROY ? FlagMenu.Page.CONFIRM_BLOCKS : FlagMenu.Page.BLOCKS, action);
				}
			}
			case CONFIRM_TOWN -> {
				if (slot == FlagMenu.YES_SLOT)
					setTownFlag(player, menu.level(), ActionType.DESTROY, true);
				if (slot == FlagMenu.YES_SLOT || slot == FlagMenu.NO_SLOT)
					show(player, town, menu.level(), FlagMenu.Page.MAIN, null);
			}
			case CONFIRM_BLOCKS -> {
				if (slot == FlagMenu.YES_SLOT)
					show(player, town, menu.level(), FlagMenu.Page.BLOCKS, ActionType.DESTROY);
				else if (slot == FlagMenu.NO_SLOT)
					show(player, town, menu.level(), FlagMenu.Page.ADVANCED, null);
			}
			case BLOCKS -> {
				Material material = menu.materialAt(slot);
				if (material != null) {
					Rules.cycleBlock(town, menu.level(), menu.action(), material);
					refresh(player, menu, town);
				} else if (slot == FlagMenu.RETURN_SLOT) {
					show(player, town, menu.level(), FlagMenu.Page.ADVANCED, null);
				} else if (slot == FlagMenu.PREVIOUS_SLOT || slot == FlagMenu.NEXT_SLOT) {
					menu.turn(town, slot == FlagMenu.NEXT_SLOT ? 1 : -1);
					click(player);
				}
			}
		}
	}

	private static void setTownFlag(Player player, PermLevel level, ActionType action, boolean on) {
		player.performCommand("towny:town set perm " + level.name().toLowerCase(Locale.ROOT) + " " + action.getCommonName().toLowerCase(Locale.ROOT) + (on ? " on" : " off"));
	}

	private static boolean canUse(Player player) {
		return player.hasPermission(PERMISSION) && player.hasPermission(TOWNY_PERMISSION);
	}

	private void show(Player player, Town town, PermLevel level, FlagMenu.Page page, ActionType action) {
		click(player);
		getServer().getScheduler().runTask(this, () -> new FlagMenu(player, town, level, page, action).open(player));
	}

	private void click(Player player) {
		player.playSound(player.getLocation(), Sound.BLOCK_STONE_BUTTON_CLICK_ON, 1.0f, 1.0f);
	}

	private void refresh(Player player, FlagMenu menu, Town town) {
		menu.draw(town);
		click(player);
	}

	@EventHandler
	public void onDrag(InventoryDragEvent event) {
		if (event.getView().getTopInventory().getHolder() instanceof FlagMenu)
			event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onBuild(TownyBuildEvent event) {
		apply(event, ActionType.BUILD);
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onDestroy(TownyDestroyEvent event) {
		apply(event, ActionType.DESTROY);
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onSwitch(TownySwitchEvent event) {
		apply(event, ActionType.SWITCH);
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onItemUse(TownyItemuseEvent event) {
		apply(event, ActionType.ITEM_USE);
	}

	private void apply(TownyActionEvent event, ActionType action) {
		TownBlock townBlock = event.getTownBlock();
		if (townBlock == null || townBlock.hasResident() || townBlock.isChanged() || townBlock.hasPlotObjectGroup())
			return;
		Town town = townBlock.getTownOrNull();
		Player player = event.getPlayer();
		Resident resident = TownyAPI.getInstance().getResident(player);
		if (town == null || resident == null)
			return;
		PermLevel level = levelOf(resident, town);
		if (level == PermLevel.RESIDENT && player.hasPermission(TOWNY_PERMISSION))
			return;

		Material material = event.getMaterial();
		String state = Rules.blocks(town, level, action).get(material);
		if (state == null && action == ActionType.SWITCH)
			state = Rules.getState(town, Rules.key(level, Flag.of(material)));

		if ("allow".equals(state) && !resident.isJailed() && !town.hasOutlaw(resident))
			event.setCancelled(false);
		else if ("deny".equals(state)) {
			event.setCancelled(true);
			event.setCancelMessage("You cannot do that with " + material.name().toLowerCase(Locale.ROOT) + " in this town.");
		}
	}

	private static PermLevel levelOf(Resident resident, Town town) {
		Town own = resident.getTownOrNull();
		if (town.equals(own) || town.hasTrustedResident(resident))
			return PermLevel.RESIDENT;
		if (own == null || !own.hasNation() || !town.hasNation())
			return PermLevel.OUTSIDER;
		if (own.getNationOrNull().equals(town.getNationOrNull()))
			return PermLevel.NATION;
		return town.getNationOrNull().hasAlly(own.getNationOrNull()) ? PermLevel.ALLY : PermLevel.OUTSIDER;
	}
}
