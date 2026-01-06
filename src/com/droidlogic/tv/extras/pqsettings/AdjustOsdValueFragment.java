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

package com.droidlogic.tv.extras.pqsettings;

import android.os.Bundle;
import android.os.Handler;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.provider.Settings;

import com.droidlogic.tv.extras.SettingsConstant;
import com.droidlogic.tv.extras.SettingsPreferenceFragment;
import com.droidlogic.tv.extras.R;
import com.droidlogic.app.DroidPqManager;


public class AdjustOsdValueFragment extends SettingsPreferenceFragment implements SeekBar.OnSeekBarChangeListener {

    private static final String TAG = "AdjustOsdValueFragment";

    private SeekBar seekbar_osd_brightness;
    private SeekBar seekbar_osd_contrast;
    private SeekBar seekbar_osd_saturation;
    private SeekBar seekbar_osd_sharpness;
    private SeekBar seekbar_osd_hue;
    private TextView text_osd_brightness;
    private TextView text_osd_contrast;
    private TextView text_osd_saturation;
    private TextView text_osd_sharpness;
    private TextView text_osd_hue;
    private PQSettingsManager mPQSettingsManager;
    private boolean isSeekBarInited = false;

    public static AdjustOsdValueFragment newInstance() {
        return new AdjustOsdValueFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView (LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.xml.seekbar_osd, container, false);
        return view;
    }

