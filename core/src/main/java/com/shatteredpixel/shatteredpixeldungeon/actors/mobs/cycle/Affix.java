package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle;

import com.shatteredpixel.shatteredpixeldungeon.actors.elements.Elements;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public final class Affix {

	private Affix() {}

	public static final int HASTY = 0;
	public static final int HARDENED = 1;
	public static final int BRUTAL = 2;
	public static final int REGENERATING = 3;
	public static final int KEEN = 4;
	public static final int BARRIERED = 5;
	public static final int SCORCHING = 6;
	public static final int TOXIC = 7;
	public static final int BLEEDING = 8;
	public static final int SHOCKING = 9;
	public static final int FROSTBITE = 10;
	public static final int CORROSIVE = 11;
	public static final int SHADOWED = 12;
	public static final int CRIPPLING = 13;
	public static final int WEAKENING = 14;
	public static final int THORNY = 15;
	public static final int VAMPIRIC = 16;
	public static final int EXPLOSIVE = 17;
	public static final int SHIELDING = 18;
	public static final int SUMMONER = 19;
	public static final int TELEPORTER = 20;
	public static final int MIRRORED = 21;
	public static final int COUNT = 22;

	public static final int[] COLOR = {
		0xFFFF66, 0xAAAAAA, 0xFF3333, 0x66FF99, 0x66CCFF, 0x3399FF,
		0xFF6622, 0x66CC33, 0xCC2222, 0xFFEE33, 0x66CCFF, 0x99AA22, 0x8844CC, 0xBB8844, 0xCCCC99,
		0xCC9966, 0xCC0066, 0xFF8800, 0x99CCFF, 0x00CC99, 0xFF66FF, 0xDDDDFF
	};

	public static boolean isStatus( int id ) {
		return id >= SCORCHING && id <= WEAKENING;
	}

	public static int element( int id ) {
		switch (id) {
			case SCORCHING: return Elements.FIRE;
			case TOXIC: return Elements.POISON;
			case BLEEDING: return Elements.BLEED;
			case SHOCKING: return Elements.SHOCK;
			case FROSTBITE: return Elements.FROST;
			case CORROSIVE: return Elements.ACID;
			case SHADOWED: return Elements.SHADOW;
			default: return -1;
		}
	}

	public static String name( int id ) {
		return Messages.get( Affix.class, "name_" + id );
	}

	public static String desc( int id ) {
		return Messages.get( Affix.class, "desc_" + id );
	}
}
