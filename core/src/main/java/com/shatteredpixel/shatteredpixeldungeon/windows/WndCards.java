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
	private static final int SHOWS = 9;
	private static final int A_ADD = 0;
	private static final int A_REMOVE = 1;
	private static final int A_UP = 2;
	private static final int A_DIS = 3;
	private static final int A_CLOSE = 4;

	private static int sortMode = 0;
	private static int showMode = 0;

	private final boolean wide;
	private final int w;
	private final int listW;
	private final float listH;
	private final float headX;
	private final float headY;
	private final int headW;
	private final ScrollPane pane;
	private final Component content;
	private final ArrayList<Card> rows = new ArrayList<>();
	private final RedButton[] slotBtns = new RedButton[CardCollection.SLOTS];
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
			lh = Math.max( ROW_H * 4, Math.min( ROW_H * 9, maxH - fixed ) );
			h = (int) Math.ceil( fixed + lh );
		}
		listW = lw;
		listH = lh;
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
		for (int i = 0; i < CardCollection.SLOTS; i++) {
			final int slot = i;
			slotBtns[i] = button( "", 6, rx + i * ( third + GAP ), y, third, SMALL_H, new Runnable() {
				@Override
				public void run() {
					CardCollection.INSTANCE.setActive( slot );
					refresh();
				}
			} );
		}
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

		pane = new ScrollPane( new Component() ) {
			@Override
			public void onClick( float x, float yy ) {
				if ( x < 0 || x > listW || yy < 0 ) return;
				int index = (int) ( yy / ROW_H );
				if ( index >= 0 && index < rows.size() ) cardMenu( rows.get( index ) );
			}
		};
		add( pane );
		content = pane.content();
		if ( wide ) {
			pane.setRect( 0, 0, listW, listH );
		} else {
			pane.setRect( 0, y, listW, listH );
			y += listH + GAP;
		}

		String[] names = { "duel", "forge", "relics", "buy_pack", "deck_tools", "close" };
		Runnable[] acts = {
				new Runnable() { @Override public void run() { chooseOpponent(); } },
				new Runnable() { @Override public void run() { forgeMenu(); } },
				new Runnable() { @Override public void run() { relicMenu(); } },
				new Runnable() { @Override public void run() { buyPack(); } },
				new Runnable() { @Override public void run() { deckTools(); } },
				new Runnable() { @Override public void run() { WndCards.this.hide(); } }
		};
		for (int i = 0; i < names.length; i++) {
			if ( wide ) {
				float bw = ( rw - GAP ) / 2f;
				float bx = rx + ( i % 2 ) * ( bw + GAP );
				float by = h - 3 * BTN_H - 2 * GAP + ( i / 2 ) * ( BTN_H + GAP );
				button( m( names[i] ), 7, bx, by, bw, BTN_H, acts[i] );
			} else {
				float bx = ( i % 3 ) * ( third + GAP );
				float by = y + ( i / 3 ) * ( BTN_H + GAP );
				button( m( names[i] ), 7, bx, by, third, BTN_H, acts[i] );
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
			case 8: return c.plus;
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
		String deckText = "#" + ( cc.active + 1 ) + " " + cc.deckSize() + "/" + CardCollection.MAX_DECK + ( locked > 0 ? " (" + m( "locked_n", locked ) + ")" : "" );
		if ( header != null ) {
			remove( header );
			header.destroy();
		}
		header = CardArt.clamp( m( "hall_header", deckText, cc.dust, cc.wins, cc.ownedKinds(), DuelRewards.paidLeft(), DuelRewards.PAID_PER_FLOOR ), 6, headW, 3 );
		header.setPos( headX, headY );
		add( header );
		for (int i = 0; i < CardCollection.SLOTS; i++) {
			slotBtns[i].text( fitIn( m( "slot_btn", i + 1, cc.deckSize( i ) ), slotBtns[i].width(), 6 ) );
			slotBtns[i].textColor( i == cc.active ? 0xFFDD44 : 0xFFFFFF );
		}
		sortBtn.text( fitIn( m( "sort_label", m( "sort_" + sortMode ) ), sortBtn.width(), 6 ) );
		showBtn.text( fitIn( m( "show_label", m( "show_" + showMode ) ), showBtn.width(), 6 ) );

		float scrollY = content.camera != null ? content.camera.scroll.y : 0;
		ListRefresh.clear( content );
		for (int i = 0; i < rows.size(); i++) {
			Card c = rows.get( i );
			boolean usable = Cards.usable( c, hero );
			ColorBlock bg = new ColorBlock( listW, ROW_H - 1, i % 2 == 0 ? 0x99404A52 : 0x99363F46 );
			bg.x = 0;
			bg.y = i * ROW_H;
			content.add( bg );
			ColorBlock stripe = new ColorBlock( 2, ROW_H - 1, 0xFF000000 | c.rarityColor() );
			stripe.x = 0;
			stripe.y = i * ROW_H;
			content.add( stripe );
			Image art = CardArt.card( c );
			CardArt.place( art, 4, i * ROW_H, ROW_H - 1 );
			if ( !usable ) art.alpha( 0.45f );
			content.add( art );
			String s = WndPagedChoice.fit( "[" + c.costText() + "] " + c.name(), listW - 62 ) + " x" + cc.count( c.id ) + " (" + cc.inDeck( c.id ) + ")";
			RenderedTextBlock label = PixelScene.renderTextBlock( s, 6 );
			label.maxWidth( listW - 24 );
			label.hardlight( usable ? c.rarityColor() : 0x808080 );
			label.setPos( 23, i * ROW_H + ( ROW_H - 1 - label.height() ) / 2f );
			content.add( label );
		}
		content.setSize( listW, Math.max( ROW_H, rows.size() * ROW_H ) );
		pane.setSize( listW, listH );
		pane.scrollTo( 0, scrollY );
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
		body.append( "\n\n" ).append( m( "owned_line", cc.count( c.id ), cc.inDeck( c.id ) ) );
		Card up = c.canUpgrade() ? Cards.get( c.id + "+" ) : null;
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
		GameScene.show( new WndOptions( m( "deck_tools" ), m( "deck_tools_body", cc.active + 1, cc.deckSize(), CardCollection.MAX_DECK ), m( "autofill" ), m( "reset_deck" ), m( "close" ) ) {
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
		GameScene.show( new WndOptions( m( "forge" ), m( "forge_body", cc.dust ), m( "forge_upgrade" ), m( "forge_craft" ), m( "forge_disenchant", spare ), m( "close" ) ) {
			@Override
			protected boolean enabled( int index ) {
				return index != 2 || spare > 0;
			}

			@Override
			protected void onSelect( int index ) {
				if ( index == 0 ) upgradeList();
				else if ( index == 1 ) craftRarity();
				else if ( index == 2 ) {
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
		for (Card c : cc.ownedCards()) if ( c.canUpgrade() && Cards.get( c.id + "+" ) != null ) list.add( c );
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
		Card up = Cards.get( c.id + "+" );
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
		GameScene.show( new WndOptions( m( "buy_pack" ), m( "pack_offer" ), m( "pay_gold", gp.toString() ), m( "pay_energy", ep ), m( "close" ) ) {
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
				DuelRewards.openPack( tier );
				refresh();
			}
		} );
	}
}
