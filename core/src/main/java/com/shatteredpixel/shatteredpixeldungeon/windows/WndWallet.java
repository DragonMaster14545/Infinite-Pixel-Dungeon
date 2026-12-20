package com.shatteredpixel.shatteredpixeldungeon.windows;

import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.currency.BattlePassCurrencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.WalletFolders;
import com.shatteredpixel.shatteredpixeldungeon.utils.Folders;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyShop;
import com.shatteredpixel.shatteredpixeldungeon.currency.MobCurrency;
import com.shatteredpixel.shatteredpixeldungeon.currency.StockMarket;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.TypeMastery;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.currency.RunReward;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.PointerArea;

public class WndWallet extends Window {

	private static final int W = 128;
	private static final int PAGE = 6;
	private static final int ROW = 20;
	private static final int GAP = 2;

	private static String cur = "";
	private static boolean moveMode = false;

	public WndWallet( int page ) {
		super();

		final WalletFolders wf = WalletFolders.INSTANCE;
		ArrayList<String> everyId = Currencies.ids( true, false );
		if (!cur.isEmpty() && !Folders.exists( wf.allFolders(), cur )) cur = "";
		ArrayList<String> ids = new ArrayList<>();
		for (String id : everyId) if (wf.folderOf( id ).equals( cur )) ids.add( id );
		final ArrayList<String> subs = Folders.children( wf.allFolders(), cur );
		int nf = subs.size();
		int pages = Math.max( 1, (ids.size() + nf + PAGE - 1) / PAGE );
		final int p = Math.max( 0, Math.min( pages - 1, page ) );

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( this, "title", p + 1, pages ) + ( cur.isEmpty() ? "" : " " + Folders.label( cur ) ), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (W - title.width()) / 2f, GAP );
		add( title );

		float y = title.bottom() + GAP * 2;
		int from = p * PAGE;
		int to = Math.min( ids.size() + nf, from + PAGE );

		for (int i = from; i < to; i++) {
			if (i < nf) {
				final String sub = subs.get( i );
				ColorBlock fb = new ColorBlock( W, ROW - 2, moveMode ? 0x99524A1A : 0x99404A52 );
				fb.y = y;
				add( fb );
				RenderedTextBlock fname = PixelScene.renderTextBlock( "[+] " + Folders.leaf( sub ) + " (" + wf.countIn( sub, everyId ) + ")", 7 );
				fname.setPos( 3, y + ( ROW - 2 - fname.height() ) / 2f );
				add( fname );
				PointerArea farea = new PointerArea( 0, y, W, ROW ) {
					@Override
					protected void onClick( PointerEvent event ) {
						if (moveMode) {
							GameScene.show( new WndFolderPick( Messages.get( WndWallet.class, "move_folder" ), wf.allFolders(), Folders.parent( sub ), sub,
									new WndFolderPick.Callback() {
										@Override
										public void onPick( String path ) {
											WndFolderMenu.moveFolder( wf, sub, path, new WndFolderMenu.Callback() {
												@Override
												public void onDone( String newCurrent ) {
													WndWallet.this.hide();
													GameScene.show( new WndWallet( p ) );
												}
											} );
										}
									} ) );
						} else {
							cur = sub;
							hide();
							GameScene.show( new WndWallet( 0 ) );
						}
					}
				};
				add( farea );
				y += ROW;
				continue;
			}
			String id = ids.get( i - nf );
			int rgb = Currencies.color( id );

			ColorBlock swatch = new ColorBlock( 4, ROW - 4, 0xFF000000 | rgb );
			swatch.x = 0;
			swatch.y = y + 2;
			add( swatch );

			RenderedTextBlock name = PixelScene.renderTextBlock( Currencies.displayName( id ), 6 );
			name.hardlight( rgb );
			name.setPos( 7, y + 2 );
			add( name );

			boolean perm = Currencies.isPermanent( id );
			boolean battlepass = BattlePassCurrencies.isBattlePass( id );
			boolean mob = MobCurrency.isMob( id );
			boolean mastery = TypeMastery.isMastery( id );
			int tier = RunReward.tierOf( id );
			String tag;
			if (!perm) {
				tag = Messages.get( this, "tag_run" );
			} else if (tier >= 0) {
				tag = Messages.get( this, "tag_permanent_tier", Messages.get( RunReward.class, "tier_" + tier ) );
			} else {
				tag = Messages.get( this, "tag_permanent" );
			}
			if (battlepass) {
				tag = Messages.get( this, "tag_battlepass" );
			} else if (mob) {
				tag = Messages.get( this, "tag_mob" );
			} else if (mastery) {
				tag = Messages.get( this, "tag_mastery" );
			}
			RenderedTextBlock label = PixelScene.renderTextBlock( tag, 5 );
			label.hardlight( perm ? (tier >= 0 ? RunReward.tierColor( tier ) : 0xFFCC44) : 0x888888 );
			label.setPos( 7, y + 11 );
			add( label );

			RenderedTextBlock amount = PixelScene.renderTextBlock( Big.fmt( Currencies.get( id ) ), 6 );
			amount.setPos( W - amount.width(), y + (ROW - amount.height()) / 2f );
			add( amount );

			if (moveMode || !Currencies.isBuiltin( id )) {
				final String cid = id;
				PointerArea area = new PointerArea( 0, y, W, ROW ) {
					@Override
					protected void onClick( PointerEvent event ) {
						if (moveMode) {
							GameScene.show( new WndFolderPick( Messages.get( WndWallet.class, "move_currency" ), wf.allFolders(), wf.folderOf( cid ), null,
									new WndFolderPick.Callback() {
										@Override
										public void onPick( String path ) {
											wf.assign( cid, path );
											WndWallet.this.hide();
											GameScene.show( new WndWallet( p ) );
										}
									} ) );
							return;
						}
						hide();
						GameScene.show( new WndCurrencyActions( cid, p ) );
					}
				};
				add( area );
			}

			y += ROW;
		}

