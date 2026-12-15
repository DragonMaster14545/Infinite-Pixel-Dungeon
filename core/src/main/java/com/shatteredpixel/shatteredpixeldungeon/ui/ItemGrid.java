package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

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

    public static float fill(Component content, float width, List<? extends Item> items, final Listener listener) {
        int cols = columns(width);
        float tile = tileSize(width, cols);
        for (int i = 0; i < items.size(); i++) {
            final int index = i;
            final Item item = items.get(i);
            float x = (i % cols) * (tile + GAP);
            float y = (i / cols) * (tile + GAP);
            int state = listener.state(i, item);

            ColorBlock bg = new ColorBlock(tile, tile, state == MARKED ? 0xFF2E5A2E : 0x9953564D);
            bg.x = x;
            bg.y = y;
            content.add(bg);

            ItemSlot slot = new ItemSlot(item) {
                @Override
                public void onClick() {
                    listener.onTap(index, item);
                }
            };
            slot.setRect(x, y, tile, tile);
            if (state == DIMMED) slot.alpha(0.3f);
            content.add(slot);
        }
        return items.isEmpty() ? 0 : rowsHeight(width, items.size());
    }
}
