## Plan: TlbbGmTool — Architecture Docs + Java Swing Port

**TL;DR:** Document the existing C# WPF MVVM app's structure, then port it to a Java 17 Swing app (Gradle + FlatLaf) with matching UI/UX and all Chinese text translated to English. Phase 1 includes full UI scaffolding, DB connectivity, and Account/Role SQL operations — but excludes AXP/DBC binary parsing and item PData encode/decode (deferred to Phase 2).

---

### Phase A — Documentation

**Step 1.** Create `TlbbGmTool/docs/architecture.md` covering:
- Solution structure (projects: TlbbGmTool, axp, dbc, TxtViewer)
- Layer breakdown: Common → Models → Services → ViewModels → Views
- MVVM implementation details (`NotifyBase`, `ViewModelBase`, `Command`)
- Navigation tree (MainWindow → Tabs → Dialogs)
- Data flow diagram (startup, connect-to-server, role management)
- Configuration files (`common.xml`, `servers.xml`)
- Sub-libraries (AXP archive format, DBC file format)
- `SharedData` global cache and its lifecycle
- Server type variants (`Common` vs `HuaiJiu`) and their impact on binary layouts

**Step 2.** Create `TlbbGmTool/docs/ui-ux.md` covering:
- Every window/page/dialog with its purpose, size, and layout
- All form fields with Chinese label → English translation
- Chinese faction names, attribute names, status values with English equivalents
- Full Chinese→English translation table

---

### Phase B — Java Swing App (Phase 1)

**Project location:** `c:\Users\rnnre\DEV_TLBB\TlbbGmToolJava\`  
**Stack:** Java 17, Gradle Kotlin DSL (`build.gradle.kts`), FlatLaf 3.x, MySQL Connector/J 8.x, JDK XML parsing

#### Project Structure

```
TlbbGmToolJava/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/wrapper/
└── src/main/
    ├── java/com/tlbbgmtool/
    │   ├── Main.java                     # Entry point, sets FlatLaf L&F
    │   ├── common/
    │   │   ├── AppException.java
    │   │   ├── ComboBoxNode.java          # Generic <T> label+value pair
    │   │   ├── DbConnection.java          # MySQL wrap with account/game DB switching
    │   │   ├── ServerType.java            # enum Common / HuaiJiu
    │   │   └── SharedData.java            # Global static maps (Menpai, Attrs)
    │   ├── model/
    │   │   ├── GameServer.java
    │   │   ├── UserAccount.java
    │   │   ├── Role.java
    │   │   ├── ItemLog.java               # Shell, PData as byte[] only
    │   │   ├── PetLog.java
    │   │   ├── XinFaLog.java
    │   │   └── BagType.java               # enum
    │   ├── service/
    │   │   ├── ServerService.java         # Read/write servers.xml
    │   │   ├── CommonConfigService.java   # Read common.xml → SharedData
    │   │   ├── DbStringService.java       # GB18030↔ISO-8859-1 bridge
    │   │   ├── AccountDbService.java      # Account CRUD SQL
    │   │   └── RoleDbService.java         # Role list/ban/edit SQL
    │   └── ui/
    │       ├── MainFrame.java             # 800×480, MenuBar + toolbar + JTabbedPane
    │       ├── about/AboutDialog.java
    │       ├── server/
    │       │   ├── ServerListDialog.java
    │       │   └── ServerEditorDialog.java
    │       ├── account/
    │       │   ├── AccountListPanel.java
    │       │   ├── AccountEditorDialog.java
    │       │   └── HashToolDialog.java
    │       ├── role/
    │       │   ├── RoleListPanel.java
    │       │   ├── RoleWindow.java        # Secondary 800×480 window, 6 tabs
    │       │   └── RoleEditorPanel.java
    │       ├── item/
    │       │   ├── BagItemListPanel.java  # Display only in Phase 1
    │       │   ├── EquipEditorDialog.java # Shell layout, no PData
    │       │   ├── GemEditorDialog.java
    │       │   ├── CommonItemEditorDialog.java
    │       │   └── ItemSelectorDialog.java
    │       ├── pet/
    │       │   ├── PetListPanel.java
    │       │   └── PetEditorDialog.java
    │       └── xinfa/
    │           ├── XinFaListPanel.java
    │           └── XinFaEditorDialog.java
    └── resources/
        └── config/
            ├── common.xml               # Copy from C# project, translate labels
            └── servers.xml              # Copy template
