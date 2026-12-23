# Mini Redis

A multi-threaded, in-memory key-value store inspired by Redis, written in Core Java with no external libraries or build tools.

Clients connect over TCP, send plain-text commands and receive a one-line reply. Data lives in memory, keys can expire automatically, and snapshots on disk let data survive a restart.

This is a learning project. It does not implement the real Redis protocol, so Redis client libraries are not supported.

## Features

- Store, read, check and delete string values
- Optional expiry time (TTL) per key
- Lazy and background removal of expired keys
- Multiple clients at the same time, using a fixed thread pool
- Snapshot persistence with `SAVE`, load on startup and save on `Ctrl+C`

## Architecture

```
Client.java
    |  TCP, port 6379
    v
TcpServer  -->  ClientHandler (one per connection)
                      |
                      v
                CommandParser
                  |        |
                  v        v
        KeyValueStore <-- SnapshotManager <--> dump.txt
              ^
              |
      ExpirationManager
```

| File | Responsibility |
|---|---|
| `Main.java` | Loads the snapshot, starts the cleaner and the server, saves on shutdown |
| `TcpServer.java` | Accepts connections and hands them to the thread pool |
| `ClientHandler.java` | Reads commands from one client and writes replies |
| `CommandParser.java` | Validates commands and calls the store or snapshot manager |
| `KeyValueStore.java` | Holds the data in a `ConcurrentHashMap` |
| `ValueEntry.java` | An immutable value with its expiry time |
| `ExpirationManager.java` | Removes expired keys every 5 seconds |
| `SnapshotManager.java` | Writes and reads `dump.txt` |
| `Client.java` | Command-line client |

## Getting started

You need JDK 11 or later.

Start the server:

```
javac *.java
java Main
```

In another terminal, in the same folder, start a client:

```
java Client
```

Press `Ctrl+C` in the server terminal to stop it.

## Commands

Command names are not case-sensitive. Keys and values are.

| Command | Description | Reply |
|---|---|---|
| `SET key value` | Store a value with no expiry | `OK` |
| `SET key value EX seconds` | Store a value that expires (1 second to 365 days) | `OK` |
| `GET key` | Read a value | The value, or `(nil)` |
| `DEL key` | Delete a key | `1` if deleted, otherwise `0` |
| `EXISTS key` | Check for a key | `1` or `0` |
| `TTL key` | Seconds left, rounded up | `-1` no expiry, `-2` no such key |
| `DBSIZE` | Number of stored keys | A number, which may include expired keys not yet cleaned |
| `SAVE` | Write a snapshot to disk | `OK` |
| `QUIT` | Close the connection | None |

Example:

```
> SET name Mani
OK
> GET name
Mani
> SET otp 4829 EX 60
OK
> EXISTS otp
1
> DEL name
1
> GET name
(nil)
```

## How it works

### Concurrency
Each connected client is handled by a thread from a pool of 10. All threads share one `ConcurrentHashMap`, which is safe for concurrent reads and writes.

### Expiration
- **Lazy:** `GET`, `EXISTS` and `TTL` treat an expired key as missing and remove it.
- **Background:** a scheduled task removes expired keys every 5 seconds, including keys nobody reads.

Cleanup uses `map.remove(key, entry)`, so a newer value saved by another client is not removed by mistake.

### Persistence
`SAVE` writes each live key to `dump.tmp` and then renames it to `dump.txt`, so a partly written file does not replace the last good snapshot. Each line stores the absolute expiry time, key and value, separated by tabs. Time spent while the server is off therefore counts toward the TTL.

## Limitations

- Keys and values cannot contain spaces.
- Only 10 clients are served at once. Others wait until one disconnects.
- There is no authentication or encryption, so the server accepts local connections only.
- Changes made after the last save are lost if the process is killed abruptly.
- A snapshot taken while clients are writing may not reflect one exact moment.
- `GET` followed by `DEL` is not atomic, so it is not safe for one-time passwords on its own.

## Possible improvements

- An atomic `GETDEL` command
- Values containing spaces
- Authentication
- Automated tests
- Periodic automatic saving
