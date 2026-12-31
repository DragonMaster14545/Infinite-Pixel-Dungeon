package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.cards.Card;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import java.util.HashMap;

public class CardArt {

	private static class Frame extends Image {
		Frame( String asset, int fw, int fh, int index ) {
			super( asset );
			TextureFilm film = new TextureFilm( texture, fw, fh );
			frame( film.get( index ) );
		}
	}

	private static class Spec {
		final String asset;
		final int w;
		final int h;
		final int index;

		Spec( String asset, int w, int h, int index ) {
			this.asset = asset;
			this.w = w;
			this.h = h;
			this.index = index;
		}
	}

	private static final HashMap<String, Spec> MOBS = new HashMap<>();
	private static final HashMap<String, Integer> ITEMS = new HashMap<>();
	private static final HashMap<String, Integer> RELICS = new HashMap<>();
	private static final HashMap<String, String> OPPONENTS = new HashMap<>();

	private static void mob( String id, String asset, int w, int h, int index ) {
		MOBS.put( id, new Spec( asset, w, h, index ) );
	}

	private static void item( int sprite, String... ids ) {
		for (String id : ids) ITEMS.put( id, sprite );
	}

	private static void relic( int sprite, String... ids ) {
		for (String id : ids) RELICS.put( id, sprite );
	}

