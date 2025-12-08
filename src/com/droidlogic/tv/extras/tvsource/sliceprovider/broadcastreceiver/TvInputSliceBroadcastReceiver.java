package com.droidlogic.tv.extras.tvsource.sliceprovider.broadcastreceiver;

import static com.android.tv.twopanelsettings.slices.SlicesConstants.EXTRA_PREFERENCE_KEY;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.tv.TvInputInfo;
import android.net.Uri;

import com.droidlogic.tv.extras.tvsource.sliceprovider.InputLockForwardActivity;
import com.droidlogic.tv.extras.tvsource.sliceprovider.MediaSliceConstants;
import com.droidlogic.tv.extras.tvsource.sliceprovider.manager.TvInputContentManager;
import com.droidlogic.tv.extras.R;


import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;

public class TvInputSliceBroadcastReceiver extends BroadcastReceiver {
    private static final String TAG = TvInputSliceBroadcastReceiver.class.getSimpleName();
    private TvInputContentManager mTvInputContentManager;
    private static final String KEY_LOCK_OR_UNLOCK_INPUT_ID = "lock_or_unlock_input_id";
    public static final String ACTION_PARENTAL_CONTROL_SETTINGS = "com.google.android.tv.inputplayer.PARENTAL_CONTROL";
    public static final String ACTION_SETUP_INPUTS = "com.android.setupwizard.action.HOOK_END";
    public static final String EXTRA_QUICK_CHANNEL_SEARCH_FROM = "extra_search_from";
    public static final String EXTRA_SELECT_INSTALL_MODE = "extra_select_install_mode";

    @Override
    public void onReceive(Context context, Intent intent) {
        final String action = intent.getAction();
        logDebug(TAG, true, "onBindSlice: " + action);
        if (mTvInputContentManager == null) {
            mTvInputContentManager = TvInputContentManager.getTvInputContentManager(context);
        }
        if (MediaSliceConstants.CHANNELS_AND_INPUTS.equals(action)) {
            String key = intent.getStringExtra(EXTRA_PREFERENCE_KEY);
            mTvInputContentManager.setTvInputSource(key);
            context.getContentResolver().notifyChange(MediaSliceConstants.CHANNELS_AND_INPUTS_URI, null);
        }
    }

    public static PendingIntent getLockOrUnlockInputIntent(
            Context context, Uri sliceUri, String inputId, String inputName, boolean isLocked) {
        final String title = isLocked
                ? context.getString(R.string.secure_input_title_fmt, inputName)
                : context.getString(R.string.unsecure_input_title_fmt, inputName);
        final String desc = isLocked
                ? context.getString(R.string.secure_input_desc_fmt, inputName)
                : context.getString(R.string.unsecure_input_desc_fmt, inputName);
        final Uri sliceUriWithQuery =
                sliceUri.buildUpon()
                        .appendQueryParameter(KEY_LOCK_OR_UNLOCK_INPUT_ID, inputId)
                        .build();
        final Intent startIntent =
                InputLockForwardActivity.getStartIntent(context, title, desc, isLocked, sliceUriWithQuery);

        return PendingIntent.getActivity(context, 0, startIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    public static PendingIntent getParentalControlInputIntent(Context context, Uri sliceUri) {
        Intent intent = new Intent(ACTION_PARENTAL_CONTROL_SETTINGS);
        PackageManager pm = context.getPackageManager();
        ResolveInfo resolveInfo = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);

        if (resolveInfo != null) {
            ActivityInfo activityInfo = resolveInfo.activityInfo;
            ComponentName componentName = new ComponentName(
                    activityInfo.applicationInfo.packageName, activityInfo.name);
            intent.setComponent(componentName);

            PendingIntent pendingIntent =
                    PendingIntent.getActivity(
                            context,
                            0,
                            intent,
                            PendingIntent.FLAG_IMMUTABLE
                                    | PendingIntent.FLAG_UPDATE_CURRENT);
            return pendingIntent;
        }
        return null;
    }

    public static PendingIntent getChannelScanIntent(Context context, Uri sliceUri) {
        Intent intent = new Intent(ACTION_SETUP_INPUTS);
        PackageManager pm = context.getPackageManager();
        ResolveInfo resolveInfo = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);

        if (resolveInfo != null) {
            ActivityInfo activityInfo = resolveInfo.activityInfo;
            ComponentName componentName = new ComponentName(
                    activityInfo.applicationInfo.packageName, activityInfo.name);
            intent.setComponent(componentName);
            intent.putExtra(TvInputInfo.EXTRA_INPUT_ID, TvInputContentManager.getTvInputContentManager(context).getTunerInputInfo().getId());
            intent.putExtra(EXTRA_QUICK_CHANNEL_SEARCH_FROM, "settings");
            intent.putExtra(EXTRA_SELECT_INSTALL_MODE, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            PendingIntent pendingIntent =
                    PendingIntent.getActivity(
                            context,
                            0,
                            intent,
                            PendingIntent.FLAG_IMMUTABLE
                                    | PendingIntent.FLAG_UPDATE_CURRENT);
            return pendingIntent;
        }
        return null;
    }
}
