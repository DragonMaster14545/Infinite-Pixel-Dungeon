package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.cards.Card;
import com.shatteredpixel.shatteredpixeldungeon.cards.CardCollection;
import com.shatteredpixel.shatteredpixeldungeon.cards.Duel;
import com.shatteredpixel.shatteredpixeldungeon.cards.DuelRewards;
import com.shatteredpixel.shatteredpixeldungeon.cards.Opponents;
import com.shatteredpixel.shatteredpixeldungeon.cards.Relics;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.HorizontalScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import java.util.ArrayList;

public class WndDuel extends Window {

	private static final int GAP = 2;
	private static final int HEAD_H = 11;
	private static final int INTENT_H = 10;
	private static final int NEXT_H = 8;
	private static final int PLAYER_H = 24;
	private static final int BTN_H = 18;
	private static final int BAR_H = 7;
	private static final int BADGE_W = 15;
	private static final int RELIC = 10;
	private static final int[] ENEMY_H = { 32, 28, 26 };
	private static final int[] INFO_H = { 36, 31, 27 };
	private static final int[] TILE_H = { 50, 46, 42 };
	private static final int[] DESC_LINES = { 3, 2, 2 };

	private static final String[] FX_KEY = { "pop_hit", "pop_hit", "pop_blocked", "pop_blocked", "pop_block", "pop_heal", "pop_heal", "pop_poison", "pop_poison", "pop_block" };
	private static final int[] FX_COLOR = { 0xFFAA66, 0xFF5555, 0x88BBFF, 0x88BBFF, 0x77AAEE, 0x77EE77, 0x77EE77, 0xBB77FF, 0xBB77FF, 0x77AAEE };
	private static final boolean[] FX_ON_ENEMY = { true, false, true, false, false, false, true, true, false, true };

	private final Duel d;
	private final boolean wide;
	private final int w;
	private final int h;
	private final int lw;
	private final int lvl;
	private final int logLines;
	private final boolean showNext;
	private final ArrayList<String> relics;
	private Component root;
	private HorizontalScrollPane strip;
	private float stripScroll = 0f;
	private int sel = -1;
	private boolean finished = false;
	private boolean endSound = false;
	private float enemyCx = 0f;
	private float enemyCy = 0f;
	private float playerCx = 0f;
	private float playerCy = 0f;

	private static String m( String key, Object... args ) {
		return Messages.get( WndDuel.class, key, args );
	}

	private static int logFor( int lvl, boolean wide ) {
		return wide ? ( lvl == 0 ? 4 : 3 ) : ( lvl == 0 ? 2 : 1 );
	}

	private static int leftNeed( int lvl, boolean wide, int extra ) {
		return HEAD_H + GAP + ENEMY_H[lvl] + GAP + INTENT_H + extra + GAP + PLAYER_H + GAP + logFor( lvl, wide ) * 7;
	}

	private static int rightNeed( int lvl ) {
		return INFO_H[lvl] + GAP + TILE_H[lvl] + 3 + GAP + BTN_H;
	}

	private static int need( int lvl, boolean wide, int extra ) {
		if ( wide ) return Math.max( leftNeed( lvl, true, extra ), rightNeed( lvl ) );
		return leftNeed( lvl, false, extra ) + GAP + rightNeed( lvl );
	}

	public WndDuel( Opponents.Opp opp, int tier, boolean elite ) {
		super();
		CardCollection cc = CardCollection.INSTANCE;
		String hero = CardCollection.heroKey();
		cc.ensureHero( hero );
		relics = cc.activeRelics( hero );
		int depth = Math.max( 1, Dungeon.depth );
		d = new Duel( opp, tier, elite, cc.deckCards( hero ), cc.heroMaxHp(), relics, depth );
		d.p.str += cc.heroStrength();
		showNext = d.has( "crystal_ball" );
		float camW = PixelScene.uiCamera.width;
		float camH = PixelScene.uiCamera.height;
		wide = PixelScene.landscape() && camW >= 220;
		if ( wide ) {
			w = (int) Math.min( 236, camW - 8 );
			lw = Math.min( 118, w / 2 );
		} else {
			w = (int) Math.min( 148, camW - 8 );
			lw = w;
		}
		int avail = (int) camH - 12;
		int extra = showNext ? NEXT_H : 0;
		int pick = 2;
		for (int i = 0; i < 3; i++) {
			if ( need( i, wide, extra ) <= avail ) {
				pick = i;
				break;
			}
		}
		lvl = pick;
		logLines = logFor( lvl, wide );
		h = need( lvl, wide, extra );
		resize( w, h );
		build();
	}

