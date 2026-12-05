package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.TreeMap;

public class FloorMod extends ChampionEnemy {

	public enum Type {
		LIFESTEAL(0.08f, 0.25f),
		BRUTE(1.2f, 1.6f),
		ARMORED(0.6f, 0.8f),
		FRAGILE(1.25f, 1.5f),
		HEARTY(1.3f, 2f),
		SWIFT(1.25f, 1.6f),
		SHARP(1.25f, 1.5f),
		CRIPPLING(2f, 5f),
		REGEN(0.01f, 0.03f),
		REACH(1f, 1f),
		WEAKENING(2f, 6f),
		SLOWING(2f, 5f),
		BERSERK(1.3f, 1.8f);

		final float min, max;

		Type(float min, float max) {
			this.min = min;
			this.max = max;
		}

		boolean buff() {
			return this != FRAGILE;
		}
	}

	public enum Effect {
		DIM,
		HEAVY_AIR,
		FAMINE,
		FRAIL,
		BOUNTY
	}

	{
		color = 0xAA55FF;
	}

	private Type type = Type.BRUTE;
	private float value = 1f;

	public FloorMod set(Type type, float value) {
		this.type = type;
		this.value = value;
		return this;
	}

	public Type type() {
		return type;
	}

	public float value() {
		return value;
	}

	public static String describe(Type type, float value) {
		int pct;
		switch (type) {
			case LIFESTEAL:
            case REGEN:
                pct = Math.round(value * 100f);
				break;
			case ARMORED:
				pct = Math.round((1f - value) * 100f);
				break;
			case CRIPPLING:
			case WEAKENING:
			case SLOWING:
				pct = Math.round(value);
				break;
            case REACH:
				pct = 0;
				break;
			default:
				pct = Math.round((value - 1f) * 100f);
		}
		return Messages.get(FloorMod.class, type.name().toLowerCase() + "_short", pct);
	}

	@Override
	public void fx(boolean on) {
	}

	@Override
	public String name() {
		return Messages.get(FloorMod.class, type.name().toLowerCase() + "_name");
	}

	@Override
	public String desc() {
		return describe(type, value);
	}

	@Override
	public BigInteger onAttackDamage(Char enemy, BigInteger damage) {
		if (type == Type.LIFESTEAL && target != null && damage.signum() > 0) {
			BigInteger heal = Big.round(Big.dec(damage).multiply(Big.dec(value))).max(BigInteger.ONE);
			target.HP = target.HP.add(heal).min(target.HT);
		}
		return damage;
	}

	@Override
	public void onAttackProc(Char enemy) {
		if (enemy == null) return;
		switch (type) {
			case CRIPPLING:
				Buff.prolong(enemy, Cripple.class, value);
				break;
			case WEAKENING:
				Buff.prolong(enemy, Weakness.class, value);
				break;
			case SLOWING:
				Buff.prolong(enemy, Slow.class, value);
				break;
			default:
		}
	}

