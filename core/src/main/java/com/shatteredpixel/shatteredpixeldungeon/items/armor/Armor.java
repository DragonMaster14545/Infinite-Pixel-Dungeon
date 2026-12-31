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

package com.shatteredpixel.shatteredpixeldungeon.items.armor;



import com.shatteredpixel.shatteredpixeldungeon.Modifiers;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Constellation;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Fortitude;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.GlyphTracker;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Mirage;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Patience;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Recoil;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Siphon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Stride;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.GearEnhance;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Tasks;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.AntiEntropy;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Bulk;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Displacement;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Metabolism;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Multiplicity;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Overgrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Stench;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Affection;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Camouflage;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Entanglement;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Flow;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Frostbite;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Obfuscation;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Potential;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Repulsion;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Stone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Swiftness;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Thorns;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfArcana;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndConstellationSockets;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

public class Armor extends EquipableItem implements EquipableItem.Tierable {

	protected static final String AC_DETACH       = "DETACH";
	public static final String AC_SOCKETS = "SOCKETS";
	
	public enum Augment {
		EVASION (2f , -1f),
		DEFENSE (-2f, 1f),
		NONE	(0f   ,  0f);
		
		private float evasionFactor;
		private float defenceFactor;
		
		Augment(float eva, float df){
			evasionFactor = eva;
			defenceFactor = df;
		}
		
		public BigInteger evasionFactor(BigInteger level){
			return Big.round(Big.dec((BigInteger.valueOf(2).add(level))).multiply(Big.dec(evasionFactor)));
		}
		
		public BigInteger defenseFactor(BigInteger level){
			return Big.round(Big.dec((BigInteger.valueOf(2).add(level))).multiply(Big.dec(defenceFactor)));
		}
	}
	
	public Augment augment = Augment.NONE;
	
	public Glyph glyph;
	public boolean glyphHardened = false;
	public boolean curseInfusionBonus = false;
	public boolean masteryPotionBonus = false;

	protected BrokenSeal seal;
	
	public int tier;
	public int visibleTier;

	private static final int USES_TO_ID = 10;
	private float usesLeftToID = USES_TO_ID;
	private float availableUsesToID = USES_TO_ID/2f;
	
	public Armor( int tier ) {
		this.tier = tier;
		this.visibleTier = tier;
		//randomizeRarity();
	}

	public void setIDReady(){
		usesLeftToID = -1;
	}
	
	private static final String USES_LEFT_TO_ID = "uses_left_to_id";
	private static final String AVAILABLE_USES  = "available_uses";
	private static final String GLYPH			= "glyph";
	private static final String GLYPH_HARDENED	= "glyph_hardened";
	private static final String CURSE_INFUSION_BONUS = "curse_infusion_bonus";
	private static final String MASTERY_POTION_BONUS = "mastery_potion_bonus";
	private static final String SEAL            = "seal";
	private static final String AUGMENT			= "augment";
    private static final String TIER            = "tier";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( USES_LEFT_TO_ID, usesLeftToID );
		bundle.put( AVAILABLE_USES, availableUsesToID );
		bundle.put( GLYPH, glyph );
		bundle.put( GLYPH_HARDENED, glyphHardened );
		bundle.put( CURSE_INFUSION_BONUS, curseInfusionBonus );
		bundle.put( MASTERY_POTION_BONUS, masteryPotionBonus );
		bundle.put( SEAL, seal);
		bundle.put( AUGMENT, augment);
		bundle.put( TIER, tier);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		usesLeftToID = bundle.getInt( USES_LEFT_TO_ID );
		availableUsesToID = bundle.getInt( AVAILABLE_USES );
		inscribe((Glyph) bundle.get(GLYPH));
		glyphHardened = bundle.getBoolean(GLYPH_HARDENED);
		curseInfusionBonus = bundle.getBoolean( CURSE_INFUSION_BONUS );
		masteryPotionBonus = bundle.getBoolean( MASTERY_POTION_BONUS );
		seal = (BrokenSeal)bundle.get(SEAL);

