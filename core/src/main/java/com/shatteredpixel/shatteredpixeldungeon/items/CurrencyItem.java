package com.shatteredpixel.shatteredpixeldungeon.items;

import java.math.BigInteger;
import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HungryCharm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class CurrencyItem extends Item {

	public String currencyId = "";
	public BigInteger amount = BigInteger.ZERO;

	{
		stackable = false;
		unique = false;
	}

	public CurrencyItem() {
	}

	public CurrencyItem( String id, BigInteger amount ) {
		set( id, amount );
	}

	public static CurrencyItem of( String id, BigInteger amount ) {
		return new CurrencyItem( id, amount );
	}

	public static CurrencyItem of( String id, long amount ) {
		return new CurrencyItem( id, BigInteger.valueOf( amount ) );
	}

	public CurrencyItem set( String id, BigInteger amount ) {
		this.currencyId = id;
		this.amount = amount == null ? BigInteger.ZERO : amount;
		this.image = Currencies.sprite( id );
		return this;
	}

	@Override
	public String name() {
		return Messages.get( this, "name", Currencies.displayName( currencyId ), Big.fmt( amount ) );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", Big.fmt( amount ), Currencies.displayName( currencyId ),
				Messages.get( this, Currencies.isPermanent( currencyId ) ? "permanent" : "run" ) );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>();
	}

	@Override
	public boolean doPickUp( Hero hero, int pos, float time ) {
		BigInteger gain = HungryCharm.boost( hero, currencyId, amount );
		Currencies.add( currencyId, gain );
		GameScene.pickUp( this, pos );
		hero.sprite.showStatus( Currencies.color( currencyId ), "+" + Big.fmt( gain ) + " " + Currencies.displayName( currencyId ) );
		if (time > 0) hero.spendAndNext( TIME_TO_PICK_UP );
		Sample.INSTANCE.play( Assets.Sounds.GOLD, 1, 1, Random.Float( 0.9f, 1.1f ) );
		return true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing( Currencies.color( currencyId ) );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public BigInteger value() {
		return BigInteger.ZERO;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "currency_id", currencyId );
		Big.put( bundle, "currency_amount", amount );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		set( bundle.getString( "currency_id" ), Big.getBig( bundle, "currency_amount" ) );
	}
}
