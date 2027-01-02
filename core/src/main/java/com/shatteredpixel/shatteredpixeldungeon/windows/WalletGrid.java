package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.currency.BattlePassCurrencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyShop;
import com.shatteredpixel.shatteredpixeldungeon.currency.MobCurrency;
import com.shatteredpixel.shatteredpixeldungeon.currency.RunReward;
import com.shatteredpixel.shatteredpixeldungeon.currency.StockMarket;
import com.shatteredpixel.shatteredpixeldungeon.currency.WalletFolders;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.TypeMastery;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.Folders;
import com.watabou.noosa.ui.Component;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

public class WalletGrid extends Component {

	private enum Filter { ALL, NONZERO, RUN, PERM, PASS, MOB, MASTERY }

	private enum Sort { NAME, AMOUNT, TYPE }

	private static final int COLS = 4;
	private static final int CELL_H = 28;
	private static final int PAGER_H = 12;
	private static final int GAP = 2;
	private static final int BTN = 14;

	private static Filter filter = Filter.ALL;
	private static Sort sort = Sort.NAME;
	private static String query = "";
	private static String cur = "";
	private static boolean moveMode = false;
	private static int page = 0;

	public Runnable closer;

	private RedButton filterBtn;
	private RedButton sortBtn;
	private RedButton upBtn;
	private RedButton folderBtn;
	private RedButton moveBtn;
	private RedButton searchBtn;
	private RedButton moreBtn;
	private RenderedTextBlock info;
	private RedButton prevBtn;
	private RedButton nextBtn;
	private RenderedTextBlock pageText;
	private float gridTop = 0;
	private float gridH = 40;
	private final ArrayList<Component> cells = new ArrayList<>();
	private RenderedTextBlock emptyText;

	private final ArrayList<String> rowSubs = new ArrayList<>();
	private final ArrayList<String> rowIds = new ArrayList<>();

	@Override
	protected void createChildren() {
		super.createChildren();
		filterBtn = new RedButton( "", 6 ) {
			@Override
			public void onClick() {
				filter = Filter.values()[( filter.ordinal() + 1 ) % Filter.values().length];
				page = 0;
				refresh();
			}
		};
		add( filterBtn );
		sortBtn = new RedButton( "", 6 ) {
			@Override
			public void onClick() {
				sort = Sort.values()[( sort.ordinal() + 1 ) % Sort.values().length];
				page = 0;
				refresh();
			}
		};
		add( sortBtn );
		upBtn = new RedButton( Messages.get( WndWallet.class, "up" ), 6 ) {
			@Override
			public void onClick() {
				cur = Folders.parent( cur );
				page = 0;
				refresh();
			}
		};
		add( upBtn );
		folderBtn = new RedButton( Messages.get( WndWallet.class, "folders" ), 6 ) {
			@Override
			public void onClick() {
				WndFolderMenu.show( WalletFolders.INSTANCE, cur, new WndFolderMenu.Callback() {
					@Override
					public void onDone( String newCurrent ) {
						cur = newCurrent;
						page = 0;
						refresh();
					}
				} );
			}
		};
		add( folderBtn );
		moveBtn = new RedButton( "", 6 ) {
			@Override
			public void onClick() {
				moveMode = !moveMode;
				refresh();
			}
		};
		add( moveBtn );
		searchBtn = new RedButton( "", 6 ) {
			@Override
			public void onClick() {
				search();
			}
		};
		add( searchBtn );
		moreBtn = new RedButton( Messages.get( WndWallet.class, "more" ), 6 ) {
			@Override
			public void onClick() {
				more();
			}
		};
		add( moreBtn );
		info = PixelScene.renderTextBlock( 5 );
		add( info );
		prevBtn = new RedButton( "<", 6 ) {
			@Override
			public void onClick() {
				page = Math.max( 0, page - 1 );
				refresh();
			}
		};
		add( prevBtn );
		nextBtn = new RedButton( ">", 6 ) {
			@Override
			public void onClick() {
				page++;
				refresh();
			}
		};
		add( nextBtn );
		pageText = PixelScene.renderTextBlock( 6 );
		add( pageText );
	}

