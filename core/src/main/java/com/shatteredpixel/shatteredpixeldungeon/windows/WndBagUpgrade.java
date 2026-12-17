package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyMarket;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.BagQol;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.math.BigInteger;
import java.util.ArrayList;

public class WndBagUpgrade extends WndOptions {

	private final Bag bag;
	private final BagUpgradeDone done;

	public interface BagUpgradeDone {
		void run();
	}

	public WndBagUpgrade( Bag bag, BagUpgradeDone done ) {
		super( new ItemSprite( bag ), Messages.titleCase( bag.name() ),
				Messages.get( WndBagUpgrade.class, "body", BagQol.level( bag ), BagQol.step( bag ), BagQol.cap( bag ),
						BagQol.cap( bag ) + BagQol.step( bag ), Dungeon.gold, BagQol.goldCost( bag ) ),
				Messages.get( WndBagUpgrade.class, "gold", BagQol.goldCost( bag ) ),
				Messages.get( WndBagUpgrade.class, "currency" ),
				Messages.get( WndBagUpgrade.class, "back" ) );
		this.bag = bag;
		this.done = done;
	}

	@Override
	protected boolean enabled( int index ) {
		if (bag == null) return true;
		if (index == 0) return Dungeon.gold.compareTo( BagQol.goldCost( bag ) ) >= 0;
		return true;
	}

	@Override
	protected void onSelect( int index ) {
		final BigInteger cost = BagQol.goldCost( bag );
		if (index == 0) {
			if (Dungeon.gold.compareTo( cost ) < 0) return;
			Dungeon.gold = Dungeon.gold.subtract( cost );
			finish();
		} else if (index == 1) {
			ArrayList<WndCurrencyPick.Option> options = new ArrayList<>();
			for (String id : CurrencyMarket.tradableIds()) {
				if (!Currencies.isPermanent( id )) continue;
				BigInteger unit = CurrencyMarket.unitValue( id );
				if (unit == null) continue;
				BigInteger units = cost.add( unit ).subtract( BigInteger.ONE ).divide( unit ).max( BigInteger.ONE );
				WndCurrencyPick.Option o = new WndCurrencyPick.Option();
				o.id = id;
				o.label = Currencies.displayName( id ) + " x" + units + " (" + Currencies.get( id ) + ")";
				o.color = Currencies.color( id );
				o.enabled = Currencies.canAfford( id, units );
				options.add( o );
			}
			GameScene.show( new WndCurrencyPick( Messages.get( WndBagUpgrade.class, "pick_title" ),
					Messages.get( WndBagUpgrade.class, "pick_body", cost ), options, new WndCurrencyPick.Picker() {
				@Override
				public void onPick( String id ) {
					BigInteger unit = CurrencyMarket.unitValue( id );
					if (unit == null) return;
					BigInteger units = cost.add( unit ).subtract( BigInteger.ONE ).divide( unit ).max( BigInteger.ONE );
					if (Currencies.spend( id, units )) finish();
				}
			} ) );
		}
	}

	private void finish() {
		BagQol.upgrade( bag );
		GLog.p( Messages.get( WndBagUpgrade.class, "done", Messages.titleCase( bag.name() ), BagQol.cap( bag ) ) );
		if (done != null) done.run();
	}
}
