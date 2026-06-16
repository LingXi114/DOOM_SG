# -*- coding: utf-8 -*-
"""1.0.5: localize the mod config for config-screen mods (Configured, etc.).
   1) Inject .translation("doom_sg.config.<section>.<key>") into every config value in
      Config.java and ClientConfig.java (section-aware, idempotent).
   2) Append the corresponding zh_cn + en_us lang entries.
"""
import re, os, json

ROOT = "C:/Users/ZhuanZ1/Desktop/DOOM_SG"
JAVA = [
    ("src/main/java/com/zhuanz/doomsg/Config.java", "general"),
    ("src/main/java/com/zhuanz/doomsg/ClientConfig.java", "hud"),
]
EN_LANG = ROOT + "/src/main/resources/assets/doom_sg/lang/en_us.json"
ZH_LANG = ROOT + "/src/main/resources/assets/doom_sg/lang/zh_cn.json"

define_re = re.compile(r'\.(define(?:InRange|Enum)?)\(\s*"([^"]+)"')
push_re = re.compile(r'\.push\("([^"]+)"\)')

# (zh, en) labels keyed by "section.key"
LABELS = {
    "general.enabled": ("启用模组", "Enable Mod"),
    "upgrade.baseMaxTier": ("基础最大阶位", "Base max tier"),
    "upgrade.damagePerTier": ("每阶伤害加成", "Damage bonus per tier"),
    "upgrade.diamondTierLimit": ("钻石强化上限阶", "Diamond upgrade tier limit"),
    "upgrade.netheriteStep": ("下界合金每次提升阶数", "Tiers per netherite upgrade"),
    "upgrade.capStepPerStar": ("每颗下界之星提升上限", "Cap raise per nether star"),
    "upgrade.maxStars": ("下界之星数量上限", "Max nether stars"),
    "upgrade.diamondItem": ("钻石强化物品", "Diamond upgrade item"),
    "upgrade.netheriteItem": ("下界合金强化物品", "Netherite upgrade item"),
    "upgrade.capItem": ("上限提升物品", "Cap-raise item"),
    "upgrade.ammoTemplateItem": ("备弹强化-模板物品", "Ammo upgrade template item"),
    "upgrade.ammoItem": ("备弹强化-追加物品", "Ammo upgrade addition item"),
    "upgrade.flameBurnMaxUpgrades": ("喷火燃烧强化上限", "Max flame-burn upgrades"),
    "upgrade.flameUpgradeItem": ("喷火燃烧强化物品", "Flame-burn upgrade item"),
    "upgrade.dragonUpgradeMax": ("龙息强化上限", "Max dragon upgrades"),
    "upgrade.dragonUpgradeAmount": ("每次龙息强化加成", "Dragon DoT bonus per upgrade"),
    "upgrade.dragonUpgradeTier1": ("龙息强化解锁阶位(第1次)", "Dragon upgrade tier (1st)"),
    "upgrade.dragonUpgradeTier2": ("龙息强化解锁阶位(第2次)", "Dragon upgrade tier (2nd)"),
    "upgrade.dragonUpgradeItem": ("龙息强化物品", "Dragon upgrade item"),

    "armor.capFraction": ("护甲上限(最大生命比例)", "Armor cap (fraction of max HP)"),
    "armor.perShardFraction": ("每个护甲碎片护甲量(最大生命比例)", "Armor per shard (fraction of max HP)"),
    "armor.dropPerSecond": ("每秒掉落护甲碎片基数", "Shards dropped per second (base)"),
    "armor.dropOnKill": ("击杀掉落护甲碎片基数", "Shards dropped on kill (base)"),
    "armor.dropTierStep": ("掉落量阶位步长", "Drop-scaling tier step"),

    "life.healFraction": ("每个生命容器回复(最大生命比例)", "Heal per life container (fraction of max HP)"),
    "life.dropMin": ("血拳击杀最少掉落", "Min life containers per kill"),
    "life.dropMax": ("血拳击杀最多掉落", "Max life containers per kill"),

    "pickup.range": ("拾取吸引范围(格)", "Pickup attraction range (blocks)"),
    "pickup.lifespanSeconds": ("未拾取存活秒数", "Uncollected orb lifespan (s)"),

    "integration.sporeModId": ("孢子模组ID", "Spore mod id"),
    "integration.sporeDebuffMultiplier": ("对孢子生物debuff时长倍率", "Spore debuff duration multiplier"),
    "integration.sporeDamage": ("对孢子生物冰伤", "Spore ice damage"),
    "integration.sporeDamageScale": ("对孢子生物攻击力加成", "Spore ice damage scale"),

    "frag.maxCharges": ("破片-最大备弹", "Frag: max charges"),
    "frag.rechargeTicks": ("破片-充能间隔(tick)", "Frag: recharge ticks"),
    "frag.damage": ("破片-基础伤害", "Frag: base damage"),
    "frag.atkScale": ("破片-攻击力加成", "Frag: attack scale"),
    "frag.radius": ("破片-爆炸半径", "Frag: radius"),
    "frag.speed": ("破片-飞行速度", "Frag: speed"),
    "frag.trailColor": ("破片-拖尾颜色(十六进制)", "Frag: trail color (hex)"),

    "ice.maxCharges": ("冰雷-最大备弹", "Ice: max charges"),
    "ice.rechargeTicks": ("冰雷-充能间隔(tick)", "Ice: recharge ticks"),
    "ice.debuffSeconds": ("冰雷-debuff秒数", "Ice: debuff seconds"),
    "ice.radius": ("冰雷-半径", "Ice: radius"),
    "ice.speed": ("冰雷-飞行速度", "Ice: speed"),
    "ice.trailColor": ("冰雷-拖尾颜色(十六进制)", "Ice: trail color (hex)"),

    "flame.maxCharges": ("喷火-最大备弹", "Flame: max charges"),
    "flame.rechargeTicks": ("喷火-充能间隔(tick)", "Flame: recharge ticks"),
    "flame.burnSeconds": ("喷火-点燃秒数", "Flame: burn seconds"),
    "flame.damage": ("喷火-伤害", "Flame: damage"),
    "flame.range": ("喷火-锥形长度(格)", "Flame: cone range"),

    "ender.maxCharges": ("末影珍珠-最大备弹", "Ender: max charges"),
    "ender.rechargeTicks": ("末影珍珠-充能间隔(tick)", "Ender: recharge ticks"),
    "ender.damage": ("末影珍珠-冲击伤害", "Ender: impact damage"),
    "ender.atkScale": ("末影珍珠-攻击力加成", "Ender: attack scale"),
    "ender.radius": ("末影珍珠-冲击半径", "Ender: impact radius"),
    "ender.invulnTicks": ("末影珍珠-落地无敌(tick)", "Ender: arrival i-frames (ticks)"),

    "dragon.maxCharges": ("龙息-最大备弹", "Dragon: max charges"),
    "dragon.rechargeTicks": ("龙息-冷却(tick)", "Dragon: recharge ticks"),
    "dragon.damage": ("龙息-每跳基础伤害", "Dragon: base damage per pulse"),
    "dragon.atkScale": ("龙息-攻击力加成", "Dragon: attack scale"),
    "dragon.radius": ("龙息-云半径", "Dragon: cloud radius"),
    "dragon.durationSeconds": ("龙息-持续秒数", "Dragon: duration seconds"),
    "dragon.tickInterval": ("龙息-伤害间隔(tick)", "Dragon: damage interval (ticks)"),
    "dragon.speed": ("龙息-飞行速度", "Dragon: speed"),
    "dragon.slowLevel": ("龙息云-缓慢等级", "Dragon cloud: Slowness level"),
    "dragon.witherLevel": ("龙息云-凋零等级", "Dragon cloud: Wither level"),

    "blood_punch.maxCharges": ("血拳-最大次数", "Blood Punch: max charges"),
    "blood_punch.rechargeTicks": ("血拳-冷却(tick)", "Blood Punch: recharge ticks"),
    "blood_punch.damage": ("血拳-基础AoE伤害", "Blood Punch: base AoE damage"),
    "blood_punch.atkScale": ("血拳-攻击力加成", "Blood Punch: attack scale"),
    "blood_punch.radius": ("血拳-锥形半径", "Blood Punch: cone radius"),
    "blood_punch.coneDegrees": ("血拳-锥形角度", "Blood Punch: cone degrees"),
    "blood_punch.knockback": ("血拳-击退", "Blood Punch: knockback"),
    "blood_punch.sweepColor1": ("血拳-扫光颜色1(十六进制)", "Blood Punch: sweep color 1 (hex)"),
    "blood_punch.sweepColor2": ("血拳-扫光颜色2(十六进制)", "Blood Punch: sweep color 2 (hex)"),

    "vulnerability.damagePerLevel": ("易伤-每级承伤加成", "Vulnerability: damage per level"),

    "grenades.breaksBlocks": ("手雷是否破坏方块", "Grenades break blocks"),

    "hud.enabled": ("显示技能HUD", "Show ability HUD"),
    "hud.anchor": ("HUD锚定角", "HUD anchor corner"),
    "hud.offsetX": ("HUD横向偏移(像素)", "HUD horizontal offset (px)"),
    "hud.offsetY": ("HUD纵向偏移(像素)", "HUD vertical offset (px)"),
}

