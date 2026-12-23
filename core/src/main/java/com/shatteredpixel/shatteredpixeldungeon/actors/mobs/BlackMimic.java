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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;



import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BlazingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ConfusionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ToxicTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.BlackMimicLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DistortionTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MimicSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.currency.RunReward;
import com.watabou.utils.Rect;
import com.watabou.utils.RectF;

import java.util.ArrayList;

import static com.shatteredpixel.shatteredpixeldungeon.levels.BlackMimicLevel.mainArena;

public class BlackMimic extends Mob {

	{
		//TODO improved sprite
		spriteClass = MimicSprite.Black.class;

		int powerLevel = Dungeon.hero != null ? Dungeon.hero.lvl : 0;

		HP = HT = Big.of(((bossMaxHPMulti + 1) * (900 + Math.round(powerLevel*32*Math.pow(7, Dungeon.cycle)))));
		EXP = Dungeon.getCycleMultiplier(BigInteger.valueOf(2000));
		defenseSkill = BigInteger.valueOf(20 + powerLevel / 3 * 2);

		properties.add(Property.BOSS);
		properties.add(Property.INORGANIC);
		properties.add(Property.DEMONIC);
		properties.add(Property.UNDEAD);
		properties.add(Property.LARGE);
	}

	@Override
	public BigInteger damageRoll() {
		BigInteger dmg = Big.normalRange(Big.roundD(Dungeon.hero.lvl*4*Math.pow(7, Dungeon.cycle)), Big.roundD(Dungeon.hero.lvl*32*Math.pow(7, Dungeon.cycle)));
		if (enraged) dmg = dmg.multiply(BigInteger.valueOf(3)).divide(BigInteger.valueOf(2));
		return dmg;
	}

	@Override
	public BigInteger attackSkill(Char target ) {
		return BigInteger.valueOf(30 + Math.round(Dungeon.hero.lvl * 1.25f));
	}

	@Override
	public BigInteger cycledDrRoll() {
		BigInteger dr = Big.normalRange(Big.roundD(Dungeon.hero.lvl*0.8d*Math.pow(7, Dungeon.cycle)), Big.roundD(Dungeon.hero.lvl*2.25d*Math.pow(7, Dungeon.cycle)));
		if (enraged) dr = dr.multiply(BigInteger.valueOf(3)).divide(BigInteger.valueOf(2));
		return dr;
	}

	public int pylonsActivated = 0;
	public boolean supercharged = false;
	public boolean chargeAnnounced = false;
	public boolean isCopy = false;

	private int turnsSinceLastAbility = -1;
	private int abilityCooldown = Random.NormalIntRange(MIN_COOLDOWN, MAX_COOLDOWN);

	private static final int MIN_COOLDOWN = 1;
	private static final int MAX_COOLDOWN = 6;

	private int lastAbility = 0;
	private static final int NONE = 0;
	private static final int GAS = 1;
	private static final int ROCKS = 2;
	private static final int BOMB = 3;
    private static final int SUMMON = 4;
    private static final int MIRROR = 5;
    private static final int PULSE = 6;
    private static final int BARRAGE = 7;
    private static final int LANCE = 8;
    private static final int BLINK = 9;
    private static final int REPAIR = 10;
    private static final int PULL = 11;
    private static final int HEX = 12;
    private static final int NOVA = 13;
    private static final int DRAIN = 14;
    private static final int DARKNESS = 15;
    private static final int MINEFIELD = 16;
    private static final int GAS_RING = 17;
    private static final int OVERCLOCK = 18;
    private static final int SCATTER = 19;
    private static final int SLOW_FIELD = 20;
    private static final int BROOD = 21;
    private static final int EMP = 22;
    private static final int INFERNO = 23;
    private static final int DEEP_FREEZE = 24;
    private static final int SNARE = 25;
    private static final int HAZE = 26;
    private static final int DEMOLITION = 27;
    private static final int STORM = 28;
    private static final int MIASMA = 29;
    private static final int PACK = 30;
    private static final int FLAMEWALL = 31;
    private static final int TESLA = 32;

    private boolean skipVent = false;

    private static final int[] BASE_POOL = {GAS, ROCKS, BOMB, SUMMON, MIRROR};
    private static final int[] ENRAGED_POOL = {GAS, ROCKS, BOMB, SUMMON, MIRROR, PULSE, BARRAGE, LANCE, BLINK, REPAIR, PULL, HEX,
            NOVA, DRAIN, DARKNESS, MINEFIELD, GAS_RING, OVERCLOCK, SCATTER, SLOW_FIELD, BROOD, EMP,
            INFERNO, DEEP_FREEZE, SNARE, HAZE, DEMOLITION, STORM, MIASMA, PACK, FLAMEWALL, TESLA};

