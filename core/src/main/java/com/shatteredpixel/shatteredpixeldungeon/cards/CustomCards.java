package com.shatteredpixel.shatteredpixeldungeon.cards;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;

public class CustomCards {

	private static final String FILE = "card_custom.dat";
	private static final String KEY = "defs";
	private static final String PREFIX = "cx_";
	private static final int FIELDS = 29;

	private static boolean loaded = false;
	private static final LinkedHashMap<String, String> DEFS = new LinkedHashMap<>();

	public static synchronized void ensureLoaded() {
		if ( loaded ) return;
		loaded = true;
		try {
			if ( FileUtils.fileExists( FILE ) ) {
				Bundle b = FileUtils.bundleFromFile( FILE );
				if ( b.contains( KEY ) ) {
					for (String line : b.getStringArray( KEY )) {
						Card c = parse( line );
						if ( c != null ) {
							DEFS.put( c.id, line );
							Cards.registerCustom( c );
						}
					}
				}
			}
		} catch (IOException | RuntimeException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	private static void save() {
		Bundle b = new Bundle();
		b.put( KEY, DEFS.values().toArray( new String[0] ) );
		try {
			FileUtils.bundleToFile( FILE, b );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	public static synchronized int importDefs( String[] lines ) {
		ensureLoaded();
		int n = 0;
		for (String line : lines) {
			Card c = parse( line );
			if ( c == null ) continue;
			DEFS.put( c.id, line );
			Cards.registerCustom( c );
			int qty = qty( line );
			if ( qty > 0 ) CardCollection.INSTANCE.add( c.id, qty );
			n++;
		}
		if ( n > 0 ) save();
		return n;
	}

	private static int num( String[] f, int i, int def ) {
		if ( i >= f.length ) return def;
		try {
			return Math.max( -1, Math.min( 9999, Integer.parseInt( f[i].trim() ) ) );
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static int qty( String line ) {
		String[] f = line.split( "\\|", -1 );
		return Math.max( 0, Math.min( 99, num( f, 27, 1 ) ) );
	}

	private static Card.Sp sp( String[] f, int i ) {
		if ( i >= f.length || f[i].trim().isEmpty() ) return Card.Sp.NONE;
		try {
			return Card.Sp.valueOf( f[i].trim().toUpperCase() );
		} catch (IllegalArgumentException e) {
			return Card.Sp.NONE;
		}
	}

	private static String token( String[] f, int i ) {
		if ( i >= f.length ) return null;
		String t = f[i].trim();
		if ( t.isEmpty() ) return null;
		for (String ok : new String[]{ "shiv", "hawk", "rat_token" } ) if ( ok.equals( t ) ) return t;
		return "shiv";
	}

	public static Card parse( String line ) {
		if ( line == null ) return null;
		String[] f = line.split( "\\|", -1 );
		if ( f.length < 20 ) return null;
		String id = f[0].trim();
		if ( !id.startsWith( PREFIX ) || id.length() < 4 || !id.matches( "[a-z0-9_]+" ) ) return null;
		Card.Kind kind;
		try {
			kind = Card.Kind.valueOf( f[3].trim().toUpperCase() );
		} catch (IllegalArgumentException e) {
			return null;
		}
		if ( kind == Card.Kind.CURSE ) return null;
		String lock = f.length > 28 && !f[28].trim().isEmpty() ? f[28].trim().toUpperCase() : null;
		Card c = new Card( id, kind, Card.Rarity.CUSTOM, lock == null ? Card.Origin.CLASSIC : Card.Origin.CLASS, Math.max( -1, Math.min( 9, num( f, 4, 1 ) ) ) );
		c.customName = f[1].trim().isEmpty() ? id : f[1].trim();
		c.customDesc = f[2].trim();
		c.dmg = Math.max( 0, num( f, 5, 0 ) );
		c.hits = Math.max( 1, num( f, 6, 1 ) );
		c.dmg2 = Math.max( 0, num( f, 7, 0 ) );
		c.hits2 = Math.max( 1, num( f, 8, 1 ) );
		c.block = Math.max( 0, num( f, 9, 0 ) );
		c.draw = Math.max( 0, num( f, 10, 0 ) );
		c.energy = Math.max( 0, num( f, 11, 0 ) );
		c.heal = Math.max( 0, num( f, 12, 0 ) );
		c.str = Math.max( 0, num( f, 13, 0 ) );
		c.vuln = Math.max( 0, num( f, 14, 0 ) );
		c.weak = Math.max( 0, num( f, 15, 0 ) );
		c.frail = Math.max( 0, num( f, 16, 0 ) );
		c.poison = Math.max( 0, num( f, 17, 0 ) );
		c.self = Math.max( 0, num( f, 18, 0 ) );
		String flags = f[19].toLowerCase();
		c.exhaust = flags.indexOf( 'e' ) >= 0;
		c.retain = flags.indexOf( 'r' ) >= 0;
		c.innate = flags.indexOf( 'i' ) >= 0;
		c.sp = sp( f, 20 );
		c.spv = Math.max( 0, num( f, 21, 0 ) );
		c.sp2 = sp( f, 22 );
		c.spv2 = Math.max( 0, num( f, 23, 0 ) );
		c.token = token( f, 24 );
		c.token2 = token( f, 25 );
		if ( c.sp == Card.Sp.ADD_TOKEN && c.token == null ) c.token = "shiv";
		if ( c.sp2 == Card.Sp.ADD_TOKEN && c.token2 == null ) c.token2 = "shiv";
		if ( f.length > 26 && !f[26].trim().isEmpty() ) c.art = f[26].trim();
		if ( lock != null ) c.lock = lock;
		return c;
	}

	public static ArrayList<String> ids() {
		ensureLoaded();
		return new ArrayList<>( DEFS.keySet() );
	}
}
