package org.onebillion.onecourse.mainui.menu;

import android.content.Context;
import android.graphics.PointF;
import android.graphics.RectF;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.mainui.activity.MainActivity;

import java.util.ArrayList;
import java.util.List;

import static org.onebillion.onecourse.mainui.controller.OBSectionController.STATUS_AWAITING_CLICK;
import static org.onebillion.onecourse.mainui.controller.OBSectionController.STATUS_BUSY;

public class SecretDialog {
    private OnPasswordEnterEvent onPasswordEnterEvent;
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

    public void setOnPasswordEnterListener(OnPasswordEnterEvent action) {
        this.onPasswordEnterEvent = action;
    }

    public void checkSecretTouchBox(PointF pt) {
        if (secretBoxUnlockList.size() > secretBoxTouchIndex && !isDialogOpen) {
            if (secretBoxUnlockList.get(secretBoxTouchIndex).contains(pt.x, pt.y)) {
                menu.setStatus(STATUS_BUSY);
                secretBoxTouchIndex++;
                if (secretBoxTouchIndex >= secretBoxUnlockList.size()) {
                    secretBoxTouchIndex = 0;
                }
                showPasswordCheckDialog();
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
        input.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        alert.setView(input);
        alert.setTitle("کلمه عبور نیاز است");
        alert.setPositiveButton("تایید", (dialog, which) -> {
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

        isDialogOpen = true;

        dialog.setOnCancelListener(dialog1 -> isDialogOpen = false);

        OBUtils.runOnOtherThreadDelayed(30, () -> {
            if (dialog.isShowing()) {
                dialog.cancel();
            }
        });
    }

    private void checkPasswordAndProceed(String pass, EditText alertPopup) {
        isDialogOpen = false;

        InputMethodManager imm = (InputMethodManager) MainActivity.mainActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(alertPopup.getWindowToken(), 0);

        onPasswordEnterEvent.enter(pass);
    }

    public interface OnPasswordEnterEvent {
        void enter(String password);
    }
}
