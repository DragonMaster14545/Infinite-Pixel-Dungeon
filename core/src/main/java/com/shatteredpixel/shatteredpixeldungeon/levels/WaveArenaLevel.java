/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2019 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.levels;


import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Achievements;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.BattlePass;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.MonthlyRun;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ArenaKeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.emblem.CommonEmblem;
import com.shatteredpixel.shatteredpixeldungeon.items.emblem.EpicEmblem;
import com.shatteredpixel.shatteredpixeldungeon.items.emblem.RareEmblem;
import com.shatteredpixel.shatteredpixeldungeon.items.emblem.UncommonEmblem;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Javelin;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.WaveBanner;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.Collections;

public class WaveArenaLevel extends Level {

    {
        color1 = 0x534f3e;
        color2 = 0xb9d661;
    }

    public static volatile int hudMode = 2;
    public static volatile int hudWave = 0;
    public static volatile int hudLeft = 0;
    public static volatile int hudCount = 0;
    public static volatile int hudBest = 0;
    public static volatile boolean hudBoss = false;

    private static boolean suppressLoot = false;

    private static final int SIZE = 39;
    private static final int CX = 19;
    private static final int CY = 19;

    private static final float WAVE_INTERMISSION = 8f;
    private static final int STRAGGLER_TURNS = 120;
    private static final int TIMEOUT_TURNS = 500;
    private static final int BOSS_EVERY = 10;
    private static final int ELITE_FROM = 15;

    private static final int[][] STAPLE_SLOTS = { {-4,-4}, {-2,-4}, {2,-4}, {4,-4} };
    private static final int[][] GEAR_SLOTS = { {-4,4}, {-2,4}, {0,4}, {2,4}, {4,4}, {-2,2}, {2,2} };
    private static final int[][] UTILITY_SLOTS = { {-4,-2}, {-4,0}, {-4,2}, {-2,-2}, {-2,0}, {0,-4}, {0,-2} };
    private static final int[][] SPECIAL_SLOTS = { {0,2}, {2,-2}, {2,0}, {4,-2}, {4,0}, {4,2} };

    private int[] gates = new int[4];
    private int keeperCell = -1;
    private int waveNumber = 0;
    private boolean waveActive = false;
    private int waveTimer = 0;
    private int announcedRemaining = -1;
    private boolean bossWave = false;
    private boolean callRequested = false;
    private boolean finished = false;
    private boolean ejecting = false;
    private long runId = 0L;

    private WaveRespawner waveSpawner;

    @Override
    public void playLevelMusic() {
        Music.INSTANCE.play(Assets.Music.ARENA, true);
    }

    @Override
    public String tilesTex() {
        return Assets.Environment.TILES_ARENA;
    }

    @Override
    public String waterTex() {
        return Assets.Environment.WATER_ARENA;
    }

    private static final String GATES = "gates";
    private static final String KEEPER = "keeper";
    private static final String WAVE_NUM = "wave_number";
    private static final String WAVE_ACTIVE = "wave_active";
    private static final String WAVE_TIMER = "wave_timer";
    private static final String BOSS_WAVE = "boss_wave";
    private static final String FINISHED = "finished";
    private static final String RUN_ID = "run_id";

    @Override
    public void storeInBundle( Bundle bundle ) {
        super.storeInBundle( bundle );
        bundle.put( GATES, gates );
        bundle.put( KEEPER, keeperCell );
        bundle.put( WAVE_NUM, waveNumber );
        bundle.put( WAVE_ACTIVE, waveActive );
        bundle.put( WAVE_TIMER, waveTimer );
        bundle.put( BOSS_WAVE, bossWave );
        bundle.put( FINISHED, finished );
        bundle.put( RUN_ID, runId );
    }

