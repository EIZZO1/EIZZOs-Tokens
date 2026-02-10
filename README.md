# EIZZOs-Tokens

**Custom Economy System** with multiple token types, Vault integration, PlaceholderAPI support, and database-backed balance tracking.

---

## 🎯 Features

### 💎 Multiple Token Types
- **Unlimited Custom Currencies** - Create gems, credits, coins, or any token type
- **Unique Properties** - Each token has custom name, icon, and optional glow effect
- **Per-Player Balances** - Individual tracking for each player-token combination
- **Decimal Support** - Supports fractional amounts (e.g., 99.99 gems)

### 🔗 Integration
- **Vault Economy API** - Full Economy provider implementation for third-party plugins
- **PlaceholderAPI** - Display balances in scoreboards, chat, and other plugins
- **Database-Backed** - SQLite or MariaDB storage with connection pooling
- **Async Operations** - Non-blocking balance updates for smooth performance

### 🎨 Management
- **GUI-Based Admin Panel** - Create and edit token types visually
- **Command Interface** - Give, take, and check balances via commands
- **Chat Input System** - Edit token properties via chat (type "cancel" to abort)
- **Offline Support** - Manage balances for offline players via database

---

## 📝 Commands

| Command | Permission | Description |
|---------|-----------|-------------|
| `/tokens` | - | Open token viewer GUI (shows your balances) |
| `/tokens balance [id]` | - | Check your balance (all tokens or specific token) |
| `/tokens help` | - | Show help menu |
| `/tokens admin` | `eizzotokens.admin` | Open admin panel for managing token types |
| `/tokens give <player> <token_id> <amount>` | `eizzotokens.admin` | Give tokens to a player |
| `/tokens take <player> <token_id> <amount>` | `eizzotokens.admin` | Remove tokens from a player |

**Aliases:** `/token` (singular)

---

## 🔐 Permissions

| Permission | Description |
|-----------|-------------|
| `eizzotokens.admin` | Access to admin commands (give, take, admin menu) |

**Note:** Balance checking and viewing are public - no permission required.

---

## 🛠️ Configuration

### Main Config (`config.yml`)
```yaml
config-version: 1.1

database:
  type: "sqlite"              # Options: "sqlite" or "mariadb"
  host: "localhost"           # MariaDB host (ignored for SQLite)
  port: 3306                  # MariaDB port (ignored for SQLite)
  database: "eizzostokensdb"  # Database name (ignored for SQLite)
  username: "eizzostokens"    # MariaDB username (ignored for SQLite)
  password: ""                # MariaDB password (ignored for SQLite)
  pool-size: 10               # Connection pool size (MariaDB only)
```

### Database Storage
- **SQLite (default):** File stored at `plugins/EIZZOs-Tokens/tokens.db`
- **MariaDB:** For larger networks, supports HikariCP connection pooling
- **Tables:** `token_types` (token definitions), `player_tokens` (balances)

---

## 💎 Token Type Management

### Creating a Token Type

1. Run `/tokens admin`
2. Click "Create New Token" (emerald in bottom-right)
3. Enter token ID in chat (lowercase, alphanumeric, e.g., "gems")
4. Enter display name (e.g., "Super Gems")
5. Token created with default emerald icon

### Editing a Token Type

1. Run `/tokens admin`
2. Click on the token you want to edit
3. **Change Name** (slot 11): Click and type new display name
4. **Change Material** (slot 13): Click and type Minecraft material name (e.g., `DIAMOND`)
5. **Toggle Glow** (slot 15): Click to toggle enchantment glow effect

**Tip:** Type `cancel` in chat to abort any edit operation.

### Token Properties

Each token type has:
- **ID** - Unique identifier (lowercase, e.g., "gems", "credits")
- **Display Name** - User-friendly name shown in GUIs (e.g., "Super Gems")
- **Material** - Minecraft item icon (e.g., EMERALD, DIAMOND, AMETHYST_SHARD)
- **Enchanted** - Optional glow effect (yes/no)

---

## 💰 Balance Management

