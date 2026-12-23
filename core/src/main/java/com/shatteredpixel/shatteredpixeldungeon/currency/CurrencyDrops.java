package com.shatteredpixel.shatteredpixeldungeon.currency;

import com.shatteredpixel.shatteredpixeldungeon.Modifiers;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.CurrencyItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.watabou.utils.Random;

public class CurrencyDrops {

	public static final float MOB_CHANCE = 0.10f;
	public static final float MINIBOSS_CHANCE = 0.5f;
	public static final int BOSS_ROLLS = 3;
	public static final float CHEST_EXTRA_CHANCE = 0.3f;
	public static final float CHEST_AMOUNT = 2f;

	public static void onMobDeath( Mob mob ) {
		if (mob == null || Dungeon.level == null) return;
		MobCurrency.onMobDeath( mob );
		float chance = MOB_CHANCE;
		int rolls = 1;
		if (mob.properties().contains( Char.Property.BOSS )) {
			chance = 1f;
			rolls = BOSS_ROLLS;
		} else if (mob.properties().contains( Char.Property.MINIBOSS )) {
			chance = MINIBOSS_CHANCE;
		}
		for (int i = 0; i < rolls; i++) {
			if (Random.Float() < chance) {
				CurrencyItem item = roll( 1f );
				if (item != null) Dungeon.level.drop( item, mob.pos ).sprite.drop();
			}
		}
	}

	public static void onHeapOpen( Heap heap, Heap.Type type ) {
		if (heap == null) return;
		if (type != Heap.Type.CHEST && type != Heap.Type.LOCKED_CHEST && type != Heap.Type.CRYSTAL_CHEST) return;
		CurrencyItem first = roll( CHEST_AMOUNT );
		if (first != null) heap.items.addFirst( first );
		if (Random.Float() < CHEST_EXTRA_CHANCE) {
			CurrencyItem second = roll( CHEST_AMOUNT );
			if (second != null) heap.items.addFirst( second );
		}
	}

	public static CurrencyItem roll( float multiplier ) {
		multiplier *= Modifiers.walletDrop();
		if (multiplier <= 0f) return null;
		ArrayList<String> ids = new ArrayList<>();
		for (String t : CurrencyMarket.tradableIds()) {
			if (Currencies.isPermanent( t )) continue;
			ids.add( t );
		}
		if (ids.isEmpty()) return null;
		float[] weights = new float[ids.size()];
		for (int i = 0; i < weights.length; i++) {
			double rel = CurrencyMarket.relativeValue( ids.get( i ) );
			weights[i] = (float) (1.0 / Math.max( 0.0001, rel ));
		}
		String id = ids.get( Random.chances( weights ) );
		BigInteger v = CurrencyMarket.unitValue( id );
		double jitter = 0.6 + Random.Float() * 0.8;
		BigInteger units = new BigDecimal( CurrencyMarket.scale() )
				.multiply( BigDecimal.valueOf( multiplier * jitter ) )
				.divide( new BigDecimal( v ), 0, java.math.RoundingMode.HALF_UP ).toBigInteger();
		if (units.signum() <= 0) units = BigInteger.ONE;
		return new CurrencyItem( id, units );
	}
}
