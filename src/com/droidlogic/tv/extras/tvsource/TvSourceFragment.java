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

package com.droidlogic.tv.extras.tvsource;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.app.Instrumentation;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.hardware.hdmi.HdmiDeviceInfo;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.provider.Settings;
import android.provider.Settings.Global;
import android.sysprop.HdmiProperties;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.preference.TwoStatePreference;
import android.text.TextUtils;
import android.widget.ListAdapter;
import android.view.KeyEvent;

import com.droidlogic.app.DroidAudioManager;
import com.droidlogic.app.DataProviderManager;
import com.droidlogic.tv.extras.SettingsPreferenceFragment;
import com.droidlogic.tv.extras.R;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.List;

import com.droidlogic.app.tv.TvControlManager;
import com.droidlogic.app.tv.DroidLogicTvUtils;
import com.droidlogic.app.tv.TvScanConfig;
import com.droidlogic.app.tv.ChannelInfo;

import android.hardware.hdmi.HdmiControlManager;
import android.hardware.hdmi.HdmiSwitchClient;
import android.hardware.hdmi.HdmiTvClient;
import android.media.tv.TvInputHardwareInfo;

import vendor.amlogic.hardware.hdmi.inputswitch.HdmiInputSwitchClient;

import com.droidlogic.app.SystemControlManager;
import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;

public class TvSourceFragment extends SettingsPreferenceFragment {

    private static final String TAG = "TvSourceFragment";
    private static final boolean DEBUG = true;

    private static final int MODE_GLOBAL = 0;
    private static final int MODE_LIVE_TV = 1;

    private static final String COMMANDACTION = "action.startlivetv.settingui";
    private static final String PACKAGE_DROIDLOGIC_TVINPUT = "com.droidlogic.tvinput";
    private static final String PACKAGE_DROIDLOGIC_DTVKIT = "com.droidlogic.dtvkit.inputsource";
    private static final String PACKAGE_GOOGLE_VIDEOS = "com.google.android.videos";
    private static final String AMATI_FEATURE = "com.google.android.feature.AMATI_EXPERIENCE";
    private static final String DATA_FROM_TV_APP = "from_live_tv";
    private static final String DATA_REQUEST_PACKAGE = "requestpackage";

    private static final String INPUT_SOURCE_GOOGLE_HOME_KEY = "home";
    private static final String INPUT_ADTV = "ADTV";
    private static final String INPUT_ATV = "ATV";
    private static final String INPUT_DTV = "DTV";
    private static final String INPUT_AV = "AV";
    private static final String INPUT_HDMI = "HDMI";
    private static final String INPUT_HDMI_LOWER = "Hdmi";
    private static final String INPUT_SOURCE_AIRPLAY_KEY = "airplay";
    private static final String INPUT_SOURCE_BT = "BT";
    private static final String PROP_SWITCH_DEBUG_ENABLE = "persist.vendor.tv.debug.hdmi_switch.enable";
    private static final String INPUT_SOURCE_SWITCH_HDMI_PREFIX = "switch_hdmi_";
    private static final int SWITCH_HDMI_PORT_COUNT = 4;
    private static final String EXTRA_SWITCH_VIRTUAL_SOURCE_KEY = "switch_virtual_source_key";
    private static final String INPUT_SOURCE_FREELY_KEY = "freely";

    private static final String KEY_AIRPLAY_PACKAGE_NAME = "com.amlogic.airplay";

    private final String DTVKITSOURCE = "com.droidlogic.dtvkit.inputsource/.DtvkitTvInput/HW19";
    private static final String[] DEFAULT_NAMES = {"TV", "Recorder_1", "Recorder_2", "Tuner_1","Playback_1", "AudioSystem", "Tuner_2",
            "Tuner_3", "Playback_2", "Recorder_3", "Tuner_4", "Playback_3", "Backup_1", "Backup_2", "Secondary_TV"};
    private static final int ADDR_TV = 0;
    private static final int ADDR_SPECIFIC_USE = 14;

    private static final int RESULT_OK = -1;
    private static final int LOGICAL_ADDRESS_AUDIO_SYSTEM = 5;

    private static TvInputManager mTvInputManager;
    private TvControlManager mTvControlManager;
    private HdmiControlManager mHdmiControlManager;

    private final InputsComparator mComparator = new InputsComparator();
    private Context mContext;

    private boolean mFromTvApp;
    private String mStartPackage;

    private HdmiTvClient mTvClient;
    private HdmiSwitchClient mSwitchClient;
    private boolean isSoundBarModeEnabled = false;
    private boolean mIsSwitchBoardConnected = false;

