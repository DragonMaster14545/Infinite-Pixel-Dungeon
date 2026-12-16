package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

public abstract class WndTextEditor extends Window {

	public static final int TITLE_MAX = 100;

	private static final int GAP = 1;
	private static final int ROW_H = 16;

	private static final String[][] ABC = {
			{ "q", "w", "e", "r", "t", "y", "u", "i", "o", "p" },
			{ "a", "s", "d", "f", "g", "h", "j", "k", "l" },
			{ "SHIFT", "z", "x", "c", "v", "b", "n", "m", "BKSP" },
			{ "MODE1", "LEFT", "RIGHT", "SPACE", ".", ",", "ENTER" }
	};
	private static final String[][] NUM = {
			{ "1", "2", "3", "4", "5", "6", "7", "8", "9", "0" },
			{ "-", "/", ":", ";", "(", ")", "$", "&", "@", "\"" },
			{ "MODE2", "UP", "DOWN", ".", ",", "?", "!", "'", "BKSP" },
			{ "MODE0", "LEFT", "RIGHT", "SPACE", "ENTER" }
	};
	private static final String[][] TAG = {
			{ "[", "]", "{", "}", "#", "%", "^", "*", "+", "=" },
			{ "T:RED", "T:GREEN", "T:BLUE", "T:GOLD", "T:PURPLE" },
			{ "T:PINK", "T:CYAN", "T:ORANGE", "T:RAINBOW", "T:GLINT" },
			{ "MODE0", "LEFT", "RIGHT", "T:", "ENTER", "BKSP" }
	};

	private final int maxLen;
	private final boolean hasTitle;
	private final String heading;
	private final String initialTitle;
	private final String initialText;

	private String title;
	private StringBuilder text;
	private int cursor;
	private int mode = 0;
	private boolean shift = false;

	private ScrollPane pane;
	private Component content;
	private RenderedTextBlock headText;
	private Component keys;
	private float paneW, paneH, keysY, keyW;
	private int keyH = 14;

	public WndTextEditor( String heading, String title, String text, int maxLen ) {
		super();
		this.heading = heading;
		this.hasTitle = title != null;
		this.title = title == null ? "" : title;
		this.initialTitle = this.title;
		this.initialText = text == null ? "" : text;
		this.text = new StringBuilder( initialText );
		this.cursor = this.text.length();
		this.maxLen = maxLen;

		int width = (int) PixelScene.uiCamera.width - chrome.marginHor() - 4;
		int height = (int) PixelScene.uiCamera.height - chrome.marginVer() - 4;

		float y = 0;
		headText = PixelScene.renderTextBlock( "", 8 );
		headText.hardlight( TITLE_COLOR );
		add( headText );

		if (hasTitle) {
			RedButton titleBtn = new RedButton( Messages.get( this, "title" ), 7 ) {
				@Override
				public void onClick() {
					askTitle();
				}
			};
			titleBtn.setRect( width - 40, y, 40, 12 );
			add( titleBtn );
		}
		headText.maxWidth( width - 44 );
		headText.setPos( 0, y + 2 );
		y += 14 + GAP;

		float actionY;
		keyH = 14;
		float fixed = y + ROW_H + GAP + 4 * (keyH + GAP) + GAP;
		if (height - fixed < 30) {
			keyH = 11;
			fixed = y + ROW_H + GAP + 4 * (keyH + GAP) + GAP;
		}
		paneW = width;
		paneH = Math.max( 20, height - fixed );
		pane = new ScrollPane( new Component() );
		add( pane );
		final float paneY = y;
		pane.setRect( 0, paneY, paneW, paneH );
		content = pane.content();
		y += paneH + GAP;

		actionY = y;
		float aw = (width - 3 * GAP) / 4f;
		RedButton save = new RedButton( Messages.get( this, "save" ), 7 ) {
			@Override
			public void onClick() {
				WndTextEditor.this.hide();
				onSave( WndTextEditor.this.title, WndTextEditor.this.text.toString() );
			}
		};
		save.setRect( 0, actionY, aw, ROW_H );
		add( save );
		RedButton preview = new RedButton( Messages.get( this, "preview" ), 7 ) {
			@Override
			public void onClick() {
				GameScene.show( new WndTextPreview( WndTextEditor.this.title.isEmpty() ? heading : WndTextEditor.this.title,
						WndTextEditor.this.text.toString() ) );
			}
		};
		preview.setRect( aw + GAP, actionY, aw, ROW_H );
		add( preview );
		RedButton sys = new RedButton( Messages.get( this, "system" ), 7 ) {
			@Override
			public void onClick() {
				systemKeyboard();
			}
		};
		sys.setRect( 2 * (aw + GAP), actionY, aw, ROW_H );
		add( sys );
		RedButton cancel = new RedButton( Messages.get( this, "cancel" ), 7 ) {
			@Override
			public void onClick() {
				requestCancel();
			}
		};
		cancel.setRect( 3 * (aw + GAP), actionY, aw, ROW_H );
		add( cancel );
		y += ROW_H + GAP;

		keysY = y;
		keyW = width;
		keys = new Component();
		add( keys );

		resize( width, (int) Math.ceil( y + 4 * (keyH + GAP) ) );
		pane.setRect( 0, paneY, paneW, paneH );

		buildKeys();
		refresh();
	}

