package com.shatteredpixel.shatteredpixeldungeon.currency;

import java.math.BigInteger;
import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndCurrencyPick;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTradeItem;

public class CurrencyTrade {

	private static String trend( Item item, String id ) {
		int pct = CurrencyMarket.percent( item, id );
		if (pct == 0) return "";
		return " (" + (pct > 0 ? "+" : "") + pct + "%)";
	}

	public static void chooseBuy( final Heap heap, final Window trade ) {
		final Item item = heap.peek();
		if (item == null) return;
		BigInteger gold = Shopkeeper.sellPrice( item );
		ArrayList<WndCurrencyPick.Option> options = new ArrayList<>();
		for (String id : CurrencyMarket.tradableIds()) {
			BigInteger cost = CurrencyMarket.buyCost( item, gold, id );
			if (cost == null) continue;
			WndCurrencyPick.Option o = new WndCurrencyPick.Option();
			o.id = id;
			o.color = Currencies.color( id );
			o.enabled = Currencies.canAfford( id, cost );
			o.label = Messages.get( CurrencyTrade.class, "row_buy", Currencies.displayName( id ),
					Big.fmt( cost ), Big.fmt( Currencies.get( id ) ), trend( item, id ) );
			options.add( o );
		}
		GameScene.show( new WndCurrencyPick( Messages.get( CurrencyTrade.class, "buy_title" ),
				Messages.get( CurrencyTrade.class, "buy_body" ), options, new WndCurrencyPick.Picker() {
			@Override
			public void onPick( String id ) {
				trade.hide();
				buy( heap, id );
			}
		} ) );
	}

	public static boolean buy( Heap heap, String id ) {
		Item peek = heap.peek();
		if (peek == null) return false;
		BigInteger cost = CurrencyMarket.buyCost( peek, Shopkeeper.sellPrice( peek ), id );
		if (cost == null || !Currencies.canAfford( id, cost )) {
			GLog.w( Messages.get( CurrencyTrade.class, "cannot_afford" ) );
			return false;
		}
		Item item = heap.pickUp();
		if (item == null) return false;
		Currencies.spend( id, cost );
		CurrencyMarket.onBought( item, id );
		item.wereOofed = false;
		if (!item.doPickUp( Dungeon.hero )) {
			Dungeon.level.drop( item, heap.pos ).sprite.drop();
		}
		GLog.i( Messages.get( CurrencyTrade.class, "paid", Currencies.fmt( id, cost ) ) );
		return true;
	}

	public static void chooseSell( final Item item, final Shopkeeper shop, final Window trade,
			final WndTradeItem.SellCall sell ) {
		BigInteger gold = item.value();
		ArrayList<WndCurrencyPick.Option> options = new ArrayList<>();
		for (String id : CurrencyMarket.tradableIds()) {
			BigInteger payout = CurrencyMarket.sellPayout( item, gold, id );
			if (payout == null) continue;
			WndCurrencyPick.Option o = new WndCurrencyPick.Option();
			o.id = id;
			o.color = Currencies.color( id );
			o.enabled = payout.signum() > 0;
			o.label = Messages.get( CurrencyTrade.class, "row_sell", Currencies.displayName( id ),
					Big.fmt( payout ), trend( item, id ) );
			options.add( o );
		}
		GameScene.show( new WndCurrencyPick( Messages.get( CurrencyTrade.class, "sell_title" ),
				Messages.get( CurrencyTrade.class, "sell_body" ), options, new WndCurrencyPick.Picker() {
			@Override
			public void onPick( String id ) {
				sell.sell( item, shop, id );
				trade.hide();
			}
		} ) );
	}

	public static void payout( Item item, String id ) {
		Hero hero = Dungeon.hero;
		if (id == null) {
			new Gold( item.value() ).doPickUp( hero );
			return;
		}
		BigInteger units = CurrencyMarket.sellPayout( item, item.value(), id );
		if (units == null || units.signum() <= 0) {
			new Gold( item.value() ).doPickUp( hero );
			return;
		}
		CurrencyMarket.onSold( item, id );
		Currencies.add( id, units );
		hero.sprite.showStatus( Currencies.color( id ), "+" + Big.fmt( units ) + " " + Currencies.displayName( id ) );
		GLog.p( Messages.get( CurrencyTrade.class, "received", Currencies.fmt( id, units ) ) );
	}
}