	private void refresh() {
		ListRefresh.defer( this, new Runnable() {
			@Override
			public void run() {
				rebuild();
			}
		} );
	}

	private void rebuild() {
		if ( root != null ) {
			if ( strip != null && strip.content().camera != null ) stripScroll = strip.content().camera.scroll.x;
			remove( root );
			root.destroy();
		}
		build();
	}

	private RedButton button( String label, int size, float x, float y, float bw, float bh, final Runnable r ) {
		RedButton b = new RedButton( WndPagedChoice.fit( label, bw - 4 ), size ) {
			@Override
			public void onClick() {
				r.run();
			}
		};
		b.setRect( x, y, bw, bh );
		root.add( b );
		return b;
	}

	private RenderedTextBlock text( String s, int size, float x, float y, int width, int lines, int color ) {
		RenderedTextBlock t = CardArt.clamp( s, size, width, lines );
		t.hardlight( color );
		t.setPos( x, y );
		root.add( t );
		return t;
	}

	private void bar( float x, float y, float width, int hp, int max, int color ) {
		ColorBlock bg = new ColorBlock( width, BAR_H, 0xFF1A1A1E );
		bg.x = x;
		bg.y = y;
		root.add( bg );
		int fill = max <= 0 ? 0 : (int) ( ( width - 2 ) * Math.max( 0, hp ) / (float) max );
		if ( hp > 0 && fill < 1 ) fill = 1;
		ColorBlock fg = new ColorBlock( fill, BAR_H - 2, color );
		fg.x = x + 1;
		fg.y = y + 1;
		root.add( fg );
		RenderedTextBlock t = PixelScene.renderTextBlock( Math.max( 0, hp ) + "/" + max, 5 );
		t.setPos( x + ( width - t.width() ) / 2f, y + ( BAR_H - t.height() ) / 2f );
		root.add( t );
	}

	private void badge( float x, float y, int value ) {
		ColorBlock bg = new ColorBlock( BADGE_W, BAR_H, value > 0 ? 0xFF2D5C99 : 0xFF2A2D33 );
		bg.x = x;
		bg.y = y;
		root.add( bg );
		RenderedTextBlock t = PixelScene.renderTextBlock( String.valueOf( value ), 5 );
		t.hardlight( value > 0 ? 0xFFFFFF : 0x777777 );
		t.setPos( x + ( BADGE_W - t.width() ) / 2f, y + ( BAR_H - t.height() ) / 2f );
		root.add( t );
	}

	private int intentColor( Opponents.Move mv ) {
		switch ( mv.type ) {
			case ATK: case DRAIN: case ATKBLK: return 0xFF8866;
			case BLK: return 0x88BBFF;
			case STR: return 0xFFCC66;
			case HEAL: return 0x99FF99;
			default: return 0xCC99FF;
		}
	}

	private String costText( Card c ) {
		if ( !c.playable() ) return "-";
		if ( c.isX() ) return "X";
		return String.valueOf( d.costOf( c ) );
	}

	private String kindName( Card c ) {
		return m( "k_" + c.kind.name().toLowerCase() );
	}

