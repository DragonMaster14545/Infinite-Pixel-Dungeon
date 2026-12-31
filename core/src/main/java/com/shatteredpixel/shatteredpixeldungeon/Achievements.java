package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.AchievementMath;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.AchievementsTab;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;

public class Achievements {

	public static final boolean EXCLUDE_DEBUG_BUILDS = true;

	public static final int COMBAT = 0;
	public static final int EXPLORE = 1;
	public static final int ECONOMY = 2;
	public static final int RUNS = 3;
	public static final int GROUPS = 4;

	public static final int EVENT = 0;
	public static final int STAT = 1;
	public static final int RECORD = 2;

	private static final String FILE = "achievements.dat";
	private static final int SAVE_GAP_MS = 5000;
	private static final int RECORD_TITLE_LIMIT = 300;

	public static class Def {
		public final String id;
		public final int group;
		public final int source;
		public final int curve;
		public final BigInteger base;

		Def( String id, int group, int source, int curve, long base ) {
			this.id = id;
			this.group = group;
			this.source = source;
			this.curve = curve;
			this.base = BigInteger.valueOf( base );
		}

		public boolean record() {
			return source == RECORD;
		}

		public int maxLevel() {
			return record() ? AchievementMath.RECORD_CAP : Integer.MAX_VALUE;
		}

		public BigInteger target( int level ) {
			return AchievementMath.target( curve, base, level );
		}
	}

	private static class State {
		BigInteger banked = BigInteger.ZERO;
		int level = 0;
		BigInteger next = null;
	}

	public static final Def[] DEFS = {
			new Def( "slayer", COMBAT, EVENT, AchievementMath.PATTERN, 10 ),
			new Def( "boss", COMBAT, EVENT, AchievementMath.PATTERN, 1 ),
			new Def( "sneak", COMBAT, STAT, AchievementMath.PATTERN, 5 ),
			new Def( "sharp", COMBAT, STAT, AchievementMath.PATTERN, 10 ),
			new Def( "bomber", COMBAT, EVENT, AchievementMath.PATTERN, 5 ),
			new Def( "heavy", COMBAT, RECORD, AchievementMath.PATTERN, 50 ),
			new Def( "critical", COMBAT, EVENT, AchievementMath.PATTERN, 10 ),
			new Def( "reactor", COMBAT, EVENT, AchievementMath.PATTERN, 5 ),
			new Def( "disarmer", COMBAT, EVENT, AchievementMath.PATTERN, 3 ),

			new Def( "waver", COMBAT, RECORD, AchievementMath.LINEAR, 10 ),
			new Def( "diver", EXPLORE, RECORD, AchievementMath.LINEAR, 3 ),
			new Def( "cycler", EXPLORE, RECORD, AchievementMath.LINEAR, 1 ),
			new Def( "floors", EXPLORE, EVENT, AchievementMath.PATTERN, 10 ),
			new Def( "gourmand", EXPLORE, EVENT, AchievementMath.PATTERN, 10 ),
			new Def( "potion", EXPLORE, EVENT, AchievementMath.PATTERN, 20 ),
			new Def( "scroll", EXPLORE, EVENT, AchievementMath.PATTERN, 20 ),
			new Def( "wand", EXPLORE, EVENT, AchievementMath.PATTERN, 20 ),
			new Def( "spell", EXPLORE, EVENT, AchievementMath.PATTERN, 10 ),
			new Def( "sage", EXPLORE, EVENT, AchievementMath.PATTERN, 10 ),

			new Def( "gold", ECONOMY, EVENT, AchievementMath.ECON, 1000 ),
			new Def( "chests", ECONOMY, EVENT, AchievementMath.ECON, 5 ),
			new Def( "alchemist", ECONOMY, STAT, AchievementMath.ECON, 10 ),
			new Def( "smith", ECONOMY, STAT, AchievementMath.ECON, 10 ),
			new Def( "goldrush", ECONOMY, RECORD, AchievementMath.ECON, 5000 ),

			new Def( "delver", RUNS, EVENT, AchievementMath.PATTERN, 3 ),
			new Def( "victor", RUNS, EVENT, AchievementMath.PATTERN, 1 ),
			new Def( "phoenix", RUNS, STAT, AchievementMath.PATTERN, 1 ),
			new Def( "score", RUNS, RECORD, AchievementMath.PATTERN, 1000 ),
	};

	private static final HashMap<String, State> states = new HashMap<>();
	private static boolean loaded = false;
	private static boolean dirty = false;
	private static long lastSave = 0L;
	private static Object bankedHero = null;
	private static String equippedId = null;
	private static int equippedLevel = 0;
	private static final ArrayList<String> recordIds = new ArrayList<>();
	private static final ArrayList<String> recordTitles = new ArrayList<>();

