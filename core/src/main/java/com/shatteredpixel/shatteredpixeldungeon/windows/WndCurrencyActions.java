package com.shatteredpixel.shatteredpixeldungeon.windows;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import com.shatteredpixel.shatteredpixeldungeon.BattlePass;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.currency.BattlePassCurrencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyConvert;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyLog;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyTrend;
import com.shatteredpixel.shatteredpixeldungeon.currency.MobCurrency;
import com.shatteredpixel.shatteredpixeldungeon.currency.RunReward;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HungryCharm;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.TypeMastery;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class WndCurrencyActions extends WndOptions {

	private final String id;
	private final int page;

	public WndCurrencyActions( String id, int page ) {
		super( Currencies.displayName( id ), body( id ), labels( id ) );
		this.id = id;
		this.page = page;
	}

	private static boolean reward( String id ) {
		return RunReward.isReward( id );
	}

	private static String body( String id ) {
		if (!Currencies.isPermanent( id )) {
			return Messages.get( WndWallet.class, "tag_run" ) + "\n"
					+ Messages.get( WndCurrencyActions.class, "balance", Big.fmt( Currencies.get( id ) ) ) + "\n"
					+ Messages.get( WndCurrencyActions.class, "value_run", String.format( "%.2f", CurrencyConvert.base( id ) ) );
		}
		int tier = RunReward.tierOf( id );
		StringBuilder sb = new StringBuilder();
		sb.append( tier >= 0
				? Messages.get( WndCurrencyActions.class, "tag_tier", Messages.get( RunReward.class, "tier_" + tier ) )
				: Messages.get( WndCurrencyActions.class, "tag_plain" ) );
		sb.append( "\n" ).append( Messages.get( WndCurrencyActions.class, "balance", Big.fmt( Currencies.get( id ) ) ) );

		int kind = RunReward.kindOf( id );
		if (kind >= 0) {
			String date = new SimpleDateFormat( "yyyy-MM-dd", Locale.US ).format( new Date( RunReward.stampOf( id ) ) );
			sb.append( "\n" ).append( Messages.get( WndCurrencyActions.class, "source",
					Messages.get( RunReward.class, RunReward.KIND_KEY[kind] ), date ) );
		}

		double base = CurrencyConvert.base( id );
		if (base > 0) {
			int dir = CurrencyTrend.direction( id );
			sb.append( "\n" ).append( Messages.get( WndCurrencyActions.class, "value",
					String.format( "%.2f", base ), String.format( "%.2f", CurrencyConvert.worth( id ) ) ) );
			sb.append( "\n" ).append( Messages.get( WndCurrencyActions.class, "trend",
					CurrencyTrend.percent( id ),
					Messages.get( WndCurrencyActions.class, dir > 0 ? "rising" : dir < 0 ? "falling" : "steady" ) ) );
			ArrayList<String> targets = CurrencyConvert.targets( id );
			int shown = 0;
			for (String t : targets) {
				if (shown++ >= 3) break;
				sb.append( "\n" ).append( Messages.get( WndCurrencyActions.class, "rate_line",
						Currencies.displayName( t ), CurrencyConvert.rate( id, t ) ) );
			}
		}

		ArrayList<CurrencyLog.Entry> recent = CurrencyLog.recent( id, 3 );
		if (!recent.isEmpty()) {
			sb.append( "\n\n" ).append( Messages.get( WndCurrencyActions.class, "recent" ) );
			for (CurrencyLog.Entry e : recent) sb.append( "\n" ).append( CurrencyLog.format( e ) );
		}
		return sb.toString();
	}

	private static String[] keysFor( String id ) {
		if (!Currencies.isPermanent( id )) return new String[]{ "forge", "history", "back" };
		if (MobCurrency.isMob( id )) return new String[]{ "convert", "forge", "history", "back" };
		if (BattlePassCurrencies.isBattlePass( id )) return new String[]{ "convert", "history", "back" };
		if (TypeMastery.isMastery( id )) return new String[]{ "history", "back" };
		return new String[]{ "convert", "burn", "fuse", "rename", "remove", "history", "back" };
	}

	private static String[] labels( String id ) {
		String[] keys = keysFor( id );
		String[] out = new String[keys.length];
		for (int i = 0; i < keys.length; i++) out[i] = Messages.get( WndCurrencyActions.class, keys[i] );
		return out;
	}

	@Override
	protected boolean enabled( int index ) {
		return true;
	}

	private void reopen() {
		GameScene.show( new WndWallet( page ) );
	}

	private void again() {
		GameScene.show( new WndCurrencyActions( id, page ) );
	}

	@Override
	protected void onSelect( int index ) {
		String[] keys = keysFor( id );
		String key = index >= 0 && index < keys.length ? keys[index] : "back";
		switch (key) {
			case "convert": convert(); break;
			case "burn": burn(); break;
			case "fuse": fuse(); break;
			case "forge": forge(); break;
			case "rename": rename(); break;
			case "remove": removeName(); break;
			case "history": GameScene.show( new WndCurrencyLog( id, page ) ); break;
			default: reopen();
		}
	}

	private interface Calc {
		BigInteger[] calc( BigInteger amount );
		boolean apply( BigInteger amount );
		String done( BigInteger[] result );
	}

	private void chooser( final String titleKey, final String body, final Calc calc ) {
		final String cid = id;
		final int pg = page;
		final BigInteger have = Currencies.get( cid );
		final BigInteger[] amounts = new BigInteger[]{ have, have.shiftRight( 1 ), have.divide( BigInteger.valueOf( 4 ) ) };
		String[] keys = { "amt_all", "amt_half", "amt_quarter" };
		String[] rows = new String[4];
		for (int i = 0; i < 3; i++) {
			BigInteger[] p = calc.calc( amounts[i] );
			rows[i] = Messages.get( WndCurrencyActions.class, keys[i], Big.fmt( p[0] ), Big.fmt( p[1] ) );
		}
		rows[3] = Messages.get( WndCurrencyActions.class, "back" );
		GameScene.show( new WndOptions( Messages.get( WndCurrencyActions.class, titleKey, Currencies.displayName( cid ) ), body, rows ) {
			@Override
			protected boolean enabled( int i ) {
				return i >= 3 || calc.calc( amounts[i] )[1].signum() > 0;
			}

			@Override
			protected void onSelect( int i ) {
				if (i < 3) {
					BigInteger[] p = calc.calc( amounts[i] );
					if (calc.apply( amounts[i] )) GLog.p( calc.done( p ) );
				}
				GameScene.show( new WndCurrencyActions( cid, pg ) );
			}
		} );
	}

	private static final int TARGETS_PER_PAGE = 8;

	private void pickTarget( final String titleKey, String bodyText, final ArrayList<String> targets, final TargetPick pick ) {
		pickTarget( titleKey, bodyText, targets, pick, 0 );
	}

	private void pickTarget( final String titleKey, final String bodyText, final ArrayList<String> targets, final TargetPick pick, int targetPage ) {
		final String from = id;
		final int pg = page;
		final int pages = Math.max( 1, (targets.size() + TARGETS_PER_PAGE - 1) / TARGETS_PER_PAGE );
		final int cur = Math.max( 0, Math.min( targetPage, pages - 1 ) );
		final int start = cur * TARGETS_PER_PAGE;
		final int end = Math.min( targets.size(), start + TARGETS_PER_PAGE );
		final ArrayList<String> rows = new ArrayList<>();
		for (int i = start; i < end; i++) rows.add( pick.row( targets.get( i ) ) );
		final int countOnPage = end - start;
		final int prevIndex = pages > 1 ? rows.size() : -1;
		if (pages > 1) rows.add( Messages.get( WndCurrencyActions.class, "prev_page" ) );
		final int nextIndex = pages > 1 ? rows.size() : -1;
		if (pages > 1) rows.add( Messages.get( WndCurrencyActions.class, "next_page" ) );
		final int backIndex = rows.size();
		rows.add( Messages.get( WndCurrencyActions.class, "back" ) );
		String body = pages > 1 ? bodyText + "\n" + Messages.get( WndCurrencyActions.class, "page_label", cur + 1, pages ) : bodyText;
		GameScene.show( new WndOptions( Messages.get( WndCurrencyActions.class, titleKey, Currencies.displayName( from ) ), body, rows.toArray( new String[0] ) ) {
			@Override
			protected boolean enabled( int i ) {
				if (i == prevIndex) return cur > 0;
				if (i == nextIndex) return cur < pages - 1;
				return true;
			}

			@Override
			protected void onSelect( int i ) {
				if (i == backIndex) {
					GameScene.show( new WndCurrencyActions( from, pg ) );
				} else if (i == prevIndex) {
					pickTarget( titleKey, bodyText, targets, pick, cur - 1 );
				} else if (i == nextIndex) {
					pickTarget( titleKey, bodyText, targets, pick, cur + 1 );
				} else if (i >= 0 && i < countOnPage) {
					pick.chosen( targets.get( start + i ) );
				}
			}
		} );
	}

	private interface TargetPick {
		String row( String target );
		void chosen( String target );
	}

	private void convert() {
		final String from = id;
		if (Currencies.get( from ).signum() <= 0) {
			GLog.w( Messages.get( this, "empty" ) );
			again();
			return;
		}
		if (!CurrencyConvert.convertible( from )) {
			GLog.w( Messages.get( this, "no_value" ) );
			again();
			return;
		}
		ArrayList<String> targets = CurrencyConvert.targets( from );
		if (targets.isEmpty()) {
			GLog.w( Messages.get( this, "no_target" ) );
			again();
			return;
		}
		pickTarget( "convert_title", Messages.get( this, "convert_body", Big.fmt( Currencies.get( from ) ) ), targets, new TargetPick() {
			@Override
			public String row( String t ) {
				return Messages.get( WndCurrencyActions.class, "target_row", Currencies.displayName( t ), CurrencyConvert.rate( from, t ) );
			}

			@Override
			public void chosen( final String to ) {
				chooser( "convert_title", Messages.get( WndCurrencyActions.class, "amount_body", Currencies.displayName( to ), CurrencyConvert.rate( from, to ) ),
						new Calc() {
							public BigInteger[] calc( BigInteger a ) { return CurrencyConvert.preview( from, to, a ); }
							public boolean apply( BigInteger a ) { return CurrencyConvert.convert( from, to, a ); }
							public String done( BigInteger[] r ) {
								return Messages.get( WndCurrencyActions.class, "converted", Currencies.fmt( from, r[0] ), Currencies.fmt( to, r[1] ) );
							}
						} );
			}
		} );
	}

	private void burn() {
		final String from = id;
		if (Currencies.get( from ).signum() <= 0) {
			GLog.w( Messages.get( this, "empty" ) );
			again();
			return;
		}
		if (!CurrencyConvert.convertible( from )) {
			GLog.w( Messages.get( this, "no_value" ) );
			again();
			return;
		}
		chooser( "burn_title", Messages.get( this, "burn_body" ), new Calc() {
			public BigInteger[] calc( BigInteger a ) { return CurrencyConvert.burnPreview( from, a ); }
			public boolean apply( BigInteger a ) { return CurrencyConvert.burn( from, a ); }
			public String done( BigInteger[] r ) {
				return Messages.get( WndCurrencyActions.class, "burned", Currencies.fmt( from, r[0] ), Currencies.fmt( Currencies.RUBY, r[1] ) );
			}
		} );
	}

	private void fuse() {
		final String from = id;
		if (!CurrencyConvert.canFuse( from )) {
			GLog.w( Messages.get( this, "cannot_fuse" ) );
			again();
			return;
		}
		ArrayList<String> targets = CurrencyConvert.fuseTargets( from );
		if (targets.isEmpty()) {
			GLog.w( Messages.get( this, "no_fuse_target" ) );
			again();
			return;
		}
		pickTarget( "fuse_title", Messages.get( this, "fuse_body", CurrencyConvert.FUSE_IN, CurrencyConvert.FUSE_OUT ), targets, new TargetPick() {
			@Override
			public String row( String t ) {
				return Currencies.displayName( t );
			}

			@Override
			public void chosen( final String to ) {
				chooser( "fuse_title", Messages.get( WndCurrencyActions.class, "fuse_body", CurrencyConvert.FUSE_IN, CurrencyConvert.FUSE_OUT ),
						new Calc() {
							public BigInteger[] calc( BigInteger a ) { return CurrencyConvert.fusePreview( from, to, a ); }
							public boolean apply( BigInteger a ) { return CurrencyConvert.fuse( from, to, a ); }
							public String done( BigInteger[] r ) {
								return Messages.get( WndCurrencyActions.class, "fused", Currencies.fmt( from, r[0] ), Currencies.fmt( to, r[1] ) );
							}
						} );
			}
		} );
	}

	private void forge() {
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()) {
			GLog.w( Messages.get( this, "forge_in_run" ) );
			again();
			return;
		}
		if (!CurrencyConvert.charmable( id )) {
			GLog.w( Messages.get( this, "no_value" ) );
			again();
			return;
		}
		final String cid = id;
		final int pg = page;
		final BigInteger cost = HungryCharm.forgeCost( cid );
		GameScene.show( new WndOptions( Messages.get( this, "forge_title", Currencies.displayName( cid ) ),
				Messages.get( this, "forge_body", Currencies.fmt( cid, cost ), Currencies.displayName( cid ) ),
				Messages.get( this, "forge_yes" ), Messages.get( this, "back" ) ) {
			@Override
			protected void onSelect( int i ) {
				if (i == 0) {
					if (!Currencies.spend( cid, cost )) {
						GLog.w( Messages.get( WndCurrencyActions.class, "forge_poor", Currencies.fmt( cid, cost ) ) );
					} else {
						HungryCharm charm = new HungryCharm().set( cid );
						if (!charm.collect()) {
							Dungeon.level.drop( charm, Dungeon.hero.pos ).sprite.drop();
						}
						GLog.p( Messages.get( WndCurrencyActions.class, "forged", Currencies.displayName( cid ) ) );
					}
				}
				GameScene.show( new WndCurrencyActions( cid, pg ) );
			}
		} );
	}

	private void rename() {
		if (!reward( id )) {
			GLog.w( Messages.get( this, "cannot_rename" ) );
			again();
			return;
		}
		final String cid = id;
		final int pg = page;
		GameScene.show( new WndTextInput( Messages.get( this, "rename_title", RunReward.nounOf( cid ) ),
				Messages.get( this, "rename_body", RunReward.nounOf( cid ), RunReward.MAX_NAME ),
				RunReward.prefixOf( cid ), RunReward.MAX_NAME, false,
				Messages.get( this, "rename_ok" ), Messages.get( this, "rename_cancel" ) ) {
			@Override
			public void onSelect( boolean positive, String text ) {
				if (positive && !RunReward.rename( cid, text )) {
					GLog.w( Messages.get( WndCurrencyActions.class, "rename_invalid" ) );
				}
				GameScene.show( new WndWallet( pg ) );
			}
		} );
	}

	private void removeName() {
		if (!reward( id )) {
			GLog.w( Messages.get( this, "cannot_remove" ) );
			again();
			return;
		}
		if (Currencies.get( id ).signum() > 0) {
			GLog.w( Messages.get( this, "not_empty" ) );
			again();
			return;
		}
		final String cid = id;
		final int pg = page;
		GameScene.show( new WndOptions( Messages.get( this, "remove_title", Currencies.displayName( cid ) ),
				Messages.get( this, "remove_body" ),
				Messages.get( this, "remove_yes" ), Messages.get( this, "back" ) ) {
			@Override
			protected void onSelect( int i ) {
				if (i == 0) RunReward.remove( cid );
				GameScene.show( new WndWallet( pg ) );
			}
		} );
	}
}
