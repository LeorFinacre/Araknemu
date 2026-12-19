# Installation

- [Local](#local)
- [Docker](#docker)
- [Docker-compose](#docker-compose)
- [Environment variables](#environment-variables)
- [Several game servers](#several-game-servers)

The server only comes with the database structure (`resources/db/000-init_mysql.sql`): the game data (maps, items, monsters, NPCs...)
must come from an existing database, or be extracted from the Dofus lang files and maps.

## Local

These steps set up a development environment, not a production one.

Prerequisites:

- Java JDK 8 or later. With Java 24 or later, add `--sun-misc-unsafe-memory-access=allow` to the `java` command to hide the Netty warning about `sun.misc.Unsafe`
- Maven
- Git
- MySQL or MariaDB

Steps:

1. Get the code
    ```
    git clone https://github.com/LeorFinacre/Araknemu.git
    cd Araknemu
    ```
2. Build the jar
    ```
    mvn package -DskipTests=true
    ```
3. Create the database structure
    ```
    mysql -u <user> -p <database_name> < resources/db/000-init_mysql.sql
    ```
4. Copy the configuration, then edit `config.ini`
    ```
    cp config.ini.dist config.ini
    ```
5. Start the database, then the server, from the folder containing `config.ini`
    ```
    java -jar target/araknemu-0.6.0-jar-with-dependencies.jar
    ```

Another configuration file can be given as argument: `java -jar araknemu.jar config-test.ini`.

## Docker

The Dockerfile is a multi-stage build: the first stage builds the server, the second one runs it.

1. Build the image
    ```
    docker build --target production -t araknemu .
    ```
2. Create the database structure
    ```
    mysql -u <user> -p <database_name> < resources/db/000-init_mysql.sql
    ```
3. Run the server, configured with the [environment variables](#environment-variables)
    ```
    docker run -p 5555:5555 -p 4444:4444 -e GAME_HOST=172.17.0.1 -e DB_HOST=172.17.0.1 -e DB_PASSWORD=araknemu -v './logs:/srv/logs' araknemu
    ```

When the environment variables are not enough, mount a custom `config.ini` (copied from `config.ini.dist`) on `/srv/config.ini`:

```
docker run -v './config.ini:/srv/config.ini' [...] araknemu
```

## Docker-compose

The provided `docker-compose.yaml` runs the server with a MariaDB database.

1. Create a `.env` file with the configuration (see the [environment variables](#environment-variables))
    ```
    # Use the mariadb server from the db service
    DB_HOST=db

    # Any other environment variable
    GAME_HOST=myserver.example.com
    JAVA_MEMORY=1G
    ```
2. Build the server
    ```
    docker-compose build
    ```
3. Copy the SQL file of the game data into `resources/db/`. The structure is created by `000-init_mysql.sql`
4. Run the server. The first start can take some time, because of the database setup
    ```
    docker-compose up
    ```

Keep `docker-compose.yaml` unchanged: put a custom setup (ports, volumes, several game servers...) into `docker-compose.local.yaml`,
which is ignored by git, and select it with `COMPOSE_FILE=docker-compose.local.yaml` in `.env`.

## Environment variables

Values `1`, `true`, `yes` and `on` enable a boolean option.

| Variable | Description | Default |
|---|---|---|
| `AUTH_PORT` | The port used by the login server. This port should be exposed using `-p` option. | `4444` |
| `CLIENT_VERSION` | The required client version. | `1.29.1` |
| `PASSWORD_HASH` | List of available password hash algorithms, separated by a coma. The first of the list will be used for re-hash the password, so make sure to define the best algorithm at first position. Available values : `argon2`, `plain`. | `argon2, plain` |
| `DB_TYPE` | Database driver to use. Available types : `mysql`, `sqlite`. | `mysql` |
| `DB_HOST` | Database host name (only mysql). You can set a custom port by suffixing it by `:[port]`. If you want to use your locale database, you can set it to `172.17.0.1`. | `127.0.0.1` |
| `DB_USER` | Database username (only mysql). | `araknemu` |
| `DB_PASSWORD` | Database password (only mysql). | empty |
| `DB_NAME` | Database name in case of mysql, of the file path in case of sqlite. Don't forget to declare a volume if you use sqlite driver (e.g. `-v araknemu.db:/srv/araknemu.db`). | mysql: `araknemu` sqlite: `araknemu.db` |
| `DB_POOL_SIZE` | Number of opened connections. Increase this value if the message "Pool is empty" occurs too often on logs. | `8` |
| `GAME_PORT` | The port used by the game server. This port should be exposed using `-p` option. | `5555` |
| `GAME_HOST` | The public host name of the game server. This host must be accessible from internet if you want to open your server to users. | `127.0.0.1` |
| `TIMEZONE` | Timezone used for in game clock and database times. See: https://docs.oracle.com/middleware/12211/wcs/tag-ref/MISC/TimeZones.html | `Europe/Paris` |
| `GAME_SERVER_ID` | The server id to launch. The server must be present in langs, and should be available for the target community. Data are not shared between 2 servers, so if you change the server ID, data will not be present. | `1` (Jiva) |
| `ACTIVITY_THREADS` | Number of threads to launch for run "activities" (e.g. moving monsters, respawn...). Increase this value only if the respawn is to slow. | `1` |
| `RESPAWN_SPEED_FACTOR` | Divide the respawn time of monster groups defined in database. For example, if the monster group is defined to respawn after 1 minute, with a factor of 2, it will respawn after 30 seconds. | `1` |
| `FIGHT_THREADS` | Number of threads used to execute fight actions and AI. The minimal value should be 2. A good value may be around 1 thread per 100 active fights. | `4` |
| `RATE_XP` | The experience gain multiplier. The value should be a positive decimal number. | `1.0` |
| `RATE_DROP` | The object drop multiplier. The value should be a positive decimal number. This value will modify the object drop chance, but not the maximum dropped items per monster nor minimal discernment requirement. | `1.0` |
| `RATE_CAPTURE` | The mount capture multiplier. The value should be a positive decimal number. This value multiplies the capture chance of the capture nets, limited to 100%. | `1.0` |
| `RATE_GESTATION` | The mount gestation speed multiplier. The value should be a positive decimal number. The gestation duration is divided by this value : use 60 to change the hours to minutes. | `1.0` |
| `RATE_JOB_XP` | The job experience multiplier, applied on the harvest and craft experience. The value should be a positive decimal number. | `1.0` |
| `RATE_QUEST_XP` | The experience multiplier of the quest rewards. The value should be a positive decimal number. | `1.0` |
| `TRACE_CONNECTION` | Enable the connection traces (sessions opened and closed, players entering the game) into `logs/trace.log`. Values `1`, `true`, `yes`, `on` will enable it. | `true` |
| `TRACE_CHARACTER` | Enable the character traces (creation, deletion and level up) into `logs/trace.log`. | `true` |
| `TRACE_FIGHT` | Enable the fight traces (creation, start, end and cancellation) into `logs/trace.log`. | `true` |
| `TRACE_EXCHANGE` | Enable the exchange traces (accepted exchanges with players and NPCs, NPC stores and merchants purchases and sales) into `logs/trace.log`. | `true` |
| `TRACE_MARKETPLACE` | Enable the marketplace traces (items put on sale, taken back and bought) into `logs/trace.log`. | `true` |
| `TRACE_SERVER` | Enable the server traces (start, stop, save, scheduled shutdown) into `logs/trace.log`. | `true` |
| `TRACE_MAP` | Enable the traces of the map changes of the players into `logs/trace.log` (verbose). | `false` |
| `TRACE_PACKETS` | Enable the traces of all the received and sent packets into `logs/trace.log` (very verbose). | `false` |
| `AI_SCRIPT_PATH` | The path where AI scripts are stored. This path must be relative to the docker image. If you want to define custom scripts, don't forget to declare a volume (e.g. `-v ./scripts:/srv/scripts`). If the path doesn't exists yet, it will be ignored. | `scripts/ai` |
| `PRELOAD` | Enable data preloading or not. Values `1`, `true`, `yes`, `on` will enable preloading. Any other values will disable it. Disable preloading allows faster startup, and lower memory usage, but adds some performance penalty. It's advisable to enable it on production with long uptime, and disable it if the server is restarted regularly. | `true` |
| `ADMIN_COMMAND_SCRIPT_PATH` | Base path for admin command scripts. The following sub-directories should be used to declare commands on the respective scope : `account`, `player`, `debug`, `server`. Don't forget to declare a volume (e.g. `-v ./scripts:/srv/scripts`). If the path doesn't exists yet, it will be ignored. | `scripts/commands` |
| `JAVA_MEMORY` | Define the heap memory used by java (same amount is used for start and max memory). If you set to empty value, the memory will be allocated dynamically. This value is a number followed by a letter to define the unit (i.e. `M` for megabyte, `G` for gigabyte). High value will reduce the GC usage and improve performance, but GC pause time can be higher. Note: this is the heap size, not the actual allocated memory by java. The actual memory will be around 1.5 to 2 times the value of the heap size (for example, `512m` will takes around 800 MB of memory). | `512m` |
| `JAVA_GC` | Use a custom garbage collector algorithm. Available values (not exhaustive) `G1GC`, `ZGC`. `G1GC` seems to works well, even with low heap size (most of the pause time is less than 10ms), but non-predictable pause time may cause random lags. `ZGC` will minimize pause time (most are less than 1ms), but use more memory, and quickly trigger out of memory with low heap size. | `G1GC` |
| `JAVA_GC_LOG` | If set to `1`, will enable GC logs into `/srv/logs/gc-*.log`. Don't forget to declare a volume on logs (e.g. `-v ./logs:/srv/logs`). | none (disabled) |
| `JAVA_OPTS` | Custom java options. | none |

## Several game servers

One authentication server can list any number of game servers, like a live server and several test servers.
The configuration, the Docker setup and the common errors are described in [Several game servers](multi-server.md).
