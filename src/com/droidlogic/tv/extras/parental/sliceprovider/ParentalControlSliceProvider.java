package com.droidlogic.tv.extras.parental.sliceprovider;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.slice.Slice;
import androidx.slice.SliceManager;
import androidx.slice.SliceProvider;
import android.content.ContentResolver;
import androidx.core.graphics.drawable.IconCompat;

import com.droidlogic.tv.extras.R;
import com.droidlogic.tv.extras.parental.ContentRatingSystem;
import com.droidlogic.tv.extras.parental.ContentRatingsManager;
import com.droidlogic.tv.extras.parental.ParentalControlSettings;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder.RowBuilder;
import android.os.StrictMode;
import com.droidlogic.tv.extras.parental.sliceprovider.broadcastreceiver.ParentalControlsSliceBroadcastReceiver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;

public class ParentalControlSliceProvider extends SliceProvider {
    public static final String TV_SETTINGS_PACKAGE_NAME = "com.android.tv.settings";
    private static final String KEY_GROUP_SUB_RATING = "group_sub_ratings";
    private static final String KEY_GROUP_RATING = "group_ratings";
    private static final String KEY_GROUP_RRT5 = "group_rrt5";
    private static final String KEY_PARENTAL_CONTROL_PREFIX  = "parentalControlPref:";
    private static final String KEY_RATING_SYSTEM_PREFIX = "ratingSystemPref:";
    private static final String KEY_RATING_PREFIX = "ratingPref:";
    private static final String KEY_SUB_RATING_PREFIX = "subRatingPref:";
    private static final String KEY_RRT5_RATING_PREFIX = "rrtRatingPref:";
    @Override
    public boolean onCreateSliceProvider() {
        final Uri generalUri = new Uri.Builder()
                .scheme(ContentResolver.SCHEME_CONTENT)
                .authority(ParentalControlsConstants.INPUT_SETTINGS_AUTHORITY)
                .build();
        SliceManager.getInstance(requireContext())
                .grantSlicePermission(TV_SETTINGS_PACKAGE_NAME, generalUri);
        ParentalControlsManager.getParentalControlsManager(getContext()).getContentRatingsManager().update();
        ParentalControlsManager.getParentalControlsManager(getContext()).getParentalControlSettings().loadRatings();
        ParentalControlsManager.getParentalControlsManager(getContext()).setDefaultRatingSystemsIfNeeded();
        return true;
    }