	@Override
	protected void layout() {
		super.layout();
		if ( filterBtn == null ) return;
		float half = ( width - GAP ) / 2f;
		float third = ( width - 2 * GAP ) / 3f;
		float yy = y;
		filterBtn.setRect( x, yy, half, BTN );
		sortBtn.setRect( x + half + GAP, yy, half, BTN );
		yy += BTN + GAP;
		upBtn.setRect( x, yy, third, BTN );
		folderBtn.setRect( x + third + GAP, yy, third, BTN );
		moveBtn.setRect( x + 2 * ( third + GAP ), yy, third, BTN );
		yy += BTN + GAP;
		info.maxWidth( (int) width );
		info.setPos( x, yy );
		gridTop = yy + 8 + GAP;
		float bottomY = y + height - BTN;
		searchBtn.setRect( x, bottomY, half, BTN );
		moreBtn.setRect( x + half + GAP, bottomY, half, BTN );
		float pagerY = bottomY - GAP - PAGER_H;
		gridH = Math.max( CELL_H, pagerY - GAP - gridTop );
		float pw = Math.max( 20, ( width - 2 * GAP ) / 4f );
		prevBtn.setRect( x, pagerY, pw, PAGER_H );
		nextBtn.setRect( x + width - pw, pagerY, pw, PAGER_H );
		pageCenterY = pagerY;
		dirty = true;
	}

	private float pageCenterY = 0;
	private float checkTimer = 0f;
	private int lastSig = 0;
	private boolean dirty = true;

	private int signature() {
		int h = 17;
		for (String id : Currencies.ids( true, false )) {
			h = h * 31 + id.hashCode();
			h = h * 31 + Currencies.get( id ).hashCode();
		}
		return h * 31 + ( WalletFolders.INSTANCE.allFolders().hashCode() );
	}

	@Override
	public void update() {
		super.update();
		if ( !visible || !active || width <= 0 ) return;
		if ( dirty ) {
			dirty = false;
			lastSig = signature();
			checkTimer = 0.5f;
			build();
			return;
		}
		checkTimer -= com.watabou.noosa.Game.elapsed;
		if ( checkTimer > 0 ) return;
		checkTimer = 0.5f;
		if ( signature() != lastSig ) dirty = true;
	}

	private void refresh() {
		dirty = true;
	}

	private boolean flat() {
		return filter != Filter.ALL || !query.isEmpty();
	}

	private static boolean matches( String id ) {
		switch ( filter ) {
			case NONZERO: if ( Currencies.get( id ).signum() <= 0 ) return false; break;
			case RUN: if ( Currencies.isPermanent( id ) ) return false; break;
			case PERM:
				if ( !Currencies.isPermanent( id ) || BattlePassCurrencies.isBattlePass( id ) || MobCurrency.isMob( id ) || TypeMastery.isMastery( id ) ) return false;
				break;
			case PASS: if ( !BattlePassCurrencies.isBattlePass( id ) ) return false; break;
			case MOB: if ( !MobCurrency.isMob( id ) ) return false; break;
			case MASTERY: if ( !TypeMastery.isMastery( id ) ) return false; break;
			default: break;
		}
		if ( !query.isEmpty() && !Currencies.displayName( id ).toLowerCase().contains( query.toLowerCase() ) ) return false;
		return true;
	}

	private static int rank( String id ) {
		if ( !Currencies.isPermanent( id ) ) return 0;
		if ( BattlePassCurrencies.isBattlePass( id ) ) return 2;
		if ( MobCurrency.isMob( id ) ) return 3;
		if ( TypeMastery.isMastery( id ) ) return 4;
		return 1;
	}