	private void build() {
		root = new Component();
		add( root );
		strip = null;
		if ( sel >= d.hand.size() ) sel = -1;
		float y = head( 0, 0, lw );
		y += GAP;
		y = enemyPanel( 0, y, lw ) + GAP;
		y = intentRow( 0, y, lw ) + GAP;
		y = playerPanel( 0, y, lw ) + GAP;
		logSection( 0, y, lw );
		float rx = wide ? lw + 2 * GAP : 0;
		int rw = wide ? w - lw - 2 * GAP : w;
		float ry = wide ? 0 : y + logLines * 7 + GAP;
		float bottom = wide ? h : ry + rightNeed( lvl );
		if ( d.over ) {
			result( rx, ry, rw, bottom - ry );
			return;
		}
		info( rx, ry, rw );
		float hy = ry + INFO_H[lvl] + GAP;
		hand( rx, hy, rw );
		buttons( rx, bottom - BTN_H, rw );
	}

	private float head( float x, float y, int width ) {
		String s = m( "head", d.turn, d.drawPile.size(), d.discard.size(), d.exhausted.size() );
		RenderedTextBlock t = CardArt.clamp( s, 5, width, 1 );
		t.hardlight( 0xB8B8B8 );
		t.setPos( x, y + ( HEAD_H - t.height() ) / 2f );
		root.add( t );
		return y + HEAD_H;
	}

	private float enemyPanel( float x, float y, int width ) {
		int eh = ENEMY_H[lvl];
		int box = eh - 2;
		ColorBlock backdrop = new ColorBlock( box, box, 0xFF1D1F23 );
		backdrop.x = x;
		backdrop.y = y;
		root.add( backdrop );
		Image art = CardArt.opponent( d.opp.id );
		CardArt.place( art, x, y, box );
		root.add( art );
		enemyCx = x + box / 2f;
		enemyCy = y + box / 3f;
		float tx = x + box + 4;
		int tw = (int) ( width - box - 4 );
		String tag = Opponents.tierName( d.tier ) + ( d.elite ? ", " + m( "elite" ) : "" );
		int nameColor = d.opp.boss ? 0xFFAA55 : ( d.elite ? 0xFF77DD : 0xFF9999 );
		text( m( "o_" + d.opp.id ) + " (" + tag + ")", 6, tx, y, tw, 1, nameColor );
		float by = y + 9;
		badge( tx, by, d.e.block );
		bar( tx + BADGE_W + 2, by, tw - BADGE_W - 2, d.e.hp, d.e.max, 0xFFB03030 );
		String st = d.statusText( d.e );
		if ( !st.isEmpty() ) text( st, 5, tx, by + BAR_H + 3, tw, eh >= 32 ? 2 : 1, 0xE0C8C8 );
		return y + eh;
	}

	private float intentRow( float x, float y, int width ) {
		float end = y + INTENT_H + ( showNext ? NEXT_H : 0 );
		if ( d.over ) return end;
		String s = m( "intent", d.intentText() );
		if ( d.intentIsAttack() ) {
			int loss = d.expectedLoss();
			s += " " + ( loss > 0 ? m( "intent_take", loss ) : m( "intent_safe" ) );
		}
		text( s, 6, x, y, width, 1, intentColor( d.intent ) );
		if ( showNext ) {
			String n = d.nextText();
			if ( !n.isEmpty() ) text( m( "intent_next", n ), 5, x, y + INTENT_H, width, 1, 0x9A9A9A );
		}
		return end;
	}

	private float playerPanel( float x, float y, int width ) {
		int pips = Math.max( d.maxEnergy, d.energy );
		boolean showPips = pips <= 6;
		RenderedTextBlock energyText = PixelScene.renderTextBlock( d.energy + "/" + d.maxEnergy, 7 );
		energyText.hardlight( 0xFFD24A );
		float eW = energyText.width() + ( showPips ? 3 + pips * 7 : 0 );
		float ex = x + width - eW;
		energyText.setPos( ex, y + ( BAR_H - energyText.height() ) / 2f );
		root.add( energyText );
		if ( showPips ) {
			float px = ex + energyText.width() + 3;
			for (int i = 0; i < pips; i++) {
				ColorBlock pip = new ColorBlock( 5, 5, i < d.energy ? 0xFFFFC933 : 0xFF3B3B44 );
				pip.x = px + i * 7;
				pip.y = y + 1;
				root.add( pip );
			}
		}
		badge( x, y, d.p.block );
		bar( x + BADGE_W + 2, y, ex - x - BADGE_W - 6, d.p.hp, d.p.max, 0xFF3AA64A );
		playerCx = x + width / 3f;
		playerCy = y - 2;
		int relicW = relics.isEmpty() ? 0 : relics.size() * ( RELIC + 1 ) + 2;
		String st = d.statusText( d.p );
		if ( !st.isEmpty() ) text( st, 5, x, y + BAR_H + 4, width - relicW, 2, 0xC8E0C8 );
		for (int i = 0; i < relics.size(); i++) {
			RelicIcon ri = new RelicIcon( relics.get( i ) );
			ri.setRect( x + width - ( i + 1 ) * ( RELIC + 1 ), y + BAR_H + 5, RELIC, RELIC );
			root.add( ri );
		}
		return y + PLAYER_H;
	}

