package dev.efesener.oop.User;

import java.sql.SQLException;
import java.util.List;
import dev.efesener.oop.Subscription.SubscriptionTier;

public interface UserRepository {
    List<User> findAll() throws SQLException;
    User create(String username, SubscriptionTier tier) throws SQLException;
    User update(String id, String username, SubscriptionTier tier) throws SQLException;
    void delete(String id) throws SQLException;
}