	private void build() {
		if ( width <= 0 || prevBtn == null ) return;
		final WalletFolders wf = WalletFolders.INSTANCE;
		ArrayList<String> every = Currencies.ids( true, false );
		if ( !cur.isEmpty() && !Folders.exists( wf.allFolders(), cur ) ) cur = "";
		rowSubs.clear();
		rowIds.clear();
		boolean flat = flat();
		if ( !flat ) rowSubs.addAll( Folders.children( wf.allFolders(), cur ) );
		for (String id : every) {
			if ( !matches( id ) ) continue;
			if ( !flat && !wf.folderOf( id ).equals( cur ) ) continue;
			rowIds.add( id );
		}
		final HashMap<String, String> names = new HashMap<>();
		for (String id : rowIds) names.put( id, Currencies.displayName( id ) );
		final HashMap<String, BigInteger> amounts = new HashMap<>();
		for (String id : rowIds) amounts.put( id, Currencies.get( id ) );
		Collections.sort( rowIds, new Comparator<String>() {
			@Override
			public int compare( String a, String b ) {
				if ( sort == Sort.AMOUNT ) {
					int c = amounts.get( b ).compareTo( amounts.get( a ) );
					if ( c != 0 ) return c;
				} else if ( sort == Sort.TYPE ) {
					int c = rank( a ) - rank( b );
					if ( c != 0 ) return c;
				}
				return names.get( a ).compareToIgnoreCase( names.get( b ) );
			}
		} );

		filterBtn.text( Messages.get( WndWallet.class, "filter_btn", Messages.get( WndWallet.class, "filter_" + filter.name().toLowerCase() ) ) );
		sortBtn.text( Messages.get( WndWallet.class, "sort_btn", Messages.get( WndWallet.class, "sort_" + sort.name().toLowerCase() ) ) );
		moveBtn.text( Messages.get( WndWallet.class, moveMode ? "move_on" : "move_off" ) );
		upBtn.enable( !cur.isEmpty() && !flat );
		folderBtn.enable( !flat );
		moveBtn.enable( !flat );
		searchBtn.text( query.isEmpty() ? Messages.get( WndWallet.class, "search" ) : Messages.get( WndWallet.class, "search_on", query ) );
		info.text( Messages.get( WndWallet.class, "count", rowIds.size(), every.size() ) + ( flat ? "" : "  " + Folders.label( cur ) ) );

		subCounts.clear();
		for (String sub : rowSubs) subCounts.put( sub, wf.countIn( sub, every ) );
		renderPage();
	}

	private final HashMap<String, Integer> subCounts = new HashMap<>();

	private void clearCells() {
		for (Component c : cells) {
			remove( c );
			c.destroy();
		}
		cells.clear();
		if ( emptyText != null ) {
			remove( emptyText );
			emptyText.destroy();
			emptyText = null;
		}
	}

	private void renderPage() {
		clearCells();
		int total = rowSubs.size() + rowIds.size();
		int rowsPer = Math.max( 1, (int) ( ( gridH + GAP ) / ( CELL_H + GAP ) ) );
		int perPage = rowsPer * COLS;
		int pages = Math.max( 1, ( total + perPage - 1 ) / perPage );
		if ( page >= pages ) page = pages - 1;
		if ( page < 0 ) page = 0;
		prevBtn.enable( page > 0 );
		nextBtn.enable( page < pages - 1 );
		pageText.text( Messages.get( WndWallet.class, "page_of", page + 1, pages ) );
		pageText.setPos( x + ( width - pageText.width() ) / 2f, pageCenterY + ( PAGER_H - pageText.height() ) / 2f );
		if ( total == 0 ) {
			emptyText = PixelScene.renderTextBlock( Messages.get( WndWallet.class, "none" ), 6 );
			emptyText.maxWidth( (int) width );
			emptyText.hardlight( 0x808080 );
			emptyText.setPos( x, gridTop + 2 );
			add( emptyText );
			return;
		}
		float cw = ( width - ( COLS - 1 ) * GAP ) / COLS;
		int from = page * perPage;
		int to = Math.min( total, from + perPage );
		final WalletFolders wf = WalletFolders.INSTANCE;
		for (int i = from; i < to; i++) {
			int k = i - from;
			float cx = x + ( k % COLS ) * ( cw + GAP );
			float cy = gridTop + ( k / COLS ) * ( CELL_H + GAP );
			CurrencyCell cell;
			if ( i < rowSubs.size() ) {
				final String sub = rowSubs.get( i );
				Integer n = subCounts.get( sub );
				cell = new CurrencyCell( "[+] " + Folders.leaf( sub ), String.valueOf( n == null ? 0 : n ), Messages.get( WndWallet.class, "tag_folder" ), 0x88AACC,
						moveMode ? 0xFF524A1A : 0xFF404A52, new Runnable() {
							@Override
							public void run() {
								onFolder( sub );
							}
						} );
			} else {
				final String id = rowIds.get( i - rowSubs.size() );
				int rgb = Currencies.color( id );
				cell = new CurrencyCell( Currencies.displayName( id ), Big.fmt( Currencies.get( id ) ), tagFor( id ).replaceAll( "\\[[^\\]]*\\]", "" ), rgb,
						moveMode ? 0xFF524A1A : 0xFF33352F, new Runnable() {
							@Override
							public void run() {
								onCurrency( id );
							}
						} );
			}
			cell.setRect( cx, cy, cw, CELL_H );
			add( cell );
			cells.add( cell );
		}
	}

