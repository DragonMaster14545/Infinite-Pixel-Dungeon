package com.shatteredpixel.shatteredpixeldungeon.windows;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashSet;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyMarket;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyTrade;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ShulkerBox;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.VaultLink;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemGrid;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

public class WndMultiSelect extends Window {

	public static final int SELL = 0;
	public static final int ENERGIZE = 1;

	private static final int WIDTH = 140;
	private static final int GAP = 2;
	private static final int BTN_H = 16;

	private final int mode;
	private final Shopkeeper shop;
	private final Runnable back;
	private final LinkedHashSet<Item> picked = new LinkedHashSet<>();

	private final RenderedTextBlock summary;
	private ItemGrid.Grid grid = null;
	private final ScrollPane pane;
	private final Component content;
	private final RedButton action;
	private RedButton currencyBtn = null;
	private final float listH;

	public WndMultiSelect( int mode, Shopkeeper shop, Runnable back ) {
		super();
		this.mode = mode;
		this.shop = shop;
		this.back = back;

		if (WndBag.INSTANCE != null) {
			WndBag.INSTANCE.hide();
		}
		WndBag.INSTANCE = this;

		float y = 0;

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( this, mode == SELL ? "title_sell" : "title_energize" ), 9 );
		title.hardlight( TITLE_COLOR );
		title.maxWidth( WIDTH );
		title.setPos( 0, y );
		add( title );
		y += 11 + GAP;

		summary = PixelScene.renderTextBlock( "", 7 );
		summary.maxWidth( WIDTH );
		summary.hardlight( mode == SELL ? 0xFFE060 : 0x60E0FF );
		summary.setPos( 0, y );
		add( summary );
		float lineH = PixelScene.renderTextBlock( "A", 7 ).height();
		y += lineH * 2 + GAP;

		float half = ( WIDTH - GAP ) / 2f;

		RedButton all = new RedButton( Messages.get( this, "select_all" ), 7 ) {
			@Override
			public void onClick() {
				picked.clear();
				picked.addAll( eligible() );
				refresh();
			}
		};
		all.setRect( 0, y, half, BTN_H );
		add( all );

		RedButton none = new RedButton( Messages.get( this, "clear" ), 7 ) {
			@Override
			public void onClick() {
				picked.clear();
				refresh();
			}
		};
		none.setRect( half + GAP, y, half, BTN_H );
		add( none );
		y += BTN_H + GAP;

		int buttons = mode == SELL ? 3 : 2;
		float footer = BTN_H * buttons + GAP * buttons;
		int count = Math.max( 1, eligible().size() );
		float maxList = PixelScene.uiCamera.height - 60 - y - footer - chrome.marginVer();
		listH = Math.max( ItemGrid.TILE * 3, Math.min( ItemGrid.rowsHeight( WIDTH, count ), maxList ) );

		resize( WIDTH, (int) Math.ceil( y + listH + GAP + footer ) );

		pane = new ScrollPane(new Component()) {
            @Override
            public void onClick(float x, float y) {
                if (grid != null) grid.click(x, y);
            }
        };
		add( pane );
		pane.setRect( 0, y, WIDTH, listH );
		content = pane.content();

		y += listH + GAP;

		action = new RedButton( "" ) {
			@Override
			public void onClick() {
				perform( null );
			}
		};
		action.setRect( 0, y, WIDTH, BTN_H );
		add( action );
		y += BTN_H + GAP;

		if (mode == SELL) {
			currencyBtn = new RedButton( Messages.get( this, "sell_currency" ) ) {
				@Override
				public void onClick() {
					chooseCurrency();
				}
			};
			currencyBtn.setRect( 0, y, WIDTH, BTN_H );
			add( currencyBtn );
			y += BTN_H + GAP;
		}

		RedButton backBtn = new RedButton( Messages.get( this, "back" ) ) {
			@Override
			public void onClick() {
				hide();
				if (WndMultiSelect.this.back != null) WndMultiSelect.this.back.run();
			}
		};
		backBtn.setRect( 0, y, WIDTH, BTN_H );
		add( backBtn );

