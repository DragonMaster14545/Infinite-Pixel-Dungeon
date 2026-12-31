/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2019-2024 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items;


import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.ArenaInventory;
import com.shatteredpixel.shatteredpixeldungeon.levels.WaveArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.WaveRecord;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;

import java.util.ArrayList;

public class TicketToWaveArena extends Item{

    {
        image = ItemSpriteSheet.CRYSTAL_CHEST;
        stackable = true;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    private static final String AC_USE = "USE";
    private static final String AC_CALL = "CALL";

    private static WaveArenaLevel arena() {
        return Dungeon.branch == Dungeon.BRANCH_WAVE_ARENA && Dungeon.level instanceof WaveArenaLevel
                ? (WaveArenaLevel) Dungeon.level : null;
    }

    @Override
    public ArrayList<String> actions(Hero hero ) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_USE);
        WaveArenaLevel arena = arena();
        if (arena != null && arena.canCall()) actions.add(AC_CALL);
        return actions;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "best", WaveRecord.best());
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_USE)){
            if (arena() == null) {
                enter(hero);
            } else {
                leave(hero);
            }
        } else if (action.equals(AC_CALL)) {
            WaveArenaLevel arena = arena();
            if (arena != null && arena.canCall()) {
                arena.callWave();
                GLog.i(Messages.get(this, "called"));
                hero.spendAndNext(1f);
            }
        }
    }

    private void enter(Hero hero) {
        boolean okBranch = Dungeon.branch == Dungeon.BRANCH_NORMAL || Dungeon.branch == Dungeon.BRANCH_QUESTS;
        if (!okBranch || !Dungeon.interfloorTeleportAllowed()) {
            GLog.w(Messages.get(this, "cant_use"));
            return;
        }
        int fromDepth = Dungeon.depth;
        int fromBranch = Dungeon.branch;
        int fromPos = hero.pos;
        try {
            Dungeon.saveLevel(GamesInProgress.curSlot);
        } catch (Exception e){
            Game.reportException(e);
        }
        detach(hero.belongings.backpack);
        Catalog.countUse(getClass());
        ArenaInventory.stashAndStart(hero, fromDepth, fromBranch, fromPos);
        InterlevelScene.curTransition = new LevelTransition(Dungeon.level, -1, LevelTransition.Type.BRANCH_EXIT, 29, Dungeon.BRANCH_WAVE_ARENA, LevelTransition.Type.BRANCH_ENTRANCE);
        InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
        Game.switchScene( InterlevelScene.class );
    }

    private void leave(Hero hero) {
        WaveArenaLevel arena = arena();
        if (arena.waveActive()) {
            GLog.w(Messages.get(this, "no_leave"));
            return;
        }
        boolean known = ArenaInventory.hasStash();
        int rd = known ? ArenaInventory.depth : Math.max(1, Statistics.deepestFloor);
        int rb = known ? ArenaInventory.branch : Dungeon.BRANCH_NORMAL;
        int rp = known ? ArenaInventory.pos : -1;
        arena.finishRun(hero);
        detach(hero.belongings.backpack);
        ArenaInventory.restoreAndMerge(hero);
        InterlevelScene.mode = InterlevelScene.Mode.RETURN;
        InterlevelScene.returnDepth = rd > 0 ? rd : 1;
        InterlevelScene.returnBranch = rb;
        InterlevelScene.returnPos = rp;
        Game.switchScene( InterlevelScene.class );
    }

    @Override
    public BigInteger value() {
        return BigInteger.valueOf(210).multiply(quantity);
    }

    @Override
    public boolean canBeOofed() {
        return false;
    }
}