### Command-Based Operations

**Give tokens:**
```bash
/tokens give Player1 gems 100
```

**Remove tokens:**
```bash
/tokens take Player2 gems 50
```

**Check balance:**
```bash
/tokens balance           # View all your balances
/tokens balance gems      # View specific token balance
```

### GUI-Based Viewing

Players can run `/tokens` to open a GUI showing all available token types with their current balances. Each token displays:
- Icon (material)
- Display name
- Current balance
- Enchantment glow (if enabled)

---

## 🔗 Vault Integration

EIZZOs-Tokens registers as a **Vault Economy provider** (highest priority), allowing other plugins to interact with the "gems" token type via the Vault API.

### For Plugin Developers
```java
Economy econ = getServer().getServicesManager()
    .getRegistration(Economy.class)
    .getProvider();

econ.depositPlayer(player, 100);    // Add 100 gems
econ.withdrawPlayer(player, 50);    // Remove 50 gems
double balance = econ.getBalance(player);  // Get balance
```

### Vault Behavior
- **Currency Name:** "Gems" (singular: "Gem")
- **Token Type:** Only manages the "gems" token (not all tokens)
- **Decimals:** Supports 2 fractional digits (e.g., 99.99)
- **Banks:** Not supported (returns NOT_IMPLEMENTED)
- **Worlds:** Ignores world parameter (balances shared across worlds)

---

## 🔖 PlaceholderAPI

### Built-in Placeholders

| Placeholder | Description | Example Output |
|-------------|-------------|----------------|
| `%eizzotokens_balance_<token_id>%` | Player's balance for token | `150.00` |
| `%eizzotokens_name_<token_id>%` | Display name of token | `Super Gems` |

### Usage Examples

**In scoreboards:**
```yaml
display-name: "&6Gems: &e%eizzotokens_balance_gems%"
```

**In chat formats:**
```yaml
format: "&7[%eizzotokens_balance_gems% Gems] %player_name%: %message%"
```

**In other plugins:**
```yaml
requirement: "%eizzotokens_balance_gems% >= 100"
```

---

## 📦 Integration with Other Plugins

### EIZZOs-NPCs (Dialogue Rewards)

NPCs can reward tokens using the `[reward]` action:
```yaml
# In NPC properties
tokenReward: 10
rewardTokenId: "gems"
```

When a player completes dialogue or kills the NPC, they receive tokens automatically.

### EIZZOs-GUIs (Menu Requirements)

GUIs can require token balances:
```yaml
click-requirements:
  token-cost: 50
  token-id: "gems"
```

Players must have sufficient tokens to click the item (tokens deducted on click).

### Any Vault-Compatible Plugin

Any plugin that uses Vault Economy (shops, auction houses, etc.) will automatically work with the "gems" token type:
- EssentialsX
- ChestShop
- Shopkeepers
- QuickShop
- And many more...

---

## 📚 Examples

### Multi-Currency Server

Create different tokens for different purposes:

```bash
# Premium currency (rare)
/tokens admin → Create "gems" → Material: EMERALD → Glow: Yes

# Standard currency (common)
/tokens admin → Create "coins" → Material: GOLD_NUGGET → Glow: No

# Event currency (seasonal)
/tokens admin → Create "tickets" → Material: PAPER → Glow: Yes
```

### Reward System

Give tokens as rewards:

```bash
# Daily login bonus
/tokens give %player% gems 10

# Event participation
/tokens give %player% tickets 5

# Quest completion
/tokens give %player% coins 100
```

### Punishment System

Remove tokens as penalties:

```bash
# Death penalty
/tokens take %player% coins 50

# Rule violation fine
/tokens take %player% gems 25
```

---

## 🔧 Troubleshooting

### Balances not saving?
- Check database connection in console logs
- Verify `config.yml` database settings
- For SQLite: Ensure `plugins/EIZZOs-Tokens/` folder is writable
- For MariaDB: Test credentials and network access

