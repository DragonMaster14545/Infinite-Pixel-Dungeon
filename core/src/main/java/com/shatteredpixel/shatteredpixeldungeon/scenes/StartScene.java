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

package com.shatteredpixel.shatteredpixeldungeon.scenes;


import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGameInProgress;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.stream.IntStream;

public class StartScene extends PixelScene {
	
	private static final int SLOT_WIDTH = 138;
	private static final int SLOT_HEIGHT = 28;
	
	@Override
	public void create() {
		super.create();
		
		Badges.loadGlobal();
		Journal.loadGlobal();
		
		uiCamera.visible = false;
		
		int w = Camera.main.width;
		int h = Camera.main.height;
		
		Archs archs = new Archs();
		archs.setSize( w, h );
		add( archs );

        ScrollPane scrollpane = new ScrollPane( new Component() );
        add(scrollpane);

        Component game_slots = scrollpane.content();
        game_slots.clear();
		
		ExitButton btnExit = new ExitButton();
		btnExit.setPos( w - btnExit.width(), 0 );
		add( btnExit );
        game_slots.add( btnExit );
		
		IconTitle title = new IconTitle( Icons.ENTER.get(), Messages.get(this, "title"));
		title.setSize(200, 0);
		title.setPos(
				(w - title.reqWidth()) / 2f,
				(20 - title.height()) / 2f
		);
		align(title);
		add(title);
        game_slots.add( title );
		
		ArrayList<GamesInProgress.Info> games = GamesInProgress.checkAll();
		
		int slotCount = Math.min(GamesInProgress.MAX_SLOTS, games.size()+1);
		int slotGap = 4;
		int slotsHeight = slotCount*SLOT_HEIGHT + (slotCount-1)* slotGap;
        slotsHeight += 14;

        float yPos = (h - slotsHeight + title.bottom() + 2)/2f - 4;
        yPos = Math.max(yPos, title.bottom()+2);
        float slotLeft = (w - SLOT_WIDTH) / 2f;

        if (games.size() < GamesInProgress.MAX_SLOTS){
            SaveSlotButton newGame = new SaveSlotButton();
            newGame.set(GamesInProgress.firstEmpty());
            newGame.setRect(slotLeft, yPos, SLOT_WIDTH, SLOT_HEIGHT);
            yPos += SLOT_HEIGHT + slotGap;
            align(newGame);
            add(newGame);
            game_slots.add(newGame);
        }

		for (GamesInProgress.Info game : games) {
			SaveSlotButton existingGame = new SaveSlotButton();
			existingGame.set(game.slot);
			existingGame.setRect(slotLeft, yPos, SLOT_WIDTH, SLOT_HEIGHT);
			yPos += SLOT_HEIGHT + slotGap;
			align(existingGame);
			add(existingGame);
			game_slots.add(existingGame);
		}
		
		GamesInProgress.curSlot = 0;

        String sortText = "";
        switch (SPDSettings.gamesInProgressSort()){
            case "level":
                sortText = Messages.get(this, "sort_level");
                break;
            case "last_played":
                sortText = Messages.get(this, "sort_recent");
                break;
        }

        StyledButton btnSort = new StyledButton(Chrome.Type.TOAST_TR, sortText, 6){
            @Override
            public void onClick() {
                super.onClick();

                if (SPDSettings.gamesInProgressSort().equals("level")){
                    SPDSettings.gamesInProgressSort("last_played");
                } else {
                    SPDSettings.gamesInProgressSort("level");
                }

                ShatteredPixelDungeon.seamlessResetScene();
            }
        };
        btnSort.textColor(0xCCCCCC);

        //if (yPos + 10 > Camera.main.height) {
        //    btnSort.setRect(slotLeft - btnSort.reqWidth() - 6, Camera.main.height - 14, btnSort.reqWidth() + 4, 12);
        //} else {
        btnSort.setRect(slotLeft, yPos, btnSort.reqWidth() + 4, 12);
        //}
        if (games.size() >= 2)  {
            add(btnSort);
            game_slots.add(btnSort);
        }
        if (games.size() > 6 + SPDSettings.interfaceSize()) {
            game_slots.setSize(w, btnSort.height() + yPos);
        }

        scrollpane.setRect(0, 0, w, h);
        scrollpane.scrollTo(0, 0);
		fadeIn();
		
	}
	
	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchNoFade( TitleScene.class );
	}
	
	private static class SaveSlotButton extends Button {
		
		private NinePatch bg;
		
		private Image hero;
		private RenderedTextBlock name;
        private RenderedTextBlock heroName;
        private RenderedTextBlock lastPlayed;

		private Image steps;
		private BitmapText depth;
		private Image classIcon;
		private BitmapText level;
		private Image cycleIcon;
		private BitmapText cycle;

		private int slot;
		private boolean newGame;
		
		@Override
		protected void createChildren() {
			super.createChildren();
			
			bg = Chrome.get(Chrome.Type.TOAST_TR_HEAVY);
			add( bg );
			
			name = PixelScene.renderTextBlock(9);
			add(name);

            lastPlayed = PixelScene.renderTextBlock(6);
            add(lastPlayed);
		}
		
		public void set( int slot ){
			this.slot = slot;
			GamesInProgress.Info info = GamesInProgress.check(slot);
			newGame = info == null;
			if (newGame){
				name.text( Messages.get(StartScene.class, "new"));
				
				if (hero != null){
					remove(hero);
					hero = null;
					remove(steps);
					steps = null;
					remove(depth);
					depth = null;
					remove(classIcon);
					classIcon = null;
					remove(level);
					level = null;
				}
			} else {
				
				if (info.subClass != HeroSubClass.NONE){
					name.text(Messages.titleCase(info.subClass.title()));
				} else {
					name.text(Messages.titleCase(info.heroClass.title()));
				}
				
				if (hero == null){
					hero = HeroSprite.avatar(info.heroClass,info.armorTier);
					add(hero);

                    if (info.customHeroName != null) {
                        heroName = PixelScene.renderTextBlock(6);
                        heroName.text(Messages.titleCase(info.customHeroName));
                        add( heroName );
                    }
					
					steps = new Image(Icons.get(Icons.STAIRS));
					add(steps);
					depth = new BitmapText(PixelScene.pixelFont);
					add(depth);
					if (info.cycle != 0){
						cycleIcon = new Image(new ItemSprite(ItemSpriteSheet.DARK_CHEST));
						add(cycleIcon);
						cycle = new BitmapText(PixelScene.pixelFont);
						add(cycle);
					}

					classIcon = new Image(Icons.get(info.heroClass));
					add(classIcon);
					level = new BitmapText(PixelScene.pixelFont);
					add(level);
				} else {
					hero.copy(HeroSprite.avatar(info.heroClass,info.armorTier));
					
					classIcon.copy(Icons.get(info.heroClass));
				}

                BigInteger diff = BigInteger.valueOf(Game.realTime - info.lastPlayed);
                if ((diff.compareTo(BigInteger.valueOf(99L * 30 * 24 * 60 * 60_000)) > 0)){
                    lastPlayed.text(Messages.get(StartScene.class, "long_time_ago"));
                } else if ((diff.compareTo(BigInteger.valueOf(60_000)) < 0)){
                    lastPlayed.text(Messages.get(StartScene.class, "one_minute_ago"));
                } else if ((diff.compareTo(BigInteger.valueOf(2 * 60 * 60_000)) < 0)){
                    lastPlayed.text(Messages.get(StartScene.class, "minutes_ago", diff.divide(BigInteger.valueOf(60_000))));
                } else if ((diff.compareTo(BigInteger.valueOf(2 * 24 * 60 * 60_000)) < 0)){
                    lastPlayed.text(Messages.get(StartScene.class, "hours_ago", diff.divide(BigInteger.valueOf((60 * 60_000)))));
                } else if ((diff.compareTo(BigInteger.valueOf(2L * 30 * 24 * 60 * 60_000)) < 0)){
                    lastPlayed.text(Messages.get(StartScene.class, "days_ago", diff.divide(BigInteger.valueOf((24 * 60 * 60_000)))));
                } else {
                    lastPlayed.text(Messages.get(StartScene.class, "months_ago", diff.divide(BigInteger.valueOf((30L * 24 * 60 * 60_000)))));
                }
				
				depth.text(Integer.toString(info.depth));
				depth.measure();
				
				level.text(Big.fmt(info.level));
				level.measure();

				if (info.cycle != 0){
					cycle.text(Integer.toString(info.cycle));
					cycle.measure();
				}

				if (IntStream.range(0, info.challenges.length).anyMatch(i -> info.challenges[i])){
					name.hardlight(Window.TITLE_COLOR);
                    lastPlayed.hardlight(Window.TITLE_COLOR);
					depth.hardlight(Window.TITLE_COLOR);
					level.hardlight(Window.TITLE_COLOR);
                    if (info.customHeroName != null) {
                        heroName.hardlight(Window.TITLE_COLOR);
                    }
					if (info.cycle != 0){
						cycle.hardlight(Window.TITLE_COLOR);
					}
				} else {
					name.resetColor();
                    lastPlayed.resetColor();
					depth.resetColor();
					level.resetColor();
                    if (info.customHeroName != null) {
                        heroName.resetColor();
                    }
					if (info.cycle != 0){
						cycle.resetColor();
					}
				}

				if (info.monthly) {
					if (info.monthlyReplay){
						steps.hardlight(1f, 0.5f, 2f);
					} else {
						steps.hardlight(1.5f, 0.4f, 0.4f);
					}
				} else if (info.weekly) {
                    if (info.weeklyReplay){
                        steps.hardlight(1f, 0.5f, 2f);
                    } else {
                        steps.hardlight(1.5f, 1.5f, 0f);
                    }
                } else if (info.practice){
					steps.hardlight(0.5f, 2f, 1f);
                } else if (info.daily){
					if (info.dailyReplay){
						steps.hardlight(1f, 0.5f, 2f);
					} else {
						steps.hardlight(0.5f, 1f, 2f);
					}
				} else if (!info.customSeed.isEmpty()){
					steps.hardlight(1f, 1.5f, 0.67f);
				}
				
			}
			
			layout();
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			bg.x = x;
			bg.y = y;
			bg.size( width, height );
			
			if (hero != null){
				hero.x = x+8;
				hero.y = y + (height - hero.height())/2f;
				align(hero);
				
				name.setPos(
						hero.x + hero.width() + 6,
						y + (height - name.height() - lastPlayed.height() - heroName.height() - 4)/2f
				);
				align(name);

                lastPlayed.setPos(
                        hero.x + hero.width() + 6,
                        name.bottom()+2
                );

                if (heroName.active) {
                    heroName.setPos(
                            hero.x + hero.width() + 6,
                            lastPlayed.bottom()+2
                    );
                }
				
				classIcon.x = x + width - 24 + (16 - classIcon.width())/2f;
				classIcon.y = y + (height - classIcon.height())/2f;
				align(classIcon);
				
				level.x = classIcon.x + (classIcon.width() - level.width()) / 2f;
				level.y = classIcon.y + (classIcon.height() - level.height()) / 2f + 1;
				align(level);
				
				steps.x = x + width - 40 + (16 - steps.width())/2f;
				steps.y = y + (height - steps.height())/2f;
				align(steps);
				
				depth.x = steps.x + (steps.width() - depth.width()) / 2f;
				depth.y = steps.y + (steps.height() - depth.height()) / 2f + 1;
				align(depth);

				if (cycle != null){
					cycleIcon.x = x + width - 56 + (16 - cycleIcon.width())/2f;
					cycleIcon.y = y + (height - cycleIcon.height())/2f;
					align(cycleIcon);

					cycle.x = cycleIcon.x + (cycleIcon.width() - cycle.width()) / 2f;
					cycle.y = cycleIcon.y + (cycleIcon.height() - cycle.height()) / 2f + 1;
					align(cycle);
				}

			} else {
				name.setPos(
						x + (width - name.width())/2f,
						y + (height - name.height())/2f
				);
				align(name);
			}
			
			
		}
		
		@Override
        public void onClick() {
			if (newGame) {
				GamesInProgress.selectedClass = null;
				GamesInProgress.curSlot = slot;
				ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
			} else {
				ShatteredPixelDungeon.scene().add( new WndGameInProgress(slot));
			}
		}
	}
}
