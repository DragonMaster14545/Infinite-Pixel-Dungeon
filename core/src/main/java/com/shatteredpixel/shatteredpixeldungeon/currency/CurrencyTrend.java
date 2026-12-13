package com.shatteredpixel.shatteredpixeldungeon.currency;

public class CurrencyTrend {

	public static final double[] AMP = { 0.08, 0.12, 0.16, 0.22, 0.30 };
	public static final double DEFAULT_AMP = 0.12;
	public static final double MIN = 0.6;
	public static final double MAX = 1.5;

	public static final long TICK_MS = 10000L;
	public static final long FAST_SPAN = 6L;
	public static final long MID_SPAN = 360L;
	public static final long SLOW_SPAN = 25920L;
	public static final double FAST_WEIGHT = 0.25;
	public static final double MID_WEIGHT = 0.4;
	public static final double SLOW_WEIGHT = 0.35;
	public static final double JITTER = 0.02;
	public static final long DIRECTION_TICKS = FAST_SPAN;

	public static long tick() {
		return System.currentTimeMillis() / TICK_MS;
	}

	private static long mix( long z ) {
		z += 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	private static double knot( long h, long span, long k ) {
		long n = mix( h ^ (span * 0x9E3779B97F4A7C15L) ^ (k * 0x632BE59BD9B4E019L) );
		return ((n & 0xFFFFF) / (double) 0xFFFFF) * 2 - 1;
	}

	private static double layer( long h, long tick, long span ) {
		long k = Math.floorDiv( tick, span );
		double t = (tick - k * span) / (double) span;
		t = t * t * (3 - 2 * t);
		return knot( h, span, k ) * (1 - t) + knot( h, span, k + 1 ) * t;
	}

	public static double factor( String id ) {
		return factor( id, tick() );
	}

	public static double factor( String id, long tick ) {
		int t = RunReward.tierOf( id );
		double amp = t >= 0 ? AMP[t] : DEFAULT_AMP;
		long h = mix( id.hashCode() * 31L + 7L );
		double wave = FAST_WEIGHT * layer( h, tick, FAST_SPAN )
				+ MID_WEIGHT * layer( h, tick, MID_SPAN )
				+ SLOW_WEIGHT * layer( h, tick, SLOW_SPAN );
		long n = mix( h ^ (tick * 0x632BE59BD9B4E019L) );
		double noise = ((n & 1023) / 1023.0 - 0.5) * JITTER;
		double f = 1 + amp * wave + noise;
		return Math.max( MIN, Math.min( MAX, f ) );
	}

	public static int percent( String id ) {
		return (int) Math.round( (factor( id ) - 1) * 100 );
	}

	public static int direction( String id ) {
		double d = factor( id ) - factor( id, tick() - DIRECTION_TICKS );
		return d > 0.003 ? 1 : d < -0.003 ? -1 : 0;
	}
}
