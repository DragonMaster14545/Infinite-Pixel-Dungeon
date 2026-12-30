package com.shatteredpixel.shatteredpixeldungeon.cards;

import java.util.ArrayList;

public class Opponents {

	public enum T { ATK, BLK, STR, WEAK, VULN, POISON, HEAL, DRAIN, WOUND, ATKBLK, FRAIL }

	public static class Move {
		public final T type;
		public final int v;
		public final int hits;
		public final int v2;

		public Move( T type, int v, int hits, int v2 ) {
			this.type = type;
			this.v = v;
			this.hits = hits;
			this.v2 = v2;
		}
	}

	public static class Opp {
		public final String id;
		public final int hp;
		public final boolean boss;
		public final int unlockWins;
		public final Move[] moves;
		public final Move[] moves2;

		public Opp( String id, int hp, boolean boss, int unlockWins, Move[] moves, Move[] moves2 ) {
			this.id = id;
			this.hp = hp;
			this.boss = boss;
			this.unlockWins = unlockWins;
			this.moves = moves;
			this.moves2 = moves2;
		}
	}

	public static final float[] HP_MULT = { 0.7f, 1.1f, 1.7f, 2.8f };
	public static final float[] DMG_MULT = { 0.8f, 1f, 1.45f, 2.1f };
	public static final float[] REWARD_MULT = { 0.7f, 1f, 1.8f, 3f };
	public static float depthHp( int depth ) {
		return 1f + Math.min( 1.5f, Math.max( 0, depth - 1 ) * 0.03f );
	}

	public static float depthDmg( int depth ) {
		return 1f + Math.min( 0.8f, Math.max( 0, depth - 1 ) * 0.015f );
	}

	public static final float ELITE_HP = 1.5f;
	public static final float ELITE_DMG = 1.2f;
	public static final float ELITE_REWARD = 1.5f;
	public static final int ELITE_UNLOCK_WINS = 5;

	private static Move atk( int v ) { return new Move( T.ATK, v, 1, 0 ); }
	private static Move atk( int v, int h ) { return new Move( T.ATK, v, h, 0 ); }
	private static Move blk( int v ) { return new Move( T.BLK, v, 1, 0 ); }
	private static Move str( int v ) { return new Move( T.STR, v, 1, 0 ); }
	private static Move weak( int v ) { return new Move( T.WEAK, v, 1, 0 ); }
	private static Move vuln( int v ) { return new Move( T.VULN, v, 1, 0 ); }
	private static Move frail( int v ) { return new Move( T.FRAIL, v, 1, 0 ); }
	private static Move poison( int v ) { return new Move( T.POISON, v, 1, 0 ); }
	private static Move heal( int v ) { return new Move( T.HEAL, v, 1, 0 ); }
	private static Move drain( int v ) { return new Move( T.DRAIN, v, 1, 0 ); }
	private static Move wound( int v ) { return new Move( T.WOUND, v, 1, 0 ); }
	private static Move atkblk( int v, int b ) { return new Move( T.ATKBLK, v, 1, b ); }
	private static Move[] m( Move... a ) { return a; }

	public static final ArrayList<Opp> ALL = new ArrayList<>();

	static {
		ALL.add( new Opp( "rat_pack", 30, false, 0, m( atk( 6 ), atk( 4, 2 ), blk( 6 ) ), null ) );
		ALL.add( new Opp( "gnoll_brute", 44, false, 0, m( atk( 10 ), blk( 8 ), str( 2 ), atk( 12 ) ), null ) );
		ALL.add( new Opp( "crab_duelist", 40, false, 1, m( blk( 12 ), atk( 9 ), weak( 2 ), atk( 9 ), frail( 2 ) ), null ) );
		ALL.add( new Opp( "thief", 36, false, 1, m( atk( 5, 2 ), wound( 1 ), atk( 7 ) ), null ) );
		ALL.add( new Opp( "skeleton_knight", 52, false, 2, m( atk( 11 ), blk( 10 ), atkblk( 8, 6 ), atk( 15 ) ), null ) );
		ALL.add( new Opp( "warlock", 46, false, 2, m( poison( 4 ), atk( 8 ), vuln( 2 ), atk( 12 ) ), null ) );
		ALL.add( new Opp( "bat_swarm", 38, false, 3, m( drain( 6 ), atk( 5, 3 ), drain( 6 ), wound( 1 ) ), null ) );
		ALL.add( new Opp( "golem", 70, false, 4, m( blk( 16 ), atk( 14 ), frail( 2 ), blk( 10 ), atk( 22 ) ), null ) );
		ALL.add( new Opp( "succubus", 58, false, 5, m( weak( 2 ), drain( 8 ), vuln( 2 ), atk( 14 ), frail( 2 ) ), null ) );
		ALL.add( new Opp( "elemental", 60, false, 6, m( atk( 12 ), poison( 6 ), atk( 16 ), str( 2 ) ), null ) );
		ALL.add( new Opp( "goo", 90, true, 4, m( atk( 8 ), blk( 12 ), atk( 12 ), poison( 5 ) ),
				m( atk( 14 ), atkblk( 10, 10 ), atk( 18 ), poison( 8 ) ) ) );
		ALL.add( new Opp( "tengu", 110, true, 7, m( atk( 6, 3 ), weak( 2 ), atk( 14 ), blk( 14 ) ),
				m( atk( 5, 4 ), vuln( 2 ), atk( 20 ), wound( 2 ) ) ) );
		ALL.add( new Opp( "dm300", 150, true, 11, m( blk( 18 ), atk( 16 ), str( 3 ), atk( 24 ) ),
				m( atk( 14, 3 ), atkblk( 20, 15 ), str( 3 ), atk( 32 ) ) ) );
		ALL.add( new Opp( "dwarf_king", 200, true, 15, m( atk( 14 ), wound( 2 ), atkblk( 12, 12 ), str( 2 ), atk( 22 ) ),
				m( atk( 18 ), vuln( 3 ), atk( 10, 3 ), drain( 20 ), str( 3 ) ) ) );
		ALL.add( new Opp( "yog", 260, true, 20, m( poison( 8 ), atk( 12, 2 ), wound( 2 ), atk( 26 ), weak( 3 ) ),
				m( atk( 10, 4 ), poison( 12 ), vuln( 3 ), atk( 34 ), drain( 18 ) ) ) );
	}

	public static int index( Opp o ) {
		return ALL.indexOf( o );
	}
}
