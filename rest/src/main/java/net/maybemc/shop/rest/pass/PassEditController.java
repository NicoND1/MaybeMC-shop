package net.maybemc.shop.rest.pass;

import net.maybemc.meybee.api.database.Database;
import net.maybemc.shop.common.ProductData;
import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassImportContext;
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
import java.util.ArrayList;
import java.util.List;

/**
 * @author Nico_ND1
 */
@RestController
@RequestMapping("/api/v1/pass")
@CrossOrigin(allowedHeaders = "*", originPatterns = "*", methods = {})
public final class PassEditController {
    private final PassService service;
    private final Database database;

    public PassEditController(PassService service, Database database) {
        this.service = service;
        this.database = database;
    }

    @PostMapping("/find/{id}/import")
    public ResponseEntity<Pass> import_(@PathVariable int id, @RequestBody PassImportContext context) {
        assertPassExists(id);

        Integer targetPassId = context.getTargetPassId();
        if (targetPassId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Pass targetPass = this.service.getPassById(targetPassId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        List<PassLevel> levelsToImport = new ArrayList<>();
        if (context.isIncludeAnyLevels()) {
            if (context.getLevelSpecificRules() == null || context.getLevelSpecificRules().length == 0) {
                levelsToImport.addAll(targetPass.getLevels());
            } else {
                for (PassLevel level : targetPass.getLevels()) {
                    for (PassImportContext.SpecificRule rule : context.getLevelSpecificRules()) {
                        if (rule.getId() == level.getId() && rule.isInclude()) {
                            levelsToImport.add(level);
                        }
                    }
                }
            }
        }

        List<PassReward> rewardsToImport = new ArrayList<>();
        if (context.isIncludeAnyRewards()) {
            if (context.getRewardSpecificRules() == null || context.getRewardSpecificRules().length == 0) {
                rewardsToImport.addAll(targetPass.getRewards());
            } else {
                for (PassReward reward : targetPass.getRewards()) {
                    for (PassImportContext.SpecificRule rule : context.getRewardSpecificRules()) {
                        if (rule.getId() == reward.getId() && rule.isInclude()) {
                            rewardsToImport.add(reward);
                        }
                    }
                }
            }
        }

        if (levelsToImport.isEmpty() && rewardsToImport.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        try (Connection connection = database.getConnection();
             PreparedStatement insertLevel = connection.prepareStatement("INSERT INTO pass_level (pass_id, level, experience) VALUES (?, ?, ?)");
             PreparedStatement insertReward = connection.prepareStatement("INSERT INTO pass_reward (pass_id, reward_type, reward_value) VALUES (?, ?, ?)", PreparedStatement.RETURN_GENERATED_KEYS);
             PreparedStatement insertRewardLevel = connection.prepareStatement("INSERT INTO pass_reward_level (level, reward_id) VALUES (?, ?)")) {
            for (PassLevel passLevel : levelsToImport) {
                insertLevel.setInt(1, id);
                insertLevel.setInt(2, passLevel.getLevel());
                insertLevel.setDouble(3, passLevel.getExperience());
                insertLevel.addBatch();
            }
            insertLevel.executeBatch();

            for (PassReward passReward : rewardsToImport) {
                insertReward.setInt(1, id);
                ProductData product = passReward.getProduct();
                if (product != null) {
                    insertReward.setString(2, product.type());
                    insertReward.setString(3, product.jsonRaw());
                } else {
                    insertReward.setNull(2, java.sql.Types.VARCHAR);
                    insertReward.setNull(3, java.sql.Types.VARCHAR);
                }
                insertReward.executeUpdate();

                ResultSet generatedKeys = insertReward.getGeneratedKeys();
                if (!generatedKeys.next()) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }

                int rewardId = generatedKeys.getInt(1);
                for (Integer level : passReward.getLevels()) {
                    insertRewardLevel.setInt(1, level);
                    insertRewardLevel.setInt(2, rewardId);
                    insertRewardLevel.addBatch();
                }
            }

            insertRewardLevel.executeBatch();
            return this.service.getPassById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
        } catch (SQLException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/find/{id}/level/create")
    public ResponseEntity<Integer> createLevel(@PathVariable int id, @RequestBody PassLevel level) {
        assertPassExists(id);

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
        assertPassExists(id);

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
        assertPassExists(id);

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
        assertPassExists(id);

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

        Pass originalPass = this.service.getPassById(pass.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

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

    private void assertPassExists(int id) {
        this.service.getPassById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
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
