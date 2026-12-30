package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.watabou.utils.Random;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class HeroPower {

	private HeroPower() {}

	public static final int SAMPLES = 5;
	public static final long SEED = 0x5EED1234L;
	public static final float CACHE_TURNS = 10f;

	public static class Snapshot {
		public BigDecimal hit = BigDecimal.ZERO;
		public BigDecimal ht = BigDecimal.ZERO;
		public BigDecimal dr = BigDecimal.ZERO;
	}

	private static Snapshot cache = null;
	private static float cacheTime = -1000f;
	private static int cacheDepth = -1;
	private static int cacheCycle = -1;
	private static Hero cacheHero = null;

	public static Snapshot get() {
		Hero h = Dungeon.hero;
		if (h == null) return null;
		float now = Actor.now();
		if (cache != null && cacheHero == h && cacheDepth == Dungeon.depth && cacheCycle == Dungeon.cycle
				&& Math.abs( now - cacheTime ) < CACHE_TURNS) {
			return cache;
		}
		Snapshot s = new Snapshot();
		Random.pushGenerator( SEED );
		try {
			BigInteger melee = BigInteger.ZERO;
			BigInteger dr = BigInteger.ZERO;
			for (int i = 0; i < SAMPLES; i++) {
				melee = melee.add( h.damageRoll().max( BigInteger.ZERO ) );
				dr = dr.add( h.drRoll().max( BigInteger.ZERO ) );
			}
			s.hit = new BigDecimal( melee ).divide( BigDecimal.valueOf( SAMPLES ), CycleScale.MC );
			s.dr = new BigDecimal( dr ).divide( BigDecimal.valueOf( SAMPLES ), CycleScale.MC );
			BigInteger best = BigInteger.ZERO;
			for (Item item : h.belongings.backpack) {
				if (item instanceof MissileWeapon) {
					BigInteger v = ((MissileWeapon) item).max();
					best = best.max( v );
				} else if (item instanceof DamageWand) {
					BigInteger v = ((DamageWand) item).max();
					best = best.max( v );
				}
			}
			BigDecimal ranged = new BigDecimal( best ).multiply( BigDecimal.valueOf( 0.75 ), CycleScale.MC );
			s.hit = s.hit.max( ranged );
		} catch (RuntimeException e) {
			s.hit = BigDecimal.ZERO;
		} finally {
			Random.popGenerator();
		}
		s.ht = new BigDecimal( h.HT.max( BigInteger.ONE ) );
		cache = s;
		cacheTime = now;
		cacheDepth = Dungeon.depth;
		cacheCycle = Dungeon.cycle;
		cacheHero = h;
		return s;
	}

	public static void invalidate() {
		cache = null;
	}
}