	protected abstract void onSave( String title, String text );

	private boolean dirty() {
		return !title.equals( initialTitle ) || !text.toString().equals( initialText );
	}

	private void requestCancel() {
		if (!dirty()) {
			hide();
			return;
		}
		GameScene.show( new WndOptions( Messages.get( this, "discard_title" ), Messages.get( this, "discard_body" ),
				Messages.get( this, "discard" ), Messages.get( this, "keep" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) WndTextEditor.this.hide();
			}
		} );
	}

	@Override
	public void onBackPressed() {
		requestCancel();
	}

	private void askTitle() {
		GameScene.show( new WndTextInput( Messages.get( this, "title_prompt" ), null, title, TITLE_MAX, false,
				Messages.get( this, "ok" ), Messages.get( this, "cancel" ) ) {
			@Override
			public void onSelect( boolean positive, String value ) {
				if (positive) {
					title = value.trim();
					refresh();
				}
			}
		} );
	}

	private void systemKeyboard() {
		GameScene.show( new WndTextInput( heading, null, text.toString(), maxLen, true,
				Messages.get( this, "ok" ), Messages.get( this, "cancel" ) ) {
			@Override
			public void onSelect( boolean positive, String value ) {
				if (positive) {
					text = new StringBuilder( value.length() > maxLen ? value.substring( 0, maxLen ) : value );
					cursor = text.length();
					refresh();
				}
			}
		} );
	}

	private static String esc( String s ) {
		return s.replace( "[", "[[" ).replace( "{", "{{" );
	}

	private void refresh() {
		String head = title.isEmpty() ? heading : heading + ": " + title;
		headText.text( esc( head ) );
		float scrollY = content.camera != null ? content.camera.scroll.y : 0;
		ListRefresh.clear( content );
		String shown = esc( text.substring( 0, cursor ) ) + "[GOLD]|[]" + esc( text.substring( cursor ) );
		RenderedTextBlock block = PixelScene.renderTextBlock( shown, 6 );
		block.maxWidth( (int) paneW - 2 );
		block.setPos( 1, 1 );
		content.add( block );
		content.setSize( paneW, block.height() + 2 );
		pane.setSize( paneW, paneH );
		if (cursor >= text.length()) {
			pane.scrollTo( 0, Math.max( 0, block.height() + 2 - paneH ) );
		} else {
			pane.scrollTo( 0, scrollY );
		}
	}

	private void insert( String s ) {
		if (text.length() + s.length() > maxLen) return;
		text.insert( cursor, s );
		cursor += s.length();
		refresh();
	}

	private void backspace() {
		if (cursor <= 0) return;
		text.deleteCharAt( cursor - 1 );
		cursor--;
		refresh();
	}

	private void moveVertical( int dir ) {
		String s = text.toString();
		int lineStart = s.lastIndexOf( '\n', cursor - 1 ) + 1;
		int col = cursor - lineStart;
		if (dir < 0) {
			if (lineStart == 0) {
				cursor = 0;
			} else {
				int prevStart = s.lastIndexOf( '\n', lineStart - 2 ) + 1;
				cursor = Math.min( prevStart + col, lineStart - 1 );
			}
		} else {
			int lineEnd = s.indexOf( '\n', cursor );
			if (lineEnd < 0) {
				cursor = s.length();
			} else {
				int nextEnd = s.indexOf( '\n', lineEnd + 1 );
				if (nextEnd < 0) nextEnd = s.length();
				cursor = Math.min( lineEnd + 1 + col, nextEnd );
			}
		}
		refresh();
	}

	private void press( String key ) {
		switch (key) {
			case "SHIFT":
				shift = !shift;
				rebuildKeys();
				return;
			case "BKSP":
				backspace();
				return;
			case "SPACE":
				insert( " " );
				return;
			case "ENTER":
				insert( "\n" );
				return;
			case "LEFT":
				if (cursor > 0) cursor--;
				refresh();
				return;
			case "RIGHT":
				if (cursor < text.length()) cursor++;
				refresh();
				return;
			case "UP":
				moveVertical( -1 );
				return;
			case "DOWN":
				moveVertical( 1 );
				return;
			case "MODE0":
			case "MODE1":
			case "MODE2":
				mode = key.charAt( 4 ) - '0';
				rebuildKeys();
				return;
			default:
				break;
		}
		if (key.startsWith( "T:" )) {
			insert( "[" + key.substring( 2 ) + "]" );
			return;
		}
		String out = key;
		if (shift && key.length() == 1 && Character.isLetter( key.charAt( 0 ) )) {
			out = key.toUpperCase();
			shift = false;
			insert( out );
			rebuildKeys();
			return;
		}
		insert( out );
	}

	private static String label( String key, boolean shift ) {
		switch (key) {
			case "SHIFT": return shift ? "ABC" : "abc";
			case "BKSP": return "Del";
			case "SPACE": return "";
			case "ENTER": return "Ret";
			case "LEFT": return "<";
			case "RIGHT": return ">";
			case "UP": return "^";
			case "DOWN": return "v";
			case "MODE0": return "abc";
			case "MODE1": return "123";
			case "MODE2": return "[..]";
			default: break;
		}
		if (key.startsWith( "T:" )) return key.length() == 2 ? "[]" : key.substring( 2 );
		if (shift && key.length() == 1 && Character.isLetter( key.charAt( 0 ) )) return key.toUpperCase();
		return key;
	}

	private static float weight( String key ) {
		switch (key) {
			case "SPACE": return 4;
			case "SHIFT":
			case "BKSP":
			case "ENTER":
			case "MODE0":
			case "MODE1":
			case "MODE2": return 1.5f;
			default: return key.startsWith( "T:" ) && key.length() > 6 ? 1.8f : 1;
		}
	}

	private void rebuildKeys() {
		ListRefresh.defer( this, new Runnable() {
			@Override
			public void run() {
				buildKeys();
			}
		} );
	}

	private void buildKeys() {
		ListRefresh.clear( keys );
		String[][] layout = mode == 0 ? ABC : mode == 1 ? NUM : TAG;
		float y = keysY;
		for (String[] row : layout) {
			float total = 0;
			for (String k : row) total += weight( k );
			float unit = (keyW - GAP * (row.length - 1)) / total;
			float x = 0;
			for (final String k : row) {
				float w = unit * weight( k );
				RedButton b = new RedButton( label( k, shift ), 6 ) {
					@Override
					public void onClick() {
						press( k );
					}
				};
				b.setRect( x, y, w, keyH );
				keys.add( b );
				x += w + GAP;
			}
			y += keyH + GAP;
		}
	}
}