		refresh();
	}

	public static void showEnergizeChoice() {
		WndOptions options = new WndOptions(
				Messages.get( WndMultiSelect.class, "choose_title" ),
				Messages.get( WndMultiSelect.class, "choose_body" ),
				Messages.get( WndMultiSelect.class, "choose_one" ),
				Messages.get( WndMultiSelect.class, "choose_many" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) {
					WndEnergizeItem.openItemSelector();
				} else if (index == 1) {
					open( new WndMultiSelect( ENERGIZE, null, null ) );
				}
			}
		};
		open( options );
	}

	public static void open( Window window ) {
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			GameScene.show( window );
		} else {
			ShatteredPixelDungeon.scene().addToFront( window );
		}
	}

	private boolean allowed( Item item ) {
		if (item instanceof Gold || item instanceof Bag || item instanceof Key || item instanceof Amulet
				|| item instanceof ShulkerBox || item instanceof VaultLink) return false;
		Hero hero = Dungeon.hero;
		if (hero != null && item.isEquipped( hero )) return false;
		if (mode == SELL) return Shopkeeper.canSell( item );
		return item.energyVal().signum() > 0;
	}

	private ArrayList<Item> eligible() {
		ArrayList<Item> list = new ArrayList<>();
		if (Dungeon.hero != null) collect( Dungeon.hero.belongings.backpack, list );
		return list;
	}

	private void collect( Bag bag, ArrayList<Item> out ) {
		for (Item item : bag.items.toArray( new Item[0] )) {
			if (item instanceof Bag) {
				collect( (Bag) item, out );
			}
			if (allowed( item )) out.add( item );
		}
	}

	private BigInteger worth( Item item ) {
		return mode == SELL ? item.value() : item.energyVal();
	}

	private String unit() {
		return Messages.get( this, mode == SELL ? "unit_gold" : "unit_energy" );
	}

	private void refresh() {
		ListRefresh.defer( this, new Runnable() {
			@Override
			public void run() {
				build();
			}
		} );
	}

	private void build() {
		if (isDestroyed()) return;

		ArrayList<Item> items = eligible();
		picked.retainAll( items );

		BigInteger total = BigInteger.ZERO;
		for (Item item : picked) total = total.add( worth( item ) );
		summary.text( Messages.get( this, "summary", picked.size(), items.size(), Big.fmt( total ), unit() ) );

		action.text( Messages.get( this, mode == SELL ? "sell" : "energize", picked.size(), Big.fmt( total ), unit() ) );
		action.enable( !picked.isEmpty() );
		if (currencyBtn != null) currencyBtn.enable( !picked.isEmpty() );

		float scrollY = content.camera != null ? content.camera.scroll.y : 0;
		ListRefresh.clear( content );

		float cy = 0;
		grid = null;
		if (items.isEmpty()) {
			RenderedTextBlock empty = PixelScene.renderTextBlock( Messages.get( this, "empty" ), 7 );
			empty.maxWidth( WIDTH );
			empty.hardlight( 0x808080 );
			empty.setPos( 0, 2 );
			content.add( empty );
			cy = empty.height() + 4;
		} else {
			grid = ItemGrid.fill( content, WIDTH, items, new ItemGrid.Listener() {
				@Override
				public void onTap( int index, Item item ) {
					if (picked.contains( item )) {
						picked.remove( item );
					} else {
						picked.add( item );
					}
					refresh();
				}

				@Override
				public int state( int index, Item item ) {
					return picked.contains( item ) ? ItemGrid.MARKED : ItemGrid.NORMAL;
				}
			} );
			cy = grid.height;
		}

		content.setSize( WIDTH, cy );
		pane.setSize( WIDTH, listH );
		pane.scrollTo( 0, scrollY );
	}

	private ArrayList<Item> chosenItems() {
		ArrayList<Item> chosen = new ArrayList<>();
		for (Item item : picked) {
			if (Dungeon.hero != null && Dungeon.hero.belongings.backpack.contains( item ) && allowed( item )) chosen.add( item );
		}
		return chosen;
	}

	private void chooseCurrency() {
		final ArrayList<Item> chosen = chosenItems();
		if (chosen.isEmpty()) {
			refresh();
			return;
		}
		ArrayList<WndCurrencyPick.Option> options = new ArrayList<>();
		for (String id : CurrencyMarket.tradableIds()) {
			BigInteger payout = BigInteger.ZERO;
			for (Item item : chosen) {
				BigInteger p = CurrencyMarket.sellPayout( item, item.value(), id );
				if (p != null) payout = payout.add( p );
			}
			WndCurrencyPick.Option o = new WndCurrencyPick.Option();
			o.id = id;
			o.color = Currencies.color( id );
			o.enabled = payout.signum() > 0;
			o.label = Messages.get( CurrencyTrade.class, "row_sell", Currencies.displayName( id ), Big.fmt( payout ), "" );
			options.add( o );
		}
		GameScene.show( new WndCurrencyPick( Messages.get( CurrencyTrade.class, "sell_title" ),
				Messages.get( this, "currency_body", chosen.size() ), options, new WndCurrencyPick.Picker() {
			@Override
			public void onPick( String id ) {
				perform( id );
			}
		} ) );
	}

	private void perform( final String currencyId ) {
		final ArrayList<Item> chosen = chosenItems();
		if (chosen.isEmpty()) {
			refresh();
			return;
		}

		boolean risky = false;
		for (Item item : chosen) {
			if (item.isUpgradable() && item.level().compareTo( BigInteger.ZERO ) > 0) {
				risky = true;
				break;
			}
		}

		if (!risky) {
			execute( chosen, currencyId );
			return;
		}

		BigInteger total = BigInteger.ZERO;
		for (Item item : chosen) total = total.add( worth( item ) );

		GameScene.show( new WndOptions(
				Messages.get( this, "confirm_title" ),
				Messages.get( this, "confirm_body", chosen.size(), Big.fmt( total ), unit() ),
				Messages.get( this, "yes" ),
				Messages.get( this, "no" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) execute( chosen, currencyId );
			}
		} );
	}

	private void execute( ArrayList<Item> chosen, String currencyId ) {
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return;

		BigInteger total = BigInteger.ZERO;
		int count = 0;

		if (mode == SELL) {
			for (Item item : chosen) {
				if (!allowed( item ) || !hero.belongings.backpack.contains( item )) continue;
				BigInteger value = item.value();
				if (currencyId != null) {
					BigInteger units = CurrencyMarket.sellPayout( item, value, currencyId );
					if (units != null && units.signum() > 0) value = units;
				}
				WndTradeItem.sell( item, shop, currencyId );
				total = total.add( value );
				count++;
			}
		} else {
			boolean alchemy = ShatteredPixelDungeon.scene() instanceof AlchemyScene;
			for (Item item : chosen) {
				if (!allowed( item ) || !hero.belongings.backpack.contains( item )) continue;
				BigInteger value = item.energyVal();
				item.detachAll( hero.belongings.backpack );
				item.identify();
				if (alchemy) {
					Dungeon.energy = Dungeon.energy.add( value );
				}
				total = total.add( value );
				count++;
			}
			if (count > 0) {
				if (alchemy) {
					( (AlchemyScene) ShatteredPixelDungeon.scene() ).createEnergy();
				} else {
					hero.spend( -hero.cooldown() );
					new EnergyCrystal( total ).doPickUp( hero );
				}
			}
		}

		if (count > 0) {
			Sample.INSTANCE.play( Assets.Sounds.GOLD );
			GLog.p( Messages.get( this, mode == SELL ? "done_sell" : "done_energize", count, Big.fmt( total ) ) );
		}

		picked.clear();
		refresh();
	}

	@Override
	public void hide() {
		super.hide();
		if (WndBag.INSTANCE == this) {
			WndBag.INSTANCE = null;
		}
	}
}
