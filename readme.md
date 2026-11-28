<p align="center">
  <img src="docs/banner.png" alt="Bugémon creatures" width="100%">
</p>

<h1 align="center">Bugémon</h1>

<p align="center">
  A turn-based monster-battling game in Java/JavaFX, with a solo tower campaign and online multiplayer battles.<br>
  Built by a team of 10 students in the <i>Software Engineering & Project Management</i> course (INFO-F-307) at ULB, 2025–2026.
</p>

---

## About the game

You play a Bugémon trainer. Bugémons are creatures that fight in **1-vs-1 turn-based battles**, each with a type
(**Flora, Pyro, Aqua, Litho**), stats, attacks with special effects, and levels gained through experience.

- **Solo mode – Tower NO:** climb 8 floors (NO2 → NO9). Each floor has a master trainer who is harder than the last;
  beat them to unlock the next floor.
- **Multiplayer mode:** host or join a lobby, challenge other players and fight them in real time over the network.
- **Team management:** build and edit your team, create custom Bugémons, and choose your starter.
- **Bugédex:** a collection log of the Bugémons you have encountered.
- **Progression:** XP and level-ups, combat items, post-battle rewards and a skill tree.

🎬 **Demo video:** see [video.md](video.md)

## Tech stack

| Area | Tools |
|---|---|
| Language | Java 21 |
| UI | JavaFX 23 (FXML views + CSS) |
| Build | Maven (shaded executable JAR) |
| Data | JSON game data (Jackson, Gson, org.json) |
| Architecture | MVC + services/repositories, dependency injection with Google Guice |
| Networking | Client–server over TCP sockets with a JSON message protocol (see [`team/protocol-reseau.md`](team/protocol-reseau.md)) |
| Testing | JUnit 4, Mockito |
| Quality / CI | GitLab CI (originally), GitHub Actions, SonarQube |

## Project structure

```
src/main/java/ulb/
├── controllers/    # screen logic (combat, team, tower, bugedex, reward, skilltree, lobby…)
├── views/          # JavaFX views
├── models/         # game domain: bugemons, attacks, effects, damage, combat, tower, items…
├── services/       # game rules and use cases (combat, network, bugedex, skill tree…)
├── repositories/   # loading/saving JSON game data
├── network/        # client/server, message types, multiplayer combat
└── config/, utils/, exceptions/, annotations/
src/main/resources/ulb/
├── views/          # FXML layouts
├── stylesheets/    # CSS
└── assets/         # sprites + JSON data (bugemons, attacks, items, skill tree)
```

## How to build and run

**Requirements:** JDK 21 or newer, and Maven.

```bash
# compile
mvn clean compile

# run in development
mvn javafx:run

# run the tests
mvn test

# build the executable JAR (output in target/)
mvn package
```

**Run a pre-built JAR** (the versions from each iteration are in [`bin/`](bin/) and on the Releases page):

```bash
java -jar Bugemon-4.0.jar
```

On recent JDKs you can add these flags to silence JavaFX warnings:

```bash
java --enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow -jar Bugemon-4.0.jar
```

## How we worked

The project ran in **4 iterations** using an agile process: user stories with estimates and risk scores,
iteration planning, burndown charts and time tracking (see [`team/`](team/)). Every feature was built on a branch,
reviewed through merge requests, and checked by a CI pipeline that ran the test suite on each push.
Each iteration ended with a tagged release (`1.0` → `4.0`).

## My contributions (Sijan Regmi)

- **Combat engine:** built the first combat system (auto-combat, then player-controlled combat) with Firasse Turki,
  later refactored `CombatEngine` and the combat view, and documented and tested the combat classes.
- **Multiplayer combat:** implemented the `NetworkCombatEngine` that runs battles between two clients. I linked it to the
  combat controller and fixed the synchronisation bugs (attack effects, item use, Bugémon switches, players leaving or
  returning to the lobby).
- **Bugédex:** designed and implemented the Bugédex feature with Farrukh Akhmedov, including its tests and Javadoc.
- **Architecture:** introduced the services/repositories layer, which replaced the old parsers and made dependencies
  cleaner. I also added a logging utility in place of `System.out` calls.
- **Code quality:** fixed a large share of the SonarQube warnings across the codebase and kept the CI pipeline green.

## Team

Salah El Haouari · Firasse Turki · Hamza Haddad · Sijan Regmi · Farrukh Akhmedov ·
Ayman Saou · Safouane Abbit · Mohamadou Barry · David Copot · Elyas Kasmi

Course: INFO-F-307 *Génie logiciel et gestion de projets*, Université Libre de Bruxelles (2025–2026).
The game concept and specification were provided by the course staff.
