# Several game servers

One authentication server can list any number of game servers (for example a live server and a test server).
Each game server runs in its own process, with its own configuration, and connects to the **bus** of the authentication server.

## Overview

```
                         ┌──────────────────────────────────────┐
  Dofus client ──4444──> │ Process A                            │
                         │   authentication server              │
  Dofus client ──5555──> │   game server 1 (local, no bus)      │
                         │   bus  (bus.ip:bus.port, e.g. 4445)  │
                         └──────────────────▲───────────────────┘
                                            │ realm.host:realm.port
                                            │ (authenticated with the shared key)
                         ┌──────────────────┴───────────────────┐
  Dofus client ──5556──> │ Process B                            │
                         │   game server 2  (realm.remote=true) │
                         └──────────────────────────────────────┘
```

All the processes use the same database: the accounts are shared, and the characters are separated by server id.

### What happens when a player logs in

1. The client connects to the authentication server and gets the list of the servers.
2. A remote game server is listed once it is connected to the bus. When it connects, it declares its **id**, its **port** (`server.port`) and its **IP** (`server.ip`).
3. The player selects a server: the authentication server asks this game server for a login ticket, sends to the client the declared `server.ip:server.port` and the ticket, then **closes the connection**.
4. The client connects by itself to `server.ip:server.port`.

Step 4 does not involve the authentication server at all: if the declared address cannot be reached by the client, the client is disconnected and no server logs anything.

## Configuration

### Authentication server process (`[realm]` section)

| Option | Environment variable | Default | Description |
|---|---|---|---|
| `enabled` | `REALM_ENABLED` | `true` | Run the authentication server in this process |
| `bus.enabled` | `REALM_BUS_ENABLED` | `false` | Open the bus for the game servers of other processes |
| `bus.ip` | `REALM_BUS_IP` | `127.0.0.1` | Listened address. Use `0.0.0.0` when the game servers are on other machines or containers |
| `bus.port` | `REALM_BUS_PORT` | `4445` | Listened port |
| `bus.key` | `REALM_BUS_KEY` | | Shared secret (see below). Required to enable the bus |
| `bus.timeout` | | `5s` | Maximum time to wait for a response of a game server |

### Remote game server process

| Section | Option | Environment variable | Default | Description |
|---|---|---|---|---|
| `[realm]` | `enabled` | `REALM_ENABLED` | `true` | Set to `false`: no authentication server in this process |
| `[game]` | `id` | `GAME_SERVER_ID` | `1` | Server id. Must exist in the client langs (the name displayed by the client comes from the langs), and be unique |
| `[game]` | `realm.remote` | `REALM_REMOTE` | `false` | Set to `true`: connect to the bus of another process |
| `[game]` | `realm.host` | `REALM_BUS_HOST` | `127.0.0.1` | Address of the bus, **as seen from this process** |
| `[game]` | `realm.port` | `REALM_BUS_PORT` | `4445` | Port of the bus |
| `[game]` | `realm.key` | `REALM_BUS_KEY` | | Shared secret, same value as `bus.key` |
| `[game]` | `realm.reconnectDelay` | | `5s` | Delay before a new connection attempt to the bus |
| `[game]` | `server.port` | `GAME_PORT` | `5555` | Listened port, unique per game server on a machine |
| `[game]` | `server.ip` | `GAME_HOST` | `127.0.0.1` | Address sent to the clients, **as seen from the clients** |

The environment variables are those used by `config.ini.dist`. A value written in a config file replaces the variable: write `server.ip = ${GAME_HOST:-127.0.0.1}` to keep using it.

Each process takes its configuration file as argument, and its log folder with `-Daraknemu.logs` (default `logs`):

```
java -Daraknemu.logs=logs/test -jar araknemu.jar config-test.ini
```

### Data shared between the servers

- A second game server with the same id is refused while the first one is connected.
- The `game` database connection of all the game servers uses the database of the authentication server: the accounts are shared, and the players, banks, guilds... are separated by server id.
- The world data (maps, items, monsters, NPCs...) are shared by default. A game server can read them from another database with a `world` connection in its `[database]` section, to test new data without changing the live server.