	private void logSection( float x, float y, int width ) {
		int from = Math.max( 0, d.log.size() - logLines );
		for (int i = from; i < d.log.size(); i++) {
			text( d.log.get( i ), 5, x, y, width, 1, i == d.log.size() - 1 ? 0xDDDDDD : 0x8E8E8E );
			y += 7;
		}
	}

	private void info( float x, float y, int width ) {
		if ( sel >= 0 && sel < d.hand.size() ) {
			Card c = d.hand.get( sel );
			String head = c.name() + "  [" + costText( c ) + "]  " + kindName( c ) + ", " + c.rarityName();
			text( head, 6, x, y, width, 1, c.rarityColor() );
			text( c.desc(), 5, x, y + 8, width, DESC_LINES[lvl], 0xFFFFFF );
			String pv = preview( c );
			if ( !pv.isEmpty() ) text( pv, 5, x, y + INFO_H[lvl] - 7, width, 1, 0xFFDD88 );
		} else {
			text( m( "tap" ), 5, x, y + 2, width, 3, 0x909090 );
		}
	}

	private String preview( Card c ) {
		ArrayList<String> parts = new ArrayList<>();
		if ( !c.playable() ) {
			parts.add( m( "pv_cant" ) );
		} else {
			int hit = d.previewHit( c );
			if ( hit > 0 ) {
				if ( c.isX() ) parts.add( m( "pv_xhit", hit ) );
				else if ( c.hits > 1 ) parts.add( m( "pv_hits", hit, c.hits ) );
				else parts.add( m( "pv_hit", hit ) );
			}
			if ( c.block > 0 ) parts.add( m( "pv_block", d.p.frail > 0 ? c.block * 3 / 4 : c.block ) );
			if ( !d.canPlay( sel ) ) parts.add( m( "pv_need", d.costOf( c ), d.energy ) );
		}
		StringBuilder s = new StringBuilder();
		for (int i = 0; i < parts.size(); i++) {
			if ( i > 0 ) s.append( "  " );
			s.append( parts.get( i ) );
		}
		return s.toString();
	}

	private void hand( float x, float y, int width ) {
		int th = TILE_H[lvl];
		int n = d.hand.size();
		if ( n == 0 ) {
			text( m( "no_cards" ), 6, x, y + th / 2f - 4, width, 2, 0x909090 );
			return;
		}
		final HorizontalScrollPane pane = new HorizontalScrollPane( new Component() );
		root.add( pane );
		strip = pane;
		Component content = pane.content();
		int step = CardTile.W + GAP;
		int total = n * step - GAP;
		float off = total < width ? ( width - total ) / 2f : 0f;
		for (int i = 0; i < n; i++) {
			final int idx = i;
			Card c = d.hand.get( i );
			int hit = d.previewHit( c );
			String left = "";
			if ( hit > 0 ) left = c.isX() ? hit + "xX" : ( c.hits > 1 ? hit + "x" + c.hits : String.valueOf( hit ) );
			String right = c.block > 0 ? String.valueOf( d.p.frail > 0 ? c.block * 3 / 4 : c.block ) : "";
			CardTile tile = new CardTile( c, costText( c ), d.canPlay( i ), i == sel, left, right ) {
				@Override
				public void onClick() {
					if ( pane.dragged() ) return;
					tap( idx );
				}
			};
			content.add( tile );
			tile.setRect( off + i * step, 0, CardTile.W, th );
		}
		content.setSize( Math.max( width, total ), th + 3 );
		pane.setRect( x, y, width, th + 3 );
		float want = stripScroll;
		if ( sel >= 0 ) {
			float sx = off + sel * step;
			if ( sx < want ) want = sx - 2;
			else if ( sx + CardTile.W > want + width ) want = sx + CardTile.W - width + 2;
		}
		pane.scrollTo( Math.max( 0, want ), 0 );
	}

