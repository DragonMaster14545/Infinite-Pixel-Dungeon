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
import com.shatteredpixel.shatteredpixeldungeon.currency.BattlePassCurrencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyShop;
import com.shatteredpixel.shatteredpixeldungeon.currency.MobCurrency;
import com.shatteredpixel.shatteredpixeldungeon.currency.RunReward;
import com.shatteredpixel.shatteredpixeldungeon.currency.StockMarket;
import com.shatteredpixel.shatteredpixeldungeon.currency.WalletFolders;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.TypeMastery;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.Folders;
import java.util.Collections;
import java.util.Comparator;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalSpire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatKing;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.test_tubes.Tubes;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Galactic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.journal.Wiki;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.TerrainFeaturesTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.HorizontalScrollPane;
import com.watabou.noosa.PointerArea;
import com.shatteredpixel.shatteredpixeldungeon.ui.BadgesGrid;
import com.shatteredpixel.shatteredpixeldungeon.ui.BadgesList;
import com.shatteredpixel.shatteredpixeldungeon.ui.CustomNoteButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.GlobalCustomNoteButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickRecipe;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.WikiGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.LinkedHashMap;

public class WndJournal extends WndTabbed {
	
	public static final int WIDTH_P     = 126;
	public static final int HEIGHT_P    = 180;
	
	public static final int WIDTH_L     = 216;
	public static final int HEIGHT_L    = 130;
	
	private static final int ITEM_HEIGHT	= 18;
	
	private GuideTab guideTab;
	private AlchemyTab alchemyTab;
	private NotesTab notesTab;
	private CatalogTab catalogTab;
	private BadgesTab badgesTab;
	private GlobalNotesTab globalNotesTab;
	private WikiTab wikiTab;
	private WalletGrid walletTab;
	private AchievementsTab achievementsTab;
	public static int last_index = 0;
    private static WndJournal INSTANCE = null;

	private static final int TABS_PER_ROW = 5;
	private static final int TAB_ROW_HEIGHT = 26;
	private static final int TAB_OVERLAP = 8;

	@Override
	protected int tabHeight() {
		return TAB_ROW_HEIGHT * 2 - TAB_OVERLAP;
	}

	@Override
	public void layoutTabs() {
		int fullWidth = width + chrome.marginHor() - 2;
		float tabWidth = (fullWidth - (TABS_PER_ROW - 1)) / (float) TABS_PER_ROW;
		for (int i = 0; i < tabs.size(); i++) {
			Tab tab = tabs.get( i );
			int row = i / TABS_PER_ROW;
			int col = i % TABS_PER_ROW;
			tab.setSize( tabWidth, TAB_ROW_HEIGHT );
			tab.setPos( -chrome.marginLeft() + 1 + col * (tabWidth + 1), height + row * (TAB_ROW_HEIGHT - TAB_OVERLAP) );
			PixelScene.align( tab );
		}
		for (int i = tabs.size() - 1; i >= 0; i--) {
			bringToFront( tabs.get( i ) );
		}
	}

	public WndJournal(){ this(-1); }

	public WndJournal( int openTab ){

        if (INSTANCE != null){
            INSTANCE.hide();
        }
		
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		int height = PixelScene.landscape() ? HEIGHT_L : HEIGHT_P;
		
		resize(width, height);
		
		guideTab = new GuideTab();
		add(guideTab);
		guideTab.setRect(0, 0, width, height);
		guideTab.updateList();
		
		alchemyTab = new AlchemyTab();
		add(alchemyTab);
		alchemyTab.setRect(0, 0, width, height);
		
		notesTab = new NotesTab();
		add(notesTab);
		notesTab.setRect(0, 0, width, height);
		notesTab.updateList();
		
		catalogTab = new CatalogTab();
		add(catalogTab);
		catalogTab.setRect(0, 0, width, height);
		catalogTab.updateList();

		badgesTab = new BadgesTab();
		add(badgesTab);
		badgesTab.setRect(0, 0, width, height);
		badgesTab.updateList();

		globalNotesTab = new GlobalNotesTab();
		add(globalNotesTab);
		globalNotesTab.setRect(0, 0, width, height);
		globalNotesTab.updateList();

		wikiTab = new WikiTab();
		add(wikiTab);
		wikiTab.setRect(0, 0, width, height);
		wikiTab.updateList();

		walletTab = new WalletGrid();
		walletTab.closer = new Runnable() { public void run() { WndJournal.this.hide(); } };
		add(walletTab);
		walletTab.setRect(0, 0, width, height);

		achievementsTab = new AchievementsTab();
		add(achievementsTab);
		achievementsTab.setRect(0, 0, width, height);

		Tab[] tabs = {
				new IconTab( Icons.JOURNAL.get() ) {
					protected void select( boolean value ) {
						super.select( value );
						notesTab.active = notesTab.visible = value;
						if (value) last_index = 0;
					}

					@Override
					protected String hoverText() {
						return Messages.get(notesTab, "title");
					}
				},
				new IconTab( new ItemSprite(ItemSpriteSheet.MASTERY, null) ) {
					protected void select( boolean value ) {
						super.select( value );
						guideTab.active = guideTab.visible = value;
						if (value) last_index = 1;
					}

					@Override
					protected String hoverText() {
						return Messages.get(guideTab, "title");
					}
				},
				new IconTab( Icons.ALCHEMY.get() ) {
					protected void select( boolean value ) {
						super.select( value );
						alchemyTab.active = alchemyTab.visible = value;
						if (value) last_index = 2;
					}

					@Override
					protected String hoverText() {
						return Messages.get(alchemyTab, "title");
					}
				},
				new IconTab( Icons.CATALOG.get() ) {
					protected void select( boolean value ) {
						super.select( value );
						catalogTab.active = catalogTab.visible = value;
						if (value) last_index = 3;
					}

					@Override
					protected String hoverText() {
						return Messages.get(catalogTab, "title");
					}
				},
				new IconTab( Icons.BADGES.get() ) {
					protected void select( boolean value ) {
						super.select( value );
						badgesTab.active = badgesTab.visible = value;
						if (value) last_index = 4;
					}

					@Override
					protected String hoverText() {
						return Messages.get(badgesTab, "title");
					}
				},
				new IconTab( Icons.NEWS.get() ) {
					protected void select( boolean value ) {
						super.select( value );
						globalNotesTab.active = globalNotesTab.visible = value;
						if (value) last_index = 5;
					}

					@Override
					protected String hoverText() {
						return Messages.get(globalNotesTab, "title");
					}
				},
				new IconTab( Icons.MAGNIFY.get() ) {
					protected void select( boolean value ) {
						super.select( value );
						wikiTab.active = wikiTab.visible = value;
						if (value) last_index = 6;
					}

					@Override
					protected String hoverText() {
						return Messages.get(wikiTab, "title");
					}
				},
				new IconTab( new ItemSprite(ItemSpriteSheet.INFO_PAGE, null) ) {
					protected void select( boolean value ) {
						super.select( value );
						walletTab.active = walletTab.visible = value;
						if (value) last_index = 7;
					}

					@Override
					protected String hoverText() {
						return Messages.get(WndWallet.class, "title_tab");
					}
				},
				new IconTab( Icons.get(Icons.RANKINGS) ) {
					protected void select( boolean value ) {
						super.select( value );
						achievementsTab.active = achievementsTab.visible = value;
						if (value) last_index = 8;
					}

					@Override
					protected String hoverText() {
						return Messages.get(AchievementsTab.class, "title");
					}
				}
		};

		for (Tab tab : tabs) {
			add( tab );
		}
		
		layoutTabs();
		
		if (openTab >= 0) last_index = openTab;
		select(last_index);

        INSTANCE = this;
	}

	@Override
	public void hide() {
		super.hide();
		if (INSTANCE == this) {
			INSTANCE = null;
		}
	}

	@Override
	public boolean onSignal(KeyEvent event) {
		if (event.pressed && KeyBindings.getActionForKey( event ) == SPDAction.JOURNAL) {
			onBackPressed();
			return true;
		} else {
			return super.onSignal(event);
		}
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		guideTab.layout();
		alchemyTab.layout();
		notesTab.layout();
		catalogTab.layout();
		globalNotesTab.layout();
		wikiTab.layout();
		walletTab.layout();
		achievementsTab.layout();
	}

	public static void refreshGlobalNotes(){
		if (INSTANCE != null && INSTANCE.globalNotesTab != null){
			INSTANCE.globalNotesTab.updateList();
		}
	}
	
	public static class GuideTab extends Component {

