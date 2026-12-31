package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.WaveArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Callback;

public class WaveBanner extends Component {

    private static WaveBanner instance;

    private RenderedTextBlock title;
    private RenderedTextBlock info;
    private String lastTitle = "";
    private String lastInfo = "";

    public static void ensure(){
        if (Dungeon.branch != Dungeon.BRANCH_WAVE_ARENA) return;
        Game.runOnRenderThread( new Callback() {
            @Override
            public void call() {
                if (!(Game.scene() instanceof GameScene)) return;
                if (PixelScene.uiCamera == null) return;
                if (instance != null && instance.parent != null && instance.alive) return;
                WaveBanner banner = new WaveBanner();
                banner.camera = PixelScene.uiCamera;
                Game.scene().add( banner );
                instance = banner;
            }
        } );
    }

    @Override
    public synchronized void destroy() {
        super.destroy();
        if (instance == this) instance = null;
    }

    @Override
    protected void createChildren() {
        title = PixelScene.renderTextBlock( 8 );
        add( title );
        info = PixelScene.renderTextBlock( 6 );
        add( info );
    }

    @Override
    protected void layout() {
        title.setPos( x - title.width() / 2f, y );
        info.setPos( x - info.width() / 2f, y + title.height() + 1 );
    }

    @Override
    public void update() {
        super.update();
        if (Dungeon.branch != Dungeon.BRANCH_WAVE_ARENA || Dungeon.hero == null) {
            killAndErase();
            return;
        }
        Camera cam = camera != null ? camera : PixelScene.uiCamera;
        float cx = cam.width / 2f;
        String t;
        int color;
        switch (WaveArenaLevel.hudMode) {
            case 0:
                t = Messages.get( WaveArenaLevel.class, "banner_wave", WaveArenaLevel.hudWave, WaveArenaLevel.hudLeft );
                color = WaveArenaLevel.hudBoss ? 0xFF4444 : 0xFFDD66;
                break;
            case 1:
                t = Messages.get( WaveArenaLevel.class, "banner_cleared", WaveArenaLevel.hudWave, WaveArenaLevel.hudCount );
                color = 0x88EE88;
                break;
            default:
                t = Messages.get( WaveArenaLevel.class, "banner_first", WaveArenaLevel.hudCount );
                color = 0xCCCCCC;
                break;
        }
        String i = Messages.get( WaveArenaLevel.class, "banner_best", WaveArenaLevel.hudBest );
        if (!t.equals( lastTitle ) || !i.equals( lastInfo )) {
            lastTitle = t;
            lastInfo = i;
            title.text( t );
            title.hardlight( color );
            info.text( i );
            info.hardlight( 0xAAAAAA );
        }
        title.hardlight( color );
        x = cx;
        y = 3;
        layout();
    }
}
