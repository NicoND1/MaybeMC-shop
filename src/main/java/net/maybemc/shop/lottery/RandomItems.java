package net.maybemc.shop.lottery;

import net.maybemc.shop.lottery.item.LotteryItem;
import net.maybemc.shop.lottery.item.LotteryItemInfo;
import net.maybemc.shop.lottery.item.list.LotteryItemList;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * @author Nico_ND1
 */
public class RandomItems {
    public static final int ITEMS_TO_POLL = 20;

    public static Pair<List<LotteryItem>, Integer> pollItems(LotteryChest chest) {
        Pair<List<LotteryItemInfo>, Integer> lotteryItemInfos = pollBasicItems(chest);
        List<LotteryItem> lotteryItems = lotteryItemInfos.getKey().stream()
            .map(sample -> {
                if (sample instanceof LotteryItem lotteryItem) {
                    return lotteryItem;
                } else if (sample instanceof LotteryItemList lotteryItemList) {
                    return lotteryItemList.getRandomItem();
                } else {
                    throw new IllegalArgumentException("lottery item info type of " + sample.getClass().getName() + " is unknown");
                }
            }).collect(Collectors.toList());

        return Pair.of(lotteryItems, lotteryItemInfos.getValue());
    }

    public static Pair<List<LotteryItemInfo>, Integer> pollBasicItems(LotteryChest chest) {
        RandomItems randomItems = new RandomItems(chest.getItems());
        List<LotteryItemInfo> results = new ArrayList<>(ITEMS_TO_POLL);
        while (results.size() < ITEMS_TO_POLL) {
            LotteryItemInfo polledItem;
            do {
                polledItem = randomItems.pollItem();
            } while (ITEMS_TO_POLL < chest.getItems().size() && results.contains(polledItem));

            results.add(polledItem);
        }

        int winIndex = RandomUtils.nextInt(0, ITEMS_TO_POLL);
        results.add(winIndex, randomItems.pollItem());

        return Pair.of(results, winIndex);
    }

    private final List<Pair<LotteryItemInfo, Double>> items;
    private final Random random;
    private double accumulatedWeight;

    public RandomItems(List<LotteryItemInfo> items) {
        this.items = new ArrayList<>();
        for (LotteryItemInfo item : items) {
            accumulatedWeight += item.getProbability();
            this.items.add(Pair.of(item, accumulatedWeight));
        }

        this.random = new SecureRandom();
    }

    private LotteryItemInfo pollItem() {
        double randomValue = random.nextDouble() * accumulatedWeight;
        for (Pair<LotteryItemInfo, Double> item : items) {
            if (item.getValue() >= randomValue) {
                return item.getKey();
            }
        }
        throw new IllegalStateException();
    }
}
