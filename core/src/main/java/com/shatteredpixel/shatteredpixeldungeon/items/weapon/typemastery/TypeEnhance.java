package com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.math.BigInteger;
import java.util.HashMap;

public class TypeEnhance {

	public static final String[] IDS = { "dmg", "acc", "spd", "crit", "bleed", "burn", "leech", "str", "xp", "upg" };
	public static final int UPG = 9;
	public static final long[] BASE_COST = { 10, 8, 14, 16, 12, 18, 20, 15, 25, 40 };
	public static final int[] MAX = { 20, 20, 15, 15, 10, 10, 10, 5, 10, 0 };
	public static final double[] RARITY_COST = { 1, 0.5, 0.25, 0.12, 0.06 };

	private static HashMap<String, int[]> levels = new HashMap<>();

	public static void reset() {
		levels = new HashMap<>();
	}

	public static void store( Bundle bundle ) {
		StringBuilder sb = new StringBuilder();
		for (String k : levels.keySet()) {
			sb.append( k ).append( '|' );
			int[] l = levels.get( k );
			for (int i = 0; i < l.length; i++) sb.append( i == 0 ? "" : "," ).append( l[i] );
			sb.append( '\n' );
		}
		bundle.put( "typeenhance", sb.toString() );
	}

	public static void restore( Bundle bundle ) {
		levels = new HashMap<>();
		if (!bundle.contains( "typeenhance" )) return;
		for (String line : bundle.getString( "typeenhance" ).split( "\n" )) {
			String[] p = line.split( "\\|" );
			if (p.length < 2) continue;
			try {
				String[] v = p[1].split( "," );
				int[] l = new int[IDS.length];
				for (int i = 0; i < l.length && i < v.length; i++) l[i] = Integer.parseInt( v[i] );
				levels.put( p[0], l );
			} catch (Exception ignored) {
			}
		}
	}

	private static int[] arr( Class<?> cls ) {
		int[] l = levels.get( cls.getName() );
		if (l == null) {
			l = new int[IDS.length];
			levels.put( cls.getName(), l );
		}
		return l;
	}

	public static int level( Class<?> cls, int idx ) {
		return arr( cls )[idx];
	}

	public static BigInteger cost( Class<?> cls, int idx ) {
		int n = level( cls, idx );
		double growth = idx == UPG ? Math.pow( 1.5, n ) : Math.pow( n + 1, 1.5 );
		return BigInteger.valueOf( Math.max( 1, Math.round( BASE_COST[idx] * RARITY_COST[TypeMastery.rarity( cls )] * growth ) ) );
	}

	public static boolean maxed( Class<?> cls, int idx ) {
		return MAX[idx] > 0 && level( cls, idx ) >= MAX[idx];
	}

	public static final int OK = 0, NO_HERO = 1, MAXED = 2, BROKE = 3, NO_COPY = 4;

	private static Weapon findCopy( Class<?> cls ) {
		Hero h = Dungeon.hero;
		if (h == null) return null;
		if (h.belongings.weapon != null && h.belongings.weapon.getClass() == cls) return (Weapon) h.belongings.weapon;
		for (Item i : h.belongings.backpack.items) {
			if (i.getClass() == cls) return (Weapon) i;
		}
		return null;
	}

	public static int buy( Class<?> cls, int idx ) {
		if (Dungeon.hero == null) return NO_HERO;
		if (maxed( cls, idx )) return MAXED;
		String id = TypeMastery.define( cls );
		BigInteger c = cost( cls, idx );
		if (!Currencies.canAfford( id, c )) return BROKE;
		Weapon copy = null;
		if (idx == UPG) {
			copy = findCopy( cls );
			if (copy == null) return NO_COPY;
		}
		Currencies.spend( id, c );
		arr( cls )[idx]++;
		if (copy != null) copy.upgrade();
		return OK;
	}

	private static int[] active( Hero h ) {
		if (h == null || h.belongings == null) return null;
		Object w = h.belongings.attackingWeapon();
		if (!(w instanceof MeleeWeapon)) return null;
		return levels.get( w.getClass().getName() );
	}

	public static long killXpBonus( Class<?> cls ) {
		int[] l = levels.get( cls.getName() );
		return l == null ? 0 : l[8];
	}

	public static float damageMult( Hero h ) {
		int[] l = active( h );
		if (l == null) return 1f;
		float m = 1f + 0.05f * l[0];
		if (l[3] > 0 && Random.Float() < 0.03f * l[3]) m *= 1.75f;
		return m;
	}

	public static float accMult( Hero h ) {
		int[] l = active( h );
		return l == null ? 1f : 1f + 0.04f * l[1];
	}

	public static float delayMult( Hero h ) {
		int[] l = active( h );
		return l == null ? 1f : 1f / (1f + 0.04f * l[2]);
	}

	public static int strBonus( Hero h ) {
		int[] l = active( h );
		return l == null ? 0 : l[7];
	}

	public static BigInteger onProc( Hero h, Char enemy, BigInteger damage ) {
		int[] l = active( h );
		if (l == null || enemy == null || damage == null) return damage;
		if (l[4] > 0 && Random.Float() < 0.06f * l[4]) {
			Buff.affect( enemy, Bleeding.class ).set( Math.max( 1d, damage.doubleValue() * 0.1d ) );
		}
		if (l[5] > 0 && Random.Float() < 0.05f * l[5]) {
			Buff.affect( enemy, Burning.class ).reignite( enemy );
		}
		if (l[6] > 0 && damage.signum() > 0) {
			BigInteger heal = damage.multiply( BigInteger.valueOf( 2L * l[6] ) ).divide( BigInteger.valueOf( 100 ) );
			if (heal.signum() > 0) h.HP = h.HP.add( heal ).min( h.HT );
		}
		return damage;
	}
}
