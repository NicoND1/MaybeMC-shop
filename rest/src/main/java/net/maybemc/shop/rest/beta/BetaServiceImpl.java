package net.maybemc.shop.rest.beta;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.database.Database;
import net.maybemc.shop.common.beta.BetaAccess;
import net.moznion.random.string.RandomStringGenerator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

/**
 * @author Nico_ND1
 */
@Service
public class BetaServiceImpl implements BetaService {
    private static final RandomStringGenerator RANDOM_STRING_GENERATOR = new RandomStringGenerator();

    private final Database database;
    private final Cache<UUID, BetaAccess> accessCache;

    @Autowired
    public BetaServiceImpl(Database database) {
        this.database = database;
        this.accessCache = CacheBuilder.newBuilder().expireAfterWrite(1L, TimeUnit.MINUTES).build();
    }

    @Override
    public @NotNull List<BetaAccess> generateAccesses(@NotNull String cause, @NotNull UUID issuer, long expiry, int amount) {
        long timeCreated = System.currentTimeMillis();
        List<BetaAccess> results = new ArrayList<>();
        String[] tokens = new String[amount];

        try (Connection connection = this.database.getConnection();
             PreparedStatement insert = connection.prepareStatement("INSERT INTO beta_access (token, cause, issuer, time_created, expiry) VALUES (?, ?, ?, ? ,?);", PreparedStatement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < amount; i++) {
                String token = RANDOM_STRING_GENERATOR.generateByRegex("[a-zA-Z0-9]{" + BetaAccess.TOKEN_LENGTH + "}");
                tokens[i] = token;

                insert.setString(1, token);
                insert.setString(2, cause);
                insert.setString(3, issuer.toString());
                insert.setTimestamp(4, new Timestamp(timeCreated));
                insert.setTimestamp(5, new Timestamp(expiry));
                insert.addBatch();
            }

            insert.executeBatch();

            ResultSet generatedKeys = insert.getGeneratedKeys();
            int i = 0;
            while (generatedKeys.next()) {
                int betaAccessId = generatedKeys.getInt(1);

                BetaAccess betaAccess = new BetaAccess(betaAccessId, tokens[i++], cause, issuer, timeCreated, expiry);
                results.add(betaAccess);
                Meybee.getLogger().info("Generated beta access: " + betaAccessId + " for cause: " + cause + " with issuer: " + issuer);
            }
        } catch (SQLException e) {
            Meybee.getLogger().log(Level.WARNING, "Error while generating beta accesses", e);
        }
        return results;
    }

    @Override
    public @Nullable BetaAccess claimAccess(@NotNull String token, @NotNull UUID claimer) {
        try (Connection connection = this.database.getConnection();
             PreparedStatement select = connection.prepareStatement("SELECT * FROM beta_access WHERE token=?;");
             PreparedStatement update = connection.prepareStatement("UPDATE beta_access SET claimer=? WHERE token=?;")) {
            select.setString(1, token);

            ResultSet resultSet = select.executeQuery();
            if (resultSet.next()) {
                String currentClaimer = resultSet.getString("claimer");
                if (currentClaimer == null) {
                    update.setString(1, claimer.toString());
                    update.setString(2, token);
                    update.executeUpdate();
                    Meybee.getLogger().info("Claimed beta access: " + token + " for claimer: " + claimer);

                    return read(resultSet);
                } else {
                    Meybee.getLogger().warning("Beta access: " + token + " is already claimed by: " + currentClaimer);
                    return null;
                }
            }
        } catch (SQLException e) {
            Meybee.getLogger().log(Level.WARNING, "Error while claiming beta access " + token + " for " + claimer, e);
            return null;
        }

        return null;
    }

    @Override
    public void extendAccesses(@NotNull String cause, long newExpiry) {
        try (Connection connection = this.database.getConnection();
             PreparedStatement update = connection.prepareStatement("UPDATE beta_access SET expiry=? WHERE cause=?;")) {
            update.setTimestamp(1, new Timestamp(newExpiry));
            update.setString(2, cause);
            update.executeUpdate();
            Meybee.getLogger().info("Extended beta accesses for cause: " + cause + " to new expiry: " + newExpiry);
        } catch (SQLException e) {
            Meybee.getLogger().log(Level.WARNING, "Error while extending beta accesses for cause: " + cause, e);
        }
    }

    @Override
    public void extendAccess(@NotNull String token, long newExpiry) {
        try (Connection connection = this.database.getConnection();
             PreparedStatement update = connection.prepareStatement("UPDATE beta_access SET expiry=? WHERE token=?;")) {
            update.setTimestamp(1, new Timestamp(newExpiry));
            update.setString(2, token);
            update.executeUpdate();
            Meybee.getLogger().info("Extended beta accesses for token: " + token + " to new expiry: " + newExpiry);
        } catch (SQLException e) {
            Meybee.getLogger().log(Level.WARNING, "Error while extending beta accesses for token: " + token, e);
        }
    }

    @Override
    public @Nullable BetaAccess testAccess(@NotNull UUID player) {
        BetaAccess betaAccess = this.accessCache.getIfPresent(player);
        if (betaAccess == null) {
            betaAccess = findAccess(player);

            if (betaAccess != null) {
                this.accessCache.put(player, betaAccess);
            }
        }

        if (betaAccess != null && !betaAccess.isExpired()) {
            return betaAccess;
        }
        return null;
    }

    @Override
    public @Nullable BetaAccess findAccess(@NotNull String token) {
        try (Connection connection = this.database.getConnection();
             PreparedStatement select = connection.prepareStatement("SELECT * FROM beta_access WHERE token=?;")) {
            select.setString(1, token);
            ResultSet resultSet = select.executeQuery();
            if (resultSet.next()) {
                BetaAccess betaAccess = read(resultSet);
                Meybee.getLogger().info("Found beta access: " + betaAccess.getId() + " for token: " + token);
                return betaAccess;
            }
        } catch (SQLException e) {
            Meybee.getLogger().log(Level.WARNING, "Error while finding beta access for token: " + token, e);
        }
        return null;
    }

    private @Nullable BetaAccess findAccess(@NotNull UUID player) {
        try (Connection connection = this.database.getConnection();
             PreparedStatement select = connection.prepareStatement("SELECT * FROM beta_access WHERE claimer=? ORDER BY expiry DESC LIMIT 1;")) {
            select.setString(1, player.toString());
            ResultSet resultSet = select.executeQuery();
            if (resultSet.next()) {
                BetaAccess betaAccess = read(resultSet);
                Meybee.getLogger().info("Found beta access: " + betaAccess.getId() + " for player: " + player);
                return betaAccess;
            }
        } catch (SQLException e) {
            Meybee.getLogger().log(Level.WARNING, "Error while testing beta access for player: " + player, e);
        }
        return null;
    }

    private @NotNull BetaAccess read(@NotNull ResultSet resultSet) throws SQLException {
        int betaAccessId = resultSet.getInt(1);
        String token = resultSet.getString(2);
        String cause = resultSet.getString(3);
        UUID issuer = UUID.fromString(resultSet.getString(4));
        UUID claimer = resolveClaimer(resultSet.getString(5));
        long timeCreated = resultSet.getTimestamp(6).getTime();
        long expiry = resultSet.getTimestamp(7).getTime();
        return new BetaAccess(betaAccessId, token, cause, issuer, claimer, timeCreated, expiry);
    }

    private @Nullable UUID resolveClaimer(@Nullable String claimerRaw) {
        if (claimerRaw == null) {
            return null;
        }
        return UUID.fromString(claimerRaw);
    }
}
