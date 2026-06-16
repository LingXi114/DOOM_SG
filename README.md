# DOOM SG — Shoulder Cannon (Minecraft 1.20.1 Forge + Curios)

把《DOOM Eternal》的**肩炮(装备发射器)**做成一个 **Curios 饰品**:戴上才生效,右键打开一个 **3 格 GUI**,
往槽里放物品来**解锁**不同弹种(放进去**只解锁、不消耗、无耐久**,但有冷却)。还保留了基础版的**血拳**。

> 依赖 **Curios API**(5.11.1+1.20.1 或更高)。运行游戏时必须同时安装 Curios,否则无法加载。

---

## 玩法

1. 在创造模式「战斗」标签拿到 **肩炮 (Shoulder Cannon)**。
2. 打开 Curios 饰品栏(默认按 `R`),把肩炮装进 **「肩部 / Shoulder」槽**。
3. 想配置弹种时,把肩炮拿在手里 **右键**,打开 3 格 GUI,放入解锁物品:

| 放入的物品 | 解锁的功能 | 默认按键 | 粒子 |
|---|---|---|---|
| 火焰弹 Fire Charge | 破片手雷 | **G** | 爆炸 |
| 蓝冰 Blue Ice | 冰冻手雷(冰冻+减速) | **H** | 雪 |
| 岩浆桶 Lava Bucket | 火焰喷射(锥形点燃) | **J** | MC 火焰 |
| 末影珍珠 Ender Pearl | 投掷末影珍珠(传送) | **B** | — |
| (无需物品) | 血拳 Blood Punch(AoE) | **V** | 爆炸/暴击 |

- **物品不消耗**:放进去的东西永久留在肩炮的 3 格库存里(存于物品 NBT),只起"解锁"作用。
- **3 格 / 4 种弹**:只有 3 个槽,所以要在 4 种功能里做取舍(比如装了末影珍珠就少一个弹种位)。
- 没解锁 / 冷却中 / 没戴肩炮时按键 → 播放"未就绪"音效,不触发。
- 左下角 HUD 列出当前可用的技能和按键。

所有伤害/冷却/半径在 `config/doom_sg-common.toml` 里可调。

## 音效与贴图
- **音效**:直接从 DOOM Eternal 武器包扣出的 `.ogg`(frag/freeze/flamebelch/爆炸等),已在 `assets/doom_sg/sounds/`。
- **贴图**:Gmod 用的是 `.vtf` 格式,MC 不能直接用。所以肩炮**暂用原版火焰弹贴图占位**,GUI 用代码绘制(无需贴图)。
  想要真 DOOM 贴图需把 `.vtf` 转成 `.png` 再放到 `assets/doom_sg/textures/item/`,这步可以后续做。

---

## 怎么编译

> 你已装 IntelliJ IDEA。**这是完整源码工程,需要你自己 build 出 jar。**

1. IntelliJ → `File → Open` 选 `DOOM_SG` 文件夹,等 Gradle 自动导入(会自动下载 Forge + Curios 依赖)。
2. Gradle 面板 → `Tasks → build → build`。
3. 产物在 `build/libs/DOOM_SG-1.0.0.jar` → 可重命名为 **`DOOM_SG.jar`**。
4. 把它和 **Curios API** 一起丢进 `mods` 文件夹。

命令行备选:有 Gradle 就 `gradle wrapper` 再 `./gradlew build`(需要 JDK 17)。

> ⚠️ **重要**:我无法在你这边编译(本机没有 JDK/Gradle 在 PATH 上),所以这套源码**没经过编译器逐行校验**。
> Curios 的 API 我已让子代理对照 **5.11.1 真实源码**核对过,但仍可能有个别 MC API 笔误,**首次 build 报错很正常**——把报错发我,我来逐个修。

---

## 工程结构

```
src/main/java/com/zhuanz/doomsg/
├── DoomSG.java / Config.java / ModSetup.java
├── registry/        ModItems, ModEntities, ModSounds, ModMenus
├── item/            ShoulderCannonItem (ICurioItem, 右键开GUI)
├── inventory/       ShoulderCannonMenu (3格, 存进物品NBT)
├── entity/          FragGrenadeEntity, IceGrenadeEntity
├── common/          CuriosIntegration(查饰品), Cooldowns, Abilities(技能逻辑)
├── network/         ModNetwork, UseAbilityPacket
└── client/          KeyBinds, ClientInput, ClientSetup, ShoulderCannonScreen, DoomHud
src/main/resources/
├── META-INF/mods.toml        (依赖 curios)
├── data/curios/curios/slots/shoulder.json       (注册自定义槽位)
├── data/curios/tags/items/shoulder.json         (肩炮可进该槽)
└── assets/doom_sg/  lang / sounds.json / models / sounds/equipment/*.ogg
```

## 已知限制 / 可扩展
- 配置 GUI 需把肩炮**拿在手上右键**;戴着时暂不能直接开(可后续加"打开配置"按键)。
- HUD 只显示"已解锁 + 按键",冷却倒计时暂未同步到客户端(服务端有冷却,听"未就绪"音判断)。
- 真 DOOM 贴图、冷却条 HUD、戴着开 GUI、更多弹种 —— 都能在此基础上加,找我。
