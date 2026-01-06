// Copyright 2021 Google Inc. All Rights Reserved.

package com.droidlogic.tv.extras.displaysound.sliceprovider;

import android.content.Context;
import android.net.Uri;

import android.text.TextUtils;
import androidx.slice.Slice;
import androidx.slice.SliceProvider;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder.RowBuilder;
import com.droidlogic.tv.extras.displaysound.sliceprovider.utils.MediaSliceUtil;

import com.droidlogic.tv.extras.R;
import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;

public class DisplaySoundSliceProvider extends MediaSliceProvider {
    private static final String TAG = "DisplaySoundSliceProvider";

    @Override
    public boolean onCreateSliceProvider() {
        return true;
    }

    @Override
    public Slice onBindSlice(Uri sliceUri) {
        logDebug(TAG, true, "onBindSlice: " + sliceUri);
        switch (MediaSliceUtil.getFirstSegment(sliceUri)) {
            case MediaSliceConstants.DISPLAY_AND_SOUND:
                return createDisplaySoundSlice(sliceUri);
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
        super.shutdown();
    }

    private Slice createDisplaySoundSlice(Uri sliceUri) {
        final Context context = getContext();
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(context, sliceUri);
        psb.addScreenTitle(
                new RowBuilder()
                        .setTitle(context.getString(R.string.device_display_sound)));
        DisplaySoundSlice(sliceUri, psb);
        return psb.build();
    }

    private void DisplaySoundSlice(Uri sliceUri, PreferenceSliceBuilder psb) {
        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.device_display_key))
                        .setTitle(getContext().getString(R.string.device_display))
                        .setPendingIntent(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.DISPLAY_AND_SOUND_WARNING,
                                        DisplaySoundActivity.class)));

        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.device_screen_key))
                        .setTitle(getContext().getString(R.string.device_screen_title))
                        .setPendingIntent(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.DISPLAY_AND_SOUND_WARNING,
                                        DisplaySoundActivity.class)));

        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.device_sound_key))
                        .setTitle(getContext().getString(R.string.device_sound))
                        .setPendingIntent(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.DISPLAY_AND_SOUND_WARNING,
                                        DisplaySoundActivity.class)));


        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.device_audio_output_key))
                        .setTitle(getContext().getString(R.string.device_audio_output))
                        .setPendingIntent(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.DISPLAY_AND_SOUND_WARNING,
                                        DisplaySoundActivity.class)));
    }
}
