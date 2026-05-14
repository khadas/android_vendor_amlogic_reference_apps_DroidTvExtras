// Copyright 2024 Google Inc. All Rights Reserved.

package com.droidlogic.tv.extras.displaysound.sliceprovider;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.*;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import com.droidlogic.tv.extras.R;

import java.lang.ref.WeakReference;

import static com.android.tv.twopanelsettings.slices.SlicesConstants.EXTRA_PREFERENCE_KEY;

public class DisplaySoundActivity extends Activity {
    private static final String TAG = "DisplaySoundActivity";

    private static final String FOCUS_PREF_DISPLAY = "device_display_key";
    private static final String FOCUS_PREF_SCREEN = "device_screen_key";
    private static final String FOCUS_PREF_SOUND = "device_sound_key";
    private static final String FOCUS_PREF_AUDIO_OUTPUT = "device_audio_output_key";

    private static final String DISPATCH_PACKAGE = "com.android.tv.dashboardintegration";
    private static final String DISPATCH_ACTIVITY_PICTURE = "com.android.tv.dashboardintegration.PictureActivity";
    private static final String SCREEN_ACTIVITY_PICTURE = "com.android.tv.dashboardintegration.ScreenActivity";
    private static final String DISPATCH_ACTIVITY_AUDIO = "com.android.tv.dashboardintegration.AudioActivity";

    private static final String SYSTEMUI_PACKAGE = "com.android.systemui";
    private static final String DISPATCH_ACTIVITY_AUDIO_OUTPUT = "com.android.systemui.tv.media.TvMediaOutputDialogActivity";
    private static final String DISPATCH_TV_MEDIA_OUTPUT_DIALOG_ACTION = "com.android.systemui.TV_MEDIA_OUTPUT_DIALOG";

    private static final String IntentFilter_PICTURE_DISPATCH = "com.android.tv.dashboard.action.PICTURE_DISPATCH";
    private static final String IntentFilter_SOUND_DISPATCH = "com.android.tv.dashboard.action.SOUND_DISPATCH";
    private static final String IntentFilter_AUTO_PUT_DISPATCH = "com.android.tv.dashboard.action.AUTO_PUT_DISPATCH";

    private BroadcastReceiver mReceiverDashboardCallback;

    private static class ReceiverDashboardCallback extends BroadcastReceiver {
        private final WeakReference<Activity> mActivity;

        public ReceiverDashboardCallback(Activity activity) {
            mActivity = new WeakReference<>(activity);
        }

        @Override
        public void onReceive(Context context, Intent intent) {
            Log.d(TAG, "intent: " + intent);
            if (IntentFilter_PICTURE_DISPATCH.equals(intent.getAction())
                    || IntentFilter_SOUND_DISPATCH.equals(intent.getAction())
                    || IntentFilter_AUTO_PUT_DISPATCH.equals(intent.getAction())) {

                Activity activity = mActivity.get();
                Log.d(TAG, "activity is null : " + (activity != null));
                if (activity != null) {
                    ActivityManager activityManager = activity.getSystemService(ActivityManager.class);
                    activityManager.moveTaskToFront(activity.getTaskId(), 0);
                    Log.d(TAG, "moveTaskToFront");
                    activity.finish();
                }
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.display_sound_dispatch);
/*        mReceiverDashboardCallback = new ReceiverDashboardCallback(this);

        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(IntentFilter_PICTURE_DISPATCH);
        intentFilter.addAction(IntentFilter_SOUND_DISPATCH);
        intentFilter.addAction(IntentFilter_AUTO_PUT_DISPATCH);
        registerReceiver(mReceiverDashboardCallback, intentFilter, Context.RECEIVER_EXPORTED);
*/
        moveTaskToBack(true);
        String focusPreferences = getIntent().getStringExtra(EXTRA_PREFERENCE_KEY);
        Log.d(TAG, "focusPreferences: " + focusPreferences);

        startActivityDispatcher(focusPreferences);
        finishAndRemoveTask();
    }

    private void startActivityDispatcher(String focusPreferences) {
        Intent intent = new Intent();
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (FOCUS_PREF_DISPLAY.equals(focusPreferences)) {
            intent.setComponent(new ComponentName(DISPATCH_PACKAGE, DISPATCH_ACTIVITY_PICTURE));
        } else if (FOCUS_PREF_SCREEN.equals(focusPreferences)) {
            intent.setComponent(new ComponentName(DISPATCH_PACKAGE, SCREEN_ACTIVITY_PICTURE));
        } else if (FOCUS_PREF_SOUND.equals(focusPreferences)) {
            intent.setComponent(new ComponentName(DISPATCH_PACKAGE, DISPATCH_ACTIVITY_AUDIO));
        } else if (FOCUS_PREF_AUDIO_OUTPUT.equals(focusPreferences)) {
            intent.setAction(DISPATCH_TV_MEDIA_OUTPUT_DIALOG_ACTION);
            intent.addCategory(Intent.CATEGORY_DEFAULT);
        }

        try {
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "startActivityDispatcher error: " + e);
        }
    }

    @Override
    protected void onDestroy() {
/*       unregisterReceiver(mReceiverDashboardCallback);
        mReceiverDashboardCallback = null;
        */
        super.onDestroy();
        Log.d(TAG, "onDestroy: ");
    }

    private void startPowerEnergyActivityAsSlices() {
        Intent intent = new Intent("android.settings.SLICE_SETTINGS");
        String sliceUri = "content://com.google.android.apps.tv.launcherx.sliceprovider/power_boot_resume";
        intent.putExtra("slice_uri", sliceUri);
        startActivity(intent);
    }
}
