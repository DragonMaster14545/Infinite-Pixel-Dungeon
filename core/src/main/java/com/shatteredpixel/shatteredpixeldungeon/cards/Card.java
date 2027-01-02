package com.shatteredpixel.shatteredpixeldungeon.cards;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDuel;

public class Card {

	public enum Kind { ATTACK, SKILL, POWER, CURSE }

	public enum Rarity { COMMON, UNCOMMON, RARE, LEGENDARY, MYTHICAL, UNREAL, OPTIMISTIC, CUSTOM }

	public enum Origin { CLASSIC, BEAST, ITEM, CLASS, CURSE, TOKEN }

	public enum Sp {
		NONE, DOUBLE_POISON, DOUBLE_STR, BLOCK_TO_DMG, X_ATTACK, GAMBLE, LOWHP, COPY_LAST, CLEANSE, EXHAUST_DRAW,
		STR_TURN, BLOCK_TURN, DRAW_TURN, THORNS, POISON_TURN, HEAL_TURN, ENERGY_MAX, UNPLAYABLE,
		PER_PLAY, PER_DEBUFF, OPENER, DETONATE, ADD_TOKEN, WARD, ENERGY_NEXT, FREE_NEXT, BLOCK_KEEP, DOUBLE_NEXT,
		DOUBLE_BLOCK, LIFESTEAL,
		PER_POISON, PER_EXHAUST, STR_SCALE, TRIPLE_BLOCK, SHRED, FREEZE, MAXHP, BLOCK_PLAY, ATK_POISON, RECUR,
		RANDOM_DMG, STRIP
	}

	public String id;
	public String baseId;
	public static final int MAX_LEVEL = 3;

	public boolean plus = false;
	public int level = 0;
	public final Kind kind;
	public final Rarity rarity;
	public final Origin origin;
	public int cost;
	public int dmg = 0;
	public int hits = 1;
	public int block = 0;
	public int draw = 0;
	public int energy = 0;
	public int heal = 0;
	public int str = 0;
	public int vuln = 0;
	public int weak = 0;
	public int frail = 0;
	public int poison = 0;
	public int self = 0;
	public boolean exhaust = false;
	public boolean retain = false;
	public boolean innate = false;
	public Sp sp = Sp.NONE;
	public int spv = 0;
	public String token = null;
	public String lock = null;
	public int dmg2 = 0;
	public int hits2 = 1;
	public Sp sp2 = Sp.NONE;
	public int spv2 = 0;
	public String token2 = null;
	public String fuseA = null;
	public String fuseB = null;
	public String customName = null;
	public String customDesc = null;
	public String art = null;

	public Card( String id, Kind kind, Rarity rarity, Origin origin, int cost ) {
		this.id = id;
		this.baseId = id;
		this.kind = kind;
		this.rarity = rarity;
		this.origin = origin;
		this.cost = cost;
	}

	public Card dmg( int v ) { dmg = v; return this; }
	public Card dmg( int v, int h ) { dmg = v; hits = h; return this; }
	public Card block( int v ) { block = v; return this; }
	public Card draw( int v ) { draw = v; return this; }
	public Card energy( int v ) { energy = v; return this; }
	public Card heal( int v ) { heal = v; return this; }
	public Card str( int v ) { str = v; return this; }
	public Card vuln( int v ) { vuln = v; return this; }
	public Card weak( int v ) { weak = v; return this; }
	public Card frail( int v ) { frail = v; return this; }
	public Card poison( int v ) { poison = v; return this; }
	public Card self( int v ) { self = v; return this; }
	public Card exhaust() { exhaust = true; return this; }
	public Card retain() { retain = true; return this; }
	public Card innate() { innate = true; return this; }
	public Card sp( Sp s, int v ) { sp = s; spv = v; return this; }
	public Card token( String t ) { token = t; return this; }
	public Card lock( String l ) { lock = l; return this; }