```

#### Implementation Steps

**Step 3.** Gradle project scaffold — `settings.gradle.kts`, `build.gradle.kts` with FlatLaf + MySQL Connector/J dependencies, Java 17 toolchain, fat-jar task (`shadowJar` or application plugin)

**Step 4.** Core infrastructure (*parallel*):
- `Main.java`: `SwingUtilities.invokeLater`, FlatLightLaf install, `MainFrame` launch
- `common/` classes: `ServerType`, `ComboBoxNode`, `SharedData`, `DbStringService`, `DbConnection`
- `model/` POJOs: `GameServer`, `UserAccount`, `Role`, `PetLog`, `XinFaLog`, `ItemLog` (basic), `BagType`

**Step 5.** Config services (*depends on Step 4*):
- `ServerService`: JAXP DOM parsing of `servers.xml`, read/write `GameServer` list
- `CommonConfigService`: parse `common.xml` → populate `SharedData.menpaiMap`, `attr0Map`, `attr1Map`

**Step 6.** `MainFrame` shell (*depends on Step 4*):
- `JMenuBar`: Menu (Server Management | Exit), Help (About)
- Toolbar row: Server `JComboBox`, Connect `JButton`, Disconnect `JButton`
- `JTabbedPane`: Account Management tab + Role Management tab (disabled initially)
- Connect/Disconnect logic wired to `DbConnection.open/close`; enables tabs on success

**Step 7.** Server management (*depends on Steps 5, 6*):
- `ServerListDialog`: `JTable` of servers, Add/Edit/Delete buttons; saves via `ServerService`
- `ServerEditorDialog`: form for all `GameServer` fields, server type `JComboBox`, client path `JTextField`

**Step 8.** Account management (*depends on Step 6*):
- `AccountDbService`: `SELECT`/`INSERT`/`UPDATE`/`DELETE` on account DB `web.account` table; use `DbStringService` for encoding
- `AccountListPanel`: search bar + `JTable` (ID, Name, Password masked, Email, Points, Status) + Add/Edit/Delete
- `AccountEditorDialog`: form with all account fields + Encryption Tool button
- `HashToolDialog`: plaintext → MD5 hash live display

**Step 9.** Role management (*depends on Step 6*):
- `RoleDbService`: search roles by name/account in `t_char`; ban/unban (update lock field); update role stats
- `RoleListPanel`: dual search bar + `JTable` (Char ID, Name, Account, Faction, Level, Yuan Bao) + Edit/Ban/Unban
- `RoleWindow`: secondary `JFrame` with `JTabbedPane` (6 tabs)
- `RoleEditorPanel`: full stats form matching C# layout — use `GridBagLayout`; Save calls `RoleDbService.updateRole()`

**Step 10.** XinFa (*depends on Step 9, parallel with Steps 11-12*):
- `XinFaListPanel`: `JTable` of xinfa entries (ID, Name, Level) + Edit button
- `XinFaEditorDialog`: ID (readonly), Name (readonly), Level field + Save

**Step 11.** Pet management (*parallel with Step 10*):
- `PetListPanel`: `JTable` (ID, Name, Level, Required Level) + Edit/Delete
- `PetEditorDialog`: full stat form — 4-column grid matching C# layout + Save

**Step 12.** Item bag display (*parallel with Steps 10-11*):
- `BagItemListPanel`: `JTable` (Slot, Item ID, Name, Level, Count) + placeholder Add/Edit/Delete buttons
- Item editor dialogs as UI shells (layout only, no PData encode/decode logic yet)

**Step 13.** `AboutDialog`: version info, disclaimer (translated to English), GitHub link as `JLabel` with `Desktop.browse()`

**Step 14.** Resource files:
- Copy and translate `common.xml` (faction names → English, keep IDs)
- Template `servers.xml`
- Any app icons (copy from images)

---

### Phase 2 Scope (Deferred)

- Port axp → `com.tlbbgmtool.axp` (AXP archive reader in Java)
- Port dbc → `com.tlbbgmtool.dbc` (binary/text DBC parser in Java)
- `AxpService`: load game client data on connect
- `EquipDataService`, `GemDataService`, `GemDataService`, `CommonItemDataService`, `DarkDataService` — full binary PData encode/decode
- Full item editors (equip attributes, gem slots, dark weapon, store map)
- Item issuing with `ItemSelectorDialog` driven by real DBC data
- Pet skill editor driven by real skill data
- TxtViewer equivalent standalone utility

---

### Relevant Files

- MainWindow.xaml — main layout reference
- MainWindow.xaml.cs — connection lifecycle
- MainWindowViewModel.cs — startup orchestration
- DbConnection.cs — DB connection pattern to port
- ServerService.cs — XML config read/write
- DbStringService.cs — encoding bridge
- common.xml — static config to port
- servers.xml — server config template

---

### Verification

1. `./gradlew run` launches the app; FlatLaf styling is visible
2. Adding a server in Server Management persists to `servers.xml` and reloads correctly
3. Connecting to a MySQL instance populates the server ComboBox and enables tabs
4. Account list search returns results; add/edit/delete round-trips correctly
5. Role list search works; role editor saves all stat changes to DB
6. XinFa level edit and Pet stat edit persist to DB
7. Item bag panels display items; editor shells open without errors
8. `./gradlew shadowJar` (or equivalent) produces a runnable fat JAR

---

### Decisions

- **Package name:** `com.tlbbgmtool`
- **Build DSL:** Kotlin DSL (`build.gradle.kts`) — modern standard
- **Item editors in Phase 1:** UI layout shells only — no binary PData logic; save button shows "Not yet implemented" toast
- **AXP/DBC:** Entirely deferred to Phase 2; `SharedData` item maps stay empty in Phase 1
- **No IoC container:** Match the C# app's simple direct-construction approach; pass dependencies via constructors
- **Thread model:** MySQL calls on background thread (`SwingWorker`), UI updates on EDT — mirrors C# `async/await` pattern