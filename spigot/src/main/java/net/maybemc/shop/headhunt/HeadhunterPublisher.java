package net.maybemc.shop.headhunt;

import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.database.Database;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.api.user.scope.publisher.DatabasePublisher;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public class HeadhunterPublisher extends DatabasePublisher<Headhunter> {
    public HeadhunterPublisher() {
        super("shop");
    }

    @Override
    public @NotNull CompletableFuture<Void> publish(UserScope<Headhunter> userScope, Headhunter value) {
        if (value.getNewComponentIds().isEmpty() && value.getNewCollectedComponents().isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        return super.publish(userScope, value);
    }

    @Override
    public void publish_(Connection connection, UserScope<Headhunter> userScope, Headhunter headhunter) throws SQLException {
        HeadhuntGlobalConfig globalConfig = Meybee.getInstance().getProvider(HeadhuntGlobalConfig.class);
        Headhunt activeHeadhunt = globalConfig.getActiveHeadhunt().orElseThrow(IllegalStateException::new);

        Map<String, List<Integer>> newComponentIds = new HashMap<>(headhunter.getNewComponentIds());
        List<String> newCollectedComponents = new ArrayList<>(headhunter.getNewCollectedComponents());
        headhunter.onPublish();

        try (PreparedStatement insert = connection.prepareStatement("INSERT INTO headhunters (player, headhunt, component, head_id) VALUES (?, ?, ?, ?);");
             PreparedStatement insertRewards = connection.prepareStatement("INSERT INTO headhunt_rewards (player, headhunt, component) VALUES (?, ?, ?);")) {
            for (Map.Entry<String, List<Integer>> entry : newComponentIds.entrySet()) {
                for (Integer id : entry.getValue()) {
                    insert.setString(1, userScope.getUser().getUniqueId().toString());
                    insert.setString(2, activeHeadhunt.getName());
                    insert.setString(3, entry.getKey());
                    insert.setInt(4, id);
                    insert.addBatch();
                }
            }

            for (String newCollectedComponent : newCollectedComponents) {
                insertRewards.setString(1, userScope.getUser().getUniqueId().toString());
                insertRewards.setString(2, activeHeadhunt.getName());
                insertRewards.setString(3, newCollectedComponent);
                insertRewards.addBatch();
            }

            insert.executeBatch();
            insertRewards.executeBatch();
        }
    }

    @Override
    public @NotNull CompletableFuture<Headhunter> load(@NotNull UserScope<Headhunter> userScope) {
        HeadhuntGlobalConfig globalConfig = Meybee.getInstance().getProvider(HeadhuntGlobalConfig.class);
        Optional<Headhunt> activeHeadhunt = globalConfig.getActiveHeadhunt();
        if (activeHeadhunt.isPresent()) {
            return super.load(userScope);
        } else {
            return CompletableFuture.completedFuture(new Headhunter(Collections.emptyMap(), Collections.emptyList()));
        }
    }

    @Override
    public Headhunter load_(Connection connection, UserScope<Headhunter> userScope) throws SQLException {
        HeadhuntGlobalConfig globalConfig = Meybee.getInstance().getProvider(HeadhuntGlobalConfig.class);
        Headhunt activeHeadhunt = globalConfig.getActiveHeadhunt().orElseThrow(IllegalStateException::new);

        Map<String, List<Integer>> ids = new HashMap<>();
        List<String> collectedComponents = new ArrayList<>();
        try (PreparedStatement select = connection.prepareStatement("SELECT component, head_id FROM headhunters WHERE player=? AND headhunt=?;");
             PreparedStatement selectRewards = connection.prepareStatement("SELECT component FROM headhunt_rewards WHERE player=? AND headhunt=?;")) {
            select.setString(1, userScope.getUser().getUniqueId().toString());
            select.setString(2, activeHeadhunt.getName());

            ResultSet resultSet = select.executeQuery();
            while (resultSet.next()) {
                String component = resultSet.getString("component");
                int id = resultSet.getInt("head_id");

                List<Integer> componentIds = ids.computeIfAbsent(component, k -> new ArrayList<>());
                componentIds.add(id);
            }

            selectRewards.setString(1, userScope.getUser().getUniqueId().toString());
            selectRewards.setString(2, activeHeadhunt.getName());

            resultSet = selectRewards.executeQuery();
            while (resultSet.next()) {
                collectedComponents.add(resultSet.getString("component"));
            }
        }
        return new Headhunter(ids, collectedComponents);
    }
}
