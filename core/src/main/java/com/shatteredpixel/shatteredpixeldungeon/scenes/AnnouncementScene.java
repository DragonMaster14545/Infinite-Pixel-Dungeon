package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.custom.AnnouncementStore;
import com.shatteredpixel.shatteredpixeldungeon.custom.FeedParser;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Archs;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ui.Component;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;

public class AnnouncementScene extends PixelScene {

    private static final int MARGIN = 5;
    private static final int MAX_WIDTH = 320;
    private static final int PREVIEW_LINES = 3;

    private static String filter = null;

    private int seen;
    private int fullWidth;
    private ScrollPane pane;
    private ArrayList<AnnouncementStore.Entry> shown = new ArrayList<>();
    private final HashSet<String> expanded = new HashSet<>();
    private final HashSet<String> fresh = new HashSet<>();
    private final ArrayList<float[]> hits = new ArrayList<>();
    private final ArrayList<AnnouncementStore.Entry> hitEntries = new ArrayList<>();

    @Override
    public void create() {
        super.create();
        uiCamera.visible = false;

        int w = Camera.main.width;
        int h = Camera.main.height;
        fullWidth = Math.min(w - MARGIN * 2, MAX_WIDTH);
        int left = (w - fullWidth) / 2;

        Archs archs = new Archs();
        archs.setSize(w, h);
        add(archs);

        ExitButton btnExit = new ExitButton();
        btnExit.setPos(w - btnExit.width(), 0);
        add(btnExit);

        RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 12);
        title.hardlight(0xFFFF44);
        title.setPos((w - title.width()) / 2f, 4);
        align(title);
        add(title);

        String status;
        if (AnnouncementStore.state == AnnouncementStore.LOADING) {
            status = Messages.get(this, "loading");
        } else if (AnnouncementStore.url().isEmpty()) {
            status = Messages.get(this, "no_url");
        } else if (AnnouncementStore.time() == 0) {
            status = Messages.get(this, "never");
        } else {
            status = Messages.get(this, AnnouncementStore.state == AnnouncementStore.FAILED ? "offline" : "updated",
                    absolute(AnnouncementStore.time()));
        }
        RenderedTextBlock info = PixelScene.renderTextBlock(status, 6);
        info.maxWidth(fullWidth);
        info.setPos(left, title.bottom() + 2);
        add(info);

        float btnH = 18;
        float bottom = h - btnH - 2;
        float btnW = (fullWidth - 2) / 2f;

        RedButton refresh = new RedButton(Messages.get(this, "refresh"), 7) {
            @Override
            public void onClick() {
                AnnouncementStore.refresh();
                ShatteredPixelDungeon.seamlessResetScene();
            }
        };
        refresh.setRect(left, bottom, btnW, btnH);
        add(refresh);

        RedButton link = new RedButton(Messages.get(this, "open_link"), 7) {
            @Override
            public void onClick() {
                String u = AnnouncementStore.url();
                if (u.isEmpty()) {
                    ShatteredPixelDungeon.scene().addToFront(new WndMessage(Messages.get(AnnouncementScene.class, "no_url")));
                } else {
                    openUri("https://infpixeldungeon.blogspot.com/");
                }
            }
        };
        link.setRect(left + btnW + 2, bottom, btnW, btnH);
        add(link);

        ArrayList<AnnouncementStore.Entry> all = AnnouncementStore.entries();
        ArrayList<String> labels = new ArrayList<>();
        for (AnnouncementStore.Entry e : all) {
            for (String l : e.labels) {
                if (!labels.contains(l)) labels.add(l);
            }
        }
        if (filter != null && !labels.contains(filter)) filter = null;

        float top = info.bottom() + 4;
        if (!labels.isEmpty()) {
            final ArrayList<String> choices = labels;
            RedButton filterBtn = new RedButton(Messages.get(this, "filter",
                    filter == null ? Messages.get(this, "filter_all") : filter), 7) {
                @Override
                public void onClick() {
                    String[] opts = new String[choices.size() + 1];
                    opts[0] = Messages.get(AnnouncementScene.class, "filter_all");
                    for (int i = 0; i < choices.size(); i++) opts[i + 1] = choices.get(i);
                    ShatteredPixelDungeon.scene().addToFront(new WndOptions(
                            Messages.get(AnnouncementScene.class, "filter_title"), "", opts) {
                        @Override
                        protected void onSelect(int index) {
                            filter = index == 0 ? null : choices.get(index - 1);
                            ShatteredPixelDungeon.seamlessResetScene();
                        }
                    });
                }
            };
            filterBtn.setRect(left, top, fullWidth, 14);
            add(filterBtn);
            top = filterBtn.bottom() + 2;
        }

        for (AnnouncementStore.Entry e : all) {
            if (filter == null || e.labels.contains(filter)) shown.add(e);
            if (!AnnouncementStore.isRead(e)) fresh.add(e.id);
        }

        pane = new ScrollPane(new Component()) {
            @Override
            public void onClick(float x, float y) {
                toggleAt(y);
            }
        };
        add(pane);
        pane.setRect(left, top, fullWidth, bottom - top - 2);

        if (!shown.isEmpty()) {
            AnnouncementStore.Entry newest = shown.get(0);
            expanded.add(newest.id);
            AnnouncementStore.markRead(newest);
        }
        rebuild();

