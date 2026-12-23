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



import com.shatteredpixel.shatteredpixeldungeon.currency.BattlePassCurrencies;
import com.shatteredpixel.shatteredpixeldungeon.items.CurrencyItem;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.GalacticInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Raritize;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.BiggerGambleBag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.BattlePassScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class BattlePass {

    public static final int XP_PER_DEPTH = 15;

    //XP granted per enemy slain
    public static final int XP_PER_KILL = 2;

    //1 XP per this many gold collected (rounded down)
    public static final int GOLD_PER_XP = 1000;

    public static final int[] TIER_XP = buildTierCosts();
    private static int[] buildTierCosts(){
        int[] costs = new int[100];
        for (int i = 0; i < costs.length; i++){
            costs[i] = 100 + i*70;
        }
        return costs;
    }

    public static final int REPEATABLE_TIER    = TIER_XP.length + 1; //101
    public static final int REPEATABLE_TIER_XP = 100 + TIER_XP.length*70;
    public static final int REPEATABLE_STEP_XP = 70;

    public static int repeatableCost( int index ){
        return REPEATABLE_TIER_XP + Math.max( 0, index ) * REPEATABLE_STEP_XP;
    }

    public static final int RESET_ENERGY_COST = 600000;
    public static final int HISTORY_CLAIM_ENERGY_COST = 100;

    public static long totalXP;
    public static ArrayList<Integer> claimedTiers = new ArrayList<>();
    public static ArrayList<Integer> premiumClaimedTiers = new ArrayList<>();
    //how many times the repeatable tier has been claimed this month
    public static int repeatableTiersClaimed;
    public static int premiumRepeatableTiersClaimed;

    private static String monthKey;
    private static ArrayList<MonthRecord> history = new ArrayList<>();
    private static final int MAX_HISTORY_MONTHS = 12;

    private static final SimpleDateFormat MONTH_KEY_FORMAT =
            new SimpleDateFormat( "yyyy-MM", Locale.US );
    private static final SimpleDateFormat MONTH_LABEL_FORMAT =
            new SimpleDateFormat( "MMMM yyyy", Locale.US );

    private static boolean loaded = false;

    private static void ensureLoaded(){
        if (!loaded){
            loadGlobal();
            loaded = true;
        }
        checkRollover();
        SeasonalTasks.checkWeek();
    }

    private static void checkRollover(){
        String now = MONTH_KEY_FORMAT.format( new Date() );
        if (monthKey == null){
            monthKey = now;
            return;
        }
        if (monthKey.equals( now ) || monthKey.startsWith( now + "-r" )) return;

        history.add( 0, new MonthRecord( monthKey, totalXP, new ArrayList<>( claimedTiers ), repeatableTiersClaimed,
                BattlePassTiers.rewardSnapshot(), seasonName( monthKey ), premium,
                new ArrayList<>( premiumClaimedTiers ), BattlePassTiers.premiumRewardSnapshot(),
                premiumRepeatableTiersClaimed, BattlePassTiers.rewardExtraSnapshot(),
                BattlePassTiers.premiumRewardExtraSnapshot() ) );
        while (history.size() > MAX_HISTORY_MONTHS){
            history.remove( history.size()-1 );
        }

        monthKey = now;
        totalXP = 0;
        claimedTiers = new ArrayList<>();
        repeatableTiersClaimed = 0;
        premiumRepeatableTiersClaimed = 0;
        premiumClaimedTiers = new ArrayList<>();
        premium = false;
        elite = false;
        eliteClaimedTiers = new ArrayList<>();
        eliteRepeatableClaimed = 0;
        BattlePassTiers.resetRewards();
        SeasonalTasks.rollForNewSeason();
        saveGlobal();
    }

    public static boolean canAffordReset(){
        ensureLoaded();
        return (Dungeon.energy.compareTo(BigInteger.valueOf(RESET_ENERGY_COST)) >= 0) && isBattlePassFinished();
    }

    public static boolean isBattlePassFinished(){
        ensureLoaded();
        return tiersReached() >= TIER_XP.length;
    }

    public static boolean resetImmediately(){
        ensureLoaded();
        if (!canAffordReset()) return false;

        Dungeon.energy = Dungeon.energy.subtract(BigInteger.valueOf(RESET_ENERGY_COST));

        history.add( 0, new MonthRecord( monthKey, totalXP, new ArrayList<>( claimedTiers ), repeatableTiersClaimed,
            BattlePassTiers.rewardSnapshot(), seasonName( monthKey ), premium,
            new ArrayList<>( premiumClaimedTiers ), BattlePassTiers.premiumRewardSnapshot(),
            premiumRepeatableTiersClaimed, BattlePassTiers.rewardExtraSnapshot(),
            BattlePassTiers.premiumRewardExtraSnapshot() ) );
        while (history.size() > MAX_HISTORY_MONTHS){
            history.remove( history.size()-1 );
        }

        monthKey = monthKey + "-r" + System.currentTimeMillis();
        totalXP = 0;
        claimedTiers = new ArrayList<>();
        repeatableTiersClaimed = 0;
        premiumClaimedTiers = new ArrayList<>();
        premiumRepeatableTiersClaimed = 0;
        premium = false;
        elite = false;
        eliteClaimedTiers = new ArrayList<>();
        eliteRepeatableClaimed = 0;
        BattlePassTiers.resetRewards();
        SeasonalTasks.rollForNewSeason();

        saveGlobal();
        return true;
    }

    public static boolean canAffordHistoryClaim(){
        return (Dungeon.energy.compareTo(BigInteger.valueOf(HISTORY_CLAIM_ENERGY_COST)) >= 0);
    }

    public static Item buyHistoryTier( String monthKey, int tier, boolean premiumTrack ){
        ensureLoaded();
        MonthRecord record = historyRecord( monthKey );
        if (record == null || !canAffordHistoryClaim()) return null;

        boolean tierWasUnlocked = tier == REPEATABLE_TIER
                ? record.repeatableTiersReached() > 0
                : tier <= record.tiersReached();
        if (!tierWasUnlocked) return null;

        Item reward;
        Item bonusCurrency = null;
        if (premiumTrack) {
            if (!record.premium) return null;
            if (tier == REPEATABLE_TIER) {
                if (record.premiumRepeatableTiersClaimed >= record.repeatableTiersReached()) return null;
                bonusCurrency = BattlePassCurrencies.bonusAt( record.monthKey, record.premiumRepeatableTiersClaimed, true );
                reward = BattlePassTiers.premiumRepeatableRewardAt( record.premiumRepeatableTiersClaimed );
                record.premiumRepeatableTiersClaimed++;
            } else {
                if (record.premiumClaimedTiers.contains( tier )) return null;
                record.premiumClaimedTiers.add( tier );
                reward = record.premiumRewardSnapshot.get( tier );
            }
        } else {
            if (tier == REPEATABLE_TIER) {
                if (record.repeatableTiersClaimed >= record.repeatableTiersReached()) return null;
                bonusCurrency = BattlePassCurrencies.bonusAt( record.monthKey, record.repeatableTiersClaimed, false );
                reward = BattlePassTiers.repeatableRewardAt( record.repeatableTiersClaimed );
                record.repeatableTiersClaimed++;
            } else {
                if (record.claimedTiers.contains( tier )) return null;
                record.claimedTiers.add( tier );
                reward = record.rewardSnapshot.get( tier );
            }
        }

        Dungeon.energy = Dungeon.energy.subtract(BigInteger.valueOf(HISTORY_CLAIM_ENERGY_COST));

        if (reward != null && (Dungeon.hero != null || reward instanceof CurrencyItem)){
            BattlePassCurrencies.deliver( reward );
        } else if (reward == null && !premiumTrack) {
            Dungeon.gold = Dungeon.gold.add(BattlePassTiers.goldFor( tier ));
        }

        BattlePassCurrencies.deliver( bonusCurrency );

        saveGlobal();
        return reward;
    }

    private static final String[] SEASON_ADJ = {
            "Ember", "Frost", "Blood", "Storm", "Shadow", "Verdant",
            "Golden", "Crimson", "Silent", "Wild", "Ashen", "Hollow",
            "Iron", "Obsidian", "Radiant", "Withered", "Feral", "Gilded",
            "Molten", "Glacial", "Spectral", "Savage", "Sable", "Burning",
            "Twilight", "Forsaken", "Emerald", "Bleak", "Thundering", "Sunken",
            "Venomous", "Astral", "Charred", "Cursed", "Divine", "Frozen",
            "Grim", "Hallowed", "Infernal", "Jagged", "Lunar", "Murky",
            "Nocturnal", "Onyx", "Primal", "Rotten", "Solar", "Tempest",
            "Umbral", "Vile", "Whispering", "Abyssal", "Broken", "Celestial",
            "Draconic", "Eternal", "Fabled", "Ghastly", "Haunted", "Immortal"
    };
    private static final String[] SEASON_NOUN = {
            "Moon", "Reckoning", "Bloom", "Vigil", "Ascent", "Tide",
            "Dawn", "Rising", "Echo", "Requiem", "Gauntlet", "Descent",
            "Eclipse", "Hunt", "Covenant", "Uprising", "Pact", "Harvest",
            "Wake", "Trial", "Siege", "Passage", "Awakening", "Reign",
            "Crossing", "Omen", "Vow", "Blight", "Convergence", "Nightfall",
            "Abyss", "Chorus", "Deluge", "Ember", "Fracture", "Genesis",
            "Horizon", "Ingress", "Judgment", "Kinship", "Labyrinth", "Maelstrom",
            "Nemesis", "Onslaught", "Prophecy", "Quietus", "Rampart", "Sanctum",
            "Threshold", "Undertow", "Verdict", "Wraith", "Zenith", "Ashfall",
            "Bastion", "Cataclysm", "Dominion", "Exodus", "Fable", "Gloaming"
    };

    private static final HashMap<String, String> seasonNameOverrides = new HashMap<>();

    public static void setSeasonName( String monthKey, String name ){
        seasonNameOverrides.put( monthKey, name );
    }

    private static String cachedSeasonName;
    private static String cachedSeasonNameKey;

    public static String seasonName( String monthKey ){
        String custom = seasonNameOverrides.get( monthKey );
        if (custom != null) return custom;

        if (!monthKey.equals( cachedSeasonNameKey )){
            long hash = 1125899906842597L; //arbitrary odd seed
            for (int i = 0; i < monthKey.length(); i++){
                hash = 31*hash + monthKey.charAt(i);
            }

            int adjIndex  = (int) Math.floorMod( hash,     SEASON_ADJ.length );
            int nounIndex = (int) Math.floorMod( hash / 31, SEASON_NOUN.length );

            cachedSeasonName = SEASON_ADJ[adjIndex] + " " + SEASON_NOUN[nounIndex];
            cachedSeasonNameKey = monthKey;
        }
        return cachedSeasonName;
    }

    public static String currentSeasonName(){
        ensureLoaded();
        return seasonName( monthKey );
    }

    public static String previousSeasonName(){
        ensureLoaded();
        if (history.isEmpty()) return null;
        return history.get( 0 ).seasonName; //history is stored most-recent-first
    }

    public static final int PREMIUM_COST_GOLD = 500;
    public static Class<? extends Item> premiumCostItem = null;

    public static boolean premium;
    public static boolean elite;
    public static ArrayList<Integer> eliteClaimedTiers = new ArrayList<>();
    public static int eliteRepeatableClaimed;
    public static final int ELITE_COST_MULT = 3;
    public static final float ELITE_XP_BONUS = 0.1f;

    public enum Theme { FORTUNE, CARNAGE, DEPTHS, ALCHEMY, ARCANE, SURVIVAL }

    public static Theme theme(){
        String key = monthKey == null ? MONTH_KEY_FORMAT.format( new Date() ) : monthKey;
        long hash = 1125899906842597L;
        for (int i = 0; i < key.length(); i++){
            hash = 31*hash + key.charAt(i);
        }
        return Theme.values()[(int) Math.floorMod( hash, (long) Theme.values().length )];
    }

    public static String themeName(){
        return Messages.get( BattlePass.class, "theme_" + theme().name().toLowerCase() );
    }

    public static String themeDesc(){
        return Messages.get( BattlePass.class, "theme_" + theme().name().toLowerCase() + "_desc" );
    }

    public static float taskXpMult(){
        return theme() == Theme.SURVIVAL ? 1.5f : 1f;
    }

    public static void onWandUsed(){
        SeasonalTasks.onWandUsed();
        if (theme() == Theme.ARCANE) grant( 2 );
    }

    public static void onConsumableUsed( Item item ){
        SeasonalTasks.onConsumableUsed( item );
        if (theme() == Theme.ALCHEMY) grant( 2 );
    }

    public static int eliteCostQuantity(){
        return premiumCostItemQuantity * ELITE_COST_MULT;
    }

    public static boolean isElite(){
        ensureLoaded();
        return elite;
    }

    public static boolean canAffordElite(){
        ensureLoaded();
        return premium && Dungeon.hero != null
                && Dungeon.hero.belongings.count( premiumCostItem() ).compareTo( BigInteger.valueOf( eliteCostQuantity() ) ) >= 0;
    }

    public static boolean purchaseElite(){
        ensureLoaded();
        if (elite) return true;
        if (!canAffordElite()) return false;
        Dungeon.hero.belongings.removeItem( premiumCostItem(), BigInteger.valueOf( eliteCostQuantity() ) );
        elite = true;
        saveGlobal();
        return true;
    }

    public static boolean isEliteClaimed( int tier ){
        ensureLoaded();
        if (tier == REPEATABLE_TIER) return eliteRepeatableClaimed >= repeatableTiersUnlocked();
        return eliteClaimedTiers.contains( tier );
    }

    public static boolean isEliteClaimable( int tier ){
        ensureLoaded();
        return elite && BattlePassTiers.hasEliteReward( tier ) && isUnlocked( tier ) && !isEliteClaimed( tier );
    }

    public static Item claimElite( int tier ){
        ensureLoaded();
        if (!isEliteClaimable( tier )) return null;

        Item reward = BattlePassTiers.eliteRewardFor( tier );
        if (tier == REPEATABLE_TIER) eliteRepeatableClaimed++;
        else eliteClaimedTiers.add( tier );

        if (reward instanceof Gold){
            Dungeon.gold = Dungeon.gold.add( reward.quantity() );
        } else if (reward != null){
            if (!reward.isIdentified()) reward.identify();
            BattlePassCurrencies.deliver( reward );
        }
        saveGlobal();
        return reward;
    }

    public static void unlockElite(){
        if (!isPremium()){
            ShatteredPixelDungeon.scene().addToFront( new WndMessage( Messages.get( BattlePassScene.class, "elite_need_premium" ) ) );
            return;
        }
        if (isElite()){
            ShatteredPixelDungeon.scene().addToFront( new WndMessage( Messages.get( BattlePassScene.class, "elite_already_unlocked" ) ) );
            return;
        }
        Class<? extends Item> costItem = premiumCostItem();
        int qty = eliteCostQuantity();
        if (!canAffordElite()){
            ShatteredPixelDungeon.scene().addToFront( new WndMessage(
                    Messages.get( BattlePassScene.class, "elite_cant_afford", qty, Messages.get( costItem, "name" ) ) ) );
            return;
        }
        Item costIcon;
        try {
            costIcon = costItem.newInstance();
        } catch (Exception e){
            costIcon = new Gold( BigInteger.valueOf( qty ) );
        }
        ItemSprite icon = new ItemSprite();
        icon.view( costIcon );
        ShatteredPixelDungeon.scene().addToFront( new WndOptions(
                icon,
                Messages.get( BattlePassScene.class, "elite_confirm_title" ),
                Messages.get( BattlePassScene.class, "elite_confirm_body", qty, Messages.get( costItem, "name" ) ),
                Messages.get( BattlePassScene.class, "premium_confirm_yes" ),
                Messages.get( BattlePassScene.class, "premium_confirm_no" ) ){
            @Override
            protected void onSelect( int index ){
                if (index == 0 && BattlePass.purchaseElite()){
                    GLog.p( Messages.get( BattlePassScene.class, "elite_unlocked" ) );
                    BattlePassScene.seeCurrentMonth();
                }
            }
        } );
    }

    public static void unlockBoost(){
        if (!canAffordBoost()){
            ShatteredPixelDungeon.scene().addToFront( new WndMessage(
                    Messages.get( BattlePassScene.class, "boost_cant_afford", BOOST_COST_ENERGY ) ) );
            return;
        }
        ShatteredPixelDungeon.scene().addToFront( new WndOptions(
                new ItemSprite(),
                Messages.get( BattlePassScene.class, "boost_confirm_title" ),
                Messages.get( BattlePassScene.class, "boost_confirm_body", BOOST_COST_ENERGY, Math.round( (BOOST_MULT - 1f) * 100f ), BOOST_DURATION_MS / 3600000L ),
                Messages.get( BattlePassScene.class, "premium_confirm_yes" ),
                Messages.get( BattlePassScene.class, "premium_confirm_no" ) ){
            @Override
            protected void onSelect( int index ){
                if (index == 0 && BattlePass.buyBoost()){
                    GLog.p( Messages.get( BattlePassScene.class, "boost_bought" ) );
                    BattlePassScene.seeCurrentMonth();
                }
            }
        } );
    }
    public static int premiumCostItemQuantity = 300;
    private static final Class<? extends Item>[] PREMIUM_COST_POOL = new Class[] {
            Raritize.class, ScrollOfUpgrade.class, GalacticInfusion.class,
            BiggerGambleBag.class, PotionOfHealing.class, ScrollOfEnchantment.class
    };
    public static boolean canAffordPremium(){
        ensureLoaded();
        Class<? extends Item> costItem = premiumCostItem();
        return Dungeon.hero != null
                && (Dungeon.hero.belongings.count( costItem ).compareTo(BigInteger.valueOf(premiumCostItemQuantity)) >= 0);
    }
    public static boolean isPremium(){
        ensureLoaded();
        return premium;
    }

    public static boolean isPremiumUnlocked(){
        ensureLoaded();
        return premium;
    }

    public static void unlockPremium(){
        if (BattlePass.isPremium()) {
            ShatteredPixelDungeon.scene().addToFront( new WndMessage( Messages.get( BattlePassScene.class, "premium_already_unlocked" ) ) );
            return;
        }

        Class<? extends Item> costItem = BattlePass.premiumCostItem();
        int qty = BattlePass.premiumCostItemQuantity;

        if (!BattlePass.canAffordPremium()) {
            ShatteredPixelDungeon.scene().addToFront( new WndMessage(
                    Messages.get( BattlePassScene.class, "premium_cant_afford", qty, Messages.get( costItem, "name" ) ) ) );
            return;
        }

        Item costIcon;
        try {
            costIcon = BattlePass.premiumCostItem().newInstance();
        } catch (Exception e) {
            costIcon = new Gold( BigInteger.valueOf(BattlePass.premiumCostItemQuantity) );
        }

        ItemSprite icon = new ItemSprite();
        icon.view( costIcon );

        ShatteredPixelDungeon.scene().addToFront( new WndOptions(
                icon,
                Messages.get( BattlePassScene.class, "premium_confirm_title" ),
                Messages.get( BattlePassScene.class, "premium_confirm_body", qty, Messages.get( costItem, "name" ) ),
                Messages.get( BattlePassScene.class, "premium_confirm_yes" ),
                Messages.get( BattlePassScene.class, "premium_confirm_no" ) ){
            @Override
            protected void onSelect( int index ){
                if (index == 0 && BattlePass.purchasePremium()) {
                    GLog.p( Messages.get( BattlePassScene.class, "premium_unlocked" ) );
                    BattlePassScene.seeCurrentMonth();
                }
            }
        } );
    }

    private static Class<? extends Item> cachedPremiumCostItem;
    private static String cachedPremiumCostKey;

    public static Class<? extends Item> premiumCostItem(){
        ensureLoaded();
        if (!monthKey.equals( cachedPremiumCostKey )){
            long hash = 1125899906842597L;
            for (int i = 0; i < monthKey.length(); i++){
                hash = 31*hash + monthKey.charAt(i);
            }
            int index = (int) Math.floorMod( hash, PREMIUM_COST_POOL.length );
            cachedPremiumCostItem = PREMIUM_COST_POOL[index];
            cachedPremiumCostKey = monthKey;
        }
        return cachedPremiumCostItem;
    }

    public static boolean purchasePremium(){
        ensureLoaded();
        if (premium) return true;
        if (!canAffordPremium()) return false;

        Dungeon.hero.belongings.removeItem( premiumCostItem(), BigInteger.valueOf(premiumCostItemQuantity) );

        premium = true;
        saveGlobal();
        return true;
    }

    public static class MonthRecord {

        public final String monthKey;
        public final long finalXP;
        public final ArrayList<Integer> claimedTiers;
        public final HashMap<Integer, Item> rewardSnapshot;
        public final HashMap<Integer, ArrayList<Item>> rewardExtraSnapshot;
        public int repeatableTiersClaimed;
        public final String seasonName;
        public final boolean premium;
        public final ArrayList<Integer> premiumClaimedTiers;
        public final HashMap<Integer, Item> premiumRewardSnapshot;
        public final HashMap<Integer, ArrayList<Item>> premiumRewardExtraSnapshot;
        public int premiumRepeatableTiersClaimed;

        MonthRecord( String monthKey, long finalXP, ArrayList<Integer> claimedTiers,
                     int repeatableTiersClaimed, HashMap<Integer, Item> rewardSnapshot, String seasonName,
                     boolean premium, ArrayList<Integer> premiumClaimedTiers,
                     HashMap<Integer, Item> premiumRewardSnapshot, int premiumRepeatableTiersClaimed,
                     HashMap<Integer, ArrayList<Item>> rewardExtraSnapshot,
                     HashMap<Integer, ArrayList<Item>> premiumRewardExtraSnapshot ){
            this.monthKey = monthKey;
            this.finalXP = finalXP;
            this.claimedTiers = claimedTiers;
            this.repeatableTiersClaimed = repeatableTiersClaimed;
            this.rewardSnapshot = rewardSnapshot;
            this.seasonName = seasonName;
            this.premium = premium;
            this.premiumClaimedTiers = premiumClaimedTiers;
            this.premiumRewardSnapshot = premiumRewardSnapshot;
            this.premiumRepeatableTiersClaimed = premiumRepeatableTiersClaimed;
            this.rewardExtraSnapshot = rewardExtraSnapshot;
            this.premiumRewardExtraSnapshot = premiumRewardExtraSnapshot;
        }

        public int tiersReached(){
            return tiersReachedForXP( finalXP );
        }

        public int repeatableTiersReached(){
            return repeatableTiersUnlockedForXP( finalXP );
        }

        public String label(){
            return BattlePass.label( monthKey );
        }

        private static final String M_KEY       = "month";
        private static final String M_XP        = "xp";
        private static final String M_CLAIMED   = "claimed";
        private static final String M_REPEATED  = "repeated";
        private static final String M_REWARDTIERS  = "reward_tiers";
        private static final String M_REWARDPREFIX  = "reward_";
        private static final String M_SEASON_NAME = "season_name";
        private static final String M_PREMIUM = "premium";
        private static final String M_PREMIUM_CLAIMED = "premium_claimed";
        private static final String M_PREMIUM_REWARDTIERS = "premium_reward_tiers";
        private static final String M_PREMIUM_REWARDPREFIX = "premium_reward_";
        private static final String M_PREMIUM_REPEATED = "premium_repeated";
        private static final String M_EXTRA_TIERS = "extra_tiers";
        private static final String M_EXTRA_COUNT_PREFIX = "extra_count_";
        private static final String M_EXTRA_ITEM_PREFIX = "extra_item_";
        private static final String M_PREMIUM_EXTRA_TIERS = "premium_extra_tiers";
        private static final String M_PREMIUM_EXTRA_COUNT_PREFIX = "premium_extra_count_";
        private static final String M_PREMIUM_EXTRA_ITEM_PREFIX = "premium_extra_item_";

        private static void storeExtras( Bundle b, HashMap<Integer, ArrayList<Item>> extras,
                                         String tiersKey, String countPrefix, String itemPrefix ){
            int[] tiers = new int[extras.size()];
            int i = 0;
            for (int t : extras.keySet()) tiers[i++] = t;
            b.put( tiersKey, tiers );
            for (int t : tiers) {
                ArrayList<Item> list = extras.get( t );
                b.put( countPrefix + t, list.size() );
                for (int j = 0; j < list.size(); j++) {
                    b.put( itemPrefix + t + "_" + j, list.get(j) );
                }
            }
        }

        private static HashMap<Integer, ArrayList<Item>> restoreExtras( Bundle b,
                                                                        String tiersKey, String countPrefix, String itemPrefix ){
            HashMap<Integer, ArrayList<Item>> extras = new HashMap<>();
            if (b.contains( tiersKey )) {
                for (int t : b.getIntArray( tiersKey )) {
                    int count = b.contains( countPrefix + t ) ? b.getInt( countPrefix + t ) : 0;
                    ArrayList<Item> list = new ArrayList<>();
                    for (int j = 0; j < count; j++) {
                        Object item = b.get( itemPrefix + t + "_" + j );
                        if (item != null) list.add( (Item) item );
                    }
                    extras.put( t, list );
                }
            }
            return extras;
        }

        static MonthRecord restore( Bundle b ){
            String key = b.getString( M_KEY );
            int xp = b.getInt( M_XP );
            ArrayList<Integer> claimed = new ArrayList<>();
            for (int t : b.getIntArray( M_CLAIMED )) claimed.add( t );
            int repeated = b.contains( M_REPEATED ) ? b.getInt( M_REPEATED ) : 0;

            HashMap<Integer, Item> rewardSnapshot = new HashMap<>();
            if (b.contains( M_REWARDTIERS )) {
                for (int t : b.getIntArray( M_REWARDTIERS )) {
                    rewardSnapshot.put(t, (Item) b.get(M_REWARDPREFIX + t));
                }
            }
            String seasonName = b.contains( M_SEASON_NAME ) ? b.getString( M_SEASON_NAME ) : BattlePass.label( key );
            boolean premium = b.contains( M_PREMIUM ) && b.getBoolean( M_PREMIUM );

            ArrayList<Integer> premiumClaimed = new ArrayList<>();
            if (b.contains( M_PREMIUM_CLAIMED )){
                for (int t : b.getIntArray( M_PREMIUM_CLAIMED )) premiumClaimed.add( t );
            }
            HashMap<Integer, Item> premiumRewardSnapshot = new HashMap<>();
            if (b.contains( M_PREMIUM_REWARDTIERS )) {
                for (int t : b.getIntArray( M_PREMIUM_REWARDTIERS )) {
                    premiumRewardSnapshot.put(t, (Item) b.get(M_PREMIUM_REWARDPREFIX + t));
                }
            }
            int premiumRepeated = b.contains( M_PREMIUM_REPEATED ) ? b.getInt( M_PREMIUM_REPEATED ) : 0;

            HashMap<Integer, ArrayList<Item>> rewardExtras =
                    restoreExtras( b, M_EXTRA_TIERS, M_EXTRA_COUNT_PREFIX, M_EXTRA_ITEM_PREFIX );
            HashMap<Integer, ArrayList<Item>> premiumRewardExtras =
                    restoreExtras( b, M_PREMIUM_EXTRA_TIERS, M_PREMIUM_EXTRA_COUNT_PREFIX, M_PREMIUM_EXTRA_ITEM_PREFIX );

            return new MonthRecord( key, xp, claimed, repeated, rewardSnapshot, seasonName, premium,
                    premiumClaimed, premiumRewardSnapshot, premiumRepeated, rewardExtras, premiumRewardExtras );
        }

        Bundle store(){
            Bundle b = new Bundle();
            b.put( M_KEY, monthKey );
            b.put( M_XP, finalXP );
            int[] arr = new int[claimedTiers.size()];
            for (int i = 0; i < arr.length; i++) arr[i] = claimedTiers.get(i);
            b.put( M_CLAIMED, arr );
            b.put( M_REPEATED, repeatableTiersClaimed );

            int[] rewardTiers = new int[rewardSnapshot.size()];
            int i = 0;
            for (int t: rewardSnapshot.keySet()) rewardTiers[i++] = t;
            b.put(M_REWARDTIERS, rewardTiers);
            for (int t : rewardTiers) b.put(M_REWARDPREFIX + t, rewardSnapshot.get(t));
            b.put( M_SEASON_NAME, seasonName );
            b.put( M_PREMIUM, premium );

            int[] premClaimedArr = new int[premiumClaimedTiers.size()];
            for (int j = 0; j < premClaimedArr.length; j++) premClaimedArr[j] = premiumClaimedTiers.get(j);
            b.put( M_PREMIUM_CLAIMED, premClaimedArr );

            int[] premRewardTiers = new int[premiumRewardSnapshot.size()];
            int k = 0;
            for (int t : premiumRewardSnapshot.keySet()) premRewardTiers[k++] = t;
            b.put( M_PREMIUM_REWARDTIERS, premRewardTiers );
            for (int t : premRewardTiers) b.put( M_PREMIUM_REWARDPREFIX + t, premiumRewardSnapshot.get(t) );
            b.put( M_PREMIUM_REPEATED, premiumRepeatableTiersClaimed );

            storeExtras( b, rewardExtraSnapshot, M_EXTRA_TIERS, M_EXTRA_COUNT_PREFIX, M_EXTRA_ITEM_PREFIX );
            storeExtras( b, premiumRewardExtraSnapshot, M_PREMIUM_EXTRA_TIERS, M_PREMIUM_EXTRA_COUNT_PREFIX, M_PREMIUM_EXTRA_ITEM_PREFIX );

            return b;
        }
    }

    private static String label( String monthKey ){
        try {
            return MONTH_LABEL_FORMAT.format( MONTH_KEY_FORMAT.parse( monthKey ) );
        } catch (Exception e) {
            return monthKey;
        }
    }

    private static int lastDeepestFloor;
    private static int lastEnemiesSlain;
    private static BigInteger lastGoldCollected = BigInteger.ZERO;
    private static long runXP;
    private static long runGoldXP;
    private static long lastSaveTime;

    public static final int GOLD_XP_RUN_CAP = 3000;
    public static final int BOOST_COST_ENERGY = 2500;
    public static final long BOOST_DURATION_MS = 24L * 60L * 60L * 1000L;
    public static final float BOOST_MULT = 1.5f;
    public static long boostUntil;

    private static final String BOOST_UNTIL = "battlepass_boost_until";
    private static final String PREMIUM_REPEATED = "battlepass_premium_repeated";
    private static final String RUN_LAST_DEPTH = "bp_last_depth";
    private static final String RUN_LAST_KILLS = "bp_last_kills";
    private static final String RUN_LAST_GOLD = "bp_last_gold";
    private static final String RUN_XP = "bp_run_xp";
    private static final String RUN_GOLD_XP = "bp_run_gold_xp";

    public static void onRunStart(){
        lastDeepestFloor = 0;
        lastEnemiesSlain = 0;
        lastGoldCollected = BigInteger.ZERO;
        runXP = 0;
        runGoldXP = 0;
        Tasks.onRunStart();
    }

    public static void storeRun( Bundle bundle ){
        bundle.put( RUN_LAST_DEPTH, lastDeepestFloor );
        bundle.put( RUN_LAST_KILLS, lastEnemiesSlain );
        bundle.put( RUN_LAST_GOLD, lastGoldCollected.toString() );
        bundle.put( RUN_XP, runXP );
        bundle.put( RUN_GOLD_XP, runGoldXP );
    }

    public static void restoreRun( Bundle bundle ){
        lastDeepestFloor = bundle.contains( RUN_LAST_DEPTH ) ? bundle.getInt( RUN_LAST_DEPTH ) : 0;
        lastEnemiesSlain = bundle.contains( RUN_LAST_KILLS ) ? bundle.getInt( RUN_LAST_KILLS ) : 0;
        lastGoldCollected = bundle.contains( RUN_LAST_GOLD ) ? new BigInteger( bundle.getString( RUN_LAST_GOLD ) ) : BigInteger.ZERO;
        runXP = bundle.contains( RUN_XP ) ? bundle.getLong( RUN_XP ) : 0;
        runGoldXP = bundle.contains( RUN_GOLD_XP ) ? bundle.getLong( RUN_GOLD_XP ) : 0;
    }

    public static boolean boostActive(){
        ensureLoaded();
        return boostUntil > System.currentTimeMillis();
    }

    public static long boostRemainingMs(){
        ensureLoaded();
        return Math.max( 0L, boostUntil - System.currentTimeMillis() );
    }

    public static boolean canAffordBoost(){
        return Dungeon.energy.compareTo( BigInteger.valueOf( BOOST_COST_ENERGY ) ) >= 0;
    }

    public static boolean buyBoost(){
        ensureLoaded();
        if (!canAffordBoost()) return false;
        Dungeon.energy = Dungeon.energy.subtract( BigInteger.valueOf( BOOST_COST_ENERGY ) );
        boostUntil = Math.max( boostUntil, System.currentTimeMillis() ) + BOOST_DURATION_MS;
        saveGlobal();
        return true;
    }

    public static int expectedTier(){
        ensureLoaded();
        if (monthKey != null && monthKey.contains( "-r" )) return 0;
        Calendar c = Calendar.getInstance();
        int days = c.getActualMaximum( Calendar.DAY_OF_MONTH );
        float frac = ((c.get( Calendar.DAY_OF_MONTH ) - 1) + c.get( Calendar.HOUR_OF_DAY ) / 24f) / days;
        return (int) (TIER_XP.length * frac);
    }

    public static float catchUpBonus(){
        ensureLoaded();
        if (isBattlePassFinished()) return 0f;
        int deficit = expectedTier() - tiersReached();
        if (deficit < 10) return 0f;
        return Math.min( 1f, deficit / 50f );
    }

    public static float xpMultiplier(){
        float m = 1f + catchUpBonus();
        if (boostActive()) m *= BOOST_MULT;
        if (elite) m *= 1f + ELITE_XP_BONUS;
        return m;
    }

    private static void grant( long base ){
        if (base <= 0) return;
        long gained = Math.max( 1L, Math.round( base * xpMultiplier() ) );
        int before = tiersReached();
        totalXP += gained;
        runXP += gained;
        int after = tiersReached();
        if (after > before){
            GLog.p( Messages.get( BattlePass.class, "tier_up", after ) );
            saveGlobal();
        } else if (System.currentTimeMillis() - lastSaveTime > 20000L){
            saveGlobal();
        }
    }

    public static void sync(){
        ensureLoaded();
        long base = 0;

        int deltaDepth = Statistics.deepestFloor - lastDeepestFloor;
        if (deltaDepth > 0){
            base += Math.round( deltaDepth * XP_PER_DEPTH * (theme() == Theme.DEPTHS ? 1.5f : 1f) );
            lastDeepestFloor = Statistics.deepestFloor;
        }

        int deltaKills = Statistics.enemiesSlain - lastEnemiesSlain;
        if (deltaKills > 0){
            base += Math.round( deltaKills * XP_PER_KILL * (theme() == Theme.CARNAGE ? 1.5f : 1f) );
            lastEnemiesSlain = Statistics.enemiesSlain;
        }

        BigInteger units = Statistics.goldCollected.subtract( lastGoldCollected ).divide( BigInteger.valueOf( GOLD_PER_XP ) );
        if (units.signum() > 0){
            lastGoldCollected = lastGoldCollected.add( units.multiply( BigInteger.valueOf( GOLD_PER_XP ) ) );
            long room = GOLD_XP_RUN_CAP * (theme() == Theme.FORTUNE ? 3 : 1) - runGoldXP;
            if (room > 0){
                long add = Big.toLong( units.min( BigInteger.valueOf( room ) ) );
                base += add;
                runGoldXP += add;
            }
        }

        grant( base );
    }

    public static void onRunEnd(){
        ensureLoaded();
        SeasonalTasks.onRunCompleted();
        sync();

        if (Statistics.ascended && runXP > 0){
            totalXP += runXP;
        }
        runXP = 0;
        saveGlobal();
    }

    public static int tiersReached(){
        ensureLoaded();
        return tiersReachedForXP( totalXP );
    }

    private static int tiersReachedForXP( long xp ){
        long xpLeft = xp;
        int tier = 0;
        for (long cost : TIER_XP){
            if (xpLeft < cost) break;
            xpLeft -= cost;
            tier++;
        }
        return tier;
    }

    public static int repeatableTiersUnlocked(){
        ensureLoaded();
        return repeatableTiersUnlockedForXP( totalXP );
    }

    private static int repeatableTiersUnlockedForXP( long xp ){
        long xpLeft = xp;
        for (int cost : TIER_XP){
            if (xpLeft < cost) return 0;
            xpLeft -= cost;
        }
        int count = 0;
        while (xpLeft >= repeatableCost( count )){
            xpLeft -= repeatableCost( count );
            count++;
        }
        return count;
    }

    public static int repeatableTiersAvailable(){
        ensureLoaded();
        return Math.max( 0, repeatableTiersUnlocked() - repeatableTiersClaimed );
    }

    public static int repeatablePremiumTiersAvailable(){
        ensureLoaded();
        return Math.max( 0, repeatableTiersUnlocked() - premiumRepeatableTiersClaimed );
    }

    public static long xpIntoCurrentTier(){
        ensureLoaded();
        long xpLeft = totalXP;
        for (long cost : TIER_XP){
            if (xpLeft < cost) return xpLeft;
            xpLeft -= cost;
        }
        int count = 0;
        while (xpLeft >= repeatableCost( count )){
            xpLeft -= repeatableCost( count );
            count++;
        }
        return xpLeft;
    }

    public static int xpForCurrentTier(){
        int tier = tiersReached();
        if (tier >= TIER_XP.length) return repeatableCost( repeatableTiersUnlocked() );
        return TIER_XP[tier];
    }

    public static boolean isUnlocked( int tier ){
        if (tier == REPEATABLE_TIER) return repeatableTiersUnlocked() > 0;
        return tier >= 1 && tier <= tiersReached();
    }

    public static boolean isClaimed( int tier ){
        ensureLoaded();
        if (tier == REPEATABLE_TIER) return repeatableTiersClaimed >= repeatableTiersUnlocked();
        return claimedTiers.contains( tier );
    }

    public static boolean isClaimable( int tier ){
        return isUnlocked( tier ) && !isClaimed( tier );
    }

    public static boolean isPremiumClaimed( int tier ){
        ensureLoaded();
        if (tier == REPEATABLE_TIER) {
            return premiumRepeatableTiersClaimed >= repeatableTiersUnlocked();
        }
        return premiumClaimedTiers.contains( tier );
    }

    public static boolean isPremiumClaimable( int tier ){
        if (tier == REPEATABLE_TIER) {
            return premium && repeatableTiersUnlocked() > premiumRepeatableTiersClaimed;
        }
        return premium && isUnlocked( tier ) && BattlePassTiers.hasPremiumReward( tier ) && !isPremiumClaimed( tier );
    }

    public static Item claimPremium( int tier ){
        ensureLoaded();
        if (!isPremiumClaimable( tier )) return null;

        Item bonus;
        ArrayList<Item> extras = BattlePassTiers.premiumRewardExtrasFor( tier );

        if (tier == REPEATABLE_TIER) {
            BattlePassCurrencies.deliver( BattlePassCurrencies.bonusAt( monthKey, premiumRepeatableTiersClaimed, true ) );
            bonus = BattlePassTiers.premiumRepeatableRewardFor();
            premiumRepeatableTiersClaimed++;
        } else {
            premiumClaimedTiers.add( tier );
            bonus = BattlePassTiers.premiumRewardFor( tier );
        }

        if (bonus instanceof CurrencyItem) {
            BattlePassCurrencies.deliver( bonus );
        }
        if (Dungeon.hero != null){
            if (bonus != null && !(bonus instanceof CurrencyItem)) {
                if (!bonus.isIdentified()) {
                    bonus.identify();
                }
                BattlePassCurrencies.deliver( bonus );
            }
            for (Item extra : extras) {
                if (!extra.isIdentified()) {
                    extra.identify();
                }
                extra.collect();
            }
        }

        saveGlobal();
        return bonus;
    }

    public static Item claim( int tier ){
        ensureLoaded();
        if (!isClaimable( tier )) return null;

        Item result = null;
        ArrayList<Item> extras = BattlePassTiers.rewardExtrasFor( tier );

        if (tier == REPEATABLE_TIER){
            BattlePassCurrencies.deliver( BattlePassCurrencies.bonusAt( monthKey, repeatableTiersClaimed, false ) );
            Item reward = BattlePassTiers.repeatableRewardFor();
            repeatableTiersClaimed++;
            if (reward != null && (Dungeon.hero != null || reward instanceof CurrencyItem)){
                BattlePassCurrencies.deliver( reward );
                result = reward;
            } else {
                Dungeon.gold = Dungeon.gold.add(BattlePassTiers.goldFor( tier ));
            }
        } else {
            claimedTiers.add( tier );
            if (BattlePassTiers.isItemTier( tier )){
                Item reward = BattlePassTiers.rewardFor( tier );
                if (reward != null && Dungeon.hero != null){
                    if (!reward.isIdentified()) {
                        reward.identify();
                    }
                    BattlePassCurrencies.deliver( reward );
                    result = reward;
                } else {
                    Dungeon.gold = Dungeon.gold.add(BattlePassTiers.goldFor( tier ));
                }
            } else {
                Dungeon.gold = Dungeon.gold.add(BattlePassTiers.goldFor( tier ));
            }
        }

        if (Dungeon.hero != null){
            for (Item extra : extras) {
                if (!extra.isIdentified()) {
                    extra.identify();
                }
                extra.collect();
            }
        }

        saveGlobal();
        return result;
    }


    public static String currentMonthKey(){
        ensureLoaded();
        return monthKey;
    }

    public static String currentMonthLabel(){
        ensureLoaded();
        return label( monthKey );
    }

    public static int daysRemainingInMonth(){
        ensureLoaded();
        Calendar cal = Calendar.getInstance();
        int today = cal.get( Calendar.DAY_OF_MONTH );
        int lastDay = cal.getActualMaximum( Calendar.DAY_OF_MONTH );
        return lastDay - today + 1;
    }

    public static String timeRemainingInMonth() {
        ensureLoaded();
        Calendar end = Calendar.getInstance();
        end.set( Calendar.DAY_OF_MONTH, end.getActualMaximum( Calendar.DAY_OF_MONTH ));
        end.set( Calendar.HOUR_OF_DAY, 23 );
        end.set( Calendar.MINUTE, 59 );
        end.set( Calendar.SECOND, 59 );
        end.set( Calendar.MILLISECOND, 999 );

        long millisecondsLeft = Math.max(0,end.getTimeInMillis() - System.currentTimeMillis());
        long days = millisecondsLeft / (24*60*60*1000L);
        long hours = (millisecondsLeft / (60*60*1000L)) % 24;
        long mins = (millisecondsLeft / (60*1000L)) % 60;

        return String.format(Locale.US, "%dd %02dh %02dm", days, hours, mins);
    }

    public static ArrayList<MonthRecord> history(){
        ensureLoaded();
        return new ArrayList<>( history );
    }

    public static MonthRecord historyRecord( String monthKey ){
        ensureLoaded();
        for (MonthRecord r : history){
            if (r.monthKey.equals( monthKey )) return r;
        }
        return null;
    }



    private static final String FILE       = "battlepass_new.dat";
    private static final String TOTAL_XP   = "battlepass_xp";
    private static final String CLAIMED    = "battlepass_claimed";
    private static final String REPEATED   = "battlepass_repeated";
    private static final String MONTH_KEY  = "battlepass_month";
    private static final String HISTORY_N  = "battlepass_history_count";
    private static final String HISTORY_I  = "battlepass_history_";
    private static final String PREMIUM = "battlepass_premium";
    private static final String PREMIUM_CLAIMED = "battlepass_premium_claimed";
    private static final String REWARD_TIERS         = "battlepass_reward_tiers";
    private static final String REWARD_PREFIX        = "battlepass_reward_";
    private static final String PREMIUM_REWARD_TIERS  = "battlepass_premium_reward_tiers";
    private static final String PREMIUM_REWARD_PREFIX = "battlepass_premium_reward_";

    public static void saveGlobal(){
        try {
            Bundle bundle = new Bundle();
            bundle.put( TOTAL_XP, totalXP );
            bundle.put( BOOST_UNTIL, boostUntil );
            bundle.put( "battlepass_elite", elite );
            bundle.put( "battlepass_elite_repeated", eliteRepeatableClaimed );
            int[] eliteArr = new int[eliteClaimedTiers.size()];
            for (int i = 0; i < eliteArr.length; i++) eliteArr[i] = eliteClaimedTiers.get( i );
            bundle.put( "battlepass_elite_claimed", eliteArr );
            bundle.put( PREMIUM_REPEATED, premiumRepeatableTiersClaimed );
            lastSaveTime = System.currentTimeMillis();
            int[] claimedArr = new int[claimedTiers.size()];
            for (int i = 0; i < claimedArr.length; i++){
                claimedArr[i] = claimedTiers.get(i);
            }
            bundle.put( CLAIMED, claimedArr );
            bundle.put( REPEATED, repeatableTiersClaimed );
            bundle.put( MONTH_KEY, monthKey );
            bundle.put( HISTORY_N, history.size() );
            bundle.put( PREMIUM, premium );
            for (int i = 0; i < history.size(); i++){
                bundle.put( HISTORY_I + i, history.get(i).store() );
            }
            int[] premiumClaimedArr = new int[premiumClaimedTiers.size()];
            for (int i = 0; i < premiumClaimedArr.length; i++){
                premiumClaimedArr[i] = premiumClaimedTiers.get(i);
            }
            bundle.put( PREMIUM_CLAIMED, premiumClaimedArr );
            HashMap<Integer, Item> rewards = BattlePassTiers.rewardSnapshot();
            int[] rewardTiers = new int[rewards.size()];
            int ri = 0;
            for (int t : rewards.keySet()) rewardTiers[ri++] = t;
            bundle.put( REWARD_TIERS, rewardTiers );
            for (int t : rewardTiers) bundle.put( REWARD_PREFIX + t, rewards.get(t) );

            HashMap<Integer, Item> premiumRewards = BattlePassTiers.premiumRewardSnapshot();
            int[] premiumRewardTiers = new int[premiumRewards.size()];
            int pi = 0;
            for (int t : premiumRewards.keySet()) premiumRewardTiers[pi++] = t;
            bundle.put( PREMIUM_REWARD_TIERS, premiumRewardTiers );
            for (int t : premiumRewardTiers) bundle.put( PREMIUM_REWARD_PREFIX + t, premiumRewards.get(t) );
            SeasonalTasks.storeInBundle( bundle );
            FileUtils.bundleToFile( FILE, bundle );
        } catch (IOException e) {
            ShatteredPixelDungeon.reportException( e );
        }
    }

    public static void loadGlobal(){
        try {
            Bundle bundle = FileUtils.bundleFromFile( FILE );
            totalXP = bundle.contains( TOTAL_XP ) ? bundle.getLong( TOTAL_XP ) : 0;
            boostUntil = bundle.contains( BOOST_UNTIL ) ? bundle.getLong( BOOST_UNTIL ) : 0;
            elite = bundle.contains( "battlepass_elite" ) && bundle.getBoolean( "battlepass_elite" );
            eliteRepeatableClaimed = bundle.contains( "battlepass_elite_repeated" ) ? bundle.getInt( "battlepass_elite_repeated" ) : 0;
            eliteClaimedTiers = new ArrayList<>();
            if (bundle.contains( "battlepass_elite_claimed" )){
                for (int t : bundle.getIntArray( "battlepass_elite_claimed" )) eliteClaimedTiers.add( t );
            }
            premiumRepeatableTiersClaimed = bundle.contains( PREMIUM_REPEATED ) ? bundle.getInt( PREMIUM_REPEATED ) : 0;
            claimedTiers = new ArrayList<>();
            if (bundle.contains( CLAIMED )){
                for (int t : bundle.getIntArray( CLAIMED )){
                    claimedTiers.add( t );
                }
            }
            repeatableTiersClaimed = bundle.contains( REPEATED ) ? bundle.getInt( REPEATED ) : 0;

            monthKey = bundle.contains( MONTH_KEY ) ? bundle.getString( MONTH_KEY ) : null;

            history = new ArrayList<>();
            if (bundle.contains( HISTORY_N )){
                int n = bundle.getInt( HISTORY_N );
                for (int i = 0; i < n; i++){
                    history.add( MonthRecord.restore( bundle.getBundle( HISTORY_I + i ) ) );
                }
            }
            premium = bundle.contains( PREMIUM ) && bundle.getBoolean( PREMIUM );
            premiumClaimedTiers = new ArrayList<>();
            if (bundle.contains( PREMIUM_CLAIMED )){
                for (int t : bundle.getIntArray( PREMIUM_CLAIMED )){
                    premiumClaimedTiers.add( t );
                }
            }
            if (bundle.contains( REWARD_TIERS )){
                HashMap<Integer, Item> rewards = new HashMap<>();
                for (int t : bundle.getIntArray( REWARD_TIERS )){
                    rewards.put( t, (Item) bundle.get( REWARD_PREFIX + t ) );
                }
                BattlePassTiers.restoreRewards( rewards );
            }
            if (bundle.contains( PREMIUM_REWARD_TIERS )){
                HashMap<Integer, Item> premiumRewards = new HashMap<>();
                for (int t : bundle.getIntArray( PREMIUM_REWARD_TIERS )){
                    premiumRewards.put( t, (Item) bundle.get( PREMIUM_REWARD_PREFIX + t ) );
                }
                BattlePassTiers.restorePremiumRewards( premiumRewards );
            }
            SeasonalTasks.restoreFromBundle( bundle );
        } catch (IOException e) {
            totalXP = 0;
            claimedTiers = new ArrayList<>();
            repeatableTiersClaimed = 0;
            monthKey = null;
            history = new ArrayList<>();
            premium = false;
            premiumClaimedTiers = new ArrayList<>();
        }
    }
}