found = []   # list of (section, key)
missing = []

def inject(path):
    full = ROOT + "/" + path
    lines = open(full, encoding="utf-8").read().split("\n")
    out, section = [], None
    for line in lines:
        pm = push_re.search(line)
        if pm:
            section = pm.group(1)
        dm = define_re.search(line)
        if dm and "=" in line and ".translation(" not in line:
            key = dm.group(2)
            sect = section or "general"
            sk = "%s.%s" % (sect, key)
            tk = "doom_sg.config.%s" % sk
            line = line[:dm.start()] + ('.translation("%s")' % tk) + line[dm.start():]
            found.append(sk)
            if sk not in LABELS:
                missing.append(sk)
        out.append(line)
    open(full, "w", encoding="utf-8").write("\n".join(out))

def append_lang(path, idx):  # idx: 0=zh, 1=en
    text = open(path, encoding="utf-8").read()
    cut = text.rstrip().rfind("}")
    head = text[:cut].rstrip()
    if not head.endswith(","):
        head += ","
    items = []
    for sk in found:
        if sk in LABELS:
            tk = "doom_sg.config.%s" % sk
            items.append('    %s: %s' % (json.dumps(tk, ensure_ascii=False),
                                          json.dumps(LABELS[sk][idx], ensure_ascii=False)))
    block = ",\n".join(items)
    new = head + "\n\n" + block + "\n}\n"
    open(path, "w", encoding="utf-8").write(new)
    json.load(open(path, encoding="utf-8"))  # validate

for path, _ in JAVA:
    inject(path)
append_lang(ZH_LANG, 0)
append_lang(EN_LANG, 1)

print("injected config values:", len(found))
print("missing labels:", missing if missing else "none")
