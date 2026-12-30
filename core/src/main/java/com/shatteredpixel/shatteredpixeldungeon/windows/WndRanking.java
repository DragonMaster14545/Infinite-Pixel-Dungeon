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
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RankingsScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.stream.IntStream;

public class WndRanking extends WndTabbed {
	
	private static final int WIDTH			= 115;
	private static int HEIGHT			= 144;
	
	private static WndRanking INSTANCE;
	
	private String gameID;
	private Rankings.Record record;
	
	public WndRanking( final Rankings.Record rec ) {
		
		super();
		int whereNow = Rankings.INSTANCE.locate( rec );
		if (whereNow != 0) {
			HEIGHT = 144 + 16 * (1 + ((!rec.daily && !rec.weekly) ? 1 : 0) + (whereNow == 2 ? 1 : 0));
		}
		resize( WIDTH, HEIGHT );

		if (INSTANCE != null){
			INSTANCE.hide();
		}
		INSTANCE = this;

		this.gameID = rec.gameID;
		this.record = rec;

		try {
			Badges.loadGlobal();
			Rankings.INSTANCE.loadGameData( rec );
			createControls();
		} catch ( Exception e ) {
			Game.reportException( new RuntimeException("Rankings Display Failed!",e));
			Dungeon.hero = null;
			createControls();
		}
	}
	
	@Override
	public void destroy() {
		super.destroy();
		if (INSTANCE == this){
			INSTANCE = null;
		}
	}
	
	private void createControls() {

		if (Dungeon.hero != null) {
			Icons[] icons =
					{Icons.RANKINGS, Icons.BACKPACK_LRG, Icons.BADGES, Icons.CHALLENGE_COLOR};
			Group[] pages =
					{new StatsTab(), new ItemsTab(), new BadgesTab(), null};

			if (IntStream.range(0, Dungeon.challenges.length).anyMatch(i -> Dungeon.challenges[i])) pages[3] = new ChallengesTab();

			for (int i = 0; i < pages.length; i++) {

				if (pages[i] == null) {
					break;
				}

				add(pages[i]);

				Tab tab = new RankingTab(icons[i], pages[i]);
				add(tab);
			}

			layoutTabs();

			select(0);
		} else {
			StatsTab tab = new StatsTab();
			add(tab);

		}
	}

	private class RankingTab extends IconTab {
		
		private Group page;
		
		public RankingTab( Icons icon, Group page ) {
			super( Icons.get(icon) );
			this.page = page;
		}
		
		@Override
		protected void select( boolean value ) {
			super.select( value );
			if (page != null) {
				page.visible = page.active = selected;
			}
		}
	}
	
	private class StatsTab extends Group {

		private int GAP	= 4;
		
