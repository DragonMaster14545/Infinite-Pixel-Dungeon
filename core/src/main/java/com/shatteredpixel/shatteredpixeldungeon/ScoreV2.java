package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;

import java.math.BigInteger;

public class ScoreV2 {

	public static final int PROGRESS = 0;
	public static final int DEPTH = 1;
	public static final int KILLS = 2;
	public static final int TREASURE = 3;
	public static final int EXPLORE = 4;
	public static final int BOSSES = 5;
	public static final int QUESTS = 6;
	public static final int PARTS = 7;

	public static BigInteger isqrt( BigInteger n ) {
		if (n.signum() <= 0) return BigInteger.ZERO;
		BigInteger x = BigInteger.ONE.shiftLeft( (n.bitLength() + 1) / 2 );
		while (true) {
			BigInteger y = x.add( n.divide( x ) ).shiftRight( 1 );
			if (y.compareTo( x ) >= 0) return x;
			x = y;
		}
	}

	public static BigInteger calculate() {
		BigInteger[] p = new BigInteger[PARTS];
		BigInteger lvl = BigInteger.valueOf( Dungeon.hero.lvl );
		BigInteger depth = BigInteger.valueOf( Math.max( 0, Statistics.deepestFloor ) );

		p[PROGRESS] = lvl.multiply( depth ).multiply( BigInteger.valueOf( 50 ) );
		p[DEPTH] = depth.multiply( depth ).multiply( BigInteger.valueOf( 40 ) );
		p[KILLS] = BigInteger.valueOf( Math.max( 0, Statistics.enemiesSlain ) )
				.multiply( BigInteger.valueOf( 5 ).add( depth.shiftRight( 1 ) ) );

		if (Statistics.heldItemValue.signum() == 0) {
			for (Item i : Dungeon.hero.belongings) {
				Statistics.heldItemValue = Statistics.heldItemValue.add( i.value() );
				if (i instanceof CorpseDust && Statistics.deepestFloor >= 10) {
					Statistics.questScores[1] = 2000;
				}
			}
		}
		p[TREASURE] = isqrt( Statistics.goldCollected.add( Statistics.heldItemValue ) ).multiply( BigInteger.valueOf( 25 ) );

		int explore = 0;
		int perFloor = Statistics.floorsExplored.size * 100;
		for (float percent : Statistics.floorsExplored.valueList()) {
			explore += Math.round( percent * perFloor );
		}
		p[EXPLORE] = BigInteger.valueOf( explore );

		Statistics.totalBossScore = 0;
		for (int i : Statistics.bossScores) if (i > 0) Statistics.totalBossScore += i;
		Statistics.totalQuestScore = 0;
		for (int i : Statistics.questScores) if (i > 0) Statistics.totalQuestScore += i;
		p[BOSSES] = BigInteger.valueOf( Statistics.totalBossScore ).multiply( BigInteger.valueOf( 2 ) );
		p[QUESTS] = BigInteger.valueOf( Statistics.totalQuestScore ).multiply( BigInteger.valueOf( 2 ) );

		Statistics.v2Parts = p;

		Statistics.winMultiplier = 1f;
		if (Statistics.gameWon) Statistics.winMultiplier += 1f;
		if (Statistics.ascended) Statistics.winMultiplier += 0.5f;
		Statistics.weeklyMultiplier = Dungeon.weekly ? 2.5f : 1f;
		Statistics.monthlyMultiplier = Dungeon.monthly ? 4f : 1f;
		Statistics.chalMultiplier = (float) Math.pow( 1.25, Challenges.activeChallenges() );
		Statistics.chalMultiplier = Math.round( Statistics.chalMultiplier * 20f ) / 20f;
		Statistics.cycleMultiplier = Math.max( 1, 2 * (float) Math.pow( 10, Dungeon.cycle - 1 ) );
		Statistics.cycleMultiplier = Math.round( Statistics.cycleMultiplier * 20f ) / 20f;

		BigInteger total = BigInteger.ZERO;
		for (BigInteger b : p) total = total.add( b );
		Statistics.progressScore = (int) Math.min( Integer.MAX_VALUE, p[PROGRESS].min( BigInteger.valueOf( Integer.MAX_VALUE ) ).longValue() );
		Statistics.treasureScore = p[TREASURE];
		Statistics.exploreScore = explore;

		total = total.multiply( Big.of( Statistics.winMultiplier * Statistics.chalMultiplier * Statistics.cycleMultiplier
				* Statistics.weeklyMultiplier * Statistics.monthlyMultiplier ) );
		total = total.multiply( Big.of( Modifiers.multiplier() ) );
		Statistics.totalScore = total;
		return total;
	}
}