	private String tagFor( String id ) {
		boolean perm = Currencies.isPermanent( id );
		int tier = RunReward.tierOf( id );
		if ( BattlePassCurrencies.isBattlePass( id ) ) return Messages.get( WndWallet.class, "tag_battlepass" );
		if ( MobCurrency.isMob( id ) ) return Messages.get( WndWallet.class, "tag_mob" );
		if ( TypeMastery.isMastery( id ) ) return Messages.get( WndWallet.class, "tag_mastery" );
		if ( !perm ) return Messages.get( WndWallet.class, "tag_run" );
		if ( tier >= 0 ) return Messages.get( WndWallet.class, "tag_permanent_tier", Messages.get( RunReward.class, "tier_" + tier ) );
		return Messages.get( WndWallet.class, "tag_permanent" );
	}

	private void close() {
		if ( closer != null ) closer.run();
	}

	private void onFolder( final String sub ) {
		final WalletFolders wf = WalletFolders.INSTANCE;
		if ( moveMode ) {
			GameScene.show( new WndFolderPick( Messages.get( WndWallet.class, "move_folder" ), wf.allFolders(), Folders.parent( sub ), sub,
					new WndFolderPick.Callback() {
						@Override
						public void onPick( String path ) {
							WndFolderMenu.moveFolder( wf, sub, path, new WndFolderMenu.Callback() {
								@Override
								public void onDone( String newCurrent ) {
									refresh();
								}
							} );
						}
					} ) );
		} else {
			cur = sub;
			refresh();
		}
	}

	private void onCurrency( final String id ) {
		final WalletFolders wf = WalletFolders.INSTANCE;
		if ( moveMode ) {
			GameScene.show( new WndFolderPick( Messages.get( WndWallet.class, "move_currency" ), wf.allFolders(), wf.folderOf( id ), null,
					new WndFolderPick.Callback() {
						@Override
						public void onPick( String path ) {
							wf.assign( id, path );
							refresh();
						}
					} ) );
			return;
		}
		if ( Currencies.isBuiltin( id ) ) return;
		close();
		GameScene.show( new WndCurrencyActions( id, 0 ) );
	}

	private void search() {
		GameScene.show( new WndTextInput( Messages.get( WndWallet.class, "search_title" ), Messages.get( WndWallet.class, "search_body" ),
				query, 40, false, Messages.get( WndWallet.class, "search_ok" ), Messages.get( WndWallet.class, "close" ) ) {
			@Override
			public void onSelect( boolean positive, String text ) {
				if ( !positive ) return;
				query = text == null ? "" : text.trim();
				refresh();
			}
		} );
	}

	private void more() {
		GameScene.show( new WndOptions( Messages.get( WndWallet.class, "more" ), Messages.get( WndWallet.class, "more_body" ),
				Messages.get( WndWallet.class, "log" ), Messages.get( WndWallet.class, "stocks_run" ), Messages.get( WndWallet.class, "stocks_perm" ),
				Messages.get( WndWallet.class, "shop_perm" ), Messages.get( WndWallet.class, "shop_temp" ) ) {
			@Override
			protected void onSelect( int index ) {
				switch ( index ) {
					case 0: close(); GameScene.show( new WndCurrencyLog( null, 0 ) ); break;
					case 1: close(); GameScene.show( new WndStocks( StockMarket.RUN ) ); break;
					case 2: close(); GameScene.show( new WndStocks( StockMarket.PERM ) ); break;
					case 3: close(); GameScene.show( new WndCurrencyShop( CurrencyShop.PERMANENT ) ); break;
					default:
						if ( Dungeon.hero != null ) {
							close();
							GameScene.show( new WndCurrencyShop( CurrencyShop.TEMPORARY ) );
						}
				}
			}
		} );
	}
}
