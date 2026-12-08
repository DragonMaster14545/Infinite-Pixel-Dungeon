/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;


import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Bundle;
import com.watabou.utils.Rect;
import com.watabou.utils.Reflection;

public abstract class Blob extends Actor {

	{
		actPriority = BLOB_PRIO;
	}
	
	public BigInteger volume = BigInteger.ZERO;
	
	public BigInteger[] cur;
	protected BigInteger[] off;
	
	public BlobEmitter emitter;

	public Rect area = new Rect();
	
	public boolean alwaysVisible = false;

	private static final String CUR		= "cur";
	private static final String START	= "start";
	private static final String LENGTH	= "length";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		
		if ((volume.compareTo(BigInteger.ZERO) > 0)) {
		
			int start;
			for (start=0; start < Dungeon.level.length(); start++) {
				if ((cur[start].compareTo(BigInteger.ZERO) > 0)) {
					break;
				}
			}
			int end;
			for (end=Dungeon.level.length()-1; end > start; end--) {
				if ((cur[end].compareTo(BigInteger.ZERO) > 0)) {
					break;
				}
			}
			
			bundle.put( START, start );
			bundle.put( LENGTH, cur.length );
			Big.putArray(bundle, CUR, trim( start, end + 1 ));
			
		}
	}
	
	private BigInteger[] trim( int start, int end ) {
		int len = end - start;
		BigInteger[] copy = Big.newArray(len);
		System.arraycopy( cur, start, copy, 0, len );
		return copy;
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		
		super.restoreFromBundle( bundle );

		if (bundle.contains( CUR )) {

			cur = Big.newArray(bundle.getInt(LENGTH));
			off = Big.newArray(cur.length);

			BigInteger[] data = Big.getBigArray(bundle, CUR);
			int start = bundle.getInt(START);
			volume = BigInteger.ZERO;
			for (int i = 0; i < data.length && i + start < cur.length; i++) {
				cur[i + start] = data[i];
				volume = volume.add(data[i]);
			}

		}
	}
	
	@Override
	public boolean act() {
		
		spend( TICK );
		
		if ((volume.compareTo(BigInteger.ZERO) > 0)) {

			if (area.isEmpty())
				setupArea();

			volume = BigInteger.ZERO;

			evolve();
			BigInteger[] tmp = off;
			off = cur;
			cur = tmp;
			
		} else {
			if (!area.isEmpty()) {
				area.setEmpty();
				//clear any values remaining in off
				System.arraycopy(cur, 0, off, 0, cur.length);
			}
		}
		
		return true;
	}

	public void setupArea(){
		for (int cell=0; cell < cur.length; cell++) {
			if ((cur[cell].compareTo(BigInteger.ZERO) != 0)){
				area.union(cell%Dungeon.level.width(), cell/Dungeon.level.width());
			}
		}
	}
	
	public void use( BlobEmitter emitter ) {
		this.emitter = emitter;
	}
	
	protected void evolve() {
		
		boolean[] blocking = Dungeon.level.solid;
		int cell;
		long fastVolume = 0;
		boolean fast = true;
		for (int i=area.top-1; i <= area.bottom; i++) {
			for (int j = area.left-1; j <= area.right; j++) {
				cell = j + i*Dungeon.level.width();
				if (Dungeon.level.insideMap(cell)) {
					if (!blocking[cell]) {

						int count = 1;
						BigInteger sum = cur[cell];
						if (fast && sum.bitLength() < 50) {
							int w = Dungeon.level.width();
							long lsum = sum.longValue();
							boolean ok = true;
							if (j > area.left && !blocking[cell-1]) { BigInteger o = cur[cell-1]; if (o.bitLength() >= 50) ok = false; else { lsum += o.longValue(); count++; } }
							if (ok && j < area.right && !blocking[cell+1]) { BigInteger o = cur[cell+1]; if (o.bitLength() >= 50) ok = false; else { lsum += o.longValue(); count++; } }
							if (ok && i > area.top && !blocking[cell-w]) { BigInteger o = cur[cell-w]; if (o.bitLength() >= 50) ok = false; else { lsum += o.longValue(); count++; } }
							if (ok && i < area.bottom && !blocking[cell+w]) { BigInteger o = cur[cell+w]; if (o.bitLength() >= 50) ok = false; else { lsum += o.longValue(); count++; } }
							if (ok) {
								long lv = lsum >= count ? lsum / count - 1 : 0;
								off[cell] = lv == 0 ? BigInteger.ZERO : BigInteger.valueOf(lv);
								if (lv > 0) {
									if (i < area.top) area.top = i;
									else if (i >= area.bottom) area.bottom = i+1;
									if (j < area.left) area.left = j;
									else if (j >= area.right) area.right = j+1;
									fastVolume += lv;
								}
								continue;
							}
							count = 1;
							sum = cur[cell];
						}

						if (j > area.left && !blocking[cell-1]) {
							sum = sum.add(cur[cell-1]);
							count++;
						}
						if (j < area.right && !blocking[cell+1]) {
							sum = sum.add(cur[cell+1]);
							count++;
						}
						if (i > area.top && !blocking[cell-Dungeon.level.width()]) {
							sum = sum.add(cur[cell-Dungeon.level.width()]);
							count++;
						}
						if (i < area.bottom && !blocking[cell+Dungeon.level.width()]) {
							sum = sum.add(cur[cell+Dungeon.level.width()]);
							count++;
						}

						BigInteger value = (sum.compareTo(BigInteger.valueOf(count)) >= 0) ? (sum.divide(BigInteger.valueOf(count))).subtract(BigInteger.ONE) : BigInteger.ZERO;
						off[cell] = value;

						if ((value.compareTo(BigInteger.ZERO) > 0)){
							if (i < area.top)
								area.top = i;
							else if (i >= area.bottom)
								area.bottom = i+1;
							if (j < area.left)
								area.left = j;
							else if (j >= area.right)
								area.right = j+1;
						}

						volume = volume.add(value);
					} else {
						off[cell] = BigInteger.ZERO;
					}
				}
			}
		}
		if (fastVolume != 0) volume = volume.add(BigInteger.valueOf(fastVolume));
	}

	public void seed( Level level, int cell, BigInteger amount ) {
		if (cur == null) cur = Big.newArray(level.length());
		if (off == null) off = Big.newArray(cur.length);

		cur[cell] = cur[cell].add(amount);
		volume = volume.add(amount);

		area.union(cell%level.width(), cell/level.width());
	}

    public void clear(int cell ) {
		if ((volume.compareTo(BigInteger.ZERO) == 0)) return;
		volume = volume.subtract(cur[cell]);
		cur[cell] = BigInteger.ZERO;
	}

	public void fullyClear(){
		volume = BigInteger.ZERO;
		area.setEmpty();
		cur = Big.newArray(Dungeon.level.length());
		off = Big.newArray(Dungeon.level.length());
	}

	public void onBuildFlagMaps( Level l ){
		//do nothing by default, only some blobs affect flags
	}

	//some blobs have an associated landmark entry, which is added when the hero sees them
	//blobs may also remove this landmark in some cases, such as when they expire or are consumed
	public Notes.Landmark landmark(){
		return null;
	}
	
	public String tileDesc() {
		return null;
	}

	public String tileDesc(int cell) {
		return tileDesc();
	}
	
	public static<T extends Blob> T seed( int cell, BigInteger amount, Class<T> type ) {
		return seed(cell, amount, type, Dungeon.level);
	}
	
	@SuppressWarnings("unchecked")
	public static<T extends Blob> T seed( int cell, BigInteger amount, Class<T> type, Level level ) {
		
		T gas = (T)level.blobs.get( type );
		
		if (gas == null) {
			gas = Reflection.newInstance(type);
			//this ensures that gasses do not get an 'extra turn' if they are added by a mob or buff
			if (Actor.curActorPriority() < gas.actPriority) {
				gas.spend(1f);
			}
		}
		
		if (gas != null){
			level.blobs.put( type, gas );
			gas.seed( level, cell, amount );
		}
		
		return gas;
	}

	public static BigInteger volumeAt( int cell, Class<? extends Blob> type){
		Blob gas = Dungeon.level.blobs.get( type );
		if (gas == null || (gas.volume.compareTo(BigInteger.ZERO) == 0)) {
			return BigInteger.ZERO;
		} else {
			return gas.cur[cell];
		}
	}
}
