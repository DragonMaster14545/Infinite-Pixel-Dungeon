package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import java.math.BigInteger;
import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyConvert;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

public class HungryCharm extends Artifact {

	public static final double BONUS_PER_LEVEL = 0.10;
	public static final double FEED_VALUE = 25;
	public static final double FORGE_VALUE = 20;
	public static final String AC_FEED = "FEED";

	{
		image = ItemSpriteSheet.ARTIFACT_ARMBAND;
		levelCap = 10;
		defaultAction = AC_FEED;
		levelKnown = true;
		cursed = false;
		cursedKnown = true;
	}

	private String currencyId = null;

	public HungryCharm set( String id ) {
		currencyId = id;
		return this;
	}

	@Override
	public boolean allowMultiple() {
		return true;
	}

	public String currencyId() {
		return currencyId;
	}

	public static BigInteger forgeCost( String id ) {
		return CurrencyConvert.costFor( id, FORGE_VALUE );
	}

	public BigInteger feedCost() {
		if (currencyId == null) return BigInteger.ONE;
		return CurrencyConvert.costFor( currencyId, FEED_VALUE * (level().intValue() + 1) );
	}

	@Override
	public String name() {
		if (currencyId == null) return Messages.get( this, "name" );
		return Messages.get( this, "name_tagged", Currencies.displayName( currencyId ) );
	}

	@Override
	public String desc() {
		if (currencyId == null) return Messages.get( this, "desc_blank" );
		int pct = (int) Math.round( BONUS_PER_LEVEL * level().intValue() * 100 );
		String text = Messages.get( this, "desc", Currencies.displayName( currencyId ), pct );
		if (level().intValue() < levelCap) {
			text += "\n\n" + Messages.get( this, "desc_feed", Currencies.fmt( currencyId, feedCost() ) );
		} else {
			text += "\n\n" + Messages.get( this, "desc_max" );
		}
		return text;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (currencyId != null && level().intValue() < levelCap) actions.add( AC_FEED );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (!AC_FEED.equals( action ) || currencyId == null) return;
		if (level().intValue() >= levelCap) {
			GLog.w( Messages.get( this, "desc_max" ) );
			return;
		}
		BigInteger cost = feedCost();
		if (!Currencies.spend( currencyId, cost )) {
			GLog.w( Messages.get( this, "cannot_afford", Currencies.fmt( currencyId, cost ) ) );
			return;
		}
		upgrade();
		GLog.p( Messages.get( this, "fed", Currencies.fmt( currencyId, cost ), level().toString() ) );
		updateQuickslot();
		hero.spendAndNext( 1f );
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return currencyId == null ? null : new ItemSprite.Glowing( Currencies.color( currencyId ) );
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Appetite();
	}

	public class Appetite extends ArtifactBuff {
		public HungryCharm charm() {
			return HungryCharm.this;
		}
	}

	public static BigInteger boost( Hero hero, String id, BigInteger amount ) {
		if (hero == null || id == null) return amount;
		double pct = 0;
		for (Appetite b : hero.buffs( Appetite.class )) {
			HungryCharm c = b.charm();
			if (id.equals( c.currencyId )) pct += BONUS_PER_LEVEL * c.level().intValue();
		}
		if (pct <= 0) return amount;
		BigInteger scaled = amount.multiply( BigInteger.valueOf( Math.round( (1 + pct) * 100 ) ) ).divide( BigInteger.valueOf( 100 ) );
		return scaled.max( amount );
	}

	private static final String CURRENCY = "charm_currency";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (currencyId != null) bundle.put( CURRENCY, currencyId );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		currencyId = bundle.contains( CURRENCY ) ? bundle.getString( CURRENCY ) : null;
	}
}
