package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

public final class Crit {

	private Crit() {}

	public static final float BASE_CHANCE = 5f;
	public static final float BASE_MULT = 1.5f;
	public static final float CHANCE_CAP = 75f;
	public static final float MULT_CAP = 10f;
	public static final float MOB_BASE_CHANCE = 3f;
	public static final float MOB_CHANCE_PER_CYCLE = 1f;
	public static final float MOB_CHANCE_CAP = 50f;
	public static final float MOB_MULT_PER_CYCLE = 0.1f;
	public static final float MOB_MULT_CAP = 5f;
	public static final float ALLY_SCALE = 0.75f;

	public static boolean lastWasCrit = false;

	private static float gearBonus( Hero h ) {
		Item w = h.belongings.weapon();
		if (w == null) return 0f;
		int bits = w.level().max( java.math.BigInteger.ZERO ).bitLength();
		return (float) (0.30103 * bits);
	}

	public static float heroChance( Hero h ) {
		float c = BASE_CHANCE;
		c += Math.min( 20f, 0.15f * h.lvl );
		c += Math.min( 15f, 2f * gearBonus( h ) );
		if (h.heroClass == HeroClass.ROGUE || h.heroClass == HeroClass.DUELIST) c += 5f;
		return Math.min( CHANCE_CAP, c );
	}

	public static float heroMult( Hero h ) {
		float m = BASE_MULT;
		m += Math.min( 5f, 0.01f * h.lvl );
		m += Math.min( 3.5f, 0.5f * gearBonus( h ) );
		return Math.min( MULT_CAP, m );
	}

	public static float mobChance( int cycle ) {
		return Math.min( MOB_CHANCE_CAP, MOB_BASE_CHANCE + MOB_CHANCE_PER_CYCLE * Math.max( 0, cycle ) );
	}

	public static float mobMult( int cycle ) {
		return Math.min( MOB_MULT_CAP, BASE_MULT + MOB_MULT_PER_CYCLE * Math.max( 0, cycle ) );
	}

	public static float chance( Char attacker ) {
		Hero h = Dungeon.hero;
		if (attacker instanceof Hero) return heroChance( (Hero) attacker );
		if (attacker.alignment == Char.Alignment.ALLY && h != null) return heroChance( h ) * ALLY_SCALE;
		return mobChance( Dungeon.cycle );
	}

	public static float mult( Char attacker ) {
		Hero h = Dungeon.hero;
		if (attacker instanceof Hero) return heroMult( (Hero) attacker );
		if (attacker.alignment == Char.Alignment.ALLY && h != null) return heroMult( h );
		return mobMult( Dungeon.cycle );
	}

	public static float roll( Char attacker ) {
		lastWasCrit = false;
		float c = chance( attacker );
		if (Random.Float() * 100f < c) {
			lastWasCrit = true;
			return mult( attacker );
		}
		return 1f;
	}
}
