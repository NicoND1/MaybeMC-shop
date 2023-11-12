package net.maybemc.shop.lottery.config;

import net.maybemc.shop.lottery.LotteryChest;
import net.maybemc.shop.lottery.RandomItems;
import net.maybemc.shop.lottery.item.LotteryItemInfo;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.api.user.scope.currency.Wallet;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/**
 * @author Nico_ND1
 */
public class LotteryCommand implements CommandExecutor {
    private final LotteryConfig config;
    private final LanguagePack languagePack;

    public LotteryCommand(LotteryConfig config, LanguagePack languagePack) {
        this.config = config;
        this.languagePack = languagePack;
    }

    /*
    chest add <Name> <ChestId> <Amount>
    chest remove <Name> <ChestId> <Amount>
    chest list <Name>

    simulate <ChestId> <Amount>
     */

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        Player player = (Player) sender;
        UserRepository userRepository = Meybee.getInstance().getProvider(UserRepository.class);
        User user = userRepository.getUser(player.getUniqueId());

        if (args.length > 0) {
            if (args[0].equalsIgnoreCase("chest")) {
                Futures.addCallback(userRepository.findUsers(args[2]), new FutureCallback<>() {
                    @Override
                    public void onSuccess(List<User> users) {
                        if (users.isEmpty()) {
                            player.sendMessage(languagePack.translate(user, "lottery-command-user-not-found"));
                        } else {
                            if (args.length == 5) {
                                executeAddOrRemove(player, user, users.get(0), args);
                            } else if (args.length == 3 && args[1].equalsIgnoreCase("list")) {
                                executeList(player, user, users.get(0));
                            } else {
                                player.sendMessage(languagePack.translate(user, "lottery-command-usage"));
                            }
                        }
                    }

                    @Override
                    public void onFailure(@NotNull Throwable throwable) {
                        FutureCallback.super.onFailure(throwable);
                        player.sendMessage(languagePack.translate(user, "error"));
                    }
                });
            } else if (args.length == 3 && args[0].equalsIgnoreCase("simulate")) {
                int amount = Integer.parseInt(args[2]);
                for (LotteryChest chest : config.getChests()) {
                    if (chest.getId().equalsIgnoreCase(args[1])) {
                        Map<LotteryItemInfo, Integer> resultMap = new HashMap<>();
                        sender.sendMessage("Simulating");
                        for (int i = 0; i < amount; i++) {
                            Pair<List<LotteryItemInfo>, Integer> items = RandomItems.pollBasicItems(chest);
                            LotteryItemInfo item = items.getKey().get(items.getValue());
                            resultMap.put(item, resultMap.getOrDefault(item, 0) + 1);
                        }

                        resultMap.entrySet().stream()
                            .sorted(Comparator.comparingInt((ToIntFunction<Map.Entry<LotteryItemInfo, Integer>>) Map.Entry::getValue).reversed())
                            .collect(Collectors.toList())
                            .forEach(entry -> {
                                sender.sendMessage(entry.getKey().translateName(player.getUniqueId()) + "§7: §e" + entry.getValue());
                            });
                        return true;
                    }
                }

                player.sendMessage(languagePack.translate(user, "lottery-command-chest-not-found", listChests()));
            } else {
                player.sendMessage(languagePack.translate(user, "lottery-command-usage"));
            }
        } else {
            player.sendMessage(languagePack.translate(user, "lottery-command-usage"));
        }
        return false;
    }

    private void executeList(Player player, User user, User target) {
        Futures.addCallback(target.getUserScope(User.WALLET_KEY).loadValue(), new FutureCallback<Wallet>() {
            @Override
            public void onSuccess(Wallet userWallet) {
                Map<LotteryChest, Integer> amounts = new HashMap<>();
                for (LotteryChest chest : config.getChests()) {
                    amounts.put(chest, userWallet.getCurrency(chest.getCurrencyKey()).getValue());
                }

                player.sendMessage(languagePack.translate(user, "lottery-command-list-header"));
                for (Map.Entry<LotteryChest, Integer> entry : amounts.entrySet()) {
                    player.sendMessage(languagePack.translate(user, "lottery-command-list-entry",
                        languagePack.translate(user, "lottery-chest-" + entry.getKey().getId()),
                        entry.getValue()
                    ));
                }
            }

            @Override
            public void onFailure(@NotNull Throwable throwable) {
                FutureCallback.super.onFailure(throwable);
                player.sendMessage(languagePack.translate(user, "error"));
            }
        }, 10L, TimeUnit.SECONDS);
    }

    private void executeAddOrRemove(Player player, User user, User target, String[] args) {
        for (LotteryChest chest : config.getChests()) {
            if (chest.getId().equalsIgnoreCase(args[3])) {
                int amount = Integer.parseInt(args[4]);
                if (args[1].equalsIgnoreCase("remove")) {
                    amount *= -1;
                }

                target.getUserScope(User.WALLET_KEY).publish(PublisherType.DATABASE, Wallet.createUpdate(chest.getCurrencyKey(), amount));
                player.sendMessage(languagePack.translate(user, "lottery-command-success-" + (amount > 0 ? "add" : "remove")));
                return;
            }
        }

        player.sendMessage(languagePack.translate(user, "lottery-command-chest-not-found", listChests()));
    }

    private String listChests() {
        return config.getChests().stream()
            .map(LotteryChest::getId)
            .collect(Collectors.joining(", "));
    }
}
