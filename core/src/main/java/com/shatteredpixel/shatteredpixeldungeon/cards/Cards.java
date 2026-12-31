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
		add( new Card( "slash", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(8) );
		add( new Card( "cleave", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(4,2).block(2) );
		add( new Card( "low_blow", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).dmg(3).weak(1) );
		add( new Card( "shield_up", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).block(7).retain() );
		add( new Card( "patch_up", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).heal(4).block(3).exhaust() );
		add( new Card( "snap_kick", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).dmg(5).self(2) );
		add( new Card( "duck", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).block(5).self(1) );
		add( new Card( "stone_skin", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 2 ).block(12) );
		add( new Card( "acid_flask", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).poison(6) );
		add( new Card( "dirty_trick", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(4).weak(1).vuln(1) );
		add( new Card( "ready_stance", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).block(4).draw(1) );
		add( new Card( "hasty_stab", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(3,3) );
		add( new Card( "anvil_drop", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 2 ).dmg(16) );
		add( new Card( "rusty_blade", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(6).poison(2) );
		add( new Card( "bolster", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).block(3).str(1) );
		add( new Card( "second_wind", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).heal(3).draw(1).exhaust() );
		add( new Card( "spit", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).dmg(2).poison(2) );
		add( new Card( "bulk_up", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).block(6).retain() );
		add( new Card( "jolt", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(7).frail(1) );
		add( new Card( "scrap", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).dmg(7).self(3) );
		add( new Card( "stagger", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).weak(2).block(4) );
		add( new Card( "gather", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).draw(1).block(2) );
		add( new Card( "prick", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 0 ).dmg(2).poison(3) );
		add( new Card( "hold_line", Card.Kind.SKILL, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).block(9).self(2) );
		add( new Card( "knuckle", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(9) );
		add( new Card( "trick_shot", Card.Kind.ATTACK, Card.Rarity.COMMON, Card.Origin.CLASSIC, 1 ).dmg(4).block(4) );
		add( new Card( "riposte", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(6).block(6) );
		add( new Card( "spiked_armor", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).block(8).sp(Card.Sp.THORNS,2) );
		add( new Card( "envenom", Card.Kind.POWER, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.ATK_POISON,2) );
		add( new Card( "shredder", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.SHRED,2).weak(1) );
		add( new Card( "vital_strike", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(6).sp(Card.Sp.PER_POISON,1) );
		add( new Card( "bone_pile", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(4).sp(Card.Sp.PER_EXHAUST,3) );
		add( new Card( "brawn", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(4).sp(Card.Sp.STR_SCALE,3) );
		add( new Card( "wild_swing", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(2).sp(Card.Sp.RANDOM_DMG,14) );
		add( new Card( "echoing_blow", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 2 ).dmg(11).sp(Card.Sp.RECUR,0) );
		add( new Card( "sunder", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(7).vuln(1).sp(Card.Sp.STRIP,0) );
		add( new Card( "steady_aim", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).draw(2).block(3) );
		add( new Card( "adrenal_surge", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 0 ).energy(2).self(4) );
		add( new Card( "feast", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).heal(6).block(4).exhaust() );
		add( new Card( "mending_aura", Card.Kind.POWER, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.BLOCK_PLAY,1) );
		add( new Card( "piercing_cry", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).vuln(2).weak(2) );
		add( new Card( "battle_trance", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).draw(2).str(1).exhaust() );
		add( new Card( "quake", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 2 ).dmg(12).frail(2) );
		add( new Card( "poison_mist", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).poison(5).weak(1) );
		add( new Card( "parry_riposte", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(4).block(4).sp(Card.Sp.THORNS,2) );
		add( new Card( "flicker", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 0 ).block(3).draw(1).retain() );
		add( new Card( "ember_toss", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(6).poison(3).weak(1) );
		add( new Card( "titans_grip", Card.Kind.POWER, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).str(1).sp(Card.Sp.BLOCK_TURN,2) );
		add( new Card( "smoke_bomb", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).block(4).sp(Card.Sp.WARD,1) );
		add( new Card( "iron_will", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).block(12).retain() );
		add( new Card( "harvest", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 1 ).dmg(5).heal(2).draw(1) );
		add( new Card( "expose_weakness", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASSIC, 0 ).vuln(1).weak(1).draw(1) );
		add( new Card( "titan_slam", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 3 ).dmg(30).vuln(2) );
		add( new Card( "plague_cloud", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).poison(12).weak(2) );
		add( new Card( "fortress_stance", Card.Kind.POWER, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.BLOCK_TURN,5) );
		add( new Card( "blade_storm", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).dmg(3,7) );
		add( new Card( "mind_freeze", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).block(6).sp(Card.Sp.FREEZE,0).exhaust() );
		add( new Card( "soul_siphon", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).dmg(12).sp(Card.Sp.LIFESTEAL,0) );
		add( new Card( "corrosive_spray", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).dmg(8).poison(8).vuln(1) );
		add( new Card( "phoenix_feather", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).heal(14).exhaust() );
		add( new Card( "war_machine", Card.Kind.POWER, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.STR_TURN,1).str(1) );
		add( new Card( "arcane_burst", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).energy(2).draw(2).self(3).exhaust() );
		add( new Card( "crushing_blow", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).dmg(18).weak(2).vuln(2) );
		add( new Card( "endless_void", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).dmg(5).sp(Card.Sp.PER_EXHAUST,5) );
		add( new Card( "blood_rite", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 0 ).self(8).str(2).exhaust() );
		add( new Card( "sentinel", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).block(20).sp(Card.Sp.THORNS,4) );
		add( new Card( "toxic_apotheosis", Card.Kind.POWER, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.POISON_TURN,3) );
		add( new Card( "mirror_dance", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 2 ).block(8).sp(Card.Sp.COPY_LAST,0) );
		add( new Card( "gale_force", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, -1 ).dmg(7).sp(Card.Sp.X_ATTACK,0) );
		add( new Card( "bargain_blade", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).dmg(18).self(6) );
		add( new Card( "purging_flame", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).poison(6).sp(Card.Sp.STRIP,0) );
		add( new Card( "ward_circle", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.WARD,2).exhaust() );
		add( new Card( "relentless", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASSIC, 1 ).dmg(10).sp(Card.Sp.RECUR,0) );
		add( new Card( "mark_prey", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASSIC, 0 ).vuln(2).weak(2).poison(4).exhaust() );
		add( new Card( "ragnarok", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 3 ).dmg(12,4).vuln(2).exhaust() );
		add( new Card( "cataclysm", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, -1 ).dmg(9).sp(Card.Sp.X_ATTACK,0) );
		add( new Card( "immortal_bulwark", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 3 ).block(40).sp(Card.Sp.WARD,1).exhaust() );
		add( new Card( "venom_god", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 3 ).sp(Card.Sp.ATK_POISON,4) );
		add( new Card( "star_fall", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 4 ).dmg(45).vuln(3).exhaust() );
		add( new Card( "eternal_guard", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 3 ).sp(Card.Sp.BLOCK_PLAY,3) );
		add( new Card( "mind_over_matter", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).energy(3).draw(3).exhaust() );
		add( new Card( "plaguebearer", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 3 ).sp(Card.Sp.POISON_TURN,6) );
		add( new Card( "paradox", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 0 ).sp(Card.Sp.FREE_NEXT,3).draw(2).exhaust() );
		add( new Card( "oblivion", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 3 ).dmg(60).exhaust() );
		add( new Card( "time_loop", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.COPY_LAST,0).draw(2).energy(1).exhaust() );
		add( new Card( "phantom_legion", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.ADD_TOKEN,8).token("shiv").exhaust() );
		add( new Card( "anomaly", Card.Kind.POWER, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.ENERGY_MAX,2) );
		add( new Card( "ghost_form", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).block(20).sp(Card.Sp.WARD,3).exhaust() );
		add( new Card( "reality_tear", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(6,8).vuln(3) );
		add( new Card( "second_birth", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).heal(20).sp(Card.Sp.MAXHP,10).exhaust() );
		add( new Card( "pure_hope", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).heal(25).block(15).draw(2).sp(Card.Sp.MAXHP,15).exhaust() );
		add( new Card( "sunrise", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).str(2).sp(Card.Sp.HEAL_TURN,8) );
		add( new Card( "flawless_strike", Card.Kind.ATTACK, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).dmg(15,4).vuln(2).weak(2) );
		add( new Card( "golden_age", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 3 ).str(3).sp(Card.Sp.DRAW_TURN,3) );
		add( new Card( "miracle", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).energy(4).draw(4).heal(10).exhaust() );
		add( new Card( "limitless", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 4 ).str(3).sp(Card.Sp.BLOCK_PLAY,4) );
		add( new Card( "w_cleaving_arc", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 2 ).dmg(8,2).block(4).lock("WARRIOR") );
		add( new Card( "w_war_banner", Card.Kind.POWER, Card.Rarity.RARE, Card.Origin.CLASS, 2 ).str(2).sp(Card.Sp.BLOCK_TURN,2).lock("WARRIOR") );
		add( new Card( "w_titan_fall", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 3 ).dmg(20).sp(Card.Sp.STR_SCALE,5).exhaust().lock("WARRIOR") );
		add( new Card( "w_unbroken", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASS, 2 ).block(40).sp(Card.Sp.WARD,2).exhaust().lock("WARRIOR") );
		add( new Card( "m_arcane_missile", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 1 ).dmg(3,3).draw(1).lock("MAGE") );
		add( new Card( "m_frost_nova", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASS, 2 ).weak(3).vuln(2).block(8).lock("MAGE") );
		add( new Card( "m_meteor", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 3 ).dmg(36).poison(10).exhaust().lock("MAGE") );
		add( new Card( "m_archmage", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASS, 3 ).sp(Card.Sp.ENERGY_MAX,2).lock("MAGE") );
		add( new Card( "r_backstab", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 1 ).dmg(6).sp(Card.Sp.OPENER,8).lock("ROGUE") );
		add( new Card( "r_poisoned_blade", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASS, 1 ).dmg(6).poison(6).draw(1).lock("ROGUE") );
		add( new Card( "r_assassinate", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 2 ).dmg(24).vuln(2).sp(Card.Sp.OPENER,20).exhaust().lock("ROGUE") );
		add( new Card( "r_shadow_dance", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASS, 1 ).sp(Card.Sp.FREE_NEXT,5).draw(3).exhaust().lock("ROGUE") );
		add( new Card( "h_hunters_mark", Card.Kind.SKILL, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 0 ).vuln(2).poison(3).lock("HUNTRESS") );
		add( new Card( "h_multishot", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASS, 2 ).dmg(4,5).lock("HUNTRESS") );
		add( new Card( "h_wild_hunt", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 2 ).sp(Card.Sp.ADD_TOKEN,5).token("hawk").exhaust().lock("HUNTRESS") );
		add( new Card( "h_apex_predator", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASS, 3 ).dmg(8,6).poison(8).vuln(2).exhaust().lock("HUNTRESS") );
		add( new Card( "d_riposte", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 1 ).dmg(6).block(6).sp(Card.Sp.THORNS,1).lock("DUELIST") );
		add( new Card( "d_blade_flurry", Card.Kind.ATTACK, Card.Rarity.RARE, Card.Origin.CLASS, 1 ).dmg(2,4).draw(1).lock("DUELIST") );
		add( new Card( "d_perfect_form", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 2 ).str(3).sp(Card.Sp.DRAW_TURN,1).lock("DUELIST") );
		add( new Card( "d_dueling_master", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASS, 2 ).dmg(10).sp(Card.Sp.PER_PLAY,5).exhaust().lock("DUELIST") );
		add( new Card( "k_gnaw", Card.Kind.ATTACK, Card.Rarity.UNCOMMON, Card.Origin.CLASS, 0 ).dmg(4).poison(3).lock("RAT_KING") );
		add( new Card( "k_sewer_feast", Card.Kind.SKILL, Card.Rarity.RARE, Card.Origin.CLASS, 1 ).heal(10).draw(1).exhaust().lock("RAT_KING") );
		add( new Card( "k_plague_horde", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASS, 2 ).sp(Card.Sp.ADD_TOKEN,8).token("rat_token").exhaust().lock("RAT_KING") );
		add( new Card( "k_king_of_rats", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASS, 2 ).str(2).sp(Card.Sp.ADD_TOKEN,10).token("rat_token").exhaust().lock("RAT_KING") );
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
		float[] w = { 60 - tier * 8, 28 + tier * 2, 10 + tier * 5, 2 + tier * 2, Math.max( 0, tier - 1 ) * 0.5f };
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
			case MYTHICAL: v = 150; break;
			case UNREAL: v = 300; break;
			case OPTIMISTIC: v = 600; break;
			default: v = 5; break;
		}
		return c.plus ? v * 3 : v;
	}

	public static int upgradeCost( Card c ) {
		switch ( c.rarity ) {
			case UNCOMMON: return 45;
			case RARE: return 100;
			case LEGENDARY: return 220;
			case MYTHICAL: return 400;
			case UNREAL: return 800;
			case OPTIMISTIC: return 1600;
			default: return 20;
		}
	}

	public static int craftCost( Card c ) {
		switch ( c.rarity ) {
			case UNCOMMON: return 80;
			case RARE: return 200;
			case LEGENDARY: return 500;
			case MYTHICAL: return 1000;
			case UNREAL: return 2200;
			case OPTIMISTIC: return 5000;
			default: return 30;
		}
	}
}
