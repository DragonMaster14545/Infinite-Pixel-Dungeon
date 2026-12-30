package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.EnumSet;

public class SeasonalTasks {

    public enum Type {
        REACH_DEPTH, SLAY_ENEMIES, COMPLETE_RUNS, DRINK_POTIONS, READ_SCROLLS,
        COLLECT_GOLD, DIE_TIMES, IDENTIFY_ITEMS,
        KILL_BOSSES, EAT_FOOD, USE_WANDS, OPEN_CHESTS, CAST_SPELLS, THROW_BOMBS
    }

    public static final int EASY = 0;
    public static final int MEDIUM = 1;
    public static final int HARD = 2;

    public static class Task {
        public final Type type;
        public final int tier;
        public final boolean weekly;
        public final BigInteger target;
        public BigInteger progress = BigInteger.ZERO;
        public boolean completed;
        public boolean claimed;

        Task( Type type, int tier, boolean weekly, BigInteger target ){
            this.type = type;
            this.tier = tier;
            this.weekly = weekly;
            this.target = target;
        }

        public String description(){
            return Messages.get( SeasonalTasks.class, "task_" + type.name().toLowerCase(), target );
        }

        public String tierLabel(){
            return Messages.get( SeasonalTasks.class, weekly ? "tier_weekly" : "tier_" + tier );
        }

        public int xpReward(){
            if (weekly) return WEEKLY_XP;
            return Math.round( XP_PER_TIER[tier] * BattlePass.taskXpMult() );
        }

        public int goldReward(){
            return weekly ? WEEKLY_GOLD : GOLD_PER_TIER[tier];
        }
    }

    private static final int[] XP_PER_TIER = { 300, 600, 1500 };
    private static final int[] GOLD_PER_TIER = { 150, 350, 900 };
    private static final int WEEKLY_XP = 400;
    private static final int WEEKLY_GOLD = 200;
    private static final int ALL_DONE_XP_BONUS = 5000;
    private static final int ALL_DONE_GOLD_BONUS = 2500;
    private static final int WEEKLY_ALL_DONE_XP_BONUS = 1500;
    private static final int WEEKLY_ALL_DONE_GOLD_BONUS = 800;
    public static final int REROLLS_PER_SEASON = 3;

    public static ArrayList<Task> tasks = new ArrayList<>();
    public static ArrayList<Task> weeklyTasks = new ArrayList<>();
    public static int rerollsLeft = REROLLS_PER_SEASON;
    private static boolean allBonusClaimed = false;
    private static boolean weeklyBonusClaimed = false;
    private static String weeklyKey = null;

    private static long[] baseTargets( Type type ){
        switch (type){
            case REACH_DEPTH:    return new long[]{ 10, 18, 25 };
            case SLAY_ENEMIES:   return new long[]{ 150, 500, 1500 };
            case COMPLETE_RUNS:  return new long[]{ 2, 5, 10 };
            case DRINK_POTIONS:  return new long[]{ 10, 30, 80 };
            case READ_SCROLLS:   return new long[]{ 10, 30, 80 };
            case COLLECT_GOLD:   return new long[]{ 50000, 300000, 1500000 };
            case DIE_TIMES:      return new long[]{ 1, 3, 6 };
            case IDENTIFY_ITEMS: return new long[]{ 10, 40, 100 };
            case KILL_BOSSES:    return new long[]{ 1, 4, 10 };
            case EAT_FOOD:       return new long[]{ 5, 15, 40 };
            case USE_WANDS:      return new long[]{ 10, 40, 100 };
            case OPEN_CHESTS:    return new long[]{ 3, 10, 25 };
            case CAST_SPELLS:    return new long[]{ 3, 12, 30 };
            case THROW_BOMBS:    return new long[]{ 3, 10, 25 };
            default:             return new long[]{ 1, 1, 1 };
        }
    }

    private static BigInteger targetFor( Type type, int tier, boolean weekly ){
        double v = baseTargets( type )[tier];
        if (type != Type.REACH_DEPTH) v *= 0.85 + Math.random() * 0.3;
        if (weekly) v *= 0.5;
        return BigInteger.valueOf( Math.max( 1L, Math.round( v ) ) );
    }

