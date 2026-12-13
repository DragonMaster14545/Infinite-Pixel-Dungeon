package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.utils.Bundle;

public class ShopLedger extends Buff {

	{
		revivePersists = true;
	}

	public int depth = -1;
	public long mask = 0;

	private static final String DEPTH = "depth";
	private static final String MASK = "mask";

	public static ShopLedger get() {
		ShopLedger l = Buff.affect( Dungeon.hero, ShopLedger.class );
		if (l.depth != Dungeon.depth) {
			l.depth = Dungeon.depth;
			l.mask = 0;
		}
		return l;
	}

	@Override
	public boolean act() {
		spend( TICK * 1000 );
		return true;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DEPTH, depth );
		bundle.put( MASK, Long.toString( mask ) );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		depth = bundle.getInt( DEPTH );
		try {
			mask = Long.parseLong( bundle.getString( MASK ) );
		} catch (Exception e) {
			mask = 0;
		}
	}
}
