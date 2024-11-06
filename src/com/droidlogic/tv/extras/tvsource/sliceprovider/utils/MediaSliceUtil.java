package com.droidlogic.tv.extras.tvsource.sliceprovider.utils;

import android.content.Context;
import android.os.SystemProperties;
import android.net.Uri;
import com.droidlogic.tv.extras.R;
import com.droidlogic.tv.extras.parental.sliceprovider.ParentalControlsConstants;
import com.droidlogic.tv.extras.tvsource.sliceprovider.MediaSliceConstants;

public class MediaSliceUtil {
    public static String getFirstSegment(Uri uri) {
        if (uri.getPathSegments().size() > 0) {
            return uri.getPathSegments().get(0);
        }
        return null;
    }

    public static String generateTargetSliceUri(String path) {
        switch (path) {
            case MediaSliceConstants.MATCH_CONTENT_PATH:
            case MediaSliceConstants.RESOLUTION_PATH:
            case MediaSliceConstants.HDR_FORMAT_PREFERENCE_PATH:
            case MediaSliceConstants.COLOR_ATTRIBUTE_PATH:
            case MediaSliceConstants.DOLBY_VISION_MODE_PATH:
                return "content://" + MediaSliceConstants.HDR_AUTHORITY + "/" + path;
            case MediaSliceConstants.ADVANCED_SOUND_SETTINGS_PATH:
            case MediaSliceConstants.ADVANCED_SOUND_SETTINGS_FORMAT_SELECTION_PATH:
                return "content://" + MediaSliceConstants.ADVANCED_SOUND_AUTHORITY + "/" + path;
            case MediaSliceConstants.CHANNELS_PATH:
            case MediaSliceConstants.CHANNEL_SCAN_MODE_PATH:
            case MediaSliceConstants.CHANNEL_SCAN_PATH:
                return "content://" + MediaSliceConstants.CHANNELS_AND_INPUTS + "/" + path;
            case MediaSliceConstants.EXTERNAL_INPUTS_PATH:
                return "content://" + MediaSliceConstants.INPUT_SETTINGS_AUTHORITY + "/" + MediaSliceConstants.PATH_INPUTS;
            case MediaSliceConstants.CHANNEL_PARENTAL_CONTROL:
                return "content://" + ParentalControlsConstants.INPUT_SETTINGS_AUTHORITY + "/" + path;
            default:
                throw new IllegalStateException("Unexpected value: " + path);
        }
    }

    public static String generateKeyFromSurroundSoundFormatId(Context context, int formatId) {
        return context.getString(R.string.surround_sound_format_key_prefix) + formatId;
    }

    public static int fetchSurroundSoundFormatIdFromKey(Context context, String key) {
        return Integer.parseInt(
                key.replace(context.getString(R.string.surround_sound_format_key_prefix), ""));
    }

    public static boolean CanDebug() {
        return SystemProperties.getBoolean("sys.setting.debug", false);
    }

}
