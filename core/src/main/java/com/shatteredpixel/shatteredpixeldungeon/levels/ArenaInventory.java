package com.shatteredpixel.shatteredpixeldungeon.levels;

import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.TicketToWaveArena;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Barricade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class ArenaInventory {

    private static Bundle stashedBelongings = null;
    private static Bundle savedQuickslot = null;
    private static boolean active = false;
    private static Hero stashOwner = null;
    private static BigInteger goldAtEntry = BigInteger.ZERO;
    private static long runId = 0L;

    public static int depth;
    public static int branch;
    public static int pos;

    public static boolean isActive(){
        return active;
    }

    public static boolean hasStash(){
        ensureLoaded();
        return active && stashedBelongings != null;
    }

    public static long runId(){
        ensureLoaded();
        return active ? runId : 0L;
    }

    public static BigInteger goldAtEntry(){
        ensureLoaded();
        return goldAtEntry;
    }

    private static String file() {
        return "arena_inventory_" + GamesInProgress.curSlot + ".dat";
    }

    private static void persist() {
        try {
            Bundle b = new Bundle();
            b.put( "seed", Dungeon.seed );
            b.put( "depth", depth );
            b.put( "branch", branch );
            b.put( "pos", pos );
            b.put( "gold", goldAtEntry.toString() );
            b.put( "run", runId );
            b.put( "belongings", stashedBelongings );
            b.put( "quickslot", savedQuickslot );
            FileUtils.bundleToFile( file(), b );
        } catch (IOException e) {
            Game.reportException( e );
        }
    }

    private static void clearFile() {
        try {
            if (FileUtils.fileExists( file() )) FileUtils.deleteFile( file() );
        } catch (Exception ignored) {
        }
    }

    private static void clearMemory(){
        stashedBelongings = null;
        savedQuickslot = null;
        stashOwner = null;
        active = false;
        goldAtEntry = BigInteger.ZERO;
        runId = 0L;
    }

    public static void ensureLoaded() {
        Hero hero = Dungeon.hero;
        if (active && stashedBelongings != null && stashOwner == hero) return;
        clearMemory();
        try {
            if (!FileUtils.fileExists( file() )) return;
            Bundle b = FileUtils.bundleFromFile( file() );
            if (b.getLong( "seed" ) != Dungeon.seed) {
                clearFile();
                return;
            }
            stashedBelongings = b.getBundle( "belongings" );
            savedQuickslot = b.getBundle( "quickslot" );
            depth = b.getInt( "depth" );
            branch = b.getInt( "branch" );
            pos = b.getInt( "pos" );
            runId = b.contains( "run" ) ? b.getLong( "run" ) : 0L;
            String g = b.contains( "gold" ) ? b.getString( "gold" ) : "";
            goldAtEntry = g.isEmpty() ? Dungeon.gold : new BigInteger( g );
            stashOwner = hero;
            active = true;
        } catch (Exception e) {
            clearMemory();
            Game.reportException( e );
        }
    }

    public static void stashAndStart( Hero hero, int fromDepth, int fromBranch, int fromPos ){
        ensureLoaded();
        if (active && stashedBelongings != null) {
            restore( hero, true, false );
        }

        Bundle b = new Bundle();
        hero.belongings.storeInBundle( b );

        Bundle bq = new Bundle();
        Dungeon.quickslot.storePlaceholders( bq );

        stashedBelongings = b;
        savedQuickslot = bq;
        stashOwner = hero;
        active = true;
        depth = fromDepth;
        branch = fromBranch;
        pos = fromPos;
        goldAtEntry = Dungeon.gold;
        runId = System.currentTimeMillis() ^ (ThreadLocalRandom.current().nextLong() & 0xFFFFFFL);
        if (runId == 0L) runId = 1L;
        persist();

        forceUnequipAll( hero );
        wipe( hero );

        Dungeon.quickslot.reset();
        QuickSlotButton.reset();
        giveStarterKit( hero );

        GLog.w( Messages.get( ArenaInventory.class, "stashed" ) );
    }

    private static void wipe( Hero hero ){
        hero.belongings.backpack.clear();
        hero.belongings.weapon = null;
        hero.belongings.armor = null;
        hero.belongings.secondWep = null;
        hero.belongings.rings = new ArrayList<>();
        hero.belongings.artifacts = new ArrayList<>();
        hero.belongings.miscs = new ArrayList<>();
    }

    private static void giveStarterKit( Hero hero ){
        Dagger dagger = new Dagger();
        dagger.identify();
        hero.belongings.weapon = dagger;
        dagger.activate( hero );

        ClothArmor armor = new ClothArmor();
        armor.identify();
        hero.belongings.armor = armor;
        armor.activate( hero );

        new Barricade().quantity(BigInteger.valueOf(2)).collect();
        new SmallRation().collect();
        new TicketToWaveArena().collect();

        EtherealChains.WaveEternalChains chains = new EtherealChains.WaveEternalChains();
        chains.collect();
        chains.identify();
        Dungeon.quickslot.setSlot(0, chains);
    }

    public static boolean restoreAndMerge( Hero hero ){
        return restore( hero, true, true );
    }

    public static boolean restoreForDeath( Hero hero ){
        return restore( hero, false, true );
    }

    private static boolean restore( Hero hero, boolean merge, boolean announce ){
        ensureLoaded();
        if (!active || stashedBelongings == null) return false;

        EtherealChains.WaveEternalChains chains = hero.belongings.getItem(EtherealChains.WaveEternalChains.class);
        if (chains != null) chains.detach(hero.belongings.backpack);
        Buff.detach( hero, WaveArenaLevel.WaveCountdown.class );

        ArrayList<Item> earned = new ArrayList<>( hero.belongings.backpack.items );
        if (hero.belongings.weapon != null)    earned.add( hero.belongings.weapon );
        if (hero.belongings.armor != null)     earned.add( hero.belongings.armor );
        if (hero.belongings.secondWep != null) earned.add( hero.belongings.secondWep );
        earned.addAll( hero.belongings.rings );
        earned.addAll( hero.belongings.artifacts );
        earned.addAll( hero.belongings.miscs );
        earned.removeAll( java.util.Collections.singleton( null ) );

        forceUnequipAll( hero );
        wipe( hero );

        hero.belongings.restoreFromBundle( stashedBelongings );

        Dungeon.quickslot.reset();
        Dungeon.quickslot.restorePlaceholders( savedQuickslot );
        QuickSlotButton.reset();

        if (merge) {
            removeKit( earned, Dagger.class, 1 );
            removeKit( earned, ClothArmor.class, 1 );
            removeKit( earned, Barricade.class, 2 );
            removeKit( earned, SmallRation.class, 1 );
            removeAll( earned, TicketToWaveArena.class );
            removeAll( earned, EtherealChains.WaveEternalChains.class );

            for (Item item : earned) {
                if (!item.collect( hero.belongings.backpack )) {
                    hero.belongings.backpack.items.add( item );
                }
            }
        } else {
            Dungeon.gold = goldAtEntry;
        }

        clearMemory();
        clearFile();

        if (announce) {
            GLog.p( Messages.get( ArenaInventory.class, merge ? "restored" : "restored_death" ) );
        }
        return true;
    }

    private static void removeAll( ArrayList<Item> earned, Class<?> cls ){
        for (int i = earned.size() - 1; i >= 0; i--) {
            if (earned.get( i ).getClass() == cls) earned.remove( i );
        }
    }

    private static void removeKit( ArrayList<Item> earned, Class<?> cls, int count ){
        while (count > 0) {
            Item weakest = null;
            for (Item item : earned) {
                if (item.getClass() != cls) continue;
                if (weakest == null || item.level().compareTo( weakest.level() ) < 0) weakest = item;
            }
            if (weakest == null) return;
            BigInteger have = weakest.quantity();
            if (have.compareTo( BigInteger.valueOf( count ) ) > 0) {
                weakest.quantity( have.subtract( BigInteger.valueOf( count ) ) );
                return;
            }
            count -= have.intValue();
            earned.remove( weakest );
        }
    }

    private static void forceUnequipAll( Hero hero ){
        boolean addedImmunity = hero.buff( MagicImmune.class ) == null;
        MagicImmune immune = addedImmunity ? Buff.affect( hero, MagicImmune.class, 1f ) : null;

        if (hero.belongings.weapon != null)    hero.belongings.weapon.doUnequip( hero, false, false );
        if (hero.belongings.armor != null)     hero.belongings.armor.doUnequip( hero, false, false );
        if (hero.belongings.secondWep != null) hero.belongings.secondWep.doUnequip( hero, false, false );

        for (Ring ring : new ArrayList<>( hero.belongings.rings )) {
            if (ring != null) ring.doUnequip( hero, false, false );
        }
        for (Artifact art : new ArrayList<>( hero.belongings.artifacts )) {
            if (art != null) art.doUnequip( hero, false, false );
        }
        for (KindofMisc misc : new ArrayList<>( hero.belongings.miscs )) {
            if (misc != null) misc.doUnequip( hero, false, false );
        }

        if (addedImmunity && immune != null) immune.detach();
    }

    public static void reset(){
        clearMemory();
        clearFile();
    }
}