    private static ArrayList<Type> themedTypes(){
        ArrayList<Type> list = new ArrayList<>();
        switch (BattlePass.theme()){
            case FORTUNE:  list.add( Type.COLLECT_GOLD ); break;
            case CARNAGE:  list.add( Type.SLAY_ENEMIES ); list.add( Type.KILL_BOSSES ); break;
            case DEPTHS:   list.add( Type.REACH_DEPTH ); break;
            case ALCHEMY:  list.add( Type.DRINK_POTIONS ); list.add( Type.READ_SCROLLS ); list.add( Type.IDENTIFY_ITEMS ); break;
            case ARCANE:   list.add( Type.USE_WANDS ); list.add( Type.CAST_SPELLS ); break;
            case SURVIVAL: list.add( Type.EAT_FOOD ); list.add( Type.OPEN_CHESTS ); break;
        }
        return list;
    }

    private static Type pickType( EnumSet<Type> avoid ){
        ArrayList<Type> pool = new ArrayList<>();
        ArrayList<Type> themed = themedTypes();
        for (Type t : Type.values()){
            if (avoid.contains( t )) continue;
            pool.add( t );
            if (themed.contains( t )) pool.add( t );
        }
        if (pool.isEmpty()) return null;
        Collections.shuffle( pool );
        return pool.get( 0 );
    }

    private static EnumSet<Type> usedTypes( ArrayList<Task> list ){
        EnumSet<Type> used = EnumSet.noneOf( Type.class );
        for (Task t : list) used.add( t.type );
        return used;
    }

    private static void fill( ArrayList<Task> list, int[] tiers, boolean weekly ){
        for (int tier : tiers){
            Type type = pickType( usedTypes( list ) );
            if (type == null) break;
            list.add( new Task( type, tier, weekly, targetFor( type, tier, weekly ) ) );
        }
    }

    public static void rollForNewSeason(){
        tasks = new ArrayList<>();
        allBonusClaimed = false;
        rerollsLeft = REROLLS_PER_SEASON;
        fill( tasks, new int[]{ EASY, EASY, EASY, MEDIUM, MEDIUM, HARD }, false );
    }

    private static String currentWeekKey(){
        Calendar c = Calendar.getInstance();
        return c.get( Calendar.YEAR ) + "-W" + c.get( Calendar.WEEK_OF_YEAR );
    }

    public static void rollWeekly(){
        weeklyTasks = new ArrayList<>();
        weeklyBonusClaimed = false;
        weeklyKey = currentWeekKey();
        fill( weeklyTasks, new int[]{ EASY, EASY, MEDIUM }, true );
    }

    public static void checkWeek(){
        if (!currentWeekKey().equals( weeklyKey )){
            rollWeekly();
            BattlePass.saveGlobal();
        }
    }

    private static void ready( Task t ){
        t.completed = true;
        GLog.p( Messages.get( SeasonalTasks.class, "task_ready", t.description() ) );
    }

    private static void progress( Type type, BigInteger amount ){
        Achievements.onSeasonal( type, amount );
        for (int pass = 0; pass < 2; pass++){
            for (Task t : pass == 0 ? tasks : weeklyTasks){
                if (t.type != type || t.completed) continue;
                t.progress = t.target.min( t.progress.add( amount ) );
                if (t.progress.compareTo( t.target ) >= 0) ready( t );
            }
        }
    }

    public static boolean claim( Task t ){
        if (t == null || !t.completed || t.claimed) return false;
        t.claimed = true;
        BattlePass.totalXP += t.xpReward();
        Dungeon.gold = Dungeon.gold.add( BigInteger.valueOf( t.goldReward() ) );
        checkAllClaimed();
        BattlePass.saveGlobal();
        return true;
    }

    public static int claimAll(){
        int count = 0;
        for (Task t : new ArrayList<>( tasks )) if (claim( t )) count++;
        for (Task t : new ArrayList<>( weeklyTasks )) if (claim( t )) count++;
        return count;
    }

