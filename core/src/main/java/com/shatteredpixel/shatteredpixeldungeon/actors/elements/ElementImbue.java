package com.shatteredpixel.shatteredpixeldungeon.actors.elements;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class ElementImbue extends Buff {

	public static final float DURATION = 200f;

	{
		type = buffType.POSITIVE;
	}

	public int element = 0;
	private float left = DURATION;

	public void set( int element ) {
		this.element = element;
		this.left = DURATION;
	}

	@Override
	public boolean act() {
		left -= TICK;
		if (left <= 0f) {
			detach();
		} else {
			spend( TICK );
		}
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.FIRE;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( Elements.COLOR[element] );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( (int) left );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", Elements.name( element ), (int) left );
	}

	private static final String ELEMENT = "element";
	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ELEMENT, element );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		element = bundle.getInt( ELEMENT );
		left = bundle.getFloat( LEFT );
	}
}
