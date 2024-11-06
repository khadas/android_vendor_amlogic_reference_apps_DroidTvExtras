// Copyright 2021 Google Inc. All Rights Reserved.

package com.droidlogic.tv.extras.tvsource.sliceprovider;

import android.content.Context;
import android.content.res.Resources;
import android.hardware.hdmi.HdmiDeviceInfo;
import android.media.tv.TvInputInfo;
import android.net.Uri;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.VectorDrawable;
import android.text.TextUtils;
import android.os.Handler;
import android.os.UserHandle;


import androidx.core.graphics.drawable.IconCompat;
import androidx.slice.Slice;
import androidx.slice.SliceProvider;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder.RowBuilder;

import com.droidlogic.tv.extras.R;
import com.droidlogic.tv.extras.SettingsConstant;
import com.droidlogic.tv.extras.tvsource.sliceprovider.broadcastreceiver.TvInputSliceBroadcastReceiver;
import com.droidlogic.tv.extras.tvsource.sliceprovider.manager.ChannelsManager;
import com.droidlogic.tv.extras.tvsource.sliceprovider.manager.TvInputContentManager;
import com.droidlogic.tv.extras.tvsource.sliceprovider.utils.MediaSliceUtil;
import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;
import com.droidlogic.tv.extras.tvsource.sliceprovider.utils.InputLock;

import java.util.List;
import java.util.ArrayList;

/* Sample codes to provides Channels and Inputs settings by SliceProvider. In the OEM devices,
 * this SliceProvider can be provided by the Live Channels app too.
 */

public class TvInputSliceProvider extends MediaSliceProvider {
    private static final String TAG = "TvInputSliceProvider";
    private TvInputContentManager mTvInputContentManager;

    private static final String KEY_CHANNELS = "channels";
    private static final String KEY_EXTERNAL_INPUTS = "external_inputs";

    private static final String KEY_CHANNEL_INSTALLATION_MODE = "channel_installation_mode";
    private static final String KEY_CHANNEL_SCAN = "channel_scan";
    private static final String KEY_CHANNEL_PARENTAL_CONTROL = "channel_parental_control";
    private static final String KEY_CHANNEL_PIN_LOCK = "channel_pin_lock";
    private static final String INPUT_SOURCE_GOOGLE_HOME_KEY = "home";
    private static final int LOGICAL_ADDRESS_AUDIO_SYSTEM = 5;
    private Handler mHandler = new Handler();
    private ChannelsManager mChannelsManager;

    @Override
    public boolean onCreateSliceProvider() {
        logDebug(TAG, true, "onCreateSliceProvider");
        mChannelsManager = ChannelsManager.getChannelsManager(getContext());
        return true;
    }

    @Override
    public Slice onBindSlice(Uri sliceUri) {
        logDebug(TAG, true, "onBindSlice: " + sliceUri);
        switch (MediaSliceUtil.getFirstSegment(sliceUri)) {
            case MediaSliceConstants.CHANNELS_AND_INPUTS_PATH:
                return createChannelsAndInputsSlice(sliceUri);
            case MediaSliceConstants.CHANNELS_PATH:
                return createChannelsSlice(sliceUri);
            case MediaSliceConstants.CHANNEL_SCAN_MODE_PATH:
                return createChannelScanModesSlice(sliceUri);
            default:
                return null;
        }
    }


    @Override
    public void onSliceUnpinned(Uri sliceUri) {
        logDebug(TAG, true, "onSliceUnpinned: " + sliceUri);
    }

    @Override
    public void shutdown() {
        mTvInputContentManager.shutdown(getContext());
        mTvInputContentManager = null;
        super.shutdown();
    }