    @Override
    public void restoreFromBundle( Bundle bundle ) {
        super.restoreFromBundle( bundle );
        gates = bundle.contains( GATES ) ? bundle.getIntArray( GATES ) : new int[4];
        keeperCell = bundle.contains( KEEPER ) ? bundle.getInt( KEEPER ) : -1;
        waveNumber = bundle.contains( WAVE_NUM ) ? bundle.getInt( WAVE_NUM ) : 0;
        waveActive = bundle.contains( WAVE_ACTIVE ) && bundle.getBoolean( WAVE_ACTIVE );
        waveTimer = bundle.contains( WAVE_TIMER ) ? bundle.getInt( WAVE_TIMER ) : 0;
        bossWave = bundle.contains( BOSS_WAVE ) && bundle.getBoolean( BOSS_WAVE );
        finished = bundle.contains( FINISHED ) && bundle.getBoolean( FINISHED );
        runId = bundle.contains( RUN_ID ) ? bundle.getLong( RUN_ID ) : 0L;

        long current = ArenaInventory.runId();
        if (current != 0L && current != runId) {
            resetRun();
            runId = current;
        }
    }

    private int cell( int x, int y ) {
        return x + y * width();
    }

    private int slotCell( int[] offset ) {
        return cell( CX + offset[0], CY + offset[1] );
    }

    @Override
    protected boolean build() {
        feeling = Feeling.NONE;
        setSize( SIZE, SIZE );

        Rect space = new Rect();
        space.set( 2, 2, SIZE - 2, SIZE - 2 );
        Painter.fillEllipse( this, space, Terrain.EMPTY );

        Painter.fill( this, CX - 5, CY - 5, 11, 11, Terrain.EMPTY_SP );

        int[][] dirs = { {0,-1}, {1,0}, {0,1}, {-1,0} };
        for (int i = 0; i < 4; i++) {
            int x = CX;
            int y = CY;
            while (map[cell( x + dirs[i][0], y + dirs[i][1] )] != Terrain.WALL) {
                x += dirs[i][0];
                y += dirs[i][1];
            }
            gates[i] = cell( x, y );
        }

        int[][] pillars = { {-9,-9}, {9,-9}, {-9,9}, {9,9}, {-12,0}, {12,0}, {0,-12}, {0,12} };
        for (int[] p : pillars) {
            int c = cell( CX + p[0], CY + p[1] );
            if (map[c] == Terrain.EMPTY) map[c] = Terrain.WALL;
        }

        for (int i = width() + 1; i < length() - width(); i++) {
            if (map[i] == Terrain.EMPTY && Random.Int( 7 ) == 0) {
                map[i] = Terrain.EMPTY_DECO;
            }
        }
        for (int i = 0; i < length() - width(); i++) {
            if (map[i] == Terrain.WALL
                    && DungeonTileSheet.floorTile( map[i + width()] )
                    && Random.Int( 3 ) == 0) {
                map[i] = Terrain.WALL_DECO;
            }
        }

        for (int g : gates) {
            map[g] = Terrain.EMBERS;
        }

        int entrance = cell( CX, CY );
        map[entrance] = Terrain.PEDESTAL;
        transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );
        keeperCell = cell( CX + 1, CY );