	public static int revision = 0;

	public static Def find( String id ) {
		for (Def d : DEFS) if ( d.id.equals( id ) ) return d;
		return null;
	}

	private static State state( Def d ) {
		ensure();
		State s = states.get( d.id );
		if ( s == null ) {
			s = new State();
			states.put( d.id, s );
		}
		return s;
	}

	private static void ensure() {
		if ( loaded ) return;
		loaded = true;
		states.clear();
		recordIds.clear();
		recordTitles.clear();
		try {
			if ( FileUtils.fileExists( FILE ) ) {
				Bundle b = FileUtils.bundleFromFile( FILE );
				for (Def d : DEFS) {
					State s = new State();
					if ( b.contains( "t_" + d.id ) ) {
						try {
							s.banked = new BigInteger( b.getString( "t_" + d.id ) );
						} catch (NumberFormatException e) {
							s.banked = BigInteger.ZERO;
						}
					}
					s.level = Math.max( 0, b.getInt( "l_" + d.id ) );
					states.put( d.id, s );
				}
				if ( b.contains( "title_id" ) ) {
					String id = b.getString( "title_id" );
					equippedId = id == null || id.isEmpty() ? null : id;
					equippedLevel = b.getInt( "title_lvl" );
				}
				String[] ids = b.getStringArray( "rec_ids" );
				String[] titles = b.getStringArray( "rec_titles" );
				if ( ids != null && titles != null ) {
					for (int i = 0; i < Math.min( ids.length, titles.length ); i++) {
						recordIds.add( ids[i] );
						recordTitles.add( titles[i] );
					}
				}
			}
		} catch (Exception e) {
			states.clear();
		}
		for (Def d : DEFS) {
			State s = state( d );
			while ( s.level < d.maxLevel() && s.banked.compareTo( d.target( s.level + 1 ) ) >= 0 ) s.level++;
		}
	}

