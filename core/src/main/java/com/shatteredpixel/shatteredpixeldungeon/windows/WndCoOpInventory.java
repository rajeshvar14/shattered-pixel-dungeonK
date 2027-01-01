package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.LanStreamDispatcher;
import com.shatteredpixel.shatteredpixeldungeon.NetworkManager;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CoOpHeroPacket;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/** Read-only view of the remote hero's backpack; selecting an item transfers it. */
public class WndCoOpInventory extends Window {

    private static final int TITLE_HEIGHT = 14;
    private static final int SLOT_SIZE = 28;
    private static final int SLOT_MARGIN = 1;
    private static final int MAX_COLUMNS = 5;

    public WndCoOpInventory() {
        super(0, 0, Chrome.get(Chrome.Type.WINDOW));

        if (Dungeon.comrade == null || Dungeon.comrade.belongings == null) {
            throw new IllegalStateException("No remote hero snapshot is available.");
        }

        int maxWidth = Math.max(1, (int) PixelScene.uiCamera.width - chrome.marginHor());
        int columns = Math.max(1, Math.min(MAX_COLUMNS,
                (maxWidth + SLOT_MARGIN) / (SLOT_SIZE + SLOT_MARGIN)));
        int slotWidth = Math.min(SLOT_SIZE,
                (maxWidth - (columns - 1) * SLOT_MARGIN) / columns);
        int width = columns * slotWidth + (columns - 1) * SLOT_MARGIN;

        ArrayList<Item> items = new ArrayList<>();
        addItems(Dungeon.comrade.belongings.backpack, items);

        int rows = (int) Math.ceil(items.size() / (float) columns);
        int contentHeight = Math.max(SLOT_SIZE,
                rows * (SLOT_SIZE + SLOT_MARGIN) - SLOT_MARGIN);
        Component content = new Component();
        content.setSize(width, contentHeight);

        if (items.isEmpty()) {
            RenderedTextBlock empty = PixelScene.renderTextBlock(
                    Messages.get(this, "empty"), 8);
            empty.maxWidth(width);
            empty.setPos(0, 4);
            content.add(empty);
        }

        int index = 0;
        for (Item item : items) {
            final Item selectedItem = item;
            ItemSlot slot = new ItemSlot(item) {
                @Override
                protected void onClick() {
                    transfer(selectedItem);
                }
            };
            int x = (index % columns) * (slotWidth + SLOT_MARGIN);
            int y = (index / columns) * (SLOT_SIZE + SLOT_MARGIN);
            slot.setRect(x, y, slotWidth, SLOT_SIZE);
            content.add(slot);
            index++;
        }

        RenderedTextBlock title = PixelScene.renderTextBlock(
                Messages.titleCase(Messages.get(this, "title")), 8);
        title.hardlight(TITLE_COLOR);
        title.setPos(1, (TITLE_HEIGHT - title.height()) / 2f - 1);
        PixelScene.align(title);
        add(title);

        int maxPaneHeight = Math.max(SLOT_SIZE,
                (int) PixelScene.uiCamera.height - TITLE_HEIGHT - 100);
        int paneHeight = Math.min(contentHeight, maxPaneHeight);
        ScrollPane pane = new ScrollPane(content);
        pane.setRect(0, TITLE_HEIGHT, width, paneHeight);
        add(pane);

        resize(width, TITLE_HEIGHT + paneHeight);
    }

    private static void addItems(Bag bag, ArrayList<Item> items) {
        for (Item item : bag.items) {
            items.add(item);
            if (item instanceof Bag) {
                addItems((Bag) item, items);
            }
        }
    }

    private void transfer(Item item) {
        if (Dungeon.hero == null || Dungeon.comrade == null
                || !Dungeon.comrade.belongings.backpack.contains(item)) {
            return;
        }

        LanStreamDispatcher dispatcher = NetworkManager.getDispatcher();
        if (dispatcher == null) {
            GLog.w(Messages.get(this, "disconnected"));
            return;
        }

        Bag source = Dungeon.comrade.belongings.backpack;
        Item detached = item.detachAll(source);
        if (detached == null) {
            return;
        }

        if (!detached.collect(Dungeon.hero.belongings.backpack)) {
            detached.collect(source);
            GLog.w(Messages.get(this, "backpack_full"));
            GameScene.show(new WndCoOpInventory());
            return;
        }

        Item.updateQuickslot();
        try {
            if (!dispatcher.send(CoOpHeroPacket.backpackUpdate(Dungeon.comrade))) {
                GLog.w(Messages.get(this, "update_failed"));
            }
        } catch (IllegalStateException e) {
            GLog.w(Messages.get(this, "update_failed", e.getMessage()));
        }

        GameScene.show(new WndCoOpInventory());
    }
}