		public StatsTab() {
			super();
			
			String heroClass = record.heroClass.name();
			if (Dungeon.hero != null){
				heroClass = Dungeon.hero.className();
			}
			
			IconTitle title = new IconTitle();
			title.icon( HeroSprite.avatar( record.heroClass, record.armorTier ) );
			String rankingTitle = com.shatteredpixel.shatteredpixeldungeon.Achievements.recordTitle( record.gameID );
			title.label( Messages.get(this, "title", record.herolevel, heroClass ).toUpperCase( Locale.ENGLISH ) + ( rankingTitle == null ? "" : "\n" + rankingTitle.toUpperCase( Locale.ENGLISH ) ) );
			title.color(Window.TITLE_COLOR);
			title.setRect( 0, 0, WIDTH, 0 );
			add( title );

			if (Dungeon.hero != null && Dungeon.seed != -1){
				GAP--;
			}
			
			float pos = title.bottom() + 1;

			RenderedTextBlock date = PixelScene.renderTextBlock(record.date, 7);
			date.hardlight(0xCCCCCC);
			date.setPos(0, pos);
			add(date);

			RenderedTextBlock version = PixelScene.renderTextBlock(record.version, 7);
			version.hardlight(0xCCCCCC);
			version.setPos(WIDTH-version.width(), pos);
			add(version);

            RenderedTextBlock id = PixelScene.renderTextBlock(record.gameID, 4);
            id.hardlight(0xCCCCCC);
            id.setPos(0, 8 + pos); // ahh yes this is hardcoded
            add(id);

			pos = id.bottom()+5;

			NumberFormat num = NumberFormat.getInstance(Locale.US);

			if (Dungeon.hero == null){
				pos = statSlot( this, Messages.get(this, "score"), num.format( record.score ), pos );
				pos += GAP;

				Image errorIcon = Icons.WARNING.get();
				errorIcon.y = pos;
				add(errorIcon);

				RenderedTextBlock errorText = PixelScene.renderTextBlock(Messages.get(WndRanking.class, "error"), 6);
				errorText.maxWidth((int)(WIDTH-errorIcon.width()-GAP));
				errorText.setPos(errorIcon.width()+GAP, pos + (errorIcon.height()-errorText.height())/2);
				add(errorText);

			} else {

				pos = statSlot(this, Messages.get(this, "score"), num.format(Statistics.totalScore), pos);

				IconButton scoreInfo = new IconButton(Icons.get(Icons.INFO)) {
					@Override
                    public void onClick() {
						super.onClick();
						ShatteredPixelDungeon.scene().addToFront(new WndScoreBreakdown());
					}
				};
				scoreInfo.setSize(16, 16);
				scoreInfo.setPos(WIDTH - scoreInfo.width(), pos - 10 - GAP);
				add(scoreInfo);

				pos += GAP;

				int strBonus = Dungeon.hero.STR() - Dungeon.hero.STR;
				if (strBonus > 0)
					pos = statSlot(this, Messages.get(this, "str"), Dungeon.hero.STR + " + " + strBonus, pos);
				else if (strBonus < 0)
					pos = statSlot(this, Messages.get(this, "str"), Dungeon.hero.STR + " - " + -strBonus, pos);
				else
					pos = statSlot(this, Messages.get(this, "str"), Integer.toString(Dungeon.hero.STR), pos);
				pos = statSlot(this, Messages.get(this, "duration"), num.format((int) Statistics.duration), pos);
				if (Statistics.highestAscent == 0) {
					pos = statSlot(this, Messages.get(this, "depth"), num.format(Statistics.deepestFloor), pos);
				} else {
					pos = statSlot(this, Messages.get(this, "ascent"), num.format(Statistics.highestAscent), pos);
				}
				if (Dungeon.seed != -1) {
					if (Dungeon.monthly) {
						if (Dungeon.monthlyReplay) {
							pos = statSlot(this, "_Monthly Replay For_", "_" + Dungeon.customSeedText + "_", pos);
						} else {
							pos = statSlot(this, "_Monthly For_", "_" + Dungeon.customSeedText + "_", pos);
						}
					} else if (Dungeon.weekly) {
                        if (Dungeon.weeklyReplay) {
                            pos = statSlot(this, "_Weekly Replay For_", "_" + Dungeon.customSeedText + "_", pos);
                        } else {
                            pos = statSlot(this, "_Weekly For_", "_" + Dungeon.customSeedText + "_", pos);
                        }
                    } else if (Dungeon.daily) {
						if (Dungeon.dailyReplay) {
							pos = statSlot(this, Messages.get(this, "replay_for"), "_" + Dungeon.customSeedText + "_", pos);
						} else {
							pos = statSlot(this, Messages.get(this, "daily_for"), "_" + Dungeon.customSeedText + "_", pos);
						}
					} else if (!Dungeon.customSeedText.isEmpty()) {
						pos = statSlot(this, Messages.get(this, "custom_seed"), "_" + Dungeon.customSeedText + "_", pos);
					} else {
						pos = statSlot(this, Messages.get(this, "seed"), DungeonSeed.convertToCode(Dungeon.seed), pos);
					}
				} else {
					pos += GAP + 5;
				}

				pos += GAP;

				pos = statSlot(this, Messages.get(this, "enemies"), num.format(Statistics.enemiesSlain), pos);
				pos = statSlot(this, Messages.get(this, "gold"), num.format(Statistics.goldCollected), pos);
				pos = statSlot(this, Messages.get(this, "food"), num.format(Statistics.foodEaten), pos);
				pos = statSlot(this, Messages.get(this, "alchemy"), num.format(Statistics.itemsCrafted), pos);
			}

			final Rankings.Record target = WndRanking.this.record;
			final int where = target == null ? 0 : Rankings.INSTANCE.locate(target);
			final boolean notesOk = where != 0 && !target.daily && !target.weekly;
			final boolean inHall = where == 2;
			int rows = where == 0 ? 0 : 1 + (notesOk ? 1 : 0) + (inHall ? 1 : 0);
			float buttontop = HEIGHT - 16 * (rows + 1);

			if (Dungeon.hero != null && Dungeon.seed != -1 && !Dungeon.daily && !Dungeon.weekly){
				final Image icon = Icons.get(Icons.SEED);
				RedButton btnSeed = new RedButton(Messages.get(this, "copy_seed")){
					@Override
                    public void onClick() {
						super.onClick();
						ShatteredPixelDungeon.scene().addToFront(new WndOptions(new Image(icon),
								Messages.get(StatsTab.this, "copy_seed"),
								Messages.get(StatsTab.this, "copy_seed_desc"),
								Messages.get(StatsTab.this, "copy_seed_copy"),
								Messages.get(StatsTab.this, "copy_seed_cancel")){
							@Override
							protected void onSelect(int index) {
								super.onSelect(index);
								if (index == 0){
									SPDSettings.customSeed(DungeonSeed.convertToCode(Dungeon.seed));
									icon.hardlight(1f, 1.5f, 0.67f);
								}
							}
						});
					}
				};
				if ((DungeonSeed.convertFromText(SPDSettings.customSeed()) == Dungeon.seed)){
					icon.hardlight(1f, 1.5f, 0.67f);
				}
				btnSeed.icon(icon);
				btnSeed.setRect(0, buttontop, 115, 16);
				add(btnSeed);
			}

			if (target != null && where != 0) {
				float rowTop = buttontop + 16;

				if (notesOk) {
					final boolean hasNote = target.note != null && !target.note.isEmpty();
					RedButton btnNotes = new RedButton(Messages.get(WndRanking.class, hasNote ? "notes_filled" : "notes")){
						@Override
						public void onClick() {
							super.onClick();
							ShatteredPixelDungeon.scene().addToFront(new WndTextInput(
									Messages.get(WndRanking.class, "notes_title"),
									"",
									target.note == null ? "" : target.note,
									500,
									true,
									Messages.get(WndRanking.class, "notes_save"),
									Messages.get(WndRanking.class, "hall_no")){
								@Override
								public void onSelect(boolean positive, String text) {
									if (positive) {
										target.note = text.trim();
										Rankings.INSTANCE.save();
										WndRanking.this.hide();
										ShatteredPixelDungeon.scene().addToFront(new WndRanking(target));
									}
								}
							});
						}
					};
					btnNotes.setRect(0, rowTop, 115, 16);
					add(btnNotes);
					rowTop += 16;
				}

				RedButton btnHall = new RedButton(Messages.get(WndRanking.class, inHall ? "hall_return" : "hall_move")){
					@Override
					public void onClick() {
						super.onClick();
						ShatteredPixelDungeon.scene().addToFront(new WndOptions(
								Icons.get(Icons.BADGES),
								Messages.get(WndRanking.class, inHall ? "hall_return" : "hall_move"),
								Messages.get(WndRanking.class, inHall ? "hall_return_desc" : "hall_move_desc"),
								Messages.get(WndRanking.class, "hall_yes"),
								Messages.get(WndRanking.class, "hall_no")){
							@Override
							protected void onSelect(int index) {
								if (index == 0){
									if (inHall) Rankings.INSTANCE.returnFromHall(target);
									else Rankings.INSTANCE.moveToHall(target);
									WndRanking.this.hide();
									ShatteredPixelDungeon.switchNoFade(RankingsScene.class);
								}
							}
						});
					}
				};
				btnHall.setRect(0, rowTop, 115, 16);
				add(btnHall);
				rowTop += 16;

				if (inHall) {
					RedButton btnPage = new RedButton(Messages.get(WndRanking.class, "hall_page")){
						@Override
						public void onClick() {
							super.onClick();
							final ArrayList<Integer> pages = new ArrayList<>();
							ArrayList<String> labels = new ArrayList<>();
							for (int pg = 0; pg < Rankings.INSTANCE.hallPages; pg++) {
								if (pg == target.hallPage) continue;
								pages.add(pg);
								labels.add(Messages.get(WndRanking.class, "hall_page_n", pg + 1));
							}
							pages.add(Rankings.INSTANCE.hallPages);
							labels.add(Messages.get(WndRanking.class, "hall_page_new"));
							ShatteredPixelDungeon.scene().addToFront(new WndOptions(
									Icons.get(Icons.BADGES),
									Messages.get(WndRanking.class, "hall_page"),
									Messages.get(WndRanking.class, "hall_page_desc", target.hallPage + 1),
									labels.toArray(new String[0])){
								@Override
								protected void onSelect(int index) {
									Rankings.INSTANCE.setHallPage(target, pages.get(index));
									WndRanking.this.hide();
									ShatteredPixelDungeon.switchNoFade(RankingsScene.class);
								}
							});
						}
					};
					btnPage.setRect(0, rowTop, 115, 16);
					add(btnPage);
				}
			}

		}
		