	private void buttons( float x, float y, int width ) {
		float third = ( width - 2 * GAP ) / 3f;
		RedButton play = button( m( "play" ), 7, x, y, third, BTN_H, new Runnable() {
			@Override
			public void run() {
				playSelected();
			}
		} );
		play.enable( sel >= 0 && sel < d.hand.size() && d.canPlay( sel ) );
		boolean anyPlayable = false;
		for (int i = 0; i < d.hand.size() && !anyPlayable; i++) anyPlayable = d.canPlay( i );
		RedButton end = button( m( "end_turn" ), 7, x + third + GAP, y, third, BTN_H, new Runnable() {
			@Override
			public void run() {
				endTurn();
			}
		} );
		if ( !anyPlayable ) end.textColor( 0x99FF99 );
		button( m( "forfeit" ), 7, x + 2 * ( third + GAP ), y, third, BTN_H, new Runnable() {
			@Override
			public void run() {
				confirmForfeit();
			}
		} );
	}

	private void result( float x, float y, int width, float height ) {
		boolean won = d.won;
		RenderedTextBlock t = PixelScene.renderTextBlock( m( won ? "won" : "lost" ), 9 );
		t.hardlight( won ? 0x99FF99 : 0xFF9999 );
		t.setPos( x + ( width - t.width() ) / 2f, y + 2 );
		root.add( t );
		float yy = y + t.height() + 8;
		RenderedTextBlock s = PixelScene.renderTextBlock( m( "summary", d.turn, d.totalPlayed ), 6 );
		s.maxWidth( width );
		s.setPos( x, yy );
		root.add( s );
		yy += s.height() + 5;
		if ( won ) {
			int left = DuelRewards.paidLeft();
			String info = left > 0 ? m( "reward_ok", left, DuelRewards.PAID_PER_FLOOR ) : m( "reward_capped", DuelRewards.PAID_PER_FLOOR );
			RenderedTextBlock r = PixelScene.renderTextBlock( info, 6 );
			r.maxWidth( width );
			r.hardlight( left > 0 ? 0xFFDD88 : 0xFF9988 );
			r.setPos( x, yy );
			root.add( r );
		}
		button( m( won ? "claim" : "close" ), 7, x, y + height - BTN_H, width, BTN_H, new Runnable() {
			@Override
			public void run() {
				finish();
			}
		} );
	}

	private void tap( int idx ) {
		if ( d.over || idx < 0 || idx >= d.hand.size() ) return;
		if ( sel == idx ) {
			playSelected();
		} else {
			sel = idx;
			refresh();
		}
	}

	private void playSelected() {
		if ( d.over || sel < 0 || sel >= d.hand.size() ) return;
		if ( !d.canPlay( sel ) ) {
			pop( m( "pop_need" ), 0xFFCC66, false, 0 );
			return;
		}
		if ( d.play( sel ) ) {
			sel = -1;
			afterAction();
		}
	}

	private void endTurn() {
		if ( d.over ) return;
		sel = -1;
		stripScroll = 0f;
		d.endTurn();
		afterAction();
	}

	private void afterAction() {
		if ( sel >= d.hand.size() ) sel = -1;
		processFx();
		if ( d.over && !endSound ) {
			endSound = true;
			Sample.INSTANCE.play( d.won ? Assets.Sounds.LEVELUP : Assets.Sounds.DEGRADE );
		}
		refresh();
	}

