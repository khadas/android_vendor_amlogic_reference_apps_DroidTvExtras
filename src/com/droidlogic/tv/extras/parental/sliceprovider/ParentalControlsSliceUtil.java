package com.droidlogic.tv.extras.parental.sliceprovider;

import android.content.Context;
import android.content.ContentResolver;
import android.net.Uri;

public class ParentalControlsSliceUtil {
    public static String generateTargetSliceUri(String path) {
        switch (path) {
            case ParentalControlsConstants.PACKAGE_CONTROL:
            case ParentalControlsConstants.RATINGS_SYSTEMS:
            case ParentalControlsConstants.RATINGS:
            case ParentalControlsConstants.SUB_RATINGS:
            case ParentalControlsConstants.DOWNLOADED_RATINGS:
                return "content://" + ParentalControlsConstants.INPUT_SETTINGS_AUTHORITY + "/" + path;
            default:
                throw new IllegalStateException("Unexpected value: " + path);
        }
    }


    public static Uri getTargetSliceFromPath(String path) {
        return new Uri.Builder()
                .scheme(ContentResolver.SCHEME_CONTENT)
                .authority(ParentalControlsConstants.INPUT_SETTINGS_AUTHORITY)
                .appendPath(path)
                .build();
    }

    public static Uri getIndividualRatingNameTargetSliceUri(String ratingName, String ratingSystemId, String path) {
        return getTargetSliceFromPath(path)
                .buildUpon()
                .appendPath(ratingName)
                .appendPath(ratingSystemId)
                .build();
    }

    public static String getRatingNameFromUri(Uri sliceUri) {
        if (sliceUri.getPathSegments().size() >= 3) {
            return sliceUri.getPathSegments().get(1).split(" ")[0];
        }
        return null;
    }

    public static String getContentRatingSystemIdFromUri(Uri sliceUri) {
        if (sliceUri.getPathSegments().size() >= 3) {
            return sliceUri.getPathSegments().get(2).split(" ")[0];
        }
        return null;
    }
}
