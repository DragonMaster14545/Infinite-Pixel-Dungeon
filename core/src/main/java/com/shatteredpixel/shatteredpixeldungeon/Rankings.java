/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * Experienced Pixel Dungeon
 * Copyright (C) 2019-2024 Trashbox Bobylev
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon;


import java.math.BigInteger;

import com.shatteredpixel.shatteredpixeldungeon.currency.RunReward;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.test_tubes.Tubes;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum Rankings {
	
	INSTANCE;
	
	public static final int TABLE_SIZE	= 11;
	
	public static final String RANKINGS_FILE = "rankings.dat";
	
	public ArrayList<Record> records;
	public int lastRecord;
	public int totalNumber;
	public int wonNumber;

	//The number of runs which are only present locally, not in the cloud
	public int localTotal;
	public int localWon;

	public Record latestDaily;
    public Record latestWeekly;
	public Record latestMonthly;
	public ArrayList<Record> hallRecords = new ArrayList<>();
	public int hallPages = 1;
	public Record latestDailyReplay = null; //not stored, only meant to be temp
    public Record latestWeeklyReplay = null; //not stored, only meant to be temp
	public Record latestMonthlyReplay = null;
	public LinkedHashMap<Long, BigInteger> dailyScoreHistory = new LinkedHashMap<>();
    public LinkedHashMap<Long, BigInteger> weeklyScoreHistory = new LinkedHashMap<>();
	public LinkedHashMap<Long, BigInteger> monthlyScoreHistory = new LinkedHashMap<>();


	public void submit( boolean win, Object cause ) {
		if (Dungeon.practice) return;
		BattlePass.onRunEnd();
		
		load();
		
		Record rec = new Record();

		//we trim version to just the numbers, ignoring alpha/beta, etc.
		Pattern p = Pattern.compile("\\d+\\.\\d+\\.\\d+");
		Matcher m = p.matcher(ShatteredPixelDungeon.version);
		if (m.find()) {
			rec.version = "v" + m.group();
		} else {
			rec.version = "";
		}

		DateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
		rec.date = format.format(new Date(Game.realTime));

		rec.cause = cause instanceof Class ? (Class)cause : cause.getClass();
		rec.win		= win;
		rec.heroClass	= Dungeon.hero.heroClass;
		rec.armorTier	= Dungeon.hero.tier();
		rec.herolevel	= Dungeon.hero.lvl;
		if (Statistics.highestAscent == 0){
			rec.depth = Statistics.deepestFloor;
			rec.ascending = false;
		} else {
			rec.depth = Statistics.highestAscent;
			rec.ascending = true;
		}
		rec.score       = calculateScore();
		rec.customSeed  = Dungeon.customSeedText;
		rec.modifiers = Modifiers.encode();
		rec.daily       = Dungeon.daily;
        rec.weekly       = Dungeon.weekly;
		rec.monthly		= Dungeon.monthly;
		RunReward.onSubmit( win );
		Achievements.onRunEnd( win, rec.score );

		Badges.validateHighScore( rec.score );
		
		INSTANCE.saveGameData(rec);

		rec.gameID = UUID.randomUUID().toString();
		Achievements.onRecord( rec.gameID );

		if (rec.daily){
			if (Dungeon.dailyReplay){
				latestDailyReplay = rec;
				return;
			}

			latestDaily = rec;
			if (Dungeon.seed <= DungeonSeed.TOTAL_SEEDS) {
				dailyScoreHistory.put(Dungeon.seed, rec.score);
			} else {
				dailyScoreHistory.put(Dungeon.seed - DungeonSeed.TOTAL_SEEDS, rec.score);
			}
			save();
			return;
		}

        if (rec.weekly){
            if (Dungeon.weeklyReplay){
                latestWeeklyReplay = rec;
                return;
            }

            latestWeekly = rec;
            if (Dungeon.seed <= DungeonSeed.TOTAL_SEEDS) {
                weeklyScoreHistory.put(Dungeon.seed, rec.score);
            } else {
                weeklyScoreHistory.put(Dungeon.seed - DungeonSeed.TOTAL_SEEDS, rec.score);
            }
            save();
            return;
        }

		if (rec.monthly) {
			if (Dungeon.monthlyReplay) {
				latestMonthlyReplay = rec;
				return;
			}

			latestMonthly = rec;
			if (Dungeon.seed <= DungeonSeed.TOTAL_SEEDS) {
				monthlyScoreHistory.put(Dungeon.seed, rec.score);
			} else {
				monthlyScoreHistory.put(Dungeon.seed - DungeonSeed.TOTAL_SEEDS, rec.score);
			}
			save();
			return;
		}

		records.add( rec );
		
		Collections.sort( records, scoreComparator );
		
		lastRecord = records.indexOf( rec );
		int size = records.size();
		while (size > TABLE_SIZE) {

			if (lastRecord == size - 1) {
				records.remove( size - 2 );
				lastRecord--;
			} else {
				records.remove( size - 1 );
			}

			size = records.size();
		}

		if (rec.customSeed.isEmpty()) {
			totalNumber++;
			if (win) {
				wonNumber++;
			}
		}

		Badges.validateGamesPlayed();
		
		save();
	}

	private BigInteger score(boolean win ) {
		return (Statistics.goldCollected.add(BigInteger.valueOf(Dungeon.hero.lvl * (win ? 26 : Dungeon.depth ) * 100))).multiply(BigInteger.valueOf((win ? 2 : 1)));
	}

	//assumes a ranking is loaded, or game is ending
	public BigInteger calculateScore(){

		if (Statistics.scoreV2){
			return ScoreV2.calculate();
		}

		if (Dungeon.initialVersion > 453){
			Statistics.progressScore = Dungeon.hero.lvl * Statistics.deepestFloor * 25;
			Statistics.progressScore = Math.min(Statistics.progressScore, 600_000);

			if ((Statistics.heldItemValue.compareTo(BigInteger.ZERO) == 0)) {
				for (Item i : Dungeon.hero.belongings) {
					Statistics.heldItemValue = Statistics.heldItemValue.add(i.value());
					if (i instanceof CorpseDust && Statistics.deepestFloor >= 10){
						// in case player kept the corpse dust, for a necromancer run
                        //we also override the score here, ignoring penalties
						Statistics.questScores[1] = 2000;
					}
				}
			}
			Statistics.treasureScore = (Statistics.goldCollected.add(Statistics.heldItemValue)).divide(BigInteger.valueOf(1000));
			Statistics.treasureScore = Statistics.treasureScore.min(BigInteger.valueOf(1_000_000));

			Statistics.exploreScore = 0;
			int scorePerFloor = Statistics.floorsExplored.size * 50;
			for (float percentExplored : Statistics.floorsExplored.valueList()){
				Statistics.exploreScore += Math.round(percentExplored*scorePerFloor);
			}

			Statistics.totalBossScore = 0;
			for (int i : Statistics.bossScores){
				if (i > 0) Statistics.totalBossScore += i;
			}

			Statistics.totalQuestScore = 0;
			for (int i : Statistics.questScores){
				if (i > 0) Statistics.totalQuestScore += i;
			}

			Statistics.winMultiplier = 1f;
			if (Statistics.gameWon)         Statistics.winMultiplier += 1f;
			if (Statistics.ascended)        Statistics.winMultiplier += 0.5f;
            Statistics.weeklyMultiplier = Dungeon.weekly ? 2.5f : 1f;
            Statistics.monthlyMultiplier = Dungeon.monthly ? 4f : 1f;

		//pre v1.3.0 runs have different score calculations
		//only progress and treasure score, and they are each up to 50% bigger
		//win multiplier is a simple 2x if run was a win, challenge multi is the same as 1.3.0
		} else {
			Statistics.progressScore = Dungeon.hero.lvl * Statistics.deepestFloor * 100;
			Statistics.treasureScore = Statistics.goldCollected.min(BigInteger.valueOf(30_000));

			Statistics.exploreScore = Statistics.totalBossScore = Statistics.totalQuestScore = 0;

			Statistics.winMultiplier = Statistics.gameWon ? 2 : 1;

		}

		Statistics.chalMultiplier = (float)Math.pow(1.25, Challenges.activeChallenges());
		Statistics.chalMultiplier = Math.round(Statistics.chalMultiplier*20f)/20f;
		Statistics.cycleMultiplier = Math.max(1, 2 * (float)Math.pow(10, Dungeon.cycle-1));
		Statistics.cycleMultiplier = Math.round(Statistics.cycleMultiplier*20f)/20f;

		Statistics.totalScore = BigInteger.valueOf(Statistics.progressScore).add(Statistics.treasureScore).add(BigInteger.valueOf(Statistics.exploreScore)).add(BigInteger.valueOf(Statistics.totalBossScore)).add(BigInteger.valueOf(Statistics.totalQuestScore));

		Statistics.totalScore = Statistics.totalScore.multiply(Big.of((Statistics.winMultiplier * Statistics.chalMultiplier * Statistics.cycleMultiplier * Statistics.weeklyMultiplier * Statistics.monthlyMultiplier)));
		Statistics.totalScore = Statistics.totalScore.multiply(Big.of(Modifiers.multiplier()));

		return Statistics.totalScore;
	}

	public static final String HERO         = "hero";
	public static final String STATS        = "stats";
	public static final String BADGES       = "badges";
	public static final String HANDLERS     = "handlers";
	public static final String CHALLENGES   = "challenges";
	public static final String GAME_VERSION = "game_version";
	public static final String SEED         = "seed";
	public static final String CUSTOM_SEED	= "custom_seed";
	public static final String DAILY	    = "daily";
    public static final String WEEKLY	    = "weekly";
    public static final String MONTHLY	    = "monthly";
	public static final String DAILY_REPLAY	= "daily_replay";
    public static final String WEEKLY_REPLAY	= "weekly_replay";
	public static final String MONTHLY_REPLAY = "monthly_replay";

	public void saveGameData(Record rec){
		if (Dungeon.hero == null){
			rec.gameData = null;
			return;
		}

		rec.gameData = new Bundle();

		Belongings belongings = Dungeon.hero.belongings;

		//save the hero and belongings
		ArrayList<Item> allItems = (ArrayList<Item>) belongings.backpack.items.clone();
		//remove items that won't show up in the rankings screen
		for (Item item : belongings.backpack.items.toArray( new Item[0])) {
			if (item instanceof Bag){
				for (Item bagItem : ((Bag) item).items.toArray( new Item[0])){
					if (Dungeon.quickslot.contains(bagItem)
							&& !Dungeon.quickslot.contains(item)){
						belongings.backpack.items.add(bagItem);
					}
				}
			}
			if (!(item instanceof Trinket) && !Dungeon.quickslot.contains(item)) {
				belongings.backpack.items.remove(item);
			}
		}

		//remove all buffs (ones tied to equipment will be re-applied)
		for(Buff b : Dungeon.hero.buffs()){
			Dungeon.hero.remove(b);
		}

		rec.gameData.put( HERO, Dungeon.hero );

		//save stats
		Bundle stats = new Bundle();
		Statistics.storeInBundle(stats);
		rec.gameData.put( STATS, stats);

		//save badges
		Bundle badges = new Bundle();
		Badges.saveLocal(badges);
		rec.gameData.put( BADGES, badges);

		//save handler information
		Bundle handler = new Bundle();
		Scroll.saveSelectively(handler, belongings.backpack.items);
		Potion.saveSelectively(handler, belongings.backpack.items);
		//include potentially worn rings
		if (belongings.miscs != null)        belongings.backpack.items.addAll(belongings.miscs);
		if (belongings.rings != null)        belongings.backpack.items.addAll(belongings.rings);
		Ring.saveSelectively(handler, belongings.backpack.items);
        Tubes.saveSelectively(handler, belongings.backpack.items);
		rec.gameData.put( HANDLERS, handler);

		//restore items now that we're done saving
		belongings.backpack.items = allItems;
		
		//save challenges
		rec.gameData.put( CHALLENGES, Dungeon.challenges );

		rec.gameData.put( GAME_VERSION, Dungeon.initialVersion );

		rec.gameData.put( SEED, Dungeon.seed );
		rec.gameData.put( CUSTOM_SEED, Dungeon.customSeedText );
		rec.gameData.put( DAILY, Dungeon.daily );
		rec.gameData.put( DAILY_REPLAY, Dungeon.dailyReplay );
        rec.gameData.put( WEEKLY, Dungeon.weekly );
        rec.gameData.put( MONTHLY, Dungeon.monthly );
        rec.gameData.put( WEEKLY_REPLAY, Dungeon.weeklyReplay );
		rec.gameData.put( MONTHLY_REPLAY, Dungeon.monthlyReplay );
	}

	public void loadGameData(Record rec){
		Bundle data = rec.gameData;

		Actor.clear();
		Dungeon.hero = null;
		Dungeon.level = null;
		Generator.fullReset();
		Notes.reset();
		Dungeon.quickslot.reset();
		QuickSlotButton.reset();
		Toolbar.swappedQuickslots = false;

		if (data == null) return;

		boolean[] savedChallenges = data.getBooleanArray(CHALLENGES);
		boolean[] paddedChallenges = new boolean[Challenges.values().length];
		System.arraycopy(savedChallenges, 0, paddedChallenges, 0, Math.min(savedChallenges.length, paddedChallenges.length));
		Dungeon.challenges = paddedChallenges;
		Dungeon.practice = false;
		Dungeon.daily = data.contains(DAILY) && data.getBoolean(DAILY);
		Dungeon.weekly = data.contains(WEEKLY) && data.getBoolean(WEEKLY);
		Dungeon.monthly = data.contains(MONTHLY) && data.getBoolean(MONTHLY);
		Dungeon.customSeedText = data.contains(CUSTOM_SEED) ? data.getString(CUSTOM_SEED) : "";

		Bundle handler = data.getBundle(HANDLERS);
		Scroll.restore(handler);
		Potion.restore(handler);
		Ring.restore(handler);
		Tubes.restore(handler);

		Badges.loadLocal(data.getBundle(BADGES));

		Dungeon.hero = (Hero)data.get(HERO);
		Dungeon.hero.belongings.identify();

		Statistics.restoreFromBundle(data.getBundle(STATS));
		
		Dungeon.challenges = data.getBooleanArray(CHALLENGES);
        if (Dungeon.challenges.length < Challenges.values().length) {
            //if the array is too short, fill it with false
            boolean[] newChallenges = new boolean[Challenges.values().length];
            System.arraycopy(Dungeon.challenges, 0, newChallenges, 0, Dungeon.challenges.length);
            Dungeon.challenges = newChallenges;
        }

		Dungeon.initialVersion = data.getInt(GAME_VERSION);

		if (Dungeon.initialVersion <= 453){
			Statistics.gameWon = rec.win;
		}

        if (rec.gameData.contains(SEED)){
            Dungeon.seed = Big.toLong(Big.getBig(rec.gameData, SEED));
            Dungeon.customSeedText = rec.gameData.getString(CUSTOM_SEED);
            Dungeon.daily = rec.gameData.getBoolean(DAILY);
            Dungeon.dailyReplay = rec.gameData.getBoolean(DAILY_REPLAY);
            Dungeon.weekly = rec.gameData.getBoolean(WEEKLY);
            Dungeon.monthly = rec.gameData.getBoolean(MONTHLY);
            Dungeon.weeklyReplay = rec.gameData.getBoolean(WEEKLY_REPLAY);
			Dungeon.monthlyReplay = rec.gameData.getBoolean(MONTHLY_REPLAY);
        } else {
            Dungeon.seed = -1;
            Dungeon.customSeedText = "";
            Dungeon.daily = Dungeon.dailyReplay = false;
            Dungeon.weekly = Dungeon.weeklyReplay = false;
            Dungeon.monthly = Dungeon.monthlyReplay = false;
        }

		rec.score = calculateScore();
	}
	
	private static final String HALL_RECORDS	= "hall_records";
	private static final String HALL_PAGES	= "hall_pages";
	private static final String RECORDS	= "records";
	private static final String LATEST	= "latest";
	private static final String TOTAL	= "total";
	private static final String WON     = "won";

	public static final String LATEST_DAILY	        = "latest_daily";
    public static final String LATEST_WEEKLY	        = "latest_weekly";
	public static final String LATEST_MONTHLY 		= "latest_monthly";
	public static final String DAILY_HISTORY_DATES  = "daily_history_dates";
	public static final String DAILY_HISTORY_SCORES = "daily_history_scores";
    public static final String WEEKLY_HISTORY_DATES  = "weekly_history_dates";
    public static final String WEEKLY_HISTORY_SCORES = "weekly_history_scores";
	public static final String MONTHLY_HISTORY_DATES  = "monthly_history_dates";
	public static final String MONTHLY_HISTORY_SCORES = "monthly_history_scores";

	public void save() {
		Bundle bundle = new Bundle();
		bundle.put( RECORDS, records );
		bundle.put( HALL_RECORDS, hallRecords );
		bundle.put( HALL_PAGES, hallPages );
		bundle.put( LATEST, lastRecord );
		bundle.put( TOTAL, totalNumber );
		bundle.put( WON, wonNumber );

		bundle.put(LATEST_DAILY, latestDaily);
        bundle.put(LATEST_WEEKLY, latestWeekly);
		bundle.put(LATEST_MONTHLY, latestMonthly);

		long[] dates = new long[dailyScoreHistory.size()];
		BigInteger[] scores = Big.newArray(dailyScoreHistory.size());
        long[] weekly_dates = new long[weeklyScoreHistory.size()];
        BigInteger[] weekly_scores = Big.newArray(weeklyScoreHistory.size());
		long[] monthly_dates = new long[monthlyScoreHistory.size()];
		BigInteger[] monthly_scores = Big.newArray(monthlyScoreHistory.size());
		int i = 0;
        int j = 0;
		int k = 0;
		for (Long l : dailyScoreHistory.keySet()){
			dates[i] = l;
			scores[i] = dailyScoreHistory.get(l);
			i++;
		}
        for (Long l : weeklyScoreHistory.keySet()){
            weekly_dates[j] = l;
            weekly_scores[j] = weeklyScoreHistory.get(l);
            j++;
        }
		for (Long l : monthlyScoreHistory.keySet()){
			monthly_dates[k] = l;
			monthly_scores[k] = monthlyScoreHistory.get(l);
			k++;
		}
		bundle.put(DAILY_HISTORY_DATES, dates);
		Big.putArray(bundle, DAILY_HISTORY_SCORES, scores);
        bundle.put(WEEKLY_HISTORY_DATES, weekly_dates);
        Big.putArray(bundle, WEEKLY_HISTORY_SCORES, weekly_scores);
		bundle.put(MONTHLY_HISTORY_DATES, monthly_dates);
		Big.putArray(bundle, MONTHLY_HISTORY_SCORES, monthly_scores);

		try {
			FileUtils.bundleToFile( RANKINGS_FILE, bundle);
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}

	}
	
	public void load() {
		
		if (records != null) {
			return;
		}
		
		records = new ArrayList<>();
		
		try {
			Bundle bundle = FileUtils.bundleFromFile( RANKINGS_FILE );
			
			for (Bundlable record : bundle.getCollection( RECORDS )) {
				records.add( (Record)record );
			}
			hallRecords.clear();
			if (bundle.contains( HALL_RECORDS )) {
				for (Bundlable record : bundle.getCollection( HALL_RECORDS )) {
					hallRecords.add( (Record)record );
				}
			}
			hallPages = Math.max( 1, bundle.getInt( HALL_PAGES ) );
			for (Record r : hallRecords) hallPages = Math.max( hallPages, r.hallPage + 1 );
			lastRecord = bundle.getInt( LATEST );
			
			totalNumber = bundle.getInt( TOTAL );
			if (totalNumber == 0) {
				totalNumber = records.size();
			}

			wonNumber = bundle.getInt( WON );
			if (wonNumber == 0) {
				for (Record rec : records) {
					if (rec.win) {
						wonNumber++;
					}
				}
			}

			if (bundle.contains(LATEST_DAILY)){
				latestDaily = (Record) bundle.get(LATEST_DAILY);

				dailyScoreHistory.clear();
				BigInteger[] scores = Big.getBigArray(bundle, DAILY_HISTORY_SCORES);
				int i = 0;
				long latestDate = 0;
				for (long date : bundle.getLongArray(DAILY_HISTORY_DATES)){
					dailyScoreHistory.put(date, scores[i]);
					if (date > latestDate) latestDate = date;
					i++;
				}
				if (latestDate > SPDSettings.lastDaily()){
					SPDSettings.lastDaily(BigInteger.valueOf(latestDate));
				}
			}

            if (bundle.contains(LATEST_WEEKLY)){
                latestWeekly = (Record) bundle.get(LATEST_WEEKLY);

                weeklyScoreHistory.clear();
                BigInteger[] scores = Big.getBigArray(bundle, WEEKLY_HISTORY_SCORES);
                int j = 0;
                long latestDate = 0;
                for (long date : bundle.getLongArray(WEEKLY_HISTORY_DATES)){
                    weeklyScoreHistory.put(date, scores[j]);
                    if (date > latestDate) latestDate = date;
                    j++;
                }
                if (latestDate > SPDSettings.lastWeekly()){
                    SPDSettings.lastWeekly(BigInteger.valueOf(latestDate));
                }
            }

			if (bundle.contains(LATEST_MONTHLY)){
				latestMonthly = (Record) bundle.get(LATEST_MONTHLY);

				monthlyScoreHistory.clear();
				BigInteger[] scores = Big.getBigArray(bundle, MONTHLY_HISTORY_SCORES);
				int j = 0;
				long latestDate = 0;
				for (long date : bundle.getLongArray(MONTHLY_HISTORY_DATES)){
					monthlyScoreHistory.put(date, scores[j]);
					if (date > latestDate) latestDate = date;
					j++;
				}
				if (latestDate > SPDSettings.lastMonthly()){
					SPDSettings.lastMonthly(BigInteger.valueOf(latestDate));
				}
			}

		} catch (IOException e) {
		}
	}
	
	public static class Record implements Bundlable {

		private static final String CAUSE   = "cause";
		private static final String WIN		= "win";
		private static final String SCORE	= "score";
		private static final String CLASS	= "class";
		private static final String TIER	= "tier";
		private static final String LEVEL	= "level";
		private static final String DEPTH	= "depth";
		private static final String ASCEND	= "ascending";
		private static final String DATA	= "gameData";
		private static final String ID      = "gameID";
		private static final String SEED    = "custom_seed";
		private static final String DAILY   = "daily";
        private static final String WEEKLY   = "weekly";
		private static final String MONTHLY = "monthly";
		private static final String NOTE = "note";
		private static final String HALL_PAGE = "hall_page";

		private static final String DATE    = "date";
		private static final String VERSION = "version";
		private static final String MODIFIERS = "modifiers";

		public Class cause;
		public boolean win;

		public HeroClass heroClass;
		public int armorTier;
		public int herolevel;
		public int depth;
		public boolean ascending;

		public Bundle gameData;
		public String gameID;

		//Note this is for summary purposes, visible score should be re-calculated from game data
		public BigInteger score = BigInteger.ZERO;

		public String customSeed;
		public boolean daily;
        public boolean weekly;
		public boolean monthly;
		public String note = "";
		public int hallPage = 0;

		public String date;
		public String version;

		public String modifiers = "";

		public String desc(){
			if (win){
				if (ascending){
					return Messages.get(this, "ascended");
				} else {
					return Messages.get(this, "won");
				}
			} else if (cause == null) {
				return Messages.get(this, "something");
			} else {
				String result = Messages.get(cause, "rankings_desc", (Messages.get(cause, "name")));
				if (result.contains(Messages.NO_TEXT_FOUND)){
					return Messages.get(this, "something");
				} else {
					return result;
				}
			}
		}
		
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			
			if (bundle.contains( CAUSE )) {
				cause = bundle.getClass( CAUSE );
			} else {
				cause = null;
			}
			
			win		    = bundle.getBoolean( WIN );
			score	    = Big.getBig(bundle, SCORE);
			customSeed  = bundle.getString( SEED );
			daily       = bundle.getBoolean( DAILY );
            weekly       = bundle.getBoolean( WEEKLY );
			monthly		= bundle.getBoolean( MONTHLY );
			note         = bundle.contains( NOTE ) ? bundle.getString( NOTE ) : "";
			hallPage     = bundle.getInt( HALL_PAGE );
			modifiers = bundle.contains( MODIFIERS ) ? bundle.getString( MODIFIERS ) : "";

			heroClass	= bundle.getEnum( CLASS, HeroClass.class );
			armorTier	= bundle.getInt( TIER );
			herolevel   = bundle.getInt( LEVEL );
			depth       = bundle.getInt( DEPTH );
			ascending   = bundle.getBoolean( ASCEND );

			if (bundle.contains( DATE )){
				date = bundle.getString( DATE );
				version = bundle.getString( VERSION );
			} else {
				date = version = null;
			}

			if (bundle.contains(DATA))  gameData = bundle.getBundle(DATA);
			if (bundle.contains(ID))   gameID = bundle.getString(ID);
			
			if (gameID == null) gameID = UUID.randomUUID().toString();

		}
		
		@Override
		public void storeInBundle( Bundle bundle ) {
			
			if (cause != null) bundle.put( CAUSE, cause );

			bundle.put( WIN, win );
			Big.put(bundle, SCORE, score);
			bundle.put( SEED, customSeed );
			bundle.put( DAILY, daily );
            bundle.put( WEEKLY, weekly );
			bundle.put( MONTHLY, monthly );
			bundle.put( NOTE, note == null ? "" : note );
			bundle.put( HALL_PAGE, hallPage );
			bundle.put( MODIFIERS, modifiers == null ? "" : modifiers );

			bundle.put( CLASS, heroClass );
			bundle.put( TIER, armorTier );
			bundle.put( LEVEL, herolevel );
			bundle.put( DEPTH, depth );
			bundle.put( ASCEND, ascending );

			bundle.put( DATE, date );
			bundle.put( VERSION, version );

			if (gameData != null) bundle.put( DATA, gameData );
			bundle.put( ID, gameID );
		}
	}

	public static final Comparator<Record> bestFirst = new Comparator<Record>() {
		@Override
		public int compare( Record lhs, Record rhs ) {
			return rhs.score.compareTo( lhs.score );
		}
	};

	private static boolean same( Record a, Record b ) {
		return a == b || (a.gameID != null && a.gameID.equals( b.gameID ));
	}

	private static boolean removeRecord( ArrayList<Record> list, Record rec ) {
		for (int i = 0; i < list.size(); i++) {
			if (same( list.get( i ), rec )) {
				list.remove( i );
				return true;
			}
		}
		return false;
	}

	private static boolean containsRecord( ArrayList<Record> list, Record rec ) {
		for (Record r : list) {
			if (same( r, rec )) return true;
		}
		return false;
	}

	//0 = not movable, 1 = in the rankings, 2 = in the hall of heroes
	public int locate( Record rec ) {
		load();
		if (containsRecord( hallRecords, rec )) return 2;
		if (containsRecord( records, rec )) return 1;
		return 0;
	}

	public boolean moveToHall( Record rec ) {
		load();
		boolean removed = removeRecord( records, rec );
		if (removed) {
			lastRecord = -1;
		}
		if (!removed) return false;
		rec.hallPage = 0;
		hallRecords.add( rec );
		Collections.sort( hallRecords, bestFirst );
		save();
		return true;
	}

	public void setHallPage( Record rec, int page ) {
		load();
		rec.hallPage = Math.max( 0, page );
		int used = 1;
		for (Record r : hallRecords) used = Math.max( used, r.hallPage + 1 );
		hallPages = used;
		save();
	}

	public boolean returnFromHall( Record rec ) {
		load();
		if (!removeRecord( hallRecords, rec )) return false;
		records.add( rec );
		Collections.sort( records, scoreComparator );
		while (records.size() > TABLE_SIZE) {
			records.remove( records.size() - 1 );
		}
		lastRecord = -1;
		save();
		return true;
	}

	public static final Comparator<Record> scoreComparator = new Comparator<Record>() {
		@Override
		public int compare( Record lhs, Record rhs ) {
			//this covers custom seeded runs and dailies
			if (rhs.customSeed.isEmpty() && !lhs.customSeed.isEmpty()){
				return +1;
			} else if (lhs.customSeed.isEmpty() && !rhs.customSeed.isEmpty()){
				return -1;
			}

			int result = (int)Math.signum( rhs.score.subtract(lhs.score).floatValue() );
			if (result == 0) {
				return (int)Math.signum( rhs.gameID.hashCode() - lhs.gameID.hashCode());
			} else {
				return result;
			}
		}
	};
}
