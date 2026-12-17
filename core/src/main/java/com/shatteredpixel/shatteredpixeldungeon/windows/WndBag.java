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


import com.shatteredpixel.shatteredpixeldungeon.items.bags.BagQol;
import com.shatteredpixel.shatteredpixeldungeon.items.RubyBank;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class WndBag extends WndTabbed {

	//only one bag window can appear at a time
	public static Window INSTANCE;

	protected static final int COLS_P = 5; //6 //7
	protected static final int COLS_L = 13; //7 //10

	protected static int SLOT_WIDTH_P = 20; //17
	protected static int SLOT_WIDTH_L = 18; //16
	protected static int SLOT_HEIGHT_P = 21; //16 //18
	protected static int SLOT_HEIGHT_L = 19; //17
	protected static final int SLOT_MARGIN = 1;

	protected static final int TITLE_HEIGHT = 14;

	protected static final int MAX_PAGE_ROWS_P = 8;
	protected static final int MAX_PAGE_ROWS_L = 4;
	protected static final int NAV_HEIGHT = 16;
	protected static final int NAV_GAP = 2;

	private ItemSelector selector;

	private int nCols;
	private int nRows;
	private int slotWidth;
	private int slotHeight;

	protected int count;
	protected int col;
	protected int row;

	private Bag bag;
	private int page;
	private int totalPages;
	private int itemsPerPage;
	private ArrayList<Item> capacitySlots;

	private RedButton btnPrevPage;
	private RedButton btnNextPage;
	private RenderedTextBlock pageLabel;
	private final ArrayList<Item> shownFresh = new ArrayList<>();

	private static Bag lastBag;

	public WndBag( Bag bag ) {
		this(bag, null, -1);
	}

	public WndBag( Bag bag, ItemSelector selector ) {
		this(bag, selector, -1);
	}

	public WndBag( Bag bag, ItemSelector selector, int page ) {
		super();

		if( INSTANCE != null ){
			INSTANCE.hide();
		}
		INSTANCE = this;

		this.selector = selector;
		this.bag = bag;
		lastBag = bag;

		slotWidth  = PixelScene.landscape() ? SLOT_WIDTH_L  : SLOT_WIDTH_P;
		slotHeight = PixelScene.landscape() ? SLOT_HEIGHT_L : SLOT_HEIGHT_P;
		nCols      = PixelScene.landscape() ? COLS_L : COLS_P;

		capacitySlots = buildAllSlots( bag );
		int slotCount = capacitySlots.size();

		int[] mine = pageLayout( bag, slotCount );
		int rowsPerPage = mine[0];
		totalPages = mine[1];
		itemsPerPage = rowsPerPage * nCols;
		if (page < 0) page = BagQol.page( bag );
		this.page = Math.max( 0, Math.min( page, totalPages - 1 ) );
		BagQol.setPage( bag, this.page );

		int windowRows = rowsPerPage;
		boolean anyPaged = true;
		for (Bag b : Dungeon.hero.belongings.getBags()) {
			if (b == null || b == bag) continue;
			int[] other = pageLayout( b, buildAllSlots( b ).size() );
			windowRows = Math.max( windowRows, other[0] );
		}
		nRows = windowRows;

		int windowWidth = slotWidth * nCols + SLOT_MARGIN * (nCols - 1);
		int windowHeight = TITLE_HEIGHT + slotHeight * nRows + SLOT_MARGIN * (nRows - 1);
		if (anyPaged) {
			windowHeight += NAV_GAP + NAV_HEIGHT;
		}

		if (PixelScene.landscape()){
			while (slotHeight >= 24 && (windowHeight + 20 + chrome.marginTop()) > PixelScene.uiCamera.height){
				slotHeight--;
				windowHeight -= nRows;
			}
		} else {
			while (slotWidth >= 26 && (windowWidth + chrome.marginHor()) > PixelScene.uiCamera.width){
				slotWidth--;
				windowWidth -= nCols;
			}
		}

		placeTitle( bag, windowWidth );
		placeItems( bag );
		placePageNav( windowWidth, windowHeight );
		resize( windowWidth, windowHeight );

		int i = 1;
		ArrayList<Bag> bags = new ArrayList<>(Dungeon.hero.belongings.getBags());
		for (Bag b : bags) {
			if (b != null) {
				BagTab tab = new BagTab( b, i++ );
				add( tab );
				tab.select( b == bag );
			}
		}
		layoutTabs();
	}

	private int[] pageLayout( Bag b, int slotCount ) {
		int maxPageRows = PixelScene.landscape() ? MAX_PAGE_ROWS_L : MAX_PAGE_ROWS_P;
		int availHeight = (int)PixelScene.uiCamera.height - chrome.marginTop() - tabHeight() - 4
				- TITLE_HEIGHT - NAV_GAP - NAV_HEIGHT;
		int fitRows = (availHeight + SLOT_MARGIN) / (slotHeight + SLOT_MARGIN);
		maxPageRows = Math.max( 1, Math.min( maxPageRows, fitRows ) );

		int totalRows = Math.max( 1, (int)Math.ceil( slotCount / (float)nCols ) );
		int pages = Math.max( 1, (int)Math.ceil( totalRows / (float)maxPageRows ) );
		int rows = (int)Math.ceil( totalRows / (float)pages );
		return new int[]{ rows, pages };
	}

	public static WndBag lastBag( ItemSelector selector ) {
		if (lastBag != null && Dungeon.hero.belongings.backpack.contains( lastBag )) {
			return new WndBag( lastBag, selector );
		} else {
			return new WndBag( Dungeon.hero.belongings.backpack, selector );
		}
	}

	public static WndBag getBag( ItemSelector selector ) {
		if (selector.preferredBag() == Belongings.Backpack.class){
			return new WndBag( Dungeon.hero.belongings.backpack, selector );
		} else if (selector.preferredBag() != null){
			Bag bag = Dungeon.hero.belongings.getItem( selector.preferredBag() );
			if (bag != null) return new WndBag( bag, selector );
				//if a specific preferred bag isn't present, then the relevant items will be in backpack
			else return new WndBag( Dungeon.hero.belongings.backpack, selector );
		}
		return lastBag( selector );
	}

	protected void placeTitle( Bag bag, int width ){
		Image goldIcon = Icons.get(Icons.COIN_SML);
		goldIcon.x = width - goldIcon.width();
		goldIcon.y = 0;
		PixelScene.align(goldIcon);
		add(goldIcon);

		BitmapText goldAmt = new BitmapText(Big.fmt(Dungeon.gold), PixelScene.pixelFont);
		goldAmt.hardlight(TITLE_COLOR);
		goldAmt.measure();
		goldAmt.x = goldIcon.x - goldAmt.width() - 1;
		goldAmt.y = goldIcon.y;
		PixelScene.align(goldAmt);
		add(goldAmt);

		Image energyIcon = Icons.get(Icons.ENERGY_SML);
		energyIcon.x = goldAmt.x - energyIcon.width() - 3;
		energyIcon.y = 0;
		PixelScene.align(energyIcon);
		add(energyIcon);

		BitmapText energyAmt = new BitmapText(Big.fmt(Dungeon.energy), PixelScene.pixelFont);
		energyAmt.hardlight(0x44CCFF);
		energyAmt.measure();
		energyAmt.x = energyIcon.x - energyAmt.width() - 1;
		energyAmt.y = 0;
		PixelScene.align(energyAmt);
		add(energyAmt);

		float titleWidth = energyAmt.x;

		if (RubyBank.get().signum() > 0) {
			Image rubyIcon = Icons.get(Icons.RUBY_SML);
			rubyIcon.x = width - rubyIcon.width();
			rubyIcon.y = goldIcon.height();
			PixelScene.align(rubyIcon);
			add(rubyIcon);

			BitmapText rubyAmt = new BitmapText(Big.fmt(RubyBank.get()), PixelScene.pixelFont);
			rubyAmt.hardlight(0xFF4466);
			rubyAmt.measure();
			rubyAmt.x = rubyIcon.x - rubyAmt.width() - 1;
			rubyAmt.y = rubyIcon.y;
			PixelScene.align(rubyAmt);
			add(rubyAmt);

			titleWidth = Math.min(titleWidth, rubyAmt.x);
		}

		String title = selector != null ? selector.textPrompt() : null;
		RenderedTextBlock txtTitle = PixelScene.renderTextBlock(
				title != null ? Messages.titleCase(title) : Messages.titleCase( bag.name() ) + (BagQol.active() ? " *" : ""), 8 );
		txtTitle.hardlight( TITLE_COLOR );
		txtTitle.maxWidth( (int)titleWidth - 2 );
		txtTitle.setPos( 1, (TITLE_HEIGHT - txtTitle.height()) / 2f - 1 );
		PixelScene.align(txtTitle);
		add( txtTitle );
	}

	private ArrayList<Item> buildAllSlots( Bag container ) {
		ArrayList<Item> slots = new ArrayList<>();
		Belongings stuff = Dungeon.hero.belongings;
		boolean filtering = BagQol.active();

		if (!filtering) {
			slots.add( stuff.weapon != null ? stuff.weapon : new Placeholder( ItemSpriteSheet.WEAPON_HOLDER ) );
			slots.add( stuff.armor != null ? stuff.armor : new Placeholder( ItemSpriteSheet.ARMOR_HOLDER ) );

			if (container.getClass() == EquipmentBag.class) {
				for (int i = 0; i < stuff.artifactSlots(); i++) {
					slots.add( stuff.artifacts.size() > i ? stuff.artifacts.get(i) : new Placeholder( ItemSpriteSheet.ARTIFACT_HOLDER ) );
				}
				for (int i = 0; i < stuff.miscSlots(); i++) {
					slots.add( stuff.miscs.size() > i ? stuff.miscs.get(i) : new Placeholder( ItemSpriteSheet.SOMETHING ) );
				}
				for (int i = 0; i < stuff.ringSlots(); i++) {
					slots.add( stuff.rings.size() > i ? stuff.rings.get(i) : new Placeholder( ItemSpriteSheet.RING_HOLDER ) );
				}
			}

			if (container != stuff.backpack && container.getClass() != EquipmentBag.class) {
				slots.add( container );
			} else if (container == stuff.backpack && stuff.secondWep != null) {
				slots.add( stuff.secondWep );
			}
		}

		ArrayList<Item> pinnedHere = new ArrayList<>();
		ArrayList<Item> others = new ArrayList<>();
		int used = 0;
		for (Item item : container.items.toArray(new Item[0])) {
			used++;
			if (!(item instanceof Bag)) {
				if (filtering && !BagQol.matches( item )) continue;
				if (isPinned(item)) pinnedHere.add(item);
				else others.add(item);
			}
		}
		slots.addAll( pinnedHere );
		slots.addAll( others );

		if (!filtering) {
			int free = BagQol.cap( container ) - used;
			for (int i = 0; i < free; i++) slots.add( null );
		}

		return slots;
	}

	protected void placeItems( Bag container ) {
		int from = page * itemsPerPage;
		int to = Math.min( from + itemsPerPage, capacitySlots.size() );

		for (int i = from; i < to; i++) {
			placeItem( capacitySlots.get(i) );
		}
	}

	private void placePageNav( int windowWidth, int windowHeight ) {
		float navY = windowHeight - NAV_HEIGHT;

		btnPrevPage = new RedButton( "<" ) {
			@Override
            public void onClick() {
				switchToPage( page - 1 );
			}
		};
		btnPrevPage.setRect( 0, navY, 24, NAV_HEIGHT );
		btnPrevPage.enable( page > 0 );
		add( btnPrevPage );

		btnNextPage = new RedButton( ">" ) {
			@Override
            public void onClick() {
				switchToPage( page + 1 );
			}
		};
		btnNextPage.setRect( windowWidth - 24, navY, 24, NAV_HEIGHT );
		btnNextPage.enable( page < totalPages - 1 );
		add( btnNextPage );

		RedButton btnTools = new RedButton( Messages.get( WndBag.class, "tools" ), 7 ) {
			@Override
			public void onClick() {
				GameScene.show( new WndBagTools( bag, selector ) );
			}
		};
		btnTools.setRect( 26, navY, 30, NAV_HEIGHT );
		add( btnTools );

		pageLabel = PixelScene.renderTextBlock( (page + 1) + "/" + totalPages, 8 );
		pageLabel.hardlight( TITLE_COLOR );
		pageLabel.setPos(
				(windowWidth - 24 + 56 - pageLabel.width()) / 2f,
				navY + (NAV_HEIGHT - pageLabel.height()) / 2f
		);
		PixelScene.align( pageLabel );
		add( pageLabel );
	}

	public static void reopen( Bag bag, ItemSelector selector ) {
		Window w = new WndBag( bag, selector, -1 );
		if (Game.scene() instanceof GameScene){
			GameScene.show(w);
		} else {
			Game.scene().addToFront(w);
		}
	}

	private void switchToPage( int newPage ) {
		BagQol.setPage( bag, newPage );
		hide();
		Window w = new WndBag( bag, selector, newPage );
		if (Game.scene() instanceof GameScene){
			GameScene.show(w);
		} else {
			Game.scene().addToFront(w);
		}
	}


	private static boolean isPinned(Item item) {
		return item != null && item.pinned;
	}

	private static void pinItem(Item item) {
		if (item == null) return;
		if (!item.pinned) {
			item.pinned = true;
		}
	}

	private static void unpinItem(Item item) {
		if (item == null) return;
		item.pinned = false;
	}

	static void togglePin(Item item) {
		if (item == null) return;
		if (isPinned(item)) unpinItem(item);
		else pinItem(item);
	}

	protected void placeItem( final Item item ) {
		count++;
		if (item == bag) {
			count--; //the container itself isn't counted as it is occupated and reserved for it
		}

		int x = col * (slotWidth + SLOT_MARGIN);
		int y = TITLE_HEIGHT + row * (slotHeight + SLOT_MARGIN);

		InventorySlot slot = new InventorySlot( item ){
			@Override
            public void onClick() {
				if (lastBag != item && !lastBag.contains(item) && !item.isEquipped(Dungeon.hero)){
					hide();
				} else if (selector != null) {
					if (selector.hideAfterSelecting()){
						hide();
					}
					selector.onSelect( item );
				} else {
					Game.scene().addToFront(new WndUseItem( WndBag.this, item ) );
				}
			}

			@Override
			protected void onRightClick() {
				if (lastBag != item && !lastBag.contains(item) && !item.isEquipped(Dungeon.hero)){
					hide();
				} else if (selector != null) {
					if (selector.hideAfterSelecting()){
						hide();
					}
					selector.onSelect( item );
				} else {
					// Build a custom right-click menu so we can add a Pin/Unpin option
					final ArrayList<String> actionIds = new ArrayList<>();
					final ArrayList<String> optionLabels = new ArrayList<>();

					ArrayList<String> actions = item.actions(Dungeon.hero);
					for (String act : actions) {
						actionIds.add(act);
						optionLabels.add(item.actionName(act, Dungeon.hero));
					}

					// add pin/unpin as the last option
					final String pinId = "PIN_TOGGLE";
					actionIds.add(pinId);
					optionLabels.add(isPinned(item) ? "Unpin" : "Pin");

					// Create the menu using display labels (we will handle execution ourselves)
					RightClickMenu r = new RightClickMenu(new ItemSprite(item),
							Messages.titleCase(item.name()),
							optionLabels.toArray(new String[0])) {
						@Override
						public void onSelect(int index) {
							String id = actionIds.get(index);
							if (pinId.equals(id)) {
								// Toggle pin and refresh bag view - go to first page so pinned items are visible
								togglePin(item);
								// Re-open bag on first page to show pinned items at front
								WndBag.this.hide();
								Window w = new WndBag(bag, selector, 0);
								if (Game.scene() instanceof GameScene){
									GameScene.show(w);
								} else {
									Game.scene().addToFront(w);
								}
                            } else {
								// execute the underlying item action
								item.execute(Dungeon.hero, id);

								// replicate the behavior in original RightClickMenu:
								if (id.equals(item.defaultAction()) && item.usesTargeting){
									InventoryPane.useTargeting();
								}
							}
						}
					};

					parent.addToFront(r);
					r.camera = camera();
					PointF mousePos = PointerEvent.currentHoverPos();
					mousePos = camera.screenToCamera((int)mousePos.x, (int)mousePos.y);
					r.setPos(mousePos.x-3, mousePos.y-3);
				}
			}

			@Override
			protected boolean onLongClick() {
				if (selector == null && item.defaultAction() != null) {
					hide();
					QuickSlotButton.set( item );
					return true;
				} else if (selector != null) {
					Game.scene().addToFront(new WndInfoItem(item));
					return true;
				} else {
					return false;
				}
			}
		};
		slot.setRect( x, y, slotWidth, slotHeight );
		add(slot);

		if (item != null && !(item instanceof Placeholder)) {
			if (item.locked) {
				int orange = 0xFFFF8800;
				ColorBlock top = new ColorBlock( slotWidth, 1, orange );
				top.x = x;
				top.y = y;
				add( top );
				ColorBlock bottom = new ColorBlock( slotWidth, 1, orange );
				bottom.x = x;
				bottom.y = y + slotHeight - 1;
				add( bottom );
				ColorBlock left = new ColorBlock( 1, slotHeight, orange );
				left.x = x;
				left.y = y;
				add( left );
				ColorBlock right = new ColorBlock( 1, slotHeight, orange );
				right.x = x + slotWidth - 1;
				right.y = y;
				add( right );
			}
			if (item.fresh) {
				shownFresh.add( item );
				add( new FreshGlow( x, y, slotWidth, slotHeight ) );
			}
		}

		if (item == null || (selector != null && !selector.itemSelectable(item))){
			slot.enable(false);
		}

		if (++col >= nCols) {
			col = 0;
			row++;
		}
	}

	@Override
	public boolean onSignal(KeyEvent event) {
		if (event.pressed && KeyBindings.getActionForKey( event ) == SPDAction.INVENTORY) {
			onBackPressed();
			return true;
		} else {
			return super.onSignal(event);
		}
	}

	@Override
	public void onBackPressed() {
		if (selector != null) {
			selector.onSelect( null );
		}
		super.onBackPressed();
	}

	@Override
	protected void onClick( Tab tab ) {
		hide();
		//switching tabs resets pagination to the first page of the new bag
		Window w = new WndBag(((BagTab) tab).bag, selector, -1);
		if (Game.scene() instanceof GameScene){
			GameScene.show(w);
		} else {
			Game.scene().addToFront(w);
		}
	}

	@Override
	public void hide() {
		for (Item i : shownFresh) i.fresh = false;
		shownFresh.clear();
		super.hide();
		if (INSTANCE == this){
			INSTANCE = null;
		}
	}

	@Override
	protected int tabHeight() {
		return 20;
	}

	private Image icon( Bag bag ) {
		if (bag instanceof EquipmentBag) {
			return Icons.get( Icons.TALENT);
		} else if (bag instanceof VelvetPouch) {
			return Icons.get( Icons.SEED_POUCH );
		} else if (bag instanceof ScrollHolder) {
			return Icons.get( Icons.SCROLL_HOLDER );
		} else if (bag instanceof MagicalHolster) {
			return Icons.get( Icons.WAND_HOLSTER );
		} else if (bag instanceof PotionBandolier) {
			return Icons.get( Icons.POTION_BANDOLIER );
		} else if (bag instanceof CheeseCheest) {
			return Icons.get( Icons.CHEESY_CHEEST );
		} else if (bag instanceof SackOfHolding) {
			return Icons.get( Icons.BACKPACK );
		} else {
			return Icons.get( Icons.BACKPACK );
		}
	}

	private class BagTab extends IconTab {

		private Bag bag;
		private int index;

		public BagTab( Bag bag, int index ) {
			super( icon(bag) );
			this.bag = bag;
			this.index = index;
		}

		@Override
		public GameAction keyAction() {
			switch (index){
				case 1: default:
					return SPDAction.BAG_1;
				case 2:
					return SPDAction.BAG_2;
				case 3:
					return SPDAction.BAG_3;
				case 4:
					return SPDAction.BAG_4;
				case 5:
					return SPDAction.BAG_5;
			}
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(bag.name());
		}
	}

	private static class FreshGlow extends Component {

		private final ColorBlock[] edges = new ColorBlock[4];
		private float time = 0;

		FreshGlow( float x, float y, float w, float h ) {
			super();
			edges[0] = new ColorBlock( w, 1, 0xFFFFD040 );
			edges[1] = new ColorBlock( w, 1, 0xFFFFD040 );
			edges[2] = new ColorBlock( 1, h, 0xFFFFD040 );
			edges[3] = new ColorBlock( 1, h, 0xFFFFD040 );
			edges[0].x = x;     edges[0].y = y;
			edges[1].x = x;     edges[1].y = y + h - 1;
			edges[2].x = x;     edges[2].y = y;
			edges[3].x = x + w - 1; edges[3].y = y;
			for (com.watabou.noosa.ColorBlock e : edges) add( e );
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			float a = 0.45f + 0.45f * (float)Math.abs( Math.sin( time * 3f ) );
			for (ColorBlock e : edges) e.alpha( a );
		}
	}

	public static class Placeholder extends Item {

		public Placeholder(int image ) {
			this.image = image;
		}

		@Override
		public String name() {
			return null;
		}

		@Override
		public boolean isIdentified() {
			return true;
		}

		@Override
		public boolean isEquipped( Hero hero ) {
			return true;
		}
	}

	public abstract static class ItemSelector {
		public abstract String textPrompt();

		public Class<?extends Bag> preferredBag(){
			return null; //defaults to last bag opened
		}

		public boolean hideAfterSelecting(){
			return true; //defaults to hiding the window when an item is picked
		}

		public abstract boolean itemSelectable( Item item );

		public abstract void onSelect( Item item );
	}
}