    // if Fragment has no nullary constructor, it might throw InstantiationException, so add this constructor.
    // For more details, you can visit http://blog.csdn.net/xplee0576/article/details/43057633 .
    public TvSourceFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        mContext = getContext();
        if (mTvInputManager == null) {
            mTvInputManager = mContext.getSystemService(TvInputManager.class);
        }
        mTvControlManager = TvControlManager.getInstance();
        mHdmiControlManager = (HdmiControlManager) mContext.getSystemService(Context.HDMI_CONTROL_SERVICE);
        if (mHdmiControlManager != null) {
            mTvClient = mHdmiControlManager.getTvClient();
            if (HdmiProperties.is_switch().orElse(false)) {
                mSwitchClient = mHdmiControlManager.getSwitchClient();
            }
        }
        isSoundBarModeEnabled = DroidAudioManager.getInstance(mContext).isSoundBarModeEnabled();
        if (isSoundBarModeEnabled) {
            checkAvrcpConnected(mContext, connected -> {
                Preference preference = findPreference(INPUT_SOURCE_BT);
                if (preference != null) {
                    preference.setIcon(connected ? R.drawable.ic_bluetooth_connected : R.drawable.ic_bluetooth_disconnected);
                }
            });
        }
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
        boolean inTouchMode = getActivity().getWindow().getDecorView().isInTouchMode();
        logDebug(TAG, true, "onResume  inTouchMode= " + inTouchMode);
        if (inTouchMode) {
            new Thread(() -> {
                try {
                    Thread.sleep(300);
                    Instrumentation inst = new Instrumentation();
                    inst.sendKeyDownUpSync(KeyEvent.KEYCODE_DPAD_UP);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Intent intent = null;

        if (mContext != null) {
            intent = getActivity().getIntent();
        }

        logDebug(TAG, false, "onCreatePreferences  intent= " + intent);
        if (intent != null) {
            mFromTvApp = intent.getIntExtra(DATA_FROM_TV_APP, MODE_GLOBAL) == MODE_LIVE_TV;
            mStartPackage = intent.getStringExtra(DATA_REQUEST_PACKAGE);
        }

        updatePreferenceFragment();
    }

    public void calculatePreSrcToCurSrc(Preference preference) {
        String currentInputId = DroidLogicTvUtils.getCurrentInputId(mContext);
        String inputId = preference.getKey();

        logDebug(TAG, true, "onPreferenceTreeClick SwitchSourceTime PreSource - CurSource " + currentInputId + "-" + inputId);
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        float Time = (float) SystemClock.uptimeMillis() / 1000;
        logDebug(TAG, true, "onPreferenceTreeClick SwitchSourceTime = " + Time);
        final Preference sourcePreference = preference;
        if (sourcePreference.getKey().equals(INPUT_SOURCE_BT)) {
            //If you are currently in the LiveTV playback interface, LiveTV needs to release resources
            Intent intent = new Intent();
            intent.setAction("action.startlivetv.settingui");
            intent.putExtra("bluetooth", true);
            getActivity().sendBroadcast(intent);
            sendAvrcpPassThroughCmd(mContext, true);
            getActivity().finish();
            return true;
        }
        if (sourcePreference.getKey().equals(INPUT_SOURCE_GOOGLE_HOME_KEY)) {
            if (mFromTvApp) {
                Intent intent = new Intent();
                intent.setAction(COMMANDACTION);
                intent.putExtra("go_to_home", true);
                getActivity().sendBroadcast(intent);
            }
            Intent homeIntent = new Intent(Intent.ACTION_MAIN);
            homeIntent.addCategory(Intent.CATEGORY_HOME);
            homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            getPreferenceManager().getContext().startActivity(homeIntent);
            getActivity().finish();
            return true;
        }

        if (sourcePreference.getKey().equals(INPUT_SOURCE_AIRPLAY_KEY)) {
            Intent airplayIntent = new Intent("com.amlogic.tv.AIRPLAY_LAUNCH");
            airplayIntent.putExtra("bring-to-foreground", true);
            getContext().sendBroadcast(airplayIntent, "com.amlogic.permission.AP_APP_LAUNCH_REQUEST");
            getActivity().finish();
            return true;
        }

        if (sourcePreference.getKey().equals(INPUT_SOURCE_FREELY_KEY)) {
            if (mFromTvApp) {
                Intent intent = new Intent();
                intent.setAction(COMMANDACTION);
                intent.putExtra("freely", true);
                intent.putExtra ("launchLocation", "source");
                getActivity().sendBroadcast(intent);
            } else {
                Intent intent = new Intent(TvInputManager.ACTION_SETUP_INPUTS);
                intent.putExtra("freely", true);
                intent.putExtra ("launchLocation", "source");
                getPreferenceManager().getContext().startActivity(intent);
            }
            ((Activity)mContext).finish();
            return true;
        }
        calculatePreSrcToCurSrc(preference);
        List<TvInputInfo> inputList = mTvInputManager.getTvInputList();
        String selectedPreferenceKey = sourcePreference.getKey();
        String selectedInputId = getMappedInputIdForSwitchMode(selectedPreferenceKey, inputList);
        boolean isSwitchVirtualSource = isSwitchVirtualSource(selectedPreferenceKey);

        for (TvInputInfo input : inputList) {
            if (selectedInputId.equals(input.getId())) {
                if (mIsSwitchBoardConnected && input.getType() == TvInputInfo.TYPE_HDMI) {
                    if (!isSwitchVirtualSource) {
                        int portId = DroidLogicTvUtils.getPortId(input);
                        selectedPreferenceKey = INPUT_SOURCE_SWITCH_HDMI_PREFIX + portId;
                        isSwitchVirtualSource = true;
                        logDebug(TAG, true, "map physical to virtual: portId=" + portId
                            + ", key=" + selectedPreferenceKey);
                    }
                }
                if (isSoundBarModeEnabled) {
                    sendAvrcpPassThroughCmd(mContext, false);
                }
                logDebug(TAG, false, "onPreferenceTreeClick:  info=" + input);
                DroidLogicTvUtils.setCurrentInputId(mContext, input.getId());
                if (!input.isPassthroughInput()) {
                    DroidLogicTvUtils.setSearchInputId(mContext, input.getId(), false);
                    if (TextUtils.equals(sourcePreference.getTitle(), mContext.getResources().getString(R.string.input_atv))) {
                        DroidLogicTvUtils.setSearchType(mContext, TvScanConfig.TV_SEARCH_TYPE.get(TvScanConfig.TV_SEARCH_TYPE_ATV_INDEX));
                    } else if (TextUtils.equals(sourcePreference.getTitle(), mContext.getResources().getString(R.string.input_dtv))) {
                        String country = DroidLogicTvUtils.getCountry(mContext);
                        ArrayList<String> dtvList = TvScanConfig.GetTvDtvSystemList(country);
                        DroidLogicTvUtils.setSearchType(mContext, dtvList.get(0));
                    }
                }

                Settings.System.putInt(mContext.getContentResolver(), DroidLogicTvUtils.TV_CURRENT_DEVICE_ID,
                        DroidLogicTvUtils.getHardwareDeviceId(input));

                SystemControlManager mSystemControlManager = SystemControlManager.getInstance();
                if (DTVKITSOURCE.equals(input.getId())) {//DTVKIT SOURCE
                    logDebug(TAG, false, "DtvKit source");
                    mSystemControlManager.SetDtvKitSourceEnable(1);
                } else {
                    logDebug(TAG, false, "Not DtvKit source");
                    mSystemControlManager.SetDtvKitSourceEnable(0);
                }

                if (mFromTvApp) {
                    Intent intent = new Intent();
                    intent.setAction(COMMANDACTION);
                    intent.putExtra("from_tv_source", true);
                    intent.putExtra(TvInputInfo.EXTRA_INPUT_ID, input.getId());
                    if (isSwitchVirtualSource) {
                        intent.putExtra(EXTRA_SWITCH_VIRTUAL_SOURCE_KEY, selectedPreferenceKey);
                    }
                    getActivity().sendBroadcast(intent);
                } else {
                    Intent intent = new Intent(TvInputManager.ACTION_SETUP_INPUTS);
                    intent.putExtra("from_tv_source", true);
                    intent.putExtra(TvInputInfo.EXTRA_INPUT_ID, input.getId());
                    if (isSwitchVirtualSource) {
                        intent.putExtra(EXTRA_SWITCH_VIRTUAL_SOURCE_KEY, selectedPreferenceKey);
                    }
                    if (mStartPackage != null && mStartPackage.equals("com.droidlogic.mboxlauncher")) {
                        getActivity().setResult(RESULT_OK, intent);
                    } else {
                        getPreferenceManager().getContext().startActivity(intent);
                    }
                }
                getActivity().finish();
                break;
            }
        }
        return super.onPreferenceTreeClick(preference);
    }

    private void updatePreferenceFragment() {
        final Context themedContext = getPreferenceManager().getContext();
        final PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(
                themedContext);
        screen.setTitle(R.string.tv_source);
        setPreferenceScreen(screen);

        try {
            mIsSwitchBoardConnected = isSwitchBoardConnected();
            List<TvInputInfo> inputList = mTvInputManager.getTvInputList();
            Collections.sort(inputList, mComparator);
            List<Preference> preferenceList = new ArrayList<Preference>();
            List<HdmiDeviceInfo> hdmiList = getHdmiList();
            HdmiDeviceInfo audioSystem = getOrigHdmiDevice(LOGICAL_ADDRESS_AUDIO_SYSTEM, hdmiList);
            boolean hasAddedSwitchHdmiSources = false;

            boolean isGTV = themedContext.getPackageManager().hasSystemFeature(AMATI_FEATURE);
            if (isGTV) {
                Preference sourcePreference = new Preference(themedContext);
                sourcePreference.setKey(INPUT_SOURCE_GOOGLE_HOME_KEY);
                sourcePreference.setPersistent(false);
                sourcePreference.setIcon(R.drawable.ic_home);
                if (isBasicMode(themedContext)) {
                    sourcePreference.setTitle(R.string.channels_and_inputs_home_title);
                } else {
                    sourcePreference.setTitle(R.string.channels_and_inputs_home_google_title);
                }
                preferenceList.add(sourcePreference);
            }

            if (isApkInstalled(KEY_AIRPLAY_PACKAGE_NAME)) {
                Preference airPlayinputPre = new Preference(themedContext);
                airPlayinputPre.setKey(INPUT_SOURCE_AIRPLAY_KEY);
                airPlayinputPre.setPersistent(false);
                airPlayinputPre.setIcon(R.drawable.air_play);
                airPlayinputPre.setTitle("AirPlay");
                preferenceList.add(airPlayinputPre);
            }

            int hdmiPassthroughCount = 0;
            for (TvInputInfo input : inputList) {
                if (input != null
                        && input.getType() == TvInputInfo.TYPE_HDMI
                        && input.isPassthroughInput()) {
                    hdmiPassthroughCount++;
                }
            }
            if (getFreelyInstallStatus()) {
                Preference freelyPre = new Preference(themedContext);
                freelyPre.setKey(INPUT_SOURCE_FREELY_KEY);
                freelyPre.setPersistent(false);
                freelyPre.setIcon(R.drawable.freely);
                freelyPre.setTitle("Freely");
                preferenceList.add(freelyPre);
            }

            for (TvInputInfo input : inputList) {
                logDebug(TAG, false, "updatePreferenceFragment input " + input + "-->" + input.getType());
                if (isVirtualSwitchSourceSupported() && input.getType() == TvInputInfo.TYPE_HDMI && input.isPassthroughInput()) {
                    int portId = DroidLogicTvUtils.getPortId(input);
                    if (!mIsSwitchBoardConnected && portId > 1) {
                        logDebug(TAG, false, "Skip virtual switch input since board is disconnected: " + input.getId());
                        continue;
                    }
                }
                if (input.isHidden(themedContext)) {
                    logDebug(TAG, false, "updatePreferenceFragment this input hidden");
                    continue;
                }

                if (input.getId().startsWith(PACKAGE_GOOGLE_VIDEOS)) {
                    logDebug(TAG, false, "Skip input (Google Videos source): " + input.getId());
                    continue;
                }

                if (!input.isHardwareInput()) {
                    logDebug(TAG, true, "Skip non-hardware input: " + input.getId());
                    continue;
                }

                int deviceId = DroidLogicTvUtils.getHardwareDeviceId(input);
                if (!isSoundBarModeEnabled
                        && (deviceId == DroidLogicTvUtils.DEVICE_ID_SPDIF
                        || deviceId == DroidLogicTvUtils.DEVICE_ID_AUX
                        || deviceId == DroidLogicTvUtils.DEVICE_ID_ARC)) {
                    logDebug(TAG, true, "updatePreferenceFragment , not a Soundbar scene");
                    continue;
                }
                if (input.isPassthroughInput() && input.getParentId() != null) {
                    // DroidSettings always show the fixed hdmi port related sources, even though
                    // there are no devices connected, so we should only care about the parent
                    // sources.
                    continue;
                }
                if (needMapSwitchHdmiInput(input, mIsSwitchBoardConnected)) {
                    if (!hasAddedSwitchHdmiSources) {
                        addSwitchHdmiPreferences(themedContext, input, preferenceList);
                        hasAddedSwitchHdmiSources = true;
                    }
                    if (hdmiPassthroughCount <= 1) {
                        continue;
                    }
                }
                Preference sourcePreference = new Preference(themedContext);
                sourcePreference.setKey(input.getId());
                sourcePreference.setPersistent(false);
                sourcePreference.setIcon(getIcon(input, isInputEnabled(input)));
                sourcePreference.setTitle(getTitle(themedContext, input, audioSystem, hdmiList));
                preferenceList.add(sourcePreference);
                addSpecificDtv(themedContext, input, preferenceList);
            }
            if (isSoundBarModeEnabled) {
                logDebug(TAG, true, "updatePreferenceFragment add BT input");
                Preference sourcePreference = new Preference(themedContext);
                sourcePreference.setKey(INPUT_SOURCE_BT);
                sourcePreference.setPersistent(false);
                sourcePreference.setIcon(R.drawable.ic_bluetooth_disconnected);
                sourcePreference.setTitle(INPUT_SOURCE_BT);
                preferenceList.add(sourcePreference);
            }
            for (Preference sourcePreference : preferenceList) {
                screen.addPreference(sourcePreference);
            }
        } catch (Exception e) {
            logDebug(TAG, true, "inputList is " + e.getMessage());
        }

    }

    public boolean isBasicMode(Context context) {
        final String SETTINGS_PACKAGE_NAME = "com.android.tv.settings";
        String providerUriString = "";
        try {
            Resources resources = context.getPackageManager()
                    .getResourcesForApplication(SETTINGS_PACKAGE_NAME);
            int id = resources.getIdentifier("basic_mode_provider_uri", "string", SETTINGS_PACKAGE_NAME);
            if (id != 0) {
                providerUriString = resources.getString(id);
            }
        } catch (Exception e) {
            return false;
        }
        if (TextUtils.isEmpty(providerUriString)) {
            logDebug(TAG, false, "ContentProvider for basic mode is undefined.");
            return false;
        }
        // The string "offline_mode" is a static protocol and should not be changed in general.
        final String KEY_BASIC_MODE = "offline_mode";
        try {
            Uri contentUri = Uri.parse(providerUriString);
            Cursor cursor = context.getContentResolver().query(contentUri, null, null, null);
            if (cursor != null && cursor.getCount() != 0) {
                cursor.moveToFirst();
                String basicMode = cursor.getString(cursor.getColumnIndex(KEY_BASIC_MODE));
                return "1".equals(basicMode);
            }
        } catch (IllegalArgumentException | NullPointerException e) {
            logDebug(TAG, true, "Unable to query the ContentProvider for basic mode.");
            return false;
        }
        return false;
    }

    private void addSpecificDtv(Context themedContext, TvInputInfo input, List<Preference> preferenceList) {
        if (DroidLogicTvUtils.isChina(themedContext)
                && input.getType() == TvInputInfo.TYPE_TUNER
                && PACKAGE_DROIDLOGIC_TVINPUT.equals(input.getServiceInfo().packageName)) {
            Preference sourcePreferenceDtv = new Preference(themedContext);
            sourcePreferenceDtv.setKey(input.getId());
            sourcePreferenceDtv.setPersistent(false);
            sourcePreferenceDtv.setIcon(R.drawable.ic_dtv_connected);
            sourcePreferenceDtv.setTitle(R.string.input_dtv);
            if (mTvControlManager.GetHotPlugDetectEnableStatus()) {
                sourcePreferenceDtv.setEnabled(isInputEnabled(input));
            }
            preferenceList.add(sourcePreferenceDtv);
        }
    }

    private boolean isVirtualSwitchSourceSupported() {
        // Debug gate: set persist.vendor.tv.debug.hdmi_switch.enable=false to hide virtual switch sources.
        boolean enabledByDebugProp = SystemProperties.getBoolean(PROP_SWITCH_DEBUG_ENABLE, false);
        if (enabledByDebugProp) {
            return true;
        }
        return HdmiInputSwitchClient.isSupported();
    }

    private boolean hasAnySwitchPortConnected() {
        for (int portIndex = 1; portIndex <= SWITCH_HDMI_PORT_COUNT; portIndex++) {
            if (isSwitchPortConnected(portIndex)) {
                return true;
            }
        }
        return SystemProperties.getBoolean(PROP_SWITCH_DEBUG_ENABLE, true);
    }

    private boolean shouldUseVirtualSwitchSources() {
        return isVirtualSwitchSourceSupported() && hasAnySwitchPortConnected();
    }

    private boolean needMapSwitchHdmiInput(TvInputInfo input, boolean useVirtualSwitchSources) {
        if (!useVirtualSwitchSources || input == null) {
            return false;
        }
        return input.getType() == TvInputInfo.TYPE_HDMI && input.isPassthroughInput();
    }

    private String getMappedInputIdForSwitchMode(String preferenceKey, List<TvInputInfo> inputList) {
        boolean useVirtualSwitchSources = shouldUseVirtualSwitchSources();
        if (!useVirtualSwitchSources || !isSwitchVirtualSource(preferenceKey)) {
            return preferenceKey;
        }
        for (TvInputInfo input : inputList) {
            if (needMapSwitchHdmiInput(input, true)) {
                return input.getId();
            }
        }
        return preferenceKey;
    }

    private boolean isSwitchVirtualSource(String key) {
        return key != null && key.startsWith(INPUT_SOURCE_SWITCH_HDMI_PREFIX);
    }

    private void addSwitchHdmiPreferences(Context themedContext, TvInputInfo input, List<Preference> preferenceList) {
        int[] titleResIds = {
                // R.string.tv_extra_hdmi1,
                // R.string.tv_extra_hdmi2,
                R.string.tv_dp,
                // R.string.tv_type_c
        };
        for (int i = 0; i < titleResIds.length; i++) {
            int portIndex = i + 4; // Port 4 for DP and type-C
            Preference sourcePreference = new Preference(themedContext);
            sourcePreference.setKey(INPUT_SOURCE_SWITCH_HDMI_PREFIX + portIndex);
            sourcePreference.setPersistent(false);
            sourcePreference.setIcon(getSwitchPortIconRes(portIndex));
            sourcePreference.setTitle(titleResIds[i]);
            preferenceList.add(sourcePreference);
        }
    }

    private int getSwitchPortIconRes(int portIndex) {
        return isSwitchPortConnected(portIndex)
                ? R.drawable.ic_hdmi_connected
                : R.drawable.ic_hdmi_disconnected;
    }

    private boolean isSwitchPortConnected(int portIndex) {
        if (portIndex <= 0 || portIndex > SWITCH_HDMI_PORT_COUNT) {
            return false;
        }
        try {
            return HdmiInputSwitchClient.getInstance().getPortStatus(portIndex);
        } catch (RemoteException | RuntimeException e) {
            logDebug(TAG, true, "getPortStatus failed for port " + portIndex
                    + ", reason=" + e.getClass().getSimpleName() + ": " + e.getMessage());
            return false;
        }
    }

    private boolean isSwitchBoardConnected() {
        if (!isVirtualSwitchSourceSupported()) {
            return false;
        }
        try {
            return HdmiInputSwitchClient.getInstance().getRawService().getBoardStatus();
        } catch (RemoteException | RuntimeException e) {
            logDebug(TAG, true, "getBoardStatus failed, reason=" + e.getClass().getSimpleName() + ": " + e.getMessage());
            return false;
        }
    }

    private CharSequence getTitle(Context themedContext, TvInputInfo input, HdmiDeviceInfo audioSystem, List<HdmiDeviceInfo> hdmiList) {
        CharSequence title = "";
        CharSequence label = input.loadLabel(themedContext);
        CharSequence customLabel = input.loadCustomLabel(themedContext);
        if (TextUtils.isEmpty(customLabel) || customLabel.equals(label)) {
            title = label;
        } else {
            title = customLabel;
        }
        logDebug(TAG, true, "getTitle default " + title
                + ", label = " + label + ", customLabel = " + customLabel);
        if (input.isPassthroughInput()) {
            int portId = DroidLogicTvUtils.getPortId(input);
            boolean isSubBoardPresent = isSwitchBoardConnected();
            if (isSubBoardPresent) {
                boolean isPortConnected = isSwitchPortConnected(portId);
                if (isPortConnected) {
                    HdmiDeviceInfo playbackDevice = getPlaybackHdmiDeviceByPort(portId, hdmiList);
                    if (playbackDevice != null) {
                        if (isDirectConnectAddress(playbackDevice.getPhysicalAddress())) {
                            title = playbackDevice.getDisplayName();
                            if (TextUtils.isEmpty(title)) {
                                title = getDefaultDeviceName(playbackDevice.getLogicalAddress());
                            }
                        } else {
                            if (audioSystem != null && audioSystem.getPortId() == portId) {
                                title = audioSystem.getDisplayName();
                                if (TextUtils.isEmpty(title)) {
                                    title = getDefaultDeviceName(audioSystem.getLogicalAddress());
                                }
                            }
                        }
                    } else if (audioSystem != null && audioSystem.getPortId() == portId) {
                        title = audioSystem.getDisplayName();
                        if (TextUtils.isEmpty(title)) {
                            title = getDefaultDeviceName(audioSystem.getLogicalAddress());
                        }
                    }
                }
            } else if (audioSystem != null && audioSystem.getPortId() == portId) {
                // there is an audiosystem connected.
                title = audioSystem.getDisplayName();
                if (title != null && title.length() == 0) {
                    title = getDefaultDeviceName(audioSystem.getLogicalAddress());
                }
            } else {
                HdmiDeviceInfo hdmiDevice = getOrigHdmiDeviceByPort(portId, hdmiList);
                if (hdmiDevice != null) {
                    // there is a playback connected.
                    title = hdmiDevice.getDisplayName();
                    if (title != null && title.length() == 0) {
                        title = getDefaultDeviceName(hdmiDevice.getLogicalAddress());
                    }
                }
            }
        } else if (input.getType() == TvInputInfo.TYPE_TUNER) {
            title = getTitleForTuner(themedContext, input.getServiceInfo().packageName, title, input);
        } else if (TextUtils.isEmpty(title)) {
            title = input.getServiceInfo().name;
        }
        logDebug(TAG, true, "getTitle " + title);
        return title;
    }

    private boolean isDirectConnectAddress(int physicalAddress) {
        return (physicalAddress & 0xF000) == physicalAddress;

    }

    private HdmiDeviceInfo getPlaybackHdmiDeviceByPort(int portId, List<HdmiDeviceInfo> hdmiList) {
        if (hdmiList == null) {
            return null;
        }
        for (HdmiDeviceInfo info : hdmiList) {
            if (info.getPortId() == portId && info.getDeviceType() == HdmiDeviceInfo.DEVICE_PLAYBACK) {
                return info;
            }
        }
        for (HdmiDeviceInfo info : hdmiList) {
            if (info.getPortId() == portId && info.getDeviceType() != HdmiDeviceInfo.DEVICE_AUDIO_SYSTEM) {
                return info;
            }
        }
        return null;
    }

    private CharSequence getTitleForTuner(Context themedContext, String packageName, CharSequence label, TvInputInfo input) {
        CharSequence title = label;
        if (PACKAGE_DROIDLOGIC_TVINPUT.equals(packageName)) {
            title = themedContext.getString(DroidLogicTvUtils.isChina(themedContext) ? R.string.input_atv : R.string.input_long_label_for_tuner);
        } else if (TextUtils.isEmpty(label)) {
            if (PACKAGE_DROIDLOGIC_DTVKIT.equals(packageName)) {
                title = themedContext.getString(R.string.input_dtv_kit);
            } else if (PACKAGE_GOOGLE_VIDEOS.equals(packageName)) {
                title = themedContext.getString(R.string.input_google_channel);
            } else {
                title = input.getServiceInfo().name;
            }
        }

        logDebug(TAG, true, "getTitleForTuner title " + title + " for package " + packageName);
        return title;
    }

    private List<HdmiDeviceInfo> getHdmiList() {
        if (mTvClient == null && mSwitchClient == null) {
            logDebug(TAG, true, "mTvClient and mSwitchClient null!");
            return null;
        }
        if (mTvClient != null) {
            return mTvClient.getDeviceList();
        } else if (mSwitchClient != null) {
            return mSwitchClient.getDeviceList();
        }
        return null;
    }

    /**
     * The update of hdmi device info will not notify TvInputManagerService now.
     */
    private HdmiDeviceInfo getOrigHdmiDeviceByPort(int portId, List<HdmiDeviceInfo> hdmiList) {
        if (hdmiList == null) {
            logDebug(TAG, true, "mTvInputManager or mTvClient maybe null");
            return null;
        }
        for (HdmiDeviceInfo info : hdmiList) {
            if (info.getPortId() == portId) {
                return info;
            }
        }
        return null;
    }

    private HdmiDeviceInfo getOrigHdmiDevice(int logicalAddress, List<HdmiDeviceInfo> hdmiList) {
        if (hdmiList == null) {
            logDebug(TAG, true, "mTvInputManager or mTvClient maybe null");
            return null;
        }
        for (HdmiDeviceInfo info : hdmiList) {
            if ((info.getLogicalAddress() == logicalAddress)) {
                return info;
            }
        }
        return null;
    }

    private boolean isInputEnabled(TvInputInfo input) {
        HdmiDeviceInfo hdmiInfo = input.getHdmiDeviceInfo();
        if (hdmiInfo != null && !TextUtils.isEmpty(input.getParentId())) {
            logDebug(TAG, false, "isInputEnabled:  hdmiInfo=" + hdmiInfo);
            return true;
        }

        if (mIsSwitchBoardConnected && input.getType() == TvInputInfo.TYPE_HDMI) {
            int portId = DroidLogicTvUtils.getPortId(input);
            boolean isPortConnected = isSwitchPortConnected(portId);
            return isPortConnected;
        }

        int deviceId = DroidLogicTvUtils.getHardwareDeviceId(input);
        logDebug(TAG, false, "===== getHardwareDeviceId:tvInputId = " + input.getId());
        logDebug(TAG, false, "===== deviceId : " + deviceId);
        TvControlManager.SourceInput tvSourceInput = DroidLogicTvUtils.parseTvSourceInputFromDeviceId(deviceId);
        int connectStatus = -1;
        if (tvSourceInput != null) {
            connectStatus = mTvControlManager.GetSourceConnectStatus(tvSourceInput);
        } else {
            logDebug(TAG, false, "===== cannot find tvSourceInput");
        }

        return !input.isPassthroughInput() || 1 == connectStatus || deviceId == DroidLogicTvUtils.DEVICE_ID_SPDIF;
    }

    static String getDefaultDeviceName(int address) {
        if (address >= ADDR_TV && address <= ADDR_SPECIFIC_USE) {
            return DEFAULT_NAMES[address];
        }
        return "";
    }

    private class InputsComparator implements Comparator<TvInputInfo> {
        @Override
        public int compare(TvInputInfo lhs, TvInputInfo rhs) {
            if (lhs == null) {
                return (rhs == null) ? 0 : 1;
            }
            if (rhs == null) {
                return -1;
            }

           /* boolean enabledL = isInputEnabled(lhs);
            boolean enabledR = isInputEnabled(rhs);
            if (enabledL != enabledR) {
                return enabledL ? -1 : 1;
            }*/

            int priorityL = getPriority(lhs);
            int priorityR = getPriority(rhs);
            if (priorityL != priorityR) {
                return priorityR - priorityL;
            }

            String customLabelL = (String) lhs.loadCustomLabel(getContext());
            String customLabelR = (String) rhs.loadCustomLabel(getContext());
            if (!TextUtils.equals(customLabelL, customLabelR)) {
                customLabelL = customLabelL == null ? "" : customLabelL;
                customLabelR = customLabelR == null ? "" : customLabelR;
                return customLabelL.compareToIgnoreCase(customLabelR);
            }

            String labelL = (String) lhs.loadLabel(getContext());
            String labelR = (String) rhs.loadLabel(getContext());
            labelL = labelL == null ? "" : labelL;
            labelR = labelR == null ? "" : labelR;
            return labelL.compareToIgnoreCase(labelR);
        }

        private int getPriority(TvInputInfo info) {
            switch (info.getType()) {
                case TvInputInfo.TYPE_TUNER:
                    return 9;
                case TvInputInfo.TYPE_HDMI:
                    HdmiDeviceInfo hdmiInfo = info.getHdmiDeviceInfo();
                    if (hdmiInfo != null && hdmiInfo.isCecDevice()) {
                        return 8;
                    }
                    return 7;
                case TvInputInfo.TYPE_DVI:
                    return 6;
                case TvInputInfo.TYPE_COMPONENT:
                    return 5;
                case TvInputInfo.TYPE_SVIDEO:
                    return 4;
                case TvInputInfo.TYPE_COMPOSITE:
                    return 3;
                case TvInputInfo.TYPE_DISPLAY_PORT:
                    return 2;
                case TvInputInfo.TYPE_VGA:
                    return 1;
                case TvInputInfo.TYPE_SCART:
                default:
                    return 0;
            }
        }
    }

    private int getIcon(TvInputInfo info, boolean isConnected) {
        int icon = R.drawable.ic_dtv_connected;
        if (info.isPassthroughInput()) {
            icon = getIconForPassthrough(info, isConnected);
        }
        return icon;
    }

    private int getIconForPassthrough(TvInputInfo info, boolean isConnected) {
        switch (info.getType()) {
            case TvInputInfo.TYPE_TUNER:
                if (isConnected) {
                    return DroidLogicTvUtils.isChina(mContext) ? R.drawable.ic_atv_connected : R.drawable.ic_atsc_connected;
                } else {
                    return DroidLogicTvUtils.isChina(mContext) ? R.drawable.ic_atv_disconnected : R.drawable.ic_atsc_disconnected;
                }
            case TvInputInfo.TYPE_HDMI:
                if (isConnected) {
                    return R.drawable.ic_hdmi_connected;
                } else {
                    return R.drawable.ic_hdmi_disconnected;
                }
            case TvInputInfo.TYPE_COMPOSITE:
                if (isConnected) {
                    return R.drawable.ic_av_connected;
                } else {
                    return R.drawable.ic_av_disconnected;
                }
            default:
                if (isConnected) {
                    return R.drawable.ic_spdif_connected;
                } else {
                    return R.drawable.ic_spdif_disconnected;
                }
        }
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

    private boolean isApkInstalled(String packageName) {
        PackageManager packageManager = getPreferenceManager().getContext().getPackageManager();
        try {
            packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private void checkAvrcpConnected(Context context, BluetoothCheckCallback callback) {
        handleAvrcpController(context, callback, null);
    }

    private void sendAvrcpPassThroughCmd(Context context, boolean isPlayCmd) {
        handleAvrcpController(context, null, isPlayCmd);
    }

    private void handleAvrcpController(Context context, BluetoothCheckCallback callback, Boolean isPlayCmd) {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        bluetoothAdapter.getProfileProxy(context, new BluetoothProfile.ServiceListener() {
            @Override
            public void onServiceConnected(int profile, BluetoothProfile proxy) {
                boolean hasConnectedDevice = false;
                try {
                    Class<?> avrcpClass = Class.forName("android.bluetooth.BluetoothAvrcpController");
                    if (bluetoothAdapter.isEnabled() && avrcpClass.isInstance(proxy)) {
                        Object avrcpController = avrcpClass.cast(proxy);
                        Method getConnectedDevicesMethod = avrcpClass.getMethod("getConnectedDevices");
                        List<BluetoothDevice> devices = (List<BluetoothDevice>) getConnectedDevicesMethod.invoke(avrcpController);
                        hasConnectedDevice = !devices.isEmpty();
                        logDebug(TAG, true, "AVRCP connected devices: " + devices.size());

                        if (isPlayCmd != null) {
                            Method sendPassThroughCmd = avrcpClass.getMethod(
                                    "sendPassThroughCmd",
                                    BluetoothDevice.class, int.class, int.class);
                            BluetoothAdapter.getDefaultAdapter().setScanMode(
                                    isPlayCmd ? BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE : BluetoothAdapter.SCAN_MODE_CONNECTABLE);
                            for (BluetoothDevice device : devices) {
                                if (isPlayCmd) {
                                    sendPassThroughCmd.invoke(avrcpController, device, 0x44, 0);
                                    sendPassThroughCmd.invoke(avrcpController, device, 0x44, 1);
                                    Settings.Global.putString(
                                            mContext.getContentResolver(), "a2dp_source_state", "connected");
                                    SystemControlManager.getInstance().setProperty(
                                            "persist.vendor.tv.sink_audio_input_mute", "0");
                                } else {
                                    sendPassThroughCmd.invoke(avrcpController, device, 0x46, 0);
                                    sendPassThroughCmd.invoke(avrcpController, device, 0x46, 1);
                                    Settings.Global.putString(
                                            mContext.getContentResolver(), "a2dp_source_state", "disconnected");
                                    SystemControlManager.getInstance().setProperty(
                                            "persist.vendor.tv.sink_audio_input_mute", "1");
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    logDebug(TAG, true, "===== Exception : " + e);
                } finally {
                    bluetoothAdapter.closeProfileProxy(BluetoothProfile.AVRCP_CONTROLLER, proxy);
                    if (callback != null) {
                        callback.onResult(hasConnectedDevice);
                    }
                }
            }

            @Override
            public void onServiceDisconnected(int profile) { }
        }, BluetoothProfile.AVRCP_CONTROLLER);
    }

    private boolean getFreelyInstallStatus() {
        boolean result = false;
        if (null != mContext) {
            result = DataProviderManager.getBooleanValue(mContext, "opapp_installed", false);
        }
        logDebug(TAG, true, "getFreelyInstallStatus : " + result);
        return result;
    }

    interface BluetoothCheckCallback {
        void onResult(boolean connected);
    }
}