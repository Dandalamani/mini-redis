# Mini Redis

A multi-threaded in-memory key-value store in Core Java, with no external libraries.

## Features
- Commands: SET (with EX), GET, DEL, EXISTS, TTL, DBSIZE, SAVE, QUIT
- Lazy and background key expiration
- Multiple clients over TCP using a fixed thread pool
- Snapshot persistence to disk

## Architecture
    Client -> TcpServer -> ClientHandler -> CommandParser -> KeyValueStore
                                                              |-- ExpirationManager
                                                              |-- SnapshotManager

## Run
    javac *.java
    java Main      (server)
    java Client    (in another terminal)

## Limitations
- Keys and values cannot contain spaces
- At most 10 clients are served at once
- No authentication; accepts local connections only
- Writes made after the last save are lost if the process is killed abruptly