    @Override
    public void onViewCreated (View view, Bundle savedInstanceState) {
        initSeekBar(view);
        if (!mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_CONTRAST)) {
            seekbar_osd_contrast.setVisibility(View.GONE);
            text_osd_contrast.setVisibility(View.GONE);
        }
        if (!mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_BRIGHTNESS)) {
            seekbar_osd_brightness.setVisibility(View.GONE);
            text_osd_brightness.setVisibility(View.GONE);
        }
        if (!mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_SATURATION)) {
            seekbar_osd_saturation.setVisibility(View.GONE);
            text_osd_saturation.setVisibility(View.GONE);
        }
        if (!mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_HUE)) {
            seekbar_osd_hue.setVisibility(View.GONE);
            text_osd_hue.setVisibility(View.GONE);
        }
        if (!mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_OSD_SHARPNESS)) {
            seekbar_osd_sharpness.setVisibility(View.GONE);
            text_osd_sharpness.setVisibility(View.GONE);
        }
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {

    }

    private void initSeekBar(View view) {
        if (mPQSettingsManager == null) {
            mPQSettingsManager = new PQSettingsManager(getActivity());
        }
        int status = -1;
        boolean hasfocused = false;
        boolean isTv = SettingsConstant.needDroidlogicTvFeature(getActivity());
        seekbar_osd_brightness = (SeekBar) view.findViewById(R.id.seekbar_osd_brightness);
        text_osd_brightness = (TextView) view.findViewById(R.id.text_osd_brightness);
        status = mPQSettingsManager.getOsdBrightnessStatus();
        seekbar_osd_brightness.setOnSeekBarChangeListener(this);
        seekbar_osd_brightness.setProgress(status);
        setShow(R.id.seekbar_osd_brightness, status);
        seekbar_osd_brightness.requestFocus();
        hasfocused = true;

        seekbar_osd_contrast = (SeekBar) view.findViewById(R.id.seekbar_osd_contrast);
        text_osd_contrast = (TextView) view.findViewById(R.id.text_osd_contrast);
        status = mPQSettingsManager.getOsdContrastStatus();
        seekbar_osd_contrast.setOnSeekBarChangeListener(this);
        seekbar_osd_contrast.setProgress(status);
        setShow(R.id.seekbar_osd_contrast, status);
        if (!hasfocused) {
            seekbar_osd_contrast.requestFocus();
            hasfocused = true;
        }

        seekbar_osd_saturation = (SeekBar) view.findViewById(R.id.seekbar_osd_saturation);
        text_osd_saturation = (TextView) view.findViewById(R.id.text_osd_saturation);

        status = mPQSettingsManager.getOsdSaturationStatus();
        seekbar_osd_saturation.setOnSeekBarChangeListener(this);
        seekbar_osd_saturation.setProgress(status);
        setShow(R.id.seekbar_osd_saturation, status);
        if (!hasfocused) {
            seekbar_osd_saturation.requestFocus();
            hasfocused = true;
        }

        seekbar_osd_sharpness = (SeekBar) view.findViewById(R.id.seekbar_osd_sharpness);
        text_osd_sharpness = (TextView) view.findViewById(R.id.text_osd_sharpness);

        status = mPQSettingsManager.getOsdSharpnessStatus();
        seekbar_osd_sharpness.setOnSeekBarChangeListener(this);
        seekbar_osd_sharpness.setProgress(status);
        setShow(R.id.seekbar_osd_sharpness, status);
        if (!hasfocused) {
            seekbar_osd_sharpness.requestFocus();
            hasfocused = true;
        }

        seekbar_osd_hue = (SeekBar) view.findViewById(R.id.seekbar_osd_hue);
        text_osd_hue = (TextView) view.findViewById(R.id.text_osd_hue);

        status = mPQSettingsManager.getOsdHueStatus();
        seekbar_osd_hue.setOnSeekBarChangeListener(this);
        seekbar_osd_hue.setProgress(status);
        setShow(R.id.seekbar_osd_hue, status);
        if (!hasfocused) {
            seekbar_osd_hue.requestFocus();
            hasfocused = true;
        }

        isSeekBarInited = true;
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        if (!isSeekBarInited) {
            return;
        }
        switch (seekBar.getId()) {
            case R.id.seekbar_osd_brightness:{
                setShow(R.id.seekbar_osd_brightness, progress);
                mPQSettingsManager.setOsdBrightness(progress - mPQSettingsManager.getOsdBrightnessStatus());
                break;
            }
            case R.id.seekbar_osd_contrast:{
                setShow(R.id.seekbar_osd_contrast, progress);
                mPQSettingsManager.setOsdContrast(progress - mPQSettingsManager.getOsdContrastStatus());
                break;
            }
            case R.id.seekbar_osd_saturation:{
                setShow(R.id.seekbar_osd_saturation, progress);
                mPQSettingsManager.setOsdSaturation(progress - mPQSettingsManager.getOsdSaturationStatus());
                break;
            }
            case R.id.seekbar_osd_sharpness:{
                setShow(R.id.seekbar_osd_sharpness, progress);
                mPQSettingsManager.SetOsdSharpness(progress - mPQSettingsManager.getOsdSharpnessStatus());
                break;
            }
            case R.id.seekbar_osd_hue:{
                setShow(R.id.seekbar_osd_hue, progress);
                mPQSettingsManager.setOsdHue(progress - mPQSettingsManager.getOsdHueStatus());
                break;
            }
            default:
                break;
        }
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

    private void setShow(int id, int value) {
        switch (id) {
            case R.id.seekbar_osd_brightness:{
                text_osd_brightness.setText(getShowString(R.string.pq_brightness, value));
                break;
            }
            case R.id.seekbar_osd_contrast:{
                text_osd_contrast.setText(getShowString(R.string.pq_contrast, value));
                break;
            }
            case R.id.seekbar_osd_saturation:{
                text_osd_saturation.setText(getShowString(R.string.pq_saturation, value));
                break;
            }
            case R.id.seekbar_osd_sharpness:{
                text_osd_sharpness.setText(getShowString(R.string.pq_sharpness, value));
                break;
            }
            case R.id.seekbar_osd_hue:{
                text_osd_hue.setText(getShowString(R.string.pq_hue, value));
                break;
            }
            default:
                break;
        }
    }

    private String getShowString(int resid, int value) {
        return getActivity().getResources().getString(resid) + ": " + value + "%";
    }
}