		private ScrollingListPane list;
		
		@Override
		protected void createChildren() {
			list = new ScrollingListPane();
			add( list );
		}
		
		@Override
		protected void layout() {
			super.layout();
			list.setRect( x, y, width, height);
		}
		
		public void updateList(){
			list.addTitle(Document.ADVENTURERS_GUIDE.title());

			for (String page : Document.ADVENTURERS_GUIDE.pageNames()){
				boolean found = Document.ADVENTURERS_GUIDE.isPageFound(page);
				ScrollingListPane.ListItem item = new ScrollingListPane.ListItem(
						Document.ADVENTURERS_GUIDE.pageSprite(page),
						null,
						found ? Messages.titleCase(Document.ADVENTURERS_GUIDE.pageTitle(page)) : Messages.titleCase(Messages.get( this, "missing" ))
				){
					@Override
					public boolean onClick(float x, float y) {
						if (inside( x, y ) && found) {
							ShatteredPixelDungeon.scene().addToFront( new WndStory( Document.ADVENTURERS_GUIDE.pageSprite(page),
									Document.ADVENTURERS_GUIDE.pageTitle(page),
									Document.ADVENTURERS_GUIDE.pageBody(page) ));
							Document.ADVENTURERS_GUIDE.readPage(page);
							return true;
						} else {
							return false;
						}
					}
				};
				if (!found){
					item.hardlight(0x999999);
					item.hardlightIcon(0x999999);
				}
				list.addItem(item);
			}

			list.setRect(x, y, width, height);
		}

	}
	
	public static class AlchemyTab extends Component {
		
		private RedButton[] pageButtons;
		private HorizontalScrollPane pageStrip;
		private boolean stripPositioned = false;
		private static final int NUM_BUTTONS = 10;
		private static final int MIN_BUTTON_WIDTH = 21;
		
		private static final int[] sprites = {
				ItemSpriteSheet.SEED_HOLDER,
				ItemSpriteSheet.STONE_HOLDER,
				ItemSpriteSheet.FOOD_HOLDER,
				ItemSpriteSheet.POTION_HOLDER,
				ItemSpriteSheet.SCROLL_HOLDER,
				ItemSpriteSheet.BOMB_HOLDER,
				ItemSpriteSheet.MISSILE_HOLDER,
				ItemSpriteSheet.ELIXIR_HOLDER,
				ItemSpriteSheet.SPELL_HOLDER,
                ItemSpriteSheet.WEAPON_HOLDER
		};
		
		public static int currentPageIdx   = 0;
		
		private IconTitle title;
		private RenderedTextBlock body;
		
		private ScrollPane list;
		private ArrayList<QuickRecipe> recipes = new ArrayList<>();
		
		@Override
		protected void createChildren() {
			pageStrip = new HorizontalScrollPane(new Component());
			add(pageStrip);

			pageButtons = new RedButton[NUM_BUTTONS];
			for (int i = 0; i < NUM_BUTTONS; i++){
				final int idx = i;
				pageButtons[i] = new RedButton( "" ){
					{
						hotArea.blockLevel = PointerArea.NEVER_BLOCK;
					}

					@Override
                    public void onClick() {
						if (pageStrip.dragged()) return;
						currentPageIdx = idx;
						updateList();
					}
				};
				if (Document.ALCHEMY_GUIDE.isPageFound(i)) {
					pageButtons[i].icon(new ItemSprite(sprites[i], null));
				} else {
					pageButtons[i].icon(new ItemSprite(ItemSpriteSheet.SOMETHING, null));
					pageButtons[i].enable(false);
				}
				pageStrip.content().add( pageButtons[i] );
			}
			
			title = new IconTitle();
			title.icon( new ItemSprite(ItemSpriteSheet.ALCH_PAGE));
			title.visible = false;

			body = PixelScene.renderTextBlock(6);
			
			list = new ScrollPane(new Component());
			add(list);
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			float buttonWidth = Math.max(MIN_BUTTON_WIDTH, (float)Math.floor(width()/NUM_BUTTONS));
			for (int i = 0; i < NUM_BUTTONS; i++) {
				pageButtons[i].setRect(i*buttonWidth, 0, buttonWidth, ITEM_HEIGHT);
			}
			pageStrip.content().setSize(buttonWidth*NUM_BUTTONS, ITEM_HEIGHT);
			pageStrip.setRect(x, y, width(), ITEM_HEIGHT);

			if (!stripPositioned){
				stripPositioned = true;
				int sel = Math.max(0, currentPageIdx);
				pageStrip.scrollTo(sel*buttonWidth - (width() - buttonWidth)/2f, 0);
			}
			
			list.setRect(x, pageStrip.bottom() + 1, width,
					height - pageStrip.height() - 1);
			
			updateList();
		}
		
		public void updateList() {

			if (currentPageIdx != -1 && !Document.ALCHEMY_GUIDE.isPageFound(currentPageIdx)){
				currentPageIdx = -1;
			}

			for (int i = 0; i < NUM_BUTTONS; i++) {
				if (i == currentPageIdx) {
					pageButtons[i].icon().color(TITLE_COLOR);
				} else {
					pageButtons[i].icon().resetColor();
				}
			}
			
			if (currentPageIdx == -1){
				return;
			}
			
			for (QuickRecipe r : recipes){
				if (r != null) {
					r.killAndErase();
					r.destroy();
				}
			}
			recipes.clear();
			
			Component content = list.content();
			
			content.clear();
			
			title.visible = true;
			title.label(Document.ALCHEMY_GUIDE.pageTitle(currentPageIdx));
			title.setRect(0, 0, width(), 10);
			content.add(title);
			
			body.maxWidth((int)width());
			body.text(Document.ALCHEMY_GUIDE.pageBody(currentPageIdx));
			body.setPos(0, title.bottom());
			content.add(body);

			Document.ALCHEMY_GUIDE.readPage(currentPageIdx);
			
			ArrayList<QuickRecipe> toAdd = QuickRecipe.getRecipes(currentPageIdx);
			
			float left;
			float top = body.bottom()+2;
			int w;
			ArrayList<QuickRecipe> toAddThisRow = new ArrayList<>();
			while (!toAdd.isEmpty()){
				if (toAdd.get(0) == null){
					toAdd.remove(0);
					top += 6;
				}
				
				w = 0;
				while(!toAdd.isEmpty() && toAdd.get(0) != null
						&& w + toAdd.get(0).width() <= width()){
					toAddThisRow.add(toAdd.remove(0));
					w += toAddThisRow.get(0).width();
				}
				
				float spacing = (width() - w)/(toAddThisRow.size() + 1);
				left = spacing;
				while (!toAddThisRow.isEmpty()){
					QuickRecipe r = toAddThisRow.remove(0);
					r.setPos(left, top);
					left += r.width() + spacing;
					if (!toAddThisRow.isEmpty()) {
						ColorBlock spacer = new ColorBlock(1, 16, 0xFF222222);
						spacer.y = top;
						spacer.x = left - spacing / 2 - 0.5f;
						PixelScene.align(spacer);
						content.add(spacer);
					}
					recipes.add(r);
					content.add(r);
				}
				
				if (!toAdd.isEmpty() && toAdd.get(0) == null){
					toAdd.remove(0);
				}
				
				if (!toAdd.isEmpty() && toAdd.get(0) != null) {
					ColorBlock spacer = new ColorBlock(width(), 1, 0xFF222222);
					spacer.y = top + 16;
					spacer.x = 0;
					content.add(spacer);
				}
				top += 17;
				toAddThisRow.clear();
			}
			top -= 1;
			content.setSize(width(), top);
			list.setSize(list.width(), list.height());
			list.scrollTo(0, 0);
		}
	}

	private static class NotesTab extends Component {

		private ScrollingGridPane grid;
		private CustomNoteButton custom;

		@Override
		protected void createChildren() {
			grid = new ScrollingGridPane();
			add(grid);
		}

		@Override
		protected void layout() {
			super.layout();
			grid.setRect( x, y, width, height);
		}

