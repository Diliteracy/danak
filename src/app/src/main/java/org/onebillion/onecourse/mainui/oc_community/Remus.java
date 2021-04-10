package org.onebillion.onecourse.mainui.oc_community;

import android.content.Context;
import android.graphics.PointF;
import android.graphics.RectF;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import org.onebillion.onecourse.mainui.MainActivity;
import org.onebillion.onecourse.mainui.OC_Menu;
import org.onebillion.onecourse.savadd.KCIS_ConfigManager;
import org.onebillion.onecourse.utils.OBUtils;

import java.util.Arrays;
import java.util.List;

import static org.onebillion.onecourse.mainui.OBSectionController.STATUS_AWAITING_CLICK;
import static org.onebillion.onecourse.mainui.OBSectionController.STATUS_BUSY;

public class Remus {
    private OnRemusEnterEvent onRemusEnterEvent;
    private List<RectF> secretBoxUnlockList;
    private int secretBoxTouchIndex;
    private OC_Menu menu;

    public Remus(OC_Menu menu) {
        this.menu = menu;

        float boxSize = 0.1f * menu.bounds().height();
        RectF secretBoxLeft = new RectF(0, menu.bounds().bottom - boxSize, boxSize, menu.bounds().bottom);
        RectF secretBoxRight = new RectF(menu.bounds().right - boxSize, menu.bounds().bottom - boxSize, menu.bounds().right, menu.bounds().bottom);
        secretBoxUnlockList = Arrays.asList(secretBoxLeft, secretBoxRight, secretBoxLeft, secretBoxLeft, secretBoxRight);
        secretBoxTouchIndex = 0;
    }

    public void setOnRemusEnterListener(OnRemusEnterEvent action) {
        this.onRemusEnterEvent = action;
    }

    public void checkSecretTouchBox(PointF pt) {
        if (secretBoxUnlockList.size() > secretBoxTouchIndex) {

            if (secretBoxUnlockList.get(secretBoxTouchIndex).contains(pt.x, pt.y)) {
                menu.setStatus(STATUS_BUSY);
                secretBoxTouchIndex++;
                // joker-comment
                if (secretBoxTouchIndex >= secretBoxUnlockList.size()) {
                    if (KCIS_ConfigManager.getInstance().isDebugCommunityModeOverrideEnabled()) {
                        showPasswordCheckDialog();
                    }
                    secretBoxTouchIndex = 0;
                }
                if (KCIS_ConfigManager.getInstance().isDebugCommunityModeOverrideEnabled()) {
                    showPasswordCheckDialog();
                }
                secretBoxTouchIndex = 0;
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

    private void showPasswordCheckDialog() {
        final AlertDialog.Builder alert = new AlertDialog.Builder(MainActivity.mainActivity);
        final EditText input = new EditText(MainActivity.mainActivity);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        alert.setView(input);
        alert.setTitle("Password Required");
        alert.setPositiveButton("OK", (dialog, which) -> {
            String pass = (input.getText()).toString();
            checkPasswordAndProceed(pass, input);
        });
        final AlertDialog dialog = alert.show();
        input.setOnEditorActionListener((v, actionId, event) -> {
            if ((event != null && (event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) || (actionId == EditorInfo.IME_ACTION_DONE)) {
                String pass = (input.getText()).toString();
                checkPasswordAndProceed(pass, input);
                if (dialog != null && dialog.isShowing()) {
                    dialog.cancel();
                }

            }
            return false;
        });

        OBUtils.runOnOtherThreadDelayed(15, () -> {
            if (dialog != null && dialog.isShowing()) {
                dialog.cancel();
            }
        });
    }

    private void checkPasswordAndProceed(String pass, EditText alertPopup) {
        InputMethodManager imm = (InputMethodManager) MainActivity.mainActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(alertPopup.getWindowToken(), 0);
        //
        onRemusEnterEvent.enter(pass);
    }

    public interface OnRemusEnterEvent {
        void enter(String password);
    }
}
