package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.cards.Card;
import com.shatteredpixel.shatteredpixeldungeon.cards.CardCollection;
import com.shatteredpixel.shatteredpixeldungeon.cards.Cards;
import com.shatteredpixel.shatteredpixeldungeon.cards.DuelRewards;
import com.shatteredpixel.shatteredpixeldungeon.cards.Endless;
import com.shatteredpixel.shatteredpixeldungeon.cards.Opponents;
import com.shatteredpixel.shatteredpixeldungeon.cards.Relics;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class WndCards extends Window {

	private static final int GAP = 2;
	private static final int BTN_H = 16;
	private static final int SMALL_H = 15;
	private static final int ROW_H = 17;
	private static final int TITLE_H = 11;
	private static final int HEAD_H = 24;
	private static final int SORTS = 5;
	private static final int SHOWS = 11;
	private static final int NAV_H = 14;
	private static final int COLS = 4;
	private static final int ROWS = 4;
	private static final int PER_PAGE = COLS * ROWS;
	private static final int A_ADD = 0;
	private static final int A_REMOVE = 1;
	private static final int A_UP = 2;
	private static final int A_DIS = 3;
	private static final int A_CLOSE = 4;

	private static int sortMode = 0;
	private static int showMode = 0;
	private static int page = 0;

	private final boolean wide;
	private final int w;
	private final int listW;
	private final float listH;
	private final float cellW;
	private final float cellH;
	private final float gridX;
	private final float gridY;
	private final float headX;
	private final float headY;
	private final int headW;
	private Component grid;
	private RedButton prevBtn;
	private RedButton nextBtn;
	private RenderedTextBlock pageText;
	private final ArrayList<Card> rows = new ArrayList<>();
	private final RedButton[] slotBtns = new RedButton[3];
	private RenderedTextBlock header;
	private RedButton sortBtn;
	private RedButton showBtn;

	private static String m( String key, Object... args ) {
		return Messages.get( WndDuel.class, key, args );
	}

	public WndCards() {
		super();
		CardCollection.INSTANCE.ensureHero( CardCollection.heroKey() );
		float camW = PixelScene.uiCamera.width;
		float camH = PixelScene.uiCamera.height;
		wide = PixelScene.landscape() && camW >= 220;
		w = (int) Math.min( wide ? 236 : 150, camW - 12 );
		float maxH = camH - 20 - chrome.marginVer();
		int lw;
		float lh;
		int h;
		if ( wide ) {
			lw = (int) ( w * 0.52f );
			h = (int) Math.max( 126, Math.min( 150, maxH ) );
			lh = h;
		} else {
			lw = w;
			float fixed = TITLE_H + GAP + HEAD_H + GAP + 2 * ( SMALL_H + GAP ) + GAP + 2 * BTN_H + GAP;
			lh = Math.max( 4 * 24 + 3 + NAV_H + GAP, Math.min( 4 * 38 + 3 + NAV_H + GAP, maxH - fixed ) );
			h = (int) Math.ceil( fixed + lh );
		}
		listW = lw;
		listH = lh;
		cellW = ( lw - ( COLS - 1 ) ) / (float) COLS;
		cellH = Math.max( 22, Math.min( 40, ( lh - NAV_H - GAP - ( ROWS - 1 ) ) / ROWS ) );
		gridX = 0;
		resize( w, h );

		float rx = wide ? lw + 2 * GAP : 0;
		int rw = wide ? w - lw - 2 * GAP : w;
		RenderedTextBlock title = PixelScene.renderTextBlock( m( "hall_title" ), 9 );
		title.hardlight( TITLE_COLOR );
		title.maxWidth( rw );
		title.setPos( rx, 0 );
		add( title );
		headX = rx;
		headY = TITLE_H + GAP;
		headW = rw;
		float y = headY + HEAD_H + GAP;

		float third = ( rw - 2 * GAP ) / 3f;
		slotBtns[0] = button( "", 6, rx, y, third, SMALL_H, new Runnable() {
			@Override
			public void run() {
				deckPicker();
			}
		} );
		slotBtns[1] = button( "", 6, rx + third + GAP, y, third, SMALL_H, new Runnable() {
			@Override
			public void run() {
				CardCollection.INSTANCE.newDeck();
				page = 0;
				refresh();
			}
		} );
		slotBtns[2] = button( "", 6, rx + 2 * ( third + GAP ), y, third, SMALL_H, new Runnable() {
			@Override
			public void run() {
				deleteDeckPrompt();
			}
		} );
		y += SMALL_H + GAP;

		float half = ( rw - GAP ) / 2f;
		sortBtn = button( "", 6, rx, y, half, SMALL_H, new Runnable() {
			@Override
			public void run() {
				sortMode = ( sortMode + 1 ) % SORTS;
				refresh();
			}
		} );
		showBtn = button( "", 6, rx + half + GAP, y, half, SMALL_H, new Runnable() {
			@Override
			public void run() {
				showMode = ( showMode + 1 ) % SHOWS;
				refresh();
			}
		} );
		y += SMALL_H + GAP;

		gridY = wide ? 0 : y;
		grid = new Component();
		add( grid );
		float navY = gridY + ROWS * ( cellH + 1 ) - 1 + GAP;
		float nb = ( listW - 2 * GAP ) / 4f;
		prevBtn = button( "<", 7, 0, navY, nb, NAV_H, new Runnable() {
			@Override
			public void run() {
				page = Math.max( 0, page - 1 );
				refresh();
			}
		} );
		nextBtn = button( ">", 7, listW - nb, navY, nb, NAV_H, new Runnable() {
			@Override
			public void run() {
				page++;
				refresh();
			}
		} );
		pageText = PixelScene.renderTextBlock( "", 6 );
		add( pageText );
		if ( !wide ) y += listH + GAP;

		String[] names = { "b_duel", "b_forge", "b_relics", "b_packs", "b_deck", "b_tools", "b_info", "b_close" };
		Runnable[] acts = {
				new Runnable() { @Override public void run() { chooseOpponent(); } },
				new Runnable() { @Override public void run() { forgeMenu(); } },
				new Runnable() { @Override public void run() { relicMenu(); } },
				new Runnable() { @Override public void run() { buyPack(); } },
				new Runnable() { @Override public void run() { deckMenu(); } },
				new Runnable() { @Override public void run() { deckTools(); } },
				new Runnable() { @Override public void run() { infoMenu(); } },
				new Runnable() { @Override public void run() { WndCards.this.hide(); } }
		};
		for (int i = 0; i < names.length; i++) {
			if ( wide ) {
				float bw = ( rw - 2 * GAP ) / 3f;
				float bx = rx + ( i % 3 ) * ( bw + GAP );
				float by = h - 3 * BTN_H - 2 * GAP + ( i / 3 ) * ( BTN_H + GAP );
				button( m( names[i] ), 6, bx, by, bw, BTN_H, acts[i] );
			} else {
				float bw = ( w - 3 * GAP ) / 4f;
				float bx = ( i % 4 ) * ( bw + GAP );
				float by = y + ( i / 4 ) * ( BTN_H + GAP );
				button( m( names[i] ), 6, bx, by, bw, BTN_H, acts[i] );
			}
		}

		refresh();
	}

	private static String fitIn( String label, float bw, int size ) {
		return WndPagedChoice.fit( label, ( bw - 4 ) * 7f / size );
	}

	private RedButton button( String label, int size, float x, float y, float bw, float bh, final Runnable r ) {
		RedButton b = new RedButton( fitIn( label, bw, size ), size ) {
			@Override
			public void onClick() {
				r.run();
			}
		};
		b.setRect( x, y, bw, bh );
		add( b );
		return b;
	}

	private void refresh() {
		ListRefresh.defer( this, new Runnable() {
			@Override
			public void run() {
				build();
			}
		} );
	}

	private static int costKey( Card c ) {
		if ( c.isX() ) return 9;
		return c.playable() ? c.cost : 10;
	}

	private boolean passes( Card c, CardCollection cc ) {
		switch ( showMode ) {
			case 1: return cc.inDeck( c.id ) > 0;
			case 2: return c.kind == Card.Kind.ATTACK;
			case 3: return c.kind == Card.Kind.SKILL;
			case 4: return c.kind == Card.Kind.POWER;
			case 5: return c.origin == Card.Origin.BEAST;
			case 6: return c.origin == Card.Origin.ITEM;
			case 7: return c.origin == Card.Origin.CLASS;
			case 8: return c.level > 0;
			case 9: return c.fused();
			case 10: return c.custom();
			default: return true;
		}
	}

	private void collect( final CardCollection cc ) {
		rows.clear();
		for (Card c : cc.ownedCards()) if ( passes( c, cc ) ) rows.add( c );
		Collections.sort( rows, new Comparator<Card>() {
			@Override
			public int compare( Card a, Card b ) {
				int r;
				switch ( sortMode ) {
					case 1:
						r = b.rarity.ordinal() - a.rarity.ordinal();
						break;
					case 2:
						r = a.kind.ordinal() - b.kind.ordinal();
						if ( r == 0 ) r = costKey( a ) - costKey( b );
						break;
					case 3:
						r = 0;
						break;
					case 4:
						r = cc.count( b.id ) - cc.count( a.id );
						break;
					default:
						r = costKey( a ) - costKey( b );
				}
				if ( r == 0 ) r = a.name().compareToIgnoreCase( b.name() );
				if ( r == 0 ) r = a.id.compareTo( b.id );
				return r;
			}
		} );
	}

	private void build() {
		if ( isDestroyed() ) return;
		CardCollection cc = CardCollection.INSTANCE;
		String hero = CardCollection.heroKey();
		collect( cc );
		int locked = Math.max( 0, cc.deckSize() - cc.usableDeckSize( hero ) );
		String deckText = "#" + ( cc.active + 1 ) + " " + cc.deckSize() + ( locked > 0 ? " (" + m( "locked_n", locked ) + ")" : "" );
		if ( header != null ) {
			remove( header );
			header.destroy();
		}
		header = CardArt.clamp( m( "hall_header", deckText, cc.level(), cc.xpIntoLevel(), CardCollection.xpNeed( cc.level() ), cc.dust, cc.wins, cc.ownedKinds(), DuelRewards.paidLeft(), DuelRewards.PAID_PER_FLOOR ), 6, headW, 3 );
		header.setPos( headX, headY );
		add( header );
		slotBtns[0].text( fitIn( m( "slot_pick", cc.active + 1, cc.deckSize() ), slotBtns[0].width(), 6 ) );
		slotBtns[0].textColor( 0xFFDD44 );
		slotBtns[1].text( fitIn( m( "slot_new" ), slotBtns[1].width(), 6 ) );
		slotBtns[2].text( fitIn( m( "slot_delete" ), slotBtns[2].width(), 6 ) );
		slotBtns[2].textColor( cc.deckCount() > 1 ? 0xFFFFFF : 0x888888 );
		sortBtn.text( fitIn( m( "sort_label", m( "sort_" + sortMode ) ), sortBtn.width(), 6 ) );
		showBtn.text( fitIn( m( "show_label", m( "show_" + showMode ) ), showBtn.width(), 6 ) );

		int pages = Math.max( 1, ( rows.size() + PER_PAGE - 1 ) / PER_PAGE );
		if ( page >= pages ) page = pages - 1;
		if ( page < 0 ) page = 0;
		ListRefresh.clear( grid );
		int from = page * PER_PAGE;
		for (int k = 0; k < PER_PAGE && from + k < rows.size(); k++) {
			final Card c = rows.get( from + k );
			CardCell cell = new CardCell( c, Cards.usable( c, hero ), cc.count( c.id ), cc.inDeck( c.id ), new Runnable() {
				@Override
				public void run() {
					cardMenu( c );
				}
			} );
			cell.setRect( gridX + ( k % COLS ) * ( cellW + 1 ), gridY + ( k / COLS ) * ( cellH + 1 ), cellW, cellH );
			grid.add( cell );
		}
		prevBtn.enable( page > 0 );
		nextBtn.enable( page < pages - 1 );
		pageText.text( m( "page_of", page + 1, pages, rows.size() ) );
		float navY = gridY + ROWS * ( cellH + 1 ) - 1 + GAP;
		float nb = ( listW - 2 * GAP ) / 4f;
		pageText.setPos( nb + GAP + ( listW - 2 * nb - 2 * GAP - pageText.width() ) / 2f, navY + ( NAV_H - pageText.height() ) / 2f );
	}

	private String kindName( Card c ) {
		return m( "k_" + c.kind.name().toLowerCase() );
	}

	private void cardMenu( final Card c ) {
		final CardCollection cc = CardCollection.INSTANCE;
		final String hero = CardCollection.heroKey();
		StringBuilder body = new StringBuilder();
		body.append( c.rarityName() ).append( ", " ).append( kindName( c ) ).append( "  [" ).append( c.costText() ).append( "]\n" ).append( c.desc() );
		if ( c.lock != null ) body.append( "\n" ).append( c.lockName() );
		if ( !c.fused() && !c.custom() ) body.append( "\n" ).append( m( "level_line", c.level, Card.MAX_LEVEL ) );
		body.append( "\n\n" ).append( m( "owned_line", cc.count( c.id ), cc.inDeck( c.id ) ) );
		Card up = Cards.nextLevel( c );
		if ( up != null ) body.append( "\n" ).append( m( "upgrade_preview", up.desc() ) );

		final ArrayList<String> labels = new ArrayList<>();
		final ArrayList<Integer> acts = new ArrayList<>();
		final ArrayList<Boolean> en = new ArrayList<>();
		labels.add( m( "add_deck" ) );
		acts.add( A_ADD );
		en.add( cc.canAddToDeck( c.id, hero ) );
		labels.add( m( "remove_deck" ) );
		acts.add( A_REMOVE );
		en.add( cc.inDeck( c.id ) > 0 );
		if ( up != null && cc.count( c.id ) > 0 ) {
			int cost = Cards.upgradeCost( c );
			labels.add( m( "upgrade_btn", cost ) );
			acts.add( A_UP );
			en.add( cc.dust >= cost );
		}
		if ( cc.spare( c.id ) > 0 ) {
			labels.add( m( "disenchant_btn", Cards.dustValue( c ) ) );
			acts.add( A_DIS );
			en.add( true );
		}
		labels.add( m( "close" ) );
		acts.add( A_CLOSE );
		en.add( true );

		GameScene.show( new WndOptions( CardArt.card( c ), c.name(), body.toString(), labels.toArray( new String[0] ) ) {
			@Override
			protected boolean enabled( int index ) {
				return en.get( index );
			}

			@Override
			protected void onSelect( int index ) {
				switch ( acts.get( index ) ) {
					case A_ADD:
						if ( !cc.addToDeck( c.id, hero ) ) GLog.w( m( "cannot_add" ) );
						refresh();
						cardMenu( c );
						break;
					case A_REMOVE:
						cc.removeFromDeck( c.id );
						refresh();
						cardMenu( c );
						break;
					case A_UP:
						String nid = cc.upgrade( c.id );
						if ( nid != null ) GLog.p( m( "upgraded", Cards.get( nid ).name() ) );
						else GLog.w( m( "cannot_afford_dust" ) );
						refresh();
						break;
					case A_DIS:
						int gain = cc.disenchant( c.id );
						if ( gain > 0 ) GLog.p( m( "disenchanted", c.name(), gain ) );
						refresh();
						break;
					default:
						break;
				}
			}
		} );
	}

	private void confirm( String title, String body, final Runnable yes ) {
		GameScene.show( new WndOptions( title, body, m( "confirm_yes" ), m( "confirm_no" ) ) {
			@Override
			protected void onSelect( int index ) {
				if ( index == 0 ) yes.run();
			}
		} );
	}

	private void deckTools() {
		final CardCollection cc = CardCollection.INSTANCE;
		final String hero = CardCollection.heroKey();
		GameScene.show( new WndOptions( m( "deck_tools" ), m( "deck_tools_body", cc.active + 1, cc.deckSize() ), m( "autofill" ), m( "reset_deck" ), m( "close" ) ) {
			@Override
			protected void onSelect( int index ) {
				if ( index == 0 ) {
					confirm( m( "autofill" ), m( "replace_body", cc.active + 1 ), new Runnable() {
						@Override
						public void run() {
							int n = cc.autoFill( hero );
							GLog.p( m( "autofilled", n ) );
							refresh();
						}
					} );
				} else if ( index == 1 ) {
					confirm( m( "reset_deck" ), m( "replace_body", cc.active + 1 ), new Runnable() {
						@Override
						public void run() {
							cc.resetDeck();
							refresh();
						}
					} );
				}
			}
		} );
	}

	private void chooseOpponent() {
		final CardCollection cc = CardCollection.INSTANCE;
		if ( !cc.deckValid( CardCollection.heroKey() ) ) {
			GLog.w( m( "deck_small", CardCollection.MIN_DECK ) );
			return;
		}
		final ArrayList<Opponents.Opp> list = Opponents.ALL;
		String[] names = new String[list.size()];
		for (int i = 0; i < names.length; i++) {
			Opponents.Opp o = list.get( i );
			String n = m( "o_" + o.id );
			if ( o.boss ) n = m( "boss_tag", n );
			if ( cc.wins < o.unlockWins ) n = m( "locked_tag", o.unlockWins, n );
			names[i] = n;
		}
		String body = m( "choose_opp" ) + "\n" + m( "paid_left", DuelRewards.paidLeft(), DuelRewards.PAID_PER_FLOOR );
		GameScene.show( new WndPagedChoice( m( "duel" ), body, names, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				Opponents.Opp o = list.get( index );
				if ( cc.wins < o.unlockWins ) {
					GLog.w( m( "locked_msg", o.unlockWins ) );
					return;
				}
				chooseTier( o );
			}
		} ) );
	}

	private void chooseTier( final Opponents.Opp o ) {
		int max = CardCollection.INSTANCE.unlockedTier;
		String[] names = new String[max + 1];
		for (int i = 0; i <= max; i++) names[i] = Opponents.tierName( i );
		GameScene.show( new WndPagedChoice( m( "o_" + o.id ), m( "choose_tier" ), names, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( final int index ) {
				if ( Opponents.endless( index ) ) {
					GameScene.show( new WndOptions( Opponents.tierName( index ), m( "endless_body", Endless.summary( Opponents.endlessLevel( index ) ) ), m( "endless_fight" ), m( "close" ) ) {
						@Override
						protected void onSelect( int choice ) {
							if ( choice == 0 ) chooseMode( o, index );
						}
					} );
				} else {
					chooseMode( o, index );
				}
			}
		} ) );
	}

	private void chooseMode( final Opponents.Opp o, final int tier ) {
		if ( o.boss || CardCollection.INSTANCE.wins < Opponents.ELITE_UNLOCK_WINS ) {
			start( o, tier, false );
			return;
		}
		GameScene.show( new WndOptions( m( "o_" + o.id ), m( "elite_body" ), m( "mode_normal" ), m( "mode_elite" ), m( "close" ) ) {
			@Override
			protected void onSelect( int index ) {
				if ( index == 0 ) start( o, tier, false );
				else if ( index == 1 ) start( o, tier, true );
			}
		} );
	}

	private void start( Opponents.Opp o, int tier, boolean elite ) {
		WndCards.this.hide();
		GameScene.show( new WndDuel( o, tier, elite ) );
	}

	private void forgeMenu() {
		final CardCollection cc = CardCollection.INSTANCE;
		final int spare = cc.spareDust();
		GameScene.show( new WndOptions( m( "forge" ), m( "forge_body", cc.dust ), m( "forge_upgrade" ), m( "forge_craft" ), m( "forge_fuse" ), m( "forge_disenchant", spare ), m( "close" ) ) {
			@Override
			protected boolean enabled( int index ) {
				return index != 3 || spare > 0;
			}

			@Override
			protected void onSelect( int index ) {
				if ( index == 0 ) upgradeList();
				else if ( index == 1 ) craftRarity();
				else if ( index == 2 ) fusePickA();
				else if ( index == 3 ) {
					confirm( m( "forge_disenchant", spare ), m( "disenchant_body", spare ), new Runnable() {
						@Override
						public void run() {
							int gain = cc.disenchantSpare();
							GLog.p( m( "disenchanted_all", gain ) );
							refresh();
						}
					} );
				}
			}
		} );
	}

	private void upgradeList() {
		final CardCollection cc = CardCollection.INSTANCE;
		final ArrayList<Card> list = new ArrayList<>();
		for (Card c : cc.ownedCards()) if ( Cards.nextLevel( c ) != null ) list.add( c );
		if ( list.isEmpty() ) {
			GLog.w( m( "nothing_to_upgrade" ) );
			return;
		}
		Collections.sort( list, new Comparator<Card>() {
			@Override
			public int compare( Card a, Card b ) {
				int r = Cards.upgradeCost( a ) - Cards.upgradeCost( b );
				return r != 0 ? r : a.name().compareToIgnoreCase( b.name() );
			}
		} );
		String[] labels = new String[list.size()];
		for (int i = 0; i < labels.length; i++) labels[i] = m( "upgrade_line", list.get( i ).name(), Cards.upgradeCost( list.get( i ) ) );
		GameScene.show( new WndPagedChoice( m( "forge_upgrade" ), m( "upgrade_body", cc.dust ), labels, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				confirmUpgrade( list.get( index ) );
			}
		} ) );
	}

	private void confirmUpgrade( final Card c ) {
		final CardCollection cc = CardCollection.INSTANCE;
		final int cost = Cards.upgradeCost( c );
		Card up = Cards.nextLevel( c );
		String body = m( "upgrade_from", c.desc() ) + "\n" + m( "upgrade_to", up == null ? "" : up.desc() ) + "\n\n" + m( "upgrade_cost", cost, cc.dust );
		GameScene.show( new WndOptions( CardArt.card( c ), c.name(), body, m( "upgrade_do" ), m( "back" ) ) {
			@Override
			protected boolean enabled( int index ) {
				return index != 0 || cc.dust >= cost;
			}

			@Override
			protected void onSelect( int index ) {
				if ( index == 0 ) {
					String nid = cc.upgrade( c.id );
					if ( nid != null ) GLog.p( m( "upgraded", Cards.get( nid ).name() ) );
					else GLog.w( m( "cannot_afford_dust" ) );
					refresh();
				}
				upgradeList();
			}
		} );
	}

	private void craftRarity() {
		final CardCollection cc = CardCollection.INSTANCE;
		final String hero = CardCollection.heroKey();
		final Card.Rarity[] rars = Card.Rarity.values();
		final ArrayList<ArrayList<Card>> lists = new ArrayList<>();
		String[] labels = new String[rars.length + 1];
		for (int i = 0; i < rars.length; i++) {
			ArrayList<Card> l = new ArrayList<>();
			for (Card c : Cards.all()) if ( c.rarity == rars[i] && cc.canCraft( c, hero ) ) l.add( c );
			lists.add( l );
			int price = l.isEmpty() ? 0 : Cards.craftCost( l.get( 0 ) );
			labels[i] = m( "craft_rarity_line", m( "r_" + rars[i].name().toLowerCase() ), price, l.size() );
		}
		labels[rars.length] = m( "close" );
		GameScene.show( new WndOptions( m( "forge_craft" ), m( "craft_body", cc.dust ), labels ) {
			@Override
			protected boolean enabled( int index ) {
				return index >= rars.length || !lists.get( index ).isEmpty();
			}

			@Override
			protected void onSelect( int index ) {
				if ( index < rars.length ) craftList( lists.get( index ) );
			}
		} );
	}

	private void craftList( final ArrayList<Card> list ) {
		final CardCollection cc = CardCollection.INSTANCE;
		Collections.sort( list, new Comparator<Card>() {
			@Override
			public int compare( Card a, Card b ) {
				return a.name().compareToIgnoreCase( b.name() );
			}
		} );
		String[] labels = new String[list.size()];
		for (int i = 0; i < labels.length; i++) {
			Card c = list.get( i );
			labels[i] = m( "craft_line", c.costText(), c.name(), cc.count( c.id ) );
		}
		GameScene.show( new WndPagedChoice( m( "forge_craft" ), m( "craft_body", cc.dust ), labels, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				confirmCraft( list.get( index ), list );
			}
		} ) );
	}

	private void confirmCraft( final Card c, final ArrayList<Card> list ) {
		final CardCollection cc = CardCollection.INSTANCE;
		final String hero = CardCollection.heroKey();
		final int cost = Cards.craftCost( c );
		String body = c.rarityName() + ", " + kindName( c ) + "  [" + c.costText() + "]\n" + c.desc() + "\n\n" + m( "craft_cost", cost, cc.dust );
		GameScene.show( new WndOptions( CardArt.card( c ), c.name(), body, m( "craft_do" ), m( "back" ) ) {
			@Override
			protected boolean enabled( int index ) {
				return index != 0 || cc.dust >= cost;
			}

			@Override
			protected void onSelect( int index ) {
				if ( index == 0 ) {
					if ( cc.craft( c.id, hero ) ) GLog.p( m( "crafted", c.name() ) );
					else GLog.w( m( "cannot_afford_dust" ) );
					refresh();
				}
				craftList( list );
			}
		} );
	}

	private void relicMenu() {
		final CardCollection cc = CardCollection.INSTANCE;
		final String hero = CardCollection.heroKey();
		final ArrayList<String> ids = new ArrayList<>();
		final ArrayList<String> labels = new ArrayList<>();
		String cr = Relics.classRelic( hero );
		if ( cr != null ) {
			ids.add( cr );
			labels.add( m( "relic_class", Relics.name( cr ) ) );
		}
		for (String id : cc.ownedRelics()) {
			ids.add( id );
			labels.add( m( cc.relicOn( id ) ? "relic_on" : "relic_off", Relics.name( id ) ) );
		}
		for (String id : cc.unownedRelics()) {
			ids.add( id );
			labels.add( m( "relic_buy", Relics.name( id ), Relics.price( id ) ) );
		}
		GameScene.show( new WndPagedChoice( m( "relics" ), m( "relics_body", cc.equippedCount(), Relics.MAX_EQUIPPED, cc.dust ), labels.toArray( new String[0] ), new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				relicDetail( ids.get( index ) );
			}
		} ) );
	}

	private void relicDetail( final String id ) {
		final CardCollection cc = CardCollection.INSTANCE;
		boolean cls = Relics.isClassRelic( id );
		boolean owned = cls || cc.ownsRelic( id );
		boolean on = cls || cc.relicOn( id );
		final int act = cls ? 0 : ( owned ? ( on ? 1 : 2 ) : 3 );
		String state = m( act == 0 ? "relic_state_class" : ( act == 1 ? "relic_state_on" : ( act == 2 ? "relic_state_off" : "relic_state_shop" ) ) );
		String body = Relics.desc( id ) + "\n\n" + state;
		ArrayList<String> opts = new ArrayList<>();
		if ( act == 1 ) opts.add( m( "relic_unequip" ) );
		else if ( act == 2 ) opts.add( m( "relic_equip" ) );
		else if ( act == 3 ) opts.add( m( "relic_buy_btn", Relics.price( id ) ) );
		opts.add( m( "back" ) );
		GameScene.show( new WndOptions( CardArt.relic( id ), Relics.name( id ), body, opts.toArray( new String[0] ) ) {
			@Override
			protected boolean enabled( int index ) {
				if ( act == 3 && index == 0 ) return cc.dust >= Relics.price( id );
				if ( act == 2 && index == 0 ) return cc.equippedCount() < Relics.MAX_EQUIPPED;
				return true;
			}

			@Override
			protected void onSelect( int index ) {
				if ( act != 0 && index == 0 ) {
					if ( act == 3 ) {
						if ( cc.buyRelic( id ) ) GLog.p( m( "relic_bought", Relics.name( id ) ) );
						else GLog.w( m( "cannot_afford_dust" ) );
					} else if ( !cc.toggleRelic( id ) ) {
						GLog.w( m( "relic_full", Relics.MAX_EQUIPPED ) );
					}
					refresh();
				}
				relicMenu();
			}
		} );
	}

	private BigInteger goldPrice() {
		Gold g = new Gold();
		g.random();
		return Big.round( Big.dec( g.quantity() ).multiply( Big.dec( 3.0 ) ) ).max( BigInteger.ONE );
	}

	private int energyPrice() {
		return 8 + Math.max( 0, Dungeon.depth ) * 2;
	}

	private void buyPack() {
		final BigInteger gp = goldPrice();
		final int ep = energyPrice();
		String[] labels = new String[10];
		for (int i = 1; i <= 10; i++) labels[i - 1] = m( "pack_qty", i, gp.multiply( BigInteger.valueOf( i ) ).toString(), ep * i );
		GameScene.show( new WndPagedChoice( m( "buy_pack" ), m( "pack_qty_body" ), labels, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				buyPackPay( index + 1, gp, ep );
			}
		} ) );
	}

	private void buyPackPay( final int n, final BigInteger gp1, final int ep1 ) {
		final BigInteger gp = gp1.multiply( BigInteger.valueOf( n ) );
		final int ep = ep1 * n;
		GameScene.show( new WndOptions( m( "buy_pack" ), m( "pack_offer_n", n ), m( "pay_gold", gp.toString() ), m( "pay_energy", ep ), m( "close" ) ) {
			@Override
			protected void onSelect( int index ) {
				int tier = Math.min( 3, Math.max( 0, Dungeon.depth ) / 6 );
				if ( index == 0 ) {
					if ( Dungeon.gold.compareTo( gp ) < 0 ) {
						GLog.w( m( "cannot_afford" ) );
						return;
					}
					Dungeon.gold = Dungeon.gold.subtract( gp );
				} else if ( index == 1 ) {
					if ( Dungeon.energy.compareTo( BigInteger.valueOf( ep ) ) < 0 ) {
						GLog.w( m( "cannot_afford" ) );
						return;
					}
					Dungeon.energy = Dungeon.energy.subtract( BigInteger.valueOf( ep ) );
				} else {
					return;
				}
				DuelRewards.openPacks( tier, n );
				refresh();
			}
		} );
	}

	private void deckMenu() {
		final CardCollection cc = CardCollection.INSTANCE;
		final String hero = CardCollection.heroKey();
		java.util.LinkedHashMap<String, Integer> counts = new java.util.LinkedHashMap<>();
		for (String id : cc.deck()) counts.put( id, counts.containsKey( id ) ? counts.get( id ) + 1 : 1 );
		final ArrayList<Card> list = new ArrayList<>();
		for (String id : counts.keySet()) {
			Card c = Cards.get( id );
			if ( c != null ) list.add( c );
		}
		if ( list.isEmpty() ) {
			GLog.w( m( "deck_empty" ) );
			return;
		}
		Collections.sort( list, new Comparator<Card>() {
			@Override
			public int compare( Card a, Card b ) {
				int r = costKey( a ) - costKey( b );
				return r != 0 ? r : a.name().compareToIgnoreCase( b.name() );
			}
		} );
		String[] labels = new String[list.size()];
		for (int i = 0; i < labels.length; i++) {
			Card c = list.get( i );
			labels[i] = m( "deck_line", counts.get( c.id ), c.costText(), c.name() );
		}
		GameScene.show( new WndPagedChoice( m( "deck_menu_title", cc.active + 1 ), m( "deck_menu_body", cc.deckSize(), list.size() ), labels, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				cardMenu( list.get( index ) );
			}
		} ) );
	}

	private void infoMenu() {
		final String[] topics = { "basics", "turn", "cards", "status", "rarity", "upgrade", "fuse", "packs", "dust", "relics", "tiers", "doom", "custom" };
		String[] labels = new String[topics.length];
		for (int i = 0; i < labels.length; i++) labels[i] = m( "info_" + topics[i] + "_t" );
		GameScene.show( new WndPagedChoice( m( "info_title" ), m( "info_body" ), labels, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				String t = topics[index];
				GameScene.show( new WndCardText( m( "info_" + t + "_t" ), m( "info_" + t + "_b" ), new Runnable() {
					@Override
					public void run() {
						infoMenu();
					}
				} ) );
			}
		} ) );
	}

	private void fusePickA() {
		final CardCollection cc = CardCollection.INSTANCE;
		final ArrayList<Card> list = new ArrayList<>();
		for (Card c : cc.ownedCards()) if ( Cards.fuseable( c ) ) list.add( c );
		if ( list.size() < 1 ) {
			GLog.w( m( "fuse_none" ) );
			return;
		}
		Collections.sort( list, new Comparator<Card>() {
			@Override
			public int compare( Card a, Card b ) {
				int r = b.rarity.ordinal() - a.rarity.ordinal();
				return r != 0 ? r : a.name().compareToIgnoreCase( b.name() );
			}
		} );
		String[] labels = new String[list.size()];
		for (int i = 0; i < labels.length; i++) labels[i] = m( "fuse_line", list.get( i ).name(), cc.count( list.get( i ).id ) );
		GameScene.show( new WndPagedChoice( m( "forge_fuse" ), m( "fuse_a_body", cc.dust ), labels, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				fusePickB( list.get( index ) );
			}
		} ) );
	}

	private void fusePickB( final Card a ) {
		final CardCollection cc = CardCollection.INSTANCE;
		final ArrayList<Card> list = new ArrayList<>();
		for (Card c : cc.ownedCards()) {
			if ( !Cards.fuseable( c ) || Cards.fuseProblem( a, c ) != null ) continue;
			if ( c.id.equals( a.id ) && cc.count( c.id ) < 2 ) continue;
			list.add( c );
		}
		if ( list.isEmpty() ) {
			GLog.w( m( "fuse_none" ) );
			fusePickA();
			return;
		}
		Collections.sort( list, new Comparator<Card>() {
			@Override
			public int compare( Card x, Card y ) {
				int r = y.rarity.ordinal() - x.rarity.ordinal();
				return r != 0 ? r : x.name().compareToIgnoreCase( y.name() );
			}
		} );
		String[] labels = new String[list.size()];
		for (int i = 0; i < labels.length; i++) labels[i] = m( "fuse_line", list.get( i ).name(), cc.count( list.get( i ).id ) );
		GameScene.show( new WndPagedChoice( m( "forge_fuse" ), m( "fuse_b_body", a.name() ), labels, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				confirmFuse( a, list.get( index ) );
			}
		} ) );
	}

	private void deckPicker() {
		final CardCollection cc = CardCollection.INSTANCE;
		String[] labels = new String[cc.deckCount()];
		for (int i = 0; i < labels.length; i++) labels[i] = m( "slot_line", i + 1, cc.deckSize( i ), i == cc.active ? m( "slot_active" ) : "" );
		GameScene.show( new WndPagedChoice( m( "slot_title" ), m( "slot_body", cc.deckCount() ), labels, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				cc.setActive( index );
				page = 0;
				refresh();
			}
		} ) );
	}

	private void deleteDeckPrompt() {
		final CardCollection cc = CardCollection.INSTANCE;
		if ( cc.deckCount() <= 1 ) {
			GLog.w( m( "slot_last" ) );
			return;
		}
		final int slot = cc.active;
		GameScene.show( new WndOptions( m( "slot_delete" ), m( "slot_delete_body", slot + 1, cc.deckSize() ), m( "slot_delete_yes" ), m( "back" ) ) {
			@Override
			protected void onSelect( int index ) {
				if ( index == 0 ) {
					CardCollection.INSTANCE.deleteDeck( slot );
					page = 0;
					refresh();
				}
			}
		} );
	}

	private void confirmFuse( final Card a, final Card b ) {
		final CardCollection cc = CardCollection.INSTANCE;
		final Card f = Cards.fuse( a, b );
		if ( f == null ) {
			GLog.w( m( "fuse_bad" ) );
			return;
		}
		final int cost = Cards.fuseCost( a, b );
		String body = f.rarityName() + ", " + kindName( f ) + "  [" + f.costText() + "]\n" + f.desc() + "\n\n" + m( "fuse_cost", cost, cc.dust );
		GameScene.show( new WndOptions( CardArt.card( f ), f.name(), body, m( "fuse_do" ), m( "back" ) ) {
			@Override
			protected boolean enabled( int index ) {
				return index != 0 || cc.dust >= cost;
			}

			@Override
			protected void onSelect( int index ) {
				if ( index == 0 ) {
					String id = cc.fuse( a.id, b.id );
					if ( id != null ) GLog.p( m( "fused", Cards.get( id ).name() ) );
					else GLog.w( m( "cannot_afford_dust" ) );
					refresh();
				} else {
					fusePickB( a );
				}
			}
		} );
	}
}
