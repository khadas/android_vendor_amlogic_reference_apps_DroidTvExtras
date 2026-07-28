/*
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License
 */

package com.droidlogic.tv.extras.tvoption;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import com.droidlogic.tv.extras.SettingsPreferenceFragment;
import com.droidlogic.tv.extras.R;

import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;

public class HdmiWindowZoomFragment extends SettingsPreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String TAG = "HdmiWindowZoomFragment";
    private static final String KEY_RESIZE = "tv_hdmi_window_zoom_resize";
    private static final String KEY_POSITION = "tv_hdmi_window_zoom_position";

    private ListPreference mResizePreference;
    private ListPreference mPositionPreference;

    public static HdmiWindowZoomFragment newInstance() {
        return new HdmiWindowZoomFragment();
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.tv_hdmi_window_zoom, null);
        mResizePreference = (ListPreference) findPreference(KEY_RESIZE);
        mPositionPreference = (ListPreference) findPreference(KEY_POSITION);
        mResizePreference.setOnPreferenceChangeListener(this);
        mPositionPreference.setOnPreferenceChangeListener(this);
        update();
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        logDebug(TAG, false, "[onPreferenceChange] preference.getKey() = " + preference.getKey()
                + ", newValue = " + newValue);

        String action = null;
        int value = Integer.parseInt((String) newValue);

        if (TextUtils.equals(preference.getKey(), KEY_RESIZE)) {

            switch (value) {
                case 0: // Full Screen
                    action = "action.hdmizoom.10";
                    break;
                case 1: // 1/4
                    action = "action.hdmizoom.4";
                    break;
                case 2: // 1/8
                    action = "action.hdmizoom.8";
                    break;
                case 3: // 9/21
                    action = "action.hdmizoom.219";
                    break;
                case 4: // 9/32
                    action = "action.hdmizoom.329";
                    break;
            }
        } else if (TextUtils.equals(preference.getKey(), KEY_POSITION)) {

            switch (value) {
                case 0: // Top
                    action = "action.hdmiposition.top";
                    break;
                case 1: // Middle
                    action = "action.hdmiposition.middle";
                    break;
                case 2: // Bottom
                    action = "action.hdmiposition.bottom";
                    break;
            }
        }

        if (action != null) {
            Intent intent = new Intent(action);
            getActivity().sendBroadcast(intent);
            logDebug(TAG, false, "Sent broadcast: " + action);
        }

        return true;
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

    private void update() {
        mResizePreference.setValueIndex(0);
        mPositionPreference.setValueIndex(1);
    }
}