### Vault integration not working?
- Verify Vault plugin is installed
- Check console for economy provider registration message
- Ensure "gems" token type exists (created automatically on first run)
- Other plugins must reload/restart to detect new economy provider

### PlaceholderAPI placeholders not working?
- Verify PlaceholderAPI is installed
- Check token ID is correct (case-sensitive)
- Test with `/papi parse me %eizzotokens_balance_gems%`
- Ensure player has a balance entry (join once to create)

### Token type not appearing in admin menu?
- Check console for database errors
- Verify token was created successfully (check logs)
- Try `/tokens admin` again to refresh GUI
- Database may need manual repair if corrupted

### Material not valid error?
- Use exact Minecraft material names (e.g., `DIAMOND` not `diamond`)
- Check Paper 1.21.1 material names: https://jd.papermc.io/paper/1.21.1/org/bukkit/Material.html
- Common materials: EMERALD, DIAMOND, GOLD_INGOT, AMETHYST_SHARD, NETHERITE_INGOT

---

## ⚠️ Important Notes

### Critical Information

1. **Vault uses "gems" only:** The Vault Economy provider only manages the "gems" token type, not all token types. Other tokens must be managed via commands or internal API.

2. **Async operations:** Balance queries return `CompletableFuture`. Always use `.thenAccept()` or `.get()` for results.

3. **Chat input cancellation:** Type `cancel` in chat to abort any edit operation.

4. **Token ID restrictions:** IDs are lowercase and alphanumeric only (auto-sanitized during creation).

5. **In-memory cache:** Balances cached on player join for instant sync access. Cache updated async to prevent lag.

6. **Offline player support:** Commands work for offline players (stored in database).

### Database Schema

**Table: `token_types`**
- `token_id` (VARCHAR 64, PRIMARY KEY)
- `display_name` (VARCHAR 128)
- `material` (VARCHAR 64)
- `enchanted` (BOOLEAN)

**Table: `player_tokens`**
- `uuid` (VARCHAR 36)
- `token_id` (VARCHAR 64)
- `amount` (DOUBLE)
- PRIMARY KEY: (uuid, token_id)
- FOREIGN KEY: token_id → token_types(token_id) ON DELETE CASCADE

---

## 📊 API for Developers

### TokenManager API

```java
// Get plugin instance
EizzoTokens plugin = (EizzoTokens) Bukkit.getPluginManager().getPlugin("EIZZOs-Tokens");
TokenManager tokenManager = plugin.getTokenManager();

// Async methods (return CompletableFuture)
tokenManager.getBalance(uuid, tokenId).thenAccept(balance -> {
    // Use balance here
});

tokenManager.setBalance(uuid, tokenId, amount);       // Set exact amount
tokenManager.addBalance(uuid, tokenId, amount);       // Add to balance
tokenManager.removeBalance(uuid, tokenId, amount);    // Subtract from balance

// Sync methods (use cached values)
double balance = tokenManager.getBalanceSync(uuid, tokenId);

// Token type management
tokenManager.createTokenType(id, name, material);
tokenManager.updateTokenType(tokenType);
List<TokenType> types = tokenManager.getTokenTypes();
TokenType type = tokenManager.getTokenType(id);
```

### Example: Custom Reward System

```java
public void rewardPlayer(Player player, String tokenId, double amount) {
    UUID uuid = player.getUniqueId();

    tokenManager.addBalance(uuid, tokenId, amount).thenAccept(success -> {
        if (success) {
            player.sendMessage("§aYou received " + amount + " " + tokenId + "!");
        }
    });
}
```

---

## 🎨 Chat Formatting

All plugin messages use **MiniMessage** format with gradient coloring:

**Gradient:** Magenta (#FF55FF) → Purple (#FF00FF)

**Format:** `[EIZZOs-Tokens] » Message`

Examples:
- Help menu headers
- Balance display messages
- Admin feedback (give/take confirmations)
- Error messages

---

## 📄 License

Part of the EIZZOs plugin suite for Minecraft multiplayer networks.

---

**Version:** 1.0
**Minecraft:** 1.21.1 (Paper)
**Author:** EIZZO
