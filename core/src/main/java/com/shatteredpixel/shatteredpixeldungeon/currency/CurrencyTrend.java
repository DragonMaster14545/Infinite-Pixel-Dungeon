package com.shatteredpixel.shatteredpixeldungeon.currency;

public class CurrencyTrend {

	public static final double[] AMP = { 0.08, 0.12, 0.16, 0.22, 0.30 };
	public static final double DEFAULT_AMP = 0.12;
	public static final double MIN = 0.6;
	public static final double MAX = 1.5;
	public static final long DAY_MS = 86400000L;

	public static long today() {
		return System.currentTimeMillis() / DAY_MS;
	}

	private static long mix( long z ) {
		z += 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	public static double factor( String id ) {
		return factor( id, today() );
	}

	public static double factor( String id, long day ) {
		int tier = RunReward.tierOf( id );
		double amp = tier >= 0 ? AMP[tier] : DEFAULT_AMP;
		long h = mix( id.hashCode() * 31L + 7L );
		double period = 7 + (h & 7);
		double phase = ((h >>> 8) & 1023) / 1024.0;
		double wave = Math.sin( 2 * Math.PI * (day / period + phase) );
		long n = mix( h ^ (day * 0x632BE59BD9B4E019L) );
		double noise = ((n & 1023) / 1023.0 - 0.5) * 0.06;
		double f = 1 + amp * wave + noise;
		return Math.max( MIN, Math.min( MAX, f ) );
	}

	public static int percent( String id ) {
		return (int) Math.round( (factor( id ) - 1) * 100 );
	}

	public static int direction( String id ) {
		double d = factor( id ) - factor( id, today() - 1 );
		return d > 0.005 ? 1 : d < -0.005 ? -1 : 0;
	}
}
