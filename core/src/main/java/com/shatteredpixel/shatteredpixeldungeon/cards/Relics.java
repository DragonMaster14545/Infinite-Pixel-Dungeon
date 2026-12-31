package com.shatteredpixel.shatteredpixeldungeon.cards;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDuel;

public class Relics {

	public static final String[] GENERAL = {
			"vigor", "lantern", "anchor", "satchel", "whetstone", "ember", "aegis", "moss", "thorn_ring", "phoenix",
			"crystal_ball", "purse", "scholar",
			"bloodstone", "war_drum", "hourglass", "venom_flask", "shield_charm", "ruby_ring", "glass_cannon", "salve", "sharp_edge", "opening_hex",
			"spiked_greaves", "quiver", "echo_stone", "lucky_clover", "plague_mask", "frost_bead", "ironwood_staff", "war_banner", "second_wind_relic",
			"heavy_pack", "shiv_sheath", "bulwark_ring", "executioner", "ghost_veil", "gambler_dice", "blood_chalice", "curio_lens", "dust_pouch",
			"bloodied_blade", "ancient_idol"
	};

	public static final String[] CLASS = { "seal", "focus_staff", "shadow_cloak", "spirit_bow", "rapier_grip", "rat_crown" };

	public static final int MAX_EQUIPPED = 3;

	public static String classRelic( String heroKey ) {
		if ( heroKey == null ) return null;
		switch ( heroKey ) {
			case "WARRIOR": return "seal";
			case "MAGE": return "focus_staff";
			case "ROGUE": return "shadow_cloak";
			case "HUNTRESS": return "spirit_bow";
			case "DUELIST": return "rapier_grip";
			case "RAT_KING": return "rat_crown";
			default: return null;
		}
	}

	public static boolean isClassRelic( String id ) {
		for (String s : CLASS) if ( s.equals( id ) ) return true;
		return false;
	}

	public static boolean isGeneral( String id ) {
		for (String s : GENERAL) if ( s.equals( id ) ) return true;
		return false;
	}

	public static int price( String id ) {
		switch ( id ) {
			case "vigor": case "anchor": case "ember": case "moss": return 100;
			case "lantern": case "whetstone": case "purse": return 130;
			case "thorn_ring": return 150;
			case "satchel": case "aegis": case "crystal_ball": return 170;
			case "scholar": return 260;
			case "bloodstone": case "sharp_edge": case "salve": case "shield_charm": return 140;
			case "venom_flask": case "plague_mask": case "dust_pouch": case "curio_lens": return 160;
			case "war_drum": case "hourglass": case "spiked_greaves": case "frost_bead": case "opening_hex": case "bulwark_ring": return 180;
			case "glass_cannon": case "ruby_ring": case "heavy_pack": case "bloodied_blade": case "blood_chalice": return 200;
			case "echo_stone": case "lucky_clover": case "ironwood_staff": case "war_banner": case "shiv_sheath": case "gambler_dice": return 230;
			case "quiver": case "executioner": case "ghost_veil": case "second_wind_relic": return 280;
			case "ancient_idol": return 600;
			case "phoenix": return 320;
			default: return 200;
		}
	}

	public static String name( String id ) {
		return Messages.get( WndDuel.class, "rl_" + id );
	}

	public static String desc( String id ) {
		return Messages.get( WndDuel.class, "rld_" + id );
	}
}
