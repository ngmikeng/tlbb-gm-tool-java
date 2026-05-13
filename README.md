# TlbbGmToolJava

A Java Swing port of (TlbbGmTool)[https://github.com/liuguangw/TlbbGmTool] —  Built with Java 17, Gradle, and FlatLaf for a modern desktop UI.

**Disclaimer**: This tool is provided for educational only. The authors are not responsible for any misuse or data loss caused by this software.

---

## Features

- **Server Management** — Add, edit, and delete game server connection profiles (persisted to `config/servers.xml`)
- **Account Management** — Search, create, edit, and delete player accounts with MD5 password hashing
- **Role Management** — Search characters, edit stats (HP, MP, EXP, gold, faction, attributes, etc.), ban/unban
- **Inner Arts (XinFa)** — View and edit inner art levels per character
- **Pets** — View, edit attributes, and delete pets per character
- **Item Bags** — Browse Items, Materials, and Quest Items bags per character (editing deferred to Phase 2)
- **About** — Application info with usage guide

---

## Requirements

| Dependency | Version |
|---|---|
| Java (JDK) | 17 |
| Gradle | 8.7 (via wrapper) |
| FlatLaf | 3.4.1 |
| MySQL Connector/J | 8.4.0 |

---

## Build & Run

> **Windows** — Set `JAVA_HOME` before running the Gradle wrapper:

```powershell
$env:JAVA_HOME = "C:\path\to\jdk-17"
```

### Run directly

```powershell
.\gradlew.bat run
```

### Build a fat JAR

```powershell
.\gradlew.bat shadowJar
```

The output JAR will be at `build/libs/TlbbGmToolJava-1.0.0-all.jar`.

### Run the fat JAR

```powershell
java -jar build\libs\TlbbGmToolJava-1.0.0-all.jar
```

> **Note:** The application looks for `config/servers.xml` relative to the working directory. Run the JAR from the project root so the config folder is found correctly.

---

## Project Structure

```
TlbbGmToolJava/
├── config/
│   └── servers.xml              # Server connection profiles (user-editable)
├── src/main/
│   ├── java/com/tlbbgmtool/
│   │   ├── Main.java            # Entry point
│   │   ├── common/              # Shared utilities & enums
│   │   │   ├── ComboBoxNode.java
│   │   │   ├── DbConnection.java
│   │   │   ├── DbStringService.java
│   │   │   ├── ServerType.java
│   │   │   └── SharedData.java
│   │   ├── model/               # Data model classes
│   │   │   ├── BagType.java
│   │   │   ├── GameServer.java
│   │   │   ├── ItemLog.java
│   │   │   ├── PetLog.java
│   │   │   ├── Role.java
│   │   │   ├── UserAccount.java
│   │   │   └── XinFaLog.java
│   │   ├── service/             # Database & config services
│   │   │   ├── AccountDbService.java
│   │   │   ├── CommonConfigService.java
│   │   │   ├── RoleDbService.java
│   │   │   └── ServerService.java
│   │   └── ui/                  # Swing UI
│   │       ├── MainFrame.java
│   │       ├── UiUtils.java
│   │       ├── about/
│   │       ├── account/
│   │       ├── item/
│   │       ├── pet/
│   │       ├── role/
│   │       ├── server/
│   │       └── xinfa/
│   └── resources/
│       └── config/
│           └── common.xml       # Faction names & attribute definitions
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Configuration

### Server Profiles — `config/servers.xml`

Managed through the application UI (Menu → Server Management). The file is created automatically if it does not exist. Each `<server>` entry supports:

| Field | Description |
|---|---|
| `name` | Display name for the server |
| `host` | MySQL host |
| `port` | MySQL port (default: 3306) |
| `accountdb` | Account database name (default: `web`) |
| `gamedb` | Game database name (default: `tlbbdb`) |
| `user` | MySQL username |
| `password` | MySQL password |
| `disablessl` | Disable SSL verification (`true`/`false`) |
| `type` | Server type: `0` = Classic, `1` = Legacy (HuaiJiu) |
| `clientpath` | Optional path to game client folder |

### Common Config — `src/main/resources/config/common.xml`

Bundled inside the JAR. Defines faction names (menpai) and equipment attribute labels (attr1, attr2).

---

## Database Notes

- The MySQL database is expected to use **GB18030** encoding stored as **latin1/ISO-8859-1** bytes (standard TLBB server setup).
- The JDBC connection is configured with `characterEncoding=ISO-8859-1` and `DbStringService` handles the conversion between display text (GB18030) and stored bytes.
- Main tables used: `account`, `t_char`, `t_xinfa`, `t_pet`, `t_iteminfo`.

---

## Roadmap

### Phase 1 (current)
- [x] Full UI/UX structure
- [x] Server connection management
- [x] Account management (CRUD)
- [x] Role management (search + stat editor + ban/unban)
- [x] Inner Arts level editing
- [x] Pet attribute editing
- [x] Item bag display

### Phase 2 (planned)
- [ ] Item binary PData parsing (equipment, gems, common items)
- [ ] Full item editors (equip attributes, gem sockets, etc.)
- [ ] Item issuing (Issue Equipment / Gem / Item)
- [ ] AXP/DBC file parsing for item name resolution
- [ ] Dark weapon editor
- [ ] Pet skill editor

---

## License

MIT