    private Slice createChannelsAndInputsSlice(Uri sliceUri) {
        final Context context = getContext();
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(context, sliceUri);
        if (!TvInputContentManager.isInit()) {
            mHandler.post(
                    () -> {
                        mTvInputContentManager = TvInputContentManager
                                .getTvInputContentManager(context);
                        context.getContentResolver().notifyChange(sliceUri, null);
                    });
            logDebug(TAG, true, "createChannelsAndInputsSlice: notify change!");
            return psb.build();
        }

        if (mTvInputContentManager.getInputSourceSupportList() == null) {
            logDebug(TAG, true, "Hide Channels & Inputs!");
            psb.addPreference(
                    new RowBuilder()
                            .setTitle("No Signal Source")
                            .setSelectable(false));
            return psb.build();
        }
        if (SettingsConstant.isGtvPanelTvProduct(getContext())) {
            addChannelsAndExternalInputs(psb);
        } else {
            psb.addScreenTitle(
                    new RowBuilder()
                            .setTitle(context.getString(R.string.channels_and_inputs))
                            .setSubtitle(context.getString(R.string.channels_and_inputs_summary)));
            updateChannelsAndInputsDetails(psb);
        }
        return psb.build();
    }

    private void addChannelsAndExternalInputs(PreferenceSliceBuilder psb) {
        List<PreferenceSliceBuilder.RowBuilder> preferences = new ArrayList<>();
        PreferenceSliceBuilder.RowBuilder channelsRowBuilder =
                new RowBuilder()
                        .setKey(KEY_CHANNELS)
                        .setTitle(getContext().getString(R.string.title_channels))
                        .setSubtitle(getContext().getString(R.string.summary_channels))
                        .setTargetSliceUri(
                                MediaSliceUtil.generateTargetSliceUri(
                                        MediaSliceConstants.CHANNELS_PATH));
        preferences.add(channelsRowBuilder);

        PreferenceSliceBuilder.RowBuilder inputsRowBuilder =
                new RowBuilder()
                        .setKey(KEY_EXTERNAL_INPUTS)
                        .setTitle(getContext().getString(R.string.title_external_inputs))
                        .setSubtitle(getContext().getString(R.string.summary_external_inputs))
                        .setTargetSliceUri(
                                MediaSliceUtil.generateTargetSliceUri(
                                        MediaSliceConstants.EXTERNAL_INPUTS_PATH));
        preferences.add(inputsRowBuilder);
        for (PreferenceSliceBuilder.RowBuilder rowBuilder : preferences) {
            psb.addPreference(rowBuilder);
        }
    }

    private void updateChannelsAndInputsDetails(PreferenceSliceBuilder psb) {
        final Context themedContext = TvInputContentManager.mContext;
        List<TvInputInfo> inputSourceSupportList = mTvInputContentManager
                .getInputSourceSupportList();
        List<HdmiDeviceInfo> hdmiList = mTvInputContentManager.getHdmiList();
        HdmiDeviceInfo audioSystem = mTvInputContentManager.getOrigHdmiDevice(
                LOGICAL_ADDRESS_AUDIO_SYSTEM, hdmiList);
        String currentInputSource = mTvInputContentManager.getCurrentInputSource();

        logDebug(TAG, true, "inputSourceList: " + inputSourceSupportList);
        logDebug(TAG, true, "currentInputSource: " + currentInputSource);

        updateInputGoogleTvHome(psb, currentInputSource); // add Google Tv home source
        for (TvInputInfo input : inputSourceSupportList) {
            logDebug(TAG, false, "updateChannelsAndInputsDetails: inputId = " + input.getId());
            psb.addPreference(
                    new RowBuilder()
                            .setKey(input.getId())
                            .setTitle(mTvInputContentManager
                                    .getTitle(themedContext, input, audioSystem, hdmiList))
                            .addRadioButton(
                                    generatePendingIntent(
                                            getContext(),
                                            MediaSliceConstants.CHANNELS_AND_INPUTS,
                                            TvInputSliceBroadcastReceiver.class),
                                    input.getId().equals(currentInputSource),
                                    getContext().getString(R.string.hdr_resolution_radio_group_name)));
        }
    }

