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

import android.content.Intent;

import android.os.Bundle;
import android.util.Log;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.TwoStatePreference;
import android.text.TextUtils;
import android.view.View;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import com.droidlogic.app.DroidPqManager;
import com.droidlogic.tv.extras.SettingsConstant;
import com.droidlogic.tv.extras.SettingsPreferenceFragment;
import com.droidlogic.tv.extras.R;
import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;

import java.util.ArrayList;
import java.util.List;

public class PictureModeFragment extends SettingsPreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String TAG = "PictureModeFragment";
    private static final String PQ_PICTURE_MODE = "pq_picture_mode";
    private static final String PQ_PICTURE_MODE_SDR = "pq_picture_mode_sdr";
    private static final String PQ_PICTURE_MODE_HDR10= "pq_picture_mode_hdr10";
    private static final String PQ_PICTURE_MODE_HDR10PLUS= "pq_picture_mode_hdr10plus";
    private static final String PQ_PICTURE_MODE_HLG = "pq_picture_mode_hlg";
    private static final String PQ_PICTURE_MODE_DOLBYVISION = "pq_picture_mode_dolbyvision";
    private static final String PQ_PICTURE_MODE_CVUA = "pq_picture_mode_cvua";

    private static String FLAG_CURRENT_SOURCE = "SDR";
    private boolean FLAG_PQ_PICTURE_MODE = false;
    private boolean FLAG_PQ_PICTURE_MODE_SDR = false;
    private boolean FLAG_PQ_PICTURE_MODE_HDR10= false;
    private boolean FLAG_PQ_PICTURE_MODE_HDR10PLUS= false;
    private boolean FLAG_PQ_PICTURE_MODE_HLG = false;
    private boolean FLAG_PQ_PICTURE_MODE_DOLBYVISION = false;
    private boolean FLAG_PQ_PICTURE_MODE_CVUA = false;

    private static final String PQ_SDR_2_HDR = "pq_sdr_2_hdr";
    private static final String PQ_CUSTOM = "pq_custom";
    private static final String PQ_OSD_CUSTOM = "pq_osd_custom";
    private static final String PQ_AI_PQ = "ai_pq";
    private static final String PQ_ASPECT_RATIO = "pq_aspect_ratio";
    private static final String PQ_LCEVC = "pq_lcevc";
    private static final String PQ_BACKLIGHT = "pq_backlight";
    private static final String PQ_ADVANCED = "pq_advanced";
    private static final String PQ_ALLRESET = "pq_allreset";

    private static final String CURRENT_DEVICE_ID = "current_device_id";
    private static final String TV_CURRENT_DEVICE_ID = "tv_current_device_id";
    private static final String DTVKIT_PACKAGE = "org.dtvkit.inputsource";

    private ListPreference mPicturemodesdrPref;
    private ListPreference mPicturemodehdr10Pref;
    private ListPreference mPicturemodePref;
    private ListPreference mPicturemodehdr10plusPref;
    private ListPreference mPicturemodehlgPref;
    private ListPreference mPicturemodedolbyvisionPref;
    private ListPreference mPicturemodecvuaPref;

    private ListPreference mAspectRatioPref;
    private Preference mBacklightPref;

    private PQSettingsManager mPQSettingsManager;

    public static PictureModeFragment newInstance() {
        return new PictureModeFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (mPQSettingsManager == null) {
            mPQSettingsManager = new PQSettingsManager(getActivity());
        }
        getCurrentSource();
        //Use the interface to get the current source
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        final View innerView = super.onCreateView(inflater, container, savedInstanceState);
        if (getActivity().getIntent().getIntExtra("from_live_tv", 0) == 1) {
            //MainFragment.changeToLiveTvStyle(innerView, getActivity());
        }
        return innerView;
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pq_picture_mode, null);
        if (mPQSettingsManager == null) {
            mPQSettingsManager = new PQSettingsManager(getActivity());
        }

        getCurrentSource();
        int is_from_live_tv = getActivity().getIntent().getIntExtra("from_live_tv", 0);
        boolean isTv = SettingsConstant.needDroidlogicTvFeature(getActivity());
        String curPictureMode = mPQSettingsManager.getPictureModeStatus();
        mPicturemodePref = (ListPreference) findPreference(PQ_PICTURE_MODE);
        mPicturemodesdrPref = (ListPreference) findPreference(PQ_PICTURE_MODE_SDR);
        mPicturemodehdr10Pref = (ListPreference) findPreference(PQ_PICTURE_MODE_HDR10);
        mPicturemodehdr10plusPref = (ListPreference) findPreference(PQ_PICTURE_MODE_HDR10PLUS);
        mPicturemodehlgPref = (ListPreference) findPreference(PQ_PICTURE_MODE_HLG);
        mPicturemodedolbyvisionPref = (ListPreference) findPreference(PQ_PICTURE_MODE_DOLBYVISION);
        mPicturemodecvuaPref = (ListPreference) findPreference(PQ_PICTURE_MODE_CVUA);

        if (mPQSettingsManager.isHdmiSource()) {
            mPicturemodePref.setEntries(setHdmiPicEntries());
            mPicturemodePref.setEntryValues(setHdmiPicEntryValues());
        }

        final TwoStatePreference pqSdr2HdrPref = (TwoStatePreference) findPreference(PQ_SDR_2_HDR);
        if (FLAG_PQ_PICTURE_MODE_SDR) {
            pqSdr2HdrPref.setOnPreferenceChangeListener(this);
            pqSdr2HdrPref.setChecked(mPQSettingsManager.getSDR2HDR());
        } else {
            pqSdr2HdrPref.setEnabled(false);
        }

        logDebug(TAG, true, "curPictureMode:" + curPictureMode
                + " isTv:" + isTv + " isLiveTv:" + is_from_live_tv);
        setPictureMode(isTv, curPictureMode);
        if (!mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_PICTURE_MODE)) {
            mPicturemodesdrPref.setEnabled(false);
            mPicturemodehdr10Pref.setEnabled(false);
            mPicturemodePref.setEnabled(false);
            mPicturemodehdr10plusPref.setEnabled(false);
            mPicturemodehlgPref.setEnabled(false);
            mPicturemodedolbyvisionPref.setEnabled(false);
            mPicturemodecvuaPref.setEnabled(false);
        }

        final Preference pictureCustomerPref = (Preference) findPreference(PQ_CUSTOM);
        if (!curPictureModeShow()) {
            pictureCustomerPref.setEnabled(false);
        }

        final Preference pictureOsdCustomerPref = (Preference) findPreference(PQ_OSD_CUSTOM);
        logDebug(TAG, true, "pictureOsdCustomerPref init");
        if (!mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_OSD_PICTURE_MODE)) {
            pictureOsdCustomerPref.setEnabled(false);
        }

        mAspectRatioPref = (ListPreference) findPreference(PQ_ASPECT_RATIO);
        mAspectRatioPref.setValueIndex(mPQSettingsManager.getAspectRatioStatus());
        mAspectRatioPref.setOnPreferenceChangeListener(this);
        if (!mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_ASPECT_RATIO)) {
            mAspectRatioPref.setEnabled(false);
        }

        final ListPreference lcevcPref = (ListPreference) findPreference(PQ_LCEVC);
        lcevcPref.setValueIndex(mPQSettingsManager.getLcevcStatus());
        lcevcPref.setOnPreferenceChangeListener(this);

        final Preference aipqPref = (Preference) findPreference(PQ_AI_PQ);
        if (mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_AI_PQ)
                || mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_AI_SR)) {
            aipqPref.setEnabled(true);
        } else {
            aipqPref.setEnabled(false);
        }

        mBacklightPref = (Preference) findPreference(PQ_BACKLIGHT);
            mBacklightPref.setSummary(mPQSettingsManager.getBacklightStatus() + "%");
        if (!mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_BACKLIGHT)) {
            mBacklightPref.setEnabled(false);
        }

        final Preference pictureAllResetPref = (Preference) findPreference(PQ_ALLRESET);
        if (!mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_RESET)) {
            pictureAllResetPref.setEnabled(false);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        getCurrentSource();
        boolean isTv = SettingsConstant.needDroidlogicTvFeature(getActivity());
        String curPictureMode = mPQSettingsManager.getPictureModeStatus();
        setPictureMode(isTv, curPictureMode);

        mBacklightPref.setSummary(mPQSettingsManager.getBacklightStatus() + "%");
        mAspectRatioPref.setValueIndex(mPQSettingsManager.getAspectRatioStatus());
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        logDebug(TAG, false, "[onPreferenceTreeClick] preference.getKey() = " + preference.getKey());
        switch (preference.getKey()) {
            case PQ_PICTURE_MODE_SDR:
                if (mPQSettingsManager.STATUS_GAME.equals( mPQSettingsManager.getPictureModeStatus())
                        && null != mPQSettingsManager.getVRRModeName()) {
                    mPicturemodesdrPref.setTitle(getActivity().getResources().getString(R.string.pq_picture_mode_sdr)
                            + mPQSettingsManager.getVRRModeName());
                }
                break;
            case  PQ_PICTURE_MODE_HDR10:
                if (mPQSettingsManager.STATUS_GAME.equals( mPQSettingsManager.getPictureModeStatus())
                        && null != mPQSettingsManager.getVRRModeName()) {
                    mPicturemodehdr10Pref.setTitle(getActivity().getResources().getString(R.string.pq_picture_mode_hdr10)
                            + mPQSettingsManager.getVRRModeName());
                }
                break;
            case PQ_ALLRESET:
                Intent PQAllResetIntent = new Intent();
                PQAllResetIntent.setClassName(
                        "com.droidlogic.tv.extras",
                        "com.droidlogic.tv.extras.pqsettings.PQResetAllActivity");
                startActivity(PQAllResetIntent);
                break;
            default:
                break;

        }
        return super.onPreferenceTreeClick(preference);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        logDebug(TAG, false, "[onPreferenceChange] preference.getKey() = " + preference.getKey()
                + ", newValue = " + newValue);
        getCurrentSource();
        if (FLAG_PQ_PICTURE_MODE &&
            TextUtils.equals(preference.getKey(), PQ_PICTURE_MODE)) {
            mPQSettingsManager.setPictureMode((String)newValue);
        } else if (FLAG_PQ_PICTURE_MODE_SDR
            && TextUtils.equals(preference.getKey(), PQ_PICTURE_MODE_SDR)) {
            mPQSettingsManager.setPictureMode((String)newValue);
            mPQSettingsManager.setPictureModeSDR((String)newValue);
        } else if (FLAG_PQ_PICTURE_MODE_HDR10
            && TextUtils.equals(preference.getKey(), PQ_PICTURE_MODE_HDR10)) {
            mPQSettingsManager.setPictureMode((String)newValue);
        } else if (FLAG_PQ_PICTURE_MODE_HDR10PLUS
            && TextUtils.equals(preference.getKey(), PQ_PICTURE_MODE_HDR10PLUS)) {
            mPQSettingsManager.setPictureMode((String)newValue);
        } else if (FLAG_PQ_PICTURE_MODE_HLG
            && TextUtils.equals(preference.getKey(), PQ_PICTURE_MODE_HLG)) {
            mPQSettingsManager.setPictureMode((String)newValue);
        } else if (FLAG_PQ_PICTURE_MODE_DOLBYVISION
            && TextUtils.equals(preference.getKey(), PQ_PICTURE_MODE_DOLBYVISION)) {
            mPQSettingsManager.setPictureMode((String)newValue);
        } else if (FLAG_PQ_PICTURE_MODE_CVUA
            && TextUtils.equals(preference.getKey(), PQ_PICTURE_MODE_CVUA)) {
            mPQSettingsManager.setPictureMode((String)newValue);
        } else if (TextUtils.equals(preference.getKey(), PQ_ASPECT_RATIO)) {
            final int selection = Integer.parseInt((String)newValue);
            mPQSettingsManager.setAspectRatio(selection);
        }else if (TextUtils.equals(preference.getKey(), PQ_SDR_2_HDR)) {
            mPQSettingsManager.setSDR2HDR(((boolean) newValue));
        }else if (TextUtils.equals(preference.getKey(), PQ_LCEVC)) {
            final int selection = Integer.parseInt((String)newValue);
            mPQSettingsManager.setLcevcStatus(selection);
        }
        return true;
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

    private boolean curPictureModeShow() {
        return mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_CONTRAST)
                || mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_BRIGHTNESS)
                || mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_SATURATION)
                || mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_HUE)
                || mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_SHARPNESS);
    }

    private final int[] HDMI_PIC_RES = {
            R.string.pq_standard,
            R.string.pq_vivid,
            R.string.pq_soft,
            R.string.pq_sport,
            R.string.pq_movie,
            R.string.pq_monitor,
            R.string.pq_game,
            R.string.pq_user};
    private final String[] HDMI_PIC_MODE = {
            PQSettingsManager.STATUS_STANDARD,
            PQSettingsManager.STATUS_VIVID,
            PQSettingsManager.STATUS_SOFT,
            PQSettingsManager.STATUS_SPORT,
            PQSettingsManager.STATUS_MOVIE,
            PQSettingsManager.STATUS_MONITOR,
            PQSettingsManager.STATUS_GAME,
            PQSettingsManager.STATUS_USER};

    private String[] setHdmiPicEntries() {
        String[] temp = null;//new String[HDMI_PIC_RES.length];
        List<String> list = new ArrayList<String>();
        if (mPQSettingsManager == null) {
            mPQSettingsManager = new PQSettingsManager(getActivity());
        }
        if (mPQSettingsManager.isHdmiSource()) {
            for (int i = 0; i < HDMI_PIC_RES.length; i++) {
                list.add(getString(HDMI_PIC_RES[i]));
            }
        }
        temp = (String[])list.toArray(new String[list.size()]);

        return temp;
    }

    private String[] setHdmiPicEntryValues() {
        String[] temp = null;//new String[HDMI_PIC_MODE.length];
        List<String> list = new ArrayList<String>();
        if (mPQSettingsManager == null) {
            mPQSettingsManager = new PQSettingsManager(getActivity());
        }
        if (mPQSettingsManager.isHdmiSource()) {
            for (int i = 0; i < HDMI_PIC_MODE.length; i++) {
                list.add(HDMI_PIC_MODE[i]);
            }
        }
        temp = (String[])list.toArray(new String[list.size()]);

        return temp;
    }

    private static boolean isDtvKitInput(String inputId) {
        boolean result = false;
        if (inputId != null && inputId.startsWith(DTVKIT_PACKAGE)) {
            result = true;
        }
        logDebug(TAG, false, "isDtvKitInput result = " + result);
        return result;
    }

    public enum Current_Source_Type {
        PQ_PICTURE_MODE(0),
        PQ_PICTURE_MODE_HDR10(1),
        PQ_PICTURE_MODE_HDR10PLUS(2),
        PQ_PICTURE_MODE_DOLBYVISION(3),
        PQ_PICTURE_MODE_HLG(5),
        PQ_PICTURE_MODE_SDR(6),
        PQ_PICTURE_MODE_CVUA(10);

        private int val;

        Current_Source_Type(int val) {
            this.val = val;
        }

        public int toInt() {
            return this.val;
        }
    }

    private void removeInvalidMode(ListPreference pictureModePref, String  invalidMode) {
        if (!mPQSettingsManager.isHdmiSource()) {
            CharSequence[] originalEntries = pictureModePref.getEntries();
            CharSequence[] originalEntryValues = pictureModePref.getEntryValues();

            List<CharSequence> newEntries = new ArrayList<>();
            List<CharSequence> newEntryValues = new ArrayList<>();

            for (int i = 0; i < originalEntryValues.length; i++) {
                if (!invalidMode.contentEquals(originalEntryValues[i])) {
                    newEntries.add(originalEntries[i]);
                    newEntryValues.add(originalEntryValues[i]);
                }
            }
            logDebug(TAG, true, "hdmi source remove game mode");
            pictureModePref.setEntries(newEntries.toArray(new CharSequence[0]));
            pictureModePref.setEntryValues(newEntryValues.toArray(new CharSequence[0]));
        }
    }

    private void setPictureMode(boolean isTv, String curPictureMode) {
        mPicturemodePref.setValue(curPictureMode);
        mPicturemodePref.setOnPreferenceChangeListener(this);
        mPicturemodePref.setVisible(FLAG_PQ_PICTURE_MODE
                && mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_PICTURE_MODE));

        if (PQSettingsManager.STATUS_GAME.equals(curPictureMode) && null != mPQSettingsManager.getVRRModeName()) {
            mPicturemodesdrPref.setTitle(getActivity().getResources().getString(R.string.pq_picture_mode_sdr)
                    + mPQSettingsManager.getVRRModeName());
        }
        //removeInvalidMode(mPicturemodesdrPref, PQSettingsManager.STATUS_GAME);
        removeInvalidMode(mPicturemodesdrPref, PQSettingsManager.STATUS_MONITOR);
        mPicturemodesdrPref.setValue(curPictureMode);
        mPicturemodesdrPref.setOnPreferenceChangeListener(this);
        mPicturemodesdrPref.setVisible(FLAG_PQ_PICTURE_MODE_SDR
                && mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_PICTURE_MODE));

        if (PQSettingsManager.STATUS_GAME.equals(curPictureMode) && null != mPQSettingsManager.getVRRModeName()) {
            mPicturemodehdr10Pref.setTitle(getActivity().getResources().getString(R.string.pq_picture_mode_hdr10)
                    + mPQSettingsManager.getVRRModeName());
        }
        removeInvalidMode(mPicturemodehdr10Pref, PQSettingsManager.STATUS_GAME);
        removeInvalidMode(mPicturemodehdr10Pref, PQSettingsManager.STATUS_MONITOR);
        mPicturemodehdr10Pref.setValue(curPictureMode);
        mPicturemodehdr10Pref.setOnPreferenceChangeListener(this);
        mPicturemodehdr10Pref.setVisible(FLAG_PQ_PICTURE_MODE_HDR10
                && mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_PICTURE_MODE));

        removeInvalidMode(mPicturemodehdr10plusPref, PQSettingsManager.STATUS_MONITOR);
        mPicturemodehdr10plusPref.setValue(curPictureMode);
        mPicturemodehdr10plusPref.setOnPreferenceChangeListener(this);
        mPicturemodehdr10plusPref.setVisible(FLAG_PQ_PICTURE_MODE_HDR10PLUS
                && mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_PICTURE_MODE));

        mPicturemodehlgPref.setValue(curPictureMode);
        mPicturemodehlgPref.setOnPreferenceChangeListener(this);
        mPicturemodehlgPref.setVisible(FLAG_PQ_PICTURE_MODE_HLG
                && mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_PICTURE_MODE));

        //removeInvalidMode(mPicturemodedolbyvisionPref, PQSettingsManager.STATUS_GAME);
        removeInvalidMode(mPicturemodesdrPref, PQSettingsManager.STATUS_MONITOR);
        mPicturemodedolbyvisionPref.setValue(curPictureMode);
        mPicturemodedolbyvisionPref.setOnPreferenceChangeListener(this);
        mPicturemodedolbyvisionPref.setVisible(FLAG_PQ_PICTURE_MODE_DOLBYVISION
                && mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_PICTURE_MODE));

        mPicturemodecvuaPref.setValue(curPictureMode);
        mPicturemodecvuaPref.setOnPreferenceChangeListener(this);
        mPicturemodecvuaPref.setVisible(FLAG_PQ_PICTURE_MODE_CVUA
                && mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_PICTURE_MODE));
    }

    private void getCurrentSource() {
        ////Use the interface to get the current source
        int currentPictureModeSource = mPQSettingsManager.getPictureModeSource();
        logDebug(TAG, false, "currentPictureModeSource: " + currentPictureModeSource);
        if (currentPictureModeSource == Current_Source_Type.PQ_PICTURE_MODE_SDR.toInt()) {
            FLAG_PQ_PICTURE_MODE_SDR = true;
            FLAG_PQ_PICTURE_MODE_HDR10= false;
            FLAG_PQ_PICTURE_MODE_HDR10PLUS= false;
            FLAG_PQ_PICTURE_MODE_HLG = false;
            FLAG_PQ_PICTURE_MODE_DOLBYVISION = false;
            FLAG_PQ_PICTURE_MODE_CVUA = false;
        } else if (currentPictureModeSource == Current_Source_Type.PQ_PICTURE_MODE_HDR10.toInt()) {
            FLAG_PQ_PICTURE_MODE_SDR = false;
            FLAG_PQ_PICTURE_MODE_HDR10= true;
            FLAG_PQ_PICTURE_MODE_HDR10PLUS= false;
            FLAG_PQ_PICTURE_MODE_HLG = false;
            FLAG_PQ_PICTURE_MODE_DOLBYVISION = false;
            FLAG_PQ_PICTURE_MODE_CVUA = false;
        } else if (currentPictureModeSource == Current_Source_Type.PQ_PICTURE_MODE_HDR10PLUS.toInt()) {
            FLAG_PQ_PICTURE_MODE_SDR = false;
            FLAG_PQ_PICTURE_MODE_HDR10= false;
            FLAG_PQ_PICTURE_MODE_HDR10PLUS= true;
            FLAG_PQ_PICTURE_MODE_HLG = false;
            FLAG_PQ_PICTURE_MODE_DOLBYVISION = false;
            FLAG_PQ_PICTURE_MODE_CVUA = false;
        } else if (currentPictureModeSource == Current_Source_Type.PQ_PICTURE_MODE_HLG.toInt()) {
            FLAG_PQ_PICTURE_MODE_SDR = false;
            FLAG_PQ_PICTURE_MODE_HDR10= false;
            FLAG_PQ_PICTURE_MODE_HDR10PLUS= false;
            FLAG_PQ_PICTURE_MODE_HLG = true;
            FLAG_PQ_PICTURE_MODE_DOLBYVISION = false;
            FLAG_PQ_PICTURE_MODE_CVUA = false;
        } else if (currentPictureModeSource == Current_Source_Type.PQ_PICTURE_MODE_DOLBYVISION.toInt()) {
            FLAG_PQ_PICTURE_MODE_SDR = false;
            FLAG_PQ_PICTURE_MODE_HDR10= false;
            FLAG_PQ_PICTURE_MODE_HDR10PLUS= false;
            FLAG_PQ_PICTURE_MODE_HLG = false;
            FLAG_PQ_PICTURE_MODE_DOLBYVISION = true;
            FLAG_PQ_PICTURE_MODE_CVUA = false;
        } else if (currentPictureModeSource == Current_Source_Type.PQ_PICTURE_MODE_CVUA.toInt()) {
            FLAG_PQ_PICTURE_MODE_SDR = false;
            FLAG_PQ_PICTURE_MODE_HDR10= false;
            FLAG_PQ_PICTURE_MODE_HDR10PLUS= false;
            FLAG_PQ_PICTURE_MODE_HLG = false;
            FLAG_PQ_PICTURE_MODE_DOLBYVISION = false;
            FLAG_PQ_PICTURE_MODE_CVUA = true;
        } else {
            FLAG_PQ_PICTURE_MODE = true;
            FLAG_PQ_PICTURE_MODE_SDR = false;
            FLAG_PQ_PICTURE_MODE_HDR10= false;
            FLAG_PQ_PICTURE_MODE_HDR10PLUS= false;
            FLAG_PQ_PICTURE_MODE_HLG = false;
            FLAG_PQ_PICTURE_MODE_DOLBYVISION = false;
            FLAG_PQ_PICTURE_MODE_CVUA = false;
        }
    }

}
