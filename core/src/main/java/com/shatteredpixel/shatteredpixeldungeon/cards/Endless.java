package com.shatteredpixel.shatteredpixeldungeon.cards;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDuel;

public class Endless {

	public static final int KINDS = 8;

	public int enemyStr;
	public int enemyBlockPerAct;
	public int wounds;
	public int enemyRegenPct;
	public int startWeak;
	public int startVuln;
	public int poisonOnHit;
	public int handPenalty;
	public int rampEvery;
	public int rampAmount;
	public int level;

	public static String roman( int n ) {
		if ( n <= 0 ) return "0";
		int[] v = { 1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1 };
		String[] s = { "M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I" };
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < v.length; i++) {
			while ( n >= v[i] ) {
				b.append( s[i] );
				n -= v[i];
			}
		}
		return b.toString();
	}

	public static int kindOf( int step ) {
		return ( step - 1 ) % KINDS;
	}

	public static int powerOf( int step ) {
		return 1 + ( step - 1 ) / KINDS;
	}

	public static Endless forLevel( int level ) {
		Endless e = new Endless();
		e.level = Math.max( 0, level );
		for (int step = 1; step <= e.level; step++) {
			int p = powerOf( step );
			switch ( kindOf( step ) ) {
				case 0: e.enemyStr += p; break;
				case 1: e.enemyBlockPerAct += 3 * p; break;
				case 2: e.wounds += p; break;
				case 3: e.enemyRegenPct += 2 * p; break;
				case 4: e.startWeak += p; e.startVuln += p; break;
				case 5: e.poisonOnHit += p; break;
				case 6: e.handPenalty += p; break;
				default:
					e.rampEvery = e.rampEvery == 0 ? 4 : Math.max( 2, e.rampEvery );
					e.rampAmount += p;
					break;
			}
		}
		e.handPenalty = Math.min( e.handPenalty, 3 );
		return e;
	}

	public static String stepText( int step ) {
		int p = powerOf( step );
		String key = "endless_k" + kindOf( step );
		switch ( kindOf( step ) ) {
			case 1: return Messages.get( WndDuel.class, key, 3 * p );
			case 3: return Messages.get( WndDuel.class, key, 2 * p );
			default: return Messages.get( WndDuel.class, key, p );
		}
	}

	public static String summary( int level ) {
		StringBuilder b = new StringBuilder();
		for (int step = 1; step <= level; step++) {
			if ( b.length() > 0 ) b.append( '\n' );
			b.append( roman( step ) ).append( ": " ).append( stepText( step ) );
		}
		return b.toString();
	}
}
