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

package com.shatteredpixel.shatteredpixeldungeon.items.fishingrods;



import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Hook;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndFishing;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public abstract class FishingRod extends Item {
    public static final String AC_CAST = "CAST";
    public static final String AC_UNCAST = "UNCAST";
    public static final String AC_RODS = "RODS";

    {
        identify();
        defaultAction = AC_RODS;
        unique = false;
    }

    FishingRod() {
        //randomizeRarity();
    }

    public int rodId = 0;
    private int pendingCasts = 0;
    private boolean reopenWindow = false;

    public double amplifier = 1f;
    public int baseFishingStr = 1;
    public int bonusFishingStr = 0;
    public int tier;
    public boolean hook;

    private void ensureRodId() {
        while (rodId == 0) rodId = new java.util.Random().nextInt(Integer.MAX_VALUE);
    }

    public ArrayList<Hook> ownHooks() {
        ArrayList<Hook> list = new ArrayList<>();
        if (rodId == 0 || Dungeon.level == null) return list;
        for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
            if (mob instanceof Hook && ((Hook) mob).owner == rodId) list.add((Hook) mob);
        }
        return list;
    }

    public int castCount() {
        return ownHooks().size() + pendingCasts;
    }

    public int maxCasts() {
        int extra = Big.toInt(BigInteger.valueOf(3).min(level().divide(BigInteger.valueOf(100))));
        return 12 + extra;
    }

    public boolean canCast() {
        return castCount() < maxCasts();
    }

    public static ArrayList<FishingRod> rods(Hero hero) {
        ArrayList<FishingRod> list = new ArrayList<>();
        if (hero == null) return list;
        for (Item i : hero.belongings) {
            if (i instanceof FishingRod) list.add((FishingRod) i);
        }
        return list;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        int count = castCount();
        hook = count > 0;
        if (count < maxCasts()) actions.add(AC_CAST);
        if (count > 0) actions.add(AC_UNCAST);
        actions.add(AC_RODS);
        return actions;
    }

    @Override
    public String defaultAction() {
        return canCast() ? AC_CAST : AC_UNCAST;
    }

    public double fishingPower(){
        return (Big.dec((level().add(BigInteger.ONE))).multiply(Big.dec(amplifier))).multiply(Big.dec(getRarityMultiplier())).doubleValue();
    }

    public int fishingStrength(){
        return (baseFishingStr + bonusFishingStr);
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public boolean isUpgradable() {
        return true;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (action.equals(AC_CAST) && canCast()){
            reopenWindow = false;
            GameScene.selectCell(caster);
        }
        if (action.equals(AC_UNCAST)){
            reelAll(hero);
        }
        if (action.equals(AC_RODS)){
            WndFishing.open();
        }
    }

    public void castFromWindow() {
        if (!canCast()) return;
        reopenWindow = true;
        curUser = Dungeon.hero;
        curItem = this;
        GameScene.cancel();
        GameScene.selectCell(caster);
    }

    public boolean reel(Hook h, Hero hero) {
        if (h == null || hero == null || Dungeon.level == null) return false;
        if (!Dungeon.level.heroFOV[h.pos]) {
            GLog.w(Messages.get(FishingRod.class, "cant_see"));
            return false;
        }
        for (Item b : new ArrayList<>(h.items)) b.cast(h, hero.pos);
        h.die(new Doom());
        hook = castCount() > 0;
        return true;
    }

    public int reelAll(Hero hero) {
        int n = 0;
        for (Hook h : ownHooks()) {
            if (reel(h, hero)) n++;
        }
        return n;
    }

    public int reelBites(Hero hero) {
        int n = 0;
        for (Hook h : ownHooks()) {
            if (!h.items.isEmpty() && reel(h, hero)) n++;
        }
        return n;
    }

    private void finishCastFlow() {
        if (reopenWindow) {
            reopenWindow = false;
            WndFishing.open();
        }
    }

    private CellSelector.Listener caster = new CellSelector.Listener() {

        @Override
        public void onSelect(Integer target) {
            if (target == null) {
                finishCastFlow();
                return;
            }
            if (!Dungeon.level.heroFOV[target]) {
                GLog.w(Messages.get(FishingRod.class, "cant_see"));
                finishCastFlow();
                return;
            }
            if (!canCast()) {
                GLog.w(Messages.get(FishingRod.class, "max_casts", maxCasts()));
                finishCastFlow();
                return;
            }

            PathFinder.buildDistanceMap(target, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null));
            if (PathFinder.distance[curUser.pos] == Integer.MAX_VALUE) {
                GLog.w(Messages.get(FishingRod.class, "cant_reach"));
                finishCastFlow();
                return;
            }

            final Ballistica hooking = new Ballistica(curUser.pos, target, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);

            if (!(Dungeon.level.water[hooking.collisionPos] && !Dungeon.level.solid[hooking.collisionPos])) {
                GLog.w(Messages.get(FishingRod.class, "no_water"));
                finishCastFlow();
                return;
            }
            if (Actor.findChar(hooking.collisionPos) != null) {
                GLog.w(Messages.get(FishingRod.class, "occupied"));
                finishCastFlow();
                return;
            }
            ensureRodId();
            pendingCasts++;
            throwSound();
            Sample.INSTANCE.play(Assets.Sounds.CHAINS);
            hook = true;
            MagicMissile.boltFromChar(Dungeon.hero.sprite.parent, MagicMissile.MAGIC_MISSILE, Dungeon.hero.sprite, target, new Callback(){

                @Override
                public void call() {
                    pendingCasts = Math.max(0, pendingCasts - 1);
                    Hook h = new Hook();
                    h.owner = rodId;
                    h.tier = tier;
                    h.level = level();
                    h.tries = fishingStrength();
                    h.power = Big.of(fishingPower());
                    GameScene.add(h);
                    ScrollOfTeleportation.appear(h, hooking.collisionPos);
                    Catalog.countUse(getClass());
                    finishCastFlow();
                }
            });
        }

        @Override
        public String prompt() {
            return Messages.get(FishingRod.class, "prompt");
        }
    };

    @Override
    public void onDetach() {
        for (Hook mob : ownHooks()) {
            mob.die(new Doom());
        }
        pendingCasts = 0;
        hook = false;
    }

    @Override
    public Item upgrade() {
        super.upgrade();
        bonusFishingStr = Big.toInt(BigInteger.valueOf(15000).min(level().divide(BigInteger.valueOf(5))));
        return this;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("hook", hook);
        bundle.put("rod_id", rodId);
        bundle.put("amp", bonusFishingStr);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        hook = bundle.getBoolean("hook");
        rodId = bundle.getInt("rod_id");
        pendingCasts = 0;
        bonusFishingStr = bundle.getInt("amp");
    }

    @Override
    public BigInteger visiblyUpgraded() {
        return level();
    }

    @Override
    public BigInteger buffedVisiblyUpgraded() {
        return level();
    }

    public String upgradeStat1(BigInteger level){
        return Big.round(Big.dec((level.add(BigInteger.ONE))).multiply(Big.dec(amplifier)).multiply(Big.dec(100))).toString() + '%';
    }

    public String upgradeStat2(BigInteger level){
        return BigInteger.valueOf(baseFishingStr).add(BigInteger.valueOf(15000).min(level.divide(BigInteger.valueOf(5)))).toString();
    }

    @Override
    public String desc() {
        String desc = super.desc();
        desc += "\n\n" + Messages.get(FishingRod.class, "basics", Math.round(fishingPower()*100), fishingStrength());
        desc += "\n\n" + Messages.get(FishingRod.class, "multicast", castCount(), maxCasts());
        return desc;
    }

    @Override
    public BigInteger value() {
        return BigInteger.valueOf(60).multiply(Dungeon.escalatingDepth()).divide(BigInteger.valueOf(5));
    }
}
