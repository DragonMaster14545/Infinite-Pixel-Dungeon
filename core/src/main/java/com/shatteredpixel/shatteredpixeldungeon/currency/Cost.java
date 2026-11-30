package com.shatteredpixel.shatteredpixeldungeon.currency;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class Cost {

	private final LinkedHashMap<String, BigInteger> parts = new LinkedHashMap<>();

	public Cost() {
	}

	public Cost( String id, BigInteger amount ) {
		add( id, amount );
	}

	public static Cost of( String id, BigInteger amount ) {
		return new Cost( id, amount );
	}

	public static Cost of( String id, long amount ) {
		return new Cost( id, BigInteger.valueOf( amount ) );
	}

	public Cost add( String id, BigInteger amount ) {
		if (amount == null || amount.signum() <= 0) return this;
		BigInteger cur = parts.get( id );
		parts.put( id, cur == null ? amount : cur.add( amount ) );
		return this;
	}

	public Cost add( String id, long amount ) {
		return add( id, BigInteger.valueOf( amount ) );
	}

	public Cost scaled( int percent ) {
		Cost c = new Cost();
		for (Map.Entry<String, BigInteger> e : parts.entrySet()) {
			BigInteger v = e.getValue().multiply( BigInteger.valueOf( percent ) ).divide( BigInteger.valueOf( 100 ) );
			if (v.signum() <= 0 && e.getValue().signum() > 0) v = BigInteger.ONE;
			c.parts.put( e.getKey(), v );
		}
		return c;
	}

	public boolean isFree() {
		return parts.isEmpty();
	}

	public BigInteger amount( String id ) {
		BigInteger v = parts.get( id );
		return v == null ? BigInteger.ZERO : v;
	}

	public ArrayList<String> ids() {
		return new ArrayList<>( parts.keySet() );
	}

	public boolean canAfford() {
		for (Map.Entry<String, BigInteger> e : parts.entrySet()) {
			if (!Currencies.canAfford( e.getKey(), e.getValue() )) return false;
		}
		return true;
	}

	public boolean pay() {
		if (!canAfford()) return false;
		for (Map.Entry<String, BigInteger> e : parts.entrySet()) {
			Currencies.spend( e.getKey(), e.getValue() );
		}
		return true;
	}

	public String describe() {
		StringBuilder sb = new StringBuilder();
		for (Map.Entry<String, BigInteger> e : parts.entrySet()) {
			if (sb.length() > 0) sb.append( ", " );
			sb.append( Currencies.fmt( e.getKey(), e.getValue() ) );
		}
		return sb.toString();
	}
}
