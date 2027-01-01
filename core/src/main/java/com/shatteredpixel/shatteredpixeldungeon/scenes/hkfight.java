package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;

/** Placeholder scene for the PvP mode. */
public class hkfight extends PixelScene {

    @Override
    public void create() {
        super.create();

        BitmapText title = new BitmapText("PvP mode", pixelFont);
        title.measure();
        title.x = (Camera.main.width - title.width()) / 2f;
        title.y = (Camera.main.height - title.height()) / 2f;
        add(title);

        StyledButton back = new StyledButton(Chrome.Type.GREY_BUTTON_TR, "Back") {
            @Override
            protected void onClick() {
                ShatteredPixelDungeon.switchScene(TitleScene.class);
            }
        };
        back.setRect((Camera.main.width - 80) / 2f, Camera.main.height - 30, 80, 20);
        add(back);

        fadeIn();
    }
}
