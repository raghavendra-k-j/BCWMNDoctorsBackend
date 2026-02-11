CREATE TABLE named_lock (
    lock_key VARCHAR(64) NOT NULL PRIMARY KEY,
    locked_at DATETIME
);
