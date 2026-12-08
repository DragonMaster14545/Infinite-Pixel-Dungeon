package com.shatteredpixel.shatteredpixeldungeon;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Modifiers {

    public static final float MAX_MULTIPLIER = 1000f;
    public static final float LINEAR_LIMIT = 10f;
    public static final int FLOOR_GRACE = 500;

    public static final String[] CATEGORIES = {"enemies", "combat", "hero", "items", "levels", "risk", "misc"};

    public static class Mod {
        public final String id;
        public final float min;
        public final float max;
        public final float def;
        public final float step;
        public final float weight;
        public final String category;

        Mod(String id, float min, float max, float def, float step, float weight, String category) {
            this.id = id;
            this.min = min;
            this.max = max;
            this.def = def;
            this.step = step;
            this.weight = weight;
            this.category = category;
        }

        public String name() {
            return Messages.get(Modifiers.class, id);
        }

        public String desc() {
            return Messages.get(Modifiers.class, id + "_desc");
        }
    }

    public static final Mod ENEMY_HP = new Mod("enemy_hp", 0.1f, 100f, 1f, 0.1f, 0.5f, "enemies");
    public static final Mod BOSS_HP = new Mod("boss_hp", 0.1f, 100f, 1f, 0.1f, 0.3f, "enemies");
    public static final Mod ENEMY_COUNT = new Mod("enemy_count", 0.1f, 10f, 1f, 0.1f, 0.6f, "enemies");
    public static final Mod RESPAWN = new Mod("respawn_rate", 0f, 10f, 1f, 0.1f, 0.5f, "enemies");
    public static final Mod CHAMPION = new Mod("champion_chance", 0f, 100f, 0f, 1f, 0.05f, "enemies");
    public static final Mod SHIELD = new Mod("enemy_shield", 0f, 500f, 0f, 5f, 0.01f, "enemies");
    public static final Mod HUNTING = new Mod("always_hunting", 0f, 1f, 0f, 1f, 1.0f, "enemies");
    public static final Mod SLEEP_CHANCE = new Mod("sleep_chance", 0f, 1f, 1f, 0.05f, -1.0f, "enemies");
    public static final Mod ENEMY_REGEN = new Mod("enemy_regen", 0f, 10f, 0f, 0.1f, 0.5f, "enemies");
    public static final Mod ENEMY_BUFF = new Mod("enemy_buff", 0f, 100f, 0f, 1f, 0.03f, "enemies");
    public static final Mod ENEMY_LOOT = new Mod("enemy_loot", 0f, 5f, 1f, 0.1f, -0.2f, "enemies");
    public static final Mod MOB_GOLD = new Mod("mob_gold", 0f, 100f, 0f, 1f, -0.01f, "enemies");
    public static final Mod ENEMY_DAMAGE = new Mod("enemy_damage", 0f, 50f, 1f, 0.1f, 1.0f, "combat");
    public static final Mod ENEMY_SPEED = new Mod("enemy_speed", 0.25f, 4f, 1f, 0.05f, 4.0f, "combat");
    public static final Mod ENEMY_ATTACK_SPEED = new Mod("enemy_attack_speed", 0.25f, 4f, 1f, 0.05f, 2.0f, "combat");
    public static final Mod ENEMY_ACCURACY = new Mod("enemy_accuracy", 0f, 10f, 1f, 0.1f, 0.4f, "combat");
    public static final Mod ENEMY_EVASION = new Mod("enemy_evasion", 0f, 10f, 1f, 0.1f, 0.2f, "combat");
    public static final Mod ENEMY_ARMOR = new Mod("enemy_armor", 0f, 10f, 1f, 0.1f, 0.3f, "combat");
    public static final Mod BOSS_DAMAGE = new Mod("boss_damage", 0f, 50f, 1f, 0.1f, 0.5f, "combat");
    public static final Mod BOSS_ARMOR = new Mod("boss_armor", 0f, 10f, 1f, 0.1f, 0.2f, "combat");
    public static final Mod LIFESTEAL = new Mod("enemy_lifesteal", 0f, 100f, 0f, 1f, 0.02f, "combat");
    public static final Mod THORNS = new Mod("enemy_thorns", 0f, 100f, 0f, 1f, 0.03f, "combat");
    public static final Mod ALLY_STRENGTH = new Mod("ally_strength", 0f, 10f, 1f, 0.1f, -0.1f, "combat");
    public static final Mod HERO_DAMAGE = new Mod("hero_damage", 0.1f, 10f, 1f, 0.1f, -0.4f, "hero");
    public static final Mod HERO_ACCURACY = new Mod("hero_accuracy", 0.1f, 10f, 1f, 0.1f, -0.2f, "hero");
    public static final Mod HERO_EVASION = new Mod("hero_evasion", 0f, 10f, 1f, 0.1f, -0.2f, "hero");
    public static final Mod HERO_ATTACK_SPEED = new Mod("hero_attack_speed", 0.25f, 4f, 1f, 0.05f, -1.0f, "hero");
    public static final Mod HERO_SPEED = new Mod("hero_speed", 0.25f, 4f, 1f, 0.05f, -2.0f, "hero");
    public static final Mod HERO_HP = new Mod("hero_hp", 0.1f, 10f, 1f, 0.1f, -0.3f, "hero");
    public static final Mod HP_PER_LEVEL = new Mod("hp_per_level", 0f, 10f, 1f, 0.1f, -0.15f, "hero");
    public static final Mod HP_POTIONS = new Mod("hp_potions", 0f, 10f, 1f, 0.1f, -0.1f, "hero");
    public static final Mod DAMAGE_TAKEN = new Mod("damage_taken", 0f, 100f, 1f, 0.1f, 0.8f, "hero");
    public static final Mod ARMOR = new Mod("armor", 0f, 10f, 1f, 0.1f, -0.3f, "hero");
    public static final Mod REGEN = new Mod("regen", 0f, 10f, 1f, 0.1f, -0.15f, "hero");
    public static final Mod REGEN_CAP = new Mod("regen_cap", 0.1f, 1f, 1f, 0.05f, -1.0f, "hero");
    public static final Mod HEAL_ALL = new Mod("heal_all", 0f, 10f, 1f, 0.1f, -0.2f, "hero");
    public static final Mod POTION_HEAL = new Mod("potion_heal", 0f, 10f, 1f, 0.1f, -0.25f, "hero");
    public static final Mod LEVELUP_HEAL = new Mod("levelup_heal", 0f, 10f, 1f, 0.1f, -0.1f, "hero");
    public static final Mod REVIVE = new Mod("revive", 0.1f, 1f, 1f, 0.05f, -0.5f, "hero");
    public static final Mod HUNGER = new Mod("hunger", 0f, 10f, 1f, 0.1f, 0.2f, "hero");
    public static final Mod START_HUNGER = new Mod("start_hunger", 0f, 440f, 0f, 10f, 0.002f, "hero");
    public static final Mod FOOD_EFFECT = new Mod("food_effect", 0f, 10f, 1f, 0.1f, -0.3f, "hero");
    public static final Mod VISION = new Mod("vision", 0.25f, 4f, 1f, 0.05f, -0.6f, "hero");
    public static final Mod STEALTH = new Mod("stealth", -5f, 10f, 0f, 1f, -0.1f, "hero");
    public static final Mod SEARCH = new Mod("search_range", 0f, 5f, 1f, 0.5f, -0.1f, "hero");
    public static final Mod START_STR = new Mod("start_str", -10f, 10f, 0f, 1f, -0.3f, "hero");
    public static final Mod EXP_NEEDED = new Mod("exp_needed", 0.1f, 10f, 1f, 0.1f, 0.3f, "hero");
    public static final Mod EXP = new Mod("exp", 0f, 10f, 1f, 0.1f, -0.15f, "hero");
    public static final Mod GOLD = new Mod("gold", 0f, 10f, 1f, 0.1f, -0.2f, "items");
    public static final Mod LOOT = new Mod("loot", 0f, 5f, 1f, 0.1f, -0.4f, "items");
    public static final Mod FOOD_COUNT = new Mod("food_count", 0f, 5f, 1f, 0.1f, -0.5f, "items");
    public static final Mod STRENGTH_POTIONS = new Mod("strength_potions", 0f, 5f, 1f, 0.1f, -1.0f, "items");
    public static final Mod UPGRADE_SCROLLS = new Mod("upgrade_scrolls", 0f, 5f, 1f, 0.1f, -1.0f, "items");
    public static final Mod DEW_CHANCE = new Mod("dew_chance", 0f, 10f, 1f, 0.1f, -0.15f, "items");
    public static final Mod DEW_EFFECT = new Mod("dew_effect", 0f, 10f, 1f, 0.1f, -0.15f, "items");
    public static final Mod CURSE_CHANCE = new Mod("curse_chance", 0f, 10f, 1f, 0.1f, 0.1f, "items");
    public static final Mod ENCHANT_CHANCE = new Mod("enchant_chance", 0f, 10f, 1f, 0.1f, -0.05f, "items");
    public static final Mod SHOP_PRICE = new Mod("shop_price", 0f, 10f, 1f, 0.1f, 0.1f, "items");
    public static final Mod RING_EFFECT = new Mod("ring_effect", 0f, 10f, 1f, 0.1f, -0.2f, "items");
    public static final Mod STR_REQ = new Mod("str_req", -5f, 20f, 0f, 1f, 0.1f, "items");
    public static final Mod WAND_RECHARGE = new Mod("wand_recharge", 0f, 10f, 1f, 0.1f, -0.1f, "items");
    public static final Mod ARTIFACT_RECHARGE = new Mod("artifact_recharge", 0f, 10f, 1f, 0.1f, -0.1f, "items");
    public static final Mod MAGIC_DAMAGE = new Mod("magic_damage", 0f, 10f, 1f, 0.1f, -0.2f, "items");
    public static final Mod THROWN_DAMAGE = new Mod("thrown_damage", 0f, 10f, 1f, 0.1f, -0.2f, "items");
    public static final Mod BOMB_DAMAGE = new Mod("bomb_damage", 0f, 10f, 1f, 0.1f, 0.05f, "items");
    public static final Mod MIMIC = new Mod("mimic_chance", 0f, 10f, 1f, 0.1f, 0.1f, "items");
    public static final Mod ROOM_COUNT = new Mod("room_count", 0.1f, 5f, 1f, 0.1f, 0.1f, "levels");
    public static final Mod ROOM_SIZE = new Mod("room_size", 0.2f, 5f, 1f, 0.1f, 0.1f, "levels");
    public static final Mod SPECIAL_ROOMS = new Mod("special_rooms", 0f, 5f, 1f, 0.1f, -0.1f, "levels");
    public static final Mod SECRET_ROOMS = new Mod("secret_rooms", 0f, 10f, 1f, 0.1f, -0.05f, "levels");
    public static final Mod TRAPS = new Mod("traps", 0f, 10f, 1f, 0.1f, 0.2f, "levels");
    public static final Mod FEELING = new Mod("level_feeling", 0f, 4f, 1f, 0.1f, 0.1f, "levels");
    public static final Mod BURNING = new Mod("burning_damage", 0f, 10f, 1f, 0.1f, 0.1f, "risk");
    public static final Mod POISON = new Mod("poison_damage", 0f, 10f, 1f, 0.1f, 0.1f, "risk");
    public static final Mod TRAP_DAMAGE = new Mod("trap_damage", 0f, 10f, 1f, 0.1f, 0.1f, "risk");
    public static final Mod FALL_DAMAGE = new Mod("fall_damage", 0f, 10f, 1f, 0.1f, 0.1f, "risk");
    public static final Mod GOLD_LOSS = new Mod("gold_loss", 0f, 50f, 0f, 1f, 0.05f, "risk");
    public static final Mod ANKH_LOSS = new Mod("ankh_loss", 0f, 100f, 0f, 1f, 0.03f, "risk");
    public static final Mod FLOOR_LIMIT = new Mod("floor_limit", 0f, 10f, 0f, 0.1f, 1.0f, "risk");
    public static final Mod TELEPORT = new Mod("teleport", 0f, 50f, 0f, 1f, 0.1f, "misc");
    public static final Mod DRAIN = new Mod("drain", 0f, 100f, 0f, 1f, 0.05f, "misc");
    public static final Mod DEBUFF = new Mod("random_debuff", 0f, 20f, 0f, 1f, 0.1f, "misc");
    public static final Mod ALERT = new Mod("alert_on_hit", 0f, 1f, 0f, 1f, 0.5f, "misc");
    public static final Mod DANCE = new Mod("dance_floor", 0f, 1f, 0f, 1f, 1.5f, "misc");

    public static final Mod[] ALL = new Mod[]{
            ENEMY_HP,
            BOSS_HP,
            ENEMY_COUNT,
            RESPAWN,
            CHAMPION,
            SHIELD,
            HUNTING,
            SLEEP_CHANCE,
            ENEMY_REGEN,
            ENEMY_BUFF,
            ENEMY_LOOT,
            MOB_GOLD,
            ENEMY_DAMAGE,
            ENEMY_SPEED,
            ENEMY_ATTACK_SPEED,
            ENEMY_ACCURACY,
            ENEMY_EVASION,
            ENEMY_ARMOR,
            BOSS_DAMAGE,
            BOSS_ARMOR,
            LIFESTEAL,
            THORNS,
            ALLY_STRENGTH,
            HERO_DAMAGE,
            HERO_ACCURACY,
            HERO_EVASION,
            HERO_ATTACK_SPEED,
            HERO_SPEED,
            HERO_HP,
            HP_PER_LEVEL,
            HP_POTIONS,
            DAMAGE_TAKEN,
            ARMOR,
            REGEN,
            REGEN_CAP,
            HEAL_ALL,
            POTION_HEAL,
            LEVELUP_HEAL,
            REVIVE,
            HUNGER,
            START_HUNGER,
            FOOD_EFFECT,
            VISION,
            STEALTH,
            SEARCH,
            START_STR,
            EXP_NEEDED,
            EXP,
            GOLD,
            LOOT,
            FOOD_COUNT,
            STRENGTH_POTIONS,
            UPGRADE_SCROLLS,
            DEW_CHANCE,
            DEW_EFFECT,
            CURSE_CHANCE,
            ENCHANT_CHANCE,
            SHOP_PRICE,
            RING_EFFECT,
            STR_REQ,
            WAND_RECHARGE,
            ARTIFACT_RECHARGE,
            MAGIC_DAMAGE,
            THROWN_DAMAGE,
            BOMB_DAMAGE,
            MIMIC,
            ROOM_COUNT,
            ROOM_SIZE,
            SPECIAL_ROOMS,
            SECRET_ROOMS,
            TRAPS,
            FEELING,
            BURNING,
            POISON,
            TRAP_DAMAGE,
            FALL_DAMAGE,
            GOLD_LOSS,
            ANKH_LOSS,
            FLOOR_LIMIT,
            TELEPORT,
            DRAIN,
            DEBUFF,
            ALERT,
            DANCE
    };

    private static final HashMap<String, Float> values = new HashMap<>();
    private static final LinkedHashMap<String, String> BUILTIN = new LinkedHashMap<>();

    static {
        BUILTIN.put("easy", "hero_hp=2;enemy_hp=0.5;enemy_damage=0.5;regen=2;gold=2;exp=2;damage_taken=0.5");
        BUILTIN.put("hard", "enemy_hp=3;enemy_damage=2;damage_taken=1.5;hunger=1.5;gold=0.7;enemy_count=1.5");
        BUILTIN.put("insane", "enemy_hp=10;enemy_damage=5;enemy_speed=1.5;damage_taken=3;champion_chance=30;always_hunting=1;regen=0.5;enemy_accuracy=2");
    }

    public static float get(Mod mod) {
        Float v = values.get(mod.id);
        return v == null ? mod.def : v;
    }

    public static void set(Mod mod, float value) {
        value = Math.max(mod.min, Math.min(mod.max, value));
        value = Math.round(value * 100f) / 100f;
        if (value == mod.def) values.remove(mod.id);
        else values.put(mod.id, value);
    }

    public static void reset() {
        values.clear();
    }

    public static boolean anyActive() {
        return !values.isEmpty();
    }

    private static float shape(float x) {
        float a = Math.abs(x);
        float r = a <= LINEAR_LIMIT ? a : LINEAR_LIMIT + LINEAR_LIMIT * (float) Math.log(1f + (a - LINEAR_LIMIT) / LINEAR_LIMIT);
        return x < 0 ? -r : r;
    }

    public static float contribution(Mod mod) {
        return shape(get(mod) - mod.def) * mod.weight;
    }

    public static float multiplier() {
        float m = 1f;
        for (Mod mod : ALL) m += contribution(mod);
        m = Math.max(0f, Math.min(MAX_MULTIPLIER, m));
        return Math.round(m * 100f) / 100f;
    }

    public static String format(float value) {
        if (value == Math.rint(value)) return Integer.toString((int) value);
        return Float.toString(Math.round(value * 100f) / 100f);
    }

    public static String multiplierText() {
        return "x" + format(multiplier());
    }

    public static String encode() {
        StringBuilder sb = new StringBuilder();
        for (Mod mod : ALL) {
            Float v = values.get(mod.id);
            if (v == null) continue;
            if (sb.length() > 0) sb.append(';');
            sb.append(mod.id).append('=').append(v);
        }
        return sb.toString();
    }

    public static void decode(String text) {
        values.clear();
        if (text == null || text.isEmpty()) return;
        for (String part : text.split(";")) {
            String[] kv = part.split("=");
            if (kv.length != 2) continue;
            for (Mod mod : ALL) {
                if (mod.id.equals(kv[0])) {
                    try {
                        set(mod, Float.parseFloat(kv[1]));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
    }

    public static float multiplierOf(String encoded) {
        HashMap<String, Float> saved = new HashMap<>(values);
        decode(encoded);
        float m = multiplier();
        values.clear();
        values.putAll(saved);
        return m;
    }

    public static String rankingSuffix(String encoded) {
        if (encoded == null || encoded.isEmpty()) return "";
        return " (x" + format(multiplierOf(encoded)) + ")";
    }

    public static String buttonLabel() {
        decode(SPDSettings.modifiers());
        return Messages.get(Modifiers.class, "button");
    }

    public static void loadFromSettings() {
        decode(SPDSettings.modifiers());
    }

    public static void saveToSettings() {
        SPDSettings.modifiers(encode());
    }

    public static void saveToBundle(Bundle bundle) {
        bundle.put("modifiers", encode());
    }

    public static void loadFromBundle(Bundle bundle) {
        decode(bundle.contains("modifiers") ? bundle.getString("modifiers") : "");
    }

    public static LinkedHashMap<String, String> presets() {
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        for (String key : BUILTIN.keySet()) map.put(Messages.get(Modifiers.class, "preset_" + key), BUILTIN.get(key));
        String stored = SPDSettings.modifierPresets();
        if (stored != null && !stored.isEmpty()) {
            for (String line : stored.split("\n")) {
                int at = line.indexOf("::");
                if (at > 0) map.put(line.substring(0, at), line.substring(at + 2));
            }
        }
        return map;
    }

    public static boolean isBuiltin(String name) {
        for (String key : BUILTIN.keySet()) if (Messages.get(Modifiers.class, "preset_" + key).equals(name)) return true;
        return false;
    }

    private static void storePresets(LinkedHashMap<String, String> map) {
        StringBuilder sb = new StringBuilder();
        for (String name : map.keySet()) {
            if (isBuiltin(name)) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(name).append("::").append(map.get(name));
        }
        SPDSettings.modifierPresets(sb.toString());
    }

    public static void savePreset(String name) {
        name = name.replace("\n", " ").replace("::", " ").trim();
        if (name.isEmpty() || isBuiltin(name)) return;
        LinkedHashMap<String, String> map = presets();
        map.put(name, encode());
        storePresets(map);
    }

    public static void deletePreset(String name) {
        LinkedHashMap<String, String> map = presets();
        map.remove(name);
        storePresets(map);
    }

    public static void roll() {
        values.clear();
        ArrayList<Mod> pool = new ArrayList<>();
        for (Mod mod : ALL) pool.add(mod);
        for (int i = 0; i < 8 && !pool.isEmpty(); i++) {
            Mod mod = pool.remove(Random.Int(pool.size()));
            float t = Random.Float();
            t *= t;
            if (Random.Int(2) == 0) set(mod, mod.def + (mod.max - mod.def) * t * 0.5f);
            else set(mod, mod.def - (mod.def - mod.min) * t);
        }
    }

    public static void attach(Hero hero) {
        if (!anyActive()) return;
        Buff.affect(hero, ModBuff.class);
        if (get(START_HUNGER) > 0f) {
            Buff.affect(hero, Hunger.class).affectHunger(-get(START_HUNGER), true);
        }
    }

    private static BigInteger scale(BigInteger v, float f) {
        if (f == 1f) return v;
        return Big.trunc(Big.dec(v).multiply(Big.dec((double) f)));
    }

    private static boolean isBoss(Char c) {
        return Char.hasProp(c, Char.Property.BOSS) || Char.hasProp(c, Char.Property.MINIBOSS);
    }

    public static void onMobAdded(Mob m) {
        if (m.alignment == Char.Alignment.ALLY) {
            float a = get(ALLY_STRENGTH);
            if (a != 1f) {
                m.HT = scale(m.HT, a).max(BigInteger.ONE);
                m.HP = scale(m.HP, a).max(BigInteger.ONE).min(m.HT);
            }
            return;
        }
        if (m.alignment != Char.Alignment.ENEMY) return;
        float f = get(ENEMY_HP);
        if (isBoss(m)) f *= get(BOSS_HP);
        if (f != 1f) {
            m.HT = scale(m.HT, f).max(BigInteger.ONE);
            m.HP = scale(m.HP, f).max(BigInteger.ONE).min(m.HT);
        }
        float s = get(SHIELD);
        if (s > 0) {
            Buff.affect(m, Barrier.class).setShield(scale(m.HT, s / 100f).max(BigInteger.ONE));
        }
        if (get(ENEMY_REGEN) > 0f) Buff.affect(m, MobRegen.class);
        if (get(SLEEP_CHANCE) != 1f && m.state == m.SLEEPING && Random.Float() >= get(SLEEP_CHANCE)) {
            m.state = m.WANDERING;
        }
        float b = get(ENEMY_BUFF);
        if (b > 0f && Random.Float() * 100f < b) {
            switch (Random.Int(3)) {
                case 0:
                    Buff.prolong(m, Haste.class, 100000f);
                    break;
                case 1:
                    Buff.prolong(m, Bless.class, 100000f);
                    break;
                default:
                    Buff.affect(m, Barrier.class).setShield(scale(m.HT, 0.2f).max(BigInteger.ONE));
                    break;
            }
        }
    }

    public static void dropMobGold(Mob m) {
        float g = get(MOB_GOLD);
        if (g > 0f && Random.Float() * 100f < g) {
            Dungeon.level.drop(new Gold().random(), m.pos).sprite.drop();
        }
    }

    public static float attackFactor(Char c) {
        if (c == Dungeon.hero) return get(HERO_DAMAGE);
        if (c.alignment == Char.Alignment.ENEMY) return isBoss(c) ? get(ENEMY_DAMAGE) * get(BOSS_DAMAGE) : get(ENEMY_DAMAGE);
        if (c.alignment == Char.Alignment.ALLY) return get(ALLY_STRENGTH);
        return 1f;
    }

    public static float accuracyFactor(Char c) {
        if (c == Dungeon.hero) return get(HERO_ACCURACY);
        if (c.alignment == Char.Alignment.ENEMY) return get(ENEMY_ACCURACY);
        return 1f;
    }

    public static float evasionFactor(Char c) {
        if (c == Dungeon.hero) return get(HERO_EVASION);
        if (c.alignment == Char.Alignment.ENEMY) return get(ENEMY_EVASION);
        return 1f;
    }

    public static BigInteger takenDamage(Char c, BigInteger dmg, Object src) {
        float f = 1f;
        if (c == Dungeon.hero) {
            f *= get(DAMAGE_TAKEN);
            if (src instanceof Burning) f *= get(BURNING);
            else if (src instanceof Poison) f *= get(POISON);
            else if (src instanceof Trap) f *= get(TRAP_DAMAGE);
            else if (src instanceof Chasm) f *= get(FALL_DAMAGE);
        } else if (src instanceof Wand) {
            f *= get(MAGIC_DAMAGE);
        }
        if (src instanceof Bomb) f *= get(BOMB_DAMAGE);
        dmg = scale(dmg, f);
        if (c == Dungeon.hero && dmg.signum() > 0 && get(GOLD_LOSS) > 0f) {
            BigInteger loss = scale(Dungeon.gold, get(GOLD_LOSS) / 100f);
            Dungeon.gold = Dungeon.gold.subtract(loss).max(BigInteger.ZERO);
        }
        return dmg;
    }

    public static void afterHit(Char attacker, Char defender, BigInteger dmg) {
        if (dmg.signum() <= 0) return;
        if (attacker.alignment == Char.Alignment.ENEMY && defender == Dungeon.hero && get(LIFESTEAL) > 0f && attacker.isAlive()) {
            attacker.HP = attacker.HP.add(scale(dmg, get(LIFESTEAL) / 100f)).min(attacker.HT);
        }
        if (attacker == Dungeon.hero && defender.alignment == Char.Alignment.ENEMY && get(THORNS) > 0f) {
            BigInteger back = scale(dmg, get(THORNS) / 100f);
            if (back.signum() > 0) attacker.damage(back, new ThornsSource());
        }
    }

    public static void alertNear(Char attacker) {
        if (attacker != Dungeon.hero || get(ALERT) <= 0f) return;
        int width = Dungeon.level.width();
        int hx = attacker.pos % width;
        int hy = attacker.pos / width;
        for (Mob m : new ArrayList<>(Dungeon.level.mobs)) {
            if (m.alignment != Char.Alignment.ENEMY) continue;
            int dx = Math.abs(m.pos % width - hx);
            int dy = Math.abs(m.pos / width - hy);
            if (Math.max(dx, dy) <= 8) m.beckon(attacker.pos);
        }
    }

    public static float speedFactor(Char c) {
        if (c == Dungeon.hero) return get(HERO_SPEED);
        if (c.alignment == Char.Alignment.ENEMY) return get(ENEMY_SPEED);
        return 1f;
    }

    public static BigInteger enemyArmor(Char c, BigInteger dr) {
        if (c.alignment != Char.Alignment.ENEMY) return dr;
        float f = get(ENEMY_ARMOR);
        if (isBoss(c)) f *= get(BOSS_ARMOR);
        return scale(dr, f);
    }

    public static BigInteger heroArmor(BigInteger dr) {
        return scale(dr, get(ARMOR));
    }

    public static float stealthBonus() {
        return get(STEALTH);
    }

    public static float regenRate() {
        return get(REGEN);
    }

    public static BigInteger regenCap(BigInteger cap) {
        return scale(cap, get(REGEN_CAP));
    }

    public static float hungerRate() {
        return get(HUNGER);
    }

    public static float scaleDelay(float base, float rate) {
        if (rate <= 0f) return 1000000f;
        return base / rate;
    }

    public static BigInteger gold(BigInteger amount) {
        return scale(amount, get(GOLD));
    }

    public static BigInteger exp(BigInteger amount) {
        return scale(amount, get(EXP));
    }

    public static BigInteger expNeeded(BigInteger amount) {
        return scale(amount, get(EXP_NEEDED)).max(BigInteger.ONE);
    }

    public static BigInteger shopPrice(BigInteger price) {
        return scale(price, get(SHOP_PRICE));
    }

    public static BigInteger ring(BigInteger bonus) {
        return scale(bonus, get(RING_EFFECT));
    }

    public static BigInteger healAll(BigInteger amount) {
        return scale(amount, get(HEAL_ALL));
    }

    public static BigInteger potionHeal(BigInteger v) {
        return scale(v, get(POTION_HEAL));
    }

    public static BigInteger levelHeal(BigInteger v) {
        return scale(v, get(LEVELUP_HEAL));
    }

    public static BigInteger reviveHp(BigInteger ht) {
        return scale(ht, get(REVIVE)).max(BigInteger.ONE);
    }

    public static BigInteger thrown(BigInteger dmg) {
        return scale(dmg, get(THROWN_DAMAGE));
    }

    public static BigInteger baseHt(BigInteger level, long boost) {
        if (level.bitLength() < 40) return baseHt(level.intValue(), boost);
        double per = 5.0 * get(HP_PER_LEVEL);
        BigInteger perLevel = Big.round(Big.dec(per).multiply(Big.dec(level.subtract(BigInteger.ONE))));
        long fromBoost = Math.round(boost * (double) get(HP_POTIONS));
        return BigInteger.valueOf(20L + fromBoost).add(perLevel).max(BigInteger.ONE);
    }

    public static BigInteger baseHt(int lvl, long boost) {
        long perLevel = Math.round(5.0 * get(HP_PER_LEVEL) * (lvl - 1));
        long fromBoost = Math.round(boost * (double) get(HP_POTIONS));
        return BigInteger.valueOf(Math.max(1L, 20L + perLevel + fromBoost));
    }

    public static BigInteger scaleMaxHp(BigInteger ht) {
        return scale(ht, get(HERO_HP)).max(BigInteger.ONE);
    }

    public static int strengthBonus() {
        return Math.round(get(START_STR));
    }

    public static int strReqBonus() {
        return Math.round(get(STR_REQ));
    }

    public static int searchDistance(int base) {
        return Math.max(0, Math.round(base * get(SEARCH)));
    }

    public static float wandRecharge() {
        return get(WAND_RECHARGE);
    }

    public static float artifactRecharge() {
        return get(ARTIFACT_RECHARGE);
    }

    public static float lootFactor() {
        return get(LOOT);
    }

    public static float enemyCountFactor() {
        return get(ENEMY_COUNT);
    }

    public static float respawnRate() {
        return get(RESPAWN);
    }

    public static boolean rollChampion() {
        float p = get(CHAMPION);
        return p > 0f && Random.Float() * 100f < p;
    }

    public static boolean alwaysHunting() {
        return get(HUNTING) > 0f;
    }

    public static boolean danceFloor() {
        return get(DANCE) > 0f;
    }

    public static int feeling(int roll) {
        float f = get(FEELING);
        if (f == 1f) return roll;
        if (f < 1f) return Random.Float() < f ? roll : 99;
        if (roll < 7) return roll;
        return Random.Float() < Math.min(1f, f - 1f) ? Random.Int(7) : roll;
    }

    public static void onRevive(Hero hero) {
        float pct = get(ANKH_LOSS);
        if (pct <= 0f) return;
        for (Item item : new ArrayList<>(hero.belongings.backpack.items)) {
            if (item.unique || item.isEquipped(hero)) continue;
            if (Random.Float() * 100f < pct) item.detachAll(hero.belongings.backpack);
        }
        GLog.n(Messages.get(Modifiers.class, "ankh_loss_log"));
    }

    public static class ThornsSource implements Hero.Doom {
        @Override
        public void onDeath() {
            Dungeon.fail(getClass());
            GLog.n(Messages.get(Modifiers.class, "thorns_death"));
        }
    }

    public static class MobRegen extends Buff {

        private float fraction = 0f;

        @Override
        public boolean act() {
            spend(TICK);
            if (target.HP.compareTo(target.HT) < 0) {
                BigDecimal total = Big.dec(target.HT).multiply(Big.dec((double) get(ENEMY_REGEN) / 100d)).add(BigDecimal.valueOf(fraction));
                BigInteger whole = total.toBigInteger();
                fraction = total.subtract(new BigDecimal(whole)).floatValue();
                if (whole.signum() > 0) target.HP = target.HP.add(whole).min(target.HT);
            }
            return true;
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put("fraction", fraction);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            fraction = bundle.getFloat("fraction");
        }
    }

    public static class ModBuff extends Buff implements Hero.Doom {

        private float teleportProgress = 0f;
        private float drainFraction = 0f;
        private int floorKey = -1;
        private int floorTurns = 0;

        private static final String TP_KEY = "teleport";
        private static final String DRAIN_KEY = "drain";
        private static final String FLOOR_KEY = "floor_key";
        private static final String TURNS_KEY = "floor_turns";

        {
            type = buffType.NEUTRAL;
        }

        private void percentDamage(float pctPerTurn) {
            BigDecimal total = Big.dec(target.HT).multiply(Big.dec((double) pctPerTurn / 100d)).add(BigDecimal.valueOf(drainFraction));
            BigInteger whole = total.toBigInteger();
            drainFraction = total.subtract(new BigDecimal(whole)).floatValue();
            if (whole.signum() > 0) target.damage(whole, this);
        }

        @Override
        public boolean act() {
            spend(TICK);
            if (!target.isAlive()) return true;

            float tp = get(Modifiers.TELEPORT);
            if (tp > 0f) {
                teleportProgress += tp / 100f;
                if (teleportProgress >= 1f) {
                    teleportProgress -= 1f;
                    ScrollOfTeleportation.teleportChar(target);
                }
            }

            float dr = get(Modifiers.DRAIN) / 100f;
            float limit = get(Modifiers.FLOOR_LIMIT);
            int key = Dungeon.depth * 10 + Dungeon.branch;
            if (key != floorKey) {
                floorKey = key;
                floorTurns = 0;
            }
            floorTurns++;
            if (limit > 0f && floorTurns > FLOOR_GRACE) dr += limit;
            if (dr > 0f) percentDamage(dr);

            float deb = get(Modifiers.DEBUFF);
            if (deb > 0f && Random.Float() * 100f < deb) {
                switch (Random.Int(4)) {
                    case 0:
                        Buff.prolong(target, Cripple.class, 5f);
                        break;
                    case 1:
                        Buff.prolong(target, Weakness.class, 5f);
                        break;
                    case 2:
                        Buff.prolong(target, Hex.class, 5f);
                        break;
                    default:
                        Buff.prolong(target, Vulnerable.class, 5f);
                        break;
                }
            }
            return true;
        }

        @Override
        public void onDeath() {
            Dungeon.fail(getClass());
            GLog.n(Messages.get(this, "ondeath"));
        }

        @Override
        public int icon() {
            return BuffIndicator.CHALLENGE;
        }

        @Override
        public String iconTextDisplay() {
            return multiplierText();
        }

        @Override
        public String toString() {
            return Messages.get(this, "name");
        }

        @Override
        public String desc() {
            StringBuilder sb = new StringBuilder(Messages.get(this, "desc", multiplierText()));
            for (Mod mod : ALL) {
                if (get(mod) != mod.def) {
                    sb.append("\n_").append(mod.name()).append(":_ ").append(format(get(mod)));
                }
            }
            return sb.toString();
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(TP_KEY, teleportProgress);
            bundle.put(DRAIN_KEY, drainFraction);
            bundle.put(FLOOR_KEY, floorKey);
            bundle.put(TURNS_KEY, floorTurns);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            teleportProgress = bundle.getFloat(TP_KEY);
            drainFraction = bundle.getFloat(DRAIN_KEY);
            floorKey = bundle.contains(FLOOR_KEY) ? bundle.getInt(FLOOR_KEY) : -1;
            floorTurns = bundle.getInt(TURNS_KEY);
        }
    }
}
