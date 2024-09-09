package net.maybemc.shop.rest.pass;

import lombok.Getter;
import net.maybemc.meybee.api.database.Database;
import net.maybemc.meybee.api.protocol.atarget.PacketTarget;
import net.maybemc.meybee.api.protocol.client.PacketClient;
import net.maybemc.shop.common.ProductData;
import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassLevel;
import net.maybemc.shop.common.pass.PassReward;
import net.maybemc.shop.common.pass.protocol.PassExpirePacket;
import net.maybemc.shop.common.pass.protocol.PassReloadPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
@Service
@EnableScheduling
@Getter
public final class PassService {
    private final Database database;
    private final PacketClient packetClient;
    private @Nullable Pass currentPass;

    @Autowired
    public PassService(Database database, PacketClient packetClient) {
        this.database = database;
        this.packetClient = packetClient;
    }

    @Scheduled(initialDelay = 0L, fixedRate = 1L, timeUnit = TimeUnit.MINUTES)
    public void testForNewPass() {
        Date currentTime = new Date();

        if (this.currentPass != null && currentTime.after(this.currentPass.getEndTime())) {
            removeCurrentPass();
        }

        Optional<Integer> optionalCurrentPass = findCurrentPass();
        if (optionalCurrentPass.isPresent()) {
            int currentPassId = optionalCurrentPass.get();

            if (this.currentPass != null && this.currentPass.getId() == currentPassId) {
                return;
            }

            removeCurrentPass();
            loadCurrentPass(currentPassId);
        }
    }

    private void removeCurrentPass() {
        if (this.currentPass != null) {
            Pass currentPass = this.currentPass;
            this.currentPass = null;

            this.packetClient.sendPacket(new PassExpirePacket(currentPass.getId()).target(PacketTarget.group("shop")));
        }
    }

    private void loadCurrentPass(int id) {
        getPassById(id).ifPresentOrElse(pass -> {
            this.currentPass = pass;

            this.packetClient.sendPacket(new PassReloadPacket().target(PacketTarget.group("shop")));
        }, () -> {
            throw new NullPointerException("Pass not found: " + id);
        });
    }

    private Optional<Integer> findCurrentPass() {
        try (Connection connection = database.getConnection();
             PreparedStatement select = connection.prepareStatement("SELECT id FROM pass WHERE start <= now() AND end >= now() ORDER BY id ASC LIMIT 1;")) {
            ResultSet resultSet = select.executeQuery();

            if (resultSet.next()) {
                return Optional.of(resultSet.getInt("id"));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "error finding current pass", e);
        }
    }

    public @NotNull Optional<Integer> createPass(@NotNull String name) {
        try (Connection connection = database.getConnection();
             PreparedStatement insert = connection.prepareStatement("INSERT INTO pass (name, start, end) VALUES (?, ?, ?);", PreparedStatement.RETURN_GENERATED_KEYS)) {
            insert.setString(1, name);
            insert.setTimestamp(2, Timestamp.from(Instant.now()));
            insert.setTimestamp(3, Timestamp.from(Instant.now()));

            insert.executeUpdate();

            ResultSet generatedKeys = insert.getGeneratedKeys();
            if (!generatedKeys.next()) {
                return Optional.empty();
            }
            return Optional.of(generatedKeys.getInt(1));
        } catch (SQLException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "error creating pass: " + name, e);
        }
    }

    public @NotNull Optional<Pass> getPassById(int id) {
        try (Connection connection = database.getConnection();
             PreparedStatement select = connection.prepareStatement("SELECT * FROM pass WHERE id = ?;");
             PreparedStatement selectLevels = connection.prepareStatement("SELECT * FROM pass_level WHERE pass_id = ?;");
             PreparedStatement selectRewards = connection.prepareStatement("SELECT * FROM pass_reward WHERE pass_id = ?;");
             PreparedStatement selectRewardLevels = connection.prepareStatement("SELECT * FROM pass_reward_level WHERE reward_id = ?;")) {
            select.setInt(1, id);

            ResultSet resultSet = select.executeQuery();
            if (!resultSet.next()) {
                return Optional.empty();
            }

            return Optional.of(mapPass(resultSet, selectLevels, selectRewards, selectRewardLevels));
        } catch (SQLException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "error getting pass by id: " + id, e);
        }
    }

    public List<Pass> getAllPasses() {
        try (Connection connection = database.getConnection();
             PreparedStatement select = connection.prepareStatement("SELECT * FROM pass;");
             PreparedStatement selectLevels = connection.prepareStatement("SELECT * FROM pass_level WHERE pass_id = ?;");
             PreparedStatement selectRewards = connection.prepareStatement("SELECT * FROM pass_reward WHERE pass_id = ?;");
             PreparedStatement selectRewardLevels = connection.prepareStatement("SELECT * FROM pass_reward_level WHERE reward_id = ?;")) {
            ResultSet resultSet = select.executeQuery();
            List<Pass> passes = new ArrayList<>();
            while (resultSet.next()) {
                passes.add(mapPass(resultSet, selectLevels, selectRewards, selectRewardLevels));
            }

            return passes;
        } catch (SQLException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "error getting all passes", e);
        }
    }

    private Pass mapPass(ResultSet resultSet, PreparedStatement selectLevels, PreparedStatement selectRewards, PreparedStatement selectRewardLevels) throws SQLException {
        int id = resultSet.getInt("id");

        selectLevels.setInt(1, id);
        ResultSet levelsResult = selectLevels.executeQuery();
        List<PassLevel> levels = new ArrayList<>();
        while (levelsResult.next()) {
            levels.add(new PassLevel(
                levelsResult.getInt("id"),
                levelsResult.getInt("level"),
                levelsResult.getDouble("experience")
            ));
        }

        selectRewards.setInt(1, id);
        ResultSet rewardsResult = selectRewards.executeQuery();
        List<PassReward> rewards = new ArrayList<>();
        while (rewardsResult.next()) {
            int rewardId = rewardsResult.getInt("id");

            List<Integer> rewardLevels = new ArrayList<>();
            selectRewardLevels.setInt(1, rewardId);
            ResultSet rewardLevelsResult = selectRewardLevels.executeQuery();
            while (rewardLevelsResult.next()) {
                rewardLevels.add(rewardLevelsResult.getInt("level"));
            }

            String rewardType = rewardsResult.getString("reward_type");
            String rewardValue = rewardsResult.getString("reward_value");
            ProductData productData = null;
            if (rewardType != null && rewardValue != null) {
                productData = new ProductData(rewardType, rewardValue);
            }

            rewards.add(new PassReward(
                rewardId,
                productData,
                rewardLevels
            ));
        }

        return new Pass(
            id,
            resultSet.getString("name"),
            new Date(resultSet.getTimestamp("start").getTime()),
            new Date(resultSet.getTimestamp("end").getTime()),
            levels,
            rewards
        );
    }
}