		private float statSlot( Group parent, String label, String value, float pos ) {
			
			RenderedTextBlock txt = PixelScene.renderTextBlock( label, 7 );
			txt.setPos(0, pos);
			parent.add( txt );
			
			txt = PixelScene.renderTextBlock( value, 7 );
			txt.setPos(WIDTH * 0.6f, pos);
			PixelScene.align(txt);
			parent.add( txt );
			
			return pos + GAP + txt.height();
		}
	}

	private class ItemsTab extends Group {
		
		private float pos;
        private ScrollPane scrollpane = new ScrollPane(new Component()) {
            @Override
            public void onClick(float x, float y) {
                for (ItemButton item : itemButton) {
                    if (item.onClick(x, y)) break;
                }
            }
        };
        private Component items = scrollpane.content();
        private ArrayList<ItemButton> itemButton;
		
		public ItemsTab() {
			super();


            camera = WndRanking.this.camera;
            itemButton = new ArrayList<>();

            add(scrollpane);
            items.clear();

			Belongings stuff = Dungeon.hero.belongings;
            Trinket trinket = stuff.getItem(Trinket.class);

            for (int i = -1; i < QuickSlot.SIZE; i++){
                Item item = null;
                if (i == -1){
                    item = trinket;
                } else if (Dungeon.quickslot.isNonePlaceholder(i)) {
                    item = Dungeon.quickslot.getItem(i);
                }
                if (item != null){
                    addItem(item);
                }
            }

			if (stuff.weapon != null) {
				addItem( stuff.weapon );
			}
			if (stuff.armor != null) {
				addItem( stuff.armor );
			}

			stuff.artifacts.forEach(this::addItem);
			stuff.miscs.forEach(this::addItem);
			stuff.rings.forEach(this::addItem);

			pos = 0;

			//int slotsActive = 0;
			//for (int i = 0; i < QuickSlot.SIZE; i++){
			//	if (Dungeon.quickslot.isNonePlaceholder(i)){
			//		slotsActive++;
			//	}
			//}


			//if (trinket != null){
			//	slotsActive++;
			//}

			//float slotWidth = Math.min(28, ((WIDTH - slotsActive + 1) / (float)slotsActive));

            scrollpane.setRect(0, 0, WIDTH, HEIGHT);
            scrollpane.scrollTo(0, 0);

		}
		
