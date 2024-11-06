package com.droidlogic.tv.extras.parental.sliceprovider;

import android.content.Context;

import com.droidlogic.tv.extras.parental.ContentRatingsManager;
import com.droidlogic.tv.extras.parental.ContentRatingSystem;
import com.droidlogic.tv.extras.parental.ParentalControlSettings;
import com.droidlogic.tv.extras.parental.utils.TvSettings;

import java.util.List;
import java.util.Locale;

public class ParentalControlsManager {
    private Context mContext;
    private static volatile ParentalControlsManager mParentalControlsManager;
    private ParentalControlSettings mParentalControlSettings;
    private ContentRatingsManager mContentRatingsManager;

    public static ParentalControlsManager getParentalControlsManager(final Context context) {
        if (mParentalControlsManager == null) {
            synchronized (ParentalControlsManager.class) {
                if (mParentalControlsManager == null) {
                    mParentalControlsManager = new ParentalControlsManager(context);
                }
            }
        }
        return mParentalControlsManager;
    }
    public ParentalControlsManager(Context context) {
        mContext = context;
        mParentalControlSettings = new ParentalControlSettings(mContext);
        mContentRatingsManager = new ContentRatingsManager(mContext);
    }

    public ParentalControlSettings getParentalControlSettings() {
        return mParentalControlSettings;
    }

    public ContentRatingsManager getContentRatingsManager() {
        return mContentRatingsManager;
    }

    public void setDefaultRatingSystemsIfNeeded() {
        if (TvSettings.isContentRatingSystemSet(mContext)) {
            return;
        }
        // Sets the default if the content rating system has never been set.
        List<ContentRatingSystem> contentRatingSystems = getContentRatingsManager().getContentRatingSystems();
        ContentRatingsManager manager = getContentRatingsManager();
        ParentalControlSettings settings = getParentalControlSettings();
        for (ContentRatingSystem s : contentRatingSystems) {
            if (!s.isCustom()
                    && s.getCountries() != null
                    && s.getCountries().contains(Locale.getDefault().getCountry())) {
                settings.setContentRatingSystemEnabled(manager, s, true);
            }
        }
    }
}
