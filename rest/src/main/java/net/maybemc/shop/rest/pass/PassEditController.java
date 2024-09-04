package net.maybemc.shop.rest.pass;

import net.maybemc.meybee.api.database.Database;
import net.maybemc.shop.common.ProductData;
import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassLevel;
import net.maybemc.shop.common.pass.PassReward;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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

    @PostMapping("/find/{id}/level/create")
    public ResponseEntity<Integer> createLevel(@PathVariable int id, @RequestBody PassLevel level) {
        ResponseEntity<Pass> passById = this.controller.getPassById(id);
        if (!passById.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        try (Connection connection = database.getConnection();
             PreparedStatement insert = connection.prepareStatement("INSERT INTO pass_level (pass_id, level, experience) VALUES (?, ?, ?);", PreparedStatement.RETURN_GENERATED_KEYS)) {
            insert.setInt(1, id);
            insert.setInt(2, level.getLevel());
            insert.setDouble(3, level.getExperience());

            insert.executeUpdate();

            ResultSet generatedKeys = insert.getGeneratedKeys();
            if (!generatedKeys.next()) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            return ResponseEntity.ok(generatedKeys.getInt(1));
        } catch (SQLException exception) {
            exception.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/find/{id}/level/delete/{levelId}")
    public ResponseEntity<Void> deleteLevel(@PathVariable int id, @PathVariable int levelId) {
        ResponseEntity<Pass> passById = this.controller.getPassById(id);
        if (!passById.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        try (Connection connection = database.getConnection();
             PreparedStatement delete = connection.prepareStatement("DELETE FROM pass_level WHERE pass_id = ? AND id = ?;")) {
            delete.setInt(1, id);
            delete.setInt(2, levelId);

            delete.executeUpdate();
        } catch (SQLException exception) {
            exception.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.ok(null);
    }

    @PostMapping("/find/{id}/reward/create")
    public ResponseEntity<Integer> createReward(@PathVariable int id) {
        ResponseEntity<Pass> passById = this.controller.getPassById(id);
        if (!passById.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        try (Connection connection = database.getConnection();
             PreparedStatement insert = connection.prepareStatement("INSERT INTO pass_reward (pass_id) VALUES (?);", PreparedStatement.RETURN_GENERATED_KEYS)) {
            insert.setInt(1, id);
            insert.executeUpdate();

            ResultSet generatedKeys = insert.getGeneratedKeys();
            if (!generatedKeys.next()) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            return ResponseEntity.ok(generatedKeys.getInt(1));
        } catch (SQLException exception) {
            exception.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/find/{id}/reward/delete/{rewardId}")
    public ResponseEntity<Void> deleteReward(@PathVariable int id, @PathVariable int rewardId) {
        ResponseEntity<Pass> passById = this.controller.getPassById(id);
        if (!passById.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        try (Connection connection = database.getConnection();
             PreparedStatement delete = connection.prepareStatement("DELETE FROM pass_reward WHERE pass_id = ? AND id = ?;")) {
            delete.setInt(1, id);
            delete.setInt(2, rewardId);

            delete.executeUpdate();
        } catch (SQLException exception) {
            exception.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.ok(null);
    }

    @PostMapping("/update")
    public ResponseEntity<Void> updatePass(@RequestBody Pass pass) {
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
             PreparedStatement updateRewards = connection.prepareStatement("UPDATE pass_reward SET reward_type = ?, reward_value = ? WHERE id = ?;");
             PreparedStatement insertRewardLevel = connection.prepareStatement("INSERT INTO pass_reward_level (level, reward_id) VALUES (?, ?);");
             PreparedStatement deleteRewardLevels = connection.prepareStatement("DELETE FROM pass_reward_level WHERE reward_id = ?;");
        ) {
            update.setString(1, pass.getName());
            update.setTimestamp(2, Timestamp.from(pass.getStartTime().toInstant()));
            update.setTimestamp(3, Timestamp.from(pass.getEndTime().toInstant()));
            update.setInt(4, pass.getId());

            handleLevels(pass, originalPass, updateLevels);
            handleRewards(pass, originalPass, updateRewards, insertRewardLevel, deleteRewardLevels);

            update.executeUpdate();
            updateLevels.executeBatch();
            updateRewards.executeBatch();
            insertRewardLevel.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.ok(null);
    }

    private void handleRewards(Pass pass, Pass originalPass, PreparedStatement updateRewards, PreparedStatement insertRewardLevel, PreparedStatement deleteRewardLevels) throws SQLException {
        for (PassReward reward : pass.getRewards()) {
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

            deleteRewardLevels.setInt(1, reward.getId());
            deleteRewardLevels.executeUpdate();

            for (Integer level : reward.getLevels()) {
                insertRewardLevel.setInt(1, level);
                insertRewardLevel.setInt(2, reward.getId());
                insertRewardLevel.addBatch();
            }
        }
    }

    private void handleLevels(Pass pass, Pass originalPass, PreparedStatement updateLevels) throws SQLException {
        for (PassLevel level : pass.getLevels()) {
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