		private void addItem(Item item) {
			ItemButton slot = new ItemButton( item ){
                @Override
                protected void layout() {
                    super.layout();
                    hotArea.y = -5000;
                }
            };
			slot.setRect( 0, pos, width, ItemButton.HEIGHT );
			add( slot );
            items.add( slot );
            itemButton.add( slot );
            items.setSize(WIDTH - ItemButton.HEIGHT, pos);
			
			pos += slot.height() + 1;
		}
	}
	
	private class BadgesTab extends Group {
		
		public BadgesTab() {
			super();
			
			camera = WndRanking.this.camera;

			Component badges;
			if (Badges.filterReplacedBadges(false).size() <= 8){
				badges = new BadgesList(false);
			} else {
				badges = new BadgesGrid(false);
			}
			add(badges);
			badges.setSize( WIDTH, HEIGHT );
		}
	}

	private class ChallengesTab extends Group{

		public ChallengesTab(){
			super();

			camera = WndRanking.this.camera;

			float pos = 0;

            ScrollPane scrollpane = new ScrollPane( new Component() );
            add(scrollpane);

            Component challenges = scrollpane.content();
            challenges.clear();

			for (int i=0; i < Challenges.values().length; i++) {

				final String challenge = Challenges.values()[i].nameId;

				CheckBox cb = new CheckBox( Messages.titleCase(Messages.get(Challenges.class, challenge)) );
				cb.checked( Dungeon.challenges[i]);
				cb.active = false;

				if (i > 0) {
					pos += 1;
				}
				cb.setRect( 0, pos, WIDTH-16, 15 );

				add( cb );
                challenges.add( cb );

				IconButton info = new IconButton(Icons.get(Icons.INFO)){
					@Override
                    public void onClick() {
						super.onClick();
						ShatteredPixelDungeon.scene().add(
								new WndMessage(Messages.get(Challenges.class, challenge+"_desc"))
						);
					}
				};
				info.setRect(cb.right(), pos, 16, 15);
				add(info);
                challenges.add( info );

				pos = cb.bottom();
			}

            challenges.setSize(WIDTH-16, pos);
            scrollpane.setRect(0, 0, WIDTH, HEIGHT);
            scrollpane.scrollTo(0, 0);
		}

	}