	@Override
	public boolean canAttackWithExtraReach(Char enemy) {
		if (type != Type.REACH || target == null || enemy == null) return false;
		if (Dungeon.level.distance(target.pos, enemy.pos) > 2) return false;
		return new Ballistica(target.pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
	}

	@Override
	public boolean act() {
		if (type == Type.REGEN && target != null && target.isAlive() && target.HP.compareTo(target.HT) < 0) {
			BigInteger heal = Big.round(Big.dec(target.HT).multiply(Big.dec(value))).max(BigInteger.ONE);
			target.HP = target.HP.add(heal).min(target.HT);
		}
		spend(TICK);
		return true;
	}

	@Override
	public float meleeDamageFactor() {
		if (type == Type.BRUTE) return value;
		if (type == Type.BERSERK && target != null && target.HP.shiftLeft(1).compareTo(target.HT) < 0) return value;
		return 1f;
	}

	@Override
	public float damageTakenFactor() {
		return (type == Type.ARMORED || type == Type.FRAGILE) ? value : 1f;
	}

	@Override
	public float evasionAndAccuracyFactor() {
		return type == Type.SHARP ? value : 1f;
	}

	@Override
	public float speedFactor() {
		return type == Type.SWIFT ? value : 1f;
	}

	private static final String TYPE = "fm_type";
	private static final String VALUE = "fm_value";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TYPE, type.name());
		bundle.put(VALUE, value);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		type = Type.valueOf(bundle.getString(TYPE));
		value = bundle.getFloat(VALUE);
	}

	public static float rollValue(Type t) {
		float v = Random.Float(t.min, t.max);
		switch (t) {
			case CRIPPLING:
			case WEAKENING:
			case SLOWING:
			case REACH:
				return Math.round(v);
			default:
				return Math.round(v * 100f) / 100f;
		}
	}

	public static void applyOne(Mob m, Type t, float v) {
		if (t == Type.HEARTY) {
			m.HT = Big.round(Big.dec(m.HT).multiply(Big.dec(v)));
			m.HP = m.HT;
		}
		new FloorMod().set(t, v).attachTo(m);
	}

	private static int modifierCount(int available) {
		int n = 1;
		if (Random.Int(4) == 0) {
			n = 2;
			while (Random.Int(2) == 0) n++;
		}
		return Math.min(n, available);
	}

	public static Effect effectOf(Level level) {
		if (level == null || level.floorModData == null) return null;
		for (String line : level.floorModData.split(";")) {
			String[] p = line.split("\\|");
			if (p.length == 2 && p[0].equals("E")) {
				try {
					return Effect.valueOf(p[1]);
				} catch (Exception e) {
					return null;
				}
			}
		}
		return null;
	}

	public static void restoreView(Level level) {
		if (effectOf(level) == Effect.DIM) {
			level.viewDistance = Math.max(2, Math.round(level.viewDistance * 0.6f));
		}
	}

	public static void onEnter(Level level) {
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		Effect e = effectOf(level);
		FloorEffectBuff existing = hero.buff(FloorEffectBuff.class);
		if (e == null || e == Effect.DIM || e == Effect.BOUNTY) {
			if (existing != null) existing.detach();
			return;
		}
		if (existing == null) {
			Buff.affect(hero, FloorEffectBuff.class).set(e);
		} else {
			existing.set(e);
		}
	}

	public static void applyToSpawned(Level level, Mob mob) {
		if (level == null || level.floorModData == null || mob == null) return;
		String cls = mob.getClass().getName();
		for (String line : level.floorModData.split(";")) {
			String[] p = line.split("\\|");
			if (p.length == 4 && p[0].equals("M") && p[1].equals(cls)) {
				try {
					applyOne(mob, Type.valueOf(p[2]), Float.parseFloat(p[3]));
				} catch (Exception ignored) {
				}
			}
		}
	}

	private static void dropBounty(Level level) {
		for (int n = 0; n < 3; n++) {
			Item item = Generator.random();
			if (item == null) continue;
			for (int tries = 0; tries < 200; tries++) {
				int cell = Random.Int(level.length());
				if (level.passable[cell] && !level.avoid[cell] && !level.solid[cell]
						&& level.heaps.get(cell) == null
						&& cell != level.entrance() && cell != level.exit()) {
					level.drop(item, cell);
					break;
				}
			}
		}
	}

	public static void rollForLevel(Level level) {
		level.floorModText = null;
		level.floorModData = null;
		if (Dungeon.branch != 0 || Dungeon.depth <= 0 || Dungeon.depth % 5 == 0) return;
		if (Random.Int(2) != 0) return;

		TreeMap<String, ArrayList<Mob>> groups = new TreeMap<>();
		for (Mob m : level.mobs) {
			if (m.alignment != Char.Alignment.ENEMY) continue;
			if (m.properties().contains(Char.Property.BOSS) || m.properties().contains(Char.Property.MINIBOSS)) continue;
			String k = m.getClass().getName();
			ArrayList<Mob> l = groups.get(k);
			if (l == null) groups.put(k, l = new ArrayList<>());
			l.add(m);
		}
		if (groups.isEmpty()) return;

		ArrayList<String> keys = new ArrayList<>(groups.keySet());
		ArrayList<String> chosen = new ArrayList<>();
		String first = Random.element(keys);
		chosen.add(first);
		keys.remove(first);
		if (!keys.isEmpty() && Random.Int(4) == 0) {
			chosen.add(Random.element(keys));
		}

		StringBuilder data = new StringBuilder();
		StringBuilder text = new StringBuilder();

		for (String key : chosen) {
			ArrayList<Mob> targets = groups.get(key);
			ArrayList<Type> pool = new ArrayList<>();
			for (Type t : Type.values()) pool.add(t);
			int n = modifierCount(pool.size());

			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < n; i++) {
				Type t = Random.element(pool);
				pool.remove(t);
				float v = rollValue(t);
				for (Mob m : targets) applyOne(m, t, v);
				data.append("M|").append(key).append('|').append(t.name()).append('|').append(v).append(';');
				sb.append("\n_-_ ").append(describe(t, v));
			}
			if (text.length() > 0) text.append("\n\n");
			text.append(Messages.get(FloorMod.class, "note", targets.get(0).name(), sb.toString()));
		}

		if (Random.Int(4) == 0) {
			Effect e = Random.element(Effect.values());
			data.append("E|").append(e.name()).append(';');
			text.append("\n\n").append(Messages.get(FloorMod.class, "effect_note",
					Messages.get(FloorMod.class, "effect_" + e.name().toLowerCase() + "_short")));
			level.floorModData = data.toString();
			if (e == Effect.DIM) restoreView(level);
			if (e == Effect.BOUNTY) dropBounty(level);
		} else {
			level.floorModData = data.toString();
		}

		level.floorModText = text.toString();
	}
}
