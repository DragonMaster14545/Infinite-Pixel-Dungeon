package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyDef;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyMarket;
import com.shatteredpixel.shatteredpixeldungeon.currency.RunReward;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.math.BigInteger;
import java.util.ArrayList;

public class GiftPack {

	public static final int BUILTIN = 0;
	public static final int REWARD = 1;
	public static final int PERMANENT = 2;
	public static final int TEMPORARY = 3;

	private static final int MAX_ENTRIES = 64;
	private static final int MAX_NAME = 40;

	public static class Entry {
		public String id;
		public BigInteger amount = BigInteger.ZERO;
		public int type = BUILTIN;
		public String name = "";
		public int color = 0xFFFFFF;
		public int sprite = 0;
		public double value = 0;
		public int tier = -1;
		public int kind = -1;
		public long stamp = 0;
	}

	private final ArrayList<Entry> entries = new ArrayList<>();

	public ArrayList<Entry> entries() {
		return entries;
	}

	public boolean isEmpty() {
		return entries.isEmpty();
	}

	public void clear() {
		entries.clear();
	}

	public BigInteger amountOf( String id ) {
		for (Entry e : entries) if (e.id.equals( id )) return e.amount;
		return BigInteger.ZERO;
	}

	public static boolean giftable( String id ) {
		return Currencies.get( id ).signum() > 0;
	}

	private static Entry describe( String id ) {
		Entry e = new Entry();
		e.id = id;
		if (Currencies.isBuiltin( id )) {
			e.type = BUILTIN;
			return e;
		}
		e.name = Currencies.displayName( id );
		e.color = Currencies.color( id );
		e.sprite = Currencies.sprite( id );
		CurrencyDef d = Currencies.def( id );
		if (d != null) e.value = d.value;
		if (RunReward.isReward( id )) {
			e.type = REWARD;
			e.tier = RunReward.tierOf( id );
			e.kind = RunReward.kindOf( id );
			e.stamp = RunReward.stampOf( id );
			e.value = RunReward.valueOf( id );
			String n = RunReward.nameOf( id );
			if (n != null) e.name = n;
		} else if (Currencies.isPermanent( id )) {
			e.type = PERMANENT;
		} else {
			e.type = TEMPORARY;
		}
		return e;
	}

	public boolean add( String id, BigInteger amount ) {
		if (amount == null || amount.signum() <= 0) return false;
		for (Entry e : entries) {
			if (e.id.equals( id )) {
				e.amount = e.amount.add( amount );
				return true;
			}
		}
		if (entries.size() >= MAX_ENTRIES) return false;
		Entry e = describe( id );
		e.amount = amount;
		entries.add( e );
		return true;
	}

	public BigInteger take( String id ) {
		for (int i = 0; i < entries.size(); i++) {
			if (entries.get( i ).id.equals( id )) return entries.remove( i ).amount;
		}
		return BigInteger.ZERO;
	}

	public void returnAll() {
		for (Entry e : entries) Currencies.add( e.id, e.amount );
		entries.clear();
	}

	private static String clean( String s ) {
		if (s == null) return "";
		String t = s.replaceAll( "[\\r\\n\\t]", " " ).trim();
		return t.length() > MAX_NAME ? t.substring( 0, MAX_NAME ) : t;
	}

	private static String temporaryId( Entry e ) {
		String base = e.id.replaceAll( "[^A-Za-z0-9_]", "" );
		return "gift_" + base + "_" + Integer.toHexString( e.name.hashCode() );
	}

	public int claimAll() {
		int claimed = 0;
		for (Entry e : new ArrayList<>( entries )) {
			String id = e.id;
			if (e.type == REWARD) {
				if (e.tier >= 0 && e.tier < CurrencyMarket.TIER_SPRITE.length) {
					RunReward.importDef( id, clean( e.name ), e.tier, e.value, e.color, e.kind, e.stamp );
				} else {
					continue;
				}
			} else if (e.type == PERMANENT) {
				if (Currencies.def( id ) == null && !Currencies.isBuiltin( id )) {
					Currencies.defineCustom( new CurrencyDef( id ).name( clean( e.name ) ).color( e.color )
							.sprite( e.sprite ).value( e.value ).permanent( true ) );
				}
			} else if (e.type == TEMPORARY) {
				id = temporaryId( e );
				if (Currencies.def( id ) == null) {
					Currencies.defineCustom( new CurrencyDef( id ).name( clean( e.name ) ).color( e.color )
							.sprite( e.sprite ).value( e.value ) );
				}
			}
			Currencies.add( id, e.amount );
			GLog.p( Messages.get( GiftPack.class, "claimed_line", Currencies.fmt( id, e.amount ) ) );
			entries.remove( e );
			claimed++;
		}
		return claimed;
	}

	public String summary() {
		StringBuilder sb = new StringBuilder();
		for (Entry e : entries) {
			if (sb.length() > 0) sb.append( "\n" );
			String name = e.type == BUILTIN ? Currencies.displayName( e.id ) : clean( e.name );
			sb.append( Messages.get( GiftPack.class, "line", name, Big.fmt( e.amount ) ) );
		}
		return sb.toString();
	}

	public void store( Bundle bundle, String prefix ) {
		String[] ids = new String[entries.size()];
		for (int i = 0; i < ids.length; i++) {
			Entry e = entries.get( i );
			ids[i] = e.id;
			String k = prefix + i + "_";
			Big.put( bundle, k + "amount", e.amount );
			bundle.put( k + "type", e.type );
			bundle.put( k + "name", e.name );
			bundle.put( k + "color", e.color );
			bundle.put( k + "sprite", e.sprite );
			bundle.put( k + "value", Double.toString( e.value ) );
			bundle.put( k + "tier", e.tier );
			bundle.put( k + "kind", e.kind );
			bundle.put( k + "stamp", Long.toString( e.stamp ) );
		}
		bundle.put( prefix + "ids", ids );
	}

	public void restore( Bundle bundle, String prefix ) {
		entries.clear();
		if (!bundle.contains( prefix + "ids" )) return;
		String[] ids = bundle.getStringArray( prefix + "ids" );
		if (ids == null) return;
		for (int i = 0; i < ids.length && entries.size() < MAX_ENTRIES; i++) {
			String k = prefix + i + "_";
			Entry e = new Entry();
			e.id = ids[i];
			e.amount = Big.getBig( bundle, k + "amount" );
			if (e.amount.signum() <= 0) continue;
			e.type = bundle.getInt( k + "type" );
			if (e.type < BUILTIN || e.type > TEMPORARY) continue;
			if (e.type == BUILTIN && !Currencies.isBuiltin( e.id )) continue;
			e.name = bundle.getString( k + "name" );
			e.color = bundle.getInt( k + "color" ) & 0xFFFFFF;
			e.sprite = bundle.getInt( k + "sprite" );
			e.tier = bundle.getInt( k + "tier" );
			e.kind = bundle.getInt( k + "kind" );
			try {
				e.value = Double.parseDouble( bundle.getString( k + "value" ) );
				e.stamp = Long.parseLong( bundle.getString( k + "stamp" ) );
			} catch (NumberFormatException ex) {
				e.value = 0;
				e.stamp = 0;
			}
			entries.add( e );
		}
	}
}
