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

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.provider.Settings;
import android.text.TextUtils;

import com.droidlogic.tv.extras.R;
import com.droidlogic.tv.extras.SettingsConstant;
import android.os.SystemProperties;

import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;

import com.droidlogic.app.SystemControlManager;
import com.droidlogic.app.tv.TvControlManager;
import com.droidlogic.app.tv.TvInSignalInfo;
import com.droidlogic.app.tv.DroidLogicTvUtils;
import com.droidlogic.app.tv.ChannelInfo;
import com.droidlogic.app.tv.TvDataBaseManager;
import com.droidlogic.app.DataProviderManager;
import com.droidlogic.app.DroidPqManager;
import android.media.tv.TvContract;
import android.media.AudioManager;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PQSettingsManager {
    public static final String TAG                                  = "PQSettingsManager";
    public static final String CURRENT_DEVICE_ID                    = "current_device_id";
    public static final String CURRENT_CHANNEL_ID                   = "current_channel_id";
    public static final String TV_CURRENT_DEVICE_ID                 = "tv_current_device_id";

    public static final String KEY_PICTURE                          = "picture";
    public static final String KEY_PICTURE_MODE                     = "picture_mode";
    public static final String KEY_BRIGHTNESS                       = "brightness";
    public static final String KEY_CONTRAST                         = "contrast";
    public static final String KEY_COLOR                            = "color";
    public static final String KEY_SHARPNESS                        = "sharpness";
    public static final String KEY_BACKLIGHT                        = "backlight";
    public static final String KEY_TONE                             = "tone";
    public static final String KEY_COLOR_TEMPERATURE                = "color_temperature";
    public static final String KEY_ASPECT_RATIO                     = "aspect_ratio";
    public static final String KEY_DNR                              = "dnr";
    public static final String KEY_3D_SETTINGS                      = "settings_3d";

    public static final String STATUS_STANDARD                      = "standard";
    public static final String STATUS_VIVID                         = "vivid";
    public static final String STATUS_SOFT                          = "soft";
    public static final String STATUS_SPORT                         = "sport";
    public static final String STATUS_MONITOR                       = "monitor";
    public static final String STATUS_BRIGHT                        = "bright";
    public static final String STATUS_DARK                          = "dark";
    public static final String STATUS_HR                            = "hr";
    public static final String STATUS_GAME                          = "game";
    public static final String STATUS_USER                          = "user";
    public static final String FILMMAKER                            = "filmmaker";
    public static final String ENERGY_SAVING                         = "energy_saving";
    public static final String IQ                                   = "iq";
    public static final String STATUS_WARM                          = "warm";
    public static final String STATUS_MUSIC                         = "music";
    public static final String STATUS_NEWS                          = "news";
    public static final String STATUS_MOVIE                         = "movie";
    public static final String STATUS_CINEMA                        = "cinema";
    public static final String STATUS_COOL                          = "cool";
    public static final String STATUS_ON                            = "on";
    public static final String STATUS_OFF                           = "off";
    public static final String STATUS_AUTO                          = "auto";
    public static final String STATUS_4_TO_3                        = "4:3";
    public static final String STATUS_PANORAMA                      = "panorama";
    public static final String STATUS_FULL_SCREEN                   = "full_screen";
    public static final String STATUS_MEDIUM                        = "medium";
    public static final String STATUS_HIGH                          = "high";
    public static final String STATUS_LOW                           = "low";
    public static final String STATUS_3D_LR_MODE                    = "left right mode";
    public static final String STATUS_3D_RL_MODE                    = "right left mode";
    public static final String STATUS_3D_UD_MODE                    = "up down mode";
    public static final String STATUS_3D_DU_MODE                    = "down up mode";
    public static final String STATUS_3D_TO_2D                      = "3D to 2D";
    public static final String STATUS_PCM                           = "pcm";
    public static final String STATUS_STEREO                        = "stereo";
    public static final String STATUS_LEFT_CHANNEL                  = "left channel";
    public static final String STATUS_RIGHT_CHANNEL                 = "right channel";
    public static final String STATUS_RAW                           = "raw";
    public static final String PARAM_HAL_PICTRUE_MODE_STANDARD      = "picture_mode=PQ_MODE_STANDARD";
    public static final String PARAM_HAL_PICTRUE_MODE_GAME          = "picture_mode=PQ_MODE_GAME";

    public static String currentTag                                 = null;

    public static final String PQ_LCEVC_PATH                        = "/sys/class/video/lcevc_en";

    private static final  String  DEVICE_ID_AV = "Composite";
    private static final  String  DEVICE_ID_HDMI = "HDMI";
    private static final  String  DEVICE_ID_SPDIF = "SPDIF";
    private static final  String  DEVICE_ID_AUX = "AUX";
    private static final  String  DEVICE_ID_ARC = "ARC";
    private static final  String  DEVICE_ID_TV = "TV";

    public static final int PERCENT_INCREASE                        = 1;
    public static final int PERCENT_DECREASE                        = -1;

    public static final int COLOR_CUSTOMIZE_MAGENTA      = 0;
    public static final int COLOR_CUSTOMIZE_RED          = 1;
    public static final int COLOR_CUSTOMIZE_SKIN         = 2;
    public static final int COLOR_CUSTOMIZE_YELLOW       = 3;
    public static final int COLOR_CUSTOMIZE_YELLOW_GREEN = 4;
    public static final int COLOR_CUSTOMIZE_GREEN        = 5;
    public static final int COLOR_CUSTOMIZE_BLUE_GREEN   = 6;
    public static final int COLOR_CUSTOMIZE_CYAN         = 7;
    public static final int COLOR_CUSTOMIZE_BLUE         = 8;

    public static final int COLOR_CUSTOMIZE_TYPE_SATURATION    = 0;
    public static final int COLOR_CUSTOMIZE_TYPE_HUE           = 1;
    public static final int COLOR_CUSTOMIZE_TYPE_LUMA          = 2;

    public static final int HDR_TYPE_DOVI                           = 3;

    private final int memcSave                                      = 1;
    private final int mSave                                         = 1;

    private Resources mResources;
    private Context mContext;
    private AudioManager mAudioManager;
    private SystemControlManager mSystemControlManager;
    private TvControlManager mTvControlManager;
    private TvDataBaseManager mTvDataBaseManager;
    private TvControlManager.SourceInput mTvSourceInput;
    private TvControlManager.SourceInput_Type mVirtualTvSource;
    private TvControlManager.SourceInput_Type mTvSource;
    private DroidPqManager mDroidPqManager;
    private int mDeviceId;
    private long mChannelId;
    private int mVideoStd;
    private Activity mActivity;

    public PQSettingsManager (Context context) {
        mContext = context;
        mActivity = (Activity)context;
        mAudioManager = context.getSystemService(AudioManager.class);
        mDeviceId = mActivity.getIntent().getIntExtra(TV_CURRENT_DEVICE_ID, -1);
        mChannelId = mActivity.getIntent().getLongExtra(CURRENT_CHANNEL_ID, -1);
        mResources = mContext.getResources();
        mSystemControlManager = SystemControlManager.getInstance();
        mDroidPqManager = DroidPqManager.getInstance(mContext);
        if (SettingsConstant.needDroidlogicTvFeature(mContext)) {
            ChannelInfo currentChannel;
            if (mTvControlManager == null) {
                mTvControlManager = TvControlManager.getInstance();
            }
            mTvDataBaseManager = new TvDataBaseManager(context);
            mTvSource = DroidLogicTvUtils.parseTvSourceTypeFromDeviceId(mDeviceId);
            mTvSourceInput = DroidLogicTvUtils.parseTvSourceInputFromDeviceId(mDeviceId);
            mVirtualTvSource = mTvSource;

            if (mTvSource == TvControlManager.SourceInput_Type.SOURCE_TYPE_ADTV) {
                logDebug(TAG, false, "channelId: " + mChannelId);
                currentChannel = mTvDataBaseManager.getChannelInfo(TvContract.buildChannelUri(mChannelId));
                if (currentChannel != null) {
                    mVideoStd = currentChannel.getVideoStd();
                    mTvSource = DroidLogicTvUtils.parseTvSourceTypeFromSigType(DroidLogicTvUtils.getSigType(currentChannel));
                    mTvSourceInput = DroidLogicTvUtils.parseTvSourceInputFromSigType(DroidLogicTvUtils.getSigType(currentChannel));
                    logDebug(TAG, false, "currentChannel != null");
                } else {
                    mVideoStd = -1;
                    logDebug(TAG, false, "currentChannel == null");
                }
                if (mVirtualTvSource == mTvSource) {//no channels in adtv input, DTV for default.
                    mTvSource = TvControlManager.SourceInput_Type.SOURCE_TYPE_DTV;
                    mTvSourceInput = TvControlManager.SourceInput.DTV;
                    logDebug(TAG, false, "no channels in adtv input, DTV for default.");
                }
            }
        }
        logDebug(TAG, true, "mDeviceId: " + mDeviceId);
    }

    public static final int PIC_STANDARD = 0;
    public static final int PIC_VIVID = 1;
    public static final int PIC_SOFT = 2;
    public static final int PIC_USER = 3;
    public static final int PIC_CINEMA = 4;
    public static final int PIC_MOVIE = 5;
    public static final int PIC_MONITOR = 6;
    public static final int PIC_GAME = 7;
    public static final int PIC_SPORT = 8;

    public static final int PIC_DV_DARK = 12;
    public static final int PIC_DV_BRIGHT = 13;
    public static final int PIC_IQ = 14;
    public static final int PIC_FILMMAKER = 16;
    public static final int PIC_ENERGY_SAVING = 17;

    public static final int VRR_BASIC = 1;
    public static final int FreeSync = 2;
    public static final int FreeSync_Premium = 3;
    public static final int FreeSync_Premium_Pro = 4;
    public static final int FreeSync_Premium_G_SYNC = 5;

    /*todo:PQ hasn't defined this value yet,
     so it's just drawing the interface for now
     */
    public static final int PIC_HR = 20;


    /******************************
     * Picture UI Func
     *****************************/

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

    public String getPictureModeStatus () {
        int pictureModeIndex = mDroidPqManager.getPictureMode();
        logDebug(TAG, false, "getPictureModeStatus : " + pictureModeIndex);
        switch (pictureModeIndex) {
            case PIC_STANDARD:
                return STATUS_STANDARD;
            case PIC_VIVID:
                return STATUS_VIVID;
            case PIC_SOFT:
                return STATUS_SOFT;
            case PIC_USER:
                return STATUS_USER;
            case PIC_MONITOR:
                return STATUS_MONITOR;
            case PIC_SPORT:
                return STATUS_SPORT;
            case PIC_MOVIE:
                return STATUS_MOVIE;
            case PIC_CINEMA:
                return STATUS_CINEMA;
            case PIC_GAME:
                return STATUS_GAME;
            case PIC_DV_BRIGHT:
                return STATUS_BRIGHT;
            case PIC_DV_DARK:
                return STATUS_DARK;
            case PIC_HR:
                return STATUS_HR;
            case PIC_IQ:
                return IQ;
            case PIC_FILMMAKER:
                return FILMMAKER;
            case PIC_ENERGY_SAVING:
                return ENERGY_SAVING;
            default:
                return STATUS_STANDARD;
        }
    }

    public void setPictureMode (String mode) {
        logDebug(TAG, false, "setPictureMode: " + mode);
        if (mode.equals(STATUS_STANDARD)) {
            mDroidPqManager.setPictureMode(PIC_STANDARD, mSave, 0);
        } else if (mode.equals(STATUS_VIVID)) {
            mDroidPqManager.setPictureMode(PIC_VIVID, mSave, 0);
        } else if (mode.equals(STATUS_SOFT)) {
            mDroidPqManager.setPictureMode(PIC_SOFT, mSave, 0);
        } else if (mode.equals(STATUS_USER)) {
            mDroidPqManager.setPictureMode(PIC_USER, mSave, 0);
        } else if (mode.equals(STATUS_MONITOR)) {
            mDroidPqManager.setPictureMode(PIC_MONITOR, mSave, 0);
        } else if (mode.equals(STATUS_SPORT)) {
            mDroidPqManager.setPictureMode(PIC_SPORT, mSave, 0);
        } else if (mode.equals(STATUS_MOVIE)) {
            mDroidPqManager.setPictureMode(PIC_MOVIE, mSave, 0);
        } else if (mode.equals(STATUS_CINEMA)) {
            mDroidPqManager.setPictureMode(PIC_CINEMA, mSave, 0);
        } else if (mode.equals(STATUS_GAME)) {
            mDroidPqManager.setPictureMode(PIC_GAME, mSave, 0);
        } else if (mode.equals(STATUS_BRIGHT)) {
            mDroidPqManager.setPictureMode(PIC_DV_BRIGHT, mSave, 0);
        } else if (mode.equals(STATUS_DARK)) {
            mDroidPqManager.setPictureMode(PIC_DV_DARK, mSave, 0);
        } else if (mode.equals(STATUS_HR)) {
            // mDroidPqManager.setPictureMode(PIC_HR, mSave, 0);
        }else if (mode.equals(IQ)) {
            mDroidPqManager.setPictureMode(PIC_IQ, mSave, 0);
        }else if (mode.equals(FILMMAKER)) {
            mDroidPqManager.setPictureMode(PIC_FILMMAKER, mSave, 0);
        }else if (mode.equals(ENERGY_SAVING)) {
            mDroidPqManager.setPictureMode(PIC_ENERGY_SAVING, mSave, 0);
        }
    }

    private int setPictureUserMode(String key) {
        logDebug(TAG, false, "setPictureUserMode : "+ key);
        int brightness = mDroidPqManager.getBrightness();
        int contrast = mDroidPqManager.getContrast();
        int color = mDroidPqManager.getSaturation();
        int sharpness = mDroidPqManager.getSharpness();
        int tint = -1;
        tint = mDroidPqManager.getHue();
        int ret = -1;

        switch (mDroidPqManager.getPictureMode()) {
            case PIC_STANDARD:
            case PIC_VIVID:
            case PIC_SOFT:
            case PIC_MONITOR:
            case PIC_SPORT:
            case PIC_MOVIE:
            case PIC_GAME:
                setPictureMode(STATUS_USER);
                break;
            default:
                break;
        }

        logDebug(TAG, false, " brightness=" + brightness + " contrast=" + contrast + " color=" + color + " sharp=" + sharpness);
        if (!key.equals(KEY_BRIGHTNESS))
            mDroidPqManager.setBrightness(brightness, 1);
        else
            ret = brightness;

        if (!key.equals(KEY_CONTRAST))
            mDroidPqManager.setContrast(contrast, 1);
        else
            ret = contrast;

        if (!key.equals(KEY_COLOR))
            mDroidPqManager.setSaturation(color, 1);
        else
            ret = color;

        if (!key.equals(KEY_SHARPNESS))
            mDroidPqManager.setSharpness(sharpness, 1);
        else
            ret = sharpness;

        if (!key.equals(KEY_TONE))
            mDroidPqManager.setHue(tint, 1);
        else
            ret = tint;
        return ret;
    }

    public int getPictureModeSource() {
        int value = mDroidPqManager.getSourceHdrType();
        logDebug(TAG, false, "getPictureModeSource: " + value);
        return value;
    }

    public int getBrightnessStatus() {
        int brightness = mDroidPqManager.getBrightness();
        logDebug(TAG, false, "getBrightnessStatus: " + brightness);
        return brightness;
    }

    public void setBrightness(int step) {
        mDroidPqManager.setBrightness(getBrightnessStatus() + step, 1);
    }

    public int getContrastStatus() {
        int contrast = mDroidPqManager.getContrast();
        logDebug(TAG, false, "getContrastStatus: " + contrast);
        return contrast;
    }

    public void setContrast(int step) {
        mDroidPqManager.setContrast(getContrastStatus() + step, 1);
    }

    public int getColorStatus() {
        int stauration = mDroidPqManager.getSaturation();
        logDebug(TAG, false, "getColorStatus: " + stauration);
        return stauration;
    }

    public void setColor(int step) {
        mDroidPqManager.setSaturation(getColorStatus() + step, 1);
    }

    public int getSharpnessStatus() {
        int sharpness = mDroidPqManager.getSharpness();
        logDebug(TAG, false, "getSharpnessStatus: " + sharpness);
        return sharpness;
    }

    public void setSharpness(int step) {
        mDroidPqManager.setSharpness(getSharpnessStatus() + step, 1);
    }

    public int getToneStatus() {
        int hue = mDroidPqManager.getHue();
        logDebug(TAG, false, "getTintStatus: " + hue);
        return hue;
    }

    public void setTone(int step) {
        logDebug(TAG, false, "setTone: " + step);
        mDroidPqManager.setHue(getToneStatus() + step, 1);
    }

    public int getOsdBrightnessStatus () {
        int value = mDroidPqManager.getOSDBrightness();
        logDebug(TAG, false, "getOsdBrightnessStatus : " + value);
        return value;
    }

    public int getOsdContrastStatus () {
        int value = mDroidPqManager.getOSDContrast();
        logDebug(TAG, false, "getOsdContrastStatus : " + value);
        return value;
    }

    public int getOsdSaturationStatus () {
        int value = mDroidPqManager.getOSDSaturation();
        logDebug(TAG, false, "getOsdSaturationStatus : " + value);
        return value;
    }

    public int getOsdSharpnessStatus () {
        int value = mDroidPqManager.getOsdSharpnessLevel();
        logDebug(TAG, false, "getOsdSharpnessStatus : " + value);
        return value;
    }

    public int getOsdHueStatus () {
        int value = mDroidPqManager.getOSDHue();
        logDebug(TAG, false, "getOsdHueStatus : " + value);
        return value;
    }

    public void setOsdBrightness(int step) {
        int brightness = mDroidPqManager.getOSDBrightness();
        mDroidPqManager.setOSDBrightness(brightness + step, 1);
    }

    public void setOsdContrast(int step) {
        int contrast = mDroidPqManager.getOSDContrast();
        mDroidPqManager.setOSDContrast(contrast + step, 1);
    }

    public void setOsdSaturation(int step) {
        int saturation = mDroidPqManager.getOSDSaturation();
        mDroidPqManager.setOSDSaturation(saturation + step, 1);
    }

    public void SetOsdSharpness(int step) {
        int sharpness = mDroidPqManager.getOsdSharpnessLevel();
        mDroidPqManager.setOsdSharpnessLevel(sharpness + step, 1);
    }

    public void setOsdHue(int step) {
        int sharpness = mDroidPqManager.getOSDHue();
        mDroidPqManager.setOSDHue(sharpness + step, 1);
    }

    public int getBacklightStatus() {
        int backlight = mDroidPqManager.getBacklight();
        logDebug(TAG, false, "getBacklightStatus: " + backlight);
        return backlight;
    }

    public void setBacklightValue (int step) {
        mDroidPqManager.setBacklight(getBacklightStatus() + step, 1);
    }

    public enum Aspect_Ratio_Mode {
        ASPEC_RATIO_AUTO(0),
        ASPEC_RATIO_43(1),
        ASPEC_RATIO_PANORAMA(2),
        ASPEC_RATIO_FULL_SCREEN(3),
        ASPEC_RATIO_DOT_BY_NOT(4);

        private int val;

        Aspect_Ratio_Mode(int val) {
            this.val = val;
        }

        public int toInt() {
            return this.val;
        }
    }

    public int getAspectRatioStatus() {
        int displayMode = mDroidPqManager.getDisplayMode();
        logDebug(TAG, false, "getAspectRatioStatus:" + displayMode);
        if (displayMode == DroidPqManager.display_mode.DISPLAY_MODE_MODE43.toInt()) {
            return Aspect_Ratio_Mode.ASPEC_RATIO_43.toInt();
        } else if (displayMode == DroidPqManager.display_mode.DISPLAY_MODE_FULL.toInt()) {
            return Aspect_Ratio_Mode.ASPEC_RATIO_PANORAMA.toInt();
        } else if (displayMode == DroidPqManager.display_mode.DISPLAY_MODE_169.toInt()) {
            return Aspect_Ratio_Mode.ASPEC_RATIO_FULL_SCREEN.toInt();
        } else if (displayMode == DroidPqManager.display_mode. DISPLAY_MODE_NOSCALEUP.toInt()) {
            return Aspect_Ratio_Mode.ASPEC_RATIO_DOT_BY_NOT.toInt();
        } else {
            return Aspect_Ratio_Mode.ASPEC_RATIO_AUTO.toInt();
        }
    }

    public void setAspectRatio(int mode) {
        logDebug(TAG, false, "setAspectRatio:" + mode);
        if (mode == 0) {
            mDroidPqManager.setDisplayMode(DroidPqManager.display_mode.DISPLAY_MODE_NORMAL, 1);
        } else if (mode == 1) {
            mDroidPqManager.setDisplayMode(DroidPqManager.display_mode.DISPLAY_MODE_MODE43, 1);
        } else if (mode == 2) {
            mDroidPqManager.setDisplayMode(DroidPqManager.display_mode.DISPLAY_MODE_FULL, 1);
        } else if (mode == 3) {
            mDroidPqManager.setDisplayMode(DroidPqManager.display_mode.DISPLAY_MODE_169, 1);
        } else if (mode == 4) {
            mDroidPqManager.setDisplayMode(DroidPqManager.display_mode.DISPLAY_MODE_NOSCALEUP, 1);
        }
    }

    public int getAiColor() {
        int aiColor = mDroidPqManager.getAiColor();
        logDebug(TAG, false, "getAiColor: " + aiColor);
        return aiColor;
    }

    public int setAiColor(int value, int isSave) {
        logDebug(TAG, false, "setAiColor value: " + value + ", isSave: " + isSave);
        return mDroidPqManager.setAiColor(value, isSave);
    }

    public int getAipqModeLevel() {
        int aiPq = mDroidPqManager.getAipqMode();
        logDebug(TAG, false, "getAipqModeLevel: " + aiPq);
        return aiPq;
    }

    public void setAipqModeLevel(int value, int isSave) {
        logDebug(TAG, false, "setAipqModeLevel value: " + value + ", isSave: " + isSave);
        mDroidPqManager.setAipqMode(value, isSave);
    }

    public boolean getAipqInfo(String aipqInfoEnable) {
        return mSystemControlManager.getPropertyBoolean(aipqInfoEnable, false);
    }

    public boolean isAisrLevelEnableMenu() {
        return (mDroidPqManager.getAisrModeKind() > 2);
    }

    public int getAisrModeLevel() {
        int aiSr = mDroidPqManager.getAisrMode();
        logDebug(TAG, false, "getAisrModeLevel: " + aiSr);
        return aiSr;
    }

    public void setAisrModeLevel(int value, int isSave) {
        logDebug(TAG, false, "setAisrModeLevel value: " + value + ", isSave: " + isSave);
        mDroidPqManager.setAisrMode(value, isSave);
    }

    public int getMemcDemoEnabled() {
        final int MEMC_DEMO = 0;
        int demoState = mDroidPqManager.getPQModuleDemoState(MEMC_DEMO);
        logDebug(TAG, false, "getMemcDemoEnabled: " + demoState);
        return demoState;
    }

    public int setMemcDemoEnabled(boolean enable) {
        final int MEMC_DEMO = 0;
        logDebug(TAG, false, "setMemcDemoEnabled: " + enable);
        return mDroidPqManager.setPQModuleDemoState(MEMC_DEMO, enable ? 1 : 0);
    }

    public int getAisreDemoEnabled() {
        final int AISR_DEMO = 1;
        int demoState = mDroidPqManager.getPQModuleDemoState(AISR_DEMO);
        logDebug(TAG, false, "getAisreDemoEnabled: " + demoState);
        return demoState;
    }

    public int setAisreDemoEnabled(boolean enable) {
        final int AISR_DEMO = 1;
        logDebug(TAG, false, "setMemcDemoEnabled: " + enable);
        return mDroidPqManager.setPQModuleDemoState(AISR_DEMO, enable ? 1 : 0);
    }

    public int getPQModuleDemoAisrWin() {
        int aisrWin = mDroidPqManager.getPQModuleDemoAisrWin();
        logDebug(TAG, false, "getPQModuleDemoAisrWin: " + aisrWin);
        return aisrWin;
    }

    public int setPQModuleDemoAisrWin(int value) {
        logDebug(TAG, false, "setPQModuleDemoAisrWin: " + value);
        return mDroidPqManager.setPQModuleDemoAisrWin(value);
    }

    public void setSDR2HDR(boolean enable) {
        logDebug(TAG, false, "setSDR2HDR: " + enable);
        mDroidPqManager.setSdr2Hdr(enable);
    }

    public boolean getSDR2HDR() {
        int sdr2Hdr = mDroidPqManager.getSdr2Hdr();
        logDebug(TAG, false, "setSDR2HDR: " + sdr2Hdr);
        return sdr2Hdr == 1 ? true : false; //1 is on ,0 is off
    }


    /******************************
     * Picture Advance UI Func
     *****************************/

    public int getAdvancedGammaStatus() {
        int gamma = mDroidPqManager.getGamma();
        logDebug(TAG, false, "getAdvancedGammaStatus: " + gamma);
        if (gamma == DroidPqManager.gamma_curve.GAMMA_CURVE_DEFAULT.toInt()) {
            return  DroidPqManager.gamma_curve.GAMMA_CURVE_6.toInt();
        }
        return gamma;
    }

    public void setAdvancedGammaStatus(int value) {
        mDroidPqManager.setGamma(DroidPqManager.gamma_curve.valueOf(value), mSave);
    }

    public boolean isGammaInvisible() {
        return isGammaInvisibleForHdrSourceType() &&
                mDroidPqManager.getPictureMode() == PQSettingsManager.PIC_FILMMAKER;
    }

    public boolean isGammaInvisibleForHdrSourceType() {
        int hdrType = mDroidPqManager.getSourceHdrType();
        return hdrType == Current_Source_Type.PQ_PICTURE_MODE_SDR.toInt()
                || hdrType == Current_Source_Type.PQ_PICTURE_MODE_HDR10.toInt()
                || hdrType == Current_Source_Type.PQ_PICTURE_MODE_HDR10PLUS.toInt()
                || hdrType == Current_Source_Type.PQ_PICTURE_MODE_HLG.toInt();
    }

    public enum RGB_CHANNEL_TYPE {
        RED_CH(0),
        GREEN_CH(1),
        BLUE_CH(2),
        MAX_CH(3);
        private int val;

        RGB_CHANNEL_TYPE(int val) {
            this.val = val;
        }

        public int getVal() {
            return val;
        }
    }

    public int getWhiteBalanceGamma(int channel, int point) {
        int manualGamma = mDroidPqManager.getWhitebalanceGamma(channel, point);
        logDebug(TAG, false, "getWhiteBalanceGamma: " + manualGamma);
        return manualGamma;
    }

    public void setWhiteBalanceGamma(int channel, int point, int offset) {
        logDebug(TAG, false, "setWhiteBalanceGamma channel: " + channel + ", point: " + point + ", offset: " + offset);
        mDroidPqManager.setWhitebalanceGamma(channel, point, offset);
    }

    public int getColorTemperatureStatus() {
        int colorTemp = mDroidPqManager.getColorTemperature();
        logDebug(TAG, false, "getColorTemperatureStatus: " + colorTemp);
        return colorTemp;
    }

    // 0 1 2 3 ~ standard warm1 cool warm2
    public void setColorTemperature(int mode) {
        logDebug(TAG, false, "setColorTemperature: " + mode);
        mDroidPqManager.setColorTemperature(mode, 1);
    }

    public int getAdvancedColorTemperatureRGainStatus() {
        int rGain = mDroidPqManager.getColorTemperatureUserParam().r_gain;
        logDebug(TAG, false, "getAdvancedColorTemperatureRGainStatus: " + rGain);
        return rGain;
    }

    public void setAdvancedColorTemperatureRGainStatus(int value) {
        logDebug(TAG, false, "setAdvancedColorTemperatureRGainStatus: " + value);
        int colorTemp = getColorTemperatureStatus();
        switch (colorTemp) {
                case 0:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.R_GAIN, value);
                    break;
                case 1:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_WARM, 1, DroidPqManager.rgb_type.R_GAIN, value);
                    break;
                case 2:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode. COLOR_TEMP_COLD, 1, DroidPqManager.rgb_type.R_GAIN, value);
                    break;
                case 3:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_USER, 1, DroidPqManager.rgb_type.R_GAIN, value);
                    break;
                default:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.R_GAIN, value);
                    break;
        }
    }

    public int getAdvancedColorTemperatureGGainStatus() {
        int gGain = mDroidPqManager.getColorTemperatureUserParam().g_gain;
        logDebug(TAG, false, "getAdvancedColorTemperatureGGainStatus: " + gGain);
        return gGain;
    }

    public void setAdvancedColorTemperatureGGainStatus(int value) {
        logDebug(TAG, false, "setAdvancedColorTemperatureGGainStatus: " + value);
        int colorTemp = getColorTemperatureStatus();
        switch (colorTemp) {
                case 0:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.G_GAIN, value);
                    break;
                case 1:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_WARM, 1, DroidPqManager.rgb_type.G_GAIN, value);
                    break;
                case 2:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode. COLOR_TEMP_COLD, 1, DroidPqManager.rgb_type.G_GAIN, value);
                    break;
                case 3:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_USER, 1, DroidPqManager.rgb_type.G_GAIN, value);
                    break;
                default:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.G_GAIN, value);
                    break;
        }
    }

    public int getAdvancedColorTemperatureBGainStatus() {
        int bGain = mDroidPqManager.getColorTemperatureUserParam().b_gain;
        logDebug(TAG, false, "getAdvancedColorTemperatureBGainStatus: " + bGain);
        return bGain;
    }

    public void setAdvancedColorTemperatureBGainStatus(int value) {
        logDebug(TAG, false, "setAdvancedColorTemperatureBGainStatus: " + value);
        int colorTemp = getColorTemperatureStatus();
        switch (colorTemp) {
                case 0:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.B_GAIN, value);
                    break;
                case 1:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_WARM, 1, DroidPqManager.rgb_type.B_GAIN, value);
                    break;
                case 2:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode. COLOR_TEMP_COLD, 1, DroidPqManager.rgb_type.B_GAIN, value);
                    break;
                case 3:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_USER, 1, DroidPqManager.rgb_type.B_GAIN, value);
                    break;
                default:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.B_GAIN, value);
                    break;
        }
    }

    public int getAdvancedColorTemperatureROffsetStatus() {
        int rOffset = mDroidPqManager.getColorTemperatureUserParam().r_offset;
        logDebug(TAG, false, "getAdvancedColorTemperatureBGainStatus: " + rOffset);
        return rOffset;
    }

    public void setAdvancedColorTemperatureROffsetStatus(int value) {
        logDebug(TAG, false, "setAdvancedColorTemperatureROffsetStatus: " + value);
        int colorTemp = getColorTemperatureStatus();
        switch (colorTemp) {
                case 0:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.R_POST_OFFSET, value);
                    break;
                case 1:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_WARM, 1, DroidPqManager.rgb_type.R_POST_OFFSET, value);
                    break;
                case 2:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode. COLOR_TEMP_COLD, 1, DroidPqManager.rgb_type.R_POST_OFFSET, value);
                    break;
                case 3:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_USER, 1, DroidPqManager.rgb_type.R_POST_OFFSET, value);
                    break;
                default:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.R_POST_OFFSET, value);
                    break;
        }
    }

    public int getAdvancedColorTemperatureGOffsetStatus() {
        int gOffset = mDroidPqManager.getColorTemperatureUserParam().g_offset;
        logDebug(TAG, false, "getAdvancedColorTemperatureGOffsetStatus: " + gOffset);
        return gOffset;
    }

    public void setAdvancedColorTemperatureGOffsetStatus(int value) {
        logDebug(TAG, false, "setAdvancedColorTemperatureGOffsetStatus: " + value);
        int colorTemp = getColorTemperatureStatus();
        switch (colorTemp) {
                case 0:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.G_POST_OFFSET, value);
                    break;
                case 1:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_WARM, 1, DroidPqManager.rgb_type.G_POST_OFFSET, value);
                    break;
                case 2:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode. COLOR_TEMP_COLD, 1, DroidPqManager.rgb_type.G_POST_OFFSET, value);
                    break;
                case 3:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_USER, 1, DroidPqManager.rgb_type.G_POST_OFFSET, value);
                    break;
                default:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.G_POST_OFFSET, value);
                    break;
        }
    }

    public int getAdvancedColorTemperatureBOffsetStatus() {
        int bOffset = mDroidPqManager.getColorTemperatureUserParam().b_offset;
        logDebug(TAG, false, "getAdvancedColorTemperatureBOffsetStatus: " + bOffset);
        return bOffset;
    }

    public void setAdvancedColorTemperatureBOffsetStatus(int value) {
        logDebug(TAG, false, "setAdvancedColorTemperatureBOffsetStatus: " + value);
        int colorTemp = getColorTemperatureStatus();
        switch (colorTemp) {
                case 0:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.B_POST_OFFSET, value);
                    break;
                case 1:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_WARM, 1, DroidPqManager.rgb_type.B_POST_OFFSET, value);
                    break;
                case 2:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode. COLOR_TEMP_COLD, 1, DroidPqManager.rgb_type.B_POST_OFFSET, value);
                    break;
                case 3:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_USER, 1, DroidPqManager.rgb_type.B_POST_OFFSET, value);
                    break;
                default:
                    mDroidPqManager.setColorTemperatureUserParam(DroidPqManager.color_temp_mode.COLOR_TEMP_STANDARD, 1, DroidPqManager.rgb_type.B_POST_OFFSET, value);
                    break;
        }
    }

    public int getAdvancedDynamicToneMappingStatus() {
        int hdrTmo = mDroidPqManager.getHdrTmoMode();
        logDebug(TAG, false, "getAdvancedDynamicToneMappingStatus: " + hdrTmo);
        return hdrTmo != -1 ? hdrTmo: 0; //0 is on ,1 is off
    }

    public void setAdvancedDynamicToneMappingStatus(int value) {
        logDebug(TAG, false, "setAdvancedDynamicToneMappingStatus: "+value);
        mDroidPqManager.setHdrTmoMode(value, 1);
    }

    public int getAdvancedColorManagementStatus() {
        int colorBase = mDroidPqManager.getColorBaseMode();
        logDebug(TAG, false, "getAdvancedColorManagementStatus: " + colorBase);
        return colorBase != -1 ? colorBase : 0;
    }

    public void setAdvancedColorManagementStatus(int value) {
        logDebug(TAG, false, "setAdvancedColorManagementStatus: " + value);
        mDroidPqManager.setColorBaseMode(value, 1);
    }

    public int getAdvancedGlobalDimmingStatus() {
        int dynamicBacklight = mDroidPqManager.getDynamicBacklight();
        logDebug(TAG, false, "getAdvancedGlobalDimmingStatus " + dynamicBacklight);
        return dynamicBacklight;
    }

    public void setAdvancedGlobalDimmingStatus(int value) {
        logDebug(TAG, false, "setAdvancedGlobalDimmingStatus: "+value);
        mDroidPqManager.setDynamicBacklight(DroidPqManager.dynamic_backlight_mode.valueOf(value), 1);
    }

    public int getAdvancedLocalDimmingStatus() {
        int localDimming = mDroidPqManager.getLocalDimming();
        logDebug(TAG, false, "getAdvancedLocalDimmingStatus: " + localDimming);
        return localDimming;
    }

    public void setAdvancedLocalDimmingStatus(int value) {
        logDebug(TAG, false, "setAdvancedLocalDimmingStatus: "+value);
        mDroidPqManager.setLocalDimming(value, mSave);
    }

    public int getAdvancedBlackStretchStatus() {
        int blackStretch = mDroidPqManager.getBlackExtensionMode();
        logDebug(TAG, false, "getAdvancedBlackStretchStatus: " + blackStretch);
        return blackStretch;
    }

    public void setAdvancedBlackStretchStatus(int value) {
        logDebug(TAG, false, "setAdvancedBlackStretchStatus: "+value);
        mDroidPqManager.setBlackExtensionMode(value, 1);
    }

    public int getAdvancedDNLPStatus() {
        int dnlpMode = mDroidPqManager.getDnlpMode();
        logDebug(TAG, false, "getAdvancedDNLPStatus: " + dnlpMode);
        return dnlpMode != -1 ? dnlpMode :0;
    }

    public void setAdvancedDNLPStatus(int value) {
        logDebug(TAG, false, "setAdvancedDNLPStatus: " + value);
        mDroidPqManager.setDnlpMode(value, 1);
    }

    public int getAdvancedLocalContrastStatus() {
        int localContrast = mDroidPqManager.getLocalContrastMode();
        logDebug(TAG, false, "getAdvancedLocalContrastStatus: " + localContrast);
        return localContrast;
    }

    public void setAdvancedLocalContrastStatus(int value) {
        logDebug(TAG, false, "setAdvancedLocalContrastStatus: "+value);
        mDroidPqManager.setLocalContrastMode(value, 1);
    }

    public int getAdvancedDeBlockStatus() {
        int deblockMode = mDroidPqManager.getDeblockMode();
        logDebug(TAG, false, "getAdvancedDeBlockStatus: " + deblockMode);
        return deblockMode != -1 ? deblockMode :0;
    }

    public void setAdvancedDeBlockStatus(int value) {
        logDebug(TAG, false, "setAdvancedDeBlockStatus: "+value);
        mDroidPqManager.setDeblockMode(value, 1);
    }

    public int getAdvancedDeMosquitoStatus() {
        int demosquitoMode = mDroidPqManager.getDemoSquitoMode();
        logDebug(TAG, false, "getAdvancedDeMosquitoStatus: " + demosquitoMode);
        return demosquitoMode != -1 ? demosquitoMode :0;
    }

    public void setAdvancedDeMosquitoStatus(int value) {
        logDebug(TAG, false, "setAdvancedDeMosquitoStatus: "+value);
        mDroidPqManager.setDemoSquitoMode(value, 1);
    }

    public int getAdvancedDecontourStatus() {
        int smoothPlus = mDroidPqManager.getSmoothPlusMode();
        logDebug(TAG, false, "getAdvancedDecontourStatus: " + smoothPlus);
        return smoothPlus;
    }

    public void setAdvancedDecontourStatus(int value) {
        logDebug(TAG, false, "setAdvancedDecontourStatus: "+value);
        mDroidPqManager.setSmoothPlusMode(value, 1);
    }

    public int getDnrStatus() {
        int nrMode = mDroidPqManager.getNoiseReductionMode();
        logDebug(TAG, false, "getDnrStatus: " + nrMode);
        return nrMode;
    }

    public void setDnr(int mode) {
        logDebug(TAG, false, "setDnr: "+ mode);
        mDroidPqManager.setNoiseReductionMode(mode, 1);
    }

    public int getAdvancedColorCustomizeCyanSaturationStatus() {
        int cyanSaturationStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_CYAN, COLOR_CUSTOMIZE_TYPE_SATURATION);
        logDebug(TAG, false, "cyanSaturationStatus : " + cyanSaturationStatus);
        return cyanSaturationStatus;
    }

    public int getAdvancedColorCustomizeCyanLumaStatus() {
        int cyanLumaStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_CYAN, COLOR_CUSTOMIZE_TYPE_LUMA);
        logDebug(TAG, false, "cyanLumaStatus : " + cyanLumaStatus);
        return cyanLumaStatus;
    }

    public int getAdvancedColorCustomizeCyanHueStatus() {
        int cyanHueStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_CYAN, COLOR_CUSTOMIZE_TYPE_HUE);
        logDebug(TAG, false, "cyanHueStatus : " + cyanHueStatus);
        return cyanHueStatus;
    }

    public int getAdvancedColorCustomizeBlueSaturationStatus() {
        int blueSaturationStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_BLUE, COLOR_CUSTOMIZE_TYPE_SATURATION);
        logDebug(TAG, false, "blueSaturationStatus : " + blueSaturationStatus);
        return blueSaturationStatus;
    }

    public int getAdvancedColorCustomizeBlueLumaStatus() {
        int blueLumStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_BLUE, COLOR_CUSTOMIZE_TYPE_LUMA);
        logDebug(TAG, false, "blueLumStatus : " + blueLumStatus);
        return blueLumStatus;
    }

    public int getAdvancedColorCustomizeBlueHueStatus() {
        int blueHueStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_BLUE, COLOR_CUSTOMIZE_TYPE_HUE);
        logDebug(TAG, false, "blueHueStatus : " + blueHueStatus);
        return blueHueStatus;
    }

    public int getAdvancedColorCustomizeBlueGreenSaturationStatus() {
        int blueGreenSaturationStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_BLUE_GREEN, COLOR_CUSTOMIZE_TYPE_SATURATION);
        logDebug(TAG, false, "blueGreenSaturationStatus : " + blueGreenSaturationStatus);
        return blueGreenSaturationStatus;
    }

    public int getAdvancedColorCustomizeBlueGreenLumaStatus() {
        int blueGreenLumaStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_BLUE_GREEN, COLOR_CUSTOMIZE_TYPE_LUMA);
        logDebug(TAG, false, "blueGreenLumaStatus : " + blueGreenLumaStatus);
        return blueGreenLumaStatus;
    }

    public int getAdvancedColorCustomizeBlueGreenHueStatus() {
        int blueGreenHueStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_BLUE_GREEN, COLOR_CUSTOMIZE_TYPE_HUE);
        logDebug(TAG, false, "blueGreenHueStatus : " + blueGreenHueStatus);
        return blueGreenHueStatus;
    }

    public int getAdvancedColorCustomizeGreenSaturationStatus() {
        int greenSaturationStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_GREEN, COLOR_CUSTOMIZE_TYPE_SATURATION);
        logDebug(TAG, false, "greenSaturationStatus : " + greenSaturationStatus);
        return greenSaturationStatus;
    }

    public int getAdvancedColorCustomizeGreenLumaStatus() {
        int greenLumaStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_GREEN, COLOR_CUSTOMIZE_TYPE_LUMA);
        logDebug(TAG, false, "greenLumaStatus : " + greenLumaStatus);
        return greenLumaStatus;
    }

    public int getAdvancedColorCustomizeGreenHueStatus() {
        int greenHueStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_GREEN, COLOR_CUSTOMIZE_TYPE_HUE);
        logDebug(TAG, false, "greenHueStatus : " + greenHueStatus);
        return greenHueStatus;
    }

    public int getAdvancedColorCustomizeMagentaSaturationStatus() {
        int magentaSaturationStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_MAGENTA, COLOR_CUSTOMIZE_TYPE_SATURATION);
        logDebug(TAG, false, "magentaSaturationStatus : " + magentaSaturationStatus);
        return magentaSaturationStatus;
    }

    public int getAdvancedColorCustomizeMagentaLumaStatus() {
        int magentaLumaStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_MAGENTA, COLOR_CUSTOMIZE_TYPE_LUMA);
        logDebug(TAG, false, "magentaLumaStatus : " + magentaLumaStatus);
        return magentaLumaStatus;
    }

    public int getAdvancedColorCustomizeMagentaHueStatus() {
        int magentaHueStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_MAGENTA, COLOR_CUSTOMIZE_TYPE_HUE);
        logDebug(TAG, false, "magentaHueStatus : " + magentaHueStatus);
        return magentaHueStatus;
    }

    public int getAdvancedColorCustomizeRedSaturationStatus() {
        int redSaturationStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_RED, COLOR_CUSTOMIZE_TYPE_SATURATION);
        logDebug(TAG, false, "redSaturationStatus : " + redSaturationStatus);
        return redSaturationStatus;
    }

    public int getAdvancedColorCustomizeRedLumaStatus() {
        int redLumaStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_RED, COLOR_CUSTOMIZE_TYPE_LUMA);
        logDebug(TAG, false, "redLumaStatus : " + redLumaStatus);
        return redLumaStatus;
    }

    public int getAdvancedColorCustomizeRedHueStatus() {
        int redHueStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_RED, COLOR_CUSTOMIZE_TYPE_HUE);
        logDebug(TAG, false, "redHueStatus : " + redHueStatus);
        return redHueStatus;
    }

    public int getAdvancedColorCustomizeSkinSaturationStatus() {
        int skinSaturationStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_SKIN, COLOR_CUSTOMIZE_TYPE_SATURATION);
        logDebug(TAG, false, "skinSaturationStatus : " + skinSaturationStatus);
        return skinSaturationStatus;
    }

    public int getAdvancedColorCustomizeSkinLumaStatus() {
        int skinLumaStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_SKIN, COLOR_CUSTOMIZE_TYPE_LUMA);
        logDebug(TAG, false, "skinLumaStatus : " + skinLumaStatus);
        return skinLumaStatus;
    }

    public int getAdvancedColorCustomizeSkinHueStatus() {
        int skinHueStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_SKIN, COLOR_CUSTOMIZE_TYPE_HUE);
        logDebug(TAG, false, "skinHueStatus : " + skinHueStatus);
        return skinHueStatus;
    }

    public int getAdvancedColorCustomizeYellowSaturationStatus() {
        int yellowSaturationStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_YELLOW, COLOR_CUSTOMIZE_TYPE_SATURATION);
        logDebug(TAG, false, "yellowSaturationStatus : " + yellowSaturationStatus);
        return yellowSaturationStatus;
    }

    public int getAdvancedColorCustomizeYellowLumaStatus() {
        int yellowLumaStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_YELLOW, COLOR_CUSTOMIZE_TYPE_LUMA);
        logDebug(TAG, false, "yellowLumaStatus : " + yellowLumaStatus);
        return yellowLumaStatus;
    }

    public int getAdvancedColorCustomizeYellowHueStatus() {
        int yellowHueStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_YELLOW, COLOR_CUSTOMIZE_TYPE_HUE);
        logDebug(TAG, false, "yellowHueStatus : " + yellowHueStatus);
        return yellowHueStatus;
    }

    public int getAdvancedColorCustomizeYellowGreenSaturationStatus() {
        int yellowGreenSaturationStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_YELLOW_GREEN, COLOR_CUSTOMIZE_TYPE_SATURATION);
        logDebug(TAG, false, "yellowGreenSaturationStatus : " + yellowGreenSaturationStatus);
        return yellowGreenSaturationStatus;
    }

    public int getAdvancedColorCustomizeYellowGreenLumaStatus() {
        int yellowGreenLumaStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_YELLOW_GREEN, COLOR_CUSTOMIZE_TYPE_LUMA);
        logDebug(TAG, false, "yellowGreenLumaStatus : " + yellowGreenLumaStatus);
        return yellowGreenLumaStatus;
    }

    public int getAdvancedColorCustomizeYellowGreenHueStatus() {
        int yellowGreenHueStatus =
                mDroidPqManager.getColorCustomize(COLOR_CUSTOMIZE_YELLOW_GREEN, COLOR_CUSTOMIZE_TYPE_HUE);
        logDebug(TAG, false, "yellowGreenHueStatus : " + yellowGreenHueStatus);
        return yellowGreenHueStatus;
    }

    public void setAdvancedColorCustomizeBlueSaturationStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeBlueSaturationStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_BLUE, COLOR_CUSTOMIZE_TYPE_SATURATION, step, mSave);
    }

    public void setAdvancedColorCustomizeBlueLumaStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeBlueLumaStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_BLUE, COLOR_CUSTOMIZE_TYPE_LUMA, step, mSave);
    }

    public void setAdvancedColorCustomizeBlueHueStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeBlueHueStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_BLUE, COLOR_CUSTOMIZE_TYPE_HUE, step, mSave);
    }

    public void setAdvancedColorCustomizeBlueGreenSaturationStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeBlueGreenSaturationStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_BLUE_GREEN, COLOR_CUSTOMIZE_TYPE_SATURATION, step, mSave);
    }

    public void setAdvancedColorCustomizeBlueGreenLumaStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeBlueGreenLumaStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_BLUE_GREEN, COLOR_CUSTOMIZE_TYPE_LUMA, step, mSave);
    }

    public void setAdvancedColorCustomizeBlueGreenHueStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeBlueGreenHueStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_BLUE_GREEN, COLOR_CUSTOMIZE_TYPE_HUE, step, mSave);
    }

    public void setAdvancedColorCustomizeCyanSaturationStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeCyanSaturationStatus: " + step);
       mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_CYAN, COLOR_CUSTOMIZE_TYPE_SATURATION, step, mSave);
    }

    public void setAdvancedColorCustomizeCyanLumaStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeCyanLumaStatus: " + step);
       mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_CYAN, COLOR_CUSTOMIZE_TYPE_LUMA, step, mSave);
    }

    public void setAdvancedColorCustomizeCyanHueStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeCyanHueStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_CYAN, COLOR_CUSTOMIZE_TYPE_HUE, step, mSave);
    }

    public void setAdvancedColorCustomizeGreenSaturationStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeGreenSaturationStatus: " + step);
       mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_GREEN, COLOR_CUSTOMIZE_TYPE_SATURATION, step, mSave);
    }

    public void setAdvancedColorCustomizeGreenLumaStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeGreenLumaStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_GREEN, COLOR_CUSTOMIZE_TYPE_LUMA, step, mSave);
    }

    public void setAdvancedColorCustomizeGreenHueStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeGreenHueStatus: " + step);
       mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_GREEN, COLOR_CUSTOMIZE_TYPE_HUE, step, mSave);
    }

    public void setAdvancedColorCustomizeMagentaSaturationStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeMagentaSaturationStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_MAGENTA, COLOR_CUSTOMIZE_TYPE_SATURATION, step, mSave);
    }

    public void setAdvancedColorCustomizeMagentaLumaStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeMagentaLumaStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_MAGENTA, COLOR_CUSTOMIZE_TYPE_LUMA, step, mSave);
    }

    public void setAdvancedColorCustomizeMagentaHueStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeMagentaHueStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_MAGENTA, COLOR_CUSTOMIZE_TYPE_HUE, step, mSave);
    }

    public void setAdvancedColorCustomizeRedSaturationStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeRedSaturationStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_RED, COLOR_CUSTOMIZE_TYPE_SATURATION, step, mSave);
    }

    public void setAdvancedColorCustomizeRedLumaStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeRedLumaStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_RED, COLOR_CUSTOMIZE_TYPE_LUMA, step, mSave);
    }

    public void setAdvancedColorCustomizeRedHueStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeRedHueStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_RED, COLOR_CUSTOMIZE_TYPE_HUE, step, mSave);
    }

    public void setAdvancedColorCustomizeSkinSaturationStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeSkinSaturationStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_SKIN, COLOR_CUSTOMIZE_TYPE_SATURATION, step, mSave);
    }

    public void setAdvancedColorCustomizeSkinLumaStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeSkinLumaStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_SKIN, COLOR_CUSTOMIZE_TYPE_LUMA, step, mSave);
    }

    public void setAdvancedColorCustomizeSkinHueStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeSkinHueStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_SKIN, COLOR_CUSTOMIZE_TYPE_HUE, step, mSave);
    }

    public void setAdvancedColorCustomizeYellowSaturationStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeYellowSaturationStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_YELLOW, COLOR_CUSTOMIZE_TYPE_SATURATION, step, mSave);
    }

    public void setAdvancedColorCustomizeYellowLumaStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeYellowLumaStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_YELLOW, COLOR_CUSTOMIZE_TYPE_LUMA, step, mSave);
    }

    public void setAdvancedColorCustomizeYellowHueStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeYellowHueStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_YELLOW, COLOR_CUSTOMIZE_TYPE_HUE, step, mSave);
    }

    public void setAdvancedColorCustomizeYellowGreenSaturationStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeYellowGreenSaturationStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_YELLOW_GREEN, COLOR_CUSTOMIZE_TYPE_SATURATION, step, mSave);
    }

    public void setAdvancedColorCustomizeYellowGreenLumaStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeYellowGreenLumaStatus: " + step);
        mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_YELLOW_GREEN, COLOR_CUSTOMIZE_TYPE_LUMA, step, mSave);
    }

    public void setAdvancedColorCustomizeYellowGreenHueStatus(int step) {
        logDebug(TAG, false, "setAdvancedColorCustomizeYellowGreenHueStatus: " + step);
       mDroidPqManager.setColorCustomize(COLOR_CUSTOMIZE_YELLOW_GREEN, COLOR_CUSTOMIZE_TYPE_HUE, step, mSave);
    }

    public void ResetAllWhiteBalanceGamma() {
       mDroidPqManager.resetAllWhiteBalanceGamma();
    }

    public void resetAllColorCustomize() {
        mDroidPqManager.resetAllColorCustomize();
    }

    public int getAdvancedMemcSwitchStatus() {
        int memcMode = mDroidPqManager.getMemcMode();
        logDebug(TAG, false, "getAdvancedGlobalDimmingStatus: " + memcMode);
        return memcMode;
    }

    public void setAdvancedMemcSwitchStatus(int value) {
        logDebug(TAG, false, "setAdvancedMemcSwitchStatus: "+value);
        mDroidPqManager.setMemcMode(value, memcSave);
    }

    public int getAdvancedMemcCustomizeDejudderStatus() {
        int dejudderLev = mDroidPqManager.getMemcDeJudderLevel();
        logDebug(TAG, false, "getAdvancedMemcCustomizeDejudderStatus: " + dejudderLev);
        return dejudderLev;
    }

    public void setAdvancedMemcCustomizeDejudderStatus(int value) {
        logDebug(TAG, false, "setAdvancedMemcCustomizeDejudderStatus: "+value);
        mDroidPqManager.setMemcDeJudderLevel(value, mSave);
    }

    public int getAdvancedMemcCustomizeDeblurStatus () {
        int deblurLev = mDroidPqManager.getMemcDeBlurLevel();
        logDebug(TAG, false, "getAdvancedMemcCustomizeDeblurStatus: " + deblurLev);
        return deblurLev;
    }

    public void setAdvancedMemcCustomizeDeblurStatus (int value) {
        logDebug(TAG, false, "setAdvancedMemcCustomizeDeblurStatus: "+value);
        mDroidPqManager.setMemcDeBlurLevel(value, mSave);
    }

    public boolean getMemcFrcGameEnabled() {
        int FrcGameEnabled = mDroidPqManager.getFrcGameMode();
        logDebug(TAG, false, "getMemcFrcGameEnabled: " + FrcGameEnabled);
        return  FrcGameEnabled >= 1;
    }

    public int setMemcFrcGameEnabled(boolean enable) {
        int stateValue = enable? 1: 0;

        int ret = mDroidPqManager.setFrcGameMode(stateValue);
        if (mTvControlManager == null) {
            mTvControlManager = TvControlManager.getInstance();
        }
        if (mTvControlManager != null) {
            logDebug(TAG, true, "SetHdmiGameMemcMode mTvSourceInput: " + mTvSourceInput);
            ret = mTvControlManager.SetHdmiGameMemcMode(mTvSourceInput, stateValue);
        }
        return ret;
    }

    public int getFilmMakerMode() {
        int filmMaker = mDroidPqManager.getFilmMakerMode();
        logDebug(TAG, false, "getFilmMakerMode: " + filmMaker);
        return filmMaker;
    }

    public void setFilmMakerMode(int value) {
        logDebug(TAG, false, "SetFilmMakerMode:" + value);
        mDroidPqManager.setFilmMakerMode(value);
    }

    public boolean isEnableDolbyDarkDetailPref() {
        return hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_AMLDOLBY_DARK_DETAIL);
    }

    public boolean getDolbyDarkDetail() {
        int darkDetail = mDroidPqManager.getDolbyDarkDetail();
        logDebug(TAG, false, "GetDolbyDarkDetail: "+ darkDetail);
        return darkDetail == 1 ? true : false;
    }

    public void setDolbyDarkDetail(boolean enable) {
        logDebug(TAG, false, "setDolbyDarkDetail: " + enable);
        mDroidPqManager.setDolbyDarkDetail(enable ? 1 : 0, mSave);
    }

    public boolean isEnablePrecisionDetailPref() {
        return hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_AMLDOLBY_PECISION_DETAIL);
    }

    public boolean getDolbyPrecisionDetail() {
        int precDetail = mDroidPqManager.getAmDolbyPrecisionDetail();
        logDebug(TAG, false, "getDolbyPrecisionDetail: "+ precDetail);
        return precDetail == 1 ? true : false;
    }

    public void setDolbyPrecisionDetail(boolean enabled) {
        logDebug(TAG, true, "setDolbyPrecisionDetail: " + enabled);
        mDroidPqManager.setAmDolbyPrecisionDetail(enabled ? 1 : 0, mSave);
    }

    public int getAdvancedSRStatus() {
        int SRStatus = mDroidPqManager.getSuperResolution();
        logDebug(TAG, false, "SRStatus: " + SRStatus);
        return SRStatus;
    }

    public void setAdvancedSRStatus(int value) {
        mDroidPqManager.setSuperResolution(value, mSave);
    }

    public int getAdvancedColorSpaceStatus() {
        int colorSpaceStatus = mDroidPqManager.getColorGamutMode();
        logDebug(TAG, false, "colorSpaceStatus: " + colorSpaceStatus);
        return colorSpaceStatus;
    }

    public void setAdvancedColorSpaceStatus (int value) {
        mDroidPqManager.setColorGamutMode(value, mSave);
    }

    public enum COLOR_TYPE {
        COLOR_CYAN(0),
        COLOR_BLUE(1),
        COLOR_BLUE_GREEN(2),
        COLOR_GREEN(3),
        COLOR_MAGENTA(4),
        COLOR_RED(5),
        COLOR_SKIN(6),
        COLOR_YELLOW(7),
        COLOR_YELLOW_GREEN(8),
        MAX_COLOR(9);
        private int val;

        COLOR_TYPE(int val) {
            this.val = val;
        }

        public int getVal() {
            return val;
        }
    }

    public enum CMS_TYPE {
        CMS_SATURATION(0),
        CMS_LUMA(1),
        CMS_HUE(2),
        MAX_CMS(3);
        private int val;

        CMS_TYPE(int val) {
            this.val = val;
        }

        public int getVal() {
            return val;
        }
    }

    public int resetPictureUiSetting() {
        int value = mDroidPqManager.resetCurSrcPqUiSetting();
        logDebug(TAG, false, "resetPictureUiSetting : " + value);
        return value;
    }


    /******************************
     * Picture Common Func
     *****************************/

    public boolean hasPqCaseFunc(DroidPqManager.PqFuncCase type) {
        boolean isSupported = mDroidPqManager.hasPqCaseFunc(type);
        logDebug(TAG, true, type + ", isSupported:" + isSupported);
        return isSupported;
    }

    public int GetSourceHdrType() {
        int srcHdrType = mDroidPqManager.getSourceHdrType();
        logDebug(TAG, false, "GetSourceHdrType: " + srcHdrType);
        return srcHdrType;
    }


    /******************************
     * Others Func
     *****************************/

    public void setPictureModeSDR(String mode) {
        logDebug(TAG, false, "setPictureModeSDR: " + mode);
        if (mode.equals(STATUS_GAME)) {
            mAudioManager.setParameters(PARAM_HAL_PICTRUE_MODE_GAME);
        } else {
            mAudioManager.setParameters(PARAM_HAL_PICTRUE_MODE_STANDARD);
        }
    }

    public String getVideoStd() {
        if (mVideoStd != -1) {
            switch (mVideoStd) {
                case 1:
                    return mResources.getString(R.string.pal);
                case 2:
                    return mResources.getString(R.string.ntsc);
                default:
                    return mResources.getString(R.string.pal);
            }
        }
        return null;
    }

    public boolean isNtscSignalOrNot() {
        if (!SettingsConstant.needDroidlogicTvFeature(mContext)) {
            return false;
        }
        TvInSignalInfo info;
        String videoStd = getVideoStd();
        if (mTvSource == TvControlManager.SourceInput_Type.SOURCE_TYPE_TV
            && videoStd != null && videoStd.equals(mResources.getString(R.string.ntsc))) {
            if (mTvControlManager == null) {
                mTvControlManager = TvControlManager.getInstance();
            }
            info = mTvControlManager.GetCurrentSignalInfo();
            if (info.sigStatus == TvInSignalInfo.SignalStatus.TVIN_SIG_STATUS_STABLE) {
                logDebug(TAG, false, "ATV NTSC mode signal is stable, show Tint");
                return true;
            }
        } else if (mTvSource == TvControlManager.SourceInput_Type.SOURCE_TYPE_AV) {
            if (mTvControlManager == null) {
                mTvControlManager = TvControlManager.getInstance();
            }
            info = mTvControlManager.GetCurrentSignalInfo();
            if (info.sigStatus == TvInSignalInfo.SignalStatus.TVIN_SIG_STATUS_STABLE) {
                String[] strings = info.sigFmt.toString().split("_");
                if (strings[4].contains("NTSC")) {
                    logDebug(TAG, false, "AV NTSC mode signal is stable, show Tint");
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isNtscSignal() {
        final int DEFAULT_VALUE = -1;
        final int NTSC = 2;
        return DataProviderManager.getIntValue(mContext, "current_video_std", DEFAULT_VALUE) == NTSC;
    }

    public int getLcevcStatus() {
        String content = mSystemControlManager.readSysFs(PQ_LCEVC_PATH);
        logDebug(TAG, true, "get raw " + PQ_LCEVC_PATH + ": " + content);
        if (content == null) {
            return 0;
        }
        try {
            Pattern p = Pattern.compile("lcevc_ctrl\\s*:\\s*(\\d+)");
            Matcher m = p.matcher(content);
            if (m.find()) {
                int value = Integer.parseInt(m.group(1));
                logDebug(TAG, true, "get " + PQ_LCEVC_PATH + "=" + value);
                return value;
            }
        } catch (Exception e) {
            logDebug(TAG, true, "get " + PQ_LCEVC_PATH + " error: " + e);
        }
        return 0;
    }

    public void setLcevcStatus(int mode) {
        logDebug(TAG, true, "set "+ PQ_LCEVC_PATH + " " + mode);
        mSystemControlManager.writeSysFs(PQ_LCEVC_PATH, String.valueOf(mode));
    }

    private static final int AUTO_RANGE = 0;
    private static final int FULL_RANGE = 1;
    private static final int LIMIT_RANGE = 2;

    public int getHdmiColorRangeStatus () {
        int value = 0;
        if (mTvControlManager == null) {
            mTvControlManager = TvControlManager.getInstance();
        }
        if (mTvControlManager != null) {
            value = mTvControlManager.GetHdmiColorRangeMode();
        }
        logDebug(TAG, false, "getHdmiColorRangeStatus : " + value);
        return value;
    }

    public void setHdmiColorRangeValue (int value) {
        logDebug(TAG, false, "setHdmiColorRangeValue : "+ value);
        TvControlManager.HdmiColorRangeMode hdmicolor = TvControlManager.HdmiColorRangeMode.AUTO_RANGE;
        switch (value) {
            case AUTO_RANGE :
                hdmicolor = TvControlManager.HdmiColorRangeMode.AUTO_RANGE;
                break;
            case FULL_RANGE :
                hdmicolor = TvControlManager.HdmiColorRangeMode.FULL_RANGE;
                break;
            case LIMIT_RANGE :
                hdmicolor = TvControlManager.HdmiColorRangeMode.LIMIT_RANGE;
                break;
            default:
                hdmicolor = TvControlManager.HdmiColorRangeMode.AUTO_RANGE;
                break;
        }
        if (mTvControlManager == null) {
            mTvControlManager = TvControlManager.getInstance();
        }
        if (mTvControlManager != null) {
            mTvControlManager.SetHdmiColorRangeMode(hdmicolor);
        }
    }

    private String getHardwareDeviceSource() {
        final String TV_LAST_USED_INPUT_ID = "tv_last_used_input_id";
        String savedInputId = Settings.Secure.getString(mContext.getContentResolver(), TV_LAST_USED_INPUT_ID);
        if (TextUtils.isEmpty(savedInputId)) {
            logDebug(TAG, true, "savedInputId is null");
            return null;
        }

        int hardwareDeviceId = DroidLogicTvUtils.getHardwareDeviceId(savedInputId);
        logDebug(TAG, true, "hardwareDeviceId: " + hardwareDeviceId);
        switch (hardwareDeviceId) {
            case DroidLogicTvUtils.DEVICE_ID_AV1:
            case DroidLogicTvUtils.DEVICE_ID_AV2:
                return DEVICE_ID_AV;
            case DroidLogicTvUtils.DEVICE_ID_HDMI1:
            case DroidLogicTvUtils.DEVICE_ID_HDMI2:
            case DroidLogicTvUtils.DEVICE_ID_HDMI3:
            case DroidLogicTvUtils.DEVICE_ID_HDMI4:
                return DEVICE_ID_HDMI;
            case DroidLogicTvUtils.DEVICE_ID_SPDIF:
                return DEVICE_ID_SPDIF;
            case DroidLogicTvUtils.DEVICE_ID_AUX:
                return DEVICE_ID_AUX;
            case DroidLogicTvUtils.DEVICE_ID_ARC:
                return DEVICE_ID_ARC;
            case DroidLogicTvUtils.DEVICE_ID_ADTV:
            case DroidLogicTvUtils.DEVICE_ID_HDMIEXTEND:
                return DEVICE_ID_TV;
            default:
                return null;
        }
    }

    public boolean isHdmiSource() {
        if (mTvSourceInput != null) {
            logDebug(TAG, true, "mTvSource value:" + mTvSource);
            return mTvSource == TvControlManager.SourceInput_Type.SOURCE_TYPE_HDMI;
        } else {
            if (DEVICE_ID_HDMI.equals(getHardwareDeviceSource())) {
                return true;
            }
        }
        return false;
    }

    public boolean isAvSource() {
        if (mTvSourceInput != null) {
            return mTvSource == TvControlManager.SourceInput_Type.SOURCE_TYPE_AV;
        }
        return false;
    }

    public boolean isAtvSource() {
        if (mTvSourceInput != null) {
            return mTvSource == TvControlManager.SourceInput_Type.SOURCE_TYPE_TV;
        }
        return false;
    }

    public boolean isDtvSource() {
        if (mTvSourceInput != null) {
            return mTvSource == TvControlManager.SourceInput_Type.SOURCE_TYPE_DTV
                || mTvSource == TvControlManager.SourceInput_Type.SOURCE_TYPE_ADTV;
        }
        return false;
    }

    public boolean isMpegSource() {
        if (mTvSourceInput != null) {
            return mTvSource == TvControlManager.SourceInput_Type.SOURCE_TYPE_MPEG;
        }
        return false;
    }
    public boolean isNullSource() {
        if (mTvSourceInput == null) {
            return true;
        }
        return false;
    }

    public boolean isSupportedVrr() {
        return  SystemProperties.getBoolean("ro.vendor.platform.support.vrr", false);
    }

    public boolean getVrr() {
        if (mTvControlManager == null) {
            mTvControlManager = TvControlManager.getInstance();
        }
        int vrrEnabled = mTvControlManager.GetVRREnable();
        logDebug(TAG, false, "vrrEnabled: " + vrrEnabled);
        return vrrEnabled == 1; //1 is on ,0 is off
    }

    /**
     * setVrr
     * 1:enable; 0:disable
     */
    public void setVrr(boolean enableVrr) {
        if (mTvControlManager == null) {
            mTvControlManager = TvControlManager.getInstance();
        }
        logDebug(TAG, false, "enableVrr: " + enableVrr);
        mTvControlManager.SetVRREnable(enableVrr ? 1 : 0);
    }

    /**
     * When Picture Mode is FS2 signal, the display needs to obtain vrrmode.
     * @return VRRModeName
     */
    String getVRRModeName() {
        if (mTvControlManager == null) {
            mTvControlManager = TvControlManager.getInstance();
        }
        int vrrModeId = mTvControlManager.GetVRRMode();
        String vrrModeName = null;
        if (vrrModeId == VRR_BASIC
                || vrrModeId == FreeSync
                || vrrModeId == FreeSync_Premium
                || vrrModeId == FreeSync_Premium_Pro
                || vrrModeId == FreeSync_Premium_G_SYNC) {
            vrrModeName = "(" + mTvControlManager.GetVRRModeString() + ")";
        }
        logDebug(TAG, false, "vrrModeId:" + vrrModeId + " vrrModeName:" + vrrModeName);
        return vrrModeName;
    }

    public boolean isSupportQMS() {
        return mTvControlManager.IsSupportQMS();
    }

    public boolean getQMSEnable() {
        return mTvControlManager.GetQMSEnable();
    }

    public void setQMSEnable(boolean enableQms) {
        mTvControlManager.SetQMSEnable(enableQms ? 1 : 0);
    }

    private TvControlManager.HdmiPortID getCurrentHdmiPortId(final int currentSourceInput){
        TvControlManager.HdmiPortID hdmiPortId = null;
        switch (currentSourceInput) {
            case TvControlManager.AM_AUDIO_HDMI1:
                hdmiPortId = TvControlManager.HdmiPortID.HDMI_PORT_1;
                break;
            case TvControlManager.AM_AUDIO_HDMI2:
                hdmiPortId = TvControlManager.HdmiPortID.HDMI_PORT_2;
                break;
            case TvControlManager.AM_AUDIO_HDMI3:
                hdmiPortId = TvControlManager.HdmiPortID.HDMI_PORT_3;
                break;
            case TvControlManager.AM_AUDIO_HDMI4:
                hdmiPortId = TvControlManager.HdmiPortID.HDMI_PORT_4;
                break;
            default:
                break;
        }
        logDebug(TAG, false, "currentSourceInput:" + currentSourceInput
                + " hdmiPortId: " + hdmiPortId);
        return hdmiPortId;
    }

    public boolean isHdmi20Status() {
        TvControlManager.HdmiPortID hdmiPortIdEnum =
            getCurrentHdmiPortId(mTvControlManager.GetCurrentSourceInput());

        if (hdmiPortIdEnum == null) {
            return false;
        }
      // edidversion: Hdmi2.0 state: 0 off, 1 on
        int hdmiEdidVersion = mTvControlManager.GetHdmiEdidVersion(hdmiPortIdEnum);
        logDebug(TAG, false, "hdmiEdidVersion: " + hdmiEdidVersion);

        return hdmiEdidVersion != 0 ? true : false;
    }
}