	static {
		mob( "rat", Assets.Sprites.RAT, 16, 15, 0 );
		mob( "albino", Assets.Sprites.RAT, 16, 15, 16 );
		mob( "fetid_rat", Assets.Sprites.RAT, 16, 15, 32 );
		mob( "gnoll", Assets.Sprites.GNOLL, 12, 15, 0 );
		mob( "trickster", Assets.Sprites.GNOLL, 12, 15, 21 );
		mob( "crab", Assets.Sprites.CRAB, 16, 16, 0 );
		mob( "skeleton", Assets.Sprites.SKELETON, 12, 15, 0 );
		mob( "thief", Assets.Sprites.THIEF, 12, 13, 0 );
		mob( "bat", Assets.Sprites.BAT, 15, 15, 0 );
		mob( "brute", Assets.Sprites.BRUTE, 12, 16, 0 );
		mob( "shaman", Assets.Sprites.SHAMAN, 12, 15, 0 );
		mob( "spinner", Assets.Sprites.SPINNER, 16, 16, 0 );
		mob( "golem", Assets.Sprites.GOLEM, 17, 19, 0 );
		mob( "monk", Assets.Sprites.MONK, 15, 14, 1 );
		mob( "warlock", Assets.Sprites.WARLOCK, 12, 15, 0 );
		mob( "ghoul", Assets.Sprites.GHOUL, 12, 14, 0 );
		mob( "elemental", Assets.Sprites.ELEMENTAL, 12, 14, 0 );
		mob( "eye", Assets.Sprites.EYE, 16, 18, 0 );
		mob( "scorpio", Assets.Sprites.SCORPIO, 17, 17, 0 );
		mob( "succubus", Assets.Sprites.SUCCUBUS, 12, 15, 0 );
		mob( "necromancer", Assets.Sprites.NECRO, 16, 16, 0 );
		mob( "goo", Assets.Sprites.GOO, 20, 14, 0 );
		mob( "tengu", Assets.Sprites.TENGU, 14, 16, 0 );
		mob( "dm300", Assets.Sprites.DM300, 25, 22, 0 );
		mob( "dwarf_king", Assets.Sprites.KING, 16, 16, 0 );
		mob( "yog", Assets.Sprites.YOG, 20, 19, 0 );

		OPPONENTS.put( "rat_pack", "rat" );
		OPPONENTS.put( "gnoll_brute", "brute" );
		OPPONENTS.put( "crab_duelist", "crab" );
		OPPONENTS.put( "thief", "thief" );
		OPPONENTS.put( "skeleton_knight", "skeleton" );
		OPPONENTS.put( "warlock", "warlock" );
		OPPONENTS.put( "bat_swarm", "bat" );
		OPPONENTS.put( "golem", "golem" );
		OPPONENTS.put( "succubus", "succubus" );
		OPPONENTS.put( "elemental", "elemental" );
		OPPONENTS.put( "goo", "goo" );
		OPPONENTS.put( "tengu", "tengu" );
		OPPONENTS.put( "dm300", "dm300" );
		OPPONENTS.put( "dwarf_king", "dwarf_king" );
		OPPONENTS.put( "yog", "yog" );

		item( ItemSpriteSheet.SWORD, "strike" );
		item( ItemSpriteSheet.ROUND_SHIELD, "defend", "w_shield_bash" );
		item( ItemSpriteSheet.MACE, "bash" );
		item( ItemSpriteSheet.DAGGER, "quick_slash" );
		item( ItemSpriteSheet.WAR_HAMMER, "heavy_blow" );
		item( ItemSpriteSheet.SAI, "twin_strike" );
		item( ItemSpriteSheet.THROWING_KNIFE, "flurry" );
		item( ItemSpriteSheet.DIRK, "pommel" );
		item( ItemSpriteSheet.ARMOR_LEATHER, "shrug" );
		item( ItemSpriteSheet.ARMOR_CLOTH, "brace" );
		item( ItemSpriteSheet.ARMOR_MAIL, "guard" );
		item( ItemSpriteSheet.STONE_AUGMENTATION, "sharpen" );
		item( ItemSpriteSheet.POISON_DART, "poison_dart" );
		item( ItemSpriteSheet.SPEAR, "jab" );
		item( ItemSpriteSheet.ENERGY, "rally" );
		item( ItemSpriteSheet.STONE_CLAIRVOYANCE, "focus", "meditate" );
		item( ItemSpriteSheet.MASK, "taunt" );
		item( ItemSpriteSheet.DEWDROP, "bandage" );
		item( ItemSpriteSheet.RUSTY_SHIELD, "iron_wave" );
		item( ItemSpriteSheet.CUDGEL, "headbutt" );
		item( ItemSpriteSheet.GLOVES, "uppercut" );
		item( ItemSpriteSheet.BATTLE_AXE, "berserk_blow" );
		item( ItemSpriteSheet.GAUNTLETS, "body_slam" );
		item( ItemSpriteSheet.WAR_SCYTHE, "whirlwind" );
		item( ItemSpriteSheet.GREATAXE, "reckless_swing" );
		item( ItemSpriteSheet.ARMOR_PLATE, "fortify" );
		item( ItemSpriteSheet.THROWING_SPIKE, "thorn_wall" );
		item( ItemSpriteSheet.TORCH, "inflame" );
		item( ItemSpriteSheet.ARMOR_SCALE, "metallicize" );
		item( ItemSpriteSheet.SEED_SUNGRASS, "regen_charm" );
		item( ItemSpriteSheet.SEED_SORROWMOSS, "toxic_aura" );
		item( ItemSpriteSheet.ADRENALINE_DART, "adrenaline_rush" );
		item( ItemSpriteSheet.PETAL, "deep_breath" );
		item( ItemSpriteSheet.ROT_DART, "venom_strike" );
		item( ItemSpriteSheet.ARTIFACT_HORN1, "war_cry" );
		item( ItemSpriteSheet.RAPIER, "lunge" );
		item( ItemSpriteSheet.ELIXIR_MIGHT, "limit_break" );
		item( ItemSpriteSheet.BREW_CAUSTIC, "catalyst" );
		item( ItemSpriteSheet.BLOOD_VIAL, "blood_pact" );
		item( ItemSpriteSheet.GREATSWORD, "judgement" );
		item( ItemSpriteSheet.PHASE_SHIFT, "echo_form" );
		item( ItemSpriteSheet.HOLY_DART, "purify" );
		item( ItemSpriteSheet.ARTIFACT_BEACON, "overclock" );
		item( ItemSpriteSheet.KATANA, "omnislash" );
		item( ItemSpriteSheet.ASSASSINS_BLADE, "finisher" );
		item( ItemSpriteSheet.CLOVER, "gamble" );
		item( ItemSpriteSheet.SKULL, "demon_form" );
		item( ItemSpriteSheet.ARTIFACT_TOOLKIT, "masterwork" );
		item( ItemSpriteSheet.BONES, "grim_bargain" );
		item( ItemSpriteSheet.GREATSHIELD, "bulwark" );
		item( ItemSpriteSheet.ANKH, "last_stand" );
		item( ItemSpriteSheet.FIRE_BOMB, "eternal_flame" );
		item( ItemSpriteSheet.ARTIFACT_HOURGLASS, "time_dilation" );
		item( ItemSpriteSheet.CURSE_INFUSE, "crippling_hex" );
		item( ItemSpriteSheet.STONE_BLINK, "reflex" );
		item( ItemSpriteSheet.JAVELIN, "opening_gambit" );
		item( ItemSpriteSheet.REMAINS, "wound" );

		item( ItemSpriteSheet.POTION_CRIMSON, "potion_healing" );
		item( ItemSpriteSheet.POTION_GOLDEN, "potion_strength" );
		item( ItemSpriteSheet.POTION_TURQUOISE, "potion_haste" );
		item( ItemSpriteSheet.POTION_AZURE, "potion_frost" );
		item( ItemSpriteSheet.POTION_AMBER, "potion_fire" );
		item( ItemSpriteSheet.POTION_JADE, "potion_toxic" );
		item( ItemSpriteSheet.POTION_SILVER, "potion_levitation" );
		item( ItemSpriteSheet.POTION_INDIGO, "potion_mind_vision" );
		item( ItemSpriteSheet.POTION_IVORY, "potion_purity" );
		item( ItemSpriteSheet.SCROLL_KAUNAN, "scroll_upgrade" );
		item( ItemSpriteSheet.SCROLL_SOWILO, "scroll_teleport" );
		item( ItemSpriteSheet.SCROLL_LAGUZ, "scroll_rage" );
		item( ItemSpriteSheet.SCROLL_YNGVI, "scroll_lullaby" );
		item( ItemSpriteSheet.SCROLL_GYFU, "scroll_mirror" );
		item( ItemSpriteSheet.SCROLL_RAIDO, "scroll_recharging" );
		item( ItemSpriteSheet.SCROLL_ISAZ, "scroll_mapping" );
		item( ItemSpriteSheet.SCROLL_MANNAZ, "scroll_blast" );
		item( ItemSpriteSheet.WAND_MAGIC_MISSILE, "wand_missile" );
		item( ItemSpriteSheet.WAND_FIREBOLT, "wand_firebolt" );
		item( ItemSpriteSheet.WAND_LIGHTNING, "wand_lightning" );
		item( ItemSpriteSheet.WAND_DISINTEGRATION, "wand_disintegration" );
		item( ItemSpriteSheet.WAND_CORRUPTION, "wand_corruption" );
		item( ItemSpriteSheet.WAND_REGROWTH, "wand_regrowth" );
		item( ItemSpriteSheet.WAND_TRANSFUSION, "wand_transfusion" );
		item( ItemSpriteSheet.WAND_WARDING, "wand_warding" );

		item( ItemSpriteSheet.LONGSWORD, "w_bloodthirst" );
		item( ItemSpriteSheet.ARMOR_WARRIOR, "w_entrench" );
		item( ItemSpriteSheet.BARRICADE, "w_barricade" );
		item( ItemSpriteSheet.SEAL, "w_last_bastion" );
		item( ItemSpriteSheet.MAGES_STAFF, "m_spark" );
		item( ItemSpriteSheet.WAND_PRISMATIC_LIGHT, "m_hex_bolt" );
		item( ItemSpriteSheet.ARTIFACT_SPELLBOOK, "m_mana_surge" );
		item( ItemSpriteSheet.WAND_CORROSION, "m_venom_burst" );
		item( ItemSpriteSheet.ARMOR_MAGE, "m_overload" );
		item( ItemSpriteSheet.SICKLE, "r_ambush" );
		item( ItemSpriteSheet.KUNAI, "r_combo_strike", "shiv" );
		item( ItemSpriteSheet.SHURIKEN, "r_blade_dance" );
		item( ItemSpriteSheet.ARTIFACT_CLOAK, "r_smoke_screen" );
		item( ItemSpriteSheet.ARMOR_ROGUE, "r_death_mark" );
		item( ItemSpriteSheet.SPIRIT_BOW, "h_volley" );
		item( ItemSpriteSheet.SPIRIT_ARROW, "h_poison_arrow" );
		item( ItemSpriteSheet.ARMOR_HUNTRESS, "h_spirit_hawk" );
		item( ItemSpriteSheet.TRAP_MECHANISM, "h_snare_trap" );
		item( ItemSpriteSheet.CROSSBOW, "h_rain_of_arrows" );
		item( ItemSpriteSheet.BOW_FRAGMENT, "hawk" );
		item( ItemSpriteSheet.SHORTSWORD, "d_parry" );
		item( ItemSpriteSheet.WHIP, "d_feint" );
		item( ItemSpriteSheet.ARMOR_DUELIST, "d_tempo" );
		item( ItemSpriteSheet.SCIMITAR, "d_rising_tempo" );
		item( ItemSpriteSheet.RUNIC_BLADE, "d_final_flourish" );
		item( ItemSpriteSheet.RAT_SKULL, "k_rat_swarm", "rat_token" );
		item( ItemSpriteSheet.ARTIFACT_SANDALS, "k_scurry" );
		item( ItemSpriteSheet.SEED_ROTBERRY, "k_plague_bite" );
		item( ItemSpriteSheet.CROWN, "k_royal_decree" );
		item( ItemSpriteSheet.AMULET, "k_rat_tide" );

		item( ItemSpriteSheet.SWORD, "slash" );
		item( ItemSpriteSheet.BATTLE_AXE, "cleave" );
		item( ItemSpriteSheet.DIRK, "low_blow" );
		item( ItemSpriteSheet.ROUND_SHIELD, "shield_up" );
		item( ItemSpriteSheet.HEALING_DART, "patch_up" );
		item( ItemSpriteSheet.GLOVES, "snap_kick" );
		item( ItemSpriteSheet.STONE_BLINK, "duck" );
		item( ItemSpriteSheet.ARMOR_SCALE, "stone_skin" );
		item( ItemSpriteSheet.BREW_CAUSTIC, "acid_flask" );
		item( ItemSpriteSheet.BLINDING_DART, "dirty_trick" );
		item( ItemSpriteSheet.ARMOR_LEATHER, "ready_stance" );
		item( ItemSpriteSheet.THROWING_KNIFE, "hasty_stab" );
		item( ItemSpriteSheet.WAR_HAMMER, "anvil_drop" );
		item( ItemSpriteSheet.WORN_SHORTSWORD, "rusty_blade" );
		item( ItemSpriteSheet.STONE_AUGMENTATION, "bolster" );
		item( ItemSpriteSheet.DEWDROP, "second_wind" );
		item( ItemSpriteSheet.ROT_DART, "spit" );
		item( ItemSpriteSheet.ARMOR_MAIL, "bulk_up" );
		item( ItemSpriteSheet.SHOCKING_DART, "jolt" );
		item( ItemSpriteSheet.CUDGEL, "scrap" );
		item( ItemSpriteSheet.STONE_FEAR, "stagger" );
		item( ItemSpriteSheet.POUCH, "gather" );
		item( ItemSpriteSheet.POISON_DART, "prick" );
		item( ItemSpriteSheet.RUSTY_SHIELD, "hold_line" );
		item( ItemSpriteSheet.GAUNTLETS, "knuckle" );
		item( ItemSpriteSheet.JAVELIN, "trick_shot" );
		item( ItemSpriteSheet.SHORTSWORD, "riposte" );
		item( ItemSpriteSheet.THROWING_SPIKE, "spiked_armor" );
		item( ItemSpriteSheet.SEED_SORROWMOSS, "envenom" );
		item( ItemSpriteSheet.STONE_DISARM, "shredder" );
		item( ItemSpriteSheet.ASSASSINS_BLADE, "vital_strike" );
		item( ItemSpriteSheet.BONES, "bone_pile" );
		item( ItemSpriteSheet.MACE, "brawn" );
		item( ItemSpriteSheet.FLAIL, "wild_swing" );
		item( ItemSpriteSheet.SCIMITAR, "echoing_blow" );
		item( ItemSpriteSheet.GLAIVE, "sunder" );
		item( ItemSpriteSheet.STONE_CLAIRVOYANCE, "steady_aim" );
		item( ItemSpriteSheet.ADRENALINE_DART, "adrenal_surge" );
		item( ItemSpriteSheet.MEAT_PIE, "feast" );
		item( ItemSpriteSheet.ARTIFACT_ROSE1, "mending_aura" );
		item( ItemSpriteSheet.ARTIFACT_HORN2, "piercing_cry" );
		item( ItemSpriteSheet.ELIXIR_MIGHT, "battle_trance" );
		item( ItemSpriteSheet.WAND_BLAST_WAVE, "quake" );
		item( ItemSpriteSheet.POTION_JADE, "poison_mist" );
		item( ItemSpriteSheet.RAPIER, "parry_riposte" );
		item( ItemSpriteSheet.PHASE_SHIFT, "flicker" );
		item( ItemSpriteSheet.INCENDIARY_DART, "ember_toss" );
		item( ItemSpriteSheet.GREATAXE, "titans_grip" );
		item( ItemSpriteSheet.FLASHBANG, "smoke_bomb" );
		item( ItemSpriteSheet.ARMOR_PLATE, "iron_will" );
		item( ItemSpriteSheet.SICKLE, "harvest" );
		item( ItemSpriteSheet.STONE_INTUITION, "expose_weakness" );
		item( ItemSpriteSheet.STARHAMMER, "titan_slam" );
		item( ItemSpriteSheet.POTION_CHARCOAL, "plague_cloud" );
		item( ItemSpriteSheet.ARMOR_WARRIOR, "fortress_stance" );
		item( ItemSpriteSheet.SHURIKEN, "blade_storm" );
		item( ItemSpriteSheet.WAND_FROST, "mind_freeze" );
		item( ItemSpriteSheet.VAMPIRISM, "soul_siphon" );
		item( ItemSpriteSheet.WAND_CORROSION, "corrosive_spray" );
		item( ItemSpriteSheet.POTION_CRIMSON, "phoenix_feather" );
		item( ItemSpriteSheet.DM300_BAG, "war_machine" );
		item( ItemSpriteSheet.ARCANE_BOMB, "arcane_burst" );
		item( ItemSpriteSheet.WAR_SCYTHE, "crushing_blow" );
		item( ItemSpriteSheet.SKULL, "endless_void" );
		item( ItemSpriteSheet.BLOOD_VIAL, "blood_rite" );
		item( ItemSpriteSheet.GREATSHIELD, "sentinel" );
		item( ItemSpriteSheet.SEED_ROTBERRY, "toxic_apotheosis" );
		item( ItemSpriteSheet.EXOTIC_GYFU, "mirror_dance" );
		item( ItemSpriteSheet.WAND_AVALANCHE, "gale_force" );
		item( ItemSpriteSheet.RUNIC_BLADE, "bargain_blade" );
		item( ItemSpriteSheet.FIRE_BOMB, "purging_flame" );
		item( ItemSpriteSheet.WAND_WARDING, "ward_circle" );
		item( ItemSpriteSheet.KATANA, "relentless" );
		item( ItemSpriteSheet.TRAP_MECHANISM, "mark_prey" );
		item( ItemSpriteSheet.DARK_RUNIC, "ragnarok" );
		item( ItemSpriteSheet.SEARING_SLASHER, "cataclysm" );
		item( ItemSpriteSheet.ARMOR_RAT_KING, "immortal_bulwark" );
		item( ItemSpriteSheet.ELIXIR_TOXIC, "venom_god" );
		item( ItemSpriteSheet.GROWTHSWORD, "star_fall" );
		item( ItemSpriteSheet.ARTIFACT_CHAINS, "eternal_guard" );
		item( ItemSpriteSheet.ARTIFACT_SPELLBOOK, "mind_over_matter" );
		item( ItemSpriteSheet.ELIXIR_DRAGON, "plaguebearer" );
		item( ItemSpriteSheet.EXOTIC_ISAZ, "paradox" );
		item( ItemSpriteSheet.OBLIVION_SHARD, "oblivion" );
		item( ItemSpriteSheet.ARTIFACT_HOURGLASS, "time_loop" );
		item( ItemSpriteSheet.SHURIKEN_SHADOW, "phantom_legion" );
		item( ItemSpriteSheet.CHAOTIC_CENSER, "anomaly" );
		item( ItemSpriteSheet.EXOTIC_RAIDO, "ghost_form" );
		item( ItemSpriteSheet.WAND_UNSTABLE, "reality_tear" );
		item( ItemSpriteSheet.POTION_BISTRE, "second_birth" );
		item( ItemSpriteSheet.ARTIFACT_ROSE3, "pure_hope" );
		item( ItemSpriteSheet.SUNDIAL, "sunrise" );
		item( ItemSpriteSheet.KING_BLADE, "flawless_strike" );
		item( ItemSpriteSheet.GOLD, "golden_age" );
		item( ItemSpriteSheet.ANKH, "miracle" );
		item( ItemSpriteSheet.ARTIFACT_BEACON, "limitless" );
		item( ItemSpriteSheet.BATTLE_AXE, "w_cleaving_arc" );
		item( ItemSpriteSheet.ARTIFACT_HORN1, "w_war_banner" );
		item( ItemSpriteSheet.WAR_HAMMER, "w_titan_fall" );
		item( ItemSpriteSheet.ARMOR_PLATE, "w_unbroken" );
		item( ItemSpriteSheet.WAND_MAGIC_MISSILE, "m_arcane_missile" );
		item( ItemSpriteSheet.POTION_AZURE, "m_frost_nova" );
		item( ItemSpriteSheet.FIRE_BOMB, "m_meteor" );
		item( ItemSpriteSheet.MAGES_STAFF, "m_archmage" );
		item( ItemSpriteSheet.DAGGER, "r_backstab" );
		item( ItemSpriteSheet.KUNAI, "r_poisoned_blade" );
		item( ItemSpriteSheet.ASSASSINS_BLADE, "r_assassinate" );
		item( ItemSpriteSheet.ARTIFACT_CLOAK, "r_shadow_dance" );
		item( ItemSpriteSheet.SPIRIT_ARROW, "h_hunters_mark" );
		item( ItemSpriteSheet.CROSSBOW, "h_multishot" );
		item( ItemSpriteSheet.BOW_FRAGMENT, "h_wild_hunt" );
		item( ItemSpriteSheet.SPIRIT_BOW, "h_apex_predator" );
		item( ItemSpriteSheet.WHIP, "d_riposte" );
		item( ItemSpriteSheet.SAI, "d_blade_flurry" );
		item( ItemSpriteSheet.ARMOR_DUELIST, "d_perfect_form" );
		item( ItemSpriteSheet.LONGSWORD, "d_dueling_master" );
		item( ItemSpriteSheet.RAT_SKULL, "k_gnaw" );
		item( ItemSpriteSheet.CHEESE, "k_sewer_feast" );
		item( ItemSpriteSheet.ARTIFACT_SANDALS, "k_plague_horde" );
		item( ItemSpriteSheet.CROWN, "k_king_of_rats" );

		relic( ItemSpriteSheet.BLOOD_VIAL, "vigor" );
		relic( ItemSpriteSheet.CANDLE, "lantern" );
		relic( ItemSpriteSheet.ARTIFACT_CHAINS, "anchor" );
		relic( ItemSpriteSheet.POUCH, "satchel" );
		relic( ItemSpriteSheet.STONE_AUGMENTATION, "whetstone" );
		relic( ItemSpriteSheet.EMBER, "ember" );
		relic( ItemSpriteSheet.GREATSHIELD, "aegis" );
		relic( ItemSpriteSheet.MOSSY_CLUMP, "moss" );
		relic( ItemSpriteSheet.ARTIFACT_CAPE, "thorn_ring" );
		relic( ItemSpriteSheet.ANKH, "phoenix" );
		relic( ItemSpriteSheet.ARTIFACT_TALISMAN, "crystal_ball" );
		relic( ItemSpriteSheet.GOLD, "purse" );
		relic( ItemSpriteSheet.GUIDE_PAGE, "scholar" );
		relic( ItemSpriteSheet.SEAL, "seal" );
		relic( ItemSpriteSheet.MAGES_STAFF, "focus_staff" );
		relic( ItemSpriteSheet.ARTIFACT_CLOAK, "shadow_cloak" );
		relic( ItemSpriteSheet.SPIRIT_BOW, "spirit_bow" );
		relic( ItemSpriteSheet.RAPIER, "rapier_grip" );
		relic( ItemSpriteSheet.CROWN, "rat_crown" );

		relic( ItemSpriteSheet.RUBY, "bloodstone" );
		relic( ItemSpriteSheet.ARTIFACT_HORN3, "war_drum" );
		relic( ItemSpriteSheet.SUNDIAL, "hourglass" );
		relic( ItemSpriteSheet.VIAL, "venom_flask" );
		relic( ItemSpriteSheet.ARTIFACT_ARMBAND, "shield_charm" );
		relic( ItemSpriteSheet.RING_RUBY, "ruby_ring" );
		relic( ItemSpriteSheet.RING_GARNET, "glass_cannon" );
		relic( ItemSpriteSheet.HEALING_DART, "salve" );
		relic( ItemSpriteSheet.RING_TOPAZ, "sharp_edge" );
		relic( ItemSpriteSheet.CURSE_INFUSE, "opening_hex" );
		relic( ItemSpriteSheet.ARTIFACT_GREAVES, "spiked_greaves" );
		relic( ItemSpriteSheet.BANDOLIER, "quiver" );
		relic( ItemSpriteSheet.STONE_SHOCK, "echo_stone" );
		relic( ItemSpriteSheet.CLOVER, "lucky_clover" );
		relic( ItemSpriteSheet.MASK, "plague_mask" );
		relic( ItemSpriteSheet.STONE_SLEEP, "frost_bead" );
		relic( ItemSpriteSheet.QUARTERSTAFF, "ironwood_staff" );
		relic( ItemSpriteSheet.ARTIFACT_HORN1, "war_banner" );
		relic( ItemSpriteSheet.BERRY, "second_wind_relic" );
		relic( ItemSpriteSheet.BACKPACK, "heavy_pack" );
		relic( ItemSpriteSheet.HOLSTER, "shiv_sheath" );
		relic( ItemSpriteSheet.RING_ONYX, "bulwark_ring" );
		relic( ItemSpriteSheet.TOMAHAWK, "executioner" );
		relic( ItemSpriteSheet.EXOTIC_RAIDO, "ghost_veil" );
		relic( ItemSpriteSheet.GAMBLER, "gambler_dice" );
		relic( ItemSpriteSheet.ARTIFACT_CHALICE1, "blood_chalice" );
		relic( ItemSpriteSheet.EYE_OF_NEWT, "curio_lens" );
		relic( ItemSpriteSheet.DUST, "dust_pouch" );
		relic( ItemSpriteSheet.SHARD, "bloodied_blade" );
		relic( ItemSpriteSheet.AMULET, "ancient_idol" );

		mob( "swarm", Assets.Sprites.SWARM, 16, 16, 0 );
		OPPONENTS.put( "swarm", "swarm" );
		mob( "snake", Assets.Sprites.SNAKE, 12, 11, 0 );
		OPPONENTS.put( "snake", "snake" );
		mob( "slime", Assets.Sprites.SLIME, 14, 12, 0 );
		OPPONENTS.put( "slime", "slime" );
		mob( "gnoll_guard", Assets.Sprites.GNOLL_GUARD, 12, 16, 0 );
		OPPONENTS.put( "gnoll_guard", "gnoll_guard" );
		mob( "piranha", Assets.Sprites.PIRANHA, 12, 16, 0 );
		OPPONENTS.put( "piranha", "piranha" );
		mob( "wraith", Assets.Sprites.WRAITH, 14, 15, 0 );
		OPPONENTS.put( "wraith", "wraith" );
		mob( "mimic", Assets.Sprites.MIMIC, 16, 16, 0 );
		OPPONENTS.put( "mimic", "mimic" );
		mob( "guard", Assets.Sprites.GUARD, 12, 16, 0 );
		OPPONENTS.put( "guard", "guard" );
		mob( "gnoll_sapper", Assets.Sprites.GNOLL_SAPPER, 12, 15, 0 );
		OPPONENTS.put( "gnoll_sapper", "gnoll_sapper" );
		mob( "statue", Assets.Sprites.STATUE, 12, 15, 0 );
		OPPONENTS.put( "statue", "statue" );
		mob( "rat_king", Assets.Sprites.RATKING, 16, 17, 0 );
		OPPONENTS.put( "rat_king", "rat_king" );
		mob( "ripper", Assets.Sprites.RIPPER, 15, 14, 1 );
		OPPONENTS.put( "ripper", "ripper" );
		mob( "dm200", Assets.Sprites.DM200, 21, 18, 0 );
		OPPONENTS.put( "dm200", "dm200" );
		mob( "imp", Assets.Sprites.IMP, 12, 14, 0 );
		OPPONENTS.put( "imp", "imp" );
		mob( "fungal_queen", Assets.Sprites.FUNGAL_SPINNER, 16, 16, 0 );
		OPPONENTS.put( "fungal_queen", "fungal_queen" );
	}

