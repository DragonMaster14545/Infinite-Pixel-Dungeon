package com.shatteredpixel.shatteredpixeldungeon.utils;

import java.math.BigInteger;

public final class AchievementMath {

	private AchievementMath() {}

	public static final int PATTERN = 0;
	public static final int ECON = 1;
	public static final int LINEAR = 2;

	public static final int RECORD_CAP = 100;

	private static final int[] PATTERN_STEPS = { 10, 25, 50 };

	public static BigInteger target( int curve, BigInteger base, int level ) {
		if ( level < 1 ) level = 1;
		switch ( curve ) {
			case ECON:
				return base.multiply( BigInteger.valueOf( 5 ).pow( level - 1 ) );
			case LINEAR:
				return base.multiply( BigInteger.valueOf( level ) );
			default:
				int i = level - 1;
				BigInteger v = base.multiply( BigInteger.valueOf( PATTERN_STEPS[i % 3] ) ).multiply( BigInteger.TEN.pow( i / 3 ) );
				return v.add( BigInteger.valueOf( 5 ) ).divide( BigInteger.TEN );
		}
	}

	private static final int[] ROMAN_VALUES = { 1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1 };
	private static final String[] ROMAN_SYMBOLS = { "M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I" };

	public static String roman( long n ) {
		if ( n <= 0 ) return "";
		StringBuilder sb = new StringBuilder();
		long thousands = n / 1000;
		for (long i = 0; i < thousands; i++) sb.append( 'M' );
		int rest = (int) ( n % 1000 );
		for (int i = 1; i < ROMAN_VALUES.length; i++) {
			while ( rest >= ROMAN_VALUES[i] ) {
				sb.append( ROMAN_SYMBOLS[i] );
				rest -= ROMAN_VALUES[i];
			}
		}
		return sb.toString();
	}

	public static long rankNeed( long rank ) {
		if ( rank <= 0 ) return 0;
		return 3L * rank * ( rank + 1 ) / 2L;
	}

	public static long rankFor( long totalLevels ) {
		if ( totalLevels <= 0 ) return 0;
		long r = (long) Math.floor( ( -1d + Math.sqrt( 1d + 8d * totalLevels / 3d ) ) / 2d );
		while ( r > 0 && rankNeed( r ) > totalLevels ) r--;
		while ( rankNeed( r + 1 ) <= totalLevels ) r++;
		return r;
	}

	public static final int NAMED_RANKS = 5;
	public static final int RANKS_PER_NAME = 5;

	public static int rankNameIndex( long rank ) {
		return (int) Math.min( NAMED_RANKS - 1, Math.max( 0, rank ) / RANKS_PER_NAME );
	}

	public static long rankNameTier( long rank ) {
		long over = rank - ( NAMED_RANKS - 1L ) * RANKS_PER_NAME;
		if ( over < 0 ) return 1;
		return over / RANKS_PER_NAME + 1;
	}

	public static boolean isTitleLevel( long level ) {
		if ( level == 1 || level == 5 ) return true;
		if ( level < 10 ) return false;
		long v = level;
		while ( v >= 100 && v % 10 == 0 ) v /= 10;
		return v == 10 || v == 25 || v == 50;
	}

	public static int tierColor( int level ) {
		if ( level <= 0 ) return 0x555555;
		if ( level < 5 ) return 0xB87333;
		if ( level < 10 ) return 0xC0C0C0;
		if ( level < 20 ) return 0xFFD700;
		if ( level < 35 ) return 0x6FE0D0;
		if ( level < 50 ) return 0x5FD15F;
		if ( level < 75 ) return 0xE05060;
		if ( level < 100 ) return 0x6FA8FF;
		float h = ( level * 17 ) % 360;
		return hsv( h );
	}

	private static int hsv( float h ) {
		float c = 1f, x = 1f - Math.abs( ( h / 60f ) % 2f - 1f );
		float r, g, b;
		if ( h < 60 ) { r = c; g = x; b = 0; }
		else if ( h < 120 ) { r = x; g = c; b = 0; }
		else if ( h < 180 ) { r = 0; g = c; b = x; }
		else if ( h < 240 ) { r = 0; g = x; b = c; }
		else if ( h < 300 ) { r = x; g = 0; b = c; }
		else { r = c; g = 0; b = x; }
		return ( (int) ( r * 255 ) << 16 ) | ( (int) ( g * 255 ) << 8 ) | (int) ( b * 255 );
	}
}
