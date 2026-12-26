# Contributing

Thank you for your interest in the emulator! This page explains how to set up the project, the rules the code must
follow, and how to propose a change.

Before writing code, read the [architecture page](doc/architecture.md): it describes how the emulator is organised,
what each package does, and the usual procedures (adding an entity, a packet, a spell effect...).

## Setting up

You need:

- a **JDK 17** or later;
- **Maven**;
- **MySQL** or **MariaDB**, only to run the server (the tests use SQLite).

```
git clone https://github.com/LeorFinacre/Araknemu.git
cd Araknemu
mvn package -DskipTests=true
```

To run the server, see the [installation page](doc/installation.md).

## Building and testing

| Command                                       | What it does                                                                  |
|-----------------------------------------------|-------------------------------------------------------------------------------|
| `mvn compile`                                 | Compiles with the Checker Framework (nullness and index checks, active on JDK 17+) |
| `mvn test -P '!checkerframework'`             | Runs the tests, without the Checker Framework (faster)                        |
| `mvn test -P '!checkerframework' -Dtest=PrisonServiceTest` | Runs one test class                                              |
| `mvn verify -P '!checkerframework'`           | Tests, coverage report (JaCoCo) and Checkstyle: what the CI runs              |
| `mvn checkstyle:check`                        | Checkstyle only                                                               |

The full test suite is long: during development, run the tests of the classes you changed, then the full suite
before opening a pull request. A few tests need a MySQL database (the CI creates one): they can fail locally
without it.

A change is ready when:

- `mvn compile` succeeds: the **Checker Framework** reports no error;
- **Checkstyle** reports no violation;
- all the **tests** pass, and the new code is covered by tests.

## Code rules

### Design

- Follow the layers described in the [architecture page](doc/architecture.md): handlers call services, services and
  domain objects hold the rules, repositories access the database, listeners synchronise the client.
- Packets are always objects of a `network...out` package, never strings.
- SQL queries are always prepared: never concatenate a value into a query.
- A service depends on its own domain. Domains communicate with events.
- Make the behaviour configurable (`GameConfiguration` and `config.ini.dist`) when it makes sense, with the value of
  the official game as default.
- Do not add a method, a parameter or an option "just in case": only what is used.
- The client data is the reference for the game rules and texts (messages sent with `Im` packets, dialogs...). Use
  external sources only when the client does not tell.

### Style

The style is checked by Checkstyle (`checkstyle.xml`). The main rules:

- each file starts with the licence header (`java.header`), with the copyright of the author of the file;
- classes are `final` unless they are designed for extension; local variables are `final`;
- public methods have a Javadoc;
- no star import, no static import in the main code;
- 4 spaces indentation, no tabs;
- methods stay simple: cyclomatic complexity of 10 at most, 30 methods by class at most, short lambdas and anonymous
  classes (extract a named class when they grow).

### Nullness

The main code is checked by the Checker Framework. Mark the values which may be null with `@Nullable`, and handle
them. Use `@SuppressWarnings` only when the checker cannot follow the code, with a comment explaining why.

### Tests

All added or changed code must be tested. The test classes mirror the main classes (`FooService` → `FooServiceTest`).
Use the test framework described in the [architecture page](doc/architecture.md#tests): `GameBaseCase`,
`FightBaseCase`, `GameDataSet`... Test the error cases too, not only the nominal one.

## Database and game data

- A new table or column goes in the entity, its repository (with `initialize()` for the tests on SQLite), and in the
  installation schema `resources/db/000-init_mysql.sql`.
- The game data (maps, items, monsters, dialogs...) are not provided with the emulator. When a feature needs data,
  describe in the pull request the rows to add, or provide an SQL script with its rollback.
- Never change the structure of an existing column without a migration path for the existing databases.

## Documentation

Update the documentation with the code:

| Page                                     | Update it when you...                                                     |
|------------------------------------------|---------------------------------------------------------------------------|
| [Features](doc/features.md)              | add or change a feature                                                   |
| [Data reference](doc/data-reference.md)  | add a condition, a dialog action, a map trigger, a column or an admin command |
| [Roadmap](doc/roadmap.md)                | finish a roadmap item, or leave something for later                       |
| [Architecture](doc/architecture.md)      | change the organisation of the code                                       |
| `config.ini.dist`                        | add a configuration option                                                |

The [changelog](CHANGELOG.md) is written at each release.

## Proposing a change

1. Create a branch from `master`: `feat/<name>` for a feature, `fix/<name>` for a bug fix.
2. Make small commits, one change by commit, with a message following the
   [Conventional Commits](https://www.conventionalcommits.org/) style: `type(scope): description`.
   - Types: `feat`, `fix`, `test`, `docs`, `refactor`, `chore`.
   - The scope is the domain: `quest`, `fight`, `alignment`, `craft`...
   - The description says what the change does for the game, e.g.
     `feat(quest): map trigger validating a quest objective when the player stops on the cell`.
3. Check that the build passes (Checker Framework, Checkstyle, tests).
4. Open a pull request explaining what changes in the game, how you tested it (including in game), and the data
   needed if any.

## Licence

By contributing, you agree that your contributions are licensed under the LGPLv3, like the rest of the project
(see [COPYING](COPYING) and [COPYING.LESSER](COPYING.LESSER)).