		private void updateList(){

			grid.addHeader("_" + Messages.get(this, "title") + "_", 9, true);
			grid.addHeader(Messages.get(this, "desc"), 6, true);

			ArrayList<Notes.CustomRecord> customRecs = Notes.getRecords(Notes.CustomRecord.class);

			if (!customRecs.isEmpty()){
				grid.addHeader("_" + Messages.get(this, "custom_notes") + "_ (" + customRecs.size() + ")");

				for (Notes.CustomRecord rec : customRecs){
					ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(rec.icon()){
						@Override
						public boolean onClick(float x, float y) {
							if (inside(x, y)) {
								GameScene.show(new CustomNoteButton.CustomNoteWindow(rec));
								return true;
							} else {
								return false;
							}
						}
					};

					Visual secondIcon = rec.secondIcon();
					if (secondIcon != null){
						gridItem.addSecondIcon( secondIcon );
					}

					grid.addItem(gridItem);
				}
			}

			for (int i = Statistics.deepestFloor; i > 0; i--){

				ArrayList<Notes.Record> recs = Notes.getRecords(i);

				if (i == Dungeon.depth) {
					grid.addHeader("_" + Messages.get(this, "floor_header", i) + "_");
				} else {
					grid.addHeader(Messages.get(this, "floor_header", i));
				}
				for( Notes.Record rec : recs){

					ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(rec.icon()){
						@Override
						public boolean onClick(float x, float y) {
							if (inside(x, y)) {
								GameScene.show(new WndJournalItem(rec.icon(),
										Messages.titleCase(rec.title()),
										rec.desc()));
								return true;
							} else {
								return false;
							}
						}
					};

					Visual secondIcon = rec.secondIcon();
					if (secondIcon != null){
						gridItem.addSecondIcon( secondIcon );
					}

					grid.addItem(gridItem);
				}
			}

			custom = new CustomNoteButton();
			grid.content().add(custom);
			custom.setPos(width-custom.width()-1, 0);

			grid.setRect(x, y, width, height);

		}

	}

	public static class WikiTab extends Component {

		private WikiGridPane grid;
		private static String query = "";
		private static boolean editMode = false;
		private static String lastCategory = "";
		private static String folder = "";
		private static boolean moveMode = false;

		@Override
		protected void createChildren() {
			grid = new WikiGridPane();
			add( grid );
		}

		@Override
		protected void layout() {
			super.layout();
			grid.setRect( x, y, width, height);
		}

		private void show(Window window) {
			if (ShatteredPixelDungeon.scene() instanceof GameScene) {
				GameScene.show(window);
			} else {
				ShatteredPixelDungeon.scene().addToFront(window);
			}
		}

		private ScrollingGridPane.GridItem tool(Image icon, final Runnable action) {
			return new ScrollingGridPane.GridItem(icon) {
				@Override
				public boolean onClick(float x, float y) {
					if (inside( x, y )) {
						action.run();
						return true;
					}
					return false;
				}
			};
		}

		public void updateList(){
			grid.clear();

			int total = Wiki.articles().size();
			grid.addHeader("_" + Messages.get(this, "title") + "_ (" + total + ")", 9, true);

			String tools = "_" + Messages.get(this, "tools") + "_";
			if (!query.isEmpty()) tools += " - " + Messages.get(this, "search_active", query);
			if (editMode) tools += " - " + Messages.get(this, "edit_on");
			grid.addHeader(tools);

			ScrollingGridPane.GridItem searchItem = tool(Icons.MAGNIFY.get(), new Runnable() {
				@Override
				public void run() {
					askSearch();
				}
			});
			if (!query.isEmpty()) searchItem.hardLightBG(0.6f, 2f, 0.6f);
			grid.addItem(searchItem);

			grid.addItem(tool(Icons.PLUS.get(), new Runnable() {
				@Override
				public void run() {
					askNew();
				}
			}));

			ScrollingGridPane.GridItem editItem = tool(Icons.COPY.get(), new Runnable() {
				@Override
				public void run() {
					editMode = !editMode;
					updateList();
				}
			});
			if (editMode) editItem.hardLightBG(2f, 1.6f, 0.4f);
			grid.addItem(editItem);

			grid.addItem(tool(Icons.PREFS.get(), new Runnable() {
				@Override
				public void run() {
					WndFolderMenu.show(Wiki.HOST, folder, new WndFolderMenu.Callback() {
						@Override
						public void onDone(String newCurrent) {
							folder = newCurrent;
							updateList();
						}
					});
				}
			}));

			if (!folder.isEmpty()) {
				grid.addItem(tool(Icons.LEFTARROW.get(), new Runnable() {
					@Override
					public void run() {
						folder = Folders.parent(folder);
						updateList();
					}
				}));
			}

			ScrollingGridPane.GridItem moveItem = tool(Icons.PASTE.get(), new Runnable() {
				@Override
				public void run() {
					moveMode = !moveMode;
					updateList();
				}
			});
			if (moveMode) moveItem.hardLightBG(0.6f, 1.6f, 2f);
			grid.addItem(moveItem);

			if (!query.isEmpty()) {
				LinkedHashMap<String, ArrayList<Wiki.Article>> groups = Wiki.grouped(query);
				if (groups.isEmpty()) {
					grid.addHeader(Messages.get(this, "empty"));
				}
				for (Map.Entry<String, ArrayList<Wiki.Article>> group : groups.entrySet()) {
					grid.addHeader("_" + Messages.titleCase(group.getKey()) + "_ (" + group.getValue().size() + "):");
					addArticles(group.getValue());
				}
			} else {
				ArrayList<String> all = Wiki.allFolders();
				if (!folder.isEmpty() && !Folders.exists(all, folder)) folder = "";
				grid.addHeader("_" + Folders.label(folder) + "_ (" + Wiki.countIn(folder, true) + "):" + (moveMode ? " " + Messages.get(this, "move_on") : ""));

				if (folder.isEmpty()) {
					ArrayList<Wiki.Article> pinned = new ArrayList<>();
					for (Wiki.Article a : Wiki.articles()) if (Wiki.isPinned(a)) pinned.add(a);
					if (!pinned.isEmpty()) {
						grid.addHeader("_" + Wiki.pinnedLabel() + "_ (" + pinned.size() + "):");
						addArticles(pinned);
					}
				}

				for (final String f : Folders.children(all, folder)) {
					grid.addFolder("[+] " + Messages.titleCase(Folders.leaf(f)) + " (" + Wiki.countIn(f, true) + ")", new Runnable() {
						@Override
						public void run() {
							if (moveMode) {
								moveFolderPick(f);
							} else {
								folder = f;
								updateList();
							}
						}
					});
				}

				ArrayList<Wiki.Article> here = Wiki.articlesIn(folder);
				if (!here.isEmpty()) {
					grid.addHeader("_" + Messages.get(this, "articles_here") + "_ (" + here.size() + "):");
					addArticles(here);
				} else if (Folders.children(all, folder).isEmpty()) {
					grid.addHeader(Messages.get(this, "empty"));
				}
			}

			grid.setRect(x, y, width, height);
		}

		private void addArticles(ArrayList<Wiki.Article> list) {
			int number = 1;
			for (final Wiki.Article article : list) {
				final Wiki.Article art = article;
				final boolean read = Wiki.isRead(article);
				ScrollingGridPane.GridItem item = new ScrollingGridPane.GridItem(new ItemSprite(art.icon)) {
					@Override
					public boolean onClick(float x, float y) {
						if (inside( x, y )) {
							if (moveMode && art.custom) {
								moveArticlePick(art);
							} else if (editMode && art.custom) {
								askEdit(art);
							} else {
								show(new WndWikiArticle(art, new Runnable() {
									@Override
									public void run() {
										WikiTab.this.updateList();
									}
								}));
								Wiki.markRead(art);
								hardLightBG(1, 1, 1);
							}
							return true;
						}
						return false;
					}
				};

				BitmapText num = new BitmapText(Integer.toString(number++), PixelScene.pixelFont);
				num.measure();
				item.addSecondIcon(num);

				if (editMode && art.custom) {
					item.hardLightBG(2f, 1.6f, 0.4f);
				} else if (!read) {
					item.hardLightBG(1f, 1f, 2f);
				}
				grid.addItem(item);
			}
		}

		private void moveFolderPick(final String f) {
			show(new WndFolderPick(Messages.get(this, "move_folder"), Wiki.allFolders(), Folders.parent(f), f, new WndFolderPick.Callback() {
				@Override
				public void onPick(String path) {
					WndFolderMenu.moveFolder(Wiki.HOST, f, path, new WndFolderMenu.Callback() {
						@Override
						public void onDone(String newCurrent) {
							updateList();
						}
					});
				}
			}));
		}

		private void moveArticlePick(final Wiki.Article art) {
			show(new WndFolderPick(Messages.get(this, "move_article"), Wiki.allFolders(), art.category, null, new WndFolderPick.Callback() {
				@Override
				public void onPick(String path) {
					Wiki.update(art, null, path, null, null);
					updateList();
				}
			}));
		}