		if (ids.isEmpty()) {
			RenderedTextBlock none = PixelScene.renderTextBlock( Messages.get( this, "none" ), 6 );
			none.maxWidth( W );
			none.setPos( 0, y );
			add( none );
			y = none.bottom();
		}

		RenderedTextBlock hint = PixelScene.renderTextBlock( Messages.get( this, "hint" ), 5 );
		hint.hardlight( 0x888888 );
		hint.maxWidth( W );
		hint.setPos( 0, y + GAP );
		add( hint );
		y = hint.bottom();

		y += GAP * 2;
		float third = (W - GAP * 2) / 3f;

		RedButton prev = new RedButton( "<", 7 ) {
			@Override
			public void onClick() {
				hide();
				GameScene.show( new WndWallet( p - 1 ) );
			}
		};
		prev.enable( p > 0 );
		prev.setRect( 0, y, third, 16 );
		add( prev );

		RedButton close = new RedButton( Messages.get( this, "close" ), 7 ) {
			@Override
			public void onClick() {
				hide();
			}
		};
		close.setRect( third + GAP, y, third, 16 );
		add( close );

		RedButton next = new RedButton( ">", 7 ) {
			@Override
			public void onClick() {
				hide();
				GameScene.show( new WndWallet( p + 1 ) );
			}
		};
		next.enable( p < pages - 1 );
		next.setRect( (third + GAP) * 2, y, third, 16 );
		add( next );
		y += 16 + GAP;

		float thirdF = (W - GAP * 2) / 3f;
		RedButton up = new RedButton( Messages.get( this, "up" ), 7 ) {
			@Override
			public void onClick() {
				cur = Folders.parent( cur );
				hide();
				GameScene.show( new WndWallet( 0 ) );
			}
		};
		up.enable( !cur.isEmpty() );
		up.setRect( 0, y, thirdF, 14 );
		add( up );

		RedButton folderMenu = new RedButton( Messages.get( this, "folders" ), 7 ) {
			@Override
			public void onClick() {
				WndFolderMenu.show( wf, cur, new WndFolderMenu.Callback() {
					@Override
					public void onDone( String newCurrent ) {
						cur = newCurrent;
						WndWallet.this.hide();
						GameScene.show( new WndWallet( 0 ) );
					}
				} );
			}
		};
		folderMenu.setRect( thirdF + GAP, y, thirdF, 14 );
		add( folderMenu );

		RedButton moveBtn = new RedButton( Messages.get( this, moveMode ? "move_on" : "move_off" ), 7 ) {
			@Override
			public void onClick() {
				moveMode = !moveMode;
				hide();
				GameScene.show( new WndWallet( p ) );
			}
		};
		moveBtn.setRect( (thirdF + GAP) * 2, y, thirdF, 14 );
		add( moveBtn );
		y += 14 + GAP;

		RedButton log = new RedButton( Messages.get( this, "log" ), 7 ) {
			@Override
			public void onClick() {
				hide();
				GameScene.show( new WndCurrencyLog( null, p ) );
			}
		};
		log.setRect( 0, y, W, 14 );
		add( log );
		y += 14 + GAP;

		RedButton stocksRun = new RedButton( Messages.get( this, "stocks_run" ), 7 ) {
			@Override
			public void onClick() {
				hide();
				GameScene.show( new WndStocks( StockMarket.RUN ) );
			}
		};
		stocksRun.setRect( 0, y, W, 14 );
		add( stocksRun );
		y += 14 + GAP;

		RedButton stocksPerm = new RedButton( Messages.get( this, "stocks_perm" ), 7 ) {
			@Override
			public void onClick() {
				hide();
				GameScene.show( new WndStocks( StockMarket.PERM ) );
			}
		};
		stocksPerm.setRect( 0, y, W, 14 );
		add( stocksPerm );
		y += 14 + GAP;

		RedButton shopPerm = new RedButton( Messages.get( this, "shop_perm" ), 7 ) {
			@Override
			public void onClick() {
				hide();
				GameScene.show( new WndCurrencyShop( CurrencyShop.PERMANENT ) );
			}
		};
		shopPerm.setRect( 0, y, W, 14 );
		add( shopPerm );
		y += 14 + GAP;

		RedButton shopTemp = new RedButton( Messages.get( this, "shop_temp" ), 7 ) {
			@Override
			public void onClick() {
				hide();
				GameScene.show( new WndCurrencyShop( CurrencyShop.TEMPORARY ) );
			}
		};
		shopTemp.setRect( 0, y, W, 14 );
		shopTemp.enable( Dungeon.hero != null );
		add( shopTemp );
		y += 14 + GAP;

		resize( W, (int) y );
	}
}
