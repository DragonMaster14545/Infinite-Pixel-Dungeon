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
		add( new Card( "excalibur", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 3 ).dmg(34).str(1).exhaust() );
		add( new Card( "mjolnir", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).dmg(24).sp(Card.Sp.RANDOM_DMG,12) );
		add( new Card( "godslayer_axe", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 3 ).dmg(30).vuln(3).exhaust() );
		add( new Card( "reaper_scythe", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).dmg(16).sp(Card.Sp.LIFESTEAL,0) );
		add( new Card( "storm_glaive", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).dmg(7,4) );
		add( new Card( "phantom_edge", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).dmg(14).sp(Card.Sp.RECUR,0) );
		add( new Card( "sunfire_blade", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).dmg(18).poison(8) );
		add( new Card( "viper_fang", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).dmg(6).sp(Card.Sp.PER_POISON,1) );
		add( new Card( "blood_moon", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).dmg(20).heal(10).self(4) );
		add( new Card( "gilded_greed", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).dmg(12).draw(2).energy(1) );
		add( new Card( "tower_shield", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).block(30).sp(Card.Sp.THORNS,3) );
		add( new Card( "dragon_scale", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 3 ).block(36).sp(Card.Sp.WARD,1).exhaust() );
		add( new Card( "gauntlets_of_might", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).str(2).sp(Card.Sp.BLOCK_TURN,3) );
		add( new Card( "war_banner_prime", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.STR_TURN,2).str(1) );
		add( new Card( "phoenix_rise", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).heal(18).block(10).exhaust() );
		add( new Card( "holy_grail", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.HEAL_TURN,5) );
		add( new Card( "sandals_of_hermes", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.DRAW_TURN,2) );
		add( new Card( "seven_league", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 0 ).energy(2).draw(2).exhaust() );
		add( new Card( "cloak_of_shadows", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).block(16).sp(Card.Sp.WARD,1).exhaust() );
		add( new Card( "armband_of_the_assassin", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.ATK_POISON,3) );
		add( new Card( "talisman_of_luck", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).draw(3).sp(Card.Sp.GAMBLE,0).exhaust() );
		add( new Card( "spellbook_of_ruin", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).dmg(10).sp(Card.Sp.PER_DEBUFF,8) );
		add( new Card( "toolkit_of_ages", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).draw(2).energy(1).block(8) );
		add( new Card( "hourglass_of_fate", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.FREEZE,0).draw(1).exhaust() );
		add( new Card( "rose_of_thorns", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.THORNS,5) );
		add( new Card( "horn_of_plenty", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).heal(8).draw(2).energy(1).exhaust() );
		add( new Card( "chains_of_binding", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).weak(3).vuln(3).frail(3) );
		add( new Card( "beacon_of_hope", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).block(12).heal(6).draw(1) );
		add( new Card( "elixir_of_the_dragon", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).str(3).exhaust() );
		add( new Card( "elixir_of_the_titan", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.MAXHP,12).heal(12).exhaust() );
		add( new Card( "aqua_blessing", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).block(10).sp(Card.Sp.BLOCK_PLAY,2) );
		add( new Card( "scroll_of_ruin", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).dmg(28).self(5).exhaust() );
		add( new Card( "scroll_of_dread", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).weak(4).frail(2).vuln(2) );
		add( new Card( "scroll_of_the_void", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.STRIP,0).vuln(3).block(10) );
		add( new Card( "infernal_brew", Card.Kind.ATTACK, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).dmg(10).poison(10).exhaust() );
		add( new Card( "blizzard_brew", Card.Kind.SKILL, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 1 ).weak(3).block(12).sp(Card.Sp.FREEZE,0).exhaust() );
		add( new Card( "ancient_throne", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).str(2).sp(Card.Sp.DRAW_TURN,1) );
		add( new Card( "wellspring", Card.Kind.POWER, Card.Rarity.LEGENDARY, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.HEAL_TURN,6) );
		add( new Card( "worldbreaker", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 4 ).dmg(55).vuln(3).exhaust() );
		add( new Card( "eclipse_edge", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 3 ).dmg(12,4).weak(2) );
		add( new Card( "godfall", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 3 ).dmg(40).sp(Card.Sp.STR_SCALE,4) );
		add( new Card( "sovereign_blade", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).dmg(24).sp(Card.Sp.PER_PLAY,4) );
		add( new Card( "seraph_spear", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).dmg(20).block(20) );
		add( new Card( "dragonbane", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 3 ).dmg(32).sp(Card.Sp.LOWHP,24) );
		add( new Card( "hellfire_whip", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).dmg(6,4).poison(6) );
		add( new Card( "verdant_edge", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).dmg(18).heal(12) );
		add( new Card( "lightning_lance", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).dmg(10).sp(Card.Sp.RANDOM_DMG,30) );
		add( new Card( "shuriken_storm", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, -1 ).dmg(6).sp(Card.Sp.X_ATTACK,0) );
		add( new Card( "meteor_swarm", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, -1 ).dmg(11).sp(Card.Sp.X_ATTACK,0) );
		add( new Card( "annihilation_ray", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 3 ).dmg(48).weak(2).exhaust() );
		add( new Card( "prismatic_burst", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).dmg(14,3).vuln(1) );
		add( new Card( "acid_deluge", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).dmg(10).sp(Card.Sp.DETONATE,2) );
		add( new Card( "earthshatter", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).dmg(22).block(14) );
		add( new Card( "avalanche_call", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 3 ).dmg(30).weak(3).vuln(2) );
		add( new Card( "frost_lance", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).dmg(16).sp(Card.Sp.FREEZE,0).exhaust() );
		add( new Card( "starfire_bolt", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 1 ).dmg(16).poison(6) );
		add( new Card( "war_of_ages", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 3 ).str(3).sp(Card.Sp.BLOCK_TURN,4) );
		add( new Card( "archmage_regalia", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 3 ).sp(Card.Sp.ENERGY_MAX,1) );
		add( new Card( "nightstalker_garb", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.ATK_POISON,4) );
		add( new Card( "wild_warden_mantle", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.DRAW_TURN,2) );
		add( new Card( "blade_saint_robe", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).str(2).sp(Card.Sp.THORNS,3) );
		add( new Card( "scale_of_ages", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).block(34).sp(Card.Sp.THORNS,4) );
		add( new Card( "chain_of_mastery", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).block(28).draw(2) );
		add( new Card( "aegis_of_dawn", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).block(24).sp(Card.Sp.WARD,2) );
		add( new Card( "ring_of_wealth", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.ENERGY_MAX,1) );
		add( new Card( "ring_of_valor", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).str(2).sp(Card.Sp.STR_TURN,1) );
		add( new Card( "ring_of_haste", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.DRAW_TURN,2) );
		add( new Card( "ring_of_elements", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.THORNS,6) );
		add( new Card( "ring_of_arcana", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.POISON_TURN,5) );
		add( new Card( "ring_of_tenacity", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.HEAL_TURN,6) );
		add( new Card( "ring_of_furor", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.BLOCK_PLAY,3) );
		add( new Card( "ring_of_force", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 1 ).dmg(18).sp(Card.Sp.PER_PLAY,3) );
		add( new Card( "ring_of_might", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.MAXHP,15).str(1).exhaust() );
		add( new Card( "sundial_of_aeons", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.ENERGY_NEXT,3).draw(2).exhaust() );
		add( new Card( "tooth_of_the_mimic", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 1 ).dmg(14).sp(Card.Sp.COPY_LAST,0) );
		add( new Card( "blood_vial_prime", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 0 ).heal(14).self(4).energy(1).exhaust() );
		add( new Card( "salt_cube", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 1 ).block(10).sp(Card.Sp.SHRED,3).vuln(2) );
		add( new Card( "wondrous_resin", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 1 ).block(16).sp(Card.Sp.BLOCK_KEEP,0) );
		add( new Card( "petrified_seed", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.BLOCK_TURN,5) );
		add( new Card( "mossy_clump", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.HEAL_TURN,7) );
		add( new Card( "eye_of_the_storm", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).vuln(3).weak(3).sp(Card.Sp.FREEZE,0).exhaust() );
		add( new Card( "ferret_tuft", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 0 ).sp(Card.Sp.FREE_NEXT,2).draw(1) );
		add( new Card( "eternal_font", Card.Kind.POWER, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 3 ).sp(Card.Sp.HEAL_TURN,8) );
		add( new Card( "barricade_wall", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).block(30).sp(Card.Sp.BLOCK_KEEP,0) );
		add( new Card( "living_statue", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).block(26).sp(Card.Sp.THORNS,5) );
		add( new Card( "void_cleaver", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 3 ).dmg(70).exhaust() );
		add( new Card( "rift_walker", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(9,6).vuln(2) );
		add( new Card( "singularity", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 3 ).dmg(24).sp(Card.Sp.PER_EXHAUST,10).exhaust() );
		add( new Card( "event_horizon", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(26).sp(Card.Sp.STRIP,0).exhaust() );
		add( new Card( "chrono_slash", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).dmg(18).sp(Card.Sp.RECUR,0).draw(1) );
		add( new Card( "pandemonium", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(4).sp(Card.Sp.RANDOM_DMG,60) );
		add( new Card( "glass_requiem", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 0 ).dmg(30).self(12).exhaust() );
		add( new Card( "tidal_crush", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(30).block(30) );
		add( new Card( "thousand_cuts", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(3,12) );
		add( new Card( "headsman", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(40).sp(Card.Sp.LOWHP,30) );
		add( new Card( "plague_comet", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 3 ).dmg(20).sp(Card.Sp.DETONATE,3).exhaust() );
		add( new Card( "soul_drain", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(24).heal(24) );
		add( new Card( "mirror_edge", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).dmg(10).sp(Card.Sp.COPY_LAST,0) );
		add( new Card( "star_chain", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(8,5).weak(2) );
		add( new Card( "divine_judgement", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 3 ).dmg(50).vuln(4).weak(4).exhaust() );
		add( new Card( "lich_touch", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(12).poison(20) );
		add( new Card( "oracle_sight", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 0 ).draw(5).exhaust() );
		add( new Card( "temporal_surge", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 0 ).energy(5).exhaust() );
		add( new Card( "grand_reset", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.GAMBLE,0).energy(2).draw(2).exhaust() );
		add( new Card( "stasis_field", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.FREEZE,0).block(25).exhaust() );
		add( new Card( "null_zone", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.STRIP,0).weak(5).vuln(5).exhaust() );
		add( new Card( "mass_mirror", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.COPY_LAST,0).block(20).draw(2).exhaust() );
		add( new Card( "time_skip", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.FREE_NEXT,5).draw(3).exhaust() );
		add( new Card( "overcharge", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 0 ).sp(Card.Sp.ENERGY_NEXT,5).self(8).exhaust() );
		add( new Card( "doppelganger", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.DOUBLE_NEXT,0).str(2).exhaust() );
		add( new Card( "endless_wall", Card.Kind.POWER, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 3 ).sp(Card.Sp.BLOCK_TURN,10) );
		add( new Card( "bottomless_pit", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).vuln(4).weak(4).poison(12) );
		add( new Card( "fountain_of_youth", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).heal(30).sp(Card.Sp.MAXHP,12).exhaust() );
		add( new Card( "hanging_gardens", Card.Kind.POWER, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.POISON_TURN,6) );
		add( new Card( "obsidian_gate", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).block(40).sp(Card.Sp.WARD,2).exhaust() );
		add( new Card( "crystal_cavern", Card.Kind.POWER, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.THORNS,8) );
		add( new Card( "tome_vault", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).draw(4).block(8) );
		add( new Card( "forgotten_altar", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).energy(2).heal(10).exhaust() );
		add( new Card( "alchemist_vat", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).dmg(8).poison(12) );
		add( new Card( "ember_field", Card.Kind.POWER, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.ATK_POISON,5) );
		add( new Card( "deep_waters", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).block(20).weak(3) );
		add( new Card( "exit_portal", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 0 ).sp(Card.Sp.GAMBLE,0).block(12) );
		add( new Card( "entrance_gate", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 0 ).draw(2).block(10) );
		add( new Card( "mine_boulder", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(34).self(6) );
		add( new Card( "overgrown_ruin", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).block(14).sp(Card.Sp.THORNS,4) );
		add( new Card( "shattered_idol", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.SHRED,5).vuln(3) );
		add( new Card( "bomb_of_ages", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(30).vuln(2).exhaust() );
		add( new Card( "arcane_blast", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(26).draw(1) );
		add( new Card( "holy_smite", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).dmg(20).heal(10) );
		add( new Card( "thunder_clap", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).dmg(14).weak(3).vuln(3) );
		add( new Card( "frostbite_bomb", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).dmg(12).sp(Card.Sp.FREEZE,0).exhaust() );
		add( new Card( "regrowth_surge", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).heal(16).block(16).str(1).exhaust() );
		add( new Card( "flashbang", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 0 ).weak(4).vuln(2).draw(1) );
		add( new Card( "shrapnel_storm", Card.Kind.ATTACK, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).dmg(5,7) );
		add( new Card( "reclaim_the_fallen", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.EXHAUST_DRAW,4).energy(1) );
		add( new Card( "summon_the_primal", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.ADD_TOKEN,6).token("shiv").block(10).exhaust() );
		add( new Card( "hope_eternal", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.HEAL_TURN,10) );
		add( new Card( "rising_sun", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).str(3).sp(Card.Sp.HEAL_TURN,6) );
		add( new Card( "silver_lining", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).block(20).heal(8).draw(2) );
		add( new Card( "lucky_break", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).energy(3).draw(3).heal(5).exhaust() );
		add( new Card( "second_chance", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).heal(30).sp(Card.Sp.MAXHP,10).exhaust() );
		add( new Card( "dawn_chorus", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).block(25).heal(15).draw(2) );
		add( new Card( "clear_skies", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.CLEANSE,0).block(25).draw(2) );
		add( new Card( "golden_hour", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).energy(3).draw(3).block(15).exhaust() );
		add( new Card( "fortunes_favor", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 3 ).sp(Card.Sp.ENERGY_MAX,2) );
		add( new Card( "blessed_blade", Card.Kind.ATTACK, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).dmg(24).heal(12).block(12) );
		add( new Card( "beacon_strike", Card.Kind.ATTACK, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).dmg(16,3).heal(6) );
		add( new Card( "radiant_lance", Card.Kind.ATTACK, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).dmg(32).vuln(3).weak(3) );
		add( new Card( "triumph", Card.Kind.ATTACK, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 3 ).dmg(45).heal(20).str(2).exhaust() );
		add( new Card( "vindication", Card.Kind.ATTACK, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).dmg(22).sp(Card.Sp.LOWHP,22).heal(10) );
		add( new Card( "bright_future", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 3 ).str(3).sp(Card.Sp.DRAW_TURN,2) );
		add( new Card( "steadfast_heart", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.BLOCK_TURN,10) );
		add( new Card( "kind_words", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).block(12).str(1).heal(4) );
		add( new Card( "lighthouse", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.BLOCK_PLAY,5) );
		add( new Card( "northern_star", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 3 ).str(4).sp(Card.Sp.ENERGY_MAX,1) );
		add( new Card( "healing_rain", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).heal(20).block(10).sp(Card.Sp.CLEANSE,0) );
		add( new Card( "warm_hearth", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.HEAL_TURN,7) );
		add( new Card( "sweet_victory", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).heal(12).energy(2).draw(2).exhaust() );
		add( new Card( "festival_cheer", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).draw(3).str(1).block(10) );
		add( new Card( "birthday_wish", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).heal(10).energy(2).str(1).exhaust() );
		add( new Card( "picnic", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).heal(16).block(12) );
		add( new Card( "feast_of_heroes", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).heal(30).str(2).draw(2).exhaust() );
		add( new Card( "rainbow_brew", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).energy(2).draw(2).heal(8).block(8).exhaust() );
		add( new Card( "sparkling_toast", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).str(2).heal(10).block(10).exhaust() );
		add( new Card( "good_omen", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).sp(Card.Sp.FREE_NEXT,3).block(10) );
		add( new Card( "choc_charm", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).block(14).heal(6).sp(Card.Sp.THORNS,2) );
		add( new Card( "fresh_start", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.CLEANSE,0).draw(3).energy(1) );
		add( new Card( "friends_in_need", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.ADD_TOKEN,4).token("hawk").block(12) );
		add( new Card( "happy_ending", Card.Kind.ATTACK, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).dmg(20).heal(20).exhaust() );
		add( new Card( "guardian_angel", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.WARD,3).heal(10).exhaust() );
		add( new Card( "lifeline", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).heal(15).block(15).exhaust() );
		add( new Card( "morning_dew", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).heal(10).draw(1).energy(1) );
		add( new Card( "bloom_of_hope", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.HEAL_TURN,6).str(1) );
		add( new Card( "seed_of_tomorrow", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.DRAW_TURN,2) );
		add( new Card( "clarity", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).draw(4).energy(1).exhaust() );
		add( new Card( "earthen_embrace", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).block(30).heal(10) );
		add( new Card( "sunlit_meadow", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.HEAL_TURN,9) );
		add( new Card( "open_door", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).draw(3).energy(1) );
		add( new Card( "clear_spring", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).heal(18).sp(Card.Sp.CLEANSE,0) );
		add( new Card( "hall_of_heroes", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 3 ).str(2).sp(Card.Sp.BLOCK_PLAY,3) );
		add( new Card( "sunken_treasure", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).energy(2).draw(2).block(10) );
		add( new Card( "angel_statue", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).block(32).heal(12).sp(Card.Sp.WARD,1) );
		add( new Card( "true_ending", Card.Kind.ATTACK, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 3 ).dmg(50).heal(25).str(3).exhaust() );
		add( new Card( "promise_kept", Card.Kind.ATTACK, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).dmg(15,4).heal(15) );
		add( new Card( "all_is_well", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 2 ).heal(40).block(30).sp(Card.Sp.CLEANSE,0).exhaust() );
		add( new Card( "brighter_days", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 3 ).sp(Card.Sp.DRAW_TURN,2) );
		add( new Card( "endless_optimism", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 4 ).str(3).sp(Card.Sp.ENERGY_MAX,2) );
		add( new Card( "stormcaller_staff", Card.Kind.ATTACK, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).dmg(8,5).weak(1) );
		add( new Card( "obsidian_aegis", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).block(30).vuln(2) );
		add( new Card( "gravity_well", Card.Kind.SKILL, Card.Rarity.MYTHICAL, Card.Origin.CLASSIC, 2 ).vuln(3).weak(3).block(16) );
		add( new Card( "abyssal_chorus", Card.Kind.SKILL, Card.Rarity.UNREAL, Card.Origin.CLASSIC, 2 ).sp(Card.Sp.ADD_TOKEN,5).token("rat_token").weak(3).exhaust() );
		add( new Card( "tailwind", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 0 ).draw(2).block(8).energy(1) );
		add( new Card( "gentle_rain", Card.Kind.POWER, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).sp(Card.Sp.HEAL_TURN,4) );
		add( new Card( "new_horizons", Card.Kind.SKILL, Card.Rarity.OPTIMISTIC, Card.Origin.CLASSIC, 1 ).draw(3).str(1).heal(6) );
		for (Card c : new ArrayList<>( BASE )) {
			Card cur = c;
			while ( cur.canUpgrade() ) {
				Card u = cur.makeUpgrade();
				ALL.add( u );
				BY_ID.put( u.id, u );
				cur = u;
			}
		}
	}

	private static final HashMap<String, Card> FUSED = new HashMap<>();
	private static final HashMap<String, Card> CUSTOM = new HashMap<>();
	public static final String FUSE_PREFIX = "fuse:";

	public static Card nextLevel( Card c ) {
		return c.canUpgrade() ? BY_ID.get( c.nextId() ) : null;
	}

	public static void registerCustom( Card c ) {
		CUSTOM.put( c.id, c );
	}

	public static ArrayList<Card> customCards() {
		return new ArrayList<>( CUSTOM.values() );
	}

	public static boolean fuseable( Card c ) {
		return c != null && c.origin != Card.Origin.CURSE && c.origin != Card.Origin.TOKEN && !c.isX() && c.playable() && !c.fused() && !c.custom();
	}

	public static String fuseProblem( Card a, Card b ) {
		if ( !fuseable( a ) || !fuseable( b ) ) return "fuse_bad";
		if ( a.origin == Card.Origin.CLASS && b.origin == Card.Origin.CLASS && !a.lock.equals( b.lock ) ) return "fuse_classes";
		return null;
	}

	public static String fuseId( Card a, Card b ) {
		String x = a.id;
		String y = b.id;
		if ( x.compareTo( y ) > 0 ) {
			String t = x;
			x = y;
			y = t;
		}
		return FUSE_PREFIX + x + "|" + y;
	}

	private static Card makeFused( String id ) {
		String[] parts = id.substring( FUSE_PREFIX.length() ).split( "\\|" );
		if ( parts.length != 2 ) return null;
		Card a = BY_ID.get( parts[0] );
		Card b = BY_ID.get( parts[1] );
		if ( a == null || b == null || fuseProblem( a, b ) != null ) return null;
		Card.Kind kind = a.kind == Card.Kind.POWER || b.kind == Card.Kind.POWER ? Card.Kind.POWER
				: ( a.kind == Card.Kind.ATTACK || b.kind == Card.Kind.ATTACK ? Card.Kind.ATTACK : Card.Kind.SKILL );
		Card.Rarity rarity = a.rarity.ordinal() >= b.rarity.ordinal() ? a.rarity : b.rarity;
		boolean cls = a.origin == Card.Origin.CLASS || b.origin == Card.Origin.CLASS;
		int sum = a.cost + b.cost;
		int cost = sum <= 0 ? 0 : Math.max( 1, sum - 1 );
		Card f = new Card( id, kind, rarity, cls ? Card.Origin.CLASS : Card.Origin.CLASSIC, cost );
		f.baseId = id;
		f.fuseA = a.id;
		f.fuseB = b.id;
		f.dmg = a.dmg;
		f.hits = a.hits;
		f.sp = a.sp;
		f.spv = a.spv;
		f.token = a.token;
		f.dmg2 = b.dmg;
		f.hits2 = b.hits;
		f.sp2 = b.sp;
		f.spv2 = b.spv;
		f.token2 = b.token;
		f.block = a.block + b.block;
		f.draw = a.draw + b.draw;
		f.energy = a.energy + b.energy;
		f.heal = a.heal + b.heal;
		f.str = a.str + b.str;
		f.vuln = a.vuln + b.vuln;
		f.weak = a.weak + b.weak;
		f.frail = a.frail + b.frail;
		f.poison = a.poison + b.poison;
		f.self = a.self + b.self;
		f.exhaust = a.exhaust || b.exhaust;
		f.retain = a.retain && b.retain;
		f.innate = a.innate || b.innate;
		if ( cls ) f.lock = a.origin == Card.Origin.CLASS ? a.lock : b.lock;
		return f;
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
		if ( id == null ) return null;
		Card c = BY_ID.get( id );
		if ( c != null ) return c;
		CustomCards.ensureLoaded();
		c = CUSTOM.get( id );
		if ( c != null ) return c;
		if ( id.startsWith( FUSE_PREFIX ) ) {
			c = FUSED.get( id );
			if ( c == null ) {
				c = makeFused( id );
				if ( c != null ) FUSED.put( id, c );
			}
		}
		return c;
	}

	public static Card fuse( Card a, Card b ) {
		if ( fuseProblem( a, b ) != null ) return null;
		return get( fuseId( a, b ) );
	}

	public static int fuseCost( Card a, Card b ) {
		return Math.max( 30, ( craftCost( a ) + craftCost( b ) ) / 2 );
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
			case CUSTOM: return 0;
			default: v = 5; break;
		}
		if ( c.fused() ) {
			Card a = get( c.fuseA );
			Card b = get( c.fuseB );
			return ( a == null ? 0 : dustValue( a ) ) + ( b == null ? 0 : dustValue( b ) );
		}
		return v * ( 1 + 2 * c.level );
	}

	public static int upgradeCost( Card c ) {
		int base;
		switch ( c.rarity ) {
			case UNCOMMON: base = 45; break;
			case RARE: base = 100; break;
			case LEGENDARY: base = 220; break;
			case MYTHICAL: base = 400; break;
			case UNREAL: base = 800; break;
			case OPTIMISTIC: base = 1600; break;
			default: base = 20;
		}
		return base * ( c.level + 1 );
	}

	public static int craftCost( Card c ) {
		switch ( c.rarity ) {
			case UNCOMMON: return 80;
			case RARE: return 200;
			case LEGENDARY: return 500;
			case MYTHICAL: return 1000;
			case UNREAL: return 2200;
			case OPTIMISTIC: return 5000;
			case CUSTOM: return 0;
			default: return 30;
		}
	}
}
