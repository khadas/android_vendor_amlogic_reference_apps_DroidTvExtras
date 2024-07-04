package com.droidlogic.tv.extras.displaysound.sliceprovider.utils;

import android.net.Uri;

public class MediaSliceUtil {
    public static String getFirstSegment(Uri uri) {
        if (uri.getPathSegments().size() > 0) {
            return uri.getPathSegments().get(0);
        }
        return null;
    }
}