        runId = ArenaInventory.runId();
        return true;
    }

    @Override
    protected void createMobs() {
        spawnKeeper();
    }

    private void spawnKeeper() {
        ArenaKeeper keeper = new ArenaKeeper();
        keeper.pos = keeperCell;
        mobs.add( keeper );
    }

    @Override
    public Mob createMob() {
        return null;
    }

    @Override
    protected void createItems() {
        restock( 1 );
    }

    private void resetRun() {
        waveNumber = 0;
        waveActive = false;
        waveTimer = 0;
        announcedRemaining = -1;
        bossWave = false;
        callRequested = false;
        finished = false;
        ejecting = false;
        heaps = new com.watabou.utils.SparseArray<>();
        mobs.clear();
        spawnKeeper();
        restock( 1 );
    }

    @Override
    public MobSpawner spawner() {
        return new WaveRespawner();
    }

    @Override
    public Actor addRespawner() {
        waveSpawner = new WaveRespawner();
        Actor.add( waveSpawner );
        return waveSpawner;
    }

    @Override
    public boolean activateTransition( Hero hero, LevelTransition transition ) {
        GLog.i( Messages.get( WaveArenaLevel.class, "ticket_hint" ) );
        return false;
    }

    public static class WaveMob extends Buff {

        public float damage = 1f;
        public float loot = 1f;
        public boolean boss = false;

        private static final String DAMAGE = "damage";
        private static final String LOOT = "loot";
        private static final String BOSS = "boss";

        @Override
        public void storeInBundle( Bundle bundle ) {
            super.storeInBundle( bundle );
            bundle.put( DAMAGE, damage );
            bundle.put( LOOT, loot );
            bundle.put( BOSS, boss );
        }

        @Override
        public void restoreFromBundle( Bundle bundle ) {
            super.restoreFromBundle( bundle );
            damage = bundle.contains( DAMAGE ) ? bundle.getFloat( DAMAGE ) : 1f;
            loot = bundle.contains( LOOT ) ? bundle.getFloat( LOOT ) : 1f;
            boss = bundle.contains( BOSS ) && bundle.getBoolean( BOSS );
        }
    }

    public static class WaveCountdown extends CounterBuff {}

    public boolean waveActive() {
        return waveActive;
    }

    public int clearedWaves() {
        return waveActive ? Math.max( 0, waveNumber - 1 ) : waveNumber;
    }

    public boolean canCall() {
        return !waveActive && !callRequested && !finished && Dungeon.hero != null && Dungeon.hero.isAlive();
    }

    public void callWave() {
        if (canCall()) callRequested = true;
    }

    private static float needed( int wave ) {
        return WAVE_INTERMISSION + Math.min( 12, wave / 2 );
    }

    private BigInteger waveGold( int wave ) {
        BigInteger base = new Gold().random().quantity();
        BigInteger r = base.multiply( BigInteger.valueOf( 1 + wave / 5 ) );
        if (wave % BOSS_EVERY == 0) r = r.multiply( BigInteger.valueOf( 3 ) );
        return r;
    }

    private void updateHud( int left ) {
        hudBest = WaveRecord.best();
        hudWave = waveNumber;
        hudBoss = waveActive && bossWave;
        if (waveActive) {
            hudMode = 0;
            hudLeft = left;
        } else {
            hudMode = waveNumber == 0 ? 2 : 1;
            Hero hero = Dungeon.hero;
            WaveCountdown cd = hero == null ? null : hero.buff( WaveCountdown.class );
            float n = needed( waveNumber );
            hudCount = Math.max( 0, (int) Math.ceil( n - (cd == null ? 0f : cd.count()) ) );
        }
    }

    private void startNextWave() {
        waveNumber++;
        waveActive = true;
        waveTimer = 0;
        announcedRemaining = -1;
        bossWave = waveNumber % BOSS_EVERY == 0;

        int size = Math.min( 60, 2 + waveNumber / 3 );
        ArrayList<Class<? extends Mob>> pool = MobSpawner.getWavedMobRotation( waveNumber );
        int gateStart = Random.Int( 4 );
        int spawned = 0;
        boolean bossPlaced = false;

        for (int i = 0; i < size; i++) {
            Mob mob = makeMob( pool, i );
            if (mob == null) continue;

            int spawnCell = spawnCellNear( gates[(gateStart + i) % 4], mob );
            if (spawnCell == -1) continue;

            mob.state = mob.WANDERING;
            mob.pos = spawnCell;
            GameScene.add( mob );

            boolean isBoss = bossWave && !bossPlaced;
            if (isBoss) bossPlaced = true;
            scaleMob( mob, waveNumber, isBoss );

            mob.beckon( Dungeon.hero.pos );
            mob.aggro( Dungeon.hero );
            spawned++;
        }

        if (spawned > 0) {
            GLog.w( Messages.get( WaveArenaLevel.class, bossWave ? "wave_boss" : "wave_incoming", waveNumber ) );
        } else {
            waveActive = false;
            waveNumber--;
            bossWave = false;
        }
    }

    private Mob makeMob( ArrayList<Class<? extends Mob>> pool, int index ) {
        if (pool == null || pool.isEmpty()) return null;
        Mob m = Reflection.newInstance( pool.get( index % pool.size() ) );
        if (m == null) return null;
        if (Dungeon.weekly) {
            m.HP = m.HT = m.HT.multiply( BigInteger.valueOf( 2 ) );
        }
        MonthlyRun.scale( m );
        return m;
    }

    private int spawnCellNear( int gate, Mob mob ) {
        int gx = gate % width();
        int gy = gate / width();
        for (int r = 0; r <= 6; r++) {
            ArrayList<Integer> ring = new ArrayList<>();
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    if (Math.max( Math.abs( dx ), Math.abs( dy ) ) != r) continue;
                    int x = gx + dx;
                    int y = gy + dy;
                    if (x < 1 || y < 1 || x >= width() - 1 || y >= height() - 1) continue;
                    int c = cell( x, y );
                    if (!passable[c] || Actor.findChar( c ) != null) continue;
                    if (Dungeon.hero != null && c == Dungeon.hero.pos) continue;
                    if (Char.hasProp( mob, Char.Property.LARGE ) && !openSpace[c]) continue;
                    ring.add( c );
                }
            }
            if (!ring.isEmpty()) return Random.element( ring );
        }
        return -1;
    }

    private static final ArrayList<Class<? extends ChampionEnemy>> AFFIXES = new ArrayList<>();
    static {
        AFFIXES.add( ChampionEnemy.Blazing.class );
        AFFIXES.add( ChampionEnemy.Projecting.class );
        AFFIXES.add( ChampionEnemy.AntiMagic.class );
        AFFIXES.add( ChampionEnemy.Giant.class );
        AFFIXES.add( ChampionEnemy.Blessed.class );
        AFFIXES.add( ChampionEnemy.Growing.class );
        AFFIXES.add( ChampionEnemy.Tanky.class );
        AFFIXES.add( ChampionEnemy.Speedy.class );
        AFFIXES.add( ChampionEnemy.Blunt.class );
        AFFIXES.add( ChampionEnemy.Frozen.class );
    }

    private static void scaleMob( Mob mob, int wave, boolean boss ) {
        long hp = 100 + 8L * wave;
        mob.HT = mob.HT.multiply( BigInteger.valueOf( hp ) ).divide( BigInteger.valueOf( 100 ) );
        if (boss) mob.HT = mob.HT.multiply( BigInteger.valueOf( 6 ) );
        mob.HP = mob.HT;

        WaveMob wm = Buff.affect( mob, WaveMob.class );
        wm.damage = 1f + 0.04f * wave;
        wm.loot = 1f;

        int affixes = 0;
        if (boss) {
            wm.boss = true;
            wm.damage *= 1.5f;
            wm.loot = 3f;
            affixes = 3;
        } else if (wave >= ELITE_FROM && Random.Float() < Math.min( 0.5f, 0.10f + 0.01f * ( wave - ELITE_FROM ) )) {
            wm.damage *= 1.15f;
            wm.loot = 2f;
            affixes = 1;
        }

        if (affixes > 0) {
            ArrayList<Class<? extends ChampionEnemy>> pick = new ArrayList<>( AFFIXES );
            Collections.shuffle( pick, new java.util.Random( Random.Long() ) );
            for (int i = 0; i < affixes && i < pick.size(); i++) {
                Buff.affect( mob, pick.get( i ) );
            }
        }

        if (boss) BossHealthBar.assignBoss( mob );
    }

    public static BigInteger scaleIncoming( Char c, BigInteger dmg, Object src ) {
        if (dmg == null || c == null || c != Dungeon.hero || Dungeon.branch != Dungeon.BRANCH_WAVE_ARENA) return dmg;
        if (!(Dungeon.level instanceof WaveArenaLevel) || src == null || src instanceof Hunger) return dmg;

        float factor = 1f;
        if (src instanceof Mob) {
            WaveMob wm = ((Mob) src).buff( WaveMob.class );
            if (wm == null) return dmg;
            factor = wm.damage;
        } else if (src instanceof Char) {
            return dmg;
        } else {
            Class<?> k = src instanceof Class ? (Class<?>) src : src.getClass();
            Class<?> outer = k.getEnclosingClass();
            if (outer == null || !Mob.class.isAssignableFrom( outer )) return dmg;
            factor = 1f + 0.04f * ((WaveArenaLevel) Dungeon.level).waveNumber;
        }
        if (factor == 1f) return dmg;
        return Big.trunc( Big.dec( dmg ).multiply( Big.dec( factor ) ) );
    }

    public static void rollLoot( Mob mob ) {
        if (suppressLoot || !(Dungeon.level instanceof WaveArenaLevel)) return;
        WaveArenaLevel level = (WaveArenaLevel) Dungeon.level;
        WaveMob wm = mob.buff( WaveMob.class );
        if (wm == null) return;
        int wave = level.waveNumber;

        if (wm.boss) {
            level.dropAt( level.consumableDrop( wave ), mob.pos );
            level.dropAt( level.consumableDrop( wave ), mob.pos );
            level.dropAt( level.gearDrop( wave, 3 ), mob.pos );
            return;
        }

        float chance = ( 0.10f + Math.min( 0.15f, wave * 0.003f ) ) * wm.loot;
        if (Random.Float() >= chance) return;
        if (Random.Float() < 0.15f) {
            level.dropAt( level.gearDrop( wave, 0 ), mob.pos );
        } else {
            level.dropAt( level.consumableDrop( wave ), mob.pos );
        }
    }

    private void dropAt( Item item, int cell ) {
        if (item == null) return;
        int target = cell;
        if (!passable[target] || heaps.get( target ) != null) {
            for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
                int c = cell + n;
                if (c >= 0 && c < length() && passable[c] && heaps.get( c ) == null) {
                    target = c;
                    break;
                }
            }
        }
        Heap h = drop( item, target );
        if (h != null && h.sprite != null) h.sprite.drop();
    }

    private Item consumableDrop( int wave ) {
        Generator.Category[] cats = {
                Generator.Category.POTION, Generator.Category.POTION, Generator.Category.SCROLL,
                Generator.Category.SCROLL, Generator.Category.FOOD, Generator.Category.STONE
        };
        Item it;
        if (Random.Int( 5 ) == 0) {
            it = Generator.randomMissile( Math.min( 4, wave / 10 ) );
            it.quantity( BigInteger.valueOf( Random.IntRange( 3, 8 ) ) );
        } else {
            it = Generator.random( Random.oneOf( cats ) );
        }
        if (it != null) it.cursed = false;
        return it;
    }

    private Item gearDrop( int wave, int bonusLevels ) {
        int floorSet = Math.min( 4, wave / 10 );
        Item it;
        switch (Random.Int( 4 )) {
            case 0:
                it = Generator.randomArmor( floorSet );
                break;
            case 1:
                it = Generator.random( Generator.Category.WAND );
                break;
            case 2:
                it = Generator.random( Generator.Category.RING );
                break;
            default:
                it = Generator.randomWeapon( floorSet );
                break;
        }
        return it == null ? null : prep( it, wave / 2 + bonusLevels );
    }

    private static Item prep( Item item, int lv ) {
        item.cursed = false;
        if (item instanceof Weapon) ((Weapon) item).enchant( null );
        if (item instanceof Armor) ((Armor) item).inscribe( null );
        if (lv > 0 && item.isUpgradable()) {
            item.level( BigInteger.ZERO );
            item = item.upgrade( BigInteger.valueOf( lv ) );
        }
        item.identify( false );
        return item;
    }

    private Heap putForSale( Item item, int[][] slots ) {
        for (int[] s : slots) {
            int c = slotCell( s );
            if (heaps.get( c ) == null) {
                Heap h = drop( item, c );
                h.type = Heap.Type.FOR_SALE;
                if (h.sprite != null) h.sprite.view( h ).place( h.pos );
                return h;
            }
        }
        return null;
    }

    private void clearGroup( int[][] slots ) {
        for (int[] s : slots) {
            Heap h = heaps.get( slotCell( s ) );
            if (h != null) h.destroy();
        }
    }

    private void addStack( Item proto, int add, int cap, int[][] slots ) {
        for (int[] s : slots) {
            Heap h = heaps.get( slotCell( s ) );
            if (h != null && h.type == Heap.Type.FOR_SALE && h.peek() != null && h.peek().getClass() == proto.getClass()) {
                Item stocked = h.peek();
                BigInteger limit = BigInteger.valueOf( cap );
                if (stocked.quantity().compareTo( limit ) < 0) {
                    stocked.quantity( stocked.quantity().add( BigInteger.valueOf( add ) ).min( limit ) );
                }
                return;
            }
        }
        proto.quantity( BigInteger.valueOf( add ) );
        putForSale( proto, slots );
    }

    private void restock( int next ) {
        boolean first = next <= 1;
        addStack( new PotionOfHealing(), first ? 3 : 1 + next / 15, 6, STAPLE_SLOTS );
        addStack( new SmallRation(), first ? 4 : 2, 8, STAPLE_SLOTS );
        addStack( new Javelin(), first ? 8 : 4, 16, STAPLE_SLOTS );
        if (first || next % 2 == 1) addStack( new Bomb(), first ? 2 : 1, 4, STAPLE_SLOTS );

        int floorSet = Math.min( 4, next / 10 );
        if (first || next % 2 == 1) {
            clearGroup( GEAR_SLOTS );
            int lv = 1 + next / 2;
            for (int i = 0; i < 3; i++) {
                Item w = Generator.randomWeapon( floorSet );
                if (w != null) putForSale( prep( w, lv ), GEAR_SLOTS );
            }
            for (int i = 0; i < 3; i++) {
                Item a = Generator.randomArmor( floorSet );
                if (a != null) putForSale( prep( a, lv ), GEAR_SLOTS );
            }
            Item m = Generator.randomMissile( floorSet );
            if (m != null) {
                m.cursed = false;
                m.quantity( BigInteger.valueOf( Random.IntRange( 8, 15 ) ) );
                putForSale( m.identify( false ), GEAR_SLOTS );
            }
        }

        if (first || next % 3 == 1) {
            clearGroup( UTILITY_SLOTS );
            int lv = 1 + next / 2;
            for (int i = 0; i < 2; i++) {
                Item w = Generator.random( Generator.Category.WAND );
                if (w != null) putForSale( prep( w, lv ), UTILITY_SLOTS );
            }
            for (int i = 0; i < 2; i++) {
                Item r = Generator.random( Generator.Category.RING );
                if (r != null) putForSale( prep( r, lv ), UTILITY_SLOTS );
            }
            for (int i = 0; i < 3; i++) {
                Item s = Generator.random( Generator.Category.SCROLL );
                if (s != null) {
                    s.cursed = false;
                    s.quantity( BigInteger.valueOf( Random.IntRange( 1, 3 ) ) );
                    putForSale( s, UTILITY_SLOTS );
                }
            }
        }

        special( new Ankh(), next, 5, 5, 2 );
        special( new CommonEmblem(), next, 5, 10, 1 );
        special( new UncommonEmblem(), next, 15, 15, 1 );
        special( new RareEmblem(), next, 30, 20, 1 );
        special( new EpicEmblem(), next, 50, 25, 1 );
    }

    private void special( Item proto, int next, int unlock, int period, int cap ) {
        if (next >= unlock && (next - unlock) % period == 0) {
            addStack( proto, 1, cap, SPECIAL_SLOTS );
        }
    }

    public static boolean interceptDeath( Hero hero ) {
        if (Dungeon.branch != Dungeon.BRANCH_WAVE_ARENA || !(Dungeon.level instanceof WaveArenaLevel)) return false;
        return ((WaveArenaLevel) Dungeon.level).eject( hero );
    }

    private boolean eject( final Hero hero ) {
        if (ejecting) return true;
        if (!ArenaInventory.hasStash()) return false;
        ejecting = true;

        final int cleared = clearedWaves();
        hero.HP = BigInteger.ONE;
        hero.interrupt();
        Buff.prolong( hero, Invulnerability.class, 20f );

        final int rd = ArenaInventory.depth;
        final int rb = ArenaInventory.branch;
        final int rp = ArenaInventory.pos;
        final boolean best = WaveRecord.submit( cleared );
        Achievements.onWave( cleared );

        Game.runOnRenderThread( new Callback() {
            @Override
            public void call() {
                ArenaInventory.restoreForDeath( hero );
                hero.HP = BigInteger.ONE;
                GLog.n( Messages.get( WaveArenaLevel.class, "ejected", cleared ) );
                if (best && cleared > 0) GLog.p( Messages.get( WaveArenaLevel.class, "new_best", cleared ) );
                InterlevelScene.mode = InterlevelScene.Mode.RETURN;
                InterlevelScene.returnDepth = rd > 0 ? rd : 1;
                InterlevelScene.returnBranch = rd > 0 ? rb : Dungeon.BRANCH_NORMAL;
                InterlevelScene.returnPos = rd > 0 ? rp : -1;
                Game.switchScene( InterlevelScene.class );
            }
        } );
        return true;
    }

    public void finishRun( Hero hero ) {
        if (finished) return;
        finished = true;
        int cleared = clearedWaves();
        boolean best = WaveRecord.submit( cleared );
        Achievements.onWave( cleared );
        if (cleared <= 0) return;

        BigInteger base = new Gold().random().quantity();
        BigInteger gold = base.multiply( BigInteger.valueOf( cleared ) )
                .multiply( BigInteger.valueOf( 1 + cleared / 10 ) ).divide( BigInteger.valueOf( 2 ) );
        long xp = cleared * 5L + ( cleared / 10 ) * 50L;
        Dungeon.gold = Dungeon.gold.add( gold );
        BattlePass.totalXP += xp;
        BattlePass.saveGlobal();
        GLog.p( Messages.get( WaveArenaLevel.class, "exit_payout", cleared, Big.fmt( gold ), xp ) );
        if (best) GLog.p( Messages.get( WaveArenaLevel.class, "new_best", cleared ) );
    }

    @Override
    public String tileName( int tile ) {
        switch (tile) {
            case Terrain.EMBERS:
                return Messages.get( WaveArenaLevel.class, "gate_name" );
            case Terrain.GRASS:
                return Messages.get( CityLevel.class, "grass_name" );
            case Terrain.HIGH_GRASS:
                return Messages.get( CityLevel.class, "high_grass_name" );
            case Terrain.WATER:
                return Messages.get( CityLevel.class, "water_name" );
            default:
                return super.tileName( tile );
        }
    }

    @Override
    public String tileDesc( int tile ) {
        switch (tile) {
            case Terrain.EMBERS:
                return Messages.get( WaveArenaLevel.class, "gate_desc" );
            case Terrain.ENTRANCE:
                return Messages.get( CityLevel.class, "entrance_desc" );
            case Terrain.EXIT:
                return Messages.get( CityLevel.class, "exit_desc" );
            case Terrain.HIGH_GRASS:
                return Messages.get( CityLevel.class, "high_grass_desc" );
            case Terrain.WALL_DECO:
                return Messages.get( CityLevel.class, "wall_deco_desc" );
            case Terrain.BOOKSHELF:
                return Messages.get( CityLevel.class, "bookshelf_desc" );
            default:
                return super.tileDesc( tile );
        }
    }

    @Override
    public Group addVisuals() {
        super.addVisuals();
        CityLevel.addCityVisuals( this, visuals );
        return visuals;
    }

    public static class WaveRespawner extends MobSpawner {

        private int ticks = 0;

        {
            actPriority = BUFF_PRIO;
        }

        @Override
        protected boolean act() {
            if (!(Dungeon.level instanceof WaveArenaLevel) || Dungeon.hero == null) {
                spend( Actor.TICK );
                return true;
            }
            WaveArenaLevel level = (WaveArenaLevel) Dungeon.level;

            if (ticks++ % 5 == 0) WaveBanner.ensure();

            ArrayList<Mob> remaining = new ArrayList<>();
            for (Mob mob : level.mobs.toArray( new Mob[0] )) {
                if (mob.alignment == Char.Alignment.ENEMY && mob.isAlive()) {
                    remaining.add( mob );
                }
            }

            if (level.waveActive) {
                level.waveTimer++;

                if (remaining.isEmpty()) {
                    level.waveActive = false;
                    level.waveTimer = 0;
                    level.announcedRemaining = -1;
                    GLog.p( Messages.get( WaveArenaLevel.class, "wave_cleared", level.waveNumber ) );
                    PotionOfHealing.heal( Dungeon.hero );

                    BigInteger reward = level.waveGold( level.waveNumber );
                    Dungeon.gold = Dungeon.gold.add( reward );
                    GLog.p( Messages.get( WaveArenaLevel.class, "wave_reward", Big.fmt( reward ) ) );
                    Achievements.onWave( level.waveNumber );
                    level.restock( level.waveNumber + 1 );
                    level.bossWave = false;
                } else {
                    if (remaining.size() <= 3 && remaining.size() != level.announcedRemaining) {
                        level.announcedRemaining = remaining.size();
                        GLog.i( Messages.get( WaveArenaLevel.class, "wave_remaining", remaining.size() ) );
                    }
                    if (level.waveTimer == STRAGGLER_TURNS) {
                        GLog.w( Messages.get( WaveArenaLevel.class, "wave_stragglers" ) );
                        for (Mob mob : remaining) {
                            mob.aggro( Dungeon.hero );
                            mob.beckon( Dungeon.hero.pos );
                        }
                    } else if (level.waveTimer >= TIMEOUT_TURNS) {
                        GLog.w( Messages.get( WaveArenaLevel.class, "wave_timeout" ) );
                        suppressLoot = true;
                        try {
                            for (Mob mob : remaining) {
                                mob.die( Dungeon.hero );
                            }
                        } finally {
                            suppressLoot = false;
                        }
                    }
                }
            }

            if (!level.waveActive && Dungeon.hero.isAlive() && !level.finished) {
                float needed = needed( level.waveNumber );

                WaveCountdown countdown = Dungeon.hero.buff( WaveCountdown.class );
                if (countdown == null) {
                    countdown = Buff.affect( Dungeon.hero, WaveCountdown.class );
                    GLog.i( Messages.get( WaveArenaLevel.class, "wave_next", (int) needed ) );
                }

                if (level.callRequested || countdown.count() >= needed) {
                    if (level.callRequested && level.waveNumber > 0) {
                        float fraction = Math.max( 0f, 1f - countdown.count() / needed );
                        BigInteger bonus = Big.trunc( Big.dec( level.waveGold( level.waveNumber + 1 ) )
                                .multiply( Big.dec( 0.25f * fraction ) ) );
                        if (bonus.signum() > 0) {
                            Dungeon.gold = Dungeon.gold.add( bonus );
                            GLog.p( Messages.get( WaveArenaLevel.class, "wave_early", Big.fmt( bonus ) ) );
                        }
                    }
                    level.callRequested = false;
                    countdown.detach();
                    level.startNextWave();
                } else {
                    countdown.countUp( Actor.TICK );
                }
            }

            level.updateHud( remaining.size() );

            spend( Actor.TICK );
            return true;
        }
    }
}