		private void askSearch() {
			show(new WndTextInput(
					Messages.get(this, "search_title"),
					Messages.get(this, "search_body"),
					query,
					120,
					false,
					Messages.get(this, "search_confirm"),
					Messages.get(this, "search_clear")) {
				@Override
				public void onSelect(boolean positive, String text) {
					query = positive && text != null ? text.trim() : "";
					updateList();
				}
			});
		}

		private void askNew() {
			if (!folder.isEmpty()) lastCategory = folder;
			show(new WndTextInput(
					Messages.get(this, "new_title"),
					Messages.get(this, "new_title_body"),
					"",
					120,
					false,
					Messages.get(this, "next"),
					Messages.get(this, "cancel")) {
				@Override
				public void onSelect(boolean positive, String text) {
					final String title = text == null ? "" : text.trim();
					if (!positive || title.isEmpty()) return;
					WndWikiPicker.pickCategory(title, lastCategory, new WndWikiPicker.Callback() {
						@Override
						public void onPick(int index, String label) {
							final String category = label == null || label.trim().isEmpty() ? Wiki.defaultCategory() : label.trim();
							lastCategory = category;
							show(new WndWikiIcon(new WndWikiIcon.Callback() {
								@Override
								public void onPick(final int sprite) {
									show(new WndTextInput(
											title,
											Messages.get(WikiTab.this, "new_body_body"),
											"",
											4000,
											true,
											Messages.get(WikiTab.this, "save"),
											Messages.get(WikiTab.this, "cancel")) {
										@Override
										public void onSelect(boolean positive, String text) {
											if (!positive) return;
											Wiki.add(title, category, sprite, text == null ? "" : text);
											updateList();
										}
									});
								}
							}));
						}
					});
				}
			});
		}

		private void askEdit(final Wiki.Article article) {
			show(new WndOptions(
					new ItemSprite(article.icon),
					article.title,
					Messages.get(this, "edit_prompt"),
					Messages.get(this, "edit_title"),
					Messages.get(this, "edit_category"),
					Messages.get(this, "edit_icon"),
					Messages.get(this, "edit_body"),
					Messages.get(this, "delete"),
					Messages.get(this, "cancel")) {
				@Override
				protected void onSelect(int index) {
					if (index == 0) {
						show(new WndTextInput(
								Messages.get(WikiTab.this, "edit_title"),
								"",
								article.title,
								120,
								false,
								Messages.get(WikiTab.this, "save"),
								Messages.get(WikiTab.this, "cancel")) {
							@Override
							public void onSelect(boolean positive, String text) {
								if (!positive || text == null || text.trim().isEmpty()) return;
								Wiki.update(article, text.trim(), null, null, null);
								updateList();
							}
						});
					} else if (index == 1) {
						WndWikiPicker.pickCategory(article.title, article.category, new WndWikiPicker.Callback() {
							@Override
							public void onPick(int i, String label) {
								Wiki.update(article, null, label == null ? "" : label, null, null);
								updateList();
							}
						});
					} else if (index == 2) {
						show(new WndWikiIcon(new WndWikiIcon.Callback() {
							@Override
							public void onPick(int sprite) {
								Wiki.update(article, null, null, sprite, null);
								updateList();
							}
						}));
					} else if (index == 3) {
						show(new WndTextInput(
								article.title,
								Messages.get(WikiTab.this, "new_body_body"),
								article.body,
								4000,
								true,
								Messages.get(WikiTab.this, "save"),
								Messages.get(WikiTab.this, "cancel")) {
							@Override
							public void onSelect(boolean positive, String text) {
								if (!positive) return;
								Wiki.update(article, null, null, null, text == null ? "" : text);
								updateList();
							}
						});
					} else if (index == 4) {
						show(new WndOptions(
								new ItemSprite(article.icon),
								article.title,
								Messages.get(WikiTab.this, "delete_confirm"),
								Messages.get(WikiTab.this, "delete"),
								Messages.get(WikiTab.this, "cancel")) {
							@Override
							protected void onSelect(int index) {
								if (index == 0) {
									Wiki.remove(article);
									updateList();
								}
							}
						});
					}
				}
			});
		}
	}

	public static class GlobalNotesTab extends Component {

		private ScrollingGridPane grid;
		private GlobalCustomNoteButton custom;

		@Override
		protected void createChildren() {
			grid = new ScrollingGridPane();
			add(grid);
		}

		@Override
		protected void layout() {
			super.layout();
			grid.setRect( x, y, width, height);
		}

		public void updateList(){
			grid.clear();

			grid.addHeader("_" + Messages.get(this, "title") + "_", 9, true);
			grid.addHeader(Messages.get(this, "desc"), 6, true);

			ArrayList<Notes.CustomRecord> customRecs = Notes.globalCustomRecords();

			if (!customRecs.isEmpty()){
				grid.addHeader("_" + Messages.get(this, "custom_notes") + "_ (" + customRecs.size() + ")");

				for (final Notes.CustomRecord rec : customRecs){
					ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(rec.icon()){
						@Override
						public boolean onClick(float x, float y) {
							if (inside(x, y)) {
								if (ShatteredPixelDungeon.scene() instanceof GameScene){
									GameScene.show(new GlobalCustomNoteButton.GlobalCustomNoteWindow(rec));
								} else {
									ShatteredPixelDungeon.scene().addToFront(new GlobalCustomNoteButton.GlobalCustomNoteWindow(rec));
								}
								return true;
							} else {
								return false;
							}
						}
					};

					Visual secondIcon = rec.secondIcon();
					if (secondIcon != null){
						gridItem.addSecondIcon( secondIcon );
					}

					grid.addItem(gridItem);
				}
			}

			ArrayList<Notes.Landmark> found = Notes.globalLandmarksFound();

			if (!found.isEmpty()) {
				grid.addHeader("_" + Messages.get(this, "landmarks") + "_");

				for (Notes.Landmark landmark : found){
					final Notes.LandmarkRecord sample = new Notes.LandmarkRecord(landmark, 0);
					final int count = Notes.globalCount(landmark);

					ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(sample.icon()){
						@Override
						public boolean onClick(float x, float y) {
							if (inside(x, y)) {
								GameScene.show(new WndJournalItem(sample.icon(),
										Messages.titleCase(sample.title()),
										sample.desc() + "\n\n" + Messages.get(GlobalNotesTab.class, "count", count)));
								return true;
							} else {
								return false;
							}
						}
					};

					BitmapText text = new BitmapText(Integer.toString(count), PixelScene.pixelFont);
					text.measure();
					gridItem.addSecondIcon(text);

					grid.addItem(gridItem);
				}
			}

			if (found.isEmpty() && customRecs.isEmpty()){
				grid.addHeader(Messages.get(this, "empty"));
			}

			custom = new GlobalCustomNoteButton();
			grid.content().add(custom);
			custom.setPos(width-custom.width()-1, 0);

			grid.setRect(x, y, width, height);
		}
	}

	public static class CatalogTab extends Component{
		
		private RedButton[] itemButtons;
		private static final int NUM_BUTTONS = 4;

		public static int currentItemIdx   = 0;
		private static float[] scrollPositions = new float[NUM_BUTTONS];
		
		//sprite locations
		private static final int EQUIP_IDX = 0;
		private static final int CONSUM_IDX = 1;
		private static final int BESTIARY_IDX = 2;
		private static final int LORE_IDX = 3;

		private ScrollingGridPane grid;
		@Override
		protected void createChildren() {
			itemButtons = new RedButton[NUM_BUTTONS];
			for (int i = 0; i < NUM_BUTTONS; i++){
				final int idx = i;
				itemButtons[i] = new RedButton( "" ){
					@Override
                    public void onClick() {
						currentItemIdx = idx;
						updateList();
					}
				};
				add( itemButtons[i] );
			}
			itemButtons[EQUIP_IDX].icon(new ItemSprite(ItemSpriteSheet.WEAPON_HOLDER));
			itemButtons[CONSUM_IDX].icon(new ItemSprite(ItemSpriteSheet.POTION_HOLDER));
			itemButtons[BESTIARY_IDX].icon(new ItemSprite(ItemSpriteSheet.MOB_HOLDER));
			itemButtons[LORE_IDX].icon(new ItemSprite(ItemSpriteSheet.DOCUMENT_HOLDER));

			grid = new ScrollingGridPane(){
				@Override
				public synchronized void update() {
					super.update();
					scrollPositions[currentItemIdx] = content.camera.scroll.y;
				}
			};
			add( grid );
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			int perRow = NUM_BUTTONS;
			float buttonWidth = width()/perRow;
			
			for (int i = 0; i < NUM_BUTTONS; i++) {
				itemButtons[i].setRect(x +(i%perRow) * (buttonWidth),
						y + (i/perRow) * (ITEM_HEIGHT ),
						buttonWidth, ITEM_HEIGHT);
				PixelScene.align(itemButtons[i]);
			}
			
			grid.setRect(x,
					itemButtons[NUM_BUTTONS-1].bottom() + 1,
					width,
					height - itemButtons[NUM_BUTTONS-1].height() - 1);
		}
		