### The bus key

- One secret value, **identical** on both sides: `bus.key` on the authentication server, `realm.key` on each game server.
- It never travels on the network: the authentication server sends a random challenge, and the game server answers with its HMAC-SHA256 signed with the key.
- Use a long random value, for example `openssl rand -hex 32`. Restart all the processes when it changes.
- The game server running in the same process as the authentication server does not use the bus, nor the key.

### The three addresses

They are often confused:

| Address | Used by | Must be reachable from |
|---|---|---|
| `bus.ip` | the authentication server, to listen | (listening address) |
| `realm.host` | the remote game server, to join the bus | the game server process |
| `server.ip` | the **client**, to join the game server | the players' computers |

- `127.0.0.1` always means "this machine", or "this container" with Docker.
- The bus port should not be reachable from the Internet: only the game server ports and the authentication port are public.

## Docker

All the game servers can use the same image, with one service per game server.

- The authentication service sets `REALM_BUS_ENABLED=true` and `REALM_BUS_IP=0.0.0.0`: each container has its own address.
- The other services set `realm.host` (or `REALM_BUS_HOST`) to the **name of the authentication service**, resolved by Docker.
- Each game server publishes its own port (`"5556:5556"`), and has its own log volume (`./logs/test:/srv/logs`).
- The bus port is not published.

Example of a second game server, next to the `araknemu` service of `docker-compose.yaml`, which must also set `image: araknemu:local`:

```yaml
  araknemu-test:
    image: araknemu:local
    env_file:
      - .env
    environment:
      REALM_ENABLED: "false"
      REALM_REMOTE: "true"
      REALM_BUS_HOST: araknemu
      GAME_SERVER_ID: "2"
      GAME_PORT: "5556"
    ports:
      - "5556:5556"
    volumes:
      - ./logs/test:/srv/logs
      - ./scripts:/srv/scripts
    depends_on:
      - araknemu
```

To keep `docker-compose.yaml` unchanged (and avoid conflicts when pulling the sources), put a custom setup into `docker-compose.local.yaml`, ignored by git, and add `COMPOSE_FILE=docker-compose.local.yaml` to `.env`: `docker compose` then uses only this file.

## Common errors

| Symptom | Cause and fix |
|---|---|
| `The bus key must be configured ([realm] bus.key) to enable the bus` | `bus.enabled` is true but the key is empty: set `bus.key` / `REALM_BUS_KEY` |
| `The bus key must be configured ([game] realm.key) to connect to the authentication server` | The game server has no key: set `realm.key` / `REALM_BUS_KEY`. With Docker, check that the variable is given to this container (`docker compose exec <service> env`) |
| `Cannot connect to the authentication server …, retry in 5s` (repeated) | The bus cannot be reached: wrong `realm.host` or `realm.port`, bus not enabled, or `bus.ip` still `127.0.0.1` while the game server runs on another machine or container |
| `Refused by the authentication server : bad key` | `realm.key` differs from `bus.key` |
| `Refused by the authentication server : server N is already connected` | Two game servers use the same `id` |
| `Cannot start the bus on …` | The bus port is already used, or `bus.ip` is not an address of the machine |
| The client displays an unexpected server name | The name comes from the client langs: check the `id` really used by the process (the config file actually loaded, a variable overriding it…) |
| The server is listed, but the client is disconnected after selecting it, with nothing in the logs | The client cannot reach `server.ip:server.port`: `server.ip` left to `127.0.0.1`, port not open in the firewall, or not forwarded by the router. A public IP may also not work from the local network of the server (no NAT loopback on the router): use the local IP there |
| Does the client reach the game server? | With the connection traces enabled, the `trace.log` of the game server shows "Session opened". From Windows: `Test-NetConnection <server.ip> -Port <server.port>` |
| `Game server N has not responded to the request …` | The game server is connected but too slow or blocked: check its logs, or raise `bus.timeout` |
