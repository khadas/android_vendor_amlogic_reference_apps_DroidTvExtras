package com.droidlogic.tv.extras.tvsource.sliceprovider.manager;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.media.tv.TvInputManager;
import android.text.TextUtils;
import android.media.tv.TvInputInfo;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;

import com.droidlogic.app.tv.DroidLogicTvUtils;
import com.droidlogic.app.tv.TvScanConfig;
import com.droidlogic.tv.extras.R;

public class ChannelsManager {
    public static final String COMMAND_CHANNEL_SCAN = "channel_scan";
    public static final String ACTION_SETUP_INPUTS = "com.android.setupwizard.action.HOOK_END";
    public static final String EXTRA_QUICK_CHANNEL_SEARCH = "extra_quick_channel_search";
    public static final String EXTRA_QUICK_CHANNEL_SEARCH_MODE = "extra_antenna_type";
    public static final String EXTRA_QUICK_CHANNEL_SEARCH_FROM = "extra_search_from";
    public static final String EXTRA_SELECT_INSTALL_MODE = "extra_select_install_mode";
    private static final int MSG_GET_CURRENT_SEARCH_TYPE = 2;
    private static volatile ChannelsManager mChannelsManager;
    private final Context mContext;
    public ChannelsManager(Context context) {
        mContext = context;
    }


    public static ChannelsManager getChannelsManager(Context context) {
        if (mChannelsManager == null) {
            synchronized (ChannelsManager.class) {
                if (mChannelsManager == null) {
                    mChannelsManager = new ChannelsManager(context);
                }
            }
        }
        return mChannelsManager;
    }

    public void startSetupActivity(TvInputInfo input) {
        if (input != null) {
            Intent intent = new Intent(ACTION_SETUP_INPUTS);
            intent.putExtra(TvInputInfo.EXTRA_INPUT_ID, input.getId());
            intent.putExtra(EXTRA_QUICK_CHANNEL_SEARCH_FROM, "settings");
            intent.putExtra(EXTRA_SELECT_INSTALL_MODE, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            mContext.startActivity(intent);
        }
    }

}
