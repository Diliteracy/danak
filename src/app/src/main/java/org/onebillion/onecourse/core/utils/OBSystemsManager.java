package org.onebillion.onecourse.core.utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.text.TextUtils;
import android.view.Display;

import org.apache.commons.net.ntp.NTPUDPClient;
import org.apache.commons.net.ntp.TimeInfo;
import org.onebillion.onecourse.BuildConfig;
import org.onebillion.onecourse.core.file.OBUnZip;
import org.onebillion.onecourse.core.receiver.OBBatteryReceiver;
import org.onebillion.onecourse.widget.OBLabel;
import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.mainui.model.ConfigManager;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * Created by pedroloureiro on 31/08/16.
 */
public class OBSystemsManager {

    public static void init(Activity activity) {
        sharedManager = new OBSystemsManager(activity);
    }

    public static OBSystemsManager sharedManager;

    private final OBBatteryReceiver batteryReceiver;

    private Handler mainHandler;
    public OBLabel statusLabel;

    private boolean AppIsInForeground;
    private boolean suspended;
    private boolean needsToRunChecksAfterResume;

    private String currentUnit;
    private String currentWeek;
    private String currentDay;
    private String currentList;
    private String currentListProgress;
    private String currentListProgressPercentage;

    private OBSystemsManager(Activity activity) {
        batteryReceiver = new OBBatteryReceiver();
        //
        suspended = true;
        needsToRunChecksAfterResume = false;
        //
        sharedManager = this;
    }

    public boolean isAppIsInForeground() {
        return AppIsInForeground;
    }


    public boolean isScreenOn(Context context) {
        DisplayManager dm = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
        boolean screenOn = false;
        for (Display display : dm.getDisplays()) {
            if (display.getState() != Display.STATE_OFF) {
                screenOn = true;
            }
        }
        return screenOn;
    }

    public static void printBuildVersion() {
        String buildNumber = BuildConfig.VERSION_NAME;
        MainActivity.log("Build Version: " + buildNumber);
    }


    public void runChecks() {
        if (suspended) {
            MainActivity.log("OBSystemsManager.runChecks.suspended. Aborting");
            needsToRunChecksAfterResume = true;
            return;
        }
        runChecksAfterResume();
    }

    public void runChecksAfterResume() {
        if (mainHandler == null) {
            mainHandler = new Handler(MainActivity.mainActivity.getMainLooper());
        }
        //
        MainActivity.log("OBSystemsManager.runChecks --> SQL maintenance");
        //
        needsToRunChecksAfterResume = false;
    }


    public Handler getMainHandler() {
        if (mainHandler == null) {
            mainHandler = new Handler(MainActivity.mainActivity.getMainLooper());
        }
        return mainHandler;
    }

    public void onStart() {
        AppIsInForeground = true;
    }


    public void onResume() {
        MainActivity.log("OBSystemsManager.onResume detected");
        //
        if (needsToRunChecksAfterResume) {
            MainActivity.log("OBSystemsManager.onResume.running checks after resume");
            runChecksAfterResume();
        }
        //
        if (batteryReceiver != null) {
            registerBatteryReceiver();
        }
    }


    public void onPause() {
        MainActivity.log("OBSystemsManager.onPause detected" + (MainActivity.mainActivity.isFinishing() ? " and is finishing!" : ""));
        //
        AppIsInForeground = false;
        //
//        startForegroundCheck();
        //
        if (batteryReceiver != null) {
            MainActivity.mainActivity.unregisterReceiver(batteryReceiver);
        }
    }


    public void onDestroy() {
        MainActivity.log("OBSystemsManager.onDestroy detected");
//        DBSQL.finalise();
    }


    public void onStop() {
        if (MainActivity.mainActivity.isFinishing()) {
            MainActivity.log("OBSystemsManager.onStop detected");
            //
            shutdownProcedures();
        }
    }


    public void onSuspend() {
        MainActivity.log("OBSystemsManager.onSuspend detected");
        //
        suspended = true;
    }


    public void onContinue() {
        MainActivity.log("OBSystemsManager.onContinue");
        //
        suspended = false;
        //
        MainActivity.log("OBSystemsManager.onContinue complete");
    }

    public void setText(String text) {
        if (statusLabel != null) {
            statusLabel.setString(text);
        }
    }

