package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle;

import java.math.BigDecimal;
import java.math.MathContext;

public final class CycleScale {

	private CycleScale() {}

	public static final MathContext MC = MathContext.DECIMAL128;

	public static final int MIN_CYCLE = 1;
	public static final double HITS_TO_KILL = 3.5;
	public static final double HITS_TO_DIE = 5.5;
	public static final double HIT_CHANCE_TARGET_RATIO = 1.4;
	public static final double MAX_ACCURACY_FACTOR = 1000.0;
	public static final double MAX_DAMAGE_FACTOR = 1e100;

	public static final int GROWTH_TURNS = 10;
	public static final double GROWTH_STEP = 1.01;
	public static final double GROWTH_SPEED_CAP = 3.0;

	public static final int AFFIX_MAX = 6;
	public static final int AFFIX_CHANCE_BASE = 35;
	public static final int AFFIX_CHANCE_PER_CYCLE = 10;
	public static final int AFFIX_CHANCE_CAP = 100;
	public static final int IMMUNITY_ROLL_MAX = 3;
	public static final int IMMUNITY_PER_CYCLE = 2;
	public static final int IMMUNITY_CAP = 99;

	public static final float WEAPON_CHANCE_START = 0.20f;
	public static final float WEAPON_CHANCE_PER_CYCLE = 0.05f;
	public static final float WEAPON_CHANCE_MAX = 0.90f;
	public static final int WEAPON_BOSS_CYCLE = 3;

	public static int affixCount( int cycle ) {
		if (cycle < MIN_CYCLE) return 0;
		return Math.min( AFFIX_MAX, 1 + (cycle - MIN_CYCLE) / 2 );
	}

	public static boolean rollsAffixes( int cycle, boolean boss, float roll ) {
		if (cycle < MIN_CYCLE) return false;
		if (boss) return true;
		int pct = Math.min( AFFIX_CHANCE_CAP, AFFIX_CHANCE_BASE + AFFIX_CHANCE_PER_CYCLE * (cycle - MIN_CYCLE) );
		return roll * 100f < pct;
	}

	public static int immunity( int cycle, int roll ) {
		if (cycle < MIN_CYCLE) return 0;
		int r = Math.max( 0, Math.min( IMMUNITY_ROLL_MAX, roll ) );
		long v = (long) r + (long) IMMUNITY_PER_CYCLE * (cycle - MIN_CYCLE);
		return (int) Math.max( 0, Math.min( IMMUNITY_CAP, v ) );
	}

	public static float weaponChance( int cycle, boolean boss ) {
		if (cycle < MIN_CYCLE) return 0f;
		if (boss && cycle >= WEAPON_BOSS_CYCLE) return 1f;
		float c = WEAPON_CHANCE_START + WEAPON_CHANCE_PER_CYCLE * (cycle - MIN_CYCLE);
		return Math.min( WEAPON_CHANCE_MAX, c );
	}

	public static BigDecimal hpFactor( BigDecimal heroHit, BigDecimal mobHT ) {
		if (heroHit == null || mobHT == null || heroHit.signum() <= 0 || mobHT.signum() <= 0) return BigDecimal.ONE;
		BigDecimal f = heroHit.multiply( BigDecimal.valueOf( HITS_TO_KILL ), MC ).divide( mobHT, MC );
		return f.max( BigDecimal.ONE );
	}

	public static BigDecimal damageFactor( BigDecimal heroHT, BigDecimal heroDR, BigDecimal mobDmg ) {
		if (heroHT == null || mobDmg == null || heroHT.signum() <= 0 || mobDmg.signum() <= 0) return BigDecimal.ONE;
		BigDecimal dr = heroDR == null ? BigDecimal.ZERO : heroDR.max( BigDecimal.ZERO );
		BigDecimal target = heroHT.divide( BigDecimal.valueOf( HITS_TO_DIE ), MC ).add( dr );
		BigDecimal f = target.divide( mobDmg, MC );
		return f.max( BigDecimal.ONE );
	}

	public static double accuracyFactor( BigDecimal heroDef, BigDecimal mobAtk ) {
		if (heroDef == null || mobAtk == null || heroDef.signum() <= 0 || mobAtk.signum() <= 0) return 1.0;
		double f = heroDef.multiply( BigDecimal.valueOf( HIT_CHANCE_TARGET_RATIO ), MC ).divide( mobAtk, MC ).doubleValue();
		if (Double.isNaN( f )) return 1.0;
		return Math.max( 1.0, Math.min( MAX_ACCURACY_FACTOR, f ) );
	}

	public static double clampDamage( BigDecimal f ) {
		double d = f.doubleValue();
		if (Double.isNaN( d ) || d < 1.0) return 1.0;
		return Math.min( MAX_DAMAGE_FACTOR, d );
	}

	public static double growthSpeed( int steps ) {
		return Math.min( GROWTH_SPEED_CAP, 1.0 + steps * 0.0025 );
	}
}