		augment = bundle.getEnum(AUGMENT, Augment.class);
		tier = bundle.getInt(TIER);
	}

	@Override
	public void reset() {
		super.reset();
		usesLeftToID = USES_TO_ID;
		availableUsesToID = USES_TO_ID/2f;
		//armor can be kept in bones between runs, the seal cannot.
		seal = null;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (seal != null) actions.add(AC_DETACH);
		if (glyph instanceof Constellation) actions.add(AC_SOCKETS);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {

		super.execute(hero, action);

		if (action.equals(AC_SOCKETS) && glyph instanceof Constellation) {
			GameScene.show(new WndConstellationSockets(this));
		}

		if (action.equals(AC_DETACH) && seal != null){
			BrokenSeal.WarriorShield sealBuff = hero.buff(BrokenSeal.WarriorShield.class);
			if (sealBuff != null) sealBuff.setArmor(null);

			BrokenSeal detaching = seal;
			seal = null;

			if ((detaching.level().compareTo(BigInteger.ZERO) > 0)){
				degrade();
			}
			if (detaching.canTransferGlyph()){
				inscribe(null);
			} else {
				detaching.setGlyph(null);
			}
			GLog.i( Messages.get(Armor.class, "detach_seal") );
			hero.sprite.operate(hero.pos);
			if (!detaching.collect()){
				Dungeon.level.drop(detaching, hero.pos);
			}
			updateQuickslot();
		}
	}

	@Override
	public boolean collect(Bag container) {
		if(super.collect(container)){
			if (Dungeon.hero != null && Dungeon.hero.isAlive() && isIdentified() && glyph != null){
				Catalog.setSeen(glyph.getClass());
			}
			return true;
		} else {
			return false;
		}
	}

	@Override
	public Item identify(boolean byHero) {
		if (glyph != null && byHero && Dungeon.hero != null && Dungeon.hero.isAlive()){
			Catalog.setSeen(glyph.getClass());
		}
		return super.identify(byHero);
	}

	public boolean readyToIdentify(){
		return !isIdentified() && usesLeftToID <= 0;
	}

	@Override
	public boolean doEquip( Hero hero ) {
		
		detach(hero.belongings.backpack);

		if (hero.belongings.armor == null || hero.belongings.armor.doUnequip( hero, true, false )) {
			
			hero.belongings.armor = this;
			
			cursedKnown = true;
			if (cursed) {
				equipCursed( hero );
				GLog.n( Messages.get(Armor.class, "equip_cursed") );
			}
			
			((HeroSprite)hero.sprite).updateArmor();
			activate(hero);
			Talent.onItemEquipped(hero, this);
			Tasks.onArmorEquipped();
			hero.spendAndNext( timeToEquip( hero ) );
			return true;
			
		} else {
			
			collect( hero.belongings.backpack );
			return false;
			
		}
	}

	@Override
	public void activate(Char ch) {
		if (seal != null) Buff.affect(ch, BrokenSeal.WarriorShield.class).setArmor(this);
		GlyphTracker.attach(ch);
	}

	public void affixSeal(BrokenSeal seal){
		this.seal = seal;
		if ((seal.level().compareTo(BigInteger.ZERO) > 0)){
			//doesn't trigger upgrading logic such as affecting curses/glyphs
			BigInteger newLevel = trueLevel().add(BigInteger.ONE);
			level(newLevel);
			Badges.validateItemLevelAquired(this);
		}
		if (seal.getGlyph() != null){
			inscribe(seal.getGlyph());
		}
		if (isEquipped(Dungeon.hero)){
			Buff.affect(Dungeon.hero, BrokenSeal.WarriorShield.class).setArmor(this);
		}
	}

	public BrokenSeal checkSeal(){
		return seal;
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		if (super.doUnequip( hero, collect, single )) {

			hero.belongings.armor = null;
			((HeroSprite)hero.sprite).updateArmor();

			BrokenSeal.WarriorShield sealBuff = hero.buff(BrokenSeal.WarriorShield.class);
			if (sealBuff != null) sealBuff.setArmor(null);

			return true;

		} else {

			return false;

		}
	}
	
	@Override
	public boolean isEquipped( Hero hero ) {
		return hero.belongings.armor() == this;
	}

	public final BigInteger DRMax(){
		return Big.round((Big.dec(DRMax(buffedLvl())).multiply(Big.dec((1d + (glyphHardened ? Weapon.hardenBoost(buffedLvl()) : 0d))))).multiply(Big.dec(GearEnhance.armorDrMult(this))).multiply(Big.dec(getRarityMultiplier())));
	}

	public BigInteger DRMax(BigInteger lvl){
   if (Dungeon.isChallenged(Challenges.FOR_THE_WORTHY)) {
            return BigInteger.ZERO;
        }

		if (Dungeon.isChallenged(Challenges.NO_ARMOR)){
			return BigInteger.valueOf(1 + tier()).add(lvl).add(augment.defenseFactor(lvl));
		}
        
		BigInteger max = BigInteger.valueOf(tier()).multiply((BigInteger.valueOf(2).add(lvl))).add(augment.defenseFactor(lvl));
		if ((lvl.compareTo(max) > 0)){
			return ((lvl.subtract(max)).add(BigInteger.ONE)).divide(BigInteger.valueOf(2));
		} else {
			return max;
		}
	}

	public final BigInteger DRMin(){
		return Big.round((Big.dec(DRMin(buffedLvl())).multiply(Big.dec((1d + (glyphHardened ? Weapon.hardenBoost(buffedLvl()) : 0d))))).multiply(Big.dec(GearEnhance.armorDrMult(this))).multiply(Big.dec(getRarityMultiplier())));
	}

	public BigInteger DRMin(BigInteger lvl){
		if (Dungeon.isChallenged(Challenges.NO_ARMOR) || Dungeon.isChallenged(Challenges.FOR_THE_WORTHY)){
			return BigInteger.ZERO;
		}

		BigInteger max = DRMax(lvl);
		if ((lvl.compareTo(max) >= 0)){
			return (lvl.subtract(max));
		} else {
			return lvl;
		}
	}

    //This exists so we can test what a char's base evasion would be without armor affecting it
    //more ugly static vars yaaay~
    public static boolean testingNoArmDefSkill = false;
	public float evasionFactor( Char owner, float evasion ){
        if (testingNoArmDefSkill) return evasion;

		if (hasGlyph(Stone.class, owner) && !Stone.testingEvasion()){
			return 0;
		}
		
		if (owner instanceof Hero){
			BigInteger aEnc = STRReq().subtract(BigInteger.valueOf(((Hero) owner).STR()));
			if ((aEnc.compareTo(BigInteger.ZERO) > 0)) evasion /= Math.pow(1.5, aEnc.doubleValue());
			
			Momentum momentum = owner.buff(Momentum.class);
			if (momentum != null){
				evasion += momentum.evasionBonus(BigInteger.valueOf(((Hero) owner).lvl), BigInteger.ZERO.max(aEnc.negate()));
			}
		}
		
		return Big.dec(evasion).add(Big.dec(augment.evasionFactor(buffedLvl()))).floatValue();
	}
	
	public float speedFactor( Char owner, float speed ){
		
		if (owner instanceof Hero) {
			BigInteger aEnc = STRReq().subtract(BigInteger.valueOf(((Hero) owner).STR()));
			if ((aEnc.compareTo(BigInteger.ZERO) > 0)) speed /= Math.pow(1.2, aEnc.doubleValue());
		}
		
		if (hasGlyph(Swiftness.class, owner)) {
			boolean enemyNear = false;
			//for each enemy, check if they are adjacent, or within 2 tiles and an adjacent cell is open
			for (Char ch : Actor.chars()){
				if ( Dungeon.level.distance(ch.pos, owner.pos) <= 2 && owner.alignment != ch.alignment && ch.alignment != Char.Alignment.NEUTRAL){
					if (Dungeon.level.adjacent(ch.pos, owner.pos)){
						enemyNear = true;
						break;
					} else {
						for (int i : PathFinder.NEIGHBOURS8){
							if (Dungeon.level.adjacent(owner.pos+i, ch.pos) && !Dungeon.level.solid[owner.pos+i]){
								enemyNear = true;
								break;
							}
						}
					}
				}
			}
			if (!enemyNear) speed *= Big.div((Big.dec(0.95f).subtract(Big.dec(0.05f).multiply(Big.dec(buffedLvl())))), Big.dec(glyph.procChanceMultiplier(owner))).floatValue();
		} else if (hasGlyph(Flow.class, owner) && Dungeon.level.water[owner.pos]){
			speed *= (Big.dec(1.25f).add(Big.dec(0.0005f).multiply(Big.dec(buffedLvl())))).multiply(Big.dec(glyph.procChanceMultiplier(owner))).floatValue();
		}
		
		if (hasGlyph(Bulk.class, owner) &&
				(Dungeon.level.map[owner.pos] == Terrain.DOOR
						|| Dungeon.level.map[owner.pos] == Terrain.OPEN_DOOR )) {
			speed /= 3f * RingOfArcana.enchantPowerMultiplier(owner);
		}
		
		return speed;
		
	}
	
	public float stealthFactor( Char owner, float stealth ){
		
		if (hasGlyph(Obfuscation.class, owner)){
			stealth += (Big.dec(1).add(Big.div(Big.dec(buffedLvl()), Big.dec(3f)))).multiply(Big.dec(glyph.procChanceMultiplier(owner))).floatValue();
		}
		
		return stealth;
	}

	@Override
	public int tier() {
		switch (Math.max(0, (tier-1) / 5)){
			case 0:
				return tier;
			case 1:
				return tier+8;
			case 2:
				return Math.round(tier*4f);
			case 3:
				return Math.round((tier+20)*5f);
			case 4:
				return Math.round((tier*10+75)*15f);
			case 5:
			default:
				return Math.round((tier*55+850)*95f);
		}
	}

	@Override
	public BigInteger level() {
		BigInteger level = super.level();
		//TODO warrior's seal upgrade should probably be considered here too
		// instead of being part of true level
		if (curseInfusionBonus) level = level.add(BigInteger.ONE.add(level.divide(BigInteger.valueOf(6))));
		return level;
	}
	
	@Override
	public Item upgrade() {
		return upgrade( false );
	}
	
	public Item upgrade( boolean inscribe ) {

		if (inscribe && (glyph == null || glyph.curse())){
			inscribe( Glyph.random() );
		}
		
		cursed = false;

		if (seal != null && (seal.level().compareTo(BigInteger.ZERO) == 0))
			seal.upgrade();

		return super.upgrade();
	}
	
	public BigInteger proc( Char attacker, Char defender, BigInteger damage ) {

		damage = GearEnhance.armorProc( this, attacker, defender, damage );
		
		if (glyph != null && defender.buff(MagicImmune.class) == null) {
			damage = glyph.proc( this, attacker, defender, damage );
		}
		
		if (!levelKnown && defender == Dungeon.hero) {
			float uses = Math.min( availableUsesToID, Talent.itemIDSpeedFactor(Dungeon.hero, this) );
			availableUsesToID -= uses;
			usesLeftToID -= uses;
			if (usesLeftToID <= 0) {
				if (ShardOfOblivion.passiveIDDisabled()){
					if (usesLeftToID > -1){
						GLog.p(Messages.get(ShardOfOblivion.class, "identify_ready"), name());
					}
					setIDReady();
				} else {
					identify();
					GLog.p(Messages.get(Armor.class, "identify"));
					Badges.validateItemLevelAquired(this);
				}
			}
		}
		
		return damage;
	}
	
	@Override
	public void onHeroGainExp(float levelPercent, Hero hero) {
		levelPercent *= Talent.itemIDSpeedFactor(hero, this);
		if (!levelKnown && isEquipped(hero) && availableUsesToID <= USES_TO_ID/2f) {
			//gains enough uses to ID over 0.5 levels
			availableUsesToID = Math.min(USES_TO_ID/2f, availableUsesToID + levelPercent * USES_TO_ID);
		}
	}
	
	@Override
	public String name() {
		return glyph != null && (cursedKnown || !glyph.curse()) ? glyph.name( super.name() ) : super.name();
	}
	
	@Override
	public String info() {
		String info = super.info();
		
		if (levelKnown) {

			info += "\n\n" + Messages.get(Armor.class, "curr_absorb", tier, DRMin(), DRMax(), STRReq());
			
			if (Dungeon.hero != null && (STRReq().compareTo(BigInteger.valueOf(Dungeon.hero.STR())) > 0)) {
				info += " " + Messages.get(Armor.class, "too_heavy");
			}
		} else {
			info += "\n\n" + Messages.get(Armor.class, "avg_absorb", tier, DRMin(BigInteger.ZERO), DRMax(BigInteger.ZERO), STRReq(BigInteger.ZERO));

			if (Dungeon.hero != null && (STRReq(BigInteger.ZERO).compareTo(BigInteger.valueOf(Dungeon.hero.STR())) > 0)) {
				info += " " + Messages.get(Armor.class, "probably_too_heavy");
			}
		}

		switch (augment) {
			case EVASION:
				info += " " + Messages.get(Armor.class, "evasion");
				break;
			case DEFENSE:
				info += " " + Messages.get(Armor.class, "defense");
				break;
			case NONE:
		}
		
		if (glyph != null  && (cursedKnown || !glyph.curse())) {
			info += "\n\n" +  Messages.capitalize(Messages.get(Armor.class, "inscribed", glyph.name()));
			info += " " + glyph.desc();
		}

		if (glyphHardened) info += "\n\n" + Messages.get(Armor.class, "glyph_hardened", Messages.decimalFormat("#.##", 100f * Weapon.hardenBoost(buffedLvl())));

		if (cursed && isEquipped( Dungeon.hero )) {
			info += "\n\n" + Messages.get(Armor.class, "cursed_worn");
		} else if (cursedKnown && cursed) {
			info += "\n\n" + Messages.get(Armor.class, "cursed");
		} else if (seal != null) {
			info += "\n\n" + Messages.get(Armor.class, "seal_attached", seal.maxShield(tier, level()));
		} else if (!isIdentified() && cursedKnown){
			if (glyph != null && glyph.curse()) {
				info += "\n\n" + Messages.get(Armor.class, "weak_cursed");
			} else {
				info += "\n\n" + Messages.get(Armor.class, "not_cursed");
			}
		}
		
		return info;
	}

	@Override
	public Emitter emitter() {
		if (seal == null) return super.emitter();
		Emitter emitter = new Emitter();
		emitter.pos(ItemSpriteSheet.film.width(image)/2f + 2f, ItemSpriteSheet.film.height(image)/3f);
		emitter.fillTarget = false;
		emitter.pour(Speck.factory( Speck.RED_LIGHT ), 0.6f);
		return emitter;
	}

	@Override
	public Item random() {
		//+0: 75% (3/4)
		//+1: 20% (4/20)
		//+2: 5%  (1/20)
		int n = 0;
		if (Random.Int(4) == 0) {
			n++;
			if (Random.Int(5) == 0) {
				n++;
			}
		}
		level(BigInteger.valueOf(Modifiers.lootQuality(n)));

		//we use a separate RNG here so that variance due to things like parchment scrap
		//does not affect levelgen
		Random.pushGenerator(Random.Long());

			//30% chance to be cursed
			//15% chance to be inscribed
			float effectRoll = Dungeon.Float();
			if (effectRoll < 0.3f * ParchmentScrap.curseChanceMultiplier() * Modifiers.get(Modifiers.CURSE_CHANCE)) {
				inscribe(Glyph.randomCurse());
				cursed = true;
			} else if (effectRoll >= 1f - (0.15f * ParchmentScrap.enchantChanceMultiplier() * Modifiers.get(Modifiers.ENCHANT_CHANCE))){
				inscribe();
			}
		tier += Dungeon.cycle * 5;

		Random.popGenerator();

		return this;
	}

	public BigInteger STRReq(){
		return STRReq(level()).add(BigInteger.valueOf(Modifiers.strReqBonus()));
	}

	public BigInteger STRReq(BigInteger lvl){
		BigInteger req = STRReq(tier, lvl);
		if (masteryPotionBonus){
			req = req.subtract(BigInteger.valueOf(2));
		}
		return req;
	}

	protected static BigInteger STRReq(int tier, BigInteger lvl){
		lvl = BigInteger.ZERO.max(lvl);

		//strength req decreases at +1,+3,+6,+10,etc.
		return BigInteger.valueOf((8 + Math.round(tier * 2)) - (int)(Math.sqrt(BigInteger.valueOf(8).multiply(lvl).add(BigInteger.ONE).doubleValue()) - 1)/2);
	}
	
	@Override
	public BigInteger value() {
		if (seal != null) return BigInteger.ZERO;

		BigInteger price = BigInteger.valueOf(20 * tier);
		if (hasGoodGlyph()) {
			price = Big.trunc(Big.dec(price).multiply(Big.dec(1.5)));
		}
		if (cursedKnown && (cursed || hasCurseGlyph())) {
			price = price.divide(BigInteger.valueOf(2));
		}
		if (levelKnown && (level().compareTo(BigInteger.ZERO) > 0)) {
			price = price.multiply(((level().add(BigInteger.ONE))));
		}
		if ((price.compareTo(BigInteger.ONE) < 0)) {
			price = BigInteger.ONE;
		}
		return price.multiply(getRarityMultiplier());
	}

	public Armor inscribe( Glyph glyph ) {
		if (glyph == null || !glyph.curse()) curseInfusionBonus = false;
		this.glyph = glyph;
		if (Dungeon.hero != null && glyph != null) GlyphTracker.attach(Dungeon.hero);
		updateQuickslot();
		//the hero needs runic transference to actually transfer, but we still attach the glyph here
		// in case they take that talent in the future
		if (seal != null){
			seal.setGlyph(glyph);
		}
		if (glyph != null && isIdentified() && Dungeon.hero != null
				&& Dungeon.hero.isAlive() && Dungeon.hero.belongings.contains(this)){
			Catalog.setSeen(glyph.getClass());
		}
		return this;
	}

	public Armor inscribe() {

		Class<? extends Glyph> oldGlyphClass = glyph != null ? glyph.getClass() : null;
		Glyph gl = Glyph.random( oldGlyphClass );

		return inscribe( gl );
	}

	public boolean hasGlyph(Class<?extends Glyph> type, Char owner) {
		if (glyph == null || owner.buff(MagicImmune.class) != null) return false;
		if (glyph.getClass() == type) return true;
		return glyph instanceof Constellation && ((Constellation) glyph).holds(type);
	}

	//these are not used to process specific glyph effects, so magic immune doesn't affect them
	public boolean hasGoodGlyph(){
		return glyph != null && !glyph.curse();
	}

	public boolean hasCurseGlyph(){
		return glyph != null && glyph.curse();
	}
	
	@Override
	public ItemSprite.Glowing glowing() {
		return glyph != null && (cursedKnown || !glyph.curse()) ? glyph.glowing() : null;
	}
	
	public static abstract class Glyph implements Bundlable {
		
		public static final Class<?>[] common = new Class<?>[]{
				Obfuscation.class, Viscosity.class, Potential.class,
				Fortitude.class, Patience.class };

		public static final Class<?>[] uncommon = new Class<?>[]{
				Brimstone.class, Stone.class, Entanglement.class,
				Repulsion.class, Camouflage.class, Flow.class,
                Frostbite.class, Recoil.class, Mirage.class,
				Siphon.class};

		public static final Class<?>[] rare = new Class<?>[]{
				Affection.class, AntiMagic.class, Thorns.class,
				Stride.class, Constellation.class };

		public static final float[] typeChances = new float[]{
				50, //12.5% each
				40, //6.67% each
				10  //3.33% each
		};

		public static final Class<?>[] curses = new Class<?>[]{
				AntiEntropy.class, Corrosion.class, Displacement.class, Metabolism.class,
				Multiplicity.class, Stench.class, Overgrowth.class, Bulk.class, Swiftness.class
		};
		
		public abstract BigInteger proc( Armor armor, Char attacker, Char defender, BigInteger damage );

		protected float procChanceMultiplier( Char defender ){
			return genericProcChanceMultiplier( defender );
		}

		public static float genericProcChanceMultiplier( Char defender ){
			return RingOfArcana.enchantPowerMultiplier(defender);
		}

		public String name() {
			if (!curse())
				return name( Messages.get(this, "glyph") );
			else
				return name( Messages.get(Item.class, "curse"));
		}
		
		public String name( String armorName ) {
			return Messages.get(this, "name", armorName);
		}

		public String desc() {
			return Messages.get(this, "desc");
		}

		public boolean curse() {
			return false;
		}
		
		@Override
		public void restoreFromBundle( Bundle bundle ) {
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
		}
		
		public abstract ItemSprite.Glowing glowing();

		@SuppressWarnings("unchecked")
		public static Glyph random( Class<? extends Glyph> ... toIgnore ) {
			switch(Random.chances(typeChances)){
				case 0: default:
					return randomCommon( toIgnore );
				case 1:
					return randomUncommon( toIgnore );
				case 2:
					return randomRare( toIgnore );
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Glyph randomCommon( Class<? extends Glyph> ... toIgnore ){
			ArrayList<Class<?>> glyphs = new ArrayList<>(Arrays.asList(common));
			glyphs.removeAll(Arrays.asList(toIgnore));
			if (glyphs.isEmpty()) {
				return random();
			} else {
				return (Glyph) Reflection.newInstance(Random.element(glyphs));
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Glyph randomUncommon( Class<? extends Glyph> ... toIgnore ){
			ArrayList<Class<?>> glyphs = new ArrayList<>(Arrays.asList(uncommon));
			glyphs.removeAll(Arrays.asList(toIgnore));
			if (glyphs.isEmpty()) {
				return random();
			} else {
				return (Glyph) Reflection.newInstance(Random.element(glyphs));
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Glyph randomRare( Class<? extends Glyph> ... toIgnore ){
			ArrayList<Class<?>> glyphs = new ArrayList<>(Arrays.asList(rare));
			glyphs.removeAll(Arrays.asList(toIgnore));
			if (glyphs.isEmpty()) {
				return random();
			} else {
				return (Glyph) Reflection.newInstance(Random.element(glyphs));
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Glyph randomCurse( Class<? extends Glyph> ... toIgnore ){
			ArrayList<Class<?>> glyphs = new ArrayList<>(Arrays.asList(curses));
			glyphs.removeAll(Arrays.asList(toIgnore));
			if (glyphs.isEmpty()) {
				return random();
			} else {
				return (Glyph) Reflection.newInstance(Random.element(glyphs));
			}
		}
		
	}
}
