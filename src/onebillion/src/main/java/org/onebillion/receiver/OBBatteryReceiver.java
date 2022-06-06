package org.onebillion.receiver;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.BatteryManager;

import org.onebillion.utils.OBLogger;
import org.onebillion.utils.OBSystemsManager;

/**
 * Created by pedroloureiro on 25/08/16.
 */
public class OBBatteryReceiver extends BroadcastReceiver {
    public boolean usbCharge, acCharge, isCharging;
    int batteryScale, batteryLevel;
    private Runnable onBatteryReceived;

    public OBBatteryReceiver(Runnable onBatteryReceived) {
        usbCharge = false;
        acCharge = false;
        isCharging = false;
        batteryScale = -1;
        batteryLevel = -1;
        this.onBatteryReceived = onBatteryReceived;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null) return;
        //
        boolean isNowCharging = false;
        //
        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        int chargePlug = -1;
        if (status != -1) {
            chargePlug = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);
            //
            // BatteryManager.BATTERY_STATUS_CHARGING cannot be trusted. It happens on occasion, but it's thrown while the tablet is not charging
            isNowCharging = (status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL) && chargePlug > 0;
            //
            usbCharge = chargePlug == BatteryManager.BATTERY_PLUGGED_USB;
            acCharge = chargePlug == BatteryManager.BATTERY_PLUGGED_AC;
            //
            batteryLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            batteryScale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            //
            OBLogger.log("OBBatteryReceiver.onReceive: battery level : " + batteryLevel + ", battery scale: " + batteryScale + " " + (isNowCharging ? "CHARGING " : ""));
        }
        //
        OBLogger.log("OBBatteryReceiver.onReceive: " + printStatus());
        //
        onBatteryReceived.run();
        //
        if (OBSystemsManager.sharedManager != null) {
            OBSystemsManager.sharedManager.refreshStatus();
            //
            OBLogger.log("OBBatteryReceiver.onReceive: chargePlug flag value: " + chargePlug + ", battery status: " + status);
            //
            boolean actionIsRequired = !isCharging && isNowCharging;
            isCharging = isNowCharging;
            //
            if (actionIsRequired) {
                OBLogger.log("OBBatteryReceiver.onReceive: it is now charging and/or plugged in. Action is required");
            } else {
                OBLogger.log("OBBatteryReceiver.onReceive: State hasn't changed, No action is required for now");
            }
        } else {
            OBLogger.log("OBBatteryReceiver:onReceive: OBSystemsManager hasn't been created yet. Aborting");
        }
    }

    public String printStatus() {
        @SuppressLint("DefaultLocale") String batteryLevel = String.format("%%%.1f", getBatteryLevel());
        return batteryLevel + " " + ((isCharging) ? "در حال شارژ" : "");
    }

    public float getBatteryLevel() {
        if (batteryLevel == -1 || batteryScale == -1) {
            return 50.0f;
        }
        return ((float) batteryLevel / (float) batteryScale) * 100.0f;
    }

    public boolean cablePluggedIn() {
        return usbCharge || acCharge;
    }

}
