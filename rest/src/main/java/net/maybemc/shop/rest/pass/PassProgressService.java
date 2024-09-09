package net.maybemc.shop.rest.pass;

import net.maybemc.meybee.api.database.Database;
import net.maybemc.shop.common.pass.PassProgress;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * @author Nico_ND1
 */
@Service
public final class PassProgressService {
    private final Database database;

    @Autowired
    public PassProgressService(Database database) {
        this.database = database;
    }

    public @NotNull PassProgress getPassProgress(int passId, @NotNull UUID player) {
        try (Connection connection = database.getConnection();
             PreparedStatement select = connection.prepareStatement("SELECT id, experience, start FROM pass_progress WHERE pass_id = ? AND player = ?");
             PreparedStatement selectCollections = connection.prepareStatement("SELECT reward_id FROM pass_progress_reward_collection WHERE progress_id = ?");
             PreparedStatement insert = connection.prepareStatement("INSERT INTO pass_progress (pass_id, player) VALUES (?, ?)")) {
            select.setInt(1, passId);
            select.setString(2, player.toString());

            ResultSet resultSet = select.executeQuery();
            if (resultSet.next()) {
                int id = resultSet.getInt("id");

                selectCollections.setInt(1, id);

                ResultSet collectionResultSet = selectCollections.executeQuery();
                Set<Integer> collectedRewards = new HashSet<>();
                while (collectionResultSet.next()) {
                    collectedRewards.add(collectionResultSet.getInt("reward_id"));
                }

                double experience = resultSet.getDouble("experience");
                long startTime = resultSet.getTimestamp("start").getTime();
                return new PassProgress(player, passId, experience, new Date(startTime), collectedRewards, 0.0D);
            } else {
                insert.setInt(1, passId);
                insert.setString(2, player.toString());
                insert.executeUpdate();

                return new PassProgress(player, passId, 0.0D, new Date(), new HashSet<>(), 0.0D);
            }
        } catch (SQLException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "error getting pass progress for pass " + passId + " for player " + player, e);
        }
    }

    public void addPassProgress(int passId, @NotNull UUID player, double experienceToAdd) {
        try (Connection connection = database.getConnection();
             PreparedStatement update = connection.prepareStatement("UPDATE pass_progress SET experience = experience + ? WHERE pass_id = ? AND player = ?;")) {
            update.setDouble(1, experienceToAdd);
            update.setInt(2, passId);
            update.setString(3, player.toString());

            update.executeUpdate();
        } catch (SQLException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "error adding pass progress for pass " + passId + " for player" + player, e);
        }
    }

    public void collectPassReward(int passId, @NotNull UUID player, int rewardId) {
        try (Connection connection = database.getConnection();
             PreparedStatement selectProgressId = connection.prepareStatement("SELECT id FROM pass_progress WHERE pass_id = ? AND player = ?");
             PreparedStatement insert = connection.prepareStatement("INSERT INTO pass_progress_reward_collection (progress_id, reward_id) VALUES (?, ?);")) {
            selectProgressId.setInt(1, passId);
            selectProgressId.setString(2, player.toString());

            ResultSet resultSet = selectProgressId.executeQuery();
            if (!resultSet.next()) {
                throw new IllegalArgumentException("No progress found for player " + player + " in pass " + passId);
            }

            int progressId = resultSet.getInt("id");

            insert.setInt(1, progressId);
            insert.setInt(2, rewardId);

            int i = insert.executeUpdate();
            if (i != 1) { // no insert happened, possibly because of duplicate entry
                throw new ResponseStatusException(HttpStatus.CONFLICT);
            }
        } catch (SQLException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "error collecting pass reward for pass " + passId + " for player " + player, e);
        }
    }
}
