package com.shatteredpixel.shatteredpixeldungeon.cards;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDuel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Duel {

	public static class Fighter {
		public int hp;
		public int max;
		public int block;
		public int str;
		public int vuln;
		public int weak;
		public int frail;
		public int poison;
		public int pvuln;
	}

	public static final int HAND_LIMIT = 10;
	public static final int FATIGUE_TURN = 20;
	public static final int DOOM_EVERY = 10;
	public static final int DOOM_ADD = 2;
	public static final float DOOM_STEP = 0.05f;

	public static final int FX_ENEMY_HIT = 0;
	public static final int FX_PLAYER_HIT = 1;
	public static final int FX_ENEMY_BLOCKED = 2;
	public static final int FX_PLAYER_BLOCKED = 3;
	public static final int FX_PLAYER_BLOCK = 4;
	public static final int FX_PLAYER_HEAL = 5;
	public static final int FX_ENEMY_HEAL = 6;
	public static final int FX_ENEMY_POISON = 7;
	public static final int FX_PLAYER_POISON = 8;
	public static final int FX_ENEMY_BLOCK = 9;

	public final Fighter p = new Fighter();
	public final Fighter e = new Fighter();
	public final Opponents.Opp opp;
	public final int tier;
	public final boolean elite;
	public final int depth;
	public final HashSet<String> relics = new HashSet<>();
	public int energy;
	public int maxEnergy = 3;
	public int turn = 0;
	public int handSize = 5;
	public int strTurn = 0;
	public int blockTurn = 0;
	public int drawTurn = 0;
	public int thorns = 0;
	public int poisonTurn = 0;
	public int healTurn = 0;
	public int ward = 0;
	public int energyNext = 0;
	public int freeNext = 0;
	public int blockKeep = 0;
	public boolean keepBlock = false;
	public boolean doubleNext = false;
	public int cardsThisTurn = 0;
	public int totalPlayed = 0;
	public boolean phase2 = false;
	public boolean over = false;
	public boolean won = false;
	public Opponents.Move intent;
	public Opponents.Move next;
	public Card last;
	public final ArrayList<Card> drawPile = new ArrayList<>();
	public final ArrayList<Card> hand = new ArrayList<>();
	public final ArrayList<Card> discard = new ArrayList<>();
	public final ArrayList<Card> exhausted = new ArrayList<>();
	public final ArrayList<String> log = new ArrayList<>();
	public final ArrayList<int[]> fx = new ArrayList<>();
	private final Random rnd = new Random();
	private final ArrayList<Opponents.Move> bag = new ArrayList<>();
	private Opponents.Move lastMove = null;
	private boolean attackedThisTurn = false;
	private boolean revived = false;
	private boolean enemyActing = false;
	public final Endless mods;
	public int enemySkip = 0;
	public int blockPlay = 0;
	public int atkPoison = 0;
	private int recurThisTurn = 0;
	private boolean rolling = false;
	private int chaliceStr = 0;
	private boolean secondWindUsed = false;

	public Duel( Opponents.Opp opp, int tier, boolean elite, List<Card> deck, int playerMax, Collection<String> relicIds, int depth ) {
		this.opp = opp;
		this.tier = tier;
		this.depth = Math.max( 1, depth );
		this.elite = elite && !opp.boss;
		if ( relicIds != null ) relics.addAll( relicIds );
		mods = Endless.forLevel( Opponents.endlessLevel( tier ) );
		int extraWounds = mods.wounds;
		p.hp = p.max = playerMax + ( has( "vigor" ) ? 12 : 0 );
		if ( has( "glass_cannon" ) ) {
			p.max = Math.max( 10, p.max - 15 );
			p.hp = p.max;
			p.str += 2;
		}
		if ( has( "heavy_pack" ) ) {
			p.max += 20;
			p.hp = p.max;
			handSize = Math.max( 3, handSize - 1 );
		}
		if ( has( "ruby_ring" ) ) {
			maxEnergy += 1;
			extraWounds += 2;
		}
		if ( has( "ancient_idol" ) ) {
			maxEnergy += 1;
			e.str += 2;
		}
		float hpMult = Opponents.hpMult( tier ) * Opponents.depthHp( this.depth ) * ( this.elite ? Opponents.ELITE_HP : 1f );
		e.hp = e.max = Math.max( 1, Math.round( opp.hp * hpMult ) );
		if ( this.elite ) e.str += 1;
		e.str += mods.enemyStr;
		p.weak += mods.startWeak;
		p.vuln += mods.startVuln;
		handSize = Math.max( 3, handSize - mods.handPenalty );
		if ( has( "opening_hex" ) ) {
			e.vuln += 2;
			e.weak += 2;
		}
		if ( has( "ghost_veil" ) ) ward += 1;
		if ( has( "spiked_greaves" ) ) thorns += 1;
		if ( has( "quiver" ) ) drawTurn += 1;
		if ( has( "whetstone" ) ) p.str += 1;
		if ( has( "ember" ) ) e.poison += 4;
		if ( has( "thorn_ring" ) ) thorns += 2;
		if ( has( "scholar" ) ) handSize += 1;
		if ( has( "aegis" ) ) blockKeep = 8;
		drawPile.addAll( deck );
		for (int i = 0; i < extraWounds; i++) drawPile.add( Cards.get( "wound" ) );
		Collections.shuffle( drawPile, rnd );
		ArrayList<Card> inn = new ArrayList<>();
		for (Iterator<Card> it = drawPile.iterator(); it.hasNext(); ) {
			Card c = it.next();
			if ( c.innate ) {
				it.remove();
				inn.add( c );
			}
		}
		drawPile.addAll( inn );
		intent = scaled( drawMove() );
		next = scaled( drawMove() );
		if ( mods.level > 0 ) say( Messages.get( WndDuel.class, "l_endless", Endless.roman( mods.level ) ) );
		startPlayerTurn();
	}

	public boolean has( String relic ) {
		return relics.contains( relic );
	}

	private void say( String s ) {
		log.add( s );
		while ( log.size() > 6 ) log.remove( 0 );
	}

	private void fx( int type, int amount ) {
		if ( amount > 0 ) fx.add( new int[] { type, amount } );
	}

	public ArrayList<int[]> takeFx() {
		ArrayList<int[]> out = new ArrayList<>( fx );
		fx.clear();
		return out;
	}

	private Opponents.Move scaled( Opponents.Move m ) {
		float f = Opponents.dmgMult( tier ) * Opponents.depthDmg( depth ) * ( elite ? Opponents.ELITE_DMG : 1f );
		switch ( m.type ) {
			case ATK: case DRAIN: case ATKBLK:
				return new Opponents.Move( m.type, Math.max( 1, Math.round( m.v * f ) ), m.hits, m.v2 );
			default:
				return m;
		}
	}

	private Opponents.Move drawMove() {
		Opponents.Move[] ms = phase2 && opp.moves2 != null ? opp.moves2 : opp.moves;
		if ( lastMove == null ) {
			lastMove = ms[0];
			return ms[0];
		}
		if ( bag.isEmpty() ) {
			for (Opponents.Move m : ms) bag.add( m );
			Collections.shuffle( bag, rnd );
			if ( bag.get( 0 ).type == lastMove.type ) {
				for (int i = 1; i < bag.size(); i++) {
					if ( bag.get( i ).type != lastMove.type ) {
						Collections.swap( bag, 0, i );
						break;
					}
				}
			}
		}
		Opponents.Move m = bag.remove( 0 );
		lastMove = m;
		return m;
	}

	private void advanceIntent() {
		if ( next == null ) intent = scaled( drawMove() );
		else intent = next;
		next = scaled( drawMove() );
	}

	private void checkPhase() {
		if ( phase2 || opp.moves2 == null || e.hp <= 0 || e.hp * 2 > e.max ) return;
		phase2 = true;
		e.str += 2;
		say( Messages.get( WndDuel.class, "l_phase" ) );
		bag.clear();
		lastMove = null;
		if ( enemyActing ) {
			next = null;
		} else {
			intent = scaled( drawMove() );
			next = scaled( drawMove() );
		}
	}

	private int calc( Fighter from, Fighter to, int base ) {
		float d = base + from.str;
		if ( from.weak > 0 ) d *= 0.75f;
		if ( to.vuln > 0 ) d *= 1.5f;
		if ( to.pvuln > 0 ) d *= 1f + DOOM_STEP * to.pvuln;
		return Math.max( 0, (int) d );
	}

	private boolean isAttack( Opponents.Move m ) {
		return m.type == Opponents.T.ATK || m.type == Opponents.T.DRAIN || m.type == Opponents.T.ATKBLK;
	}

	public String moveText( Opponents.Move m ) {
		int dmg = isAttack( m ) ? calc( e, p, m.v ) : m.v;
		switch ( m.type ) {
			case ATK: return m.hits > 1 ? Messages.get( WndDuel.class, "i_atk_hits", dmg, m.hits ) : Messages.get( WndDuel.class, "i_atk", dmg );
			case DRAIN: return Messages.get( WndDuel.class, "i_drain", dmg );
			case ATKBLK: return Messages.get( WndDuel.class, "i_atkblk", dmg, m.v2 );
			case BLK: return Messages.get( WndDuel.class, "i_blk", m.v );
			case STR: return Messages.get( WndDuel.class, "i_str", m.v );
			case WEAK: return Messages.get( WndDuel.class, "i_weak", m.v );
			case VULN: return Messages.get( WndDuel.class, "i_vuln", m.v );
			case FRAIL: return Messages.get( WndDuel.class, "i_frail", m.v );
			case POISON: return Messages.get( WndDuel.class, "i_poison", m.v );
			case HEAL: return Messages.get( WndDuel.class, "i_heal", m.v );
			default: return Messages.get( WndDuel.class, "i_wound", m.v );
		}
	}

	public String intentText() {
		return moveText( intent );
	}

	public String nextText() {
		return next == null ? "" : moveText( next );
	}

	public int expectedLoss() {
		Opponents.Move m = intent;
		if ( !isAttack( m ) || ward > 0 ) return 0;
		int dmg = calc( e, p, m.v );
		int b = p.block;
		int total = 0;
		for (int h = 0; h < m.hits; h++) {
			int soak = Math.min( b, dmg );
			b -= soak;
			total += dmg - soak;
		}
		return total;
	}

	public boolean intentIsAttack() {
		return isAttack( intent );
	}

	private void draw( int n ) {
		while ( n > 0 ) {
			if ( drawPile.isEmpty() ) {
				drawPile.addAll( discard );
				discard.clear();
				Collections.shuffle( drawPile, rnd );
			}
			if ( drawPile.isEmpty() ) return;
			Card c = drawPile.remove( drawPile.size() - 1 );
			if ( hand.size() >= HAND_LIMIT ) discardCard( c ); else hand.add( c );
			n--;
		}
	}

	private void discardCard( Card c ) {
		if ( c.origin == Card.Origin.TOKEN ) exhausted.add( c ); else discard.add( c );
	}

	private void addToHand( Card c ) {
		if ( c == null ) return;
		if ( hand.size() >= HAND_LIMIT ) discardCard( c ); else hand.add( c );
	}

	private void heal( int n ) {
		if ( n <= 0 ) return;
		int before = p.hp;
		p.hp = Math.min( p.max, p.hp + n );
		fx( FX_PLAYER_HEAL, p.hp - before );
	}

	private void healEnemy( int n ) {
		if ( n <= 0 ) return;
		int before = e.hp;
		e.hp = Math.min( e.max, e.hp + n );
		fx( FX_ENEMY_HEAL, e.hp - before );
	}

	private void gainBlock( int b ) {
		if ( p.frail > 0 ) b = b * 3 / 4;
		if ( b <= 0 ) return;
		p.block += b;
		fx( FX_PLAYER_BLOCK, b );
	}

	private void gainEnemyBlock( int b ) {
		if ( e.frail > 0 ) b = b * 3 / 4;
		if ( b <= 0 ) return;
		e.block += b;
		fx( FX_ENEMY_BLOCK, b );
	}

	private void damageEnemy( int n ) {
		if ( n <= 0 ) return;
		e.hp -= n;
		checkPhase();
	}

	private void startPlayerTurn() {
		turn++;
		if ( turn % DOOM_EVERY == 0 ) {
			p.pvuln += DOOM_ADD;
			e.pvuln += DOOM_ADD;
			say( Messages.get( WndDuel.class, "l_doom", DOOM_ADD, p.pvuln ) );
		}
		if ( turn > FATIGUE_TURN ) {
			e.str += 1;
			say( Messages.get( WndDuel.class, "l_fatigue" ) );
		}
		cardsThisTurn = 0;
		recurThisTurn = 0;
		attackedThisTurn = false;
		freeNext = 0;
		if ( mods.rampEvery > 0 && turn > 1 && turn % mods.rampEvery == 0 ) e.str += mods.rampAmount;
		if ( has( "frost_bead" ) && turn % 3 == 0 ) e.weak += 2;
		if ( !keepBlock ) p.block = Math.min( p.block, has( "ironwood_staff" ) ? Math.max( blockKeep, p.block / 4 ) : blockKeep );
		energy = maxEnergy + energyNext;
		energyNext = 0;
		if ( turn == 1 && has( "lantern" ) ) energy += 1;
		if ( has( "hourglass" ) && turn % 3 == 0 ) energy += 1;
		if ( turn == 1 && has( "war_banner" ) ) p.str += 2;
		if ( p.poison > 0 ) {
			p.hp -= p.poison;
			fx( FX_PLAYER_POISON, p.poison );
			say( Messages.get( WndDuel.class, "l_poison_you", p.poison ) );
			p.poison--;
			if ( checkEnd() ) return;
		}
		p.str += strTurn;
		if ( blockTurn > 0 ) gainBlock( blockTurn );
		if ( has( "seal" ) ) p.block += 3;
		if ( has( "spiked_greaves" ) ) p.block += 2;
		if ( has( "bulwark_ring" ) ) p.block += Math.max( 1, p.max / 10 );
		if ( turn == 1 && has( "anchor" ) ) p.block += 10;
		heal( healTurn + ( has( "moss" ) ? 2 : 0 ) );
		if ( poisonTurn > 0 ) e.poison += poisonTurn;
		if ( has( "spirit_bow" ) ) e.poison += 2;
		draw( handSize + drawTurn + ( turn == 1 && has( "satchel" ) ? 2 : 0 ) );
		if ( has( "rat_crown" ) ) addToHand( Cards.get( "rat_token" ) );
		if ( has( "shiv_sheath" ) ) addToHand( Cards.get( "shiv" ) );
		if ( has( "gambler_dice" ) ) {
			switch ( rnd.nextInt( 3 ) ) {
				case 0: energy += 1; break;
				case 1: draw( 2 ); break;
				default: gainBlock( 8 ); break;
			}
		}
	}

	public int costOf( Card c ) {
		if ( c.isX() || !c.playable() ) return 0;
		if ( freeNext > 0 ) return 0;
		int cost = c.cost;
		if ( cardsThisTurn == 0 && has( "focus_staff" ) ) cost = Math.max( 0, cost - 1 );
		return cost;
	}

	public boolean canPlay( int i ) {
		if ( over || i < 0 || i >= hand.size() ) return false;
		Card c = hand.get( i );
		if ( !c.playable() ) return false;
		return c.isX() || costOf( c ) <= energy;
	}

	private int debuffTypes( Fighter f ) {
		int n = 0;
		if ( f.vuln > 0 ) n++;
		if ( f.weak > 0 ) n++;
		if ( f.frail > 0 ) n++;
		if ( f.poison > 0 ) n++;
		return n;
	}

	private int baseDamage( Card c, int pk ) {
		int base = pk == 1 ? c.dmg : c.dmg2;
		Card.Sp sp = pk == 1 ? c.sp : c.sp2;
		int spv = pk == 1 ? c.spv : c.spv2;
		switch ( sp ) {
			case BLOCK_TO_DMG: base = p.block; break;
			case LOWHP: if ( p.hp * 2 <= p.max ) base += spv; break;
			case PER_PLAY: base += spv * cardsThisTurn; break;
			case PER_DEBUFF: base += spv * debuffTypes( e ); break;
			case OPENER: if ( cardsThisTurn == 0 ) base += spv; break;
			case DETONATE: base = e.poison * spv; break;
			case PER_POISON: base += e.poison * spv; break;
			case PER_EXHAUST: base += exhausted.size() * spv; break;
			case STR_SCALE: base += Math.max( 0, p.str ) * spv; break;
			case RANDOM_DMG: if ( rolling ) base += rnd.nextInt( spv + 1 ); break;
			default: break;
		}
		if ( c.kind == Card.Kind.ATTACK && base > 0 && !attackedThisTurn && has( "shadow_cloak" ) ) base += 4;
		if ( c.kind == Card.Kind.ATTACK && base > 0 ) {
			if ( has( "sharp_edge" ) ) base += 1;
			if ( has( "bloodied_blade" ) ) base += 2;
		}
		return base;
	}

	public int previewHit( Card c ) {
		int base = baseDamage( c, 1 );
		if ( base <= 0 ) base = baseDamage( c, 2 );
		return base <= 0 ? 0 : calc( p, e, base );
	}

	public boolean play( int i ) {
		if ( !canPlay( i ) ) return false;
		Card c = hand.remove( i );
		int x = 0;
		if ( c.isX() ) {
			x = energy;
			energy = 0;
		} else {
			energy -= costOf( c );
		}
		if ( freeNext > 0 ) freeNext--;
		if ( has( "lucky_clover" ) && !c.isX() && c.cost > 0 && rnd.nextFloat() < 0.15f ) energy += c.cost;
		say( Messages.get( WndDuel.class, "l_play", c.name() ) );
		Card prev = last;
		apply( c, x, prev, false );
		last = c;
		if ( c.kind == Card.Kind.POWER || c.exhaust || c.origin == Card.Origin.TOKEN ) {
			exhausted.add( c );
		} else if ( c.has( Card.Sp.RECUR ) && recurThisTurn < 2 && !over ) {
			recurThisTurn++;
			addToHand( c );
		} else {
			discard.add( c );
		}
		cardsThisTurn++;
		totalPlayed++;
		if ( !over && blockPlay > 0 ) gainBlock( blockPlay );
		if ( !over && cardsThisTurn == 5 && has( "war_drum" ) ) p.str += 1;
		if ( !over && totalPlayed % 6 == 0 && has( "echo_stone" ) ) {
			fx( FX_ENEMY_HIT, 10 );
			damageEnemy( 10 );
		}
		if ( !over && totalPlayed % 3 == 0 && has( "rapier_grip" ) ) draw( 1 );
		checkEnd();
		return true;
	}

	private void apply( Card c, int x, Card prev, boolean repeat ) {
		if ( c.self > 0 ) {
			p.hp -= c.self;
			fx( FX_PLAYER_HIT, c.self );
			if ( checkEnd() ) return;
		}
		if ( c.block > 0 ) gainBlock( c.block );
		rolling = true;
		int base1 = baseDamage( c, 1 );
		int base2 = baseDamage( c, 2 );
		rolling = false;
		if ( c.has( Card.Sp.DETONATE ) ) e.poison = 0;
		boolean anyDmg = base1 > 0 || base2 > 0;
		if ( c.kind == Card.Kind.ATTACK && anyDmg && has( "bloodied_blade" ) && !repeat ) {
			p.hp = Math.max( 1, p.hp - 1 );
			fx( FX_PLAYER_HIT, 1 );
		}
		if ( c.kind == Card.Kind.ATTACK && !repeat ) attackedThisTurn = true;
		int reps = 1;
		if ( doubleNext && c.kind == Card.Kind.ATTACK && anyDmg && !repeat ) {
			reps = 2;
			doubleNext = false;
		}
		int dealt = 0;
		for (int r = 0; r < reps; r++) {
			for (int pk = 1; pk <= 2; pk++) {
				int base = pk == 1 ? base1 : base2;
				Card.Sp psp = pk == 1 ? c.sp : c.sp2;
				int hits = psp == Card.Sp.X_ATTACK ? x : ( pk == 1 ? c.hits : c.hits2 );
				for (int h = 0; h < hits && e.hp > 0; h++) {
					if ( base > 0 ) dealt += hit( p, e, base );
				}
			}
		}
		if ( c.has( Card.Sp.LIFESTEAL ) ) heal( dealt );
		if ( dealt > 0 && c.kind == Card.Kind.ATTACK && has( "bloodstone" ) ) heal( 1 );
		if ( c.kind == Card.Kind.ATTACK && anyDmg && atkPoison > 0 ) {
			e.poison += atkPoison;
			fx( FX_ENEMY_POISON, atkPoison );
		}
		e.vuln += c.vuln;
		e.weak += c.weak;
		e.frail += c.frail;
		if ( c.poison > 0 ) {
			int pz = c.poison + ( has( "venom_flask" ) ? 2 : 0 );
			e.poison += pz;
			fx( FX_ENEMY_POISON, pz );
		}
		p.str += c.str;
		heal( c.heal );
		energy += c.energy;
		draw( c.draw );
		applySp( c, c.sp, c.spv, c.token, prev );
		applySp( c, c.sp2, c.spv2, c.token2, prev );
	}

	private void applySp( Card c, Card.Sp sp, int spv, String tok, Card prev ) {
		switch ( sp ) {
			case DOUBLE_POISON: e.poison *= 2; break;
			case DOUBLE_STR: p.str *= 2; break;
			case GAMBLE: {
				int n = hand.size();
				for (Card h : hand) discardCard( h );
				hand.clear();
				draw( n );
				break;
			}
			case COPY_LAST:
				if ( prev != null && prev.kind != Card.Kind.POWER && !prev.has( Card.Sp.COPY_LAST ) && prev.origin != Card.Origin.TOKEN ) apply( prev, 0, null, true );
				break;
			case CLEANSE: p.weak = 0; p.vuln = 0; p.frail = 0; p.poison = 0; break;
			case EXHAUST_DRAW:
				if ( !hand.isEmpty() ) exhausted.add( hand.remove( rnd.nextInt( hand.size() ) ) );
				draw( spv );
				break;
			case STR_TURN: strTurn += spv; break;
			case BLOCK_TURN: blockTurn += spv; break;
			case DRAW_TURN: drawTurn += spv; break;
			case THORNS: thorns += spv; break;
			case POISON_TURN: poisonTurn += spv; break;
			case HEAL_TURN: healTurn += spv; break;
			case ENERGY_MAX: maxEnergy += spv; break;
			case ADD_TOKEN: {
				Card t = Cards.get( tok );
				for (int i = 0; i < spv; i++) addToHand( t );
				break;
			}
			case WARD: ward += spv; break;
			case ENERGY_NEXT: energyNext += spv; break;
			case FREE_NEXT: freeNext += spv; break;
			case BLOCK_KEEP: keepBlock = true; break;
			case DOUBLE_NEXT: doubleNext = true; break;
			case TRIPLE_BLOCK: {
				int add = Math.min( p.block * 2, 1998 );
				p.block += add;
				fx( FX_PLAYER_BLOCK, add );
				break;
			}
			case SHRED: e.str = Math.max( -6, e.str - spv ); break;
			case FREEZE:
				if ( opp.boss ) e.weak += 2; else enemySkip++;
				break;
			case MAXHP:
				p.max += spv;
				p.hp += spv;
				fx( FX_PLAYER_HEAL, spv );
				break;
			case BLOCK_PLAY: blockPlay += spv; break;
			case ATK_POISON: atkPoison += spv; break;
			case STRIP:
				e.block = 0;
				if ( e.str > 0 ) e.str = 0;
				break;
			case DOUBLE_BLOCK: {
				int add = Math.min( p.block, 999 );
				p.block += add;
				fx( FX_PLAYER_BLOCK, add );
				break;
			}
			default: break;
		}
	}

	private int hit( Fighter from, Fighter to, int base ) {
		int dmg = calc( from, to, base );
		if ( from == p && to == e && has( "executioner" ) && e.hp * 10 <= e.max * 3 ) dmg = dmg * 3 / 2;
		int soak = Math.min( to.block, dmg );
		to.block -= soak;
		int through = dmg - soak;
		to.hp -= through;
		if ( to == e ) {
			fx( FX_ENEMY_BLOCKED, soak );
			fx( FX_ENEMY_HIT, through );
			checkPhase();
		} else {
			fx( FX_PLAYER_BLOCKED, soak );
			fx( FX_PLAYER_HIT, through );
		}
		return through;
	}

	private boolean checkEnd() {
		if ( over ) return true;
		if ( e.hp <= 0 ) {
			over = true;
			won = true;
			say( Messages.get( WndDuel.class, "l_win" ) );
			return true;
		}
		if ( p.hp > 0 && !secondWindUsed && has( "second_wind_relic" ) && p.hp * 10 <= p.max * 3 ) {
			secondWindUsed = true;
			heal( Math.max( 1, p.max / 5 ) );
		}
		if ( p.hp <= 0 ) {
			if ( has( "phoenix" ) && !revived ) {
				revived = true;
				p.hp = Math.max( 1, p.max / 5 );
				p.poison = 0;
				say( Messages.get( WndDuel.class, "l_revive" ) );
				fx( FX_PLAYER_HEAL, p.hp );
				return false;
			}
			over = true;
			won = false;
			say( Messages.get( WndDuel.class, "l_lose" ) );
			return true;
		}
		return false;
	}

	public void endTurn() {
		if ( over ) return;
		ArrayList<Card> keep = new ArrayList<>();
		for (Card c : hand) {
			if ( c.retain ) keep.add( c ); else discardCard( c );
		}
		hand.clear();
		hand.addAll( keep );
		if ( has( "shield_charm" ) && energy > 0 ) gainBlock( energy * 4 );
		if ( has( "salve" ) && p.hp * 2 < p.max ) heal( 3 );
		e.block = 0;
		if ( mods.enemyRegenPct > 0 ) healEnemy( Math.max( 1, e.max * mods.enemyRegenPct / 100 ) );
		if ( e.poison > 0 ) {
			int pd = e.poison + ( has( "plague_mask" ) ? 2 : 0 );
			fx( FX_ENEMY_POISON, pd );
			damageEnemy( pd );
			e.poison--;
			if ( checkEnd() ) return;
		}
		Opponents.Move acted = intent;
		enemyAct();
		if ( checkEnd() ) return;
		if ( p.vuln > 0 && acted.type != Opponents.T.VULN ) p.vuln--;
		if ( p.weak > 0 && acted.type != Opponents.T.WEAK ) p.weak--;
		if ( p.frail > 0 && acted.type != Opponents.T.FRAIL ) p.frail--;
		if ( e.vuln > 0 ) e.vuln--;
		if ( e.weak > 0 ) e.weak--;
		if ( e.frail > 0 ) e.frail--;
		advanceIntent();
		startPlayerTurn();
	}

	private void enemyAct() {
		Opponents.Move m = intent;
		if ( enemySkip > 0 ) {
			enemySkip--;
			say( Messages.get( WndDuel.class, "l_frozen" ) );
			return;
		}
		enemyActing = true;
		say( Messages.get( WndDuel.class, "l_enemy", moveText( m ) ) );
		switch ( m.type ) {
			case ATK: case DRAIN: case ATKBLK:
				if ( m.type == Opponents.T.ATKBLK ) gainEnemyBlock( m.v2 );
				if ( ward > 0 ) {
					ward--;
					say( Messages.get( WndDuel.class, "l_ward" ) );
					break;
				}
				for (int h = 0; h < m.hits && !over; h++) {
					int through = hit( e, p, m.v );
					if ( through > 0 && mods.poisonOnHit > 0 ) {
						p.poison += mods.poisonOnHit;
						fx( FX_PLAYER_POISON, mods.poisonOnHit );
					}
					if ( through > 0 && has( "blood_chalice" ) && chaliceStr < 5 ) {
						chaliceStr++;
						p.str += 1;
					}
					if ( m.type == Opponents.T.DRAIN ) healEnemy( through );
					if ( thorns > 0 ) damageEnemy( thorns );
					if ( p.hp <= 0 || e.hp <= 0 ) break;
				}
				break;
			case BLK: gainEnemyBlock( m.v ); break;
			case STR: e.str += m.v; break;
			case WEAK: p.weak += m.v; break;
			case VULN: p.vuln += m.v; break;
			case FRAIL: p.frail += m.v; break;
			case POISON:
				p.poison += m.v;
				fx( FX_PLAYER_POISON, m.v );
				break;
			case HEAL: healEnemy( m.v ); break;
			case WOUND:
				for (int i = 0; i < m.v; i++) discard.add( Cards.get( "wound" ) );
				break;
		}
		if ( mods.enemyBlockPerAct > 0 ) gainEnemyBlock( mods.enemyBlockPerAct );
		enemyActing = false;
	}

	public String statusText( Fighter f ) {
		ArrayList<String> parts = new ArrayList<>();
		if ( f.str != 0 ) parts.add( Messages.get( WndDuel.class, "s_str", f.str ) );
		if ( f.vuln > 0 ) parts.add( Messages.get( WndDuel.class, "s_vuln", f.vuln ) );
		if ( f.weak > 0 ) parts.add( Messages.get( WndDuel.class, "s_weak", f.weak ) );
		if ( f.frail > 0 ) parts.add( Messages.get( WndDuel.class, "s_frail", f.frail ) );
		if ( f.poison > 0 ) parts.add( Messages.get( WndDuel.class, "s_poison", f.poison ) );
		if ( f.pvuln > 0 ) parts.add( Messages.get( WndDuel.class, "s_doom", f.pvuln ) );
		if ( f == p ) {
			if ( thorns > 0 ) parts.add( Messages.get( WndDuel.class, "s_thorns", thorns ) );
			if ( ward > 0 ) parts.add( Messages.get( WndDuel.class, "s_ward", ward ) );
			if ( freeNext > 0 ) parts.add( Messages.get( WndDuel.class, "s_free", freeNext ) );
			if ( doubleNext ) parts.add( Messages.get( WndDuel.class, "s_double" ) );
			if ( energyNext > 0 ) parts.add( Messages.get( WndDuel.class, "s_nextenergy", energyNext ) );
			if ( keepBlock ) parts.add( Messages.get( WndDuel.class, "s_barricade" ) );
		}
		StringBuilder s = new StringBuilder();
		for (int i = 0; i < parts.size(); i++) {
			if ( i > 0 ) s.append( ", " );
			s.append( parts.get( i ) );
		}
		return s.toString();
	}
}
