package com.shatteredpixel.shatteredpixeldungeon.currency;

import java.io.IOException;
import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

public class CurrencyLog {

	public static final int MAX = 50;

	private static final String FILE = "currency_log.dat";

	public static class Entry {
		public long time;
		public String kind;
		public String id;
		public String name;
		public String amount;
		public String extra;
	}

	private static ArrayList<Entry> entries = null;
	private static int muted = 0;

	public static void mute() {
		muted++;
	}

	public static void unmute() {
		muted = Math.max( 0, muted - 1 );
	}

	public static boolean muted() {
		return muted > 0;
	}

	private static ArrayList<Entry> list() {
		if (entries == null) {
			entries = new ArrayList<>();
			try {
				if (FileUtils.fileExists( FILE )) {
					Bundle b = FileUtils.bundleFromFile( FILE );
					int n = b.getInt( "n" );
					for (int i = 0; i < n; i++) {
						Entry e = new Entry();
						e.time = Long.parseLong( b.getString( "t" + i ) );
						e.kind = b.getString( "k" + i );
						e.id = b.getString( "c" + i );
						e.name = b.getString( "m" + i );
						e.amount = b.getString( "a" + i );
						e.extra = b.getString( "e" + i );
						entries.add( e );
					}
				}
			} catch (Exception ex) {
				entries = new ArrayList<>();
			}
		}
		return entries;
	}

	private static void save() {
		ArrayList<Entry> l = list();
		Bundle b = new Bundle();
		b.put( "n", l.size() );
		for (int i = 0; i < l.size(); i++) {
			Entry e = l.get( i );
			b.put( "t" + i, Long.toString( e.time ) );
			b.put( "k" + i, e.kind );
			b.put( "c" + i, e.id );
			b.put( "m" + i, e.name );
			b.put( "a" + i, e.amount );
			b.put( "e" + i, e.extra == null ? "" : e.extra );
		}
		try {
			FileUtils.bundleToFile( FILE, b );
		} catch (IOException ex) {
			ShatteredPixelDungeon.reportException( ex );
		}
	}

	public static void add( String kind, String id, BigInteger amount, String extra ) {
		Entry e = new Entry();
		e.time = System.currentTimeMillis();
		e.kind = kind;
		e.id = id;
		e.name = Currencies.displayName( id );
		e.amount = amount == null ? "0" : amount.toString();
		e.extra = extra == null ? "" : extra;
		ArrayList<Entry> l = list();
		l.add( e );
		while (l.size() > MAX) l.remove( 0 );
		save();
	}

	public static ArrayList<Entry> recent( String id, int limit ) {
		ArrayList<Entry> out = new ArrayList<>();
		ArrayList<Entry> l = list();
		for (int i = l.size() - 1; i >= 0 && out.size() < limit; i--) {
			Entry e = l.get( i );
			if (id == null || id.equals( e.id )) out.add( e );
		}
		return out;
	}

	public static String format( Entry e ) {
		String stamp = new SimpleDateFormat( "MM-dd HH:mm", Locale.US ).format( new Date( e.time ) );
		String amount;
		try {
			amount = Big.fmt( new BigInteger( e.amount ) );
		} catch (Exception ex) {
			amount = e.amount;
		}
		return stamp + "  " + Messages.get( CurrencyLog.class, e.kind, e.name, amount, e.extra );
	}
}
