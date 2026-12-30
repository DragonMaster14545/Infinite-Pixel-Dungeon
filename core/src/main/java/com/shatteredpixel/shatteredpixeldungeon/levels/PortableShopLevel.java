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

package com.shatteredpixel.shatteredpixeldungeon.levels;


import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.emblem.CommonEmblem;
import com.shatteredpixel.shatteredpixeldungeon.items.emblem.EpicEmblem;
import com.shatteredpixel.shatteredpixeldungeon.items.emblem.RareEmblem;
import com.shatteredpixel.shatteredpixeldungeon.items.emblem.UncommonEmblem;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.BiggerGambleBag;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.GambleBag;
import com.shatteredpixel.shatteredpixeldungeon.items.treasurebags.QualityBag;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.StallKeeper;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;

public class PortableShopLevel extends Level {

    // this whole level is practically hardcoded, improving it the next updates.
	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.CITY_1, true);
	}

	private static final int W = 46;
	private static final int H = 32;
	private static final int BAY_W = 11;
	private static final int PLAZA_TOP = 11;
	private static final int PLAZA_BOTTOM = 21;
	private static final int ROW_A_TOP = 3;
	private static final int ROW_A_BOTTOM = 10;
	private static final int ROW_B_TOP = 22;
	private static final int ROW_B_BOTTOM = 29;
	private static final int[] BAY_X = { 3, 17, 31 };
	private static final int[] LEVELS = { 2, 4, 6, 8, 10 };

	private final ArrayList<int[]> keeperSpots = new ArrayList<>();
	private int deskCell = -1;

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	private int bayX( int stall ) {
		return BAY_X[stall % 3];
	}

	private boolean topRow( int stall ) {
		return stall < 3;
	}

	private int cellAt( int x, int y ) {
		return x + y * W;
	}

	@Override
	protected boolean build() {
		feeling = Feeling.NONE;
		setSize( W, H );
		keeperSpots.clear();

		Painter.fill( this, 2, PLAZA_TOP, W - 4, PLAZA_BOTTOM - PLAZA_TOP + 1, Terrain.EMPTY );
		for (int s = 0; s < StallKeeper.STALLS; s++) {
			int bx = bayX( s );
			int top = topRow( s ) ? ROW_A_TOP : ROW_B_TOP;
			Painter.fill( this, bx, top, BAY_W, ROW_A_BOTTOM - ROW_A_TOP + 1, Terrain.EMPTY_SP );
		}

		int entrance = cellAt( 22, 16 );
		map[entrance] = Terrain.PEDESTAL;
		transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );
		deskCell = cellAt( 24, 16 );

		for (int s = 0; s < StallKeeper.STALLS; s++) {
			ArrayList<Item> stock = stockFor( s );
			int bx = bayX( s );
			int[] rows = topRow( s ) ? new int[]{ 4, 6, 8 } : new int[]{ 27, 25, 23 };
			int idx = 0;
			for (int r = 0; r < rows.length; r++) {
				for (int c = 0; c < 5; c++) {
					if (idx >= stock.size()) break;
					int cell = cellAt( bx + 1 + c * 2, rows[r] );
					drop( stock.get( idx++ ), cell ).type = Heap.Type.FOR_SALE;
				}
			}
			int ky = topRow( s ) ? ROW_A_BOTTOM : ROW_B_TOP;
			keeperSpots.add( new int[]{ s, cellAt( bx + 5, ky ) } );
		}

		for (int i = width() + 1; i < length() - width(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int( 9 ) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			}
		}
		
		for (int i=0; i < length() - width(); i++) {
			if (map[i] == Terrain.WALL
					&& DungeonTileSheet.floorTile(map[i + width()])
					&& Random.Int( 3 ) == 0) {
				map[i] = Terrain.WALL_DECO;
			}
		}

		
		return true;
	}

	private ArrayList<Item> stockFor( int stall ) {
		switch (stall) {
			case 0:
				return sorted( picks( Generator.Category.POTION, 8, 7, 3, 8 ) );
			case 1: {
				ArrayList<Item> list = picks( Generator.Category.SCROLL, 6, 4, 3, 8 );
				list.addAll( picks( Generator.Category.STONE, 5, 0, 3, 6 ) );
				return sorted( list );
			}
			case 2: {
				ArrayList<Item> list = new ArrayList<>();
				for (int lv : LEVELS) {
					Item w = Generator.randomWeapon();
					if (w != null) list.add( w.upgrade( BigInteger.valueOf( lv ) ) );
				}
				for (int lv : LEVELS) {
					Item a = Generator.random( Generator.Category.ARMOR );
					if (a != null) list.add( a.upgrade( BigInteger.valueOf( lv ) ) );
				}
				for (int i = 0; i < 5; i++) {
					Item m = Generator.random( Generator.Category.MISSILE );
					if (m != null) list.add( m.quantity( BigInteger.valueOf( Random.IntRange( 10, 20 ) ) ) );
				}
				return list;
			}
			case 3: {
				ArrayList<Item> list = new ArrayList<>();
				for (int i = 0; i < 4; i++) {
					Item w = Generator.random( Generator.Category.WAND );
					if (w != null) list.add( w.upgrade( BigInteger.valueOf( LEVELS[i] ) ) );
				}
				for (int i = 0; i < 4; i++) {
					Item r = Generator.random( Generator.Category.RING );
					if (r != null) list.add( r.upgrade( BigInteger.valueOf( LEVELS[i] ) ) );
				}
				for (int i = 0; i < 4; i++) {
					Item m = Generator.random( Generator.Category.MODULE );
					if (m != null) list.add( m.random() );
				}
				for (int i = 0; i < 3; i++) {
					Item t = Generator.random( Generator.Category.TUBES );
					if (t != null) list.add( t.quantity( BigInteger.valueOf( Random.IntRange( 3, 8 ) ) ) );
				}
				return list;
			}
			case 4: {
				ArrayList<Item> list = picks( Generator.Category.FOOD, 6, 0, 3, 6 );
				list.addAll( picks( Generator.Category.SEED, 9, 0, 3, 8 ) );
				return list;
			}
			default: {
				ArrayList<Item> list = new ArrayList<>();
				list.add( new GambleBag().quantity( BigInteger.valueOf( 2 ) ) );
				list.add( new BiggerGambleBag().quantity( BigInteger.valueOf( 2 ) ) );
				list.add( new QualityBag().quantity( BigInteger.valueOf( 2 ) ) );
				list.add( new Ankh().quantity( BigInteger.valueOf( 2 ) ) );
				list.add( new Torch().quantity( BigInteger.valueOf( 5 ) ) );
				list.add( new CommonEmblem().quantity( BigInteger.valueOf( 3 ) ) );
				list.add( new UncommonEmblem().quantity( BigInteger.valueOf( 3 ) ) );
				list.add( new RareEmblem().quantity( BigInteger.valueOf( 3 ) ) );
				list.add( new EpicEmblem().quantity( BigInteger.valueOf( 3 ) ) );
				Item special = Generator.random( Generator.Category.ARTIFACT );
				if (special != null) list.add( special );
				return list;
			}
		}
	}

	private ArrayList<Item> picks( Generator.Category cat, int regular, int exotic, int qMin, int qMax ) {
		ArrayList<Item> regs = new ArrayList<>();
		HashSet<Class<?>> seen = new HashSet<>();
		int guard = 0;
		while (regs.size() < regular + exotic && guard++ < 600) {
			Item it = Generator.random( cat );
			if (it == null || !seen.add( it.getClass() )) continue;
			regs.add( it );
		}
		ArrayList<Item> out = new ArrayList<>();
		for (int i = 0; i < regs.size(); i++) {
			Item it = regs.get( i );
			if (i >= regular) {
				Class<?> exo = null;
				if (cat == Generator.Category.POTION) exo = ExoticPotion.regToExo.get( it.getClass() );
				if (cat == Generator.Category.SCROLL) exo = ExoticScroll.regToExo.get( it.getClass() );
				if (exo != null) {
					Item e = (Item) Reflection.newInstance( exo );
					if (e != null) it = e;
				}
			}
			out.add( it.quantity( BigInteger.valueOf( Random.IntRange( qMin, qMax ) ) ) );
		}
		return out;
	}

	private ArrayList<Item> sorted( ArrayList<Item> list ) {
		Collections.sort( list, new Comparator<Item>() {
			@Override
			public int compare( Item a, Item b ) {
				return a.value().compareTo( b.value() );
			}
		} );
		return list;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		for (int[] spot : keeperSpots) {
			StallKeeper k = new StallKeeper().stall( spot[0] );
			k.pos = spot[1];
			mobs.add( k );
		}
		Shopkeeper desk = new Shopkeeper();
		desk.pos = deskCell;
		mobs.add( desk );
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		GLog.i( Messages.get( StallKeeper.class, "ticket_hint" ) );
		return false;
	}
	
	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.GRASS:
				return Messages.get(CityLevel.class, "grass_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(CityLevel.class, "high_grass_name");
			case Terrain.WATER:
				return Messages.get(CityLevel.class, "water_name");
			default:
				return super.tileName( tile );
		}
	}
	
	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.ENTRANCE:
				return Messages.get(CityLevel.class, "entrance_desc");
			case Terrain.EXIT:
				return Messages.get(CityLevel.class, "exit_desc");
			case Terrain.HIGH_GRASS:
				return Messages.get(CityLevel.class, "high_grass_desc");
			case Terrain.WALL_DECO:
				return Messages.get(CityLevel.class, "wall_deco_desc");
			case Terrain.BOOKSHELF:
				return Messages.get(CityLevel.class, "bookshelf_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CityLevel.addCityVisuals(this, visuals);
		return visuals;
	}
}
