package com.shatteredpixel.shatteredpixeldungeon.actors.elements;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.utils.Bundle;

public class ElementMark extends Buff {

	private static final String UNTIL = "until";

	private float[] until = new float[Elements.COUNT];

	public void mark( int element, float turns ) {
		until[element] = Math.max( until[element], Actor.now() + turns );
	}

	public boolean has( int element ) {
		return until[element] > Actor.now();
	}

	public void clear( int element ) {
		until[element] = 0f;
	}

	@Override
	public boolean act() {
		boolean any = false;
		for (int i = 0; i < until.length; i++) {
			if (until[i] > Actor.now()) any = true;
		}
		if (!any) {
			detach();
			return true;
		}
		spend( TICK );
		return true;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		for (int i = 0; i < until.length; i++) bundle.put( UNTIL + i, until[i] );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		for (int i = 0; i < until.length; i++) until[i] = bundle.getFloat( UNTIL + i );
	}
}