    private boolean enraged = false;
    private static final String ENRAGED = "enraged";

	private static final String PYLONS_ACTIVATED = "pylons_activated";
	private static final String SUPERCHARGED = "supercharged";
	private static final String CHARGE_ANNOUNCED = "charge_announced";

	private static final String TURNS_SINCE_LAST_ABILITY = "turns_since_last_ability";
	private static final String ABILITY_COOLDOWN = "ability_cooldown";

	private static final String LAST_ABILITY = "last_ability";
    private static final String COPY = "fool";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PYLONS_ACTIVATED, pylonsActivated);
		bundle.put(SUPERCHARGED, supercharged);
		bundle.put(CHARGE_ANNOUNCED, chargeAnnounced);
		bundle.put(TURNS_SINCE_LAST_ABILITY, turnsSinceLastAbility);
		bundle.put(ABILITY_COOLDOWN, abilityCooldown);
		bundle.put(LAST_ABILITY, lastAbility);
		bundle.put(COPY, isCopy);
		bundle.put(ENRAGED, enraged);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		pylonsActivated = bundle.getInt(PYLONS_ACTIVATED);
		supercharged = bundle.getBoolean(SUPERCHARGED);
		chargeAnnounced = bundle.getBoolean(CHARGE_ANNOUNCED);
		turnsSinceLastAbility = bundle.getInt(TURNS_SINCE_LAST_ABILITY);
		abilityCooldown = bundle.getInt(ABILITY_COOLDOWN);
		lastAbility = bundle.getInt(LAST_ABILITY);
		isCopy = bundle.getBoolean(COPY);
		enraged = bundle.getBoolean(ENRAGED);

		if (turnsSinceLastAbility != -1){
			BossHealthBar.assignBoss(this);
			if (!supercharged && pylonsActivated == 2) BossHealthBar.bleed(true);
		}
	}

	@Override
	protected boolean act() {
		GameScene.add(Blob.seed(pos, BigInteger.ZERO, FallingRocks.class));
		GameScene.add(Blob.seed(pos, BigInteger.ZERO, CorrosiveGas.class));


		if (enraged && !supercharged && !isCopy){
			BigInteger cap = HT.divide(BigInteger.TEN);
			Barrier regen = Buff.affect(this, Barrier.class);
			if (regen.shielding().compareTo(cap) < 0){
				regen.incShield(BigInteger.ONE.max(HT.divide(BigInteger.valueOf(400))));
			}
		}

		//ability logic only triggers if DM is not supercharged
		if (!supercharged || isCopy){
			if (turnsSinceLastAbility >= 0) turnsSinceLastAbility++;

			//in case DM-300 hasn't been able to act yet
			if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
				fieldOfView = new boolean[Dungeon.level.length()];
				Dungeon.level.updateFieldOfView( this, fieldOfView );
			}

			//determine if DM can reach its enemy
			boolean canReach;
			if (enemy == null){
				if (Dungeon.level.adjacent(pos, Dungeon.hero.pos)){
					canReach = true;
				} else {
					canReach = (Dungeon.findStep(this, Dungeon.hero.pos, Dungeon.level.openSpace, fieldOfView, true) != -1);
				}
			} else {
				if (Dungeon.level.adjacent(pos, enemy.pos)){
					canReach = true;
				} else {
					canReach = (Dungeon.findStep(this, enemy.pos, Dungeon.level.openSpace, fieldOfView, true) != -1);
				}
			}

			if (state != HUNTING){
				if (Dungeon.hero.invisible <= 0 && canReach){
					beckon(Dungeon.hero.pos);
				}
			} else {

				if (enemy == null) enemy = Dungeon.hero;

				if (!canReach){

					if (fieldOfView[enemy.pos] && turnsSinceLastAbility >= MIN_COOLDOWN){

						lastAbility = Random.oneOf(GAS, SUMMON);
						turnsSinceLastAbility = 0;
						//if (!Dungeon.isChallenged(Challenges.STRONGER_BOSSES))
							spend(TICK);

						if (!isCopy)
							GLog.w(Messages.get(this, "vent"));
						if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
							sprite.zap(enemy.pos);
							return false;
						} else {
							ventGas(enemy);
							Sample.INSTANCE.play(Assets.Sounds.GAS);
							return true;
						}

					}

				} else {
					if (turnsSinceLastAbility > abilityCooldown) {

						int[] pool = enraged && !isCopy ? ENRAGED_POOL : BASE_POOL;
						lastAbility = pool[Random.Int(pool.length)];

						//doesn't spend a turn if enemy is at a distance
						if (Dungeon.level.adjacent(pos, enemy.pos)){
							spend(TICK);
						}

						turnsSinceLastAbility = 0;
						abilityCooldown = enraged && !isCopy
								? Random.IntRange(MIN_COOLDOWN, MAX_COOLDOWN)
								: Random.NormalIntRange(MIN_COOLDOWN, MAX_COOLDOWN);
						abilityCooldown = Math.max(0, abilityCooldown - pylonsActivated*2 - (enraged ? 2 : 0));

						if (lastAbility == GAS) {
							if (!isCopy)
								GLog.w(Messages.get(this, "vent"));
							if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
								sprite.zap(enemy.pos);
								return false;
							} else {
								ventGas(enemy);
								Sample.INSTANCE.play(Assets.Sounds.GAS);
								return true;
							}
						} else if (lastAbility == ROCKS) {
							if (!isCopy)
								GLog.w(Messages.get(this, "rocks"));
							if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
                                ((MimicSprite.Black)sprite).slam(enemy.pos);
								return false;
							} else {
								dropRocks(enemy);
								Sample.INSTANCE.play(Assets.Sounds.ROCKS);
								return true;
							}
						} else if (lastAbility == BOMB){
							if (!isCopy)
                            	GLog.w(Messages.get(this, "bomb"));
                            if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
                                ((MimicSprite.Black)sprite).throww(enemy.pos);
                                return false;
                            } else {
                                Tengu.throwBomb(this, Dungeon.hero);
                                return true;
                            }
                        } else if (lastAbility == SUMMON) {
							if (!isCopy)
                            	GLog.w(Messages.get(this, "summon"));
							int summonAmount = 1;
							if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)){
								summonAmount = Random.Int(1, 3);
							}
							for (int i = 0; i < summonAmount; i++) {
								DistortionTrap trap = new DistortionTrap();
								do {
									trap.pos = Dungeon.level.pointToCell(Random.element(mainArena.getPoints()));
								} while (!Dungeon.level.openSpace[trap.pos] || Dungeon.level.map[trap.pos] == Terrain.EMPTY_SP);
								trap.activate();
							}

                            return true;
                        } else if (lastAbility >= LANCE) {
							if (!Dungeon.level.adjacent(pos, enemy.pos)) spend(TICK);
							useSpecial(lastAbility);
							return true;
						} else if (lastAbility == PULSE) {
							GLog.w(Messages.get(this, "pulse"));
							pulse();
							return true;
						} else if (lastAbility == BARRAGE) {
							GLog.w(Messages.get(this, "barrage"));
							for (int i = 0; i < 3; i++) {
								Tengu.throwBomb(this, enemy);
							}
							return true;
						} else {
                            ArrayList<Integer> respawnPoints = new ArrayList<>();

                            for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
                                int p = pos + PathFinder.NEIGHBOURS8[i];
                                if (Actor.findChar( p ) == null && Dungeon.level.passable[p]) {
                                    respawnPoints.add( p );
                                }
                            }
                            if (!respawnPoints.isEmpty()) {
								float chance = 0.5f;
								if (isCopy) chance /= 2;
                                if (Random.Float() < chance) {
                                    BlackMimic mimic = new BlackMimic();
                                    int index = Random.index( respawnPoints );
                                    mimic.isCopy = true;
                                    GameScene.add( mimic );
                                    ScrollOfTeleportation.appear( mimic, respawnPoints.get( index ) );
                                } else {
                                    GoldenMimic mimic = new GoldenMimic();
                                    mimic.setLevel( Dungeon.escalatingDepth() );
                                    int index = Random.index( respawnPoints );
                                    GameScene.add( mimic );
                                    ScrollOfTeleportation.appear( mimic, respawnPoints.get( index ) );
                                }
                            }
                        }
					}
				}
			}
		} else {

			if (!chargeAnnounced){
				yell(Messages.get(this, "supercharged"));
				chargeAnnounced = true;
			}

			if (state == WANDERING && Dungeon.hero.invisible <= 0){
				beckon(Dungeon.hero.pos);
				state = HUNTING;
				enemy = Dungeon.hero;
			}

		}

		return super.act();
	}

	@Override
	protected Char chooseEnemy() {
		Char enemy = super.chooseEnemy();
		if (supercharged && enemy == null){
			enemy = Dungeon.hero;
		}
		return enemy;
	}

	@Override
	public void move(int step) {
		super.move(step);

		Camera.main.shake( supercharged ? 6 : 1, 0.25f );

		if (Dungeon.level.map[step] == Terrain.INACTIVE_TRAP && state == HUNTING) {

			//don't gain energy from cells that are energized
			if ((BlackMimicLevel.PylonEnergy.volumeAt(pos, BlackMimicLevel.PylonEnergy.class).compareTo(BigInteger.ZERO) > 0)){
				return;
			}

			if (Dungeon.level.heroFOV[step]) {
				if (buff(Barrier.class) == null && !isCopy) {
					GLog.w(Messages.get(this, "shield"));
				}
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				sprite.emitter().start(SparkParticle.STATIC, 0.05f, 20);
			}

			Buff.affect(this, Barrier.class).setShield( BigInteger.valueOf(30).add((HT.subtract(HP)).divide(BigInteger.TEN)));

		}
	}

	@Override
	public float speed() {
		return (Dungeon.hero != null ? Dungeon.hero.speed() : super.speed()) * (supercharged ? 3 : 1) * (enraged ? 1.5f : 1f);
	}

	@Override
	public float attackDelay() {
		return Math.min(25f, (Dungeon.hero != null ? Dungeon.hero.attackDelay() : super.attackDelay()) / (enraged ? 1.3f : 1f));
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			turnsSinceLastAbility = 0;
			if (!isCopy)
				yell(Messages.get(this, "notice"));
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
	}

	public void onZapComplete(){
		if (skipVent){
			skipVent = false;
			next();
			return;
		}
		ventGas(enemy);
		next();
	}

	public void ventGas( Char target ){
		if (target != null) {
			Dungeon.hero.interrupt();

			int gasVented = 0;

			Ballistica trajectory = new Ballistica(pos, target.pos, Ballistica.STOP_TARGET);

			for (int i : trajectory.subPath(0, trajectory.collisionPos)) {
				GameScene.add(Blob.seed(i, BigInteger.valueOf(200), CorrosoGas.class).setStr(Dungeon.escalatingDepth().divide(BigInteger.valueOf(2))));
				gasVented += 20;
			}

			GameScene.add(Blob.seed(trajectory.collisionPos, BigInteger.valueOf(290), CorrosoGas.class).setStr(Dungeon.escalatingDepth().divide(BigInteger.valueOf(2))));

			if (gasVented < 250) {
				int toVentAround = (int) Math.ceil((250 - gasVented) / 8f);
				for (int i : PathFinder.NEIGHBOURS8) {
					GameScene.add(Blob.seed(trajectory.collisionPos + i, BigInteger.valueOf(toVentAround), CorrosoGas.class).setStr(Dungeon.escalatingDepth().divide(BigInteger.valueOf(2))));
				}
			}
		}
	}

	private void useSpecial( int ability ){
		Char target = enemy != null ? enemy : Dungeon.hero;
		switch (ability){
			case LANCE: {
				GLog.w(Messages.get(this, "lance"));
				Ballistica line = new Ballistica(pos, target.pos, Ballistica.WONT_STOP);
				int reach = Math.min(line.dist, 12);
				for (int i = 1; i <= reach; i++){
					int c = line.path.get(i);
					if (Dungeon.level.solid[c]) break;
					CellEmitter.get(c).burst(SparkParticle.FACTORY, 4);
					Char ch = Actor.findChar(c);
					if (ch != null && ch != this && !(ch instanceof BlackMimic)){
						ch.damage(damageRoll().divide(BigInteger.valueOf(2)), this);
					}
				}
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				Dungeon.hero.interrupt();
				break;
			}
			case BLINK: {
				GLog.w(Messages.get(this, "blink"));
				ArrayList<Integer> spots = new ArrayList<>();
				for (int i : PathFinder.NEIGHBOURS8){
					int p = target.pos + i;
					if (Dungeon.level.passable[p] && Actor.findChar(p) == null) spots.add(p);
				}
				if (!spots.isEmpty()) ScrollOfTeleportation.appear(this, Random.element(spots));
				break;
			}
			case REPAIR: {
				GLog.w(Messages.get(this, "repair"));
				BigInteger heal = HT.divide(BigInteger.valueOf(20));
				HP = HP.add(heal).min(HT);
				Buff.affect(this, Barrier.class).incShield(heal);
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "repair_status"));
				break;
			}
			case PULL: {
				GLog.w(Messages.get(this, "pull"));
				ArrayList<Integer> spots = new ArrayList<>();
				for (int i : PathFinder.NEIGHBOURS8){
					int p = pos + i;
					if (Dungeon.level.passable[p] && Actor.findChar(p) == null) spots.add(p);
				}
				if (!spots.isEmpty()){
					ScrollOfTeleportation.appear(Dungeon.hero, Random.element(spots));
					Dungeon.observe();
					Dungeon.hero.interrupt();
				}
				break;
			}
			case NOVA: {
				GLog.w(Messages.get(this, "nova"));
				for (Char ch : Actor.chars().toArray(new Char[0])){
					if (ch == this || ch instanceof BlackMimic || ch.alignment == alignment) continue;
					if (Dungeon.level.distance(pos, ch.pos) <= 3){
						ch.damage(damageRoll().divide(BigInteger.valueOf(3)), this);
					}
				}
				for (int i : PathFinder.NEIGHBOURS8){
					CellEmitter.get(pos + i).burst(SparkParticle.FACTORY, 4);
				}
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				Camera.main.shake(4, 0.4f);
				Dungeon.hero.interrupt();
				break;
			}
			case DRAIN: {
				GLog.w(Messages.get(this, "drain"));
				BigInteger dmg = damageRoll().divide(BigInteger.valueOf(4));
				Dungeon.hero.damage(dmg, this);
				HP = HP.add(dmg).min(HT);
				Dungeon.hero.interrupt();
				break;
			}
			case DARKNESS: {
				GLog.w(Messages.get(this, "darkness"));
				Buff.prolong(Dungeon.hero, Blindness.class, 6f);
				break;
			}
			case MINEFIELD: {
				GLog.w(Messages.get(this, "minefield"));
				for (int n = 0; n < 12; n++){
					int c = target.pos + Random.IntRange(-4, 4) + Random.IntRange(-4, 4) * Dungeon.level.width();
					if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c] || c == target.pos) continue;
					GameScene.add(Blob.seed(c, BigInteger.valueOf(3), FallingRocks.class));
				}
				Dungeon.hero.interrupt();
				break;
			}
			case GAS_RING: {
				GLog.w(Messages.get(this, "gas_ring"));
				for (int i : PathFinder.NEIGHBOURS8){
					int c = target.pos + i;
					if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c]) continue;
					GameScene.add(Blob.seed(c, BigInteger.valueOf(80), CorrosoGas.class).setStr(Dungeon.escalatingDepth().divide(BigInteger.valueOf(2))));
				}
				Dungeon.hero.interrupt();
				break;
			}
			case OVERCLOCK: {
				GLog.w(Messages.get(this, "overclock"));
				Buff.prolong(this, Haste.class, 6f);
				if (sprite != null) sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "overclock_status"));
				break;
			}
			case SCATTER: {
				GLog.w(Messages.get(this, "scatter"));
				ArrayList<Integer> spots = new ArrayList<>();
				for (int c = 0; c < Dungeon.level.length(); c++){
					if (Dungeon.level.passable[c] && !Dungeon.level.solid[c] && Actor.findChar(c) == null
							&& Dungeon.level.distance(pos, c) >= 5 && Dungeon.level.distance(pos, c) <= 12
							&& Dungeon.level.map[c] != Terrain.CHASM){
						spots.add(c);
					}
				}
				if (!spots.isEmpty()){
					ScrollOfTeleportation.appear(Dungeon.hero, Random.element(spots));
					Dungeon.observe();
					Dungeon.hero.interrupt();
				}
				break;
			}
			case SLOW_FIELD: {
				GLog.w(Messages.get(this, "slow_field"));
				Buff.prolong(Dungeon.hero, Slow.class, 6f);
				break;
			}
			case BROOD: {
				GLog.w(Messages.get(this, "brood"));
				int made = 0;
				for (int i : PathFinder.NEIGHBOURS8){
					if (made >= 2) break;
					int p = pos + i;
					if (!Dungeon.level.passable[p] || Actor.findChar(p) != null) continue;
					GoldenMimic mimic = new GoldenMimic();
					mimic.setLevel(Dungeon.escalatingDepth());
					GameScene.add(mimic);
					ScrollOfTeleportation.appear(mimic, p);
					made++;
				}
				break;
			}
			case INFERNO: trapOnTarget(new BlazingTrap(), target, 1, "inferno"); break;
			case DEEP_FREEZE: trapOnTarget(new FrostTrap(), target, 0, "deep_freeze"); break;
			case SNARE: trapOnTarget(new GrippingTrap(), target, 0, "snare"); break;
			case HAZE: trapOnTarget(new ConfusionTrap(), target, 0, "haze"); break;
			case DEMOLITION: trapOnTarget(new ExplosiveTrap(), target, 2, "demolition"); break;
			case STORM: trapOnTarget(new StormTrap(), target, 0, "storm"); break;
			case MIASMA: trapOnTarget(new ToxicTrap(), target, 0, "miasma"); break;
			case PACK: trapOnTarget(new SummoningTrap(), target, 0, "pack"); break;
			case FLAMEWALL: {
				GLog.w(Messages.get(this, "flamewall"));
				skipVent = true;
				if (!Tengu.throwFire(this, target)) skipVent = false;
				break;
			}
			case TESLA: {
				GLog.w(Messages.get(this, "tesla"));
				skipVent = true;
				if (!Tengu.throwShocker(this, target)) skipVent = false;
				break;
			}
			case EMP: {
				GLog.w(Messages.get(this, "emp"));
				for (Buff b : Dungeon.hero.buffs().toArray(new Buff[0])){
					if (b.type == Buff.buffType.POSITIVE) b.detach();
				}
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				break;
			}
			default: {
				GLog.w(Messages.get(this, "hex"));
				Buff.prolong(Dungeon.hero, Weakness.class, 10f);
				Buff.prolong(Dungeon.hero, Vulnerable.class, 8f);
				Buff.prolong(Dungeon.hero, Hex.class, 6f);
				Buff.prolong(Dungeon.hero, Cripple.class, 4f);
				break;
			}
		}
	}

	private void trapOnTarget( Trap trap, Char target, int extra, String key ){
		GLog.w(Messages.get(this, key));
		trap.set(target.pos).activate();
		for (int n = 0; n < extra; n++){
			int c = target.pos + PathFinder.NEIGHBOURS8[Random.Int(8)];
			if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c]) continue;
			try {
				Trap more = trap.getClass().getDeclaredConstructor().newInstance();
				more.set(c).activate();
			} catch (Exception e){
				break;
			}
		}
		Dungeon.hero.interrupt();
	}

	private void pulse(){
		Dungeon.hero.interrupt();
		int safe = pos + PathFinder.NEIGHBOURS8[Random.Int(8)];
		for (int dx = -3; dx <= 3; dx++){
			for (int dy = -3; dy <= 3; dy++){
				if (dx == 0 && dy == 0) continue;
				int c = pos + dx + dy * Dungeon.level.width();
				if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c] || c == safe) continue;
				GameScene.add(Blob.seed(c, BigInteger.valueOf(2), FallingRocks.class));
			}
		}
		for (int i : PathFinder.NEIGHBOURS8){
			GameScene.add(Blob.seed(pos + i, BigInteger.valueOf(60), CorrosoGas.class).setStr(Dungeon.escalatingDepth().divide(BigInteger.valueOf(2))));
		}
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		Camera.main.shake(5, 0.5f);
	}

	private void enrage(){
		if (enraged || isCopy) return;
		enraged = true;
		HT = HT.multiply(BigInteger.valueOf(3)).divide(BigInteger.valueOf(2));
		BigInteger floor = HT.multiply(BigInteger.valueOf(4)).divide(BigInteger.TEN);
		if (HP.compareTo(floor) < 0) HP = floor;
		yell(Messages.get(this, "enraged"));
		if (sprite != null) {
			sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "enraged_status"));
			Camera.main.shake(10, 1f);
		}
	}

	public void onSlamComplete(){
		dropRocks(enemy);
		next();
	}

    public void onThrowComplete(){
        Tengu.throwBomb(this, enemy);
        next();
    }

	public void dropRocks( Char target ) {

		if (target != null) {
			Dungeon.hero.interrupt();
			final int rockCenter;

			if (Dungeon.level.adjacent(pos, target.pos)){
				int oppositeAdjacent = target.pos + (target.pos - pos);
				Ballistica trajectory = new Ballistica(target.pos, oppositeAdjacent, Ballistica.MAGIC_BOLT);
				WandOfBlastWave.throwChar(target, trajectory, BigInteger.valueOf(2), false, true, getClass());
				if (target == Dungeon.hero){
					Dungeon.hero.interrupt();
				}
				rockCenter = trajectory.path.get(Math.min(trajectory.dist, 2));
			} else {
				rockCenter = target.pos;
			}

			//we handle this through an actor as it gives us fine-grainted control over when the blog acts vs. when the hero acts
			//FIXME this is really messy to just get some fine-grained control. would be nice to build this into blob functionality, or just not use blobs for this at all
			Actor a = new Actor() {

				{
					actPriority = HERO_PRIO+1;
				}

				@Override
				protected boolean act() {

					//pick an adjacent cell to the hero as a safe cell. This cell is less likely to be in a wall or containing hazards
					int safeCell;
					do {
						safeCell = rockCenter + PathFinder.NEIGHBOURS8[Random.Int(8)];
					} while (safeCell == pos
							|| (Dungeon.level.solid[safeCell] && Random.Int(2) == 0)
							|| ((Blob.volumeAt(safeCell, BlackMimicLevel.PylonEnergy.class).compareTo(BigInteger.ZERO) > 0) && Random.Int(2) == 0));

					int start = rockCenter - Dungeon.level.width() * 3 - 3;
					int pos;
					for (int y = 0; y < 7; y++) {
						pos = start + Dungeon.level.width() * y;
						for (int x = 0; x < 7; x++) {
							if (!Dungeon.level.insideMap(pos)) {
								pos++;
								continue;
							}
							//add rock cell to pos, if it is not solid, and isn't the safecell
							if (!Dungeon.level.solid[pos] && pos != safeCell && Random.Int(Dungeon.level.distance(rockCenter, pos)) == 0) {
								//don't want to overly punish players with slow move or attack speed
								GameScene.add(Blob.seed(pos, BigInteger.ONE, FallingRocks.class));
							}
							pos++;
						}
					}
					Actor.remove(this);
					return true;
				}
			};
			Actor.addDelayed(a, Math.min(target.cooldown(), 2*TICK));
		}

	}

	private boolean invulnWarned = false;

	@Override
	public void damage(BigInteger dmg, Object src) {
		switch (pylonsActivated){
			case 1: dmg = Big.trunc(Big.dec(dmg).multiply(Big.dec(0.66d))); break;
			case 2: dmg = Big.trunc(Big.dec(dmg).multiply(Big.dec(0.33d))); break;
		}
		if (enraged){
			BigInteger cap = BigInteger.ONE.max(HT.divide(BigInteger.valueOf(20)));
			if (dmg.compareTo(cap) > 0) dmg = cap;
		}
		super.damage(dmg, src);
		if (isInvulnerable(src.getClass())){
			return;
		}

		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null && !isImmune(src.getClass())) lock.addTime(dmg.floatValue());

		BigInteger threshold = HT.divide(BigInteger.valueOf(3)).multiply(BigInteger.valueOf((2- pylonsActivated)));

		if ((HP.compareTo(threshold) < 0)){
			HP = threshold;
			supercharge();
		}

	}

	@Override
	public boolean isInvulnerable(Class effect) {
		if (supercharged && !invulnWarned){
			invulnWarned = true;
			GLog.w(Messages.get(this, "charging_hint"));
		}
		if (isCopy) return true;
		return supercharged;
	}

	public void supercharge(){
		supercharged = true;
		((BlackMimicLevel)Dungeon.level).activatePylon();
		pylonsActivated++;

		spend(1f);
		yell(Messages.get(this, "charging"));
		sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
		chargeAnnounced = false;

	}

	public boolean isSupercharged(){
		return supercharged;
	}

	public void loseSupercharge(){
		supercharged = false;
		sprite.resetColor();

		if (pylonsActivated < 2){
			yell(Messages.get(this, "charge_lost"));
		} else {
			yell(Messages.get(this, "pylons_destroyed"));
			enrage();
			BossHealthBar.bleed(true);
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.fadeOut(0.5f, new Callback() {
						@Override
						public void call() {
							Music.INSTANCE.play(Assets.Music.BLACK_MIMIC_BOSS_FINALE, true);
						}
					});
				}
			});
		}
	}

	@Override
	public boolean isAlive() {
		return (HP.compareTo(BigInteger.ZERO) > 0) || pylonsActivated < 2;
	}

	@Override
	public void die( Object cause ) {

		super.die( cause );
		if (!isCopy) {
			GameScene.bossSlain();
			Dungeon.level.unseal();

			Dungeon.level.drop(new Amulet(), pos).sprite.drop(pos);
			RunReward.grantBoss(RunReward.BLACK_MIMIC_ID, Messages.get(this, "core_name"), RunReward.BLACK_MIMIC_TIER, 3 + 2 * Dungeon.cycle);

			LloydsBeacon beacon = Dungeon.hero.belongings.getItem(LloydsBeacon.class);
			if (beacon != null) {
				beacon.upgrade();
			}

			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob.isAlive()) {
					mob.die(Dungeon.hero);
				}
			}

			yell(Messages.get(this, "defeated"));

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.fadeOut(0.25f, new Callback() {
						@Override
						public void call() {}
					});
				}
			});
		}
	}

	@Override
	protected boolean getCloser(int target) {
		if (super.getCloser(target)){
			return true;
		} else {

			if (rooted || target == pos) {
				return false;
			}

			int bestpos = pos;
			for (int i : PathFinder.NEIGHBOURS8){
				if (Dungeon.level.openSpace[pos+i] && Actor.findChar(pos+i) == null &&
						Dungeon.level.distance(bestpos, target) > Dungeon.level.distance(pos+i, target)){
					bestpos = pos+i;
				}
			}
			if (bestpos != pos){
				move( bestpos );
				return true;
			}

			if (!supercharged || state != HUNTING || Dungeon.level.adjacent(pos, target)){
				return false;
			}

			for (int i : PathFinder.NEIGHBOURS8){
				if (Actor.findChar(pos+i) == null &&
						Dungeon.level.trueDistance(bestpos, target) > Dungeon.level.trueDistance(pos+i, target)){
					bestpos = pos+i;
				}
			}
			if (bestpos != pos){
				Sample.INSTANCE.play( Assets.Sounds.ROCKS );

				Rect gate = CavesBossLevel.gate;
				for (int i : PathFinder.NEIGHBOURS9){
					if (Dungeon.level.map[pos+i] == Terrain.WALL || Dungeon.level.map[pos+i] == Terrain.WALL_DECO){
						Point p = Dungeon.level.cellToPoint(pos+i);
						if (p.y < gate.bottom && p.x > gate.left-2 && p.x < gate.right+2){
							continue; //don't break the gate or walls around the gate
						}
						Level.set(pos+i, Terrain.EMPTY_DECO);
						GameScene.updateMap(pos+i);
					}
				}
				Dungeon.level.cleanWalls();
				Dungeon.observe();
				spend(2f);

				bestpos = pos;
				for (int i : PathFinder.NEIGHBOURS8){
					if (Actor.findChar(pos+i) == null && Dungeon.level.openSpace[pos+i] &&
							Dungeon.level.trueDistance(bestpos, target) > Dungeon.level.trueDistance(pos+i, target)){
						bestpos = pos+i;
					}
				}

				if (bestpos != pos) {
					move(bestpos);
				}
				Camera.main.shake( 12, 1f );

				return true;
			}

			return false;
		}
	}

	@Override
	public String description() {
		String desc = super.description();
		if (supercharged) {
			desc += "\n\n" + Messages.get(this, "desc_supercharged");
		}
		if (enraged) {
			desc += "\n\n" + Messages.get(this, "desc_enraged");
		}
		if (isCopy){
			desc += "\n\n" + Messages.get(this, "desc_clone");
		}
		return desc;
	}

	{
		immunities.add(Sleep.class);
		immunities.add(Paralysis.class);
		immunities.add(CorrosoGas.class);

		resistances.add(Terror.class);
		resistances.add(Charm.class);
		resistances.add(Vertigo.class);
		resistances.add(Cripple.class);
		resistances.add(Chill.class);
		resistances.add(Frost.class);
		resistances.add(Roots.class);
		resistances.add(Slow.class);
	}

	public static class FallingRocks extends Blob {

		{
			alwaysVisible = true;
		}

		@Override
		protected void evolve() {

			boolean rocksFell = false;

			int cell;
			for (int i = area.left; i < area.right; i++){
				for (int j = area.top; j < area.bottom; j++){
					cell = i + j* Dungeon.level.width();
					off[cell] = (cur[cell].compareTo(BigInteger.ZERO) > 0) ? cur[cell].subtract(BigInteger.ONE) : BigInteger.ZERO;

					if ((off[cell].compareTo(BigInteger.ZERO) > 0)) {
						volume = volume.add(off[cell]);
					}

					if ((cur[cell].compareTo(BigInteger.ZERO) > 0) && (off[cell].compareTo(BigInteger.ZERO) == 0)){

						CellEmitter.get( cell ).start( Speck.factory( Speck.ROCK ), 0.07f, 10 );

						Char ch = Actor.findChar(cell);
						if (ch != null && !(ch instanceof BlackMimic)){
							Buff.prolong( ch, Paralysis.class, 3 );
						}

						rocksFell = true;
					}
				}
			}

			if (rocksFell){
				Camera.main.shake( 3, 0.7f );
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			}

		}

		@Override
		public void use(BlobEmitter emitter) {
			super.use(emitter);

			emitter.bound = new RectF(0, -0.2f, 1, 0.4f);
			emitter.pour(EarthParticle.FALLING, 0.1f);
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}
	}

	public static class CorrosoGas extends CorrosiveGas{
        public CorrosoGas setStr(BigInteger str){
            if ((str.compareTo(strength) > 0)) {
                strength = str;
            }
            return this;
        }
    }
}
