package net.maybemc.shop.product.limit;

import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.api.user.scope.publisher.DatabasePublisher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/**
 * @author Nico_ND1
 */
public class ActiveLimitationsPublisher extends DatabasePublisher<ActiveLimitations> {
    public ActiveLimitationsPublisher() {
        super("shop");
    }

    @Override
    public void publish_(Connection connection, UserScope<ActiveLimitations> userScope, ActiveLimitations activeLimitations) throws SQLException {
        try (PreparedStatement insert = connection.prepareStatement("INSERT INTO shop_product_limitations VALUES (?, ?, ?);");
             PreparedStatement delete = connection.prepareStatement("DELETE FROM shop_product_limitations WHERE player=? AND limitation_key=?;")) {
            boolean doInsert = false, doDelete = false;
            for (ActiveLimitations.ActiveLimit limitation : activeLimitations.limitations) {
                if (limitation.endTime < System.currentTimeMillis()) {
                    doDelete = true;
                    delete.setString(1, userScope.getUser().getUniqueId().toString());
                    delete.setString(2, limitation.key);
                    delete.addBatch();
                } else if (limitation.fresh) {
                    doInsert = true;
                    insert.setString(1, userScope.getUser().getUniqueId().toString());
                    insert.setString(2, limitation.key);
                    insert.setLong(3, limitation.endTime);
                    insert.addBatch();
                    limitation.fresh = false;
                }
            }

            if (doInsert) {
                insert.executeBatch();
            }
            if (doDelete) {
                delete.executeBatch();
            }
        }
    }

    @Override
    public ActiveLimitations load_(Connection connection, UserScope<ActiveLimitations> userScope) throws SQLException {
        try (PreparedStatement select = connection.prepareStatement("SELECT limitation_key, end_time FROM shop_product_limitations WHERE player=?;")) {
            select.setString(1, userScope.getUser().getUniqueId().toString());

            ResultSet resultSet = select.executeQuery();
            Set<ActiveLimitations.ActiveLimit> limits = new HashSet<>();
            while (resultSet.next()) {
                limits.add(new ActiveLimitations.ActiveLimit(
                    resultSet.getString("limitation_key"),
                    resultSet.getLong("end_time"),
                    false
                ));
            }

            return new ActiveLimitations(limits);
        }
    }
}
