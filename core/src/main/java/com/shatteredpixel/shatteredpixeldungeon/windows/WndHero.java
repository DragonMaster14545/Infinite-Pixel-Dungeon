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

package com.shatteredpixel.shatteredpixeldungeon.windows;


import java.math.BigInteger;

import com.shatteredpixel.shatteredpixeldungeon.Achievements;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Modifiers;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.modules.HealthModule;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.ItemQuantifier;
import com.shatteredpixel.shatteredpixeldungeon.scenes.BattlePassScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Locale;

public class WndHero extends WndTabbed {
	
	private static final int WIDTH_P	= 120;
	private static final int HEIGHT_P	= 170;
	private static final int WIDTH_L	= 160;
	private static final int HEIGHT_L	= 130;

	private final int WIDTH;
	private final int HEIGHT;
	
	private StatsTab stats;
	private BuffsTab buffs;

	public static int lastIdx = 0;

	public WndHero() {
		
		super();

		WIDTH = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		HEIGHT = PixelScene.landscape() ? HEIGHT_L : HEIGHT_P;
		
		resize( WIDTH, HEIGHT );

		stats = new StatsTab();
		add( stats );
		stats.initialize();

		buffs = new BuffsTab();
		add( buffs );
		buffs.setRect(0, 0, WIDTH, HEIGHT);
		buffs.setupList();
		
		add( new IconTab( Icons.get(Icons.RANKINGS) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) {
					lastIdx = 0;
					if (!stats.visible) {
						stats.initialize();
					}
				}
				stats.visible = stats.active = selected;
			}
		} );
		add( new IconTab( Icons.get(Icons.BUFFS) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) lastIdx = 1;
				buffs.visible = buffs.active = selected;
			}
		} );

		layoutTabs();

		select( lastIdx );
	}

	@Override
	public boolean onSignal(KeyEvent event) {
		if (event.pressed && KeyBindings.getActionForKey( event ) == SPDAction.HERO_INFO) {
			onBackPressed();
			return true;
		} else {
			return super.onSignal(event);
		}
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		buffs.layout();
	}

	private class StatsTab extends Group {
		
		private static final int GAP = 6;
		
		private float pos;
		private Component content;
		private ScrollPane pane;
		
		public StatsTab() {
		}

		public void initialize(){

			for (Gizmo g : members){
				if (g != null) g.destroy();
			}
			clear();

			final Hero hero = Dungeon.hero;

			int bx = WIDTH - 48;

			IconTitle title = new IconTitle();
			title.icon( HeroSprite.avatar(hero) );
			String levelFix = hero.level.bitLength() < 31 ? null : Big.fmt( hero.level );
			String titleText;
			if (hero.name().equals(hero.className()))
				titleText = Messages.get(this, "title", hero.lvl, hero.className() ).toUpperCase( Locale.ENGLISH );
            else if (!Hero.customHeroName.isEmpty())
                titleText = Messages.get(this, "title_2", hero.lvl, hero.name() ).toUpperCase( Locale.ENGLISH );
			else
				titleText = (hero.name() + "\n" + Messages.get(this, "title", hero.lvl, hero.className())).toUpperCase(Locale.ENGLISH);
			if (levelFix != null) titleText = titleText.replace( Integer.toString( Integer.MAX_VALUE ), levelFix.toUpperCase( Locale.ENGLISH ) );
			String achievementTitle = Achievements.equippedTitle();
			if (achievementTitle != null) titleText = titleText + "\n" + achievementTitle.toUpperCase( Locale.ENGLISH );
			title.label( titleText );
			title.color(Window.TITLE_COLOR);
			title.setRect( 0, 0, bx - 2, 0 );
			add(title);

			IconButton perkInfo = new IconButton(Icons.get(Icons.TALENT)){
				@Override
                public void onClick() {
					super.onClick();
					hide();
					GameScene.show(new WndPerks(hero.perks, false));
				}
			};
			perkInfo.setRect(bx, 0, 16, 16);
			add(perkInfo);

			IconButton infoButton = new IconButton(Icons.get(Icons.INFO)){
				@Override
                public void onClick() {
					super.onClick();
					if (ShatteredPixelDungeon.scene() instanceof GameScene){
						GameScene.show(new WndHeroInfo(hero.heroClass));
					} else {
						ShatteredPixelDungeon.scene().addToFront(new WndHeroInfo(hero.heroClass));
					}
				}

				@Override
				protected String hoverText() {
					return Messages.titleCase(Messages.get(WndKeyBindings.class, "hero_info"));
				}

			};
			infoButton.setRect(bx + 16, 0, 16, 16);
			add(infoButton);

			IconButton battlePass = new IconButton(Icons.get(Icons.BADGES)){
				@Override
                public void onClick() {
					super.onClick();
					ShatteredPixelDungeon.switchNoFade( BattlePassScene.class );
				}

				@Override
				protected String hoverText() {
					return Messages.get(StatsTab.class, "battlepass");
				}
			};
			battlePass.setRect(bx + 32, 0, 16, 16);
			add(battlePass);

			IconButton raritiesInfo = new IconButton(Icons.get(Icons.NEWS)){
				@Override
                public void onClick() {
					super.onClick();
					hide();
					GameScene.show(new WndRarities());
				}
			};
			raritiesInfo.setRect(bx, 16, 16, 16);
			add(raritiesInfo);

			IconButton upgradesInfo = new IconButton(Icons.get(Icons.PLUS)){
				@Override
                public void onClick() {
					super.onClick();
					hide();
					GameScene.show(new WndUpgrades(hero.upgrades));
				}
			};
			upgradesInfo.setRect(bx + 16, 16, 16, 16);
			add(upgradesInfo);

			IconButton tasksInfo = new IconButton(new ItemSprite(ItemSpriteSheet.INFO_PAGE)){
				@Override
                public void onClick() {
					super.onClick();
					hide();
					GameScene.show(new WndTasks());
				}

				@Override
				protected String hoverText() {
					return Messages.get(StatsTab.class, "tasks");
				}
			};
			tasksInfo.setRect(bx + 32, 16, 16, 16);
			add(tasksInfo);

			float headerBottom = Math.max(title.bottom(), 32);

			content = new Component();
			pane = new ScrollPane(content);
			add(pane);

			pos = 0;

			int strBonus = hero.STR() - hero.STR;
			if (strBonus > 0)           statSlot( Messages.get(this, "str"), hero.STR + " + " + strBonus );
			else if (strBonus < 0)      statSlot( Messages.get(this, "str"), hero.STR + " - " + -strBonus );
			else                        statSlot( Messages.get(this, "str"), String.valueOf(hero.STR()) );
			if ((hero.shielding().compareTo(BigInteger.ZERO) > 0))   statSlot( Messages.get(this, "health"), Big.fmt(hero.HP) + "+" + Big.fmt(hero.shielding()) + "/" + Big.fmt(hero.HT) );
			else                        statSlot( Messages.get(this, "health"), Big.fmt(hero.HP) + "/" + Big.fmt(hero.HT) );
			statSlot( Messages.get(this, "exp"), Big.fmt(hero.exp) + "/" + Big.fmt(hero.maxExp()) );

			pos += GAP;

			statSlot( Messages.get(this, "gold"), Big.fmt(Statistics.goldCollected) );
			statSlot( Messages.get(this, "depth"), String.valueOf(Statistics.deepestFloor) );
			if (Dungeon.monthly) {
				statSlot(Messages.get(this, Dungeon.monthlyReplay ? "monthly_replay_for" : "monthly_for"), "_" + Dungeon.customSeedText + "_");
			} else if (Dungeon.weekly) {
				statSlot(Messages.get(this, Dungeon.weeklyReplay ? "weekly_replay_for" : "weekly_for"), "_" + Dungeon.customSeedText + "_");
			} else if (Dungeon.daily){
				if (!Dungeon.dailyReplay) {
					statSlot(Messages.get(this, "daily_for"), "_" + Dungeon.customSeedText + "_");
				} else {
					statSlot(Messages.get(this, "replay_for"), "_" + Dungeon.customSeedText + "_");
				}
			} else if (!Dungeon.customSeedText.isEmpty()){
				statSlot( Messages.get(this, "custom_seed"), "_" + Dungeon.customSeedText + "_" );
			} else {
				statSlot( Messages.get(this, "dungeon_seed"), DungeonSeed.convertToCode(Dungeon.seed) );
			}

			pos += GAP;

			RenderedTextBlock run = PixelScene.renderTextBlock( Messages.get(this, "run_title"), 8 );
			run.hardlight( Window.TITLE_COLOR );
			run.setPos(0, pos);
			content.add( run );
			pos += GAP + run.height();

			statSlot( Messages.get(this, "turns"), String.valueOf((long)(Statistics.duration + Actor.now())) );
			statSlot( Messages.get(this, "modifiers"), Modifiers.multiplierText() );
			statSlot( Messages.get(this, "luck"), String.valueOf(Dungeon.luck) );
			statSlot( Messages.get(this, "enemies_killed"), String.valueOf(Statistics.enemiesSlain) );
			statSlot( Messages.get(this, "sneak_attacks"), String.valueOf(Statistics.sneakAttacks) );
			statSlot( Messages.get(this, "thrown_attacks"), String.valueOf(Statistics.thrownAttacks) );
			statSlot( Messages.get(this, "upgrades_used"), Big.fmt(Statistics.upgradesUsed) );
			statSlot( Messages.get(this, "food_eaten"), String.valueOf(Statistics.foodEaten) );
			statSlot( Messages.get(this, "items_crafted"), String.valueOf(Statistics.itemsCrafted) );
			statSlot( Messages.get(this, "fire_damage"), num(Dungeon.fireDamage) );
			statSlot( Messages.get(this, "ankhs_used"), String.valueOf(Statistics.ankhsUsed) );
			statSlot( Messages.get(this, "health_multi"), num(HealthModule.multi * 25) );
			statSlot( Messages.get(this, "itemquantifier_multi"), num(ItemQuantifier.increaseCost()) );

			pos += GAP;

			content.setSize(WIDTH, pos);
			float top = headerBottom + GAP;
			pane.setRect(0, top, WIDTH, HEIGHT - top);
			pane.setSize(pane.width(), pane.height());
			pane.scrollTo(0, 0);
		}

		private String num(double v) {
			if (v == Math.rint(v) && Math.abs(v) < 1e15) return String.valueOf((long) v);
			return String.format(Locale.ENGLISH, "%.2f", v);
		}

		private void statSlot( String label, String value ) {
			
			RenderedTextBlock txt = PixelScene.renderTextBlock( label, 8 );
			txt.maxWidth( (int)(WIDTH * 0.55f - 2) );
			txt.setPos(0, pos);
			content.add( txt );
			float labelH = txt.height();
			
			txt = PixelScene.renderTextBlock( value, 8 );
			txt.maxWidth( (int)(WIDTH * 0.45f - 4) );
			txt.setPos(WIDTH * 0.55f, pos);
			PixelScene.align(txt);
			content.add( txt );
			
			pos += GAP + Math.max(labelH, txt.height());
		}
		
		public float height() {
			return pos;
		}
	}

	private class BuffsTab extends Component {
		
		private static final int GAP = 2;
		
		private float pos;
		private ScrollPane buffList;
		private ArrayList<BuffSlot> slots = new ArrayList<>();

		@Override
		protected void createChildren() {

			super.createChildren();

			buffList = new ScrollPane( new Component() ){
				@Override
				public void onClick( float x, float y ) {
					int size = slots.size();
					for (int i=0; i < size; i++) {
						if (slots.get( i ).onClick( x, y )) {
							break;
						}
					}
				}
			};
			add(buffList);
		}
		
		@Override
		protected void layout() {
			super.layout();
			buffList.setRect(0, 0, width, height);
		}
		
		private void setupList() {
			Component content = buffList.content();
			for (Buff buff : Dungeon.hero.buffs()) {
				if (buff.icon() != BuffIndicator.NONE) {
					BuffSlot slot = new BuffSlot(buff);
					slot.setRect(0, pos, WIDTH, slot.icon.height());
					content.add(slot);
					slots.add(slot);
					pos += GAP + slot.height();
				}
			}
			content.setSize(buffList.width(), pos);
			buffList.setSize(buffList.width(), buffList.height());
		}

		private class BuffSlot extends Component {

			private Buff buff;

			Image icon;
			RenderedTextBlock txt;

			public BuffSlot( Buff buff ){
				super();
				this.buff = buff;

				icon = new BuffIcon(buff, true);
				icon.y = this.y;
				add( icon );

				txt = PixelScene.renderTextBlock( Messages.titleCase(buff.name()), 8 );
				txt.setPos(
						icon.width + GAP,
						this.y + (icon.height - txt.height()) / 2
				);
				PixelScene.align(txt);
				add( txt );

			}

			@Override
			protected void layout() {
				super.layout();
				icon.y = this.y;
				txt.maxWidth((int)(width - icon.width()));
				txt.setPos(
						icon.width + GAP,
						this.y + (icon.height - txt.height()) / 2
				);
				PixelScene.align(txt);
			}
			
			protected boolean onClick ( float x, float y ) {
				if (inside( x, y )) {
					GameScene.show(new WndInfoBuff(buff));
					return true;
				} else {
					return false;
				}
			}
		}
	}
}