	private static void save() {
		ensure();
		Bundle b = new Bundle();
		for (Def d : DEFS) {
			State s = state( d );
			b.put( "t_" + d.id, s.banked.toString() );
			b.put( "l_" + d.id, s.level );
		}
		b.put( "title_id", equippedId == null ? "" : equippedId );
		b.put( "title_lvl", equippedLevel );
		b.put( "rec_ids", recordIds.toArray( new String[0] ) );
		b.put( "rec_titles", recordTitles.toArray( new String[0] ) );
		try {
			FileUtils.bundleToFile( FILE, b );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
		dirty = false;
		lastSave = System.currentTimeMillis();
	}

	private static void touch() {
		revision++;
		dirty = true;
		if ( System.currentTimeMillis() - lastSave > SAVE_GAP_MS ) save();
	}

	public static void flush() {
		if ( dirty ) save();
	}

	public static boolean counts() {
		if ( Dungeon.hero == null ) return false;
		if ( Dungeon.practice ) return false;
		if ( EXCLUDE_DEBUG_BUILDS && DeviceCompat.isDebug() ) return false;
		if ( Dungeon.customSeedText != null && !Dungeon.customSeedText.isEmpty() ) return false;
		if ( Dungeon.daily || Dungeon.weekly || Dungeon.monthly ) return false;
		return true;
	}

	private static BigInteger live( Def d ) {
		if ( d.source != STAT ) return BigInteger.ZERO;
		if ( Dungeon.hero == null || Dungeon.hero == bankedHero || !counts() ) return BigInteger.ZERO;
		switch ( d.id ) {
			case "sneak": return BigInteger.valueOf( Math.max( 0, Statistics.sneakAttacks ) );
			case "sharp": return BigInteger.valueOf( Math.max( 0, Statistics.thrownAttacks ) );
			case "alchemist": return BigInteger.valueOf( Math.max( 0, Statistics.itemsCrafted ) );
			case "smith": return Statistics.upgradesUsed == null ? BigInteger.ZERO : Statistics.upgradesUsed.max( BigInteger.ZERO );
			case "phoenix": return BigInteger.valueOf( Math.max( 0, Statistics.ankhsUsed ) );
			default: return BigInteger.ZERO;
		}
	}

	public static BigInteger total( Def d ) {
		return state( d ).banked.add( live( d ) );
	}

	public static int level( Def d ) {
		return state( d ).level;
	}

	public static boolean maxed( Def d ) {
		return state( d ).level >= d.maxLevel();
	}

	public static BigInteger nextTarget( Def d ) {
		State s = state( d );
		if ( s.next == null ) s.next = d.target( s.level + 1 );
		return s.next;
	}

	public static double progress( Def d ) {
		State s = state( d );
		if ( maxed( d ) ) return 1d;
		BigInteger prev = s.level <= 0 ? BigInteger.ZERO : d.target( s.level );
		BigInteger next = nextTarget( d );
		BigInteger span = next.subtract( prev );
		if ( span.signum() <= 0 ) return 0d;
		double r = Big.ratioD( total( d ).subtract( prev ), span );
		return Math.max( 0d, Math.min( 1d, r ) );
	}

	public static String name( Def d ) {
		return Messages.get( AchievementsTab.class, "name_" + d.id );
	}

	public static String titleOf( Def d, int level ) {
		return name( d ) + " " + AchievementMath.roman( level );
	}

	private static void advance( Def d, boolean notify ) {
		State s = state( d );
		BigInteger t = total( d );
		int before = s.level;
		while ( s.level < d.maxLevel() && t.compareTo( nextTarget( d ) ) >= 0 ) {
			s.level++;
			s.next = null;
		}
		if ( s.level == before ) return;
		long oldRank = rank( -( s.level - before ) );
		touch();
		if ( notify ) {
			GLog.h( Messages.get( AchievementsTab.class, "levelup", titleOf( d, s.level ) ) );
			Sample.INSTANCE.play( Assets.Sounds.LEVELUP );
			long newRank = rank( 0 );
			if ( newRank > oldRank ) GLog.h( Messages.get( AchievementsTab.class, "rankup", newRank, rankName() ) );
		}
		save();
	}

	public static void add( String id, long amount ) {
		add( id, BigInteger.valueOf( amount ) );
	}

	public static void add( String id, BigInteger amount ) {
		Def d = find( id );
		if ( d == null || d.source == RECORD || amount == null || amount.signum() <= 0 ) return;
		State s = state( d );
		s.banked = s.banked.add( amount );
		touch();
		advance( d, true );
	}

	public static void record( String id, BigInteger value ) {
		Def d = find( id );
		if ( d == null || d.source != RECORD || value == null ) return;
		State s = state( d );
		if ( value.compareTo( s.banked ) <= 0 ) return;
		s.banked = value;
		touch();
		advance( d, true );
	}

	public static void sync() {
		for (Def d : DEFS) {
			if ( d.source == STAT ) advance( d, true );
		}
	}

	public static long totalLevels() {
		ensure();
		long sum = 0;
		for (Def d : DEFS) sum += state( d ).level;
		return sum;
	}

	private static long rank( int levelDelta ) {
		return AchievementMath.rankFor( Math.max( 0, totalLevels() + levelDelta ) );
	}

	public static long rank() {
		return AchievementMath.rankFor( totalLevels() );
	}

	public static String rankName() {
		long r = rank();
		String n = Messages.get( AchievementsTab.class, "rank_" + AchievementMath.rankNameIndex( r ) );
		long tier = AchievementMath.rankNameTier( r );
		if ( r >= ( AchievementMath.NAMED_RANKS - 1L ) * AchievementMath.RANKS_PER_NAME && tier > 1 ) {
			n = n + " " + AchievementMath.roman( tier );
		}
		return n;
	}

	public static long levelsToNextRank() {
		return AchievementMath.rankNeed( rank() + 1 ) - totalLevels();
	}

	public static String equippedTitle() {
		ensure();
		if ( equippedId == null ) return null;
		Def d = find( equippedId );
		if ( d == null || state( d ).level < equippedLevel || equippedLevel <= 0 ) return null;
		return titleOf( d, equippedLevel );
	}

	public static String equippedId() {
		return equippedId;
	}

	public static int equippedLevel() {
		return equippedLevel;
	}

	public static ArrayList<Integer> titleLevels( Def d ) {
		ArrayList<Integer> list = new ArrayList<>();
		long lvl = state( d ).level;
		if ( lvl <= 25 ) {
			for (int l = 1; l <= lvl; l++) list.add( l );
			return list;
		}
		list.add( 1 );
		list.add( 5 );
		long[] seeds = { 10, 25, 50 };
		for (long mult = 1; mult <= 100000000L; mult *= 10) {
			for (long seed : seeds) {
				long v = seed * mult;
				if ( v <= lvl ) list.add( (int) v );
			}
		}
		if ( list.isEmpty() || list.get( list.size() - 1 ) != (int) lvl ) list.add( (int) lvl );
		return list;
	}

	public static void equip( String id, int level ) {
		ensure();
		equippedId = id;
		equippedLevel = level;
		touch();
		save();
	}

	public static void unequip() {
		equip( null, 0 );
	}

	public static void onRecord( String gameID ) {
		String t = equippedTitle();
		if ( t == null || gameID == null ) return;
		recordIds.add( gameID );
		recordTitles.add( t );
		while ( recordIds.size() > RECORD_TITLE_LIMIT ) {
			recordIds.remove( 0 );
			recordTitles.remove( 0 );
		}
		touch();
		save();
	}

	public static String recordTitle( String gameID ) {
		ensure();
		if ( gameID == null ) return null;
		int i = recordIds.lastIndexOf( gameID );
		return i < 0 ? null : recordTitles.get( i );
	}

	private static boolean isSummoned( Mob mob ) {
		if ( mob instanceof Necromancer.NecroSkeleton ) return true;
		for (Buff b : mob.buffs() ) {
			if ( b.getClass().getSimpleName().equals( "CycleMark" ) ) {
				try {
					Bundle bd = new Bundle();
					b.storeInBundle( bd );
					return bd.contains( "minion" ) && bd.getBoolean( "minion" );
				} catch (Exception e) {
					return false;
				}
			}
		}
		return false;
	}

	public static void onMobDied( Mob mob, Object cause ) {
		if ( mob == null || !counts() ) return;
		if ( mob.alignment != Char.Alignment.ENEMY ) return;
		if ( cause instanceof Char && cause != Dungeon.hero && ( (Char) cause ).alignment == Char.Alignment.ALLY ) return;
		if ( isSummoned( mob ) ) return;
		add( "slayer", 1 );
		if ( mob.properties().contains( Char.Property.BOSS ) ) add( "boss", 1 );
	}

	public static void onHit( Char attacker, Char enemy, BigInteger dealt ) {
		if ( attacker != Dungeon.hero || !counts() ) return;
		if ( dealt != null ) record( "heavy", dealt );
		sync();
	}

	public static void onSeasonal( SeasonalTasks.Type type, BigInteger amount ) {
		if ( !counts() ) return;
		switch ( type ) {
			case COLLECT_GOLD:
				add( "gold", amount );
				record( "goldrush", Statistics.goldCollected );
				break;
			case OPEN_CHESTS: add( "chests", 1 ); break;
			case DRINK_POTIONS: add( "potion", 1 ); break;
			case READ_SCROLLS: add( "scroll", 1 ); break;
			case USE_WANDS: add( "wand", 1 ); break;
			case CAST_SPELLS: add( "spell", 1 ); break;
			case IDENTIFY_ITEMS: add( "sage", 1 ); break;
			case EAT_FOOD: add( "gourmand", 1 ); break;
			case THROW_BOMBS: add( "bomber", 1 ); break;
			default: break;
		}
		sync();
	}

	public static void onWave( int wave ) {
		if ( wave <= 0 || !counts() ) return;
		record( "waver", BigInteger.valueOf( wave ) );
		sync();
		flush();
	}

	public static void onDepth( int depth ) {
		if ( !counts() ) return;
		add( "floors", 1 );
		record( "diver", BigInteger.valueOf( depth ) );
		record( "cycler", BigInteger.valueOf( Dungeon.cycle ) );
		sync();
		flush();
	}

	public static void onRunEnd( boolean win, BigInteger score ) {
		if ( Dungeon.hero == null || Dungeon.hero == bankedHero || !counts() ) return;
		for (Def d : DEFS) {
			if ( d.source != STAT ) continue;
			BigInteger v = live( d );
			if ( v.signum() > 0 ) state( d ).banked = state( d ).banked.add( v );
		}
		bankedHero = Dungeon.hero;
		touch();
		add( "delver", 1 );
		if ( win ) add( "victor", 1 );
		if ( score != null ) record( "score", score );
		record( "goldrush", Statistics.goldCollected );
		record( "diver", BigInteger.valueOf( Math.max( 0, Statistics.deepestFloor ) ) );
		record( "cycler", BigInteger.valueOf( Dungeon.cycle ) );
		sync();
		save();
	}

	public static void onCrit() {
		if ( counts() ) add( "critical", 1 );
	}

	public static void onReaction() {
		if ( counts() ) add( "reactor", 1 );
	}

	public static void onDisarm() {
		if ( counts() ) add( "disarmer", 1 );
	}

	public static int signature() {
		ensure();
		int h = 17;
		for (Def d : DEFS) {
			State s = state( d );
			h = h * 31 + s.level;
			h = h * 31 + total( d ).hashCode();
		}
		h = h * 31 + ( equippedId == null ? 0 : equippedId.hashCode() );
		h = h * 31 + equippedLevel;
		return h;
	}
}
