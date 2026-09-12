# EnchantLib Example Mod

**English** | [中文](#中文)

> The official example mod for EnchantLib, fully demonstrating EnchantLib API usage with 12 custom enchantments. Can be used directly as a mod development template.

- **Mod ID**: `enchantlib_examplemod`
- **Version**: `26.2-1.1.1`
- **Environment**: Minecraft 26.2 · Java 25 · **MultiLoader**（common + fabric + neoforge）
- **Dependencies**: EnchantLib ≥ `26.2-1.2.0`（开发建议对齐 `26.2-1.2.2`） · Fabric Loader ≥ 0.19.3 + Fabric API（Fabric 端）/ NeoForge 26.2.0.86（NeoForge 端）
- **License**: MIT

---

## What is this

This mod does not aim for gameplay balance; instead, it demonstrates each type of EnchantLib API with a concrete enchantment: from the simplest "register one enchantment" to advanced "Display entity rotation visuals + mark detonation". Developers can read the source code to understand each API's usage, or directly copy the source structure as a starting point for a new mod.

This is a **MultiLoader** project (following EnchantLib's own structure): **all gameplay logic lives in `common` with zero `net.fabricmc` / `net.neoforged` imports**, and the two platform modules only do entry wiring and loader-specific event bridging:

```
common/   ExampleModEnchantments.java  # Entry: dispatch + exclusive sets/loot/villager trades
          enchantment/                 # All 12 enchantments, one file each
fabric/   ExampleModFabric.java        # ModInitializer + Fabric event bridge
          fabric.mod.json              # declares the `enchantlib:enchantments` entrypoint
neoforge/ ExampleModNeoForge.java      # @Mod constructor calls EnchantmentApi.register(...)
          META-INF/neoforge.mods.toml  # incl. the required [[mixins]] block
```

Two registration styles are demonstrated side by side:

- **Fabric**: `fabric.mod.json` declares the `enchantlib:enchantments` entrypoint; EnchantLib discovers `ExampleModEnchantments` automatically.
- **NeoForge**: the `@Mod` constructor calls `EnchantmentApi.register(new ExampleModEnchantments())` explicitly.

Loader-specific events (hit / death) are bridged in the platform modules and forwarded to the shared `common` hooks:

| Signal | Fabric | NeoForge | Forwarded to (common) |
|--------|--------|----------|------------------------|
| Entity damaged | `ServerLivingEntityEvents.AFTER_DAMAGE` | `LivingDamageEvent.Post` | `Retribution#onAfterDamage`, `EchoMark#onAfterDamage` |
| Entity died | `ServerLivingEntityEvents.AFTER_DEATH` | `LivingDeathEvent` | `SilentPact#onAfterDeath`, `Frost#onAfterDeath` |

---

## 12 enchantments at a glance

| Name | Level | Applicable items | Effect | Demonstrated API |
|------|-------|-----------------|--------|------------------|
| Undead Disguise `undead_disguise` | I | Helmet | When worn, the player is marked as undead; undead mobs no longer target the player | `EntityCategory` + `LIVING_ENTITY_TICK` |
| Aquatic Disguise `aquatic_disguise` | I | Helmet | Player is marked as aquatic; aquatic mobs no longer attack | Same (4 disguises share the same file, sharing the tick callback) |
| Illager Disguise `illager_disguise` | I | Helmet | Player is marked as illager; illagers no longer attack | Same |
| Arthropod Disguise `arthropod_disguise` | I | Helmet | Player is marked as arthropod; arthropods no longer attack | Same |
| Auto Smelt `auto_smelt` | I | Pickaxe/Shovel | Breaking blocks directly drops the smelted result (items without a smelting recipe drop unchanged) | `MODIFY_BLOCK_DROPS` + `SmeltingLookup` |
| Slime Slayer `slime_slayer` | V | Sword/Axe | +2.5 damage per level against slime-type mobs (Slime / Magma Cube / Sulfur Cube); splash hits `level+1` targets within a 20-block radius | `MODIFY_DAMAGE` + `POST_ATTACK` splash |
| Executioner `executioner` | III | Sword/Axe | Reduces damage at high HP / increases damage at low HP; threshold scales with level | `MODIFY_DAMAGE` conditional branch |
| Retribution `retribution` | II | Sword/Axe | Within 5 seconds of being hit, the next attack deals +30%/+50% of original damage | Platform damage-event bridge + `EntityCounter` + `MODIFY_DAMAGE` |
| Silent Pact `silent_pact` | II | Chest armor | Suppresses natural regen; kills restore `2×level` HP | `FOOD_REGEN` interception + platform death-event bridge |
| Heartburn `heartburn` | II | Sword | Attacks apply a burning mark: magic damage per second equal to 2%/3% of the target's max HP (ignores armor) + flame particles; refreshed on re-hit; exclusive with Fire Aspect | `POST_ATTACK` mark + `LIVING_ENTITY_TICK` continuous damage |
| Echo Mark `echo_mark` | II | Bow | Arrow hits leave a 4-second mark; the next hit while marked detonates for 50% of the target's missing health as magic damage | `PROJECTILE_HIT` + platform damage-event bridge detonate |
| Frost `frost` | II | Sword | Applies Slowness I/II (3s + 1s per level) + 3 ice block display entities rotating irregularly + snowflake particles | `POST_ATTACK` + `LIVING_ENTITY_TICK` + Display entity |

Enchantment descriptions (shown by tooltip mods such as EnchantmentDescriptions / More Enchantment Info) live in `common/src/main/resources/assets/enchantlib_examplemod/enchant_sync/lang/` under the `enchantment.<id>.desc` keys — **this directory, not plain `lang/`, is what EnchantLib scans and distributes**.

---

## Acquisition paths demo

The example mod also demonstrates EnchantLib's acquisition APIs, allowing enchantments to actually enter the player's gameplay flow:

| Path | Enchantments involved | Demonstrated API |
|------|-----------------------|------------------|
| Simple Dungeon / Mineshaft (30%) | Slime Slayer, Executioner | `LootInjectionBuilder` multi-table injection |
| Desert Pyramid / Jungle Temple (25%) | Retribution, Undead Disguise, Arthropod Disguise | Multi-enchantment merged injection |
| End City Treasure (40%) | Heartburn, Frost | High-rarity injection |
| Woodland Mansion (30%) | Echo Mark | Single-enchantment injection |
| Ancient City (35%) | Silent Pact | **Treasure enchantment** (only this path; not open to trades and enchanting table) |
| Shipwreck Supply (20%) | Auto Smelt | Tool-type enchantment injection |
| Shipwreck Treasure / Ocean Ruin (30%) | Aquatic Disguise | Distributed to corresponding structures by category |
| Pillager Outpost (25%) | Illager Disguise | Same |
| Librarian auto-sell | 7 combat/tool enchantments | `TradeableEnchantmentsBuilder` adds to `#minecraft:tradeable` |
| Weaponsmith Lv3 | Heartburn (enchanted diamond sword) | `VillagerTradeBuilder` custom trade |
| Weaponsmith Lv4 | Executioner (enchanted diamond sword) | Same |
| Cartographer Lv3 | Echo Mark (enchanted book) | Same |
| Leatherworker Lv2 | Auto Smelt (enchanted book) | Same |
| Cleric Lv4 | Frost (enchanted book) | Same |
| Armorer Lv2 | 4 disguises (enchanted iron helmet, 1 of 4) | Multi-enchantment random trade |

**Exclusive sets**: The 4 disguise enchantments are mutually exclusive (cannot coexist on the same helmet); Heartburn is exclusive with the vanilla Flame enchantment. Tags: `#enchantlib_examplemod:exclusive_set/disguise`, `#enchantlib_examplemod:exclusive_set/fire_weapon`.

---

## How to build and run

This is a MultiLoader Gradle project. EnchantLib is resolved from the local Maven repository (`mavenLocal`) — no `libs/` jars needed.

### 1. Build the prerequisite EnchantLib

```bash
git clone <enchantlib-repo>
cd enchantlib/26.2
gradlew clean :fabric:jar :neoforge:jar publishToMavenLocal
```

> Requires Java 25 (`JAVA_HOME` must point to it). If `./gradlew` fails with "Could not find or load main class GradleWrapperMain", call the locally cached Gradle distribution directly.

### 2. Point this project at EnchantLib

`gradle.properties` already contains `enchantlib_version=26.2-1.2.1`; set it to any version you published to mavenLocal (e.g. `26.2-1.2.2`). The three modules resolve `com.enchantlib:enchantlib-{common,fabric,neoforge}-26.2:<version>` from it.

### 3. Build and run

```bash
gradlew clean :fabric:jar :neoforge:jar publishToMavenLocal
# artifacts:
#   fabric/build/libs/enchantlib_examplemod-fabric-26.2-26.2-1.1.1.jar
#   neoforge/build/libs/enchantlib_examplemod-neoforge-26.2-26.2-1.1.1.jar

gradlew :fabric:runClient        # dev run, Fabric
gradlew :neoforge:runClient      # dev run, NeoForge
```

For a normal game instance, put the **one** loader-matching pair into `mods/` (e.g. `enchantlib-fabric-*.jar` + `enchantlib_examplemod-fabric-*.jar` for Fabric; the `-neoforge-` pair for NeoForge). Never mix loaders.

After startup, use `/enchantlib list` to view all 12 enchantments and `/enchantlib give <id> [level]` to enchant the held item for testing.

---

## As a development template

If you want to write your own enchantment mod based on the example mod, you can reference this project's structure as a template:

1. In `common`, rename `ExampleModEnchantments` to your entry class, keep the `resolveEnchantment` helper and the `MOD_ID` constant, and add one self-contained file per enchantment (`register` / `registerCallbacks` / private static callbacks)
2. Keep `common` free of any `net.fabricmc` / `net.neoforged` imports — platform differences go through EnchantLib's service interfaces or your own platform modules
3. Wire the entries: Fabric — declare the `enchantlib:enchantments` entrypoint in `fabric.mod.json`; NeoForge — call `EnchantmentApi.register(...)` in the `@Mod` constructor, and declare `[[mixins]]` in `neoforge.mods.toml` if you ship mixins (NeoForge does **not** auto-discover mixin configs)
4. Bridge hit/death signals in the platform modules (see the table above) and forward to `common` hooks

---

## Related documentation

- [附魔一览.md](附魔一览.md) — gameplay details of the 12 enchantments (levels, loot, trades)
- EnchantLib developer manual — see the prerequisite enchantlib repo's `docs/developer-guide.md` (complete API reference)

## Author

liluo23  

## Contributor

Huziyang520

## License

MIT 

---

## 中文

> EnchantLib 官方示例模组,用 12 个自定义附魔完整展示 EnchantLib API 的用法,可直接作为模组开发模板。

- **Mod ID**:`enchantlib_examplemod`
- **版本**:`26.2-1.1.1`
- **环境**:Minecraft 26.2 · Java 25 · **MultiLoader**（common + fabric + neoforge）
- **依赖**:EnchantLib ≥ `26.2-1.2.0`（开发建议对齐 `26.2-1.2.2`） · Fabric Loader ≥ 0.19.3 + Fabric API（Fabric 端）/ NeoForge 26.2.0.86（NeoForge 端）
- **许可证**:MIT

---

## 这是什么

本模组不追求游戏性平衡,而是把 EnchantLib 每一类 API 都用一个具体附魔演示一遍:从最简单的「注册一个附魔」到高级的「Display 实体旋转视觉 + 标记引爆」。开发者可以对照源码理解每个 API 的用法,也可以直接复制源码结构作为新模组的起点。

本项目与 EnchantLib 同构,是 **MultiLoader** 工程:**全部游戏逻辑位于 `common`,不含任何 `net.fabricmc` / `net.neoforged` 引用**,两个平台模块只做入口接线与加载器特有事件桥接:

```
common/   ExampleModEnchantments.java  # 入口:调度 + 互斥组/战利品/村民交易
          enchantment/                 # 12 个附魔,一附魔一文件
fabric/   ExampleModFabric.java        # ModInitializer + Fabric 事件桥接
          fabric.mod.json              # 声明 `enchantlib:enchantments` entrypoint
neoforge/ ExampleModNeoForge.java      # @Mod 构造器显式调用 EnchantmentApi.register(...)
          META-INF/neoforge.mods.toml  # 含必需的 [[mixins]] 块
```

两种注册方式同时演示:

- **Fabric**:`fabric.mod.json` 声明 `enchantlib:enchantments` entrypoint,EnchantLib 自动发现 `ExampleModEnchantments`。
- **NeoForge**:`@Mod` 构造器中显式调用 `EnchantmentApi.register(new ExampleModEnchantments())`。

加载器特有的受击/死亡事件在平台模块桥接,转发给 `common` 的共享钩子:

| 信号 | Fabric | NeoForge | 转发到（common） |
|------|--------|----------|------------------|
| 实体受伤 | `ServerLivingEntityEvents.AFTER_DAMAGE` | `LivingDamageEvent.Post` | `Retribution#onAfterDamage`、`EchoMark#onAfterDamage` |
| 实体死亡 | `ServerLivingEntityEvents.AFTER_DEATH` | `LivingDeathEvent` | `SilentPact#onAfterDeath`、`Frost#onAfterDeath` |

---

## 12 个附魔一览

| 名称 | 等级 | 适用物品 | 效果 | 演示的 API |
|------|------|---------|------|-----------|
| 亡灵伪装 `undead_disguise` | I | 头盔 | 穿戴时玩家被标记为亡灵,亡灵不再锁定玩家 | `EntityCategory` + `LIVING_ENTITY_TICK` |
| 深海伪装 `aquatic_disguise` | I | 头盔 | 玩家被标记为水生生物,水生生物不再攻击 | 同上(4 伪装同文件,共享 tick 回调) |
| 灾厄伪装 `illager_disguise` | I | 头盔 | 玩家被标记为灾厄村民,灾厄不再攻击 | 同上 |
| 节肢伪装 `arthropod_disguise` | I | 头盔 | 玩家被标记为节肢动物,节肢不再攻击 | 同上 |
| 自动烧炼 `auto_smelt` | I | 镐/铲 | 破坏方块直接掉落熔炼产物(无熔炼配方的物品保持原样) | `MODIFY_BLOCK_DROPS` + `SmeltingLookup` |
| 粘液杀手 `slime_slayer` | V | 剑/斧 | 对粘液类(史莱姆/岩浆怪/硫方怪)每级 +2.5 伤害;溅射半径 20 格内 `等级+1` 个目标 | `MODIFY_DAMAGE` + `POST_ATTACK` 溅射 |
| 处刑人 `executioner` | III | 剑/斧 | 高血减伤/低血增伤,阈值随等级变化 | `MODIFY_DAMAGE` 条件分支 |
| 回敬 `retribution` | II | 剑/斧 | 受击 5 秒内下次攻击 +30%/+50% 原伤害 | 平台受击事件桥接 + `EntityCounter` + `MODIFY_DAMAGE` |
| 静默契约 `silent_pact` | II | 胸甲 | 压制自然回血;击杀回 `2×等级` HP | `FOOD_REGEN` 拦截 + 平台死亡事件桥接 |
| 焚心 `heartburn` | II | 剑 | 攻击施加焚心标记:每秒 2%/3% 最大生命的魔法伤害(无视护甲)+ 火焰粒子,再次攻击刷新;与火焰附加互斥 | `POST_ATTACK` 标记 + `LIVING_ENTITY_TICK` 持续伤害 |
| 音痕 `echo_mark` | II | 弓 | 箭命中留 4 秒标记,再次受击引爆已损失生命 50% 的魔法伤害 | `PROJECTILE_HIT` + 平台受击事件桥接引爆 |
| 冰霜 `frost` | II | 剑 | 施加缓慢 I/II(3 秒 + 1 秒/级)+ 3 个冰方块展示实体不规律自转 + 雪花粒子 | `POST_ATTACK` + `LIVING_ENTITY_TICK` + Display 实体 |

附魔描述（供 EnchantmentDescriptions / more-enchantment-info 等 tooltip 模组显示）位于 `common/src/main/resources/assets/enchantlib_examplemod/enchant_sync/lang/` 的 `enchantment.<id>.desc` 键 —— **必须放 `enchant_sync/lang/` 而不是普通 `lang/`**,后者 EnchantLib 不扫描、也不随资源分发。

---

## 获取途径演示

示例模组同样演示了 EnchantLib 的获取途径 API,让附魔能真正进入玩家的游戏流程:

| 途径 | 涉及附魔 | 演示的 API |
|------|---------|-----------|
| 简单地下城 / 废弃矿道(30%) | 粘液杀手、处刑人 | `LootInjectionBuilder` 多表注入 |
| 沙漠神殿 / 丛林神庙(25%) | 回敬、亡灵伪装、节肢伪装 | 多附魔合并注入 |
| 末地城宝藏(40%) | 焚心、冰霜 | 高稀有度注入 |
| 林地府邸(30%) | 音痕 | 单附魔注入 |
| 远古城市(35%) | 静默契约 | **宝藏附魔**(仅此途径,不开放交易与附魔台) |
| 沉船补给(20%) | 自动烧炼 | 工具类附魔注入 |
| 沉船宝藏 / 海底废墟(30%) | 深海伪装 | 按分类分散到对应结构 |
| 掠夺者前哨站(25%) | 灾厄伪装 | 同上 |
| 图书管理员自动出售 | 7 个战斗/工具附魔 | `TradeableEnchantmentsBuilder` 加入 `#minecraft:tradeable` |
| 武器匠 Lv3 | 焚心(附魔钻石剑) | `VillagerTradeBuilder` 自定义交易 |
| 武器匠 Lv4 | 处刑人(附魔钻石剑) | 同上 |
| 制图师 Lv3 | 音痕(附魔书) | 同上 |
| 皮匠 Lv2 | 自动烧炼(附魔书) | 同上 |
| 牧师 Lv4 | 冰霜(附魔书) | 同上 |
| 盔甲匠 Lv2 | 4 伪装(附魔铁头盔 4 选 1) | 多附魔随机交易 |

**互斥组**:4 个伪装附魔互斥(同一头盔不可并存);焚心与原版火焰附加互斥。标签:`#enchantlib_examplemod:exclusive_set/disguise`、`#enchantlib_examplemod:exclusive_set/fire_weapon`。

---

## 构建与运行

本项目是 MultiLoader Gradle 工程。EnchantLib 从本地 Maven 仓库(`mavenLocal`)解析,**无需**再往 `libs/` 放 jar。

### 1. 构建前置 EnchantLib

```bash
git clone <enchantlib-repo>
cd enchantlib/26.2
gradlew clean :fabric:jar :neoforge:jar publishToMavenLocal
```

> 需要 Java 25(`JAVA_HOME` 必须指向它)。若 `./gradlew` 报「找不到或无法加载主类 GradleWrapperMain」,直接调用本地缓存的 Gradle 发行版二进制。

### 2. 指定 EnchantLib 版本

`gradle.properties` 中已有 `enchantlib_version=26.2-1.2.1`,改成你发布到 mavenLocal 的任意版本(如 `26.2-1.2.2`)即可。三个模块据此解析 `com.enchantlib:enchantlib-{common,fabric,neoforge}-26.2:<版本>`。

### 3. 构建与运行

```bash
gradlew clean :fabric:jar :neoforge:jar publishToMavenLocal
# 产物:
#   fabric/build/libs/enchantlib_examplemod-fabric-26.2-26.2-1.1.1.jar
#   neoforge/build/libs/enchantlib_examplemod-neoforge-26.2-26.2-1.1.1.jar

gradlew :fabric:runClient        # 开发运行,Fabric
gradlew :neoforge:runClient      # 开发运行,NeoForge
```

放进普通游戏实例时,`mods/` 里放**一套**与加载器匹配的 jar(Fabric 端 `enchantlib-fabric-*.jar` + `enchantlib_examplemod-fabric-*.jar`;NeoForge 端对应 `-neoforge-` 两个),**不要混装**两个加载器的 jar。

启动后可用 `/enchantlib list` 查看全部 12 个附魔,`/enchantlib give <id> [level]` 手持物品直接附魔测试。

---

## 作为开发模板

如果你想基于示例模组写自己的附魔模组,可参考本项目结构作为模板:

1. 在 `common` 里把 `ExampleModEnchantments` 改名为你的入口类,保留 `resolveEnchantment` 公共助手与 `MOD_ID` 常量;每个附魔按 `enchantment/XxxEnchantment.java` 的模式新增文件(`register` 注册、`registerCallbacks` 绑事件、私有静态方法实现回调),每个文件自包含、互不干扰
2. **`common` 里禁止出现任何 `net.fabricmc` / `net.neoforged` 引用**——平台差异走 EnchantLib 的服务接口,或下沉到你自己的平台模块
3. 接好两端入口:Fabric 在 `fabric.mod.json` 声明 `enchantlib:enchantments` entrypoint;NeoForge 在 `@Mod` 构造器调用 `EnchantmentApi.register(...)`,若带 mixin 还要在 `neoforge.mods.toml` 声明 `[[mixins]]`(**NeoForge 不会自动发现 mixin 配置**)
4. 受击/死亡信号在平台模块桥接(见上表),转发给 `common` 钩子

---

## 相关文档

- [附魔一览.md](附魔一览.md) — 12 个附魔的玩法细节(等级、获取途径、互斥组)
- EnchantLib 开发者手册 — 见前置 enchantlib 仓库的 docs/developer-guide.md(完整 API 参考)

## 作者

liluo23  

## 贡献者

Huziyang520

## 许可证

MIT 
