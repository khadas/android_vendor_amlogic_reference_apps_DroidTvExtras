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

package com.droidlogic.tv.extras.pqsettings.advanced;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.preference.Preference;
import androidx.preference.SeekBarPreference;
import androidx.preference.PreferenceCategory;
import androidx.preference.ListPreference;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.provider.Settings;

import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;
import com.droidlogic.tv.extras.SettingsPreferenceFragment;
import com.droidlogic.tv.extras.R;
import com.droidlogic.tv.extras.pqsettings.PQSettingsManager;

public class PQAdvancedColorTemperatureFragment extends SettingsPreferenceFragment
        implements Preference.OnPreferenceChangeListener {
    public static final String TAG = "PQAdvancedColorTemperatureFragment";

    private static final String PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_WBSETTING = "pq_picture_advanced_color_temperature_wbsetting";
    private static final String PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_RGAIN = "pq_picture_advanced_color_temperature_rgain";
    private static final String PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_GGAIN = "pq_picture_advanced_color_temperature_ggain";
    private static final String PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_BGAIN = "pq_picture_advanced_color_temperature_bgain";
    private static final String PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_ROFFSET = "pq_picture_advanced_color_temperature_roffset";
    private static final String PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_GOFFSET = "pq_picture_advanced_color_temperature_goffset";
    private static final String PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_BOFFSET = "pq_picture_advanced_color_temperature_boffset";
    private static final String PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_WBRESET = "pq_picture_advanced_color_temperature_wbreset";

    private SeekBarPreference PQPictureAdvancedColorTemperatureRGainPref;
    private SeekBarPreference PQPictureAdvancedColorTemperatureGGainPref;
    private SeekBarPreference PQPictureAdvancedColorTemperatureBGainPref;
    private SeekBarPreference PQPictureAdvancedColorTemperatureROffsetPref;
    private SeekBarPreference PQPictureAdvancedColorTemperatureGOffsetPref;
    private SeekBarPreference PQPictureAdvancedColorTemperatureBOffsetPref;

    private static final int PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_STEP = 1;

    private PQSettingsManager mPQSettingsManager;

    public static PQAdvancedColorTemperatureFragment newInstance() {
        return new PQAdvancedColorTemperatureFragment();
    }

    private String[] getArrayString(int resid) {
        return getActivity().getResources().getStringArray(resid);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (mPQSettingsManager == null) {
            mPQSettingsManager = new PQSettingsManager(getActivity());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updatePreference();
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pq_picture_advanced_color_temperature, null);

        if (mPQSettingsManager == null) {
            mPQSettingsManager = new PQSettingsManager(getActivity());
        }

        final ListPreference PQPictureAdvancedColorTemperatureWbsettingPref = (ListPreference) findPreference(PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_WBSETTING);
        PQPictureAdvancedColorTemperatureRGainPref = (SeekBarPreference) findPreference(PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_RGAIN);
        PQPictureAdvancedColorTemperatureGGainPref = (SeekBarPreference) findPreference(PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_GGAIN);
        PQPictureAdvancedColorTemperatureBGainPref = (SeekBarPreference) findPreference(PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_BGAIN);
        PQPictureAdvancedColorTemperatureROffsetPref = (SeekBarPreference) findPreference(PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_ROFFSET);
        PQPictureAdvancedColorTemperatureGOffsetPref = (SeekBarPreference) findPreference(PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_GOFFSET);
        PQPictureAdvancedColorTemperatureBOffsetPref = (SeekBarPreference) findPreference(PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_BOFFSET);
        final Preference PQPictureAdvancedColorTemperatureResetPref = (Preference) findPreference(PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_WBRESET);

        PQPictureAdvancedColorTemperatureWbsettingPref.setValueIndex(mPQSettingsManager.getColorTemperatureStatus());
        PQPictureAdvancedColorTemperatureWbsettingPref.setOnPreferenceChangeListener(this);

        intPreference(PQPictureAdvancedColorTemperatureRGainPref,
                mPQSettingsManager.getAdvancedColorTemperatureRGainStatus());
        intPreference(PQPictureAdvancedColorTemperatureGGainPref,
                mPQSettingsManager.getAdvancedColorTemperatureGGainStatus());
        intPreference(PQPictureAdvancedColorTemperatureBGainPref,
                mPQSettingsManager.getAdvancedColorTemperatureBGainStatus());
        intPreference(PQPictureAdvancedColorTemperatureROffsetPref,
                mPQSettingsManager.getAdvancedColorTemperatureROffsetStatus());
        intPreference(PQPictureAdvancedColorTemperatureGOffsetPref,
                mPQSettingsManager.getAdvancedColorTemperatureGOffsetStatus());
        intPreference(PQPictureAdvancedColorTemperatureBOffsetPref,
                mPQSettingsManager.getAdvancedColorTemperatureBOffsetStatus());
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        logDebug(TAG, false, "[onPreferenceTreeClick] preference.getKey() = " + preference.getKey());
        switch (preference.getKey()) {
            case PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_WBRESET:
                Intent PQAdvancedColorTemperatureResetAllIntent = new Intent();
                PQAdvancedColorTemperatureResetAllIntent.setClassName(
                        "com.droidlogic.tv.extras",
                        "com.droidlogic.tv.extras.pqsettings.advanced.PQAdvancedColorTemperatureResetAllActivity");
                startActivity(PQAdvancedColorTemperatureResetAllIntent);
                break;
            default:
                break;
        }
        return super.onPreferenceTreeClick(preference);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        switch (preference.getKey()) {
            case PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_WBSETTING:
                final int selection = Integer.parseInt((String)newValue);
                mPQSettingsManager.setColorTemperature(selection);
                break;
            case PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_RGAIN:
                mPQSettingsManager.setAdvancedColorTemperatureRGainStatus((int)newValue);
                break;
            case PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_GGAIN:
                mPQSettingsManager.setAdvancedColorTemperatureGGainStatus((int)newValue);
                break;
            case PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_BGAIN:
                mPQSettingsManager.setAdvancedColorTemperatureBGainStatus((int)newValue);
                break;
            case PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_ROFFSET:
                mPQSettingsManager.setAdvancedColorTemperatureROffsetStatus((int)newValue);
                break;
            case PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_GOFFSET:
                mPQSettingsManager.setAdvancedColorTemperatureGOffsetStatus((int)newValue);
                break;
            case PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_BOFFSET:
                mPQSettingsManager.setAdvancedColorTemperatureBOffsetStatus((int)newValue);
                break;
            default:
                break;
        }
        return true;
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

    private void intPreference(SeekBarPreference seekBarPref, int value) {
        seekBarPref.setOnPreferenceChangeListener(this);
        seekBarPref.setSeekBarIncrement(PQ_PICTURE_ADVANCED_COLOR_TEMPERATURE_STEP);
        seekBarPref.setMin(-50);
        seekBarPref.setMax(50);
        seekBarPref.setValue(value);
        seekBarPref.setVisible(true);
    }

    private void updatePreference() {
        PQPictureAdvancedColorTemperatureRGainPref.setValue(
                mPQSettingsManager.getAdvancedColorTemperatureRGainStatus());
        PQPictureAdvancedColorTemperatureGGainPref.setValue(
                mPQSettingsManager.getAdvancedColorTemperatureGGainStatus());
        PQPictureAdvancedColorTemperatureBGainPref.setValue(
                mPQSettingsManager.getAdvancedColorTemperatureBGainStatus());
        PQPictureAdvancedColorTemperatureROffsetPref.setValue(
                mPQSettingsManager.getAdvancedColorTemperatureROffsetStatus());
        PQPictureAdvancedColorTemperatureGOffsetPref.setValue(
                mPQSettingsManager.getAdvancedColorTemperatureGOffsetStatus());
        PQPictureAdvancedColorTemperatureBOffsetPref.setValue(
                mPQSettingsManager.getAdvancedColorTemperatureBOffsetStatus());
    }

}