	private static int fallback( Card c ) {
		switch ( c.kind ) {
			case ATTACK: return ItemSpriteSheet.SWORD;
			case POWER: return ItemSpriteSheet.ARTIFACT_BEACON;
			case CURSE: return ItemSpriteSheet.SKULL;
			default: return ItemSpriteSheet.ROUND_SHIELD;
		}
	}

	private static Image mobImage( String id ) {
		Spec s = MOBS.get( id );
		if ( s == null ) return new ItemSprite( ItemSpriteSheet.SKULL );
		return new Frame( s.asset, s.w, s.h, s.index );
	}

	public static Image card( Card c ) {
		if ( c.origin == Card.Origin.BEAST && MOBS.containsKey( c.baseId ) ) return mobImage( c.baseId );
		Integer sprite = ITEMS.get( c.baseId );
		int index = sprite != null ? sprite : fallback( c );
		return new ItemSprite( index );
	}

	public static Image opponent( String oppId ) {
		String beast = OPPONENTS.get( oppId );
		return mobImage( beast != null ? beast : oppId );
	}

	public static Image relic( String id ) {
		Integer sprite = RELICS.get( id );
		int index = sprite != null ? sprite : ItemSpriteSheet.EMBLEM;
		return new ItemSprite( index );
	}

	public static float fit( Image img, float box ) {
		float m = Math.max( img.width(), img.height() );
		float s = m > box ? box / m : 1f;
		img.scale.set( s );
		return s;
	}

	public static void place( Image img, float x, float y, float box ) {
		float s = fit( img, box );
		img.x = x + ( box - img.width() * s ) / 2f;
		img.y = y + ( box - img.height() * s ) / 2f;
		PixelScene.align( img );
	}

	public static RenderedTextBlock clamp( String text, int size, int maxWidth, int maxLines ) {
		RenderedTextBlock t = PixelScene.renderTextBlock( text, size );
		t.maxWidth( maxWidth );
		String cur = text;
		while ( t.nLines > maxLines && cur.length() > 4 ) {
			int cut = Math.max( 1, cur.length() / 8 );
			cur = cur.substring( 0, cur.length() - cut ).trim();
			t.text( cur + ".." );
		}
		return t;
	}
}
