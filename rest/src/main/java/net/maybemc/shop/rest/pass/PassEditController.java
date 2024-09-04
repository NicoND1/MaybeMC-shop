package net.maybemc.shop.rest.pass;

import net.maybemc.meybee.api.database.Database;
import net.maybemc.shop.common.ProductData;
import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassLevel;
import net.maybemc.shop.common.pass.PassReward;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Objects;

/**
 * @author Nico_ND1
 */
@RestController
@RequestMapping("/api/v1/pass")
@CrossOrigin(allowedHeaders = "*", originPatterns = "*", methods = {})
public final class PassEditController {
    private final PassService service;
    private final Database database;
    private final PassController controller;

    public PassEditController(PassService service, Database database, PassController controller) {
        this.service = service;
        this.database = database;
        this.controller = controller;
    }

    @PostMapping("/update")
    public ResponseEntity<Void> updatePass(@RequestBody Pass pass) {
        System.out.println("we should update pass");
        if (pass.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pass ID is required");
        }

        Pass originalPass;
        ResponseEntity<Pass> passById = this.controller.getPassById(pass.getId());
        if (passById.getStatusCode().is2xxSuccessful()) {
            originalPass = Objects.requireNonNull(passById.getBody());
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pass not found");
        }

        try (Connection connection = database.getConnection();
             PreparedStatement update = connection.prepareStatement("UPDATE pass SET name = ?, start = ?, end = ? WHERE id = ?;");
             PreparedStatement updateLevels = connection.prepareStatement("UPDATE pass_level SET level = ?, experience = ? WHERE id = ?;");
             PreparedStatement insertLevel = connection.prepareStatement("INSERT INTO pass_level (pass_id, level, experience) VALUES (?, ?, ?);");
             PreparedStatement deleteLevel = connection.prepareStatement("DELETE FROM pass_level WHERE id = ?");
             PreparedStatement updateRewards = connection.prepareStatement("UPDATE pass_reward SET reward_type = ?, reward_value = ? WHERE id = ?;");
             PreparedStatement insertReward = connection.prepareStatement("INSERT INTO pass_reward (pass_id, reward_type, reward_value) VALUES (?, ?, ?);");
             PreparedStatement deleteReward = connection.prepareStatement("DELETE FROM pass_reward WHERE id = ?;");
             PreparedStatement insertRewardLevel = connection.prepareStatement("INSERT INTO pass_reward_level (pass_id, level, reward_id) VALUES (?, ?, ?);");
             PreparedStatement deleteRewardLevels = connection.prepareStatement("DELETE FROM pass_reward_level WHERE pass_id = ?;");
        ) {
            update.setString(1, pass.getName());
            update.setTimestamp(2, Timestamp.from(pass.getStartTime().toInstant()));
            update.setTimestamp(3, Timestamp.from(pass.getEndTime().toInstant()));
            update.setInt(4, pass.getId());

            handleLevels(pass, originalPass, insertLevel, updateLevels, deleteLevel);
            handleRewards(pass, originalPass, insertReward, updateRewards, deleteReward, insertRewardLevel, deleteRewardLevels);

            update.executeUpdate();
            updateLevels.executeBatch();
            insertLevel.executeBatch();
            updateRewards.executeBatch();
            insertReward.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.ok(null);
    }

    private void handleRewards(Pass pass, Pass originalPass, PreparedStatement insertReward, PreparedStatement updateRewards, PreparedStatement deleteReward, PreparedStatement insertRewardLevel, PreparedStatement deleteRewardLevel) throws SQLException {
        for (PassReward reward : pass.getRewards()) {
            if (reward.getId() == null) {
                insertReward.setInt(1, pass.getId());

                ProductData product = reward.getProduct();
                if (product != null) {
                    insertReward.setString(2, product.type());
                    insertReward.setString(3, product.jsonRaw());
                } else {
                    insertReward.setNull(2, java.sql.Types.VARCHAR);
                    insertReward.setNull(3, java.sql.Types.VARCHAR);
                }
                insertReward.addBatch();
            } else {
                ProductData product = reward.getProduct();
                if (product != null) {
                    updateRewards.setString(1, product.type());
                    updateRewards.setString(2, product.jsonRaw());
                } else {
                    updateRewards.setNull(1, java.sql.Types.VARCHAR);
                    updateRewards.setNull(2, java.sql.Types.VARCHAR);
                }
                updateRewards.setInt(3, reward.getId());
                updateRewards.addBatch();
            }

            for (Integer level : reward.getLevels()) {
                if (originalPass.findRewardById(reward.getId()).map(r -> r.getLevels().contains(level)).orElse(true)) {
                    insertRewardLevel.setInt(1, pass.getId());
                    insertRewardLevel.setInt(2, level);
                    insertRewardLevel.setInt(3, reward.getId());
                    insertRewardLevel.addBatch();
                }
            }
        }

        for (PassReward reward : originalPass.getRewards()) {
            if (pass.findRewardById(reward.getId()).isEmpty()) {
                deleteReward.setInt(1, reward.getId());
                deleteReward.addBatch();
            }
        }
    }

    private void handleLevels(Pass pass, Pass originalPass, PreparedStatement insertLevel, PreparedStatement updateLevels, PreparedStatement deleteLevel) throws SQLException {
        for (PassLevel level : pass.getLevels()) {
            if (level.getId() == null) {
                insertLevel.setInt(1, pass.getId());
                insertLevel.setInt(2, level.getLevel());
                insertLevel.setDouble(3, level.getExperience());
                insertLevel.addBatch();
            } else {
                PassLevel originalLevel = originalPass.getLevelById(level.getId());

                if (level.getLevel() != originalLevel.getLevel() || level.getExperience() != originalLevel.getExperience()) {
                    updateLevels.setInt(1, level.getLevel());
                    updateLevels.setDouble(2, level.getExperience());
                    updateLevels.setInt(3, level.getId());
                    updateLevels.addBatch();
                }
            }
        }
    }

}
