package net.maybemc.shop.rest.pass;

import net.maybemc.meybee.api.database.Database;
import net.maybemc.shop.common.ProductData;
import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassLevel;
import net.maybemc.shop.common.pass.PassReward;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author Nico_ND1
 */
@RestController
@RequestMapping("/api/v1/pass")
@CrossOrigin(allowedHeaders = "*", originPatterns = "*", methods = {})
public final class PassController {
    private final PassService service;
    private final Database database;

    @Autowired
    public PassController(PassService service, Database database) {
        this.service = service;
        this.database = database;
    }

    @GetMapping("/current")
    public ResponseEntity<Pass> getCurrentPass() {
        return ResponseEntity.ok(this.service.getCurrentPass());
    }

    @PostMapping("/create")
    public ResponseEntity<Integer> createPass(@RequestBody String name) {
        try (Connection connection = database.getConnection();
             PreparedStatement insert = connection.prepareStatement("INSERT INTO pass (name, start, end) VALUES (?, ?, ?);", PreparedStatement.RETURN_GENERATED_KEYS)) {
            insert.setString(1, name);
            insert.setTimestamp(2, Timestamp.from(Instant.now()));
            insert.setTimestamp(3, Timestamp.from(Instant.now()));

            insert.executeUpdate();

            ResultSet generatedKeys = insert.getGeneratedKeys();
            if (!generatedKeys.next()) {
                return ResponseEntity.badRequest().build();
            }
            return ResponseEntity.ok(generatedKeys.getInt(1));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/find/{id}")
    public ResponseEntity<Pass> getPassById(@PathVariable int id) {
        try (Connection connection = database.getConnection();
             PreparedStatement select = connection.prepareStatement("SELECT * FROM pass WHERE id = ?;");
             PreparedStatement selectLevels = connection.prepareStatement("SELECT * FROM pass_level WHERE pass_id = ?;");
             PreparedStatement selectRewards = connection.prepareStatement("SELECT * FROM pass_reward WHERE pass_id = ?;");
             PreparedStatement selectRewardLevels = connection.prepareStatement("SELECT * FROM pass_reward_level WHERE reward_id = ?;")) {
            select.setInt(1, id);

            ResultSet resultSet = select.executeQuery();
            if (!resultSet.next()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(mapPass(resultSet, selectLevels, selectRewards, selectRewardLevels));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<Pass>> getAllPasses() {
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

            return ResponseEntity.ok(passes);
        } catch (SQLException e) {
            throw new RuntimeException(e);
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