    public void refreshStatus() {
        if (statusLabel != null) {
            String info = String.format("نسخه: %s   میزان باتری: %s   %s%s%s%s%s%s",
                    BuildConfig.VERSION_NAME,
                    batteryReceiver.printStatus(),
                    currentList != null ? String.format("|   %s   ", currentList) : "",
                    currentListProgressPercentage != null ? String.format("%s   ", currentListProgressPercentage) : "",
                    currentListProgress != null ? String.format("%s   ", currentListProgress) : "",
                    currentUnit != null ? String.format("یکانه: %s   ", currentUnit) : "",
                    currentWeek != null ? String.format("هفته: %s   ", currentWeek) : "",
                    currentDay != null ? String.format("روز: %s   ", currentDay) : "");
            statusLabel.setString(info);
        }
    }

    public void setCurrentUnit(String currentUnit) {
        this.currentUnit = currentUnit;
        refreshStatus();
    }

    public void setCurrentWeek(String currentWeek) {
        this.currentWeek = currentWeek;
        refreshStatus();
    }

    public void setCurrentDay(String currentDay) {
        this.currentDay = currentDay;
        refreshStatus();
    }

    public void setCurrentList(String listName) {
        this.currentList = listName;
        refreshStatus();
    }

    public void setCurrentListProgress(int completedUnitsCount, int totalUnitsCount) {
        this.currentListProgress = String.format("%s از %s", completedUnitsCount, totalUnitsCount);
        refreshStatus();
    }

    @SuppressLint("DefaultLocale")
    public void setCurrentListProgressPercentage(int completedUnitsCount, int totalUnitsCount) {
        this.currentListProgressPercentage = String.format("%%%.2f", completedUnitsCount * 100f / totalUnitsCount);
        refreshStatus();
    }

    public void setStatusLabel(OBLabel label) {
        statusLabel = label;
        refreshStatus();
    }

    public void registerBatteryReceiver() {
        Intent intent = MainActivity.mainActivity.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        MainActivity.mainActivity.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_LOW));
        MainActivity.mainActivity.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_OKAY));
        MainActivity.mainActivity.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_POWER_CONNECTED));
        MainActivity.mainActivity.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_POWER_DISCONNECTED));
    }

    public static boolean checkMD5(String md5, InputStream is) {
        if (TextUtils.isEmpty(md5) || is == null) {
            MainActivity.log("MD5 string empty or inputStream null");
            return false;
        }
        //
        String calculatedDigest = calculateMD5(is);
        if (calculatedDigest == null) {
            MainActivity.log("calculatedDigest null");
            return false;
        }
//        MainActivity.log("Calculated digest: " + calculatedDigest);
//        MainActivity.log("Provided digest: " + md5);
        //
        return calculatedDigest.equalsIgnoreCase(md5);
    }


    public static String calculateMD5(InputStream is) {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            MainActivity.log("Exception while getting digest");
//            e.printStackTrace();
            return null;
        }

        byte[] buffer = new byte[8192];
        int read;
        try {
            while ((read = is.read(buffer)) > 0) {
                digest.update(buffer, 0, read);
            }
            byte[] md5sum = digest.digest();
            BigInteger bigInt = new BigInteger(1, md5sum);
            String output = bigInt.toString(16);
            // Fill to 32 chars
            output = String.format("%32s", output).replace(' ', '0');
            return output;
        } catch (IOException e) {
            throw new RuntimeException("Unable to process file for MD5", e);
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                MainActivity.log("Exception on closing MD5 input stream");
//                e.printStackTrace();
            }
        }
    }


    public void requestRootAccess() {
        MainActivity.log("OBSystemsManager.requestRootAccess");
        Process p;
        try {
            p = Runtime.getRuntime().exec("su");
            //
            DataOutputStream os = new DataOutputStream(p.getOutputStream());
            os.writeBytes("echo \"Do I have root?\" >/system/sd/temporary.txt\n");
            os.writeBytes("exit\n");
            os.flush();
            //
            try {
                p.waitFor();
                if (p.exitValue() != 255) {
                    MainActivity.log("OBSystemsManager.requestRootAccess --> App has been granted Root Access");
                } else {
                    MainActivity.log("OBSystemsManager.requestRootAccess --> App has NOT been granted Root Access");
                }
            } catch (InterruptedException e) {
                MainActivity.log("OBSystemsManager.requestRootAccess --> App has NOT been granted Root Access");
            }
        } catch (IOException e) {
            MainActivity.log("OBSystemsManager.requestRootAccess --> App has NOT been granted Root Access");
        }
    }


    public void screenLock() {
        DevicePolicyManager devicePolicyManager = (DevicePolicyManager) MainActivity.mainActivity.getSystemService(Context.DEVICE_POLICY_SERVICE);
        devicePolicyManager.lockNow();
    }

    public void shutdownProcedures() {
        // the shutdown procedure should only be triggered for debug mode, as we want the app to restart automatically and not lose any setting
        //
        MainActivity.log("OBSystemManager.shutdownProcedures");
    }


    public void toggleNavigationBar(final int value) {
        MainActivity.log("OBSystemsManager." + (value == 0 ? "enabling" : "disabling") + " navigation bar");
        try {
            String command = "getprop qemu.hw.mainkeys";
            Process process = Runtime.getRuntime().exec(command);
            process.waitFor();
            //
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder log = new StringBuilder();
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                log.append(line + "\n");
            }
            bufferedReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            while ((line = bufferedReader.readLine()) != null) {
                log.append(line + "\n");
            }
            String output = log.toString();
            MainActivity.log("OBSystemsManager.output from toggleNavigationBar: " + output);
            //
            if (output.contains(String.format("%s", value))) {
                MainActivity.log("OBSystemsManager.toggleNavigationBar. the system value is the same. nothing to do here");
                return;
            }
            command = "su -c 'setprop qemu.hw.mainkeys " + value + "; stop; start'";
            MainActivity.log("OBSystemsManager.running:" + command);
            //
            try {
                process = Runtime.getRuntime().exec(command);
                process.waitFor();
                //
                bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                log = new StringBuilder();
                while ((line = bufferedReader.readLine()) != null) {
                    log.append(line + "\n");
                }
                bufferedReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                while ((line = bufferedReader.readLine()) != null) {
                    log.append(line + "\n");
                }
                output = log.toString();
                MainActivity.log("OBSystemsManager.toggleNavigationBar.output from process: " + output);
            } catch (Exception e) {
                MainActivity.log("OBSystemsManager.toggleNavigationBar. unable to execute command. Device is probably not rooted");
            }
        } catch (Exception e) {
            MainActivity.log("OBSystemsManager.toggleNagivationBar. exception caught");
//            e.printStackTrace();
        }

    }


    public static void unregisterReceiver(BroadcastReceiver receiver) {
        if (receiver != null) {
            try {
                MainActivity.mainActivity.unregisterReceiver(receiver);
                MainActivity.log("OBSystemsManager.unregisterReceiver successfull");
            } catch (Exception e) {
                MainActivity.log("OBSystemsManager.unregisterReceiver NOT successfull --> not registered");
            }
        } else {
            MainActivity.log("OBSystemsManager.unregisterReceiver NOT successfull --> not initialised");
        }
    }

    /**
     * @return battery level on 0.0-100.0 scale, -1 if no battery data
     */
    public float getBatteryLevel() {
        if (batteryReceiver != null) {
            return batteryReceiver.getBatteryLevel();
        }
        return -1;
    }

    /**
     * @return true if battery is charging(cable is plugged in)
     */
    public boolean isBatteryCharging() {
        if (batteryReceiver != null) {
            return batteryReceiver.cablePluggedIn();
        }
        return false;
    }


    public long getNTPTimestamp(String timeServerURL) {
        long timestamp = -1;
        NTPUDPClient client = new NTPUDPClient();
        client.setDefaultTimeout(1000);
        //
        try {
            client.open();
            InetAddress hostAddr = InetAddress.getByName(timeServerURL);
            //
            TimeInfo info = client.getTime(hostAddr);
            info.computeDetails();
            client.close();
            //
            timestamp = info.getMessage().getReceiveTimeStamp().getTime();
        } catch (SocketException e) {
            e.printStackTrace();

        } catch (SocketTimeoutException e) {


        } catch (Exception e) {

        }

        return timestamp;
    }

    public interface TimeSynchronizationReceiver {
        void timeReceived(long timestampMillisec);
    }

    public static void disableStatusBar() {
        MainActivity.log("OBSystemsManager.disableStatusBar");
        runShellCommand("pm disable com.android.systemui && service call activity 42 s16 com.android.systemui");
    }


    public static void runShellCommand(String cmd) {
        DataOutputStream os;
        try {
            Process process = Runtime.getRuntime().exec("su");
            os = new DataOutputStream(process.getOutputStream());
            os.writeBytes(cmd + "\n");
            os.writeBytes("exit\n");
            os.flush();
            os.close();
        } catch (Exception e) {
            MainActivity.log("OBSystemsManager.runShellCommand.exception caught: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void restartApp() {
        Intent intent = new Intent(MainActivity.mainActivity, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        MainActivity.mainActivity.startActivity(intent);
        System.exit(0);
    }

}
