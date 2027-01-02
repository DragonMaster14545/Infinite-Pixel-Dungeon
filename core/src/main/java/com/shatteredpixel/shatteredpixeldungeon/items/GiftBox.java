package com.shatteredpixel.shatteredpixeldungeon.items;

import java.math.BigInteger;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Base64Coder;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.cards.CustomCards;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.VaultLink;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndCurrencyPick;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.FileUtils;
import com.watabou.utils.PlatformSupport;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.UUID;

public class GiftBox extends ShulkerBox {

	public static final String AC_SHARE = "SHARE";
	public static final String AC_CURRENCY = "CURRENCY";
	private static final String PACK = "giftpack_";

	private static final String MAGIC = "InfPD";
	private static final String CLIP = "InfPD:";
	private static final String FILE = "gift_redeemed.dat";
	private static final String KEY = "ids";
	private static final int NONCE = 8;
	private static final int MAC = 32;

	public static final long POINTS_PER_RUBY = 20;

	private String giftId = newGiftId();
	private GiftPack pack = new GiftPack();


	public BigInteger rubyCost() {
		BigInteger points = BigInteger.ZERO;
		for (Item i : contents) {
			BigInteger lvl = i.level().max( BigInteger.ZERO );
			points = points.add( i.quantity().multiply( lvl.add( BigInteger.ONE ) ) );
		}
		if (points.signum() <= 0) return BigInteger.ZERO;
		BigInteger per = BigInteger.valueOf( POINTS_PER_RUBY );
		return points.add( per ).subtract( BigInteger.ONE ).divide( per ).max( BigInteger.ONE );
	}

