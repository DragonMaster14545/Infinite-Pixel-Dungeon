package com.shatteredpixel.shatteredpixeldungeon.currency;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;

public class CurrencyConvert {

	public static final int FUSE_IN = 3;
	public static final int FUSE_OUT = 1;
	public static final int CONVERT_FEE_PERCENT = 2;

	public static double base( String id ) {
		int tier = RunReward.tierOf( id );
		if (tier >= 0) return CurrencyMarket.TIER_BASE[tier];
		CurrencyDef def = Currencies.def( id );
		return def != null ? def.value : 0;
	}

	public static double worth( String id ) {
		double b = base( id );
		return Currencies.isPermanent( id ) ? b * CurrencyTrend.factor( id ) : b;
	}

	public static boolean charmable( String id ) {
		return !Currencies.isBuiltin( id ) && base( id ) > 0;
	}

	public static boolean convertible( String id ) {
		return Currencies.isPermanent( id ) && !Currencies.isBuiltin( id ) && base( id ) > 0;
	}

	public static ArrayList<String> targets( String from ) {
		ArrayList<String> out = new ArrayList<>();
		for (String id : Currencies.ids( false, true )) {
			if (!id.equals( from ) && convertible( id )) out.add( id );
		}
		return out;
	}

	private static BigInteger scaled( String id ) {
		return BigInteger.valueOf( Math.max( 1, Math.round( worth( id ) * 100 ) ) );
	}

	public static BigInteger[] preview( String from, String to, BigInteger amount ) {
		return quote( from, to, amount, CONVERT_FEE_PERCENT );
	}

	private static BigInteger[] quote( String from, String to, BigInteger amount, int feePercent ) {
		BigInteger sb = scaled( from );
		BigInteger tb = scaled( to );
		BigInteger keep = BigInteger.valueOf( 100 - feePercent );
		BigInteger hundred = BigInteger.valueOf( 100 );
		BigInteger out = amount.multiply( sb ).multiply( keep ).divide( tb.multiply( hundred ) );
		BigInteger in = out.multiply( tb ).multiply( hundred ).add( sb.multiply( keep ) ).subtract( BigInteger.ONE ).divide( sb.multiply( keep ) );
		if (in.compareTo( amount ) > 0) in = amount;
		return new BigInteger[]{ in, out };
	}

	public static String rate( String from, String to ) {
		double r = scaled( from ).doubleValue() / scaled( to ).doubleValue();
		return r >= 100 ? Long.toString( Math.round( r ) ) : String.format( "%.2f", r );
	}

	public static boolean convert( String from, String to, BigInteger amount ) {
		if (!convertible( from ) || !convertible( to )) return false;
		BigInteger[] p = preview( from, to, amount );
		if (p[1].signum() <= 0 || p[0].signum() <= 0) return false;
		CurrencyLog.mute();
		try {
			if (!Currencies.spend( from, p[0] )) return false;
			Currencies.add( to, p[1] );
		} finally {
			CurrencyLog.unmute();
		}
		CurrencyLog.add( "convert", from, p[0], Currencies.fmt( to, p[1] ) );
		return true;
	}

	public static BigInteger[] burnPreview( String id, BigInteger amount ) {
		BigInteger out = new BigDecimal( amount ).multiply( BigDecimal.valueOf( worth( id ) * 0.05 ) )
				.setScale( 0, RoundingMode.DOWN ).toBigInteger();
		return new BigInteger[]{ amount, out };
	}

	public static boolean burn( String id, BigInteger amount ) {
		if (!convertible( id )) return false;
		BigInteger[] p = burnPreview( id, amount );
		if (p[1].signum() <= 0) return false;
		CurrencyLog.mute();
		try {
			if (!Currencies.spend( id, p[0] )) return false;
			Currencies.add( Currencies.RUBY, p[1] );
		} finally {
			CurrencyLog.unmute();
		}
		CurrencyLog.add( "burn", id, p[0], Currencies.fmt( Currencies.RUBY, p[1] ) );
		return true;
	}

	public static boolean canFuse( String id ) {
		int t = RunReward.tierOf( id );
		return Currencies.isPermanent( id ) && t >= 0 && t < CurrencyMarket.TIER_BASE.length - 1;
	}

	public static ArrayList<String> fuseTargets( String from ) {
		ArrayList<String> out = new ArrayList<>();
		if (!canFuse( from )) return out;
		int want = RunReward.tierOf( from ) + 1;
		for (String id : Currencies.ids( false, true )) {
			if (!id.equals( from ) && Currencies.isPermanent( id ) && RunReward.tierOf( id ) == want) out.add( id );
		}
		return out;
	}

	public static BigInteger[] fusePreview( String from, String to, BigInteger amount ) {
		return quote( from, to, amount, 0 );
	}

	public static boolean fuse( String from, String to, BigInteger amount ) {
		if (!fuseTargets( from ).contains( to )) return false;
		BigInteger[] p = fusePreview( from, to, amount );
		if (p[1].signum() <= 0 || p[0].signum() <= 0) return false;
		CurrencyLog.mute();
		try {
			if (!Currencies.spend( from, p[0] )) return false;
			Currencies.add( to, p[1] );
		} finally {
			CurrencyLog.unmute();
		}
		CurrencyLog.add( "fuse", from, p[0], Currencies.fmt( to, p[1] ) );
		return true;
	}

	public static BigInteger costFor( String id, double value ) {
		double unit = worth( id );
		if (unit <= 0) return BigInteger.ONE;
		return BigInteger.valueOf( Math.max( 1L, (long) Math.ceil( value / unit ) ) );
	}
}