    public static int claimableCount(){
        int count = 0;
        for (Task t : tasks) if (t.completed && !t.claimed) count++;
        for (Task t : weeklyTasks) if (t.completed && !t.claimed) count++;
        return count;
    }

    private static boolean allClaimed( ArrayList<Task> list ){
        if (list.isEmpty()) return false;
        for (Task t : list) if (!t.claimed) return false;
        return true;
    }

    private static void checkAllClaimed(){
        if (!allBonusClaimed && allClaimed( tasks )){
            allBonusClaimed = true;
            BattlePass.totalXP += ALL_DONE_XP_BONUS;
            Dungeon.gold = Dungeon.gold.add( BigInteger.valueOf( ALL_DONE_GOLD_BONUS ) );
            GLog.p( Messages.get( SeasonalTasks.class, "all_done", ALL_DONE_XP_BONUS, ALL_DONE_GOLD_BONUS ) );
        }
        if (!weeklyBonusClaimed && allClaimed( weeklyTasks )){
            weeklyBonusClaimed = true;
            BattlePass.totalXP += WEEKLY_ALL_DONE_XP_BONUS;
            Dungeon.gold = Dungeon.gold.add( BigInteger.valueOf( WEEKLY_ALL_DONE_GOLD_BONUS ) );
            GLog.p( Messages.get( SeasonalTasks.class, "weekly_all_done", WEEKLY_ALL_DONE_XP_BONUS, WEEKLY_ALL_DONE_GOLD_BONUS ) );
        }
    }

    public static boolean canReroll( Task t ){
        return t != null && rerollsLeft > 0 && !t.completed && !t.claimed
                && (tasks.contains( t ) || weeklyTasks.contains( t ));
    }

    public static boolean reroll( Task t ){
        if (!canReroll( t )) return false;
        EnumSet<Type> avoid = usedTypes( tasks );
        avoid.addAll( usedTypes( weeklyTasks ) );
        Type type = pickType( avoid );
        if (type == null) return false;
        ArrayList<Task> list = t.weekly ? weeklyTasks : tasks;
        list.set( list.indexOf( t ), new Task( type, t.tier, t.weekly, targetFor( type, t.tier, t.weekly ) ) );
        rerollsLeft--;
        BattlePass.saveGlobal();
        return true;
    }

    public static void onDepthReached( int depth ){
        Achievements.onDepth( depth );
        BigInteger d = BigInteger.valueOf( depth );
        for (int pass = 0; pass < 2; pass++){
            for (Task t : pass == 0 ? tasks : weeklyTasks){
                if (t.type == Type.REACH_DEPTH && !t.completed && d.compareTo( t.target ) >= 0){
                    t.progress = t.target;
                    ready( t );
                }
            }
        }
    }

    public static void onRunCompleted(){ progress( Type.COMPLETE_RUNS, BigInteger.ONE ); }
    public static void onEnemySlain(){ progress( Type.SLAY_ENEMIES, BigInteger.ONE ); }
    public static void onBossSlain(){ progress( Type.KILL_BOSSES, BigInteger.ONE ); }
    public static void onPotionDrunk(){ progress( Type.DRINK_POTIONS, BigInteger.ONE ); }
    public static void onScrollRead(){ progress( Type.READ_SCROLLS, BigInteger.ONE ); }
    public static void onGoldCollected( BigInteger amount ){ progress( Type.COLLECT_GOLD, amount ); }
    public static void onItemIdentified(){ progress( Type.IDENTIFY_ITEMS, BigInteger.ONE ); }
    public static void onWandUsed(){ progress( Type.USE_WANDS, BigInteger.ONE ); }
    public static void onChestOpened(){ progress( Type.OPEN_CHESTS, BigInteger.ONE ); }

    public static void onConsumableUsed( Item item ){
        if (item instanceof Food) progress( Type.EAT_FOOD, BigInteger.ONE );
        else if (item instanceof Spell) progress( Type.CAST_SPELLS, BigInteger.ONE );
        else if (item instanceof Bomb) progress( Type.THROW_BOMBS, BigInteger.ONE );
    }

    public static void onHeroDied(){
        progress( Type.DIE_TIMES, BigInteger.ONE );
        onRunCompleted();
    }

    private static final String ALL_CLAIMED    = "seasontask_all_claimed";
    private static final String REROLLS        = "seasontask_rerolls";
    private static final String WEEKLY_KEY     = "weeklytask_key";
    private static final String WEEKLY_ALL     = "weeklytask_all_claimed";

    private static void storeList( Bundle bundle, String prefix, ArrayList<Task> list ){
        String[] types = new String[list.size()];
        BigInteger[] targets = Big.newArray( list.size() );
        BigInteger[] progress = Big.newArray( list.size() );
        boolean[] completed = new boolean[list.size()];
        boolean[] claimed = new boolean[list.size()];
        int[] tiers = new int[list.size()];

        for (int i = 0; i < list.size(); i++){
            Task t = list.get( i );
            types[i] = t.type.name();
            targets[i] = t.target;
            progress[i] = t.progress;
            completed[i] = t.completed;
            claimed[i] = t.claimed;
            tiers[i] = t.tier;
        }

        bundle.put( prefix + "types", types );
        Big.putArray( bundle, prefix + "targets", targets );
        Big.putArray( bundle, prefix + "progress", progress );
        bundle.put( prefix + "completed", completed );
        bundle.put( prefix + "claimed", claimed );
        bundle.put( prefix + "tiers", tiers );
    }

    private static ArrayList<Task> restoreList( Bundle bundle, String prefix, boolean weekly ){
        ArrayList<Task> list = new ArrayList<>();
        if (!bundle.contains( prefix + "types" )) return list;
        String[] types = bundle.getStringArray( prefix + "types" );
        if (types == null) types = new String[0];
        BigInteger[] targets = Big.getBigArray( bundle, prefix + "targets" );
        BigInteger[] progress = Big.getBigArray( bundle, prefix + "progress" );
        boolean[] completed = bundle.getBooleanArray( prefix + "completed" );
        boolean[] claimed = bundle.contains( prefix + "claimed" )
                ? bundle.getBooleanArray( prefix + "claimed" ) : new boolean[types.length];
        int[] tiers = bundle.contains( prefix + "tiers" ) ? bundle.getIntArray( prefix + "tiers" ) : new int[types.length];

        for (int i = 0; i < types.length; i++){
            Type type;
            try {
                type = Type.valueOf( types[i] );
            } catch (IllegalArgumentException e){
                continue;
            }
            int tier = i < tiers.length ? Math.max( 0, Math.min( 2, tiers[i] ) ) : 0;
            Task t = new Task( type, tier, weekly, i < targets.length ? targets[i] : BigInteger.ONE );
            t.progress = i < progress.length ? progress[i] : BigInteger.ZERO;
            t.completed = i < completed.length && completed[i];
            t.claimed = i < claimed.length && claimed[i];
            list.add( t );
        }
        return list;
    }

    public static void storeInBundle( Bundle bundle ){
        storeList( bundle, "seasontask_", tasks );
        storeList( bundle, "weeklytask_", weeklyTasks );
        bundle.put( ALL_CLAIMED, allBonusClaimed );
        bundle.put( REROLLS, rerollsLeft );
        bundle.put( WEEKLY_ALL, weeklyBonusClaimed );
        if (weeklyKey != null) bundle.put( WEEKLY_KEY, weeklyKey );
    }

    public static void restoreFromBundle( Bundle bundle ){
        tasks = restoreList( bundle, "seasontask_", false );
        weeklyTasks = restoreList( bundle, "weeklytask_", true );
        allBonusClaimed = bundle.contains( ALL_CLAIMED ) && bundle.getBoolean( ALL_CLAIMED );
        rerollsLeft = bundle.contains( REROLLS ) ? bundle.getInt( REROLLS ) : REROLLS_PER_SEASON;
        weeklyBonusClaimed = bundle.contains( WEEKLY_ALL ) && bundle.getBoolean( WEEKLY_ALL );
        weeklyKey = bundle.contains( WEEKLY_KEY ) ? bundle.getString( WEEKLY_KEY ) : null;
    }
}