	private static String newGiftId() {
		return Long.toHexString( UUID.randomUUID().getMostSignificantBits() ) + Long.toHexString( UUID.randomUUID().getLeastSignificantBits() );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_CURRENCY );
		if (hero.belongings.backpack.contains( this )) actions.add( AC_SHARE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_SHARE )) {
			share( hero );
			return;
		}
		if (action.equals( AC_CURRENCY )) {
			currencyMenu();
			return;
		}
		super.execute( hero, action );
	}

	@Override
	public BigInteger capacity() {
		return BigInteger.valueOf( BASE_CAPACITY );
	}

	@Override
	public BigInteger maxQuantity() {
		return BigInteger.TEN.pow( 1000 );
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing( color );
	}

	@Override
	public BigInteger maxItemLevel() {
		return BigInteger.TEN.pow( 1000 );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public Item upgrade() {
		return this;
	}

	@Override
	public Item upgrade( BigInteger n ) {
		return this;
	}

	@Override
	public BigInteger value() {
		return BigInteger.ZERO;
	}

    @Override
	public Item duplicate() {
		GiftBox dupe = (GiftBox) super.duplicate();
		if (dupe != null) {
			dupe.giftId = newGiftId();
			dupe.pack = new GiftPack();
		}
		return dupe;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "gift_id", giftId );
		bundle.put( "gifted", boxGifted );
		pack.store( bundle, PACK );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( "gift_id" )) giftId = bundle.getString( "gift_id" );
		if (bundle.contains( "gifted" )) boxGifted = bundle.getBoolean( "gifted" );
		pack.restore( bundle, PACK );
	}

	public static boolean isEquipment( Item item ) {
		return item instanceof Weapon || item instanceof Armor || item instanceof Wand
				|| item instanceof Ring || item instanceof Artifact;
	}

	private static byte[] digest( byte[]... parts ) {
		try {
			MessageDigest md = MessageDigest.getInstance( "SHA-256" );
			for (byte[] p : parts) md.update( p );
			return md.digest();
		} catch (java.security.NoSuchAlgorithmException e) {
			throw new RuntimeException( e );
		}
	}

	private static byte[] key( String label ) {
		return ( "infinitepd:" + label ).getBytes( StandardCharsets.UTF_8 );
	}

	private static byte[] xor( byte[] data, byte[] nonce ) {
		byte[] out = new byte[data.length];
		byte[] k = key( "enc" );
		int pos = 0;
		int counter = 0;
		while (pos < data.length) {
			byte[] block = digest( k, nonce, new byte[]{ (byte) ( counter >>> 24 ), (byte) ( counter >>> 16 ), (byte) ( counter >>> 8 ), (byte) counter } );
			counter++;
			for (int i = 0; i < block.length && pos < data.length; i++, pos++) {
				out[pos] = (byte) ( data[pos] ^ block[i] );
			}
		}
		return out;
	}

	private static byte[] mac( byte[] nonce, byte[] cipher ) {
		byte[] k = key( "mac" );
		return digest( k, nonce, cipher, k );
	}

	private static String seal( String plain ) {
		byte[] nonce = new byte[NONCE];
		new SecureRandom().nextBytes( nonce );
		byte[] cipher = xor( plain.getBytes( StandardCharsets.UTF_8 ), nonce );
		byte[] tag = mac( nonce, cipher );
		byte[] out = new byte[NONCE + cipher.length + MAC];
		System.arraycopy( nonce, 0, out, 0, NONCE );
		System.arraycopy( cipher, 0, out, NONCE, cipher.length );
		System.arraycopy( tag, 0, out, NONCE + cipher.length, MAC );
		return CLIP + new String( Base64Coder.encode( out ) );
	}

	private static String open( String text ) throws IOException {
		if (text == null) throw new IOException();
		String t = text.trim();
		if (!t.startsWith( CLIP )) throw new IOException();
		byte[] raw;
		try {
			raw = Base64Coder.decode( t.substring( CLIP.length() ) );
		} catch (RuntimeException e) {
			throw new IOException( e );
		}
		if (raw.length < NONCE + MAC + 1) throw new IOException();
		byte[] nonce = new byte[NONCE];
		byte[] tag = new byte[MAC];
		byte[] cipher = new byte[raw.length - NONCE - MAC];
		System.arraycopy( raw, 0, nonce, 0, NONCE );
		System.arraycopy( raw, NONCE, cipher, 0, cipher.length );
		System.arraycopy( raw, NONCE + cipher.length, tag, 0, MAC );
		if (!MessageDigest.isEqual( tag, mac( nonce, cipher ) )) throw new IOException();
		return new String( xor( cipher, nonce ), StandardCharsets.UTF_8 );
	}

	private String encode() {
		for (Item i : contents) {
			if (isEquipment( i )) i.gifted = true;
		}
		Bundle b = new Bundle();
		b.put( "custom_name", customName );
		b.put( "boxGifted", boxGifted );
		b.put( "magic", MAGIC );
		b.put( "id", giftId );
		b.put( "items", contents );
		b.put( "boxid", boxId );
		b.put( "custom_color", customColor );
		b.put( "color", color );
		pack.store( b, PACK );
		ByteArrayOutputStream out = new ByteArrayOutputStream();
        Bundle.write( b, out, false );
        return seal( new String( out.toByteArray(), StandardCharsets.UTF_8 ) );
	}

	private void destroy( Hero hero ) {
		for (Item i : new ArrayList<>( contents )) Dungeon.quickslot.clearItem( i );
		contents.clear();
		pack.clear();
		pinned = 0;
		Bag owner = ownerOf( hero.belongings.backpack );
		if (owner != null) detachAll( owner );
		updateQuickslot();
	}

	private Bag ownerOf( Bag bag ) {
		for (Item i : bag.items) {
			if (i == this) return bag;
			if (i instanceof Bag) {
				Bag found = ownerOf( (Bag) i );
				if (found != null) return found;
			}
		}
		return null;
	}

	private void share( final Hero hero ) {
		if (DeviceCompat.isDebug()) {
			GLog.i( Messages.get( GiftBox.class, "debug_build" ) );
			return;
		}
		if (boxGifted) {
			GLog.i( "This box is already redeemed, why do you want sharing it again?" );
			return;
		}
		if (contents.isEmpty() && pack.isEmpty()) {
			GLog.i( Messages.get( GiftBox.class, "share_empty" ) );
			return;
		}
		final BigInteger cost = rubyCost();
		if (RubyBank.get().compareTo( cost ) < 0) {
			GLog.w( Messages.get( GiftBox.class, "share_poor", Big.fmt( cost ), Big.fmt( RubyBank.get() ) ) );
			return;
		}
		final boolean picker = Game.platform.supportsFilePicker();
		ArrayList<String> opts = new ArrayList<>();
		if (picker) opts.add( Messages.get( GiftBox.class, "share_file" ) );
		opts.add( Messages.get( GiftBox.class, "share_clip" ) );
		opts.add( Messages.get( GiftBox.class, "share_cancel" ) );
		final GiftBox self = this;
		GameScene.show( new WndOptions( Messages.get( GiftBox.class, "share_title" ),
				Messages.get( GiftBox.class, "share_body" ) + "\n\n"
						+ Messages.get( GiftBox.class, "share_cost", Big.fmt( cost ), Big.fmt( RubyBank.get() ) ),
				opts.toArray( new String[0] ) ) {
			@Override
			protected void onSelect( int index ) {
				int fileIdx = picker ? 0 : -1;
				int clipIdx = picker ? 1 : 0;
				if (index != fileIdx && index != clipIdx) return;
				final String data = self.encode();
				if (data == null) {
					boxGifted = false;
					GLog.n( Messages.get( GiftBox.class, "share_failed" ) );
					return;
				}
				if (!RubyBank.spend( cost )) {
					boxGifted = false;
					GLog.w( Messages.get( GiftBox.class, "share_poor", Big.fmt( cost ), Big.fmt( RubyBank.get() ) ) );
					return;
				}
				if (index == fileIdx) {
					Game.platform.saveFileWithPicker( "gift_" + System.currentTimeMillis() + ".ipdgift",
							data.getBytes( StandardCharsets.UTF_8 ),
							new PlatformSupport.FilePickerCallback() {
								@Override
								public void onComplete( boolean success ) {
									if (success) {
										self.destroy( hero );
										GLog.p( Messages.get( GiftBox.class, "shared_file" ) );
									} else {
										RubyBank.add( cost );
										boxGifted = false;
										GLog.w( Messages.get( GiftBox.class, "share_kept" ) );
									}
								}
							} );
				} else {
					try {
						Gdx.app.getClipboard().setContents( data );
					} catch (Throwable t) {
						RubyBank.add( cost );
						boxGifted = false;
						GLog.n( Messages.get( GiftBox.class, "share_failed" ) );
						return;
					}
					self.destroy( hero );
					GLog.p( Messages.get( GiftBox.class, "shared_clip" ) );
				}
			}
		} );
	}

	private static synchronized boolean used( String id ) {
		try {
			Bundle b = FileUtils.bundleFromFile( FILE );
			String all = b.getString( KEY );
			for (String s : all.split( "," )) if (s.equals( id )) return true;
		} catch (IOException | RuntimeException ignored) {
		}
		return false;
	}

	private static synchronized void markUsed( String id ) {
		String all = "";
		try {
			all = FileUtils.bundleFromFile( FILE ).getString( KEY );
		} catch (IOException | RuntimeException ignored) {
		}
		Bundle b = new Bundle();
		b.put( KEY, all.isEmpty() ? id : all + "," + id );
		try {
			FileUtils.bundleToFile( FILE, b );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	public static void redeem( final VaultLink link, final Runnable after ) {
		final boolean picker = Game.platform.supportsFilePicker();
		ArrayList<String> opts = new ArrayList<>();
		if (picker) opts.add( Messages.get( GiftBox.class, "redeem_file" ) );
		opts.add( Messages.get( GiftBox.class, "redeem_clip" ) );
		opts.add( Messages.get( GiftBox.class, "redeem_cancel" ) );
		GameScene.show( new WndOptions( Messages.get( GiftBox.class, "redeem_title" ),
				Messages.get( GiftBox.class, "redeem_body" ),
				opts.toArray( new String[0] ) ) {
			@Override
			protected void onSelect( int index ) {
				int fileIdx = picker ? 0 : -1;
				int clipIdx = picker ? 1 : 0;
				if (index == fileIdx) {
					Game.platform.openFileWithPicker( new PlatformSupport.FileOpenCallback() {
						@Override
						public void onFileSelected( byte[] data ) {
							if (data == null) return;
							redeemText( link, new String( data, StandardCharsets.UTF_8 ), after );
						}
					} );
				} else if (index == clipIdx) {
					String text = null;
					try {
						text = Gdx.app.getClipboard().getContents();
					} catch (Throwable ignored) {
					}
					if (text == null || !text.trim().startsWith( CLIP )) {
						GLog.w( Messages.get( GiftBox.class, "redeem_bad" ) );
						return;
					}
					redeemText( link, text, after );
				}
			}
		} );
	}

	private static void redeemText( VaultLink link, String text, Runnable after ) {
		GiftBox box = new GiftBox();
		String id;
		String[] cardLines = new String[0];
		try {
			Bundle b = Bundle.read( new ByteArrayInputStream( open( text ).getBytes( StandardCharsets.UTF_8 ) ) );
			if (!MAGIC.equals( b.getString( "magic" ) )) throw new IOException();
			id = b.getString( "id" );
			box.giftId = b.getString( "id" );
			box.customName = b.getString("custom_name");
			box.boxId = b.getLong("boxid");
			box.customColor = b.getBoolean("custom_color");
			box.color = b.getInt("color");
			box.boxGifted = true;
			box.pack.restore( b, PACK );
			if (b.contains( "cards" )) {
				String[] got = b.getStringArray( "cards" );
				if (got != null) cardLines = got;
			}
			if (id == null || id.isEmpty()) throw new IOException();
			if (b.contains( "items" )) {
				for (Bundlable x : b.getCollection( "items" ) ) {
					if (x instanceof Item && !( x instanceof Bag ) && !( x instanceof ShulkerBox )) {
						if (box.contents.size() >= BASE_CAPACITY) break;
						if (isEquipment( (Item) x )) ( (Item) x ).gifted = true;
						box.add( (Item) x );
					}
				}
			}
		} catch (IOException | RuntimeException e) {
			GLog.w( Messages.get( GiftBox.class, "redeem_bad" ) );
			return;
		}
		boolean hasBox = !box.contents.isEmpty() || !box.pack.isEmpty();
		if (!hasBox && cardLines.length == 0) {
			GLog.w( Messages.get( GiftBox.class, "redeem_bad" ) );
			return;
		}
		if (used( id )) {
			GLog.w( Messages.get( GiftBox.class, "redeem_used" ) );
			return;
		}
		if (hasBox) {
			if (BigInteger.valueOf( VaultStore.boxes().size() ).compareTo( link.slots() ) >= 0) {
				GLog.w( Messages.get( GiftBox.class, "redeem_no_room" ) );
				return;
			}
			VaultStore.boxes().add( box );
			if (!VaultStore.save()) {
				VaultStore.boxes().remove( box );
				GLog.n( Messages.get( GiftBox.class, "redeem_failed" ) );
				return;
			}
		}
		int cardCount = cardLines.length > 0 ? CustomCards.importDefs( cardLines ) : 0;
		markUsed( id );
		if (hasBox) {
			VaultStore.log( VaultStore.LOG_TRANSFER_IN, box.name() );
			VaultStore.sync();
			GLog.p( Messages.get( GiftBox.class, "redeem_done", box.contents.size() ) );
		}
		if (cardCount > 0) GLog.p( Messages.get( GiftBox.class, "redeem_cards", cardCount ) );
		if (after != null) after.run();
	}

	private void currencyMenu() {
		final GiftBox self = this;
		if (boxGifted) {
			if (pack.isEmpty()) {
				GLog.i( Messages.get( GiftBox.class, "currency_none" ) );
				return;
			}
			GameScene.show( new WndOptions( Messages.get( GiftBox.class, "currency_title" ),
					Messages.get( GiftBox.class, "currency_body_claim" ) + "\n\n" + pack.summary(),
					Messages.get( GiftBox.class, "currency_claim" ),
					Messages.get( GiftBox.class, "currency_close" ) ) {
				@Override
				protected void onSelect( int index ) {
					if (index != 0) return;
					int n = self.pack.claimAll();
					GLog.p( Messages.get( GiftBox.class, "currency_claimed", n ) );
					if (!self.pack.isEmpty()) GLog.w( Messages.get( GiftBox.class, "currency_left" ) );
				}
			} );
			return;
		}
		String body = Messages.get( GiftBox.class, "currency_body_edit" );
		if (!pack.isEmpty()) body += "\n\n" + pack.summary();
		GameScene.show( new WndOptions( Messages.get( GiftBox.class, "currency_title" ), body,
				Messages.get( GiftBox.class, "currency_add" ),
				Messages.get( GiftBox.class, "currency_return" ),
				Messages.get( GiftBox.class, "currency_close" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) {
					self.pickCurrency();
				} else if (index == 1) {
					if (self.pack.isEmpty()) return;
					self.pack.returnAll();
					GLog.i( Messages.get( GiftBox.class, "currency_returned" ) );
				}
			}
		} );
	}

	private void pickCurrency() {
		final GiftBox self = this;
		ArrayList<WndCurrencyPick.Option> options = new ArrayList<>();
		for (String id : Currencies.ids( true, false )) {
			WndCurrencyPick.Option o = new WndCurrencyPick.Option();
			o.id = id;
			o.color = Currencies.color( id );
			o.enabled = true;
			o.label = Messages.get( GiftBox.class, "pick_row", Currencies.displayName( id ),
					Big.fmt( Currencies.get( id ) ), Big.fmt( pack.amountOf( id ) ) );
			options.add( o );
		}
		GameScene.show( new WndCurrencyPick( Messages.get( GiftBox.class, "pick_title" ),
				Messages.get( GiftBox.class, "pick_body" ), options, new WndCurrencyPick.Picker() {
			@Override
			public void onPick( final String id ) {
				self.askAmount( id );
			}
		} ) );
	}

	private void askAmount( final String id ) {
		final GiftBox self = this;
		final BigInteger held = Currencies.get( id );
		GameScene.show( new WndTextInput( Currencies.displayName( id ),
				Messages.get( GiftBox.class, "amount_body", Big.fmt( held ) ), "", 40, false,
				Messages.get( GiftBox.class, "amount_ok" ), Messages.get( GiftBox.class, "amount_cancel" ) ) {
			@Override
			public void onSelect( boolean positive, String text ) {
				if (!positive || text == null) return;
				BigInteger amount;
				String t = text.trim();
				try {
					amount = t.equalsIgnoreCase( Messages.get( GiftBox.class, "amount_all" ) ) ? held : Big.parse( t );
				} catch (RuntimeException e) {
					GLog.w( Messages.get( GiftBox.class, "amount_bad" ) );
					return;
				}
				if (amount.signum() <= 0) {
					GLog.w( Messages.get( GiftBox.class, "amount_bad" ) );
					return;
				}
				if (!Currencies.canAfford( id, amount )) {
					GLog.w( Messages.get( GiftBox.class, "amount_poor", Big.fmt( held ) ) );
					return;
				}
				if (!self.pack.add( id, amount )) {
					GLog.w( Messages.get( GiftBox.class, "pack_full" ) );
					return;
				}
				Currencies.spend( id, amount );
				GLog.p( Messages.get( GiftBox.class, "currency_added", Currencies.fmt( id, amount ) ) );
			}
		} );
	}

	private void add( Item item ) {
		if (item.stackable) {
			for (Item i : contents) {
				if (item.isSimilar( i )) {
					i.merge( item );
					return;
				}
			}
		}
		contents.add( item );
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{ ShulkerBox.class, ScrollOfTransmutation.class };
			inQuantity = new int[]{ 1, 1 };

			cost = 15;

			output = GiftBox.class;
			outQuantity = 1;
		}

	}
}
