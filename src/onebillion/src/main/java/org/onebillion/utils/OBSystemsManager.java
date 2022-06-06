package org.onebillion.utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.text.TextUtils;
import android.view.Display;

import org.apache.commons.net.ntp.NTPUDPClient;
import org.apache.commons.net.ntp.TimeInfo;
import org.onebillion.receiver.OBBatteryReceiver;
import org.onebillion.widget.OBLabel;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


/**
 * Created by pedroloureiro on 31/08/16.
 */
public class OBSystemsManager {

    public static void init(Activity activity,
                            OBBatteryReceiver batteryReceiver,
                            String versionName) {
        sharedManager = new OBSystemsManager(activity, batteryReceiver, versionName);
    }

    public static OBSystemsManager sharedManager;

    private final OBBatteryReceiver batteryReceiver;
    private final Activity activity;
    private final String versionName;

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

    private OBSystemsManager(Activity activity,
                             OBBatteryReceiver batteryReceiver,
                             String versionName) {
        this.batteryReceiver = batteryReceiver;
        this.activity = activity;
        this.versionName = versionName;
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

    public static void printBuildVersion(String buildNumber) {
        OBLogger.log("Build Version: " + buildNumber);
    }


    public void runChecks() {
        if (suspended) {
            OBLogger.log("OBSystemsManager.runChecks.suspended. Aborting");
            needsToRunChecksAfterResume = true;
            return;
        }
        runChecksAfterResume();
    }

    public void runChecksAfterResume() {
        if (mainHandler == null) {
            mainHandler = new Handler(activity.getMainLooper());
        }
        //
        OBLogger.log("OBSystemsManager.runChecks --> SQL maintenance");
        //
        needsToRunChecksAfterResume = false;
    }


    public Handler getMainHandler() {
        if (mainHandler == null) {
            mainHandler = new Handler(activity.getMainLooper());
        }
        return mainHandler;
    }

    public void onStart() {
        AppIsInForeground = true;
    }


    public void onResume() {
        OBLogger.log("OBSystemsManager.onResume detected");
        //
        if (needsToRunChecksAfterResume) {
            OBLogger.log("OBSystemsManager.onResume.running checks after resume");
            runChecksAfterResume();
        }
        //
        if (batteryReceiver != null) {
            registerBatteryReceiver();
        }
    }


    public void onPause() {
        OBLogger.log("OBSystemsManager.onPause detected" + (activity.isFinishing() ? " and is finishing!" : ""));
        //
        AppIsInForeground = false;
        //
//        startForegroundCheck();
        //
        if (batteryReceiver != null) {
            activity.unregisterReceiver(batteryReceiver);
        }
    }


    public void onDestroy() {
        OBLogger.log("OBSystemsManager.onDestroy detected");
//        DBSQL.finalise();
    }


    public void onStop() {
        if (activity.isFinishing()) {
            OBLogger.log("OBSystemsManager.onStop detected");
            //
            shutdownProcedures();
        }
    }


    public void onSuspend() {
        OBLogger.log("OBSystemsManager.onSuspend detected");
        //
        suspended = true;
    }


    public void onContinue() {
        OBLogger.log("OBSystemsManager.onContinue");
        //
        suspended = false;
        //
        OBLogger.log("OBSystemsManager.onContinue complete");
    }

    public void setText(String text) {
        if (statusLabel != null) {
            statusLabel.setString(text);
        }
    }

    public void refreshStatus() {
        if (statusLabel != null) {
            String info = String.format("نسخه: %s   میزان باتری: %s   %s%s%s%s%s%s",
                    versionName,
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
    }

    public void setCurrentListProgress(int completedUnitsCount, int totalUnitsCount) {
        this.currentListProgress = String.format("%s از %s", completedUnitsCount, totalUnitsCount);
    }

    @SuppressLint("DefaultLocale")
    public void setCurrentListProgressPercentage(int completedUnitsCount, int totalUnitsCount) {
        this.currentListProgressPercentage = String.format("%%%.2f", completedUnitsCount * 100f / totalUnitsCount);
    }

    public void setStatusLabel(OBLabel label) {
        statusLabel = label;
        refreshStatus();
    }

    public void registerBatteryReceiver() {
        Intent intent = activity.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        activity.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_LOW));
        activity.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_OKAY));
        activity.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_POWER_CONNECTED));
        activity.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_POWER_DISCONNECTED));
    }

    public static boolean checkMD5(String md5, InputStream is) {
        if (TextUtils.isEmpty(md5) || is == null) {
            OBLogger.log("MD5 string empty or inputStream null");
            return false;
        }
        //
        String calculatedDigest = calculateMD5(is);
        if (calculatedDigest == null) {
            OBLogger.log("calculatedDigest null");
            return false;
        }
//        OBLogger.log("Calculated digest: " + calculatedDigest);
//        OBLogger.log("Provided digest: " + md5);
        //
        return calculatedDigest.equalsIgnoreCase(md5);
    }


    public static String calculateMD5(InputStream is) {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            OBLogger.log("Exception while getting digest");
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
                OBLogger.log("Exception on closing MD5 input stream");
//                e.printStackTrace();
            }
        }
    }


    public void requestRootAccess() {
        OBLogger.log("OBSystemsManager.requestRootAccess");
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
                    OBLogger.log("OBSystemsManager.requestRootAccess --> App has been granted Root Access");
                } else {
                    OBLogger.log("OBSystemsManager.requestRootAccess --> App has NOT been granted Root Access");
                }
            } catch (InterruptedException e) {
                OBLogger.log("OBSystemsManager.requestRootAccess --> App has NOT been granted Root Access");
            }
        } catch (IOException e) {
            OBLogger.log("OBSystemsManager.requestRootAccess --> App has NOT been granted Root Access");
        }
    }


    public void screenLock() {
        DevicePolicyManager devicePolicyManager = (DevicePolicyManager) activity.getSystemService(Context.DEVICE_POLICY_SERVICE);
        devicePolicyManager.lockNow();
    }

    public void shutdownProcedures() {
        // the shutdown procedure should only be triggered for debug mode, as we want the app to restart automatically and not lose any setting
        //
        OBLogger.log("OBSystemManager.shutdownProcedures");
    }


    public void toggleNavigationBar(final int value) {
        OBLogger.log("OBSystemsManager." + (value == 0 ? "enabling" : "disabling") + " navigation bar");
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
            OBLogger.log("OBSystemsManager.output from toggleNavigationBar: " + output);
            //
            if (output.contains(String.format("%s", value))) {
                OBLogger.log("OBSystemsManager.toggleNavigationBar. the system value is the same. nothing to do here");
                return;
            }
            command = "su -c 'setprop qemu.hw.mainkeys " + value + "; stop; start'";
            OBLogger.log("OBSystemsManager.running:" + command);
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
                OBLogger.log("OBSystemsManager.toggleNavigationBar.output from process: " + output);
            } catch (Exception e) {
                OBLogger.log("OBSystemsManager.toggleNavigationBar. unable to execute command. Device is probably not rooted");
            }
        } catch (Exception e) {
            OBLogger.log("OBSystemsManager.toggleNagivationBar. exception caught");
//            e.printStackTrace();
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
        OBLogger.log("OBSystemsManager.disableStatusBar");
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
            OBLogger.log("OBSystemsManager.runShellCommand.exception caught: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void restartApp() {
        Intent intent = new Intent(activity, activity.getClass());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        System.exit(0);
    }

}
