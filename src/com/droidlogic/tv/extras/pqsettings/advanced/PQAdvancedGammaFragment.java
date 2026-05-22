/*
 * Copyright (c) 2014 Amlogic, Inc. All rights reserved.
 *
 * This source code is subject to the terms and conditions defined in the
 * file 'LICENSE' which is part of this source code package.
 *
 * Description:
 *     AMLOGIC PQAdvancedGammaFragment
 */

package com.droidlogic.tv.extras.pqsettings.advanced;

import android.os.Bundle;
import androidx.preference.SeekBarPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import com.droidlogic.tv.extras.R;
import com.droidlogic.tv.extras.SettingsPreferenceFragment;
import com.droidlogic.tv.extras.pqsettings.PQSettingsManager;
import com.droidlogic.app.DroidPqManager;
import static com.droidlogic.tv.extras.util.DroidUtils.logDebug;

public class PQAdvancedGammaFragment extends SettingsPreferenceFragment implements Preference.OnPreferenceChangeListener {
    private static final String TAG = "PQAdvancedGammaFragment";

    private static final String PQ_PICTURE_ADVANCED_GAMMA = "pq_picture_advanced_gamma";

    private PQSettingsManager mPQSettingsManager;


    public static PQAdvancedGammaFragment newInstance() {
        return new PQAdvancedGammaFragment();
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pq_picture_advanced_gamma, null);
        if (mPQSettingsManager == null) {
            mPQSettingsManager = new PQSettingsManager(getActivity());
        }

        final ListPreference PQPictureAdvancedGammaPref =
                (ListPreference) findPreference(PQ_PICTURE_ADVANCED_GAMMA);
        PQPictureAdvancedGammaPref.setOnPreferenceChangeListener(this);
        PQPictureAdvancedGammaPref.setValue(
                String.valueOf(mPQSettingsManager.getAdvancedGammaStatus()));
        PQPictureAdvancedGammaPref.setEnabled(!mPQSettingsManager.isGammaInvisible());
        PQPictureAdvancedGammaPref
                .setVisible(mPQSettingsManager.hasPqCaseFunc(DroidPqManager.PqFuncCase.PQ_CASE_FUNC_GAMMA));

    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        return super.onPreferenceTreeClick(preference);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        logDebug(TAG, false, "[onPreferenceTreeClick] preference.getKey() = "
                + preference.getKey() + " newValue:" + newValue);
        final int selection = Integer.parseInt((String)newValue);
        switch (preference.getKey()) {
            case PQ_PICTURE_ADVANCED_GAMMA:
                mPQSettingsManager.setAdvancedGammaStatus(selection);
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

}
