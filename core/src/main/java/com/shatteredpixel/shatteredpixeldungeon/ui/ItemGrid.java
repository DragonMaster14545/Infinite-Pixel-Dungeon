package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.math.BigInteger;
import java.util.List;

public class ItemGrid {

    public static final int NORMAL = 0;
    public static final int DIMMED = 1;
    public static final int MARKED = 2;

    public static final int TILE = 24;
    public static final int GAP = 2;

    public interface Listener {
        void onTap(int index, Item item);
        int state(int index, Item item);
    }

    public static class Grid {
        public float height = 0;
        private float tile;
        private int cols;
        private List<? extends Item> items;
        private Listener listener;

        public boolean click(float x, float y) {
            if (items == null || listener == null || x < 0 || y < 0) return false;
            int col = (int) (x / (tile + GAP));
            int row = (int) (y / (tile + GAP));
            if (col >= cols) return false;
            if (x - col * (tile + GAP) > tile || y - row * (tile + GAP) > tile) return false;
            int index = row * cols + col;
            if (index < 0 || index >= items.size()) return false;
            listener.onTap(index, items.get(index));
            return true;
        }
    }

    public static int columns(float width) {
        return Math.max(1, (int) ((width + GAP) / (TILE + GAP)));
    }

    public static float rowsHeight(float width, int count) {
        int cols = columns(width);
        int rows = (count + cols - 1) / cols;
        float tile = tileSize(width, cols);
        return rows == 0 ? 0 : rows * (tile + GAP) - GAP;
    }

    private static float tileSize(float width, int cols) {
        return (width - (cols - 1) * GAP) / cols;
    }

    public static Grid fill(Component content, float width, List<? extends Item> items, Listener listener) {
        Grid grid = new Grid();
        grid.cols = columns(width);
        grid.tile = tileSize(width, grid.cols);
        grid.items = items;
        grid.listener = listener;
        float tile = grid.tile;
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            float x = (i % grid.cols) * (tile + GAP);
            float y = (i / grid.cols) * (tile + GAP);
            int state = listener.state(i, item);

            ColorBlock bg = new ColorBlock(tile, tile, state == MARKED ? 0xFF2E5A2E : 0x9953564D);
            bg.x = x;
            bg.y = y;
            content.add(bg);

            ItemSprite sprite = new ItemSprite(item);
            sprite.x = x + (tile - sprite.width()) / 2f;
            sprite.y = y + (tile - sprite.height()) / 2f;
            PixelScene.align(sprite);
            if (state == DIMMED) sprite.alpha(0.3f);
            content.add(sprite);

            if (item.quantity().compareTo(BigInteger.ONE) > 0) {
                RenderedTextBlock qty = PixelScene.renderTextBlock(Big.fmt(item.quantity()), 5);
                qty.setPos(x + 1, y + 1);
                if (state == DIMMED) qty.alpha(0.3f);
                content.add(qty);
            }
            if (item.isUpgradable() && item.isIdentified() && item.level().signum() > 0) {
                RenderedTextBlock lvl = PixelScene.renderTextBlock("+" + Big.fmt(item.level()), 5);
                lvl.hardlight(0x44FF44);
                lvl.setPos(x + tile - lvl.width() - 1, y + tile - lvl.height() - 1);
                if (state == DIMMED) lvl.alpha(0.3f);
                content.add(lvl);
            }
        }
        grid.height = items.isEmpty() ? 0 : rowsHeight(width, items.size());
        return grid;
    }
}