	private void processFx() {
		ArrayList<int[]> list = d.takeFx();
		if ( list.isEmpty() ) return;
		int[] sum = new int[FX_KEY.length];
		for (int[] f : list) if ( f[0] >= 0 && f[0] < sum.length ) sum[f[0]] += f[1];
		int[] order = {
				Duel.FX_ENEMY_HIT, Duel.FX_ENEMY_BLOCKED, Duel.FX_ENEMY_POISON, Duel.FX_ENEMY_HEAL, Duel.FX_ENEMY_BLOCK,
				Duel.FX_PLAYER_HIT, Duel.FX_PLAYER_BLOCKED, Duel.FX_PLAYER_POISON, Duel.FX_PLAYER_HEAL, Duel.FX_PLAYER_BLOCK
		};
		int enemySlot = 0;
		int playerSlot = 0;
		for (int type : order) {
			if ( sum[type] <= 0 ) continue;
			boolean enemy = FX_ON_ENEMY[type];
			int slot = enemy ? enemySlot++ : playerSlot++;
			if ( slot > 3 ) continue;
			pop( m( FX_KEY[type], sum[type] ), FX_COLOR[type], enemy, slot );
		}
		if ( sum[Duel.FX_ENEMY_HIT] > 0 ) {
			Sample.INSTANCE.play( sum[Duel.FX_ENEMY_HIT] >= 15 ? Assets.Sounds.HIT_STRONG : Assets.Sounds.HIT );
		} else if ( sum[Duel.FX_ENEMY_BLOCKED] > 0 ) {
			Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY );
		}
		if ( sum[Duel.FX_PLAYER_HIT] > 0 ) {
			Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
		} else if ( sum[Duel.FX_PLAYER_BLOCKED] > 0 ) {
			Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY );
		} else if ( sum[Duel.FX_PLAYER_HEAL] > 0 ) {
			Sample.INSTANCE.play( Assets.Sounds.DRINK );
		}
	}

	private void pop( String s, int color, boolean enemy, int slot ) {
		float px = enemy ? enemyCx : playerCx;
		float py = ( enemy ? enemyCy : playerCy ) - slot * 8;
		add( new Pop( s, color, px, py ) );
	}

	private void confirmForfeit() {
		if ( d.over ) return;
		GameScene.show( new WndOptions( m( "forfeit_title" ), m( "forfeit_body" ), m( "forfeit_yes" ), m( "forfeit_no" ) ) {
			@Override
			protected void onSelect( int index ) {
				if ( index == 0 ) {
					finished = true;
					WndDuel.this.hide();
				}
			}
		} );
	}

	private void finish() {
		if ( finished ) return;
		finished = true;
		hide();
		if ( d.won ) DuelRewards.give( d.opp, d.tier, d.elite );
	}

	@Override
	public void onBackPressed() {
		if ( d.over ) finish(); else confirmForfeit();
	}

	private static class Pop extends Component {

		private static final float LIFE = 0.9f;

		private final RenderedTextBlock t;
		private final float x0;
		private final float y0;
		private float age = 0f;

		Pop( String s, int color, float px, float py ) {
			super();
			t = PixelScene.renderTextBlock( s, 8 );
			t.hardlight( color );
			add( t );
			x0 = px - t.width() / 2f;
			y0 = py;
			t.setPos( x0, y0 );
		}

		@Override
		public void update() {
			super.update();
			age += Game.elapsed;
			if ( age >= LIFE ) {
				if ( parent != null ) parent.erase( this );
				destroy();
				return;
			}
			float k = age / LIFE;
			t.setPos( x0, y0 - 14 * k );
			t.alpha( k < 0.55f ? 1f : ( 1f - k ) / 0.45f );
		}
	}

	private static class RelicIcon extends Button {

		private final String id;
		private final Image icon;

		RelicIcon( String id ) {
			super();
			this.id = id;
			icon = CardArt.relic( id );
			add( icon );
		}

		@Override
		protected void layout() {
			super.layout();
			CardArt.place( icon, x, y, width );
		}

		@Override
		public void onClick() {
			GameScene.show( new WndMessage( Relics.name( id ) + "\n\n" + Relics.desc( id ) ) );
		}
	}
}
