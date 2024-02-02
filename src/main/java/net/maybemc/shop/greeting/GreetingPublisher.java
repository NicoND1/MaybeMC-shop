package net.maybemc.shop.greeting;

import net.maybemc.meybee.api.database.Database;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.api.user.scope.publisher.DatabasePublisher;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public class GreetingPublisher extends DatabasePublisher<GreetingData> {
    public GreetingPublisher() {
        super("network");
    }

    @Override
    public @NotNull CompletableFuture<Void> publish(UserScope<GreetingData> userScope, GreetingData value) {
        if (value.dirtyGreetings().isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        return super.publish(userScope, value);
    }

    @Override
    public void publish_(Connection connection, UserScope<GreetingData> userScope, GreetingData greetingData) throws SQLException {
        try (PreparedStatement insert = connection.prepareStatement("INSERT INTO greetings (player, greeting_key, time) VALUES (?, ?, ?);")) {
            for (GreetingData.ReceivedGreeting greeting : greetingData.dirtyGreetings()) {
                insert.setString(1, userScope.getUser().getUniqueId().toString());
                insert.setString(2, greeting.getKey());
                insert.setTimestamp(3, new java.sql.Timestamp(greeting.getTime().getTime()));
                insert.addBatch();
            }

            insert.executeBatch();
        }
    }

    @Override
    public GreetingData load_(Connection connection, UserScope<GreetingData> userScope) throws SQLException {
        List<GreetingData.ReceivedGreeting> receivedGreetings = new ArrayList<>();
        try (PreparedStatement select = connection.prepareStatement("SELECT greeting_key, time FROM greetings WHERE player = ?")) {
            select.setString(1, userScope.getUser().getUniqueId().toString());

            ResultSet resultSet = select.executeQuery();
            while (resultSet.next()) {
                receivedGreetings.add(new GreetingData.ReceivedGreeting(
                    resultSet.getString("greeting_key"),
                    resultSet.getDate("time"),
                    false
                ));
            }
        }

        return new GreetingData(receivedGreetings);
    }
}
