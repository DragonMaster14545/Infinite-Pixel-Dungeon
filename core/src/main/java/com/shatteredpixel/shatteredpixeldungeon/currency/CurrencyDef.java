package com.shatteredpixel.shatteredpixeldungeon.currency;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class CurrencyDef {

	public final String id;
	public String name = null;
	public int color = 0xFFFFFF;
	public int sprite = ItemSpriteSheet.GOLD;
	public boolean permanent = false;
	public double value = 0;

	public CurrencyDef( String id ) {
		this.id = id;
		this.color = Currencies.defaultColor( id );
	}

	public CurrencyDef name( String name ) {
		this.name = name;
		return this;
	}

	public CurrencyDef color( int color ) {
		this.color = color & 0xFFFFFF;
		return this;
	}

	public CurrencyDef sprite( int sprite ) {
		this.sprite = sprite;
		return this;
	}

	public CurrencyDef value( double value ) {
		this.value = value;
		return this;
	}

	public CurrencyDef permanent( boolean permanent ) {
		this.permanent = permanent;
		return this;
	}
}
