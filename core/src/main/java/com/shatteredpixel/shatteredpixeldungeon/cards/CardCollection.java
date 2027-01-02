package com.shatteredpixel.shatteredpixeldungeon.cards;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;

public class CardCollection {

	public static final CardCollection INSTANCE = new CardCollection();

	public static final int MIN_DECK = 8;
	public static final int SLOTS = 3;
	private static final String FILE = "card_collection.dat";
	private static final String[] STARTER = { "strike", "strike", "strike", "strike", "defend", "defend", "defend", "defend", "bash", "pommel" };

	private final HashMap<String, Integer> owned = new HashMap<>();
	private final ArrayList<ArrayList<String>> decks = new ArrayList<>();
	private final HashSet<String> relicsOwned = new HashSet<>();
	private final ArrayList<String> relicsOn = new ArrayList<>();
	private final HashSet<String> seen = new HashSet<>();
	private final HashSet<String> seeded = new HashSet<>();
	private final HashSet<String> bossFirst = new HashSet<>();
	public int active = 0;
	public int wins = 0;
	public int xp = 0;
	public static final int BASE_HP = 55;
	public static final int HP_PER_LEVEL = 5;
	public static final int STR_EVERY = 10;
	public int unlockedTier = 0;
	public int dust = 0;
	private boolean loaded = false;

	public static String heroKey() {
		return Dungeon.hero != null && Dungeon.hero.heroClass != null ? Dungeon.hero.heroClass.name() : null;
	}