		public void updateList() {
			
			grid.clear();
			
			for (int i = 0; i < NUM_BUTTONS; i++){
				if (i == currentItemIdx){
					itemButtons[i].icon().color(TITLE_COLOR);
				} else {
					itemButtons[i].icon().resetColor();
				}
			}

			grid.scrollTo( 0, 0 );

			if (currentItemIdx == EQUIP_IDX) {
				int totalItems = 0;
				int totalSeen = 0;
				for (Catalog catalog : Catalog.equipmentCatalogs){
					totalItems += catalog.totalItems();
					totalSeen += catalog.totalSeen();
				}
				grid.addHeader("_" + Messages.get(this, "title_equipment") + "_ (" + totalSeen + "/" + totalItems + ")", 9, true);

				for (Catalog catalog : Catalog.equipmentCatalogs){
					grid.addHeader("_" + Messages.titleCase(catalog.title()) + "_ (" + catalog.totalSeen() + "/" + catalog.totalItems() + "):");
					addGridItems(grid, catalog.items());
				}

			} else if (currentItemIdx == CONSUM_IDX){
				int totalItems = 0;
				int totalSeen = 0;
				for (Catalog catalog : Catalog.consumableCatalogs){
					totalItems += catalog.totalItems();
					totalSeen += catalog.totalSeen();
				}
				grid.addHeader("_" + Messages.get(this, "title_consumables") + "_ (" + totalSeen + "/" + totalItems + ")", 9, true);

				for (Catalog catalog : Catalog.consumableCatalogs){
					grid.addHeader("_" + Messages.titleCase(catalog.title()) + "_ (" + catalog.totalSeen() + "/" + catalog.totalItems() + "):");
					addGridItems(grid, catalog.items());
				}

			} else if (currentItemIdx == BESTIARY_IDX){
				int totalItems = 0;
				int totalSeen = 0;
				for (Bestiary bestiary : Bestiary.values()){
					totalItems += bestiary.totalEntities();
					totalSeen += bestiary.totalSeen();
				}
				grid.addHeader("_" + Messages.get(this, "title_bestiary") + "_ (" + totalSeen + "/" + totalItems + ")", 9, true);

				for (Bestiary bestiary : Bestiary.values()){
					grid.addHeader("_" + Messages.titleCase(bestiary.title()) + "_ (" + bestiary.totalSeen() + "/" + bestiary.totalEntities() + "):");
					addGridEntities(grid, bestiary.entities());
				}
			} else {
				int totalItems = 0;
				int totalSeen = 0;
				for (Document doc : Document.values()){
					if (!doc.isLoreDoc()){
						continue;
					}
					for (String page : doc.pageNames()){
						totalItems++;
						if (doc.isPageFound(page)){
							totalSeen++;
						}
					}
				}
				grid.addHeader("_" + Messages.get(this, "title_lore") + "_ (" + totalSeen + "/" + totalItems + ")", 9, true);

				for (Document doc : Document.values()){
					if (!doc.isLoreDoc()){
						continue;
					}

					for (String page : doc.pageNames()){
						totalItems++;
						if (doc.isPageFound(page)){
							totalSeen++;
						}
					}
				}
				for (Document doc : Document.values()){
					if (!doc.isLoreDoc()){
						continue;
					}
					totalItems = totalSeen = 0;
					for (String page : doc.pageNames()){
						totalItems++;
						if (doc.isPageFound(page)){
							totalSeen++;
						}
					}
					if (!doc.anyPagesFound()){
						grid.addHeader("_???_ (" + totalSeen + "/" + totalItems + "):");
					} else {
						grid.addHeader("_" + Messages.titleCase(doc.title()) + "_ (" + totalSeen + "/" + totalItems + "):");
					}
					addGridDocuments(grid, doc);
				}
			}

			grid.setRect(x, itemButtons[NUM_BUTTONS-1].bottom() + 1, width,
					height - itemButtons[NUM_BUTTONS-1].height() - 1);

			grid.scrollTo(0, scrollPositions[currentItemIdx]);
		}

	}