    @Override
    public Slice onBindSlice(Uri sliceUri) {
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.LAX);
        StrictMode.setVmPolicy(StrictMode.VmPolicy.LAX);
        logDebug("ParentalControlSliceProvider", true, "onBindSlice: " + sliceUri);
        if (ParentalControlsConstants.PACKAGE_CONTROL.equals(getFirstSegment(sliceUri))) {
            return createParentalControlsSlice(sliceUri);
        } else if (ParentalControlsConstants.RATINGS_SYSTEMS.equals(getFirstSegment(sliceUri))) {
            return createRatingSystemsSlice(sliceUri);
        } else if (ParentalControlsConstants.RATINGS.equals(getFirstSegment(sliceUri))) {
            return createRatingsSlice(sliceUri);
        } else if (ParentalControlsConstants.SUB_RATINGS.equals(getFirstSegment(sliceUri))) {
            return createSubRatingsSlice(sliceUri);
        } else if (ParentalControlsConstants.DOWNLOADED_RATINGS.equals(getFirstSegment(sliceUri))) {
            return createDownloadedRatingsSlice(sliceUri);
        }
        return null;
    }

    private Slice createParentalControlsSlice(Uri sliceUri) {
        Context context = getContext();
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(context, sliceUri);
        psb.addScreenTitle(
                new RowBuilder()
                        .setTitle(context.getString(R.string.title_rating_lock)));
        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_PARENTAL_CONTROL_PREFIX + getContext().getString(R.string.title_parent_lock))
                        .setTitle(getContext().getString(R.string.title_parent_lock))
                        .setInfoTitleIcon(IconCompat.createWithResource(
                                getContext(), R.drawable.settingslib_ic_info_outline_24))
                        .setInfoTitle(getContext().getString(R.string.title_rating_lock))
                        .setInfoSummary(getContext().getString(R.string.summary_rating_lock))
                        .addSwitch(
                                ParentalControlsSliceBroadcastReceiver.getParentControlEnabledIntent(context, sliceUri),
                                ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings().isParentalControlsEnabled()));
        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_PARENTAL_CONTROL_PREFIX + getContext().getString(R.string.title_ratings_system))
                        .setTitle(getContext().getString(R.string.title_ratings_system))
                        .setEnabled(ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings().isParentalControlsEnabled())
                        .setTargetSliceUri(ParentalControlsSliceUtil.generateTargetSliceUri(ParentalControlsConstants.RATINGS_SYSTEMS)));
        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_PARENTAL_CONTROL_PREFIX + getContext().getString(R.string.title_ratings))
                        .setTitle(getContext().getString(R.string.title_ratings))
                        .setEnabled(ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings().isParentalControlsEnabled())
                        .setTargetSliceUri(ParentalControlsSliceUtil.generateTargetSliceUri(ParentalControlsConstants.RATINGS)));

        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_PARENTAL_CONTROL_PREFIX + getContext().getString(R.string.title_downloaded_ratings))
                        .setTitle(getContext().getString(R.string.title_downloaded_ratings))
                        .setEnabled(ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings().isParentalControlsEnabled())
                        .setTargetSliceUri(ParentalControlsSliceUtil.generateTargetSliceUri(ParentalControlsConstants.DOWNLOADED_RATINGS)));
        return psb.build();
    }
    private Slice createRatingSystemsSlice(Uri sliceUri) {
        Context context = getContext();
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(context, sliceUri);
        ContentRatingsManager contentRatingsManager = ParentalControlsManager.getParentalControlsManager(context).getContentRatingsManager();
        ParentalControlSettings parentalControlSettings =
                ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings();
        List<ContentRatingSystem> contentRatingSystems =
                contentRatingsManager.getContentRatingSystems();
        Collections.sort(contentRatingSystems, ContentRatingSystem.DISPLAY_NAME_COMPARATOR);

        List<ContentRatingSystem> NotSelectedContentRatingSystems = new ArrayList<>();
        List<ContentRatingSystem> NotSelectedForMultipleCountries = new ArrayList<>();
        List<RowBuilder> ratingSystemsList = new ArrayList<>();
        // Add default, custom and preselected content rating systems to the "short" list.
        for (ContentRatingSystem s : contentRatingSystems) {
            if (!s.isCustom()
                    && s.getCountries() != null
                    && s.getCountries().contains(Locale.getDefault().getCountry())) {
                RowBuilder rowBuilder = new RowBuilder()
                        .setKey(KEY_RATING_SYSTEM_PREFIX + s.getDisplayName())
                        .setTitle(s.getDisplayName())
                        .setInfoTitleIcon(IconCompat.createWithResource(
                                getContext(), R.drawable.settingslib_ic_info_outline_24))
                        .setInfoTitle(getContext().getString(R.string.title_ratings_system))
                        .setInfoSummary(getContext().getString(parentalControlSettings.isContentRatingSystemEnabled(s)
                                ? R.string.summary_rating_system_deselected_fmt : R.string.summary_rating_system_select_fmt, s.getDisplayName()))
                        .addCheckMark(
                                ParentalControlsSliceBroadcastReceiver.getRatingSystemIntent(
                                getContext(), sliceUri, s),
                                parentalControlSettings.isContentRatingSystemEnabled(s));
                ratingSystemsList.add(rowBuilder);
            } else if (s.isCustom() || parentalControlSettings.isContentRatingSystemEnabled(s)) {
                RowBuilder rowBuilder = new RowBuilder()
                        .setKey(KEY_RATING_SYSTEM_PREFIX + s.getDisplayName())
                        .setTitle(s.getDisplayName())
                        .setInfoTitleIcon(IconCompat.createWithResource(
                                getContext(), R.drawable.settingslib_ic_info_outline_24))
                        .setInfoTitle(getContext().getString(R.string.title_ratings_system))
                        .setInfoSummary(getContext().getString(parentalControlSettings.isContentRatingSystemEnabled(s)
                                ? R.string.summary_rating_system_deselected_fmt : R.string.summary_rating_system_select_fmt, s.getDisplayName()))
                        .addCheckMark(
                                ParentalControlsSliceBroadcastReceiver.getRatingSystemIntent(
                                    getContext(),
                                    sliceUri,
                                    s),
                                ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings().isContentRatingSystemEnabled(s));
                ratingSystemsList.add(rowBuilder);
            } else {
                List<String> countries = s.getCountries();
                if (countries.size() > 1) {
                    // Convert country codes to display names.
                    for (int i = 0; i < countries.size(); ++i) {
                        countries.set(i, new Locale("", countries.get(i)).getDisplayCountry());
                    }
                    Collections.sort(countries);
                    StringBuilder builder = new StringBuilder();
                    for (String country : countries) {
                        builder.append(country);
                        builder.append(", ");
                    }
                    NotSelectedForMultipleCountries.add(s);
                } else {
                    if (s.getDisplayName().contains("Canada") || s.getDisplayName().contains("United States")) {
                        RowBuilder rowBuilder = new RowBuilder()
                                .setKey(KEY_RATING_SYSTEM_PREFIX + s.getDisplayName())
                                .setTitle(s.getDisplayName())
                                .setInfoTitleIcon(IconCompat.createWithResource(
                                        getContext(), R.drawable.settingslib_ic_info_outline_24))
                                .setInfoTitle(getContext().getString(R.string.title_ratings_system))
                                .setInfoSummary(getContext().getString(parentalControlSettings.isContentRatingSystemEnabled(s)
                                        ? R.string.summary_rating_system_deselected_fmt : R.string.summary_rating_system_select_fmt, s.getDisplayName()))
                                .addCheckMark(ParentalControlsSliceBroadcastReceiver.getRatingSystemIntent(
                                                getContext(),
                                                sliceUri,
                                                s),
                                        parentalControlSettings.isContentRatingSystemEnabled(s));
                        ratingSystemsList.add(rowBuilder);
                    }
                    NotSelectedContentRatingSystems.add(s);
                }
            }
        }

        for (RowBuilder rowBuilder : ratingSystemsList) {
            psb.addPreference(rowBuilder);
        }

       /** for (ContentRatingSystem contentRatingSystem : NotSelectedForMultipleCountries) {
            psb.addPreference(new RowBuilder()
                    .setTitle(contentRatingSystem.getDisplayName())
                    .addCheckMark(ParentalControlsSliceBroadcastReceiver.getRatingSystemIntent(
                            getContext(),
                            sliceUri,
                            contentRatingSystem),
                            ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings().isContentRatingSystemEnabled(contentRatingSystem)));
        } */
        return psb.build();
    }

    private Slice createRatingsSlice(Uri sliceUri) {
        Context context = getContext();
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(context, sliceUri);
        ParentalControlSettings parentalControlSettings = ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings();
        List<ContentRatingSystem> contentRatingSystems =
                ParentalControlsManager.getParentalControlsManager(context).getContentRatingsManager().getContentRatingSystems();
        Collections.sort(contentRatingSystems, ContentRatingSystem.DISPLAY_NAME_COMPARATOR);
        for (ContentRatingSystem s : contentRatingSystems) {
            if (ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings().isContentRatingSystemEnabled(s)) {
                RowBuilder categoryTitle = new RowBuilder()
                        .setKey(KEY_GROUP_RATING + s.getDisplayName())
                        .setTitle(s.getDisplayName());
                psb.addPreferenceCategory(categoryTitle);
                for (ContentRatingSystem.Rating rating : s.getRatings()) {
                    if (rating.getSubRatings().isEmpty()) {
                        logDebug("createRatingsSlice", true, "rating: " + rating.getTitle());
                        psb.addPreference(new RowBuilder()
                                .setKey(KEY_RATING_PREFIX + rating.getName() + "/" + rating.getTitle())
                                .setTitle(rating.getTitle())
                                .setIcon(IconCompat.createWithResource(context, parentalControlSettings.isRatingBlocked(s, rating)
                                        ? R.drawable.parental_control_lock : R.drawable.parental_control_unlock))
                                .setIconNeedsToBeProcessed(true)
                                .setSubtitle(rating.getDescription())
                                .setInfoTitleIcon(IconCompat.createWithResource(
                                        getContext(), R.drawable.settingslib_ic_info_outline_24))
                                .setInfoTitle(getContext().getString(R.string.title_select_rating))
                                .setInfoSummary(getContext().getString(parentalControlSettings.isRatingBlocked(s, rating)
                                        ? R.string.summary_ratings_deselected_fmt : R.string.summary_ratings_select_fmt, rating.getTitle(), rating.getTitle()))
                                .addCheckMark(
                                        ParentalControlsSliceBroadcastReceiver.getRatingSelectIntent(
                                                getContext(),
                                                sliceUri,
                                                s,
                                                rating),
                                        parentalControlSettings.isRatingBlocked(s, rating)));
                    } else {
                        psb.addPreference(new RowBuilder()
                                .setKey(KEY_RATING_PREFIX + rating.getName() + "/" + rating.getTitle())
                                .setTitle(rating.getTitle())
                                .setIcon(IconCompat.createWithResource(context, parentalControlSettings.isRatingBlocked(s, rating)
                                        ? R.drawable.parental_control_lock : R.drawable.parental_control_unlock))
                                .setSubtitle(rating.getDescription())
                                .setIconNeedsToBeProcessed(true)
                                .setTargetSliceUri(ParentalControlsSliceUtil.getIndividualRatingNameTargetSliceUri(rating.getName(), s.getId(), ParentalControlsConstants.SUB_RATINGS).toString()));
                    }
                }
            }
        }
        return psb.build();
    }

    private Slice createSubRatingsSlice(Uri sliceUri) {
        Context context = getContext();
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(context, sliceUri);
        String ratingName = ParentalControlsSliceUtil.getRatingNameFromUri(sliceUri);
        String contentRatingSystemId = ParentalControlsSliceUtil.getContentRatingSystemIdFromUri(sliceUri);
        ParentalControlSettings parentalControlSettings = ParentalControlsManager.getParentalControlsManager(context).getParentalControlSettings();
        if (TextUtils.isEmpty(ratingName) || TextUtils.isEmpty(contentRatingSystemId)) {
            return psb.build();
        }
        ContentRatingSystem contentRatingSystem = ParentalControlsManager.getParentalControlsManager(context).getContentRatingsManager().getContentRatingSystem(contentRatingSystemId);
        ContentRatingSystem.Rating rating = contentRatingSystem.getRating(ratingName);
        psb.addPreference(new RowBuilder()
                .setKey(KEY_RATING_PREFIX + rating.getName() + "/" + rating.getTitle())
                .setTitle(rating.getTitle())
                .setIcon(IconCompat.createWithResource(context, parentalControlSettings.isRatingBlocked(contentRatingSystem, rating)
                        ? R.drawable.parental_control_lock : R.drawable.parental_control_unlock))
                .setIconNeedsToBeProcessed(true)
                .setSubtitle(rating.getDescription())
                .setInfoTitleIcon(IconCompat.createWithResource(
                        getContext(), R.drawable.settingslib_ic_info_outline_24))
                .setInfoTitle(getContext().getString(R.string.title_select_rating))
                .setInfoSummary(getContext().getString(parentalControlSettings.isRatingBlocked(contentRatingSystem, rating)
                        ? R.string.summary_ratings_deselected_fmt : R.string.summary_ratings_select_fmt, rating.getTitle(), rating.getTitle()))
                .addCheckMark(
                        ParentalControlsSliceBroadcastReceiver.getRatingSelectIntent(
                                getContext(),
                                sliceUri,
                                contentRatingSystem,
                                rating),
                        parentalControlSettings.isRatingBlocked(contentRatingSystem, rating)));

        RowBuilder categoryTitle = new RowBuilder()
                .setKey(KEY_GROUP_SUB_RATING)
                .setTitle(getContext().getString(R.string.title_sub_ratings));
        psb.addPreferenceCategory(categoryTitle);

        List<ContentRatingSystem.SubRating> subRatings = rating.getSubRatings();
        for (ContentRatingSystem.SubRating subRating : subRatings) {
            psb.addPreference(new RowBuilder()
                    .setKey(KEY_SUB_RATING_PREFIX + rating.getName() + "/" + rating.getTitle() + "/" + subRating.getTitle())
                    .setTitle(subRating.getTitle())
                    .setIcon(IconCompat.createWithResource(context, parentalControlSettings.isRatingBlocked(contentRatingSystem, rating)
                            ? R.drawable.parental_control_lock : R.drawable.parental_control_unlock))
                    .setIconNeedsToBeProcessed(true)
                    .setSubtitle(subRating.getDescription())
                    .setEnabled(parentalControlSettings.isRatingBlocked(contentRatingSystem, rating))
                    .setInfoTitleIcon(IconCompat.createWithResource(
                            getContext(), R.drawable.settingslib_ic_info_outline_24))
                    .setInfoTitle(getContext().getString(R.string.title_select_rating))
                    .setInfoSummary(getContext().getString(parentalControlSettings.isSubRatingEnabled(contentRatingSystem, rating, subRating)
                            ? R.string.summary_sub_ratings_deselected_fmt : R.string.summary_sub_ratings_select_fmt, subRating.getTitle()))
                    .addCheckMark(
                            ParentalControlsSliceBroadcastReceiver.getSubRatingSelectIntent(
                                    getContext(),
                                    sliceUri,
                                    contentRatingSystem,
                                    rating,
                                    subRating),
                            parentalControlSettings.isSubRatingEnabled(contentRatingSystem, rating, subRating)));
        }
        return psb.build();
    }

    private Slice createDownloadedRatingsSlice(Uri sliceUri) {
        Context context = getContext();
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(context, sliceUri);
        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_PARENTAL_CONTROL_PREFIX + getContext().getString(R.string.title_downloaded_ratings))
                        .setTitle(getContext().getString(R.string.title_download_ratings))
                        .setInfoTitleIcon(IconCompat.createWithResource(
                                getContext(), R.drawable.settingslib_ic_info_outline_24))
                        .setInfoTitle(getContext().getString(R.string.title_download_ratings))
                        .setInfoSummary(getContext().getString(R.string.summary_download_ratings))
                        .setPendingIntent(ParentalControlsSliceBroadcastReceiver.getDownloadRatingsIntent(context, sliceUri)));
        updateDownloadedRatingSystemsSlice(sliceUri, psb);
        return psb.build();
    }

    private void updateDownloadedRatingSystemsSlice(Uri sliceUri, PreferenceSliceBuilder psb) {
        ParentalControlSettings parentalControlSettings = ParentalControlsManager.getParentalControlsManager(getContext()).getParentalControlSettings();
        List<ContentRatingSystem> contentRatingSystems = ParentalControlsManager.getParentalControlsManager(getContext())
                .getContentRatingsManager().getRRT5ContentRatingSystems();
        for (ContentRatingSystem contentRatingSystem : contentRatingSystems) {
            RowBuilder categoryTitle = new RowBuilder()
                    .setKey(KEY_GROUP_RRT5 + contentRatingSystem.getDisplayName() + "/" + contentRatingSystem.getName())
                    .setTitle(contentRatingSystem.getDisplayName());
            psb.addPreferenceCategory(categoryTitle);
            for (ContentRatingSystem.Rating rating : contentRatingSystem.getRatings()) {
                RowBuilder rrt5RowBuilder = new RowBuilder()
                        .setKey(KEY_RRT5_RATING_PREFIX + rating.getTitle())
                        .setTitle(rating.getTitle())
                        .setSubtitle(rating.getDescription())
                        .setIcon(IconCompat.createWithResource(getContext(), parentalControlSettings.isRatingBlocked(contentRatingSystem, rating)
                                ? R.drawable.parental_control_lock : R.drawable.parental_control_unlock))
                        .setIconNeedsToBeProcessed(true)
                        .setInfoTitleIcon(IconCompat.createWithResource(
                                getContext(), R.drawable.settingslib_ic_info_outline_24))
                        .setInfoTitle(getContext().getString(R.string.title_select_rating))
                        .setInfoSummary(getContext().getString(parentalControlSettings.isRatingBlocked(contentRatingSystem, rating)
                                ? R.string.summary_ratings_deselected_fmt : R.string.summary_ratings_select_fmt, rating.getTitle(), rating.getTitle()))
                        .addCheckMark(
                                ParentalControlsSliceBroadcastReceiver.getRRTRatingSelectIntent(
                                        getContext(),
                                        sliceUri,
                                        contentRatingSystem,
                                        rating),
                                parentalControlSettings.isRatingBlocked(contentRatingSystem, rating));
                psb.addPreference(rrt5RowBuilder);
            }
        }
    }

    @NonNull
    @Override
    public Uri onMapIntentToUri(Intent intent) {
        return super.onMapIntentToUri(intent);
    }

    public String getFirstSegment(Uri uri) {
        if (uri.getPathSegments().size() > 0) {
            return uri.getPathSegments().get(0);
        }
        return null;
    }
}
