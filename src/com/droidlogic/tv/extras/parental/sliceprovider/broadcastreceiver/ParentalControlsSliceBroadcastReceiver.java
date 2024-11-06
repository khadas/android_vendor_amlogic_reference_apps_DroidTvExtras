package com.droidlogic.tv.extras.parental.sliceprovider.broadcastreceiver;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import com.droidlogic.tv.extras.parental.ContentRatingSystem;
import com.droidlogic.tv.extras.parental.ContentRatingsManager;
import com.droidlogic.tv.extras.parental.ParentalControlSettings;
import com.droidlogic.tv.extras.parental.sliceprovider.ParentalControlsManager;
import com.droidlogic.tv.extras.parental.utils.TvSettings;

import java.util.ArrayList;
import java.util.List;

import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;

public class ParentalControlsSliceBroadcastReceiver extends BroadcastReceiver {
    private static final String ACTION_SELECT_RATING_SYSTEMS = "action_select_rating_systems";
    private static final String ACTION_SET_PARENTAL_CONTROL_ENABLE = "action_set_parental_controls_enabled";
    private static final String ACTION_SELECT_RATING = "action_select_rating";
    private static final String ACTION_SELECT_SUB_RATING = "action_select_sub_rating";
    private static final String ACTION_SELECT_RRT_RATING = "action_select_rrt_rating";
    private static final String ACTION_DOWNLOAD_RATINGS = "action_download_ratings";
    private static final String KEY_SELECT_RATING_SYSTEM_ID = "key_select_rating_system_id";
    private static final String KEY_SELECT_RATING_NAME = "key_select_rating_name";
    private static final String KEY_SELECT_SUB_RATING_NAME = "key_select_sub_rating_name";
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Uri data = intent.getData();
        ContentRatingsManager contentRatingsManager = ParentalControlsManager.getParentalControlsManager(context).getContentRatingsManager();
        ParentalControlSettings parentalControlSettings = ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings();
        logDebug("ParentalControlsSliceBroadcastReceiver", true, "action: " + action);
        switch (action) {
            case ACTION_SET_PARENTAL_CONTROL_ENABLE:
                parentalControlSettings.setParentalControlsEnabled(!parentalControlSettings.isParentalControlsEnabled());
                context.getContentResolver().notifyChange(data, null);
                break;
            case ACTION_SELECT_RATING_SYSTEMS:
                String id = data.getQueryParameter(KEY_SELECT_RATING_SYSTEM_ID).toString();
                parentalControlSettings
                        .setContentRatingSystemEnabled(contentRatingsManager, id, !TvSettings.hasContentRatingSystem(context, id));
                context.getContentResolver().notifyChange(data, null);
                break;
            case ACTION_SELECT_RATING:
                ContentRatingSystem contentRatingSystem = contentRatingsManager.getContentRatingSystem(data.getQueryParameter(KEY_SELECT_RATING_SYSTEM_ID).toString());
                ContentRatingSystem.Rating rating = contentRatingSystem.getRating(data.getQueryParameter(KEY_SELECT_RATING_NAME).toString());
                boolean isChecked = !parentalControlSettings.isRatingBlocked(contentRatingSystem,rating);
                parentalControlSettings.setRatingBlocked(
                        contentRatingSystem, rating, isChecked);
                parentalControlSettings.updateContentRatingSystemOrder(contentRatingSystem, rating, isChecked);
                for (ContentRatingSystem.SubRating subRating : rating.getSubRatings()) {
                    parentalControlSettings.setSubRatingBlocked(contentRatingSystem, rating, subRating, isChecked);
                }
                context.getContentResolver().notifyChange(data, null);
                break;
            case ACTION_SELECT_SUB_RATING:
                ContentRatingSystem contentRatingSystem1 = contentRatingsManager.getContentRatingSystem(data.getQueryParameter(KEY_SELECT_RATING_SYSTEM_ID).toString());
                ContentRatingSystem.Rating rating1 = contentRatingSystem1.getRating(data.getQueryParameter(KEY_SELECT_RATING_NAME).toString());
                ContentRatingSystem.SubRating subRating = rating1.getSubRating(data.getQueryParameter(KEY_SELECT_SUB_RATING_NAME).toString());
                parentalControlSettings.setSubRatingBlocked(contentRatingSystem1, rating1, subRating, !parentalControlSettings.isSubRatingEnabled(contentRatingSystem1, rating1, subRating));
                context.getContentResolver().notifyChange(data, null);
                break;
            case ACTION_DOWNLOAD_RATINGS:
                contentRatingsManager.updateRRT5(data);
                break;
            case ACTION_SELECT_RRT_RATING:
                ContentRatingSystem contentRatingSystem2 = contentRatingsManager.getRRT5ContentRatingSystem(data.getQueryParameter(KEY_SELECT_RATING_SYSTEM_ID).toString());
                if (contentRatingSystem2 != null) {
                    ContentRatingSystem.Rating rating2 = contentRatingSystem2.getRating(data.getQueryParameter(KEY_SELECT_RATING_NAME).toString());
                    boolean isChecked1 = !parentalControlSettings.isRatingBlocked(contentRatingSystem2, rating2);
                    parentalControlSettings.setRatingBlocked(
                            contentRatingSystem2, rating2, isChecked1);
                    parentalControlSettings.updateContentRatingSystemOrder(contentRatingSystem2, rating2, isChecked1);
                }
                context.getContentResolver().notifyChange(data, null);
                break;
            default:
                break;
        }
    }

    public static PendingIntent getParentControlEnabledIntent(Context context,Uri sliceUri) {
        Intent intent = new Intent(context, ParentalControlsSliceBroadcastReceiver.class);
        intent.setAction(ACTION_SET_PARENTAL_CONTROL_ENABLE);
        intent.setData(sliceUri);

        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    public static PendingIntent getRatingSystemIntent(Context context,Uri sliceUri, ContentRatingSystem contentRatingSystem) {
        Intent intent = new Intent(context, ParentalControlsSliceBroadcastReceiver.class);
        final Uri sliceUriWithQuery =
                sliceUri.buildUpon()
                        .appendQueryParameter(KEY_SELECT_RATING_SYSTEM_ID, contentRatingSystem.getId())
                        .build();
        intent.setAction(ACTION_SELECT_RATING_SYSTEMS);
        intent.setData(sliceUriWithQuery);

        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    public static PendingIntent getRatingSelectIntent(
            Context context, Uri sliceUri, ContentRatingSystem contentRatingSystem, ContentRatingSystem.Rating rating) {
        Intent intent = new Intent(context, ParentalControlsSliceBroadcastReceiver.class);
        final Uri sliceUriWithQuery =
                sliceUri.buildUpon()
                        .appendQueryParameter(KEY_SELECT_RATING_SYSTEM_ID, contentRatingSystem.getId())
                        .appendQueryParameter(KEY_SELECT_RATING_NAME, rating.getName())
                        .build();
        intent.setAction(ACTION_SELECT_RATING);
        intent.setData(sliceUriWithQuery);

        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    public static PendingIntent getSubRatingSelectIntent(
            Context context, Uri sliceUri, ContentRatingSystem contentRatingSystem, ContentRatingSystem.Rating rating, ContentRatingSystem.SubRating subRating) {
        Intent intent = new Intent(context, ParentalControlsSliceBroadcastReceiver.class);
        final Uri sliceUriWithQuery =
                sliceUri.buildUpon()
                        .appendQueryParameter(KEY_SELECT_RATING_SYSTEM_ID, contentRatingSystem.getId())
                        .appendQueryParameter(KEY_SELECT_RATING_NAME, rating.getName())
                        .appendQueryParameter(KEY_SELECT_SUB_RATING_NAME, subRating.getName())
                        .build();
        intent.setAction(ACTION_SELECT_SUB_RATING);
        intent.setData(sliceUriWithQuery);

        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    public static PendingIntent getRRTRatingSelectIntent(
            Context context, Uri sliceUri, ContentRatingSystem contentRatingSystem, ContentRatingSystem.Rating rating) {
        Intent intent = new Intent(context, ParentalControlsSliceBroadcastReceiver.class);
        final Uri sliceUriWithQuery =
                sliceUri.buildUpon()
                        .appendQueryParameter(KEY_SELECT_RATING_SYSTEM_ID, contentRatingSystem.getId())
                        .appendQueryParameter(KEY_SELECT_RATING_NAME, rating.getName())
                        .build();
        intent.setAction(ACTION_SELECT_RRT_RATING);
        intent.setData(sliceUriWithQuery);

        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    public static PendingIntent getDownloadRatingsIntent(Context context, Uri sliceUri) {
        Intent intent = new Intent(context, ParentalControlsSliceBroadcastReceiver.class);
        intent.setAction(ACTION_DOWNLOAD_RATINGS);
        intent.setData(sliceUri);
        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }
}
