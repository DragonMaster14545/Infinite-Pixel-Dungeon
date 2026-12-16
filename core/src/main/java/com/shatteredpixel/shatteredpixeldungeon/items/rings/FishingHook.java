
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

package com.shatteredpixel.shatteredpixeldungeon.items.rings;



import com.shatteredpixel.shatteredpixeldungeon.items.food.Cheese;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Perks;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.UnstableBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfOverload;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMidas;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.UnstableSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.AlchemyBag;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.CommonTreasureBag;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.EpicTreasureBag;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.IdealBag;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.LegendaryTreasureBag;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.RareTreasureBag;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.UncommonTreasureBag;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ShurikenOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.GameLog;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Visual;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class FishingHook extends Ring {

	{
		icon = ItemSpriteSheet.Icons.RING_WEALTH;
	}

	public static float triesToDrop = Float.MIN_VALUE;
	public static int dropsToRare = Integer.MIN_VALUE;
    public static int dropsToBag = Integer.MIN_VALUE;
	public static int dropsToCheese = Integer.MIN_VALUE;
    public static int pitycounter = 0;
	public static BigInteger level = BigInteger.ZERO;

	public static ArrayList<Item> tryForBonusDrop(int tries){

		//reset (if needed), decrement, and store counts
		if (triesToDrop == Float.MIN_VALUE) {
			triesToDrop = Dungeon.NormalIntRange(2, 8);
			dropsToRare = Dungeon.NormalIntRange(20, 25);
            dropsToBag = Dungeon.NormalIntRange(40, 50);
			dropsToCheese = Dungeon.NormalIntRange(1700, 8900);
		}

		//now handle reward logic
		ArrayList<Item> drops = new ArrayList<>();

		triesToDrop -= tries;
		while ( triesToDrop <= 0 ){
            if ( dropsToBag <= 0) {
                Item i;
                do {
                    i = genBagDrop();
                } while (Challenges.isItemBlocked(i));
                drops.add(i);
                dropsToBag = Dungeon.NormalIntRange(40, 50);
            } else if ( dropsToRare <= 0 ){
				Item i;
				do {
					i = genEquipmentDrop(level.subtract(BigInteger.ONE));
				} while (Challenges.isItemBlocked(i));
				drops.add(i);
                dropsToRare = Dungeon.NormalIntRange(5, 15);
			} else if ( dropsToCheese <= 0 ){
				Item i;
				do {
					i = new Cheese();
				} while (Challenges.isItemBlocked(i));
				drops.add(i);
				dropsToCheese = Dungeon.NormalIntRange(540, 6730);
			} else {
				Item i;
				do {
					i = genConsumableDrop(level.subtract(BigInteger.ONE));
				} while (Challenges.isItemBlocked(i));
				i.quantity(i.quantity().multiply(BigInteger.valueOf(2)));
				if (Dungeon.hero.perks.contains(Perks.Perk.FISHING_PRO) && Random.Int(4) == 0) i.quantity(i.quantity().multiply(BigInteger.valueOf(2)));
				drops.add(i);
				dropsToRare--;
                dropsToBag--;
				dropsToCheese--;
			}
			triesToDrop += Random.NormalIntRange(0, 5);
			if (Random.Int(150000) == 0) {
				dropsToCheese *= 2; // Am I the only one who actually troll players indirectly?
			}
		}

		return drops;
	}

	//used for visuals
	// 1/2/3 used for low/mid/high tier consumables
	// 3 used for +0-1 equips, 4 used for +2 or higher equips
	public static int latestDropTier = 0;

	public static void showFlareForBonusDrop( Visual vis ){
		switch (latestDropTier){
			default:
				break; //do nothing
			case 1:
				new Flare(6, 20).color(0x00FF00, true).show(vis, 3f);
				break;
			case 2:
				new Flare(6, 24).color(0x00AAFF, true).show(vis, 3.33f);
				break;
			case 3:
				new Flare(6, 28).color(0xAA00FF, true).show(vis, 3.67f);
				break;
			case 4:
				new Flare(6, 32).color(0xFFAA00, true).show(vis, 4f);
				break;
            case 5:
                new Flare(6, 32).color(0xFFFFFF, true).show(vis, 5f);
                break;
		}
		latestDropTier = 0;
	}

    public static Item genBagDrop() {
        float rate = Random.Float();
        //this function is fixed, regardless of level
        if (rate >= 0.5f) {
            latestDropTier = 1;
            return genCommonBag();
        } else if (rate < 0.5f && rate >= 0.25f) {
            latestDropTier = 2;
            return genUncommonBag();
        } else if (rate < 0.25f && rate >= 0.06f) {
            latestDropTier = 3;
            return genRareBag();
        } else if (rate < 0.06f && rate >= 0.01f) {
            latestDropTier = 4;
            return genEpicBag();
        } else {
            latestDropTier = 5;
            return genLegendaryBag();
        }
    }
    
	public static Item genConsumableDrop(BigInteger level) {
		float roll = Dungeon.Float();
		//60% chance - 4% per level. Starting from +15: 0%
		if ((Big.dec(roll).compareTo((Big.dec(0.6f).subtract(Big.dec(0.04f).multiply(Big.dec(level))))) < 0)) {
			latestDropTier = 1;
			return genLowValueConsumable();
			//30% chance + 2% per level. Starting from +15: 60%-2%*(lvl-15)
		} else if (roll < 0.9f) {
			latestDropTier = 2;
			return genMidValueConsumable();
			//10% chance + 2% per level. Starting from +15: 40%+2%*(lvl-15)
		} else if (roll > 0.9f && roll < 0.9999f) {
			latestDropTier = 3;
			return genHighValueConsumable();
		} else {
            latestDropTier = 5;
            return genVeryHighValueConsumable();
        }
	}

	private static Item genLowValueConsumable(){
		switch (Random.Int(4)){
			case 0: default:
				Item i = new Gold().random();
				return i.quantity(i.quantity().multiply(BigInteger.valueOf(2)));
			case 1:
				return Generator.random(Generator.Category.STONE);
			case 2:
				return Generator.random(Generator.Category.POTION);
			case 3:
				return Generator.random(Generator.Category.SCROLL);
		}
	}

	private static Item genMidValueConsumable(){
		switch (Random.Int(7)){
			case 0: default:
				Item i = genLowValueConsumable();
				return i.quantity(i.quantity().multiply(BigInteger.valueOf(3)));
			case 1:
				i = Generator.randomUsingDefaults(Generator.Category.POTION);
				if (!(i instanceof ExoticPotion)) {
					return Reflection.newInstance(ExoticPotion.regToExo.get(i.getClass()));
				} else {
					return Reflection.newInstance(i.getClass());
				}
			case 2:
				i = Generator.randomUsingDefaults(Generator.Category.SCROLL);
				if (!(i instanceof ExoticScroll)){
					return Reflection.newInstance(ExoticScroll.regToExo.get(i.getClass()));
				} else {
					return Reflection.newInstance(i.getClass());
				}
			case 3:
				return Dungeon.Int(2) == 0 ? new UnstableBrew() : new UnstableSpell();
			case 4:
				return new Bomb();
			case 5:
				return new Food();
		}
	}

	private static Item genHighValueConsumable(){
		switch (Random.Int(6)){
			case 0: default:
				Item i = genMidValueConsumable();
				if (i instanceof Bomb){
					return new Bomb.DoubleBomb();
				} else {
					return i.quantity(i.quantity().multiply(BigInteger.valueOf(4)));
				}
			case 1:
				return new StoneOfEnchantment();
			case 2:
				return Random.Float() < ExoticCrystals.consumableExoticChance() ? new PotionOfOverload() : new PotionOfExperience();
			case 3:
				return Random.Float() < ExoticCrystals.consumableExoticChance() ? new ScrollOfMidas() : new ScrollOfTransmutation();
			case 4:
				return new AlchemyBag();
		}
	}

    private static Item genVeryHighValueConsumable(){
        switch (Random.Int(5)){
            case 0: default:
                Item i = genHighValueConsumable();
                if (i instanceof Bomb) {
					return new Bomb.DoubleBomb();
				} else {
					return i.quantity(i.quantity().multiply(BigInteger.valueOf(5)));
				}
            case 1:
                return new IdealBag();
        }
    }

    private static Item genCommonBag(){
        switch (Random.Int(2)){
            case 0: default:
                return new CommonTreasureBag();
            case 1:
                return Generator.random(Generator.Category.POTION);
        }
    }

    private static Item genUncommonBag(){
        switch (Random.Int(3)){
            case 0: default:
                Item i = genCommonBag();
                return i.quantity(i.quantity().multiply(BigInteger.valueOf(2)));
            case 1:
                return new UncommonTreasureBag();
        }
    }

    private static Item genRareBag(){
        switch (Random.Int(3)){
            case 0: default:
                Item i = genUncommonBag();
                return i.quantity(i.quantity().multiply(BigInteger.valueOf(2)));
            case 1:
                return new RareTreasureBag();
        }
    }

    private static Item genEpicBag(){
        switch (Random.Int(4)){
            case 0: default:
                Item i = genRareBag();
                return i.quantity(i.quantity().multiply(BigInteger.valueOf(2)));
            case 1:
                return new EpicTreasureBag();
        }
    }

    private static Item genLegendaryBag(){
        pitycounter++;
        if (pitycounter >= 30) {
            pitycounter = 0;
            return new LegendaryTreasureBag();
        } else {
            switch (Random.Int(5)){
                case 0: default:
                    Item i = genEpicBag();
                    return i.quantity(i.quantity().multiply(BigInteger.valueOf(2)));
                case 1:
                    return new LegendaryTreasureBag();
            }
        }
    }

	private static Item genEquipmentDrop(BigInteger level ){
		Item result;
		int floorset = (Dungeon.depth)/5;
		switch (Random.Int(5)){
			default: case 0: case 1:
				MeleeWeapon w = Generator.randomWeapon(floorset, true);
				if (!w.hasGoodEnchant() && (BigInteger.valueOf(Dungeon.Int(10)).compareTo(level) < 0))      w.enchant();
				else if (w.hasCurseEnchant())                           w.enchant(null);
				result = w;
				break;
			case 2:
				Armor a = Generator.randomArmor(floorset);
				if (!a.hasGoodGlyph() && (BigInteger.valueOf(Dungeon.Int(10)).compareTo(level) < 0))        a.inscribe();
				else if (a.hasCurseGlyph())                             a.inscribe(null);
				result = a;
				break;
			case 3:
				result = Generator.randomUsingDefaults(Generator.Category.RING);
				break;
			case 4:
				result = Generator.random(Generator.Category.ARTIFACT);
				break;
		}
		//minimum level of sqrt(ringLvl)
		if (result.isUpgradable()){
			if ((Big.dec(result.level()).compareTo(Big.floor(Big.div(Big.dec(level), Big.dec(Math.pow(3, Dungeon.cycle+1))))) < 0)){
				result.level(Big.trunc(Big.floor(Big.div(Big.dec(level), Big.dec(Math.pow(3, Dungeon.cycle+1))))));
			}
		}
		result.cursed = false;
		result.cursedKnown = true;
		if ((result.level().compareTo(BigInteger.valueOf(2)) >= 0)) {
			latestDropTier = 4;
		} else {
			latestDropTier = 3;
		}
		return result;
	}

	public static final String TRIES_TO_DROP = "tries_to_drop";
	public static final String DROPS_TO_RARE = "drops_to_rare";
    public static final String DROPS_TO_BAG = "drops_to_bag";
	public static final String DROPS_TO_CHEESE = "drops_to_cheese";
	public static final String LEVEL = "level";


	public static void store(Bundle bundle) {
		bundle.put(TRIES_TO_DROP, triesToDrop);
		bundle.put(DROPS_TO_RARE, dropsToRare);
        bundle.put(DROPS_TO_BAG, dropsToBag);
		bundle.put(DROPS_TO_CHEESE, dropsToCheese);
		Big.put(bundle, LEVEL, level);
	}

	public static void restore(Bundle bundle) {
		triesToDrop = bundle.getFloat(TRIES_TO_DROP);
		dropsToRare = bundle.getInt(DROPS_TO_RARE);
        dropsToBag = bundle.getInt(DROPS_TO_BAG);
		dropsToCheese = bundle.getInt(DROPS_TO_BAG);
		level = BigInteger.valueOf(bundle.getInt(LEVEL));
	}

}
