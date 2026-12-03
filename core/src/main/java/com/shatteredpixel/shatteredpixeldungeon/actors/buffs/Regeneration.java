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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;



import com.shatteredpixel.shatteredpixeldungeon.Modifiers;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ChaliceOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ChaoticCenser;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SaltCube;
import com.watabou.utils.Bundle;

public class Regeneration extends Buff {
	
	{
		//unlike other buffs, this one acts after the hero and takes priority against other effects
		//healing is much more useful if you get some of it off before taking damage
		actPriority = HERO_PRIO - 1;
	}
	
	private static final float REGENERATION_DELAY = 10;
	private double partialHP = 0;

	private final String PART_HP = "partialHP";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PART_HP, partialHP);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(PART_HP))
			partialHP = bundle.getDouble(PART_HP);
	}

	@Override
	public boolean act() {
		if (target.isAlive()) {
			ChaliceOfBlood.chaliceRegen regenBuff = Dungeon.hero.buff( ChaliceOfBlood.chaliceRegen.class);
			double regen = REGENERATION_DELAY;
			if (regenBuff != null) {
				if (regenBuff.isCursed()) {
					regen *= 1.5f;
				} else {
					if ((regenBuff.itemLevel().compareTo(BigInteger.valueOf(11)) < 0))
						regen -= Big.dec(regenBuff.itemLevel()).multiply(Big.dec(0.9f)).doubleValue();
					else regen = 1 / (3 * Math.pow(regenBuff.itemLevel().subtract(BigInteger.ONE).doubleValue(), 2) / 243);
					regen /= RingOfEnergy.artifactChargeMultiplier(target);
				}
			}
			if (Dungeon.hero.heroClass == HeroClass.WARRIOR){
				regen /= 2;
			}
			regen /= SaltCube.healthRegenMultiplier();
			regen = 1d / regen;

			if (Modifiers.regenRate() <= 0f) {
				spend(REGENERATION_DELAY);
				return true;
			}
			regen *= Modifiers.regenRate();

			//if other trinkets ever get buffs like this should probably make the buff attaching
			// behaviour more like wands/rings/artifacts
			if (ChaoticCenser.averageTurnsUntilGas() != -1){
				Buff.affect(Dungeon.hero, ChaoticCenser.CenserGasTracker.class);
			}

			//cancel regenning entirely in thie case
			if (SaltCube.healthRegenMultiplier() == 0){
				spend(REGENERATION_DELAY);
				return true;
			}

			if ((target.HP.compareTo(regencap()) < 0) && !((Hero)target).isStarving()) {
				if (regenOn()) {
					partialHP += regen;
					if (partialHP >= 1){
						target.HP = target.HP.add(Big.of(partialHP)).min(target.HT);
						partialHP -= Big.of(partialHP).doubleValue();
						if ((target.HP.compareTo(regencap()) == 0)) {
							((Hero) target).resting = false;
						}
					}
				}
			}

			spend( TICK );
			
		} else {
			
			diactivate();
			
		}
		
		return true;
	}
	
	public BigInteger regencap(){
		return Modifiers.regenCap(target.HT);
	}

	public static boolean regenOn(){
		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null && !lock.regenOn()){
			return false;
		}
		return true;
	}
}
