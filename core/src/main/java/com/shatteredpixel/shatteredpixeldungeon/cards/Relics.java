package com.shatteredpixel.shatteredpixeldungeon.cards;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDuel;

public class Relics {

	public static final String[] GENERAL = {
			"vigor", "lantern", "anchor", "satchel", "whetstone", "ember", "aegis", "moss", "thorn_ring", "phoenix",
			"crystal_ball", "purse", "scholar"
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
