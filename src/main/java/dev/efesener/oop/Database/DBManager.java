package dev.efesener.oop.Database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import dev.efesener.oop.Subscription.SubscriptionTier;
import dev.efesener.oop.User.User;
import dev.efesener.oop.User.UserRepository;

public final class DBManager implements UserRepository {
    private static final String COLUMNS = "id, username, subscription_tier";
    private final Database database;

    public DBManager(Database database) {
        this.database = database;
    }

    @Override
    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        try (var connection = database.connect();
             var statement = connection.prepareStatement("SELECT " + COLUMNS + " FROM public.users ORDER BY id")) {
            statement.setQueryTimeout(15);
            try (var rows = statement.executeQuery()) {
                while (rows.next()) {
                    users.add(readUser(rows));
                }
            }
        }
        return List.copyOf(users);
    }

    @Override
    public User create(String username, SubscriptionTier tier) throws SQLException {
        return save("INSERT INTO public.users (username, subscription_tier) VALUES (?, ?) RETURNING " + COLUMNS,
                username, tier, null);
    }

    @Override
    public User update(String id, String username, SubscriptionTier tier) throws SQLException {
        return save("UPDATE public.users SET username = ?, subscription_tier = ? WHERE id = ? RETURNING " + COLUMNS,
                username, tier, id);
    }

    @Override
    public void delete(String id) throws SQLException {
        try (var connection = database.connect();
             var statement = connection.prepareStatement("DELETE FROM public.users WHERE id = ?")) {
            statement.setQueryTimeout(15);
            bindId(statement, 1, id);
            if (statement.executeUpdate() == 0) {
                throw new SQLException("User no longer exists.", "02000");
            }
        }
    }

    private User save(String sql, String username, SubscriptionTier tier, String id) throws SQLException {
        try (var connection = database.connect();
             var statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(15);
            statement.setString(1, username);
            statement.setString(2, tier.name());
            if (id != null) {
                bindId(statement, 3, id);
            }
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("No user was saved.", "02000");
                }
                return readUser(rows);
            }
        }
    }

    private static void bindId(PreparedStatement statement, int parameter, String id) throws SQLException {
        // Let PostgreSQL infer the type from the ID column, including UUID and numeric IDs.
        statement.setObject(parameter, id, Types.OTHER);
    }

    private static User readUser(ResultSet row) throws SQLException {
        return new User(row.getString("id"), row.getString("username"),
                SubscriptionTier.valueOf(row.getString("subscription_tier")));
    }
}