	private void load() {
		if ( loaded ) return;
		loaded = true;
		try {
			if ( FileUtils.fileExists( FILE ) ) {
				Bundle b = FileUtils.bundleFromFile( FILE );
				int n = b.contains( "deckcount" ) ? Math.max( 1, b.getInt( "deckcount" ) ) : SLOTS;
				for (int i = 0; i < n; i++) decks.add( new ArrayList<String>() );
				String[] ids = b.contains( "ids" ) ? b.getStringArray( "ids" ) : new String[0];
				int[] counts = b.contains( "counts" ) ? b.getIntArray( "counts" ) : new int[0];
				for (int i = 0; i < Math.min( ids.length, counts.length ); i++) {
					if ( Cards.get( ids[i] ) != null && counts[i] > 0 ) owned.put( ids[i], counts[i] );
				}
				String[] d0 = b.contains( "deck0" ) ? b.getStringArray( "deck0" ) : ( b.contains( "deck" ) ? b.getStringArray( "deck" ) : new String[0] );
				for (String s : d0) if ( Cards.get( s ) != null ) decks.get( 0 ).add( s );
				for (int k = 1; k < decks.size(); k++) {
					boolean has = b.contains( "deck" + k );
					if ( has ) {
						for (String s : b.getStringArray( "deck" + k )) if ( Cards.get( s ) != null ) decks.get( k ).add( s );
					} else {
						fillStarter( decks.get( k ) );
					}
				}
				active = Math.max( 0, Math.min( decks.size() - 1, b.getInt( "active" ) ) );
				wins = b.getInt( "wins" );
				xp = b.contains( "xp" ) ? b.getInt( "xp" ) : wins;
				unlockedTier = b.getInt( "tier" );
				dust = b.getInt( "dust" );
				if ( b.contains( "relics" ) ) for (String s : b.getStringArray( "relics" )) relicsOwned.add( s );
				if ( b.contains( "relicson" ) ) for (String s : b.getStringArray( "relicson" )) if ( relicsOwned.contains( s ) ) relicsOn.add( s );
				if ( b.contains( "seen" ) ) for (String s : b.getStringArray( "seen" )) seen.add( s );
				if ( b.contains( "seeded" ) ) for (String s : b.getStringArray( "seeded" )) seeded.add( s );
				if ( b.contains( "bossfirst" ) ) for (String s : b.getStringArray( "bossfirst" )) bossFirst.add( s );
				for (String id : owned.keySet()) seen.add( Cards.get( id ).baseId );
				validate();
				return;
			}
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
		decks.clear();
		for (int i = 0; i < SLOTS; i++) decks.add( new ArrayList<String>() );
		starter();
	}

	private void fillStarter( ArrayList<String> deck ) {
		deck.clear();
		HashMap<String, Integer> used = new HashMap<>();
		for (String id : STARTER) {
			int u = used.containsKey( id ) ? used.get( id ) : 0;
			if ( u < count( id ) ) {
				deck.add( id );
				used.put( id, u + 1 );
			}
		}
	}

	private void starter() {
		owned.clear();
		for (ArrayList<String> d : decks) d.clear();
		for (String id : STARTER) {
			owned.put( id, owned.containsKey( id ) ? owned.get( id ) + 1 : 1 );
			seen.add( id );
		}
		for (ArrayList<String> d : decks) fillStarter( d );
		save();
	}

	private static String[] toArray( HashSet<String> set ) {
		return set.toArray( new String[0] );
	}

	private void save() {
		Bundle b = new Bundle();
		String[] ids = owned.keySet().toArray( new String[0] );
		int[] counts = new int[ids.length];
		for (int i = 0; i < ids.length; i++) counts[i] = owned.get( ids[i] );
		b.put( "ids", ids );
		b.put( "counts", counts );
		b.put( "deckcount", decks.size() );
		for (int i = 0; i < decks.size(); i++) b.put( "deck" + i, decks.get( i ).toArray( new String[0] ) );
		b.put( "active", active );
		b.put( "wins", wins );
		b.put( "xp", xp );
		b.put( "tier", unlockedTier );
		b.put( "dust", dust );
		b.put( "relics", toArray( relicsOwned ) );
		b.put( "relicson", relicsOn.toArray( new String[0] ) );
		b.put( "seen", toArray( seen ) );
		b.put( "seeded", toArray( seeded ) );
		b.put( "bossfirst", toArray( bossFirst ) );
		try {
			FileUtils.bundleToFile( FILE, b );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	private void validate() {
		for (ArrayList<String> d : decks) {
			HashMap<String, Integer> used = new HashMap<>();
			for (int i = 0; i < d.size(); i++) {
				String id = d.get( i );
				int u = used.containsKey( id ) ? used.get( id ) : 0;
				if ( u >= count( id ) ) {
					d.remove( i );
					i--;
				} else {
					used.put( id, u + 1 );
				}
			}
		}
	}

	public ArrayList<String> deck() {
		load();
		return decks.get( active );
	}

	public int deckCount() {
		load();
		return decks.size();
	}

	public int newDeck() {
		load();
		ArrayList<String> d = new ArrayList<>();
		fillStarter( d );
		decks.add( d );
		active = decks.size() - 1;
		validate();
		save();
		return active;
	}

	public boolean deleteDeck( int slot ) {
		load();
		if ( decks.size() <= 1 || slot < 0 || slot >= decks.size() ) return false;
		decks.remove( slot );
		if ( active >= decks.size() ) active = decks.size() - 1;
		else if ( slot < active ) active--;
		save();
		return true;
	}

	public void setActive( int slot ) {
		load();
		if ( slot < 0 || slot >= decks.size() || slot == active ) return;
		active = slot;
		save();
	}

	public int count( String id ) {
		load();
		Integer c = owned.get( id );
		return c == null ? 0 : c;
	}

	public int owns( String id ) {
		load();
		return count( id );
	}

	public int inDeck( String id ) {
		load();
		return inDeck( active, id );
	}

	public int inDeck( int slot, String id ) {
		load();
		int n = 0;
		for (String s : decks.get( slot )) if ( s.equals( id ) ) n++;
		return n;
	}

	public int maxUse( String id ) {
		load();
		int m = 0;
		for (int i = 0; i < decks.size(); i++) m = Math.max( m, inDeck( i, id ) );
		return m;
	}

	public int spare( String id ) {
		load();
		return Math.max( 0, count( id ) - Math.max( 1, maxUse( id ) ) );
	}

	public boolean seen( String baseId ) {
		load();
		return seen.contains( baseId );
	}

	public boolean add( String id ) {
		return add( id, 1 );
	}

	public boolean add( String id, int n ) {
		load();
		Card c = Cards.get( id );
		if ( c == null || n <= 0 ) return false;
		boolean isNew = count( id ) == 0;
		owned.put( id, count( id ) + n );
		seen.add( c.baseId );
		save();
		return isNew;
	}

	public boolean canAddToDeck( String id, String heroKey ) {
		load();
		ArrayList<String> deck = decks.get( active );
		if ( inDeck( id ) >= count( id ) ) return false;
		Card c = Cards.get( id );
		if ( c == null || c.origin == Card.Origin.CURSE || c.origin == Card.Origin.TOKEN ) return false;
		return Cards.usable( c, heroKey );
	}

	public boolean addToDeck( String id, String heroKey ) {
		if ( !canAddToDeck( id, heroKey ) ) return false;
		decks.get( active ).add( id );
		save();
		return true;
	}

	public boolean removeFromDeck( String id ) {
		load();
		boolean r = decks.get( active ).remove( id );
		if ( r ) save();
		return r;
	}

	public void resetDeck() {
		load();
		fillStarter( decks.get( active ) );
		save();
	}

	public int autoFill( String heroKey ) {
		load();
		ArrayList<String> deck = decks.get( active );
		deck.clear();
		ArrayList<Card> pool = new ArrayList<>();
		for (Card c : ownedCards()) if ( c.playable() && Cards.usable( c, heroKey ) ) pool.add( c );
		Collections.sort( pool, ( a, b ) -> Float.compare( b.score(), a.score() ) );
		HashMap<String, Integer> used = new HashMap<>();
		int blockers = 0;
		for (Card c : pool) {
			if ( blockers >= 5 ) break;
			if ( c.block <= 0 ) continue;
			int u = used.containsKey( c.id ) ? used.get( c.id ) : 0;
			if ( u >= 2 || u >= count( c.id ) ) continue;
			deck.add( c.id );
			used.put( c.id, u + 1 );
			blockers++;
		}
		for (int pass = 0; pass < 2 && deck.size() < 20; pass++) {
			for (Card c : pool) {
				if ( deck.size() >= 20 ) break;
				int cap = c.rarity.ordinal() >= Card.Rarity.LEGENDARY.ordinal() ? 1 : 2;
				int u = used.containsKey( c.id ) ? used.get( c.id ) : 0;
				if ( u >= cap || u >= count( c.id ) ) continue;
				if ( pass == 0 && u > 0 ) continue;
				deck.add( c.id );
				used.put( c.id, u + 1 );
			}
		}
		for (Card c : pool) {
			if ( deck.size() >= MIN_DECK ) break;
			int u = used.containsKey( c.id ) ? used.get( c.id ) : 0;
			if ( u >= count( c.id ) ) continue;
			deck.add( c.id );
			used.put( c.id, u + 1 );
		}
		save();
		return deck.size();
	}

	public ArrayList<Card> deckCards( String heroKey ) {
		load();
		ArrayList<Card> out = new ArrayList<>();
		for (String s : decks.get( active )) {
			Card c = Cards.get( s );
			if ( c != null && Cards.usable( c, heroKey ) ) out.add( c );
		}
		return out;
	}

	public int deckSize() {
		load();
		return decks.get( active ).size();
	}

	public int deckSize( int slot ) {
		load();
		return slot < 0 || slot >= decks.size() ? 0 : decks.get( slot ).size();
	}

	public int usableDeckSize( String heroKey ) {
		return deckCards( heroKey ).size();
	}

	public boolean deckValid( String heroKey ) {
		return usableDeckSize( heroKey ) >= MIN_DECK;
	}

	public ArrayList<Card> ownedCards() {
		load();
		ArrayList<Card> out = new ArrayList<>();
		for (Card c : Cards.everything()) if ( count( c.id ) > 0 && c.origin != Card.Origin.CURSE && c.origin != Card.Origin.TOKEN ) out.add( c );
		for (String id : new ArrayList<>( owned.keySet() )) {
			Card c = Cards.get( id );
			if ( c != null && ( c.fused() || c.custom() ) && count( id ) > 0 ) out.add( c );
		}
		return out;
	}

	public int ownedKinds() {
		return ownedCards().size();
	}

	public static int xpNeed( int level ) {
		return 3 + 2 * Math.max( 1, level );
	}

	public int level() {
		load();
		int l = 1;
		int left = xp;
		while ( left >= xpNeed( l ) ) {
			left -= xpNeed( l );
			l++;
		}
		return l;
	}

	public int xpIntoLevel() {
		load();
		int l = 1;
		int left = xp;
		while ( left >= xpNeed( l ) ) {
			left -= xpNeed( l );
			l++;
		}
		return left;
	}

	public int gainXp( int n ) {
		load();
		if ( n <= 0 ) return 0;
		int before = level();
		xp += n;
		save();
		return level() - before;
	}

	public int heroMaxHp() {
		return BASE_HP + HP_PER_LEVEL * level();
	}

	public int heroStrength() {
		return level() / STR_EVERY;
	}

	public void win( int tier ) {
		load();
		wins++;
		if ( tier >= unlockedTier ) unlockedTier = tier + 1;
		save();
	}

	public void addDust( int n ) {
		load();
		if ( n <= 0 ) return;
		dust += n;
		save();
	}

	public boolean canCraft( Card c, String heroKey ) {
		load();
		if ( c.plus || c.fused() || c.custom() || c.origin == Card.Origin.CURSE || c.origin == Card.Origin.TOKEN ) return false;
		if ( c.origin == Card.Origin.CLASS ) return c.lock != null && c.lock.equals( heroKey );
		if ( c.origin == Card.Origin.BEAST ) return seen.contains( c.id );
		return true;
	}

	public boolean craft( String id, String heroKey ) {
		load();
		Card c = Cards.get( id );
		if ( c == null || !canCraft( c, heroKey ) ) return false;
		int cost = Cards.craftCost( c );
		if ( dust < cost ) return false;
		dust -= cost;
		owned.put( id, count( id ) + 1 );
		seen.add( c.baseId );
		save();
		return true;
	}

	public boolean canUpgrade( String id ) {
		load();
		Card c = Cards.get( id );
		return c != null && c.canUpgrade() && count( id ) > 0 && dust >= Cards.upgradeCost( c );
	}

	public String upgrade( String id ) {
		load();
		Card c = Cards.get( id );
		if ( c == null || !c.canUpgrade() || count( id ) <= 0 ) return null;
		int cost = Cards.upgradeCost( c );
		if ( dust < cost ) return null;
		String up = c.nextId();
		if ( Cards.get( up ) == null ) return null;
		boolean wasInActive = inDeck( id ) > 0;
		int before = decks.get( active ).size();
		dust -= cost;
		int left = count( id ) - 1;
		if ( left <= 0 ) owned.remove( id ); else owned.put( id, left );
		owned.put( up, count( up ) + 1 );
		validate();
		if ( wasInActive && decks.get( active ).size() < before ) decks.get( active ).add( up );
		save();
		return up;
	}

	public int disenchant( String id ) {
		load();
		Card c = Cards.get( id );
		if ( c == null || spare( id ) <= 0 ) return 0;
		int v = Cards.dustValue( c );
		if ( v <= 0 ) return 0;
		int left = count( id ) - 1;
		if ( left <= 0 ) owned.remove( id ); else owned.put( id, left );
		dust += v;
		save();
		return v;
	}

	public int spareDust() {
		load();
		int total = 0;
		for (String id : new ArrayList<>( owned.keySet() )) {
			Card c = Cards.get( id );
			if ( c != null ) total += spare( id ) * Cards.dustValue( c );
		}
		return total;
	}

	public int disenchantSpare() {
		load();
		int total = 0;
		for (String id : new ArrayList<>( owned.keySet() )) {
			Card c = Cards.get( id );
			if ( c == null ) continue;
			int n = spare( id );
			if ( n <= 0 ) continue;
			total += n * Cards.dustValue( c );
			int left = count( id ) - n;
			if ( left <= 0 ) owned.remove( id ); else owned.put( id, left );
		}
		dust += total;
		save();
		return total;
	}

	public String fuse( String idA, String idB ) {
		load();
		Card a = Cards.get( idA );
		Card b = Cards.get( idB );
		if ( a == null || b == null || Cards.fuseProblem( a, b ) != null ) return null;
		if ( idA.equals( idB ) ? count( idA ) < 2 : ( count( idA ) < 1 || count( idB ) < 1 ) ) return null;
		int cost = Cards.fuseCost( a, b );
		if ( dust < cost ) return null;
		Card f = Cards.fuse( a, b );
		if ( f == null ) return null;
		dust -= cost;
		consume( idA );
		consume( idB );
		owned.put( f.id, count( f.id ) + 1 );
		seen.add( f.baseId );
		validate();
		save();
		return f.id;
	}

	private void consume( String id ) {
		int left = count( id ) - 1;
		if ( left <= 0 ) owned.remove( id ); else owned.put( id, left );
	}

	public boolean ownsRelic( String id ) {
		load();
		return relicsOwned.contains( id );
	}

	public boolean giveRelic( String id ) {
		load();
		if ( relicsOwned.contains( id ) ) return false;
		relicsOwned.add( id );
		save();
		return true;
	}

	public boolean relicOn( String id ) {
		load();
		return relicsOn.contains( id );
	}

	public ArrayList<String> ownedRelics() {
		load();
		ArrayList<String> out = new ArrayList<>();
		for (String r : Relics.GENERAL) if ( relicsOwned.contains( r ) ) out.add( r );
		return out;
	}

	public ArrayList<String> unownedRelics() {
		load();
		ArrayList<String> out = new ArrayList<>();
		for (String r : Relics.GENERAL) if ( !relicsOwned.contains( r ) ) out.add( r );
		return out;
	}

	public boolean toggleRelic( String id ) {
		load();
		if ( !relicsOwned.contains( id ) ) return false;
		if ( relicsOn.contains( id ) ) {
			relicsOn.remove( id );
		} else {
			if ( relicsOn.size() >= Relics.MAX_EQUIPPED ) return false;
			relicsOn.add( id );
		}
		save();
		return true;
	}

	public int equippedCount() {
		load();
		return relicsOn.size();
	}

	public boolean buyRelic( String id ) {
		load();
		if ( relicsOwned.contains( id ) || !Relics.isGeneral( id ) ) return false;
		int price = Relics.price( id );
		if ( dust < price ) return false;
		dust -= price;
		relicsOwned.add( id );
		save();
		return true;
	}

	public ArrayList<String> activeRelics( String heroKey ) {
		load();
		ArrayList<String> out = new ArrayList<>();
		String cr = Relics.classRelic( heroKey );
		if ( cr != null ) out.add( cr );
		out.addAll( relicsOn );
		return out;
	}

	public boolean firstBossWin( String oppId, int tier ) {
		load();
		String k = oppId + ":" + tier;
		if ( bossFirst.contains( k ) ) return false;
		bossFirst.add( k );
		save();
		return true;
	}

	public void ensureHero( String heroKey ) {
		load();
		if ( heroKey == null || seeded.contains( heroKey ) ) return;
		seeded.add( heroKey );
		for (Card c : Cards.classCards( heroKey )) {
			if ( c.rarity == Card.Rarity.COMMON && count( c.id ) == 0 ) {
				owned.put( c.id, 1 );
				seen.add( c.baseId );
			}
		}
		String cr = Relics.classRelic( heroKey );
		if ( cr != null ) relicsOwned.add( cr );
		save();
	}
}
