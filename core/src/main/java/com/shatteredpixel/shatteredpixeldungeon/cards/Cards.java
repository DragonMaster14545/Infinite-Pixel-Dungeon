package com.shatteredpixel.shatteredpixeldungeon.cards;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class Cards {

	private static final ArrayList<Card> BASE = new ArrayList<>();
	private static final ArrayList<Card> ALL = new ArrayList<>();
	private static final HashMap<String, Card> BY_ID = new HashMap<>();
	private static final Random RND = new Random();

	public static final String[] HEROES = { "WARRIOR", "MAGE", "ROGUE", "HUNTRESS", "DUELIST", "RAT_KING" };

	private static final String[][] MOBS = {
			{ "fetidrat", "fetid_rat" }, { "gnolltrickster", "trickster" }, { "albino", "albino" }, { "rat", "rat" },
			{ "gnoll", "gnoll" }, { "crab", "crab" }, { "skeleton", "skeleton" }, { "thief", "thief" }, { "bandit", "thief" },
			{ "bat", "bat" }, { "brute", "brute" }, { "shaman", "shaman" }, { "spinner", "spinner" }, { "golem", "golem" },
			{ "monk", "monk" }, { "senior", "monk" }, { "warlock", "warlock" }, { "ghoul", "ghoul" }, { "elemental", "elemental" },
			{ "eye", "eye" }, { "scorpio", "scorpio" }, { "succubus", "succubus" }, { "necromancer", "necromancer" },
			{ "goo", "goo" }, { "tengu", "tengu" }, { "dm300", "dm300" }, { "dwarfking", "dwarf_king" }, { "yog", "yog" }
	};

	static {
		add( new Card( "strike", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(6) );
		add( new Card( "defend", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).block(5) );
		add( new Card( "bash", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 2 ).dmg(8).vuln(2) );
		add( new Card( "quick_slash", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).dmg(4) );
		add( new Card( "heavy_blow", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 2 ).dmg(14) );
		add( new Card( "twin_strike", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(5,2) );
		add( new Card( "flurry", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(3,3) );
		add( new Card( "pommel", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(7).draw(1) );
		add( new Card( "shrug", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).block(6).draw(1) );
		add( new Card( "brace", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).block(3) );
		add( new Card( "guard", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).block(8) );
		add( new Card( "sharpen", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).str(1).exhaust() );
		add( new Card( "poison_dart", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).poison(5) );
		add( new Card( "jab", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(5).weak(1) );
		add( new Card( "rally", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).energy(1).exhaust() );
		add( new Card( "focus", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).draw(2).self(2) );
		add( new Card( "taunt", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).block(4).vuln(2) );
		add( new Card( "bandage", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).heal(5).exhaust() );
		add( new Card( "iron_wave", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(5).block(5) );
		add( new Card( "headbutt", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(9).draw(1) );
		add( new Card( "uppercut", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 2 ).dmg(10).weak(1).vuln(1) );
		add( new Card( "berserk_blow", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(8).sp(Card.Sp.LOWHP,7) );
		add( new Card( "body_slam", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.BLOCK_TO_DMG,0) );
		add( new Card( "whirlwind", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, -1 ).dmg(5).sp(Card.Sp.X_ATTACK,0) );
		add( new Card( "reckless_swing", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 0 ).dmg(10).self(4) );
		add( new Card( "fortify", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 2 ).block(14) );
		add( new Card( "thorn_wall", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 2 ).block(6).sp(Card.Sp.THORNS,3) );
		add( new Card( "inflame", Card.Kind.POWER, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).str(2) );
		add( new Card( "metallicize", Card.Kind.POWER, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.BLOCK_TURN,3) );
		add( new Card( "regen_charm", Card.Kind.POWER, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.HEAL_TURN,2) );
		add( new Card( "toxic_aura", Card.Kind.POWER, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.POISON_TURN,2) );
		add( new Card( "adrenaline_rush", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 0 ).draw(2).energy(1).exhaust() );
		add( new Card( "deep_breath", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 0 ).draw(3).self(3) );
		add( new Card( "venom_strike", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(4).poison(4) );
		add( new Card( "war_cry", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).block(6).str(1) );
		add( new Card( "lunge", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(12).self(3) );
		add( new Card( "limit_break", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.DOUBLE_STR,0).exhaust() );
		add( new Card( "catalyst", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.DOUBLE_POISON,0).exhaust() );
		add( new Card( "blood_pact", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 0 ).self(6).energy(2).draw(1) );
		add( new Card( "judgement", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 3 ).dmg(26).exhaust() );
		add( new Card( "echo_form", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.COPY_LAST,0) );
		add( new Card( "purify", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).block(6).sp(Card.Sp.CLEANSE,0) );
		add( new Card( "overclock", Card.Kind.POWER, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.ENERGY_MAX,1) );
		add( new Card( "omnislash", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).dmg(5,5) );
		add( new Card( "finisher", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).dmg(14).sp(Card.Sp.LOWHP,14) );
		add( new Card( "gamble", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 0 ).sp(Card.Sp.GAMBLE,0) );
		add( new Card( "demon_form", Card.Kind.POWER, Card.Rarity.RARE, Card.Origin.CLASSIC, 3 ).sp(Card.Sp.STR_TURN,2) );
		add( new Card( "masterwork", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).block(10).draw(2).str(1) );
		add( new Card( "grim_bargain", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 0 ).sp(Card.Sp.EXHAUST_DRAW,2) );
		add( new Card( "bulwark", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).block(26) );
		add( new Card( "last_stand", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 3 ).dmg(40).self(10).exhaust() );
		add( new Card( "eternal_flame", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.POISON_TURN,4) );
		add( new Card( "time_dilation", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.DRAW_TURN,2) );
		add( new Card( "rat", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.BEAST, 0 ).dmg(4) );
		add( new Card( "gnoll", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.BEAST, 1 ).dmg(7).block(2) );
		add( new Card( "crab", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.BEAST, 1 ).block(9) );
		add( new Card( "albino", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.BEAST, 1 ).dmg(4).poison(3) );
		add( new Card( "skeleton", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.BEAST, 1 ).dmg(9) );
		add( new Card( "thief", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.BEAST, 0 ).dmg(3).energy(1).exhaust() );
		add( new Card( "bat", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.BEAST, 1 ).dmg(6).heal(3) );
		add( new Card( "fetid_rat", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.BEAST, 1 ).poison(4).weak(1) );
		add( new Card( "brute", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.BEAST, 2 ).dmg(16) );
		add( new Card( "shaman", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.BEAST, 1 ).vuln(2).poison(3) );
		add( new Card( "spinner", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.BEAST, 1 ).dmg(4).poison(5) );
		add( new Card( "golem", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.BEAST, 2 ).block(18) );
		add( new Card( "monk", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.BEAST, 1 ).dmg(3,3).block(2) );
		add( new Card( "warlock", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.BEAST, 2 ).dmg(10).poison(4).weak(1) );
		add( new Card( "ghoul", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.BEAST, 1 ).dmg(8).weak(1) );
		add( new Card( "trickster", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.BEAST, 1 ).dmg(6).draw(1) );
		add( new Card( "elemental", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.BEAST, 2 ).dmg(14).vuln(1) );
		add( new Card( "eye", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.BEAST, 2 ).dmg(18).weak(2) );
		add( new Card( "scorpio", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.BEAST, 1 ).dmg(7).poison(7) );
		add( new Card( "succubus", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.BEAST, 2 ).dmg(10).heal(8) );
		add( new Card( "necromancer", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.BEAST, 2 ).draw(2).block(10) );
		add( new Card( "goo", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.BEAST, 2 ).dmg(12).block(12) );
		add( new Card( "tengu", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.BEAST, 1 ).dmg(5,3).weak(1) );
		add( new Card( "dm300", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.BEAST, 3 ).dmg(30).block(15).exhaust() );
		add( new Card( "dwarf_king", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.BEAST, 2 ).sp(Card.Sp.STR_TURN,3) );
		add( new Card( "yog", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.BEAST, 3 ).dmg(7,5).vuln(2).poison(5) );
		add( new Card( "potion_healing", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 1 ).heal(10).exhaust() );
		add( new Card( "potion_strength", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.ITEM, 1 ).str(3).exhaust() );
		add( new Card( "potion_haste", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 0 ).draw(2).energy(1) );
		add( new Card( "potion_frost", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.ITEM, 1 ).dmg(6).weak(2) );
		add( new Card( "potion_fire", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.ITEM, 1 ).dmg(8).poison(4) );
		add( new Card( "potion_toxic", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.ITEM, 1 ).poison(7).exhaust() );
		add( new Card( "potion_levitation", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.ITEM, 1 ).block(8).draw(1) );
		add( new Card( "potion_mind_vision", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.ITEM, 0 ).draw(3).exhaust() );
		add( new Card( "potion_purity", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 0 ).block(4).sp(Card.Sp.CLEANSE,0) );
		add( new Card( "scroll_upgrade", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 1 ).str(1).block(4).draw(1) );
		add( new Card( "scroll_teleport", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.ITEM, 0 ).sp(Card.Sp.GAMBLE,0) );
		add( new Card( "scroll_rage", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 1 ).str(3).self(3).exhaust() );
		add( new Card( "scroll_lullaby", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 1 ).weak(3).vuln(1) );
		add( new Card( "scroll_mirror", Card.Kind.POWER, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 1 ).sp(Card.Sp.THORNS,4) );
		add( new Card( "scroll_recharging", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.ITEM, 0 ).energy(2).exhaust() );
		add( new Card( "scroll_mapping", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.ITEM, 0 ).draw(2) );
		add( new Card( "scroll_blast", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.ITEM, 2 ).dmg(18).self(4) );
		add( new Card( "wand_missile", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.ITEM, 1 ).dmg(7) );
		add( new Card( "wand_firebolt", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 1 ).dmg(9).poison(2) );
		add( new Card( "wand_lightning", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 2 ).dmg(5,3) );
		add( new Card( "wand_disintegration", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.ITEM, 2 ).dmg(22) );
		add( new Card( "wand_corruption", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.ITEM, 2 ).weak(3).vuln(3).poison(5) );
		add( new Card( "wand_regrowth", Card.Kind.POWER, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 1 ).sp(Card.Sp.HEAL_TURN,3) );
		add( new Card( "wand_transfusion", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.ITEM, 1 ).dmg(6).heal(4).self(2) );
		add( new Card( "wand_warding", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.ITEM, 1 ).block(7).sp(Card.Sp.THORNS,2) );
		add( new Card( "crippling_hex", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).frail(2).weak(1) );
		add( new Card( "reflex", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).block(4).retain() );
		add( new Card( "meditate", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).block(8).draw(1).retain() );
		add( new Card( "opening_gambit", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(7).vuln(1).innate() );
		add( new Card( "wound", Card.Kind.CURSE, Card.Rarity.COMMON, Card.Origin.CURSE, 0 ).sp(Card.Sp.UNPLAYABLE,0) );
		add( new Card( "w_shield_bash", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASS, 1 ).dmg(7).block(4).lock("WARRIOR") );
		add( new Card( "w_bloodthirst", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASS, 2 ).dmg(11).sp(Card.Sp.LIFESTEAL,0).lock("WARRIOR") );
		add( new Card( "w_entrench", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 2 ).sp(Card.Sp.DOUBLE_BLOCK,0).lock("WARRIOR") );
		add( new Card( "w_barricade", Card.Kind.POWER, Card.Rarity.RARE, Card.Origin.CLASS, 3 ).sp(Card.Sp.BLOCK_KEEP,0).lock("WARRIOR") );
		add( new Card( "w_last_bastion", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 2 ).block(22).sp(Card.Sp.WARD,1).exhaust().lock("WARRIOR") );
		add( new Card( "m_spark", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASS, 0 ).dmg(3).draw(1).lock("MAGE") );
		add( new Card( "m_hex_bolt", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASS, 1 ).dmg(5).sp(Card.Sp.PER_DEBUFF,3).lock("MAGE") );
		add( new Card( "m_mana_surge", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 0 ).draw(1).sp(Card.Sp.ENERGY_NEXT,2).exhaust().lock("MAGE") );
		add( new Card( "m_venom_burst", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASS, 1 ).sp(Card.Sp.DETONATE,3).exhaust().lock("MAGE") );
		add( new Card( "m_overload", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 1 ).draw(2).sp(Card.Sp.FREE_NEXT,3).exhaust().lock("MAGE") );
		add( new Card( "r_ambush", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASS, 1 ).dmg(5).sp(Card.Sp.OPENER,6).lock("ROGUE") );
		add( new Card( "r_combo_strike", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASS, 0 ).dmg(3).sp(Card.Sp.PER_PLAY,3).lock("ROGUE") );
		add( new Card( "r_blade_dance", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 1 ).sp(Card.Sp.ADD_TOKEN,3).token("shiv").exhaust().lock("ROGUE") );
		add( new Card( "r_smoke_screen", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASS, 1 ).block(6).sp(Card.Sp.WARD,1).exhaust().lock("ROGUE") );
		add( new Card( "r_death_mark", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 2 ).vuln(3).poison(10).sp(Card.Sp.DOUBLE_NEXT,0).exhaust().lock("ROGUE") );
		add( new Card( "h_volley", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASS, 1 ).dmg(4,2).poison(2).lock("HUNTRESS") );
		add( new Card( "h_poison_arrow", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASS, 1 ).dmg(5).poison(4).lock("HUNTRESS") );
		add( new Card( "h_spirit_hawk", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 1 ).sp(Card.Sp.ADD_TOKEN,2).token("hawk").exhaust().lock("HUNTRESS") );
		add( new Card( "h_snare_trap", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASS, 1 ).weak(2).vuln(2).frail(2).retain().lock("HUNTRESS") );
		add( new Card( "h_rain_of_arrows", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 2 ).dmg(4,6).poison(4).exhaust().lock("HUNTRESS") );
		add( new Card( "d_parry", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASS, 1 ).block(7).sp(Card.Sp.THORNS,2).lock("DUELIST") );
		add( new Card( "d_feint", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASS, 0 ).dmg(4).weak(1).lock("DUELIST") );
		add( new Card( "d_tempo", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 0 ).draw(2).sp(Card.Sp.FREE_NEXT,1).exhaust().lock("DUELIST") );
		add( new Card( "d_rising_tempo", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASS, 2 ).dmg(8).sp(Card.Sp.PER_PLAY,4).lock("DUELIST") );
		add( new Card( "d_final_flourish", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 3 ).dmg(9,3).vuln(2).exhaust().lock("DUELIST") );
		add( new Card( "k_rat_swarm", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASS, 1 ).sp(Card.Sp.ADD_TOKEN,2).token("rat_token").lock("RAT_KING") );
		add( new Card( "k_scurry", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASS, 0 ).block(4).draw(1).lock("RAT_KING") );
		add( new Card( "k_plague_bite", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 1 ).dmg(5).poison(5).lock("RAT_KING") );
		add( new Card( "k_royal_decree", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASS, 2 ).sp(Card.Sp.ADD_TOKEN,4).token("rat_token").exhaust().lock("RAT_KING") );
		add( new Card( "k_rat_tide", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 2 ).sp(Card.Sp.ADD_TOKEN,6).token("rat_token").exhaust().lock("RAT_KING") );
		add( new Card( "shiv", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.TOKEN, 0 ).dmg(4).exhaust() );
		add( new Card( "hawk", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.TOKEN, 0 ).dmg(5).vuln(1).exhaust() );
		add( new Card( "rat_token", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.TOKEN, 0 ).dmg(4).exhaust() );
		for (Card c : new ArrayList<>( BASE )) {
			if ( c.canUpgrade() ) {
				Card u = c.makeUpgrade();
				ALL.add( u );
				BY_ID.put( u.id, u );
			}
		}
	}

	private static void add( Card c ) {
		BASE.add( c );
		ALL.add( c );
		BY_ID.put( c.id, c );
	}

	public static ArrayList<Card> all() {
		return BASE;
	}

	public static ArrayList<Card> everything() {
		return ALL;
	}

	public static Card get( String id ) {
		return BY_ID.get( id );
	}

	public static boolean usable( Card c, String heroKey ) {
		return c.lock == null || c.lock.equals( heroKey );
	}

	public static String forMob( Object mob ) {
		String n = mob.getClass().getSimpleName().toLowerCase();
		for (String[] m : MOBS) if ( n.contains( m[0] ) ) return m[1];
		return null;
	}

	public static ArrayList<Card> classCards( String heroKey ) {
		ArrayList<Card> out = new ArrayList<>();
		for (Card c : BASE) if ( c.origin == Card.Origin.CLASS && c.lock.equals( heroKey ) ) out.add( c );
		return out;
	}

	public static Card pick( float[] rarityWeights, boolean allowBeast, String heroKey ) {
		float total = 0;
		for (float w : rarityWeights) total += w;
		float roll = RND.nextFloat() * total;
		int rarity = 0;
		for (int i = 0; i < rarityWeights.length; i++) {
			roll -= rarityWeights[i];
			if ( roll <= 0 ) { rarity = i; break; }
		}
		ArrayList<Card> own = new ArrayList<>();
		ArrayList<Card> pool = new ArrayList<>();
		for (Card c : BASE) {
			if ( c.rarity.ordinal() != rarity ) continue;
			if ( c.origin == Card.Origin.CURSE || c.origin == Card.Origin.TOKEN ) continue;
			if ( c.origin == Card.Origin.BEAST && !allowBeast ) continue;
			if ( c.origin == Card.Origin.CLASS ) {
				if ( heroKey != null && heroKey.equals( c.lock ) ) own.add( c );
				continue;
			}
			pool.add( c );
		}
		if ( !own.isEmpty() && ( pool.isEmpty() || RND.nextFloat() < 0.18f ) ) return own.get( RND.nextInt( own.size() ) );
		if ( pool.isEmpty() ) return BASE.get( 0 );
		return pool.get( RND.nextInt( pool.size() ) );
	}

	public static ArrayList<String> pack( int count, int tier, String heroKey ) {
		float[] w = { 60 - tier * 8, 28 + tier * 2, 10 + tier * 5, 2 + tier * 2 };
		ArrayList<String> out = new ArrayList<>();
		for (int i = 0; i < count; i++) out.add( pick( w, false, heroKey ).id );
		return out;
	}

	public static int dustValue( Card c ) {
		int v;
		switch ( c.rarity ) {
			case UNCOMMON: v = 12; break;
			case RARE: v = 30; break;
			case LEGENDARY: v = 80; break;
			default: v = 5; break;
		}
		return c.plus ? v * 3 : v;
	}

	public static int upgradeCost( Card c ) {
		switch ( c.rarity ) {
			case UNCOMMON: return 45;
			case RARE: return 100;
			case LEGENDARY: return 220;
			default: return 20;
		}
	}

	public static int craftCost( Card c ) {
		switch ( c.rarity ) {
			case UNCOMMON: return 80;
			case RARE: return 200;
			case LEGENDARY: return 500;
			default: return 30;
		}
	}
}