        seen = AnnouncementStore.version;
        if (!FeedParser.looksLikeFeed(AnnouncementStore.text())) AnnouncementStore.markSeen();
        AnnouncementStore.check();
    }

    private void toggleAt(float y) {
        for (int i = 0; i < hits.size(); i++) {
            float[] r = hits.get(i);
            if (y >= r[0] && y <= r[1]) {
                AnnouncementStore.Entry e = hitEntries.get(i);
                if (!expanded.remove(e.id)) {
                    expanded.add(e.id);
                    AnnouncementStore.markRead(e);
                }
                Camera c = pane.content().camera;
                float sx = c.scroll.x, sy = c.scroll.y;
                rebuild();
                pane.scrollTo(sx, sy);
                return;
            }
        }
    }

    private void rebuild() {
        Component content = pane.content();
        content.clear();
        hits.clear();
        hitEntries.clear();

        float y = 0;
        if (shown.isEmpty()) {
            RenderedTextBlock none = PixelScene.renderTextBlock(Messages.get(this, "empty"), 7);
            none.maxWidth(fullWidth);
            none.setPos(0, 0);
            content.add(none);
            y = none.height();
        }

        for (final AnnouncementStore.Entry e : shown) {
            boolean open = expanded.contains(e.id);
            float start = y;

            String head = (open ? "- " : "+ ") + (fresh.contains(e.id) ? "[gold]" + Messages.get(this, "new_tag") + "[] " : "") + e.title;
            RenderedTextBlock t = PixelScene.renderTextBlock(head, 9);
            t.hardlight(0xFFFF44);
            t.maxWidth(fullWidth);
            t.setPos(0, y);
            content.add(t);
            y += t.height() + 2;

            if (e.time > 0) {
                RenderedTextBlock d = PixelScene.renderTextBlock(when(e.time), 6);
                d.hardlight(0x888888);
                d.maxWidth(fullWidth);
                d.setPos(0, y);
                content.add(d);
                y += d.height() + 2;
            }

            if (!e.body.isEmpty()) {
                String text = open ? e.body : preview(e.body);
                RenderedTextBlock b = PixelScene.renderTextBlock(text, 6);
                b.maxWidth(fullWidth);
                b.setPos(0, y);
                content.add(b);
                y += b.height();
            }

            if (!open) {
                hits.add(new float[]{start, y});
                hitEntries.add(e);
            } else {
                hits.add(new float[]{start, start + t.height() + 2 + (e.time > 0 ? 8 : 0)});
                hitEntries.add(e);
                if (!e.link.isEmpty()) {
                    y += 3;
                    RedButton read = new RedButton(Messages.get(this, "open_post"), 6) {
                        @Override
                        public void onClick() {
                            openUri(e.link);
                        }
                    };
                    read.setRect(0, y, fullWidth, 12);
                    content.add(read);
                    y += 12;
                }
            }
            y += 8;
        }

        content.setSize(fullWidth, y);
        pane.setSize(pane.width(), pane.height());
    }

    private String preview(String body) {
        String s = body.trim();
        RenderedTextBlock sample = PixelScene.renderTextBlock("A\nA\nA", 6);
        float limit = sample.height() + 0.5f;
        sample.destroy();
        if (fits(s, limit)) return s;
        int lo = 0, hi = s.length();
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (fits(s.substring(0, mid) + "...", limit)) lo = mid;
            else hi = mid - 1;
        }
        String cut = s.substring(0, lo);
        int a = cut.lastIndexOf('[');
        if (a > cut.lastIndexOf(']')) cut = cut.substring(0, a);
        int b = cut.lastIndexOf('{');
        if (b > cut.lastIndexOf('}')) cut = cut.substring(0, b);
        return cut.trim() + "...";
    }

    private boolean fits(String s, float limit) {
        RenderedTextBlock probe = PixelScene.renderTextBlock(s, 6);
        probe.maxWidth(fullWidth);
        float hgt = probe.height();
        probe.destroy();
        return hgt <= limit;
    }

    @SuppressWarnings("SimpleDateFormat")
    private static String absolute(long t) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(t));
    }

    private String when(long t) {
        long diff = System.currentTimeMillis() - t;
        String abs = absolute(t);
        if (diff < 0) return abs;
        long min = diff / 60000L;
        String rel;
        if (min < 1) rel = Messages.get(this, "just_now");
        else if (min < 60) rel = Messages.get(this, "ago_minutes", (int) min);
        else if (min < 60 * 24) rel = Messages.get(this, "ago_hours", (int) (min / 60));
        else if (min < 60 * 24 * 7) rel = Messages.get(this, "ago_days", (int) (min / (60 * 24)));
        else return abs;
        return rel + " - " + abs;
    }

    private static void openUri(String u) {
        try {
            Gdx.net.openURI(u);
        } catch (Throwable th) {
            ShatteredPixelDungeon.scene().addToFront(new WndMessage(Messages.get(AnnouncementScene.class, "open_failed")));
        }
    }

    @Override
    public void update() {
        if (seen != AnnouncementStore.version) {
            seen = AnnouncementStore.version;
            ShatteredPixelDungeon.seamlessResetScene();
            return;
        }
        super.update();
    }

    @Override
    protected void onBackPressed() {
        ShatteredPixelDungeon.switchNoFade(TitleScene.class);
    }
}
