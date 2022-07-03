package org.onebillion.onecourse.mainui.menu;

import static org.onebillion.controller.OBSectionController.STATUS_AWAITING_CLICK;
import static org.onebillion.controller.OBSectionController.STATUS_BUSY;

import android.graphics.PointF;
import android.graphics.RectF;

import org.onebillion.onecourse.OC_Menu;
import org.onebillion.utils.OBUtils;

import java.util.ArrayList;
import java.util.List;

public class SecretDialog {
    private Runnable onSecretAreaClicked;
    private final List<RectF> secretBoxUnlockList = new ArrayList<>();
    private int secretBoxTouchIndex = 0;
    private final OC_Menu menu;
    private boolean isDialogOpen = false;

    public SecretDialog(OC_Menu menu) {
        this.menu = menu;

        float boxSize = 0.1f * menu.bounds().height();
        RectF secretBoxLeft = new RectF(0, menu.bounds().bottom - boxSize, boxSize,
                menu.bounds().bottom);
        secretBoxUnlockList.add(secretBoxLeft);
    }

    public void setOnSecretAreaClickListener(Runnable action) {
        this.onSecretAreaClicked = action;
    }

    public void checkSecretTouchBox(PointF pt) {
        if (secretBoxUnlockList.size() > secretBoxTouchIndex && !isDialogOpen) {
            if (secretBoxUnlockList.get(secretBoxTouchIndex).contains(pt.x, pt.y)) {
                menu.setStatus(STATUS_BUSY);
                secretBoxTouchIndex++;
                if (secretBoxTouchIndex >= secretBoxUnlockList.size()) {
                    secretBoxTouchIndex = 0;
                }
                onSecretAreaClicked.run();
                long time = menu.setStatus(STATUS_AWAITING_CLICK);
                delayedSecretIndexReset(time);
            } else if (secretBoxUnlockList.get(0).contains(pt.x, pt.y)) {
                menu.setStatus(STATUS_BUSY);
                secretBoxTouchIndex = 1;
                long time = menu.setStatus(STATUS_AWAITING_CLICK);
                delayedSecretIndexReset(time);
            } else {
                secretBoxTouchIndex = 0;
            }
        }
    }

    private void delayedSecretIndexReset(final long time) {
        OBUtils.runOnOtherThreadDelayed(2, () -> {
            if (time == menu.getStatusTime())
                secretBoxTouchIndex = 0;
        });
    }
}