	private class ItemButton extends Button {
		
		public static final int HEIGHT	= 23;
		
		private Item item;
		
		private ItemSlot slot;
		private ColorBlock bg;
		private RenderedTextBlock name;
		
		public ItemButton( Item item ) {
			
			super();

			this.item = item;
			
			slot.item( item );
			if (item.cursed && item.cursedKnown) {
				bg.ra = +0.2f;
				bg.ga = -0.1f;
			} else if (!item.isIdentified()) {
				bg.ra = 0.1f;
				bg.ba = 0.1f;
			}
		}
		
		@Override
		protected void createChildren() {
			
			bg = new ColorBlock( 28, HEIGHT, 0x9953564D );
			add( bg );
			
			slot = new ItemSlot();
			add( slot );
			
			name = PixelScene.renderTextBlock( 7 );
			add( name );
			
			super.createChildren();
		}
		
		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;
			
			slot.setRect( x, y, 28, HEIGHT );
			PixelScene.align(slot);
			
			name.maxWidth((int)(width - slot.width() - 2));
			name.text(Messages.titleCase(item.name()));
			name.setPos(
					slot.right()+2,
					y + (height - name.height()) / 2
			);
			PixelScene.align(name);
            hotArea.width = hotArea.height = 0;
			
			super.layout();
		}
		
		@Override
		protected void onPointerDown() {
			bg.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f );
		}
		
		protected void onPointerUp() {
			bg.brightness( 1.0f );
		}

        protected boolean onClick(float x, float y) {
            if (!inside(x, y)) return false;
            Sample.INSTANCE.play(Assets.Sounds.CLICK);
            onClick();
            return true;
        }

		@Override
        public void onClick() {
			Game.scene().add( new WndInfoItem( item ) );
		}
	}

	private class QuickSlotButton extends ItemSlot{

		private Item item;
		private ColorBlock bg;

		QuickSlotButton(Item item){
			super(item);
			this.item = item;

			if (item.cursed && item.cursedKnown) {
				bg.ra = +0.2f;
				bg.ga = -0.1f;
			} else if (!item.isIdentified()) {
				bg.ra = 0.1f;
				bg.ba = 0.1f;
			}
		}

		@Override
		protected void createChildren() {
			bg = new ColorBlock( 1, 1, 0x9953564D );
			add( bg );

			super.createChildren();
		}

		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;

			bg.size( width(), height() );

			super.layout();
		}

		@Override
		protected void onPointerDown() {
			bg.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f );
		}

		protected void onPointerUp() {
			bg.brightness( 1.0f );
		}

		@Override
        public void onClick() {
			Game.scene().add(new WndInfoItem(item));
		}
	}
}