    private void updateInputGoogleTvHome(PreferenceSliceBuilder psb, String currentInputSource) {
        psb.addPreference(
                new RowBuilder()
                        .setKey(INPUT_SOURCE_GOOGLE_HOME_KEY)
                        .setTitle(getContext().getString(R.string.channels_and_inputs_home_google_title))
                        .addRadioButton(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.CHANNELS_AND_INPUTS,
                                        TvInputSliceBroadcastReceiver.class),
                                INPUT_SOURCE_GOOGLE_HOME_KEY.equals(currentInputSource),
                                getContext().getString(R.string.hdr_resolution_radio_group_name)));
    }

    private Slice createChannelsSlice(Uri sliceUri) {
        final Context context = getContext();
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(context, sliceUri);
        psb.addScreenTitle(new RowBuilder().setTitle(getContext().getString(R.string.title_channels)));
        updateChannelsDetails(sliceUri, psb);
        return psb.build();
    }

    private void updateChannelsDetails(Uri sliceUri, PreferenceSliceBuilder psb) {
        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_CHANNEL_SCAN)
                        .setTitle(getContext().getString(R.string.title_channel_scan))
                        .setInfoTitleIcon(IconCompat.createWithResource(
                                getContext(), R.drawable.settingslib_ic_info_outline_24))
                        .setInfoTitle(getContext().getString(R.string.title_channel_scan))
                        .setInfoSummary(getContext().getString(R.string.summary_channel_scan))
                        .setPendingIntent(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.CHANNEL_SCAN_PATH,
                                        TvInputSliceBroadcastReceiver.class)));

        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_CHANNEL_PARENTAL_CONTROL)
                        .setTitle(getContext().getString(R.string.title_rating_lock))
                        .setInfoTitleIcon(IconCompat.createWithResource(
                                getContext(), R.drawable.settingslib_ic_info_outline_24))
                        .setInfoTitle(getContext().getString(R.string.title_rating_lock))
                        .setInfoSummary(getContext().getString(R.string.summary_rating_lock))
                        .setPendingIntent(TvInputSliceBroadcastReceiver.getParentalControlInputIntent(getContext(), sliceUri)));

        TvInputInfo mTunerInputInfo = mTvInputContentManager.getTunerInputInfo();
        final boolean isLocked = InputLock.isLocked(getContext(), mTunerInputInfo.getId(), UserHandle.USER_SYSTEM);
        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_CHANNEL_PIN_LOCK)
                        .setTitle(getContext().getString(R.string.title_lock_input))
                        .setInfoTitleIcon(IconCompat.createWithResource(
                                getContext(), R.drawable.settingslib_ic_info_outline_24))
                        .setInfoTitle(getContext().getString(R.string.title_lock_input))
                        .setInfoSummary(getContext().getString(R.string.summary_lock_input))
                        .addSwitch(
                                TvInputSliceBroadcastReceiver.getLockOrUnlockInputIntent(
                                        getContext(), sliceUri, mTunerInputInfo.getId(), getContext().getString(R.string.label_live_tv), !isLocked),
                                isLocked));
    }

    private Slice createChannelScanModesSlice(Uri sliceUri) {
        final Context context = getContext();
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(context, sliceUri);
        psb.addScreenTitle(
                new RowBuilder()
                        .setTitle(getContext().getString(R.string.title_channel_scan)));
        updateChannelScanModesDetails(psb);
        return psb.build();
    }

    private void updateChannelScanModesDetails(PreferenceSliceBuilder psb) {
        String[] channelModes = getContext().getResources().getStringArray(R.array.search_mode_array);
        for (String mode : channelModes) {
            psb.addPreference(
                    new RowBuilder()
                            .setKey(mode)
                            .setTitle(mode)
                            .setInfoTitleIcon(IconCompat.createWithResource(
                                    getContext(), R.drawable.settingslib_ic_info_outline_24))
                            .setInfoTitle(getContext().getString(R.string.title_select_installation_mode))
                            .setInfoSummary(getContext().getString(R.string.summary_channel_search_mode_fmt, mode))
                            .setPendingIntent(
                                    generatePendingIntent(
                                            getContext(),
                                            MediaSliceConstants.CHANNEL_SCAN_MODE_PATH,
                                            TvInputSliceBroadcastReceiver.class)));
        }
    }
}