	//also includes item-like things such as enchantments, glyphs, curses.
	private static void addGridItems( ScrollingGridPane grid, Collection<Class<?>> classes) {
		for (Class<?> itemClass : classes) {

			boolean seen = Catalog.isSeen(itemClass);;
			ItemSprite sprite = null;
			Image secondIcon = null;
			String title = "";
			String desc = "";

			if (Item.class.isAssignableFrom(itemClass)) {

				Item item = (Item) Reflection.newInstance(itemClass);

				if (seen) {
					if (item instanceof Ring) {
						((Ring) item).anonymize();
					} else if (item instanceof Potion) {
						((Potion) item).anonymize();
					} else if (item instanceof Scroll) {
						((Scroll) item).anonymize();
					} else if (item instanceof Tubes) {
                        ((Tubes) item).anonymize();
                    }
				}

				sprite = new ItemSprite(item.image, seen ? item.glowing() : null);
				if (!seen)  {
					sprite.lightness(0);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_item");
				} else {
					title = Messages.titleCase(item.trueName());
					//some items don't include direct stats, generally when they're not applicable
					if (item instanceof SpiritBow || item instanceof Armor){
						desc += item.desc();
					} else {
						desc += item.info();
					}

					if ((Catalog.useCount(itemClass).compareTo(BigInteger.ONE) > 0)) {
						if (item.isUpgradable() || item instanceof Artifact) {
							desc += "\n\n" + Messages.get(CatalogTab.class, "upgrade_count", Catalog.useCount(itemClass));
						} else if (item instanceof Trinket) {
							desc += "\n\n" + Messages.get(CatalogTab.class, "trinket_count", Catalog.useCount(itemClass));
						} else if (item instanceof Gold) {
							desc += "\n\n" + Messages.get(CatalogTab.class, "gold_count", Catalog.useCount(itemClass));
						} else if (item instanceof EnergyCrystal) {
							desc += "\n\n" + Messages.get(CatalogTab.class, "energy_count", Catalog.useCount(itemClass));
						} else {
							desc += "\n\n" + Messages.get(CatalogTab.class, "use_count", Catalog.useCount(itemClass));
						}
					}

					//mage's staff normally has 2 pixels extra at the top for particle effects, we chop that off here
					if (item instanceof MagesStaff){
						RectF frame = sprite.frame();
						frame.top += frame.height()/8f;
						sprite.frame(frame);
					}

					if (item.icon != -1) {
						secondIcon = new Image(Assets.Sprites.ITEM_ICONS);
						secondIcon.frame(ItemSpriteSheet.Icons.film.get(item.icon));
					}
				}

			} else if (Weapon.Enchantment.class.isAssignableFrom(itemClass)){

				Weapon.Enchantment ench = (Weapon.Enchantment) Reflection.newInstance(itemClass);

				if (seen){
					if (ench instanceof Galactic) {
						sprite = new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD, ench.glowing());
						title = Messages.titleCase(((Galactic) ench).trueName( "enchantment" ));
						desc = ench.desc();
					} else {
						sprite = new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD, ench.glowing());
						title = Messages.titleCase(ench.name());
						desc = ench.desc();
					}
				} else {
					sprite = new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD);
					sprite.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_enchantment");
				}

			} else if (Armor.Glyph.class.isAssignableFrom(itemClass)){

				Armor.Glyph glyph = (Armor.Glyph) Reflection.newInstance(itemClass);

				if (seen){
					sprite = new ItemSprite(ItemSpriteSheet.ARMOR_CLOTH, glyph.glowing());
					title = Messages.titleCase(glyph.name());
					desc = glyph.desc();
				} else {
					sprite = new ItemSprite(ItemSpriteSheet.ARMOR_CLOTH);
					sprite.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_glyph");
				}

			}

			String finalTitle = title;
			String finalDesc = desc;
			ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(sprite) {
				@Override
				public boolean onClick(float x, float y) {
					if (inside(x, y)) {
						Image sprite = new ItemSprite();
						sprite.copy(icon);
						if (ShatteredPixelDungeon.scene() instanceof GameScene){
							GameScene.show(new WndJournalItem(sprite, finalTitle, finalDesc, itemClass));
						} else {
							ShatteredPixelDungeon.scene().addToFront(new WndJournalItem(sprite, finalTitle, finalDesc, itemClass));
						}
						return true;
					} else {
						return false;
					}
				}
			};
			if (secondIcon != null){
				gridItem.addSecondIcon(secondIcon);
			}
			if (!seen) {
				gridItem.hardLightBG(2f, 1f, 2f);
			}
			grid.addItem(gridItem);
		}
	}

	private static void addGridEntities(ScrollingGridPane grid, Collection<Class<?>> classes) {
		for (Class<?> entityCls : classes){

			boolean seen = Bestiary.isSeen(entityCls);
			Mob mob = null;
			Image icon = null;
			String title = null;
			String desc = null;

			if (Mob.class.isAssignableFrom(entityCls)) {

				mob = (Mob) Reflection.newInstance(entityCls);

				if (mob instanceof Mimic || mob instanceof Pylon || mob instanceof CrystalSpire) {
					mob.alignment = Char.Alignment.ENEMY;
				}
				if (mob instanceof WandOfWarding.Ward){
					if (mob instanceof WandOfWarding.Ward.WardSentry){
						((WandOfWarding.Ward) mob).upgrade(BigInteger.valueOf(3));
						((WandOfWarding.Ward) mob).upgrade(BigInteger.valueOf(3));
						((WandOfWarding.Ward) mob).upgrade(BigInteger.valueOf(3));
						((WandOfWarding.Ward) mob).upgrade(BigInteger.valueOf(3));
					} else {
						((WandOfWarding.Ward) mob).upgrade(BigInteger.ZERO);
					}
				}

				CharSprite sprite = mob.sprite();
				sprite.idle();

				icon = new Image(sprite);
				if (seen) {
					title = Messages.titleCase(mob.name());
					desc = mob.description();
					if ((Bestiary.encounterCount(entityCls).compareTo(BigInteger.ONE) > 0)){
						if (entityCls == RatKing.class){
							desc += "\n\n" + Messages.get(CatalogTab.class, "barter_count", Bestiary.encounterCount(entityCls));
						} else {
							desc += "\n\n" + Messages.get(CatalogTab.class, "enemy_count", Bestiary.encounterCount(entityCls));
						}
					}
				} else {
					icon.lightness(0f);
					title = "???";
					desc = mob.alignment == Char.Alignment.ENEMY ? Messages.get(CatalogTab.class, "not_seen_enemy") : Messages.get(CatalogTab.class, "not_seen_ally");
				}

				//we have to clip the bounds of the sprite if it's too large
				if (icon.width() >= 17 || icon.height() >= 17) {
					RectF frame = icon.frame();

					float wShrink = frame.width() * (1f - 17f / icon.width());
					if (wShrink > 0) {
						frame.left += wShrink / 2f;
						frame.right -= wShrink / 2f;
					}
					float hShrink = frame.height() * (1f - 17f / icon.height());
					if (hShrink > 0) {
						frame.top += hShrink / 2f;
						frame.bottom -= hShrink / 2f;
					}
					icon.frame(frame);
				}
			} else if (Trap.class.isAssignableFrom(entityCls)){

				Trap trap = (Trap) Reflection.newInstance(entityCls);
				icon = TerrainFeaturesTilemap.getTrapVisual(trap);

				if (seen) {
					title = Messages.titleCase(trap.name());
					desc = trap.desc();
					if ((Bestiary.encounterCount(entityCls).compareTo(BigInteger.ONE) > 0)){
						desc += "\n\n" + Messages.get(CatalogTab.class, "trap_count", Bestiary.encounterCount(entityCls));
					}
				} else {
					icon.lightness(0f);
title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_trap");
				}

			} else if (Plant.class.isAssignableFrom(entityCls)){

				Plant plant = (Plant) Reflection.newInstance(entityCls);
				icon = TerrainFeaturesTilemap.getPlantVisual(plant);

				if (seen) {
					title = Messages.titleCase(plant.name());
					desc = plant.desc();
					if ((Bestiary.encounterCount(entityCls).compareTo(BigInteger.ONE) > 0)){
						desc += "\n\n" + Messages.get(CatalogTab.class, "plant_count", Bestiary.encounterCount(entityCls));
					}
				} else {
					icon.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_plant");
				}

			}

			Mob finalMob = mob;
			String finalTitle = title;
			String finalDesc = desc;
			ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(icon) {
				@Override
				public boolean onClick(float x, float y) {
					if (inside(x, y)) {
						Image image;
						if (seen && finalMob != null){
							image = finalMob.sprite();
						} else {
							image = new Image(icon);
						}

						if (ShatteredPixelDungeon.scene() instanceof GameScene){
							GameScene.show(new WndJournalItem(image, finalTitle, finalDesc));
						} else {
							ShatteredPixelDungeon.scene().addToFront(new WndJournalItem(image, finalTitle, finalDesc));
						}

						return true;
					} else {
						return false;
					}
				}
			};
			if (!seen) {
				gridItem.hardLightBG(2f, 1f, 2f);
			}
			grid.addItem(gridItem);
		}
	};

	private static void addGridDocuments( ScrollingGridPane grid, Document doc ){
		for (String page : doc.pageNames()){

			Image sprite = doc.pageSprite(page);

			boolean seen = doc.isPageFound(page);
			boolean read = doc.isPageRead(page);

			if (!seen){
				sprite.lightness(0f);
			}

			ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(sprite) {
				@Override
				public boolean onClick(float x, float y) {
					if (inside(x, y)) {
						Image sprite = new Image(icon);
						if (seen) {
							if (ShatteredPixelDungeon.scene() instanceof GameScene){
								GameScene.show(new WndStory(sprite, doc.pageTitle(page), doc.pageBody(page)));
							} else {
								ShatteredPixelDungeon.scene().addToFront(new WndStory(sprite, doc.pageTitle(page), doc.pageBody(page)));
							}

							doc.readPage(page);
							hardLightBG(1, 1, 1);
						} else {
							if (ShatteredPixelDungeon.scene() instanceof GameScene){
								GameScene.show(new WndJournalItem(sprite, "???", Messages.get(CatalogTab.class, "not_seen_lore")));
							} else {
								ShatteredPixelDungeon.scene().addToFront(new WndJournalItem(sprite, "???", Messages.get(CatalogTab.class, "not_seen_lore")));
							}

						}
						return true;
					} else {
						return false;
					}
				}
			};

			if (seen){
				BitmapText text = new BitmapText(Integer.toString(doc.pageIdx(page)+1), PixelScene.pixelFont);
				text.measure();
				gridItem.addSecondIcon( text );
				if (!read) {
					gridItem.hardLightBG(1f, 1f, 2f);
				}
			} else {
				gridItem.hardLightBG(2f, 1f, 2f);
			}
			grid.addItem(gridItem);
		}
	}

	public static class BadgesTab extends Component {

		private RedButton btnLocal;
		private RedButton btnGlobal;

		private RenderedTextBlock title;

		private Component badgesLocal;
		private Component badgesGlobal;

		public static boolean global = false;

		@Override
		protected void createChildren() {

			if (Dungeon.hero != null) {
				btnLocal = new RedButton(Messages.get(this, "this_run")) {
					@Override
                    public void onClick() {
						super.onClick();
						global = false;
						updateList();
					}
				};
				btnLocal.icon(Icons.BADGES.get());
				add(btnLocal);

				btnGlobal = new RedButton(Messages.get(this, "overall")) {
					@Override
                    public void onClick() {
						super.onClick();
						global = true;
						updateList();
					}
				};
				btnGlobal.icon(Icons.BADGES.get());
				add(btnGlobal);

				if (Badges.filterReplacedBadges(false).size() <= 8){
					badgesLocal = new BadgesList(false);
				} else {
					badgesLocal = new BadgesGrid(false);
				}
				add( badgesLocal );
			} else {
				title = PixelScene.renderTextBlock(Messages.get(this, "title_main_menu"), 9);
				title.hardlight(Window.TITLE_COLOR);
				add(title);
			}

			badgesGlobal = new BadgesGrid(true);
			add( badgesGlobal );
		}

		@Override
		protected void layout() {
			super.layout();

			if (btnLocal != null) {
				btnLocal.setRect(x, y, width / 2, 18);
				btnGlobal.setRect(x + width / 2, y, width / 2, 18);

				badgesLocal.setRect(x, y + 20, width, height-20);
				badgesGlobal.setRect( x, y + 20, width, height-20);
			} else {
				title.setPos( x + (width - title.width())/2, y + (12-title.height())/2);

				badgesGlobal.setRect( x, y + 14, width, height-14);
			}
		}

		private void updateList(){
			if (btnLocal != null) {
				badgesLocal.visible = badgesLocal.active = !global;
				badgesGlobal.visible = badgesGlobal.active = global;

				btnLocal.textColor(global ? Window.WHITE : Window.TITLE_COLOR);
				btnGlobal.textColor(global ? Window.TITLE_COLOR : Window.WHITE);
			} else {
				badgesGlobal.visible = badgesGlobal.active = true;
			}
		}

	}
	

	public static class WalletTab extends Component {

		private enum Filter { ALL, NONZERO, RUN, PERM, PASS, MOB, MASTERY }

		private enum Sort { NAME, AMOUNT, TYPE }

		private static final int ROW = 20;
		private static final int GAP = 2;
		private static final int BTN = 14;

		private static Filter filter = Filter.ALL;
		private static Sort sort = Sort.NAME;
		private static String query = "";
		private static String cur = "";
		private static boolean moveMode = false;

		public Runnable closer;

		private RedButton filterBtn;
		private RedButton sortBtn;
		private RedButton upBtn;
		private RedButton folderBtn;
		private RedButton moveBtn;
		private RedButton searchBtn;
		private RedButton moreBtn;
		private RenderedTextBlock info;
		private ScrollPane pane;
		private Component content;
		private float listH = 40;

		private final ArrayList<String> rowSubs = new ArrayList<>();
		private final ArrayList<String> rowIds = new ArrayList<>();

		@Override
		protected void createChildren() {
			super.createChildren();
			filterBtn = new RedButton( "", 6 ) {
				@Override
				public void onClick() {
					filter = Filter.values()[( filter.ordinal() + 1 ) % Filter.values().length];
					refresh();
				}
			};
			add( filterBtn );
			sortBtn = new RedButton( "", 6 ) {
				@Override
				public void onClick() {
					sort = Sort.values()[( sort.ordinal() + 1 ) % Sort.values().length];
					refresh();
				}
			};
			add( sortBtn );
			upBtn = new RedButton( Messages.get( WndWallet.class, "up" ), 6 ) {
				@Override
				public void onClick() {
					cur = Folders.parent( cur );
					refresh();
				}
			};
			add( upBtn );
			folderBtn = new RedButton( Messages.get( WndWallet.class, "folders" ), 6 ) {
				@Override
				public void onClick() {
					WndFolderMenu.show( WalletFolders.INSTANCE, cur, new WndFolderMenu.Callback() {
						@Override
						public void onDone( String newCurrent ) {
							cur = newCurrent;
							refresh();
						}
					} );
				}
			};
			add( folderBtn );
			moveBtn = new RedButton( "", 6 ) {
				@Override
				public void onClick() {
					moveMode = !moveMode;
					refresh();
				}
			};
			add( moveBtn );
			searchBtn = new RedButton( "", 6 ) {
				@Override
				public void onClick() {
					search();
				}
			};
			add( searchBtn );
			moreBtn = new RedButton( Messages.get( WndWallet.class, "more" ), 6 ) {
				@Override
				public void onClick() {
					more();
				}
			};
			add( moreBtn );
			info = PixelScene.renderTextBlock( 5 );
			add( info );
			pane = new ScrollPane( new Component() ) {
				@Override
				public void onClick( float px, float py ) {
					if ( px < 0 || py < 0 ) return;
					int index = (int) ( py / ROW );
					if ( index < 0 ) return;
					if ( index < rowSubs.size() ) {
						onFolder( rowSubs.get( index ) );
						return;
					}
					index -= rowSubs.size();
					if ( index < rowIds.size() ) onCurrency( rowIds.get( index ) );
				}
			};
			add( pane );
			content = pane.content();
		}

		@Override
		protected void layout() {
			super.layout();
			if ( filterBtn == null ) return;
			float half = ( width - GAP ) / 2f;
			float third = ( width - 2 * GAP ) / 3f;
			float yy = y;
			filterBtn.setRect( x, yy, half, BTN );
			sortBtn.setRect( x + half + GAP, yy, half, BTN );
			yy += BTN + GAP;
			upBtn.setRect( x, yy, third, BTN );
			folderBtn.setRect( x + third + GAP, yy, third, BTN );
			moveBtn.setRect( x + 2 * ( third + GAP ), yy, third, BTN );
			yy += BTN + GAP;
			info.maxWidth( (int) width );
			info.setPos( x, yy );
			float listTop = yy + 8 + GAP;
			float bottomY = y + height - BTN;
			searchBtn.setRect( x, bottomY, half, BTN );
			moreBtn.setRect( x + half + GAP, bottomY, half, BTN );
			listH = Math.max( ROW * 2, bottomY - GAP - listTop );
			pane.setRect( x, listTop, width, listH );
			dirty = true;
		}

		private float checkTimer = 0f;
		private int lastSig = 0;
		private boolean dirty = true;
		private int renderedFrom = -1;
		private int renderedTo = -1;

		private int signature() {
			int h = 17;
			for (String id : Currencies.ids( true, false )) {
				h = h * 31 + id.hashCode();
				h = h * 31 + Currencies.get( id ).hashCode();
			}
			return h * 31 + ( WalletFolders.INSTANCE.allFolders().hashCode() );
		}

		@Override
		public void update() {
			super.update();
			if ( !visible || !active || content == null ) return;
			if ( dirty ) {
				dirty = false;
				lastSig = signature();
				checkTimer = 0.5f;
				build();
				return;
			}
			renderVisible( false );
			checkTimer -= com.watabou.noosa.Game.elapsed;
			if ( checkTimer > 0 ) return;
			checkTimer = 0.5f;
			if ( signature() != lastSig ) dirty = true;
		}

		private void refresh() {
			dirty = true;
		}

		private boolean flat() {
			return filter != Filter.ALL || !query.isEmpty();
		}

		private static boolean matches( String id ) {
			switch ( filter ) {
				case NONZERO: if ( Currencies.get( id ).signum() <= 0 ) return false; break;
				case RUN: if ( Currencies.isPermanent( id ) ) return false; break;
				case PERM:
					if ( !Currencies.isPermanent( id ) || BattlePassCurrencies.isBattlePass( id ) || MobCurrency.isMob( id ) || TypeMastery.isMastery( id ) ) return false;
					break;
				case PASS: if ( !BattlePassCurrencies.isBattlePass( id ) ) return false; break;
				case MOB: if ( !MobCurrency.isMob( id ) ) return false; break;
				case MASTERY: if ( !TypeMastery.isMastery( id ) ) return false; break;
				default: break;
			}
			if ( !query.isEmpty() && !Currencies.displayName( id ).toLowerCase().contains( query.toLowerCase() ) ) return false;
			return true;
		}

		private static int rank( String id ) {
			if ( !Currencies.isPermanent( id ) ) return 0;
			if ( BattlePassCurrencies.isBattlePass( id ) ) return 2;
			if ( MobCurrency.isMob( id ) ) return 3;
			if ( TypeMastery.isMastery( id ) ) return 4;
			return 1;
		}

		private void build() {
			if ( content == null || pane == null ) return;
			final WalletFolders wf = WalletFolders.INSTANCE;
			ArrayList<String> every = Currencies.ids( true, false );
			if ( !cur.isEmpty() && !Folders.exists( wf.allFolders(), cur ) ) cur = "";
			rowSubs.clear();
			rowIds.clear();
			boolean flat = flat();
			if ( !flat ) rowSubs.addAll( Folders.children( wf.allFolders(), cur ) );
			for (String id : every) {
				if ( !matches( id ) ) continue;
				if ( !flat && !wf.folderOf( id ).equals( cur ) ) continue;
				rowIds.add( id );
			}
			final HashMap<String, String> names = new HashMap<>();
			for (String id : rowIds) names.put( id, Currencies.displayName( id ) );
			final HashMap<String, BigInteger> amounts = new HashMap<>();
			for (String id : rowIds) amounts.put( id, Currencies.get( id ) );
			Collections.sort( rowIds, new Comparator<String>() {
				@Override
				public int compare( String a, String b ) {
					if ( sort == Sort.AMOUNT ) {
						int c = amounts.get( b ).compareTo( amounts.get( a ) );
						if ( c != 0 ) return c;
					} else if ( sort == Sort.TYPE ) {
						int c = rank( a ) - rank( b );
						if ( c != 0 ) return c;
					}
					return names.get( a ).compareToIgnoreCase( names.get( b ) );
				}
			} );

			filterBtn.text( Messages.get( WndWallet.class, "filter_btn", Messages.get( WndWallet.class, "filter_" + filter.name().toLowerCase() ) ) );
			sortBtn.text( Messages.get( WndWallet.class, "sort_btn", Messages.get( WndWallet.class, "sort_" + sort.name().toLowerCase() ) ) );
			moveBtn.text( Messages.get( WndWallet.class, moveMode ? "move_on" : "move_off" ) );
			upBtn.enable( !cur.isEmpty() && !flat );
			folderBtn.enable( !flat );
			moveBtn.enable( !flat );
			searchBtn.text( query.isEmpty() ? Messages.get( WndWallet.class, "search" ) : Messages.get( WndWallet.class, "search_on", query ) );
			info.text( Messages.get( WndWallet.class, "count", rowIds.size(), every.size() ) + ( flat ? "" : "  " + Folders.label( cur ) ) );

			scrollYKeep = content.camera != null ? content.camera.scroll.y : 0;
			rowCount = rowSubs.size() + rowIds.size();
			subCounts.clear();
			for (String sub : rowSubs) subCounts.put( sub, wf.countIn( sub, every ) );
			content.setSize( width, Math.max( ROW, Math.max( 1, rowCount ) * ROW ) );
			pane.setSize( width, listH );
			pane.scrollTo( 0, scrollYKeep );
			renderVisible( true );
		}

		private float scrollYKeep = 0;
		private int rowCount = 0;
		private final java.util.HashMap<String, Integer> subCounts = new java.util.HashMap<>();

		private void renderVisible( boolean force ) {
			if ( content == null || pane == null || width <= 0 ) return;
			float scrollY = content.camera != null ? content.camera.scroll.y : 0;
			int vf = Math.max( 0, (int) ( scrollY / ROW ) );
			int vl = (int) ( ( scrollY + listH ) / ROW );
			if ( !force && renderedFrom >= 0 && vf >= renderedFrom && vl <= renderedTo ) return;
			int from = Math.max( 0, vf - 5 );
			int to = Math.min( rowCount - 1, vl + 5 );
			renderedFrom = from;
			renderedTo = to;
			ListRefresh.clear( content );
			final WalletFolders wf = WalletFolders.INSTANCE;
			if ( rowCount == 0 ) {
				RenderedTextBlock none = PixelScene.renderTextBlock( Messages.get( WndWallet.class, "none" ), 6 );
				none.maxWidth( (int) width );
				none.hardlight( 0x808080 );
				none.setPos( 0, 2 );
				content.add( none );
				return;
			}
			for (int row = from; row <= to; row++) {
				float top = row * ROW;
				if ( row < rowSubs.size() ) {
					String sub = rowSubs.get( row );
					ColorBlock bg = new ColorBlock( width, ROW - 2, moveMode ? 0x99524A1A : 0x99404A52 );
					bg.x = 0;
					bg.y = top;
					content.add( bg );
					Integer n = subCounts.get( sub );
					RenderedTextBlock name = PixelScene.renderTextBlock( "[+] " + Folders.leaf( sub ) + " (" + ( n == null ? 0 : n ) + ")", 7 );
					name.setPos( 3, top + ( ROW - 2 - name.height() ) / 2f );
					content.add( name );
					continue;
				}
				String id = rowIds.get( row - rowSubs.size() );
				int rgb = Currencies.color( id );
				ColorBlock bg = new ColorBlock( width, ROW - 2, moveMode ? 0x99524A1A : 0x9953564D );
				bg.x = 0;
				bg.y = top;
				content.add( bg );
				ColorBlock swatch = new ColorBlock( 3, ROW - 2, 0xFF000000 | rgb );
				swatch.x = 0;
				swatch.y = top;
				content.add( swatch );
				RenderedTextBlock amount = PixelScene.renderTextBlock( Big.fmt( Currencies.get( id ) ), 6 );
				amount.setPos( width - amount.width() - 2, top + ( ROW - 2 - amount.height() ) / 2f );
				content.add( amount );
				RenderedTextBlock name = PixelScene.renderTextBlock( Currencies.displayName( id ), 6 );
				name.hardlight( rgb );
				name.maxWidth( (int) Math.max( 20, width - amount.width() - 12 ) );
				name.setPos( 6, top + 2 );
				content.add( name );
				boolean perm = Currencies.isPermanent( id );
				int tier = RunReward.tierOf( id );
				RenderedTextBlock tag = PixelScene.renderTextBlock( tagFor( id ), 5 );
				tag.hardlight( perm ? ( tier >= 0 ? RunReward.tierColor( tier ) : 0xFFCC44 ) : 0x888888 );
				tag.setPos( 6, top + 11 );
				content.add( tag );
			}
		}

		private String tagFor( String id ) {
			boolean perm = Currencies.isPermanent( id );
			int tier = RunReward.tierOf( id );
			if ( BattlePassCurrencies.isBattlePass( id ) ) return Messages.get( WndWallet.class, "tag_battlepass" );
			if ( MobCurrency.isMob( id ) ) return Messages.get( WndWallet.class, "tag_mob" );
			if ( TypeMastery.isMastery( id ) ) return Messages.get( WndWallet.class, "tag_mastery" );
			if ( !perm ) return Messages.get( WndWallet.class, "tag_run" );
			if ( tier >= 0 ) return Messages.get( WndWallet.class, "tag_permanent_tier", Messages.get( RunReward.class, "tier_" + tier ) );
			return Messages.get( WndWallet.class, "tag_permanent" );
		}

		private void close() {
			if ( closer != null ) closer.run();
		}

		private void onFolder( final String sub ) {
			final WalletFolders wf = WalletFolders.INSTANCE;
			if ( moveMode ) {
				GameScene.show( new WndFolderPick( Messages.get( WndWallet.class, "move_folder" ), wf.allFolders(), Folders.parent( sub ), sub,
						new WndFolderPick.Callback() {
							@Override
							public void onPick( String path ) {
								WndFolderMenu.moveFolder( wf, sub, path, new WndFolderMenu.Callback() {
									@Override
									public void onDone( String newCurrent ) {
										refresh();
									}
								} );
							}
						} ) );
			} else {
				cur = sub;
				refresh();
			}
		}

		private void onCurrency( final String id ) {
			final WalletFolders wf = WalletFolders.INSTANCE;
			if ( moveMode ) {
				GameScene.show( new WndFolderPick( Messages.get( WndWallet.class, "move_currency" ), wf.allFolders(), wf.folderOf( id ), null,
						new WndFolderPick.Callback() {
							@Override
							public void onPick( String path ) {
								wf.assign( id, path );
								refresh();
							}
						} ) );
				return;
			}
			if ( Currencies.isBuiltin( id ) ) return;
			close();
			GameScene.show( new WndCurrencyActions( id, 0 ) );
		}

		private void search() {
			GameScene.show( new WndTextInput( Messages.get( WndWallet.class, "search_title" ), Messages.get( WndWallet.class, "search_body" ),
					query, 40, false, Messages.get( WndWallet.class, "search_ok" ), Messages.get( WndWallet.class, "close" ) ) {
				@Override
				public void onSelect( boolean positive, String text ) {
					if ( !positive ) return;
					query = text == null ? "" : text.trim();
					refresh();
				}
			} );
		}

		private void more() {
			GameScene.show( new WndOptions( Messages.get( WndWallet.class, "more" ), Messages.get( WndWallet.class, "more_body" ),
					Messages.get( WndWallet.class, "log" ), Messages.get( WndWallet.class, "stocks_run" ), Messages.get( WndWallet.class, "stocks_perm" ),
					Messages.get( WndWallet.class, "shop_perm" ), Messages.get( WndWallet.class, "shop_temp" ) ) {
				@Override
				protected void onSelect( int index ) {
					switch ( index ) {
						case 0: close(); GameScene.show( new WndCurrencyLog( null, 0 ) ); break;
						case 1: close(); GameScene.show( new WndStocks( StockMarket.RUN ) ); break;
						case 2: close(); GameScene.show( new WndStocks( StockMarket.PERM ) ); break;
						case 3: close(); GameScene.show( new WndCurrencyShop( CurrencyShop.PERMANENT ) ); break;
						default:
							if ( Dungeon.hero != null ) {
								close();
								GameScene.show( new WndCurrencyShop( CurrencyShop.TEMPORARY ) );
							}
					}
				}
			} );
		}
	}
}
