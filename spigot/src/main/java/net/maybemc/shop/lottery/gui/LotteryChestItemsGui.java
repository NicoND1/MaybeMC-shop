package net.maybemc.shop.lottery.gui;

import me.lucko.helper.item.ItemStackBuilder;
import me.lucko.helper.menu.Gui;
import me.lucko.helper.menu.paginated.PaginatedGui;
import me.lucko.helper.menu.scheme.MenuScheme;
import net.maybemc.shop.lottery.LotteryChest;
import net.maybemc.shop.lottery.item.LotteryItemInfo;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.spigot.config.GlobalDesignConfig;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author Nico_ND1
 */
public class LotteryChestItemsGui {
    public static Gui openGui(Player player, LanguagePack languagePack, LotteryChest chest) {
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(player.getUniqueId());
        GlobalDesignConfig designConfig = Meybee.getInstance().getProvider(GlobalDesignConfig.class);
        PaginatedGui gui = designConfig.createPaginatedGuiBuilder(user)
            .previousPageSlot(34).nextPageSlot(35)
            .scheme(new MenuScheme())
            .lines(4)
            .title(languagePack.translate(user, "lottery-chest-items-gui-title"))
            .itemSlots(IntStream.rangeClosed(9, 26).boxed().collect(Collectors.toList()))
            .build(player, Collections.emptyList());
        designConfig.drawGlass(gui, user, 0, 3);
        gui.setItem(4, ItemStackBuilder.of(chest.getIcon())
            .name(languagePack.translate(player.getUniqueId(), "lottery-chest-" + chest.getId()))
            .buildItem().build());
        gui.updateContent(chest.getItems().stream()
            .sorted(Comparator.comparingDouble(LotteryItemInfo::getProbability))
            .map(lotteryItem -> {
                String rarity = languagePack.translate(user, "rarity-" + lotteryItem.getRarity().name());
                return ItemStackBuilder.of(lotteryItem.buildIcon(user))
                    .lore(languagePack.translate(user, "lottery-chest-item-lore", lotteryItem.getProbability(), rarity).split("\n"))
                    .buildItem().build();
            }).collect(Collectors.toList()));
        return gui;
    }
}
