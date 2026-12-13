package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.RentedVaultLink;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyShop;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;

import java.util.ArrayList;

public class WndCurrencyShop extends WndOptions {

	private final int shop;
	private final ArrayList<CurrencyShop.Offer> shown;
	private static ArrayList<CurrencyShop.Offer> pending;

	public WndCurrencyShop( int shop ) {
		this( shop, visible( CurrencyShop.offers( shop ) ) );
	}

	private WndCurrencyShop( int shop, ArrayList<CurrencyShop.Offer> shown ) {
		super( Messages.get( WndCurrencyShop.class, shop == CurrencyShop.PERMANENT ? "title_perm" : "title_temp" ),
				body( shop ), labels( hold( shown ) ) );
		this.shop = shop;
		this.shown = shown;
	}

	private static ArrayList<CurrencyShop.Offer> visible( ArrayList<CurrencyShop.Offer> all ) {
		ArrayList<CurrencyShop.Offer> out = new ArrayList<>();
		for (CurrencyShop.Offer o : all) if (o.visible()) out.add( o );
		return out;
	}

	private static ArrayList<CurrencyShop.Offer> hold( ArrayList<CurrencyShop.Offer> list ) {
		pending = list;
		return list;
	}

	private static String body( int shop ) {
		boolean on = RentedVaultLink.active();
		boolean has = RentedVaultLink.find( Dungeon.hero ) != null;
		String s = Messages.get( WndCurrencyShop.class, shop == CurrencyShop.PERMANENT ? "body_perm" : "body_temp" );
		if (on) {
			s += "\n" + Messages.get( WndCurrencyShop.class, "link_on", RentedVaultLink.turnsLeft() );
		} else if (has) {
			s += "\n" + Messages.get( WndCurrencyShop.class, "link_unequipped", RentedVaultLink.turnsLeft() );
		} else {
			s += "\n" + Messages.get( WndCurrencyShop.class, "link_off" );
		}
		return s;
	}

	private static String[] labels( ArrayList<CurrencyShop.Offer> shown ) {
		String[] out = new String[shown.size() + 2];
		for (int i = 0; i < shown.size(); i++) {
			CurrencyShop.Offer o = shown.get( i );
			out[i] = o.sold ? Messages.get( WndCurrencyShop.class, "sold", o.label() ) : o.label();
		}
		out[shown.size()] = Messages.get( WndCurrencyShop.class, "link_row", CurrencyShop.LINK_TURNS );
		out[shown.size() + 1] = Messages.get( WndCurrencyShop.class, "back" );
		return out;
	}

	@Override
	protected boolean enabled( int index ) {
		ArrayList<CurrencyShop.Offer> list = shown != null ? shown : pending;
		if (index < list.size()) {
			CurrencyShop.Offer o = list.get( index );
			return !o.sold && Currencies.canAfford( o.payId, o.cost() );
		}
		return true;
	}

	@Override
	protected void onSelect( int index ) {
		if (index < shown.size()) {
			confirm( shown.get( index ) );
		} else if (index == shown.size()) {
			linkMenu();
		} else {
			GameScene.show( new WndWallet( 0 ) );
		}
	}

	private void confirm( final CurrencyShop.Offer o ) {
		final int s = shop;
		String info = o.isItem() ? o.item.info() : Messages.get( WndCurrencyShop.class, "lot_info", Big.fmt( o.amount ), Currencies.displayName( o.currency ) );
		GameScene.show( new WndOptions( o.isItem() ? o.item.name() : Currencies.displayName( o.currency ),
				info + "\n\n" + Messages.get( WndCurrencyShop.class, "price", Currencies.fmt( o.payId, o.cost() ) ),
				Messages.get( WndCurrencyShop.class, "buy" ), Messages.get( WndCurrencyShop.class, "back" ) ) {
			@Override
			protected void onSelect( int i ) {
				if (i == 0) CurrencyShop.buy( s, o );
				GameScene.show( new WndCurrencyShop( s ) );
			}
		} );
	}

	private void linkMenu() {
		final int s = shop;
		GameScene.show( new WndOptions( Messages.get( WndCurrencyShop.class, "link_title" ),
				Messages.get( WndCurrencyShop.class, "link_body", CurrencyShop.LINK_TURNS, Math.round( CurrencyShop.LINK_DISCOUNT * 100 ),
						CurrencyShop.LINK_ITEMS - CurrencyShop.BASE_ITEMS, CurrencyShop.LINK_CAP ),
				Messages.get( WndCurrencyShop.class, "pay_ruby", CurrencyShop.LINK_RUBIES ),
				Messages.get( WndCurrencyShop.class, "pay_gold", Big.fmt( CurrencyShop.linkGoldCost() ) ),
				Messages.get( WndCurrencyShop.class, "back" ) ) {
			@Override
			protected boolean enabled( int i ) {
				if (i == 0) return Currencies.canAfford( Currencies.RUBY, java.math.BigInteger.valueOf( CurrencyShop.LINK_RUBIES ) );
				if (i == 1) return Currencies.canAfford( Currencies.GOLD, CurrencyShop.linkGoldCost() );
				return true;
			}

			@Override
			protected void onSelect( int i ) {
				if (i == 0) CurrencyShop.buyLink( true );
				else if (i == 1) CurrencyShop.buyLink( false );
				GameScene.show( new WndCurrencyShop( s ) );
			}
		} );
	}

	@Override
	protected void layoutBody(float pos, String message, String... options){
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		RenderedTextBlock tfMesage = PixelScene.renderTextBlock( 6 );
		tfMesage.text(message, width);
		tfMesage.setPos( 0, pos );
		add( tfMesage );

		pos = tfMesage.bottom() + 2*MARGIN;

		for (int i=0; i < options.length; i++) {
			final int index = i;
			RedButton btn = new RedButton( options[i], 6 ) {
				@Override
				public void onClick() {
					hide();
					onSelect( index );
				}
			};
			if (hasIcon(i)) btn.icon(getIcon(i));
			btn.enable(enabled(i));
			add( btn );

			if (!hasInfo(i)) {
				btn.setRect(0, pos, width, BUTTON_HEIGHT);
			} else {
				btn.setRect(0, pos, width - BUTTON_HEIGHT, BUTTON_HEIGHT);
				IconButton info = new IconButton(Icons.get(Icons.INFO)){
					@Override
					public void onClick() {
						onInfo( index );
					}
				};
				info.setRect(width-BUTTON_HEIGHT, pos, BUTTON_HEIGHT, BUTTON_HEIGHT);
				add(info);
			}

			pos += BUTTON_HEIGHT + MARGIN;
		}

		resize( width, (int)(pos - MARGIN) );
	}
}