	public Card copy() {
		Card c = new Card( id, kind, rarity, origin, cost );
		c.baseId = baseId;
		c.plus = plus;
		c.level = level;
		c.dmg = dmg;
		c.hits = hits;
		c.block = block;
		c.draw = draw;
		c.energy = energy;
		c.heal = heal;
		c.str = str;
		c.vuln = vuln;
		c.weak = weak;
		c.frail = frail;
		c.poison = poison;
		c.self = self;
		c.exhaust = exhaust;
		c.retain = retain;
		c.innate = innate;
		c.sp = sp;
		c.spv = spv;
		c.token = token;
		c.lock = lock;
		c.dmg2 = dmg2;
		c.hits2 = hits2;
		c.sp2 = sp2;
		c.spv2 = spv2;
		c.token2 = token2;
		c.fuseA = fuseA;
		c.fuseB = fuseB;
		c.customName = customName;
		c.customDesc = customDesc;
		c.art = art;
		return c;
	}

	public boolean has( Sp s ) {
		return sp == s || sp2 == s;
	}

	public boolean fused() {
		return fuseA != null;
	}

	public boolean custom() {
		return rarity == Rarity.CUSTOM;
	}

	public boolean playable() {
		return kind != Kind.CURSE && !has( Sp.UNPLAYABLE );
	}

	public boolean isX() {
		return has( Sp.X_ATTACK );
	}

