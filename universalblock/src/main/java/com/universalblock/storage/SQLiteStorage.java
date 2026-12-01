package com.universalblock.storage;

import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SQLite storage.
 *
 * Only UUIDs are stored, one row per (viewer, target) pair with a bitmask, so new flags
 * don't need a schema change.
 *
 * Everything is {@code synchronized} because it's called from the async executor in
 * {@link com.universalblock.managers.BlockManager}.
 */
public final class SQLiteStorage {

    private final Logger logger;
    private final SQLiteDataSource dataSource;
    private Connection connection;

    public SQLiteStorage(File dbFile, Logger logger) {
        this.logger = logger;

        SQLiteConfig config = new SQLiteConfig();
        // Better concurrency and durability on a live server.
        config.setJournalMode(SQLiteConfig.JournalMode.WAL);
        config.setSynchronous(SQLiteConfig.SynchronousMode.NORMAL);
        config.setBusyTimeout(5000);

        this.dataSource = new SQLiteDataSource(config);
        this.dataSource.setUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
    }

    /** Opens the connection and creates the table if needed. */
    public synchronized void init() throws SQLException {
        this.connection = dataSource.getConnection();
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS block_entries (
                        viewer TEXT NOT NULL,
                        target TEXT NOT NULL,
                        mask   INTEGER NOT NULL,
                        PRIMARY KEY (viewer, target)
                    )
                    """);
            // Index for lookups by target (hooks and the API use it).
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_block_target ON block_entries(target)");
        }
    }

    private Connection connection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = dataSource.getConnection();
        }
        return connection;
    }

    /**
     * Everything a viewer has blocked.
     *
     * @return target -&gt; mask, never {@code null}.
     */
    public synchronized Map<UUID, Long> loadViewer(UUID viewer) throws SQLException {
        Map<UUID, Long> result = new HashMap<>();
        String sql = "SELECT target, mask FROM block_entries WHERE viewer = ?";
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            ps.setString(1, viewer.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long mask = rs.getLong("mask");
                    if (mask == 0L) {
                        continue;
                    }
                    try {
                        result.put(UUID.fromString(rs.getString("target")), mask);
                    } catch (IllegalArgumentException invalidUuid) {
                        logger.warning("UUID de target inválido ignorado no banco: "
                                + rs.getString("target"));
                    }
                }
            }
        }
        return result;
    }

    /** Blocks received by a target: viewer -> mask. */
    public synchronized Map<UUID, Long> loadTarget(UUID target) throws SQLException {
        Map<UUID, Long> result = new HashMap<>();
        String sql = "SELECT viewer, mask FROM block_entries WHERE target = ?";
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            ps.setString(1, target.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long mask = rs.getLong("mask");
                    if (mask == 0L) {
                        continue;
                    }
                    try {
                        result.put(UUID.fromString(rs.getString("viewer")), mask);
                    } catch (IllegalArgumentException invalidUuid) {
                        logger.warning("UUID de viewer inválido ignorado no banco: "
                                + rs.getString("viewer"));
                    }
                }
            }
        }
        return result;
    }

    /**
     * Inserts or updates the mask for a pair.
     * A zero mask deletes the row instead.
     */
    public synchronized void upsert(UUID viewer, UUID target, long mask) throws SQLException {
        if (mask == 0L) {
            deleteEntry(viewer, target);
            return;
        }
        String sql = """
                INSERT INTO block_entries (viewer, target, mask) VALUES (?, ?, ?)
                ON CONFLICT(viewer, target) DO UPDATE SET mask = excluded.mask
                """;
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            ps.setString(1, viewer.toString());
            ps.setString(2, target.toString());
            ps.setLong(3, mask);
            ps.executeUpdate();
        }
    }

    /**
     * Reads the saved mask for a pair straight from the database, ignoring the cache.
     * Used when the viewer might be offline (like a container owner).
     *
     * @return the mask, or 0 if there's no row.
     */
    public synchronized long loadMask(UUID viewer, UUID target) throws SQLException {
        String sql = "SELECT mask FROM block_entries WHERE viewer = ? AND target = ?";
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            ps.setString(1, viewer.toString());
            ps.setString(2, target.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("mask");
                }
            }
        }
        return 0L;
    }

    /** Deletes the row for a pair. */
    public synchronized void deleteEntry(UUID viewer, UUID target) throws SQLException {
        String sql = "DELETE FROM block_entries WHERE viewer = ? AND target = ?";
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            ps.setString(1, viewer.toString());
            ps.setString(2, target.toString());
            ps.executeUpdate();
        }
    }

    /** Closes the connection. */
    public synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Erro ao fechar o banco de dados", e);
            }
        }
    }
}
