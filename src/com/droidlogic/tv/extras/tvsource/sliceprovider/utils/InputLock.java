// Copyright 2024 Google Inc. All Rights Reserved.

package com.droidlogic.tv.extras.tvsource.sliceprovider.utils;

import android.content.Context;
import android.content.Intent;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.net.Uri;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Util class for putting or getting to input lock and input lock pin.
 */
public class InputLock {
    private static final String TAG = "InputLock";
    private static final String TV_INPUT_LOCKED_INPUTS = "tv_input_locked_inputs";
    private static final String TV_INPUT_LOCKED_INPUT_SEPARATOR = ":";
    // Copy from depot/google3/java/com/google/android/libraries/tv/reauth/ReauthClient.java
    private static final String REAUTH_INTENT_ACTION = "com.google.android.apps.tv.REAUTH";
    private static final String REAUTH_TITLE_TEXT = "reauthTitleText";
    private static final String REAUTH_DESC_TEXT = "reauthDescText";
    private static final String REAUTH_ENABLE_OFFLINE_VERIFICATION =
            "reauthEnableOfflineVerification";
    private static final String REAUTH_METHOD = "reauthMethod";
    private static final int REAUTH_METHOD_PIN = 2;
    private static final String REAUTH_LAUNCH_CREATE_PIN_IF_NOT_SET =
            "reauthLaunchCreatePinIfNotSet";

    /**
     * Return true if the inputId is locked.
     *
     * @param context Supplies a {@link Context} used to check if this TV input is locked.
     * @param inputId Specify TV input by its inputId .
     * @param userId The user ID for the stored locked input set.
     */
    public static boolean isLocked(@NonNull Context context, @NonNull String inputId, int userId) {
        TvInputManager tm = context.getSystemService(TvInputManager.class);
        if (tm != null && isInputStringValid(tm, inputId)) {
            TvInputInfo inputInfo = tm.getTvInputInfo(inputId);
            String parentId = inputInfo.getParentId();
            return parentId != null ? getLockedTvInputIds(context, userId).contains(parentId)
                    : getLockedTvInputIds(context, userId).contains(inputId);
        } else {
            Log.e(TAG, "Invalid input id " + inputId);
            return false;
        }
    }

    /** Return the settings locked input settings key */
    public static String getLockedInputsKey() {
        return TV_INPUT_LOCKED_INPUTS;
    }

    /**
     * Set the locked state of an inputId.
     *
     * @param context Supplies a {@link Context} used to set the TV input lock state.
     * @param inputId Specify TV input by its inputId .
     * @param locked Set true to lock.
     * @param userId The user ID for the stored locked input set.
     */
    public static void setInputLocked(
            @NonNull Context context, @NonNull String inputId, boolean locked, int userId) {
        Set<String> lockedInputIds = getLockedTvInputIds(context, userId);
        TvInputManager tm = context.getSystemService(TvInputManager.class);
        if (tm != null && isInputStringValid(tm, inputId)) {
            TvInputInfo inputInfo = tm.getTvInputInfo(inputId);
            String parentId = inputInfo.getParentId();
            if (locked) {
                lockedInputIds.add(parentId != null ? parentId : inputId);
            } else {
                lockedInputIds.remove(parentId != null ? parentId : inputId);
            }
            putLockedTvInputs(context, lockedInputIds, userId);
        } else {
            Log.e(TAG, "Invalid input id. Not able to lock input " + inputId);
        }
    }

    /**
     * Return a set of inputId which are marked as locked by users.
     *
     * @param context Supplies a {@link Context} used to check if this TV input is hidden.
     * @param userId The user ID for the stored locked input set
     */
    @NonNull
    public static Set<String> getLockedTvInputIds(@NonNull Context context, int userId) {
        String lockedIdsString = Settings.Secure.getStringForUser(
                context.getContentResolver(), TV_INPUT_LOCKED_INPUTS, userId);
        Set<String> set = new HashSet<>();
        if (TextUtils.isEmpty(lockedIdsString)) {
            return set;
        }
        String[] ids = lockedIdsString.split(TV_INPUT_LOCKED_INPUT_SEPARATOR);
        for (String id : ids) {
            set.add(Uri.decode(id));
        }
        return set;
    }

    /**
     * Create an intent to verify the pin.
     *
     * <p>If pin hasn't be set, it will ask the user to set the pin.
     *
     * @param title The title of the pin confirmation dialog.
     * @param descripsion The descripsion of the pin confirmation dialog.
     */
    public static Intent createPinAuthIntent(@NonNull String title, @NonNull String descripsion) {
        Intent intent = new Intent(REAUTH_INTENT_ACTION);
        intent.putExtra(REAUTH_TITLE_TEXT, title);
        intent.putExtra(REAUTH_DESC_TEXT, descripsion);
        intent.putExtra(REAUTH_ENABLE_OFFLINE_VERIFICATION, true);
        intent.putExtra(REAUTH_METHOD, REAUTH_METHOD_PIN);
        intent.putExtra(REAUTH_LAUNCH_CREATE_PIN_IF_NOT_SET, true);
        // End of hack

        return intent;
    }

    private static void putLockedTvInputs(
            @NonNull Context context, @NonNull Set<String> lockedInputIds, int userId) {
        TvInputManager tm = context.getSystemService(TvInputManager.class);
        if (tm == null) {
            Log.e(TAG, "Abort. Due to not able to get TvInputManager");
            return;
        }

        StringJoiner joiner = new StringJoiner(TV_INPUT_LOCKED_INPUT_SEPARATOR);
        for (String inputId : lockedInputIds) {
            if (!isInputStringValid(tm, inputId)) {
                Log.w(TAG, "skip invalid input id string when trying to lock " + inputId);
                continue;
            }
            joiner.add(Uri.encode(inputId));
        }
        Settings.Secure.putStringForUser(
                context.getContentResolver(), TV_INPUT_LOCKED_INPUTS, joiner.toString(), userId);

        // Notify of the TvInputInfo changes.
        for (String inputId : lockedInputIds) {
            TvInputInfo info = tm.getTvInputInfo(inputId);
            if (info != null) {
                tm.updateTvInputInfo(info);
            }
        }
    }

    private static boolean isInputStringValid(
            @NonNull TvInputManager tm, @Nullable String inputId) {
        return !TextUtils.isEmpty(inputId) && tm.getTvInputInfo(inputId) != null;
    }
}