	public static String suffix( int lvl ) {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < lvl; i++) b.append( '+' );
		return b.toString();
	}

	public boolean canUpgrade() {
		return level < MAX_LEVEL && !fused() && !custom() && kind != Kind.CURSE && origin != Origin.TOKEN && !has( Sp.UNPLAYABLE );
	}

	public String nextId() {
		return baseId + suffix( level + 1 );
	}

	public Card makeUpgrade() {
		Card u = copy();
		u.plus = true;
		u.level = level + 1;
		u.id = baseId + suffix( u.level );
		if ( cost >= 3 && sp != Sp.X_ATTACK ) {
			u.cost = cost - 1;
			return u;
		}
		switch ( sp ) {
			case X_ATTACK:
				u.dmg += 2;
				return u;
			case LOWHP:
				u.dmg += 2;
				u.spv += 3;
				return u;
			case OPENER:
				u.spv += 3;
				return u;
			case THORNS: case RANDOM_DMG:
				u.spv += 2;
				return u;
			case PER_POISON: case PER_EXHAUST: case STR_SCALE: case SHRED: case MAXHP: case BLOCK_PLAY: case ATK_POISON:
				u.spv += 1;
				return u;
			case DETONATE:
				u.spv += 1;
				return u;
			case BLOCK_TURN: case STR_TURN: case POISON_TURN: case HEAL_TURN: case PER_PLAY: case PER_DEBUFF:
			case EXHAUST_DRAW: case ADD_TOKEN: case ENERGY_NEXT: case FREE_NEXT:
				u.spv += 1;
				return u;
			case DRAW_TURN: case ENERGY_MAX: case BLOCK_TO_DMG: case DOUBLE_POISON: case DOUBLE_STR: case COPY_LAST:
			case DOUBLE_BLOCK: case BLOCK_KEEP: case DOUBLE_NEXT: case TRIPLE_BLOCK: case FREEZE: case RECUR: case STRIP:
				if ( cost > 0 ) u.cost = cost - 1;
				else if ( exhaust ) u.exhaust = false;
				else u.draw += 1;
				return u;
			case WARD:
				if ( block > 0 ) u.block += 4;
				else if ( cost > 0 ) u.cost = cost - 1;
				else u.draw += 1;
				return u;
			default:
				break;
		}
		if ( dmg > 0 ) {
			u.dmg += hits > 1 ? Math.max( 1, dmg / 4 ) : Math.max( 2, ( dmg + 3 ) / 4 );
		} else if ( block > 0 ) {
			u.block += Math.max( 2, ( block + 3 ) / 4 );
		} else if ( poison > 0 ) {
			u.poison += Math.max( 2, ( poison + 2 ) / 3 );
		} else if ( heal > 0 ) {
			u.heal += Math.max( 2, ( heal + 3 ) / 4 );
		} else if ( str > 0 ) {
			u.str += 1;
		} else if ( vuln > 0 ) {
			u.vuln += 1;
		} else if ( weak > 0 ) {
			u.weak += 1;
		} else if ( frail > 0 ) {
			u.frail += 1;
		} else if ( draw > 0 ) {
			u.draw += 1;
		} else if ( energy > 0 ) {
			u.energy += 1;
		} else if ( cost > 0 ) {
			u.cost = cost - 1;
		} else {
			u.block += 3;
		}
		return u;
	}

	public float score() {
		if ( !playable() ) return -100f;
		float c = cost <= 0 ? 0.7f : cost;
		return rawScore() / c;
	}

	private float rawScore() {
		if ( fused() ) {
			Card a = Cards.get( fuseA );
			Card b = Cards.get( fuseB );
			if ( a != null && b != null ) return a.rawScore() + b.rawScore();
		}
		float s = 0f;
		int h = sp == Sp.X_ATTACK ? 3 : Math.max( 1, hits );
		s += dmg * h;
		s += block * 0.9f;
		s += poison * 1.6f + vuln * 3f + weak * 3f + frail * 2f;
		s += heal * 1.2f + str * 7f + draw * 4f + energy * 6f;
		s -= self * 0.8f;
		switch ( sp ) {
			case NONE: case UNPLAYABLE:
				break;
			case STR_TURN: s += spv * 14f; break;
			case POISON_TURN: s += spv * 10f; break;
			case BLOCK_TURN: s += spv * 8f; break;
			case HEAL_TURN: s += spv * 6f; break;
			case DRAW_TURN: s += spv * 10f; break;
			case ENERGY_MAX: s += 18f; break;
			case THORNS: s += spv * 3f; break;
			case ADD_TOKEN: s += spv * 4f; break;
			case WARD: s += 14f; break;
			case DETONATE: s += 10f * spv; break;
			case FREE_NEXT: s += 6f * spv; break;
			case ENERGY_NEXT: s += 6f * spv; break;
			case PER_PLAY: s += spv * 4f; break;
			case PER_DEBUFF: s += spv * 4f; break;
			case OPENER: s += spv * 0.6f; break;
			case LOWHP: s += spv * 0.5f; break;
			case BLOCK_TO_DMG: s += 10f; break;
			case PER_POISON: case PER_EXHAUST: case STR_SCALE: s += spv * 4f; break;
			case TRIPLE_BLOCK: s += 16f; break;
			case SHRED: s += spv * 5f; break;
			case FREEZE: s += 18f; break;
			case MAXHP: s += spv * 1.5f; break;
			case BLOCK_PLAY: s += spv * 8f; break;
			case ATK_POISON: s += spv * 7f; break;
			case RECUR: s += 9f; break;
			case RANDOM_DMG: s += spv * 0.5f; break;
			case STRIP: s += 7f; break;
			default: s += 8f; break;
		}
		return s;
	}

	public String baseName() {
		if ( fused() ) {
			Card a = Cards.get( fuseA );
			Card b = Cards.get( fuseB );
			return ( a == null ? "?" : a.baseName() ) + " & " + ( b == null ? "?" : b.baseName() );
		}
		if ( customName != null ) return customName;
		return Messages.get( WndDuel.class, "c_" + baseId );
	}

	public String name() {
		if ( fused() ) {
			Card a = Cards.get( fuseA );
			Card b = Cards.get( fuseB );
			return ( a == null ? "?" : a.name() ) + " & " + ( b == null ? "?" : b.name() );
		}
		return baseName() + suffix( level );
	}

	public String costText() {
		if ( !playable() ) return "-";
		return isX() ? "X" : String.valueOf( cost );
	}

	public String desc() {
		if ( fused() ) {
			Card a = Cards.get( fuseA );
			Card b = Cards.get( fuseB );
			return ( a == null ? "" : a.desc() ) + " + " + ( b == null ? "" : b.desc() );
		}
		if ( customDesc != null && !customDesc.isEmpty() ) return customDesc;
		StringBuilder d = new StringBuilder();
		if ( dmg > 0 || sp == Sp.BLOCK_TO_DMG ) {
			if ( sp == Sp.BLOCK_TO_DMG ) d.append( Messages.get( WndDuel.class, "d_blockdmg" ) ).append( ' ' );
			else if ( sp == Sp.X_ATTACK ) d.append( Messages.get( WndDuel.class, "d_xdmg", dmg ) ).append( ' ' );
			else if ( hits > 1 ) d.append( Messages.get( WndDuel.class, "d_dmg_hits", dmg, hits ) ).append( ' ' );
			else d.append( Messages.get( WndDuel.class, "d_dmg", dmg ) ).append( ' ' );
		}
		if ( sp == Sp.LOWHP ) d.append( Messages.get( WndDuel.class, "d_lowhp", spv ) ).append( ' ' );
		if ( block > 0 ) d.append( Messages.get( WndDuel.class, "d_block", block ) ).append( ' ' );
		if ( vuln > 0 ) d.append( Messages.get( WndDuel.class, "d_vuln", vuln ) ).append( ' ' );
		if ( weak > 0 ) d.append( Messages.get( WndDuel.class, "d_weak", weak ) ).append( ' ' );
		if ( frail > 0 ) d.append( Messages.get( WndDuel.class, "d_frail", frail ) ).append( ' ' );
		if ( poison > 0 ) d.append( Messages.get( WndDuel.class, "d_poison", poison ) ).append( ' ' );
		if ( str > 0 ) d.append( Messages.get( WndDuel.class, "d_str", str ) ).append( ' ' );
		if ( heal > 0 ) d.append( Messages.get( WndDuel.class, "d_heal", heal ) ).append( ' ' );
		if ( draw > 0 ) d.append( Messages.get( WndDuel.class, "d_draw", draw ) ).append( ' ' );
		if ( energy > 0 ) d.append( Messages.get( WndDuel.class, "d_energy", energy ) ).append( ' ' );
		if ( self > 0 ) d.append( Messages.get( WndDuel.class, "d_self", self ) ).append( ' ' );
		switch ( sp ) {
			case NONE: case BLOCK_TO_DMG: case X_ATTACK: case LOWHP:
				break;
			case TRIPLE_BLOCK: case FREEZE: case RECUR: case STRIP:
				d.append( Messages.get( WndDuel.class, "d_sp_" + sp.name().toLowerCase() ) ).append( ' ' );
				break;
			case ADD_TOKEN:
				d.append( Messages.get( WndDuel.class, "d_sp_add_token", spv, Messages.get( WndDuel.class, "c_" + token ) ) ).append( ' ' );
				break;
			default:
				d.append( Messages.get( WndDuel.class, "d_sp_" + sp.name().toLowerCase(), spv ) ).append( ' ' );
		}
		if ( innate ) d.append( Messages.get( WndDuel.class, "d_innate" ) ).append( ' ' );
		if ( retain ) d.append( Messages.get( WndDuel.class, "d_retain" ) ).append( ' ' );
		if ( exhaust ) d.append( Messages.get( WndDuel.class, "d_exhaust" ) );
		return d.toString().trim();
	}

	public String rarityName() {
		return Messages.get( WndDuel.class, "r_" + rarity.name().toLowerCase() );
	}

	public String lockName() {
		return lock == null ? "" : Messages.get( WndDuel.class, "lock_" + lock );
	}

	public int rarityColor() {
		switch ( rarity ) {
			case MYTHICAL: return 0xFF55CC;
			case UNREAL: return 0x55FFEE;
			case OPTIMISTIC: return 0xFFF066;
			case UNCOMMON: return 0x66DD66;
			case RARE: return 0x6699FF;
			case LEGENDARY: return 0xFFAA33;
			case CUSTOM: return 0xFF4444;
			default: return 0xFFFFFF;
		}
	}
}
