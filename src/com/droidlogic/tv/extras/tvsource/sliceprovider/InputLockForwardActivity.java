// Copyright 2024 Google Inc. All Rights Reserved.

package com.droidlogic.tv.extras.tvsource.sliceprovider;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.UserHandle;
import android.util.Log;
import com.droidlogic.tv.extras.tvsource.sliceprovider.utils.InputLock;

/**
 * Forward Input lock request to launcherX and handle PIN check result.
 */
public class InputLockForwardActivity extends Activity {
    private static final String TAG = "InputLockForwardActivity";
    private static final boolean DEBUG = true;
    private static final String REQUEST_TITLE = "request_title";
    private static final String REQUEST_DESC = "request_desc";
    private static final String REQUEST_ACTION = "request_action";
    private static final String KEY_LOCK_OR_UNLOCK_INPUT_ID = "lock_or_unlock_input_id";
    private static final int REQUEST_CONFIRM_PIN = 1;
    private boolean mPendingLock = false;
    private Uri mPendingUri = null;

    public static Intent getStartIntent(
            Context context, String title, String desc, boolean lock, Uri uri) {
        Intent intent = new Intent(context, InputLockForwardActivity.class);
        intent.putExtra(REQUEST_TITLE, title);
        intent.putExtra(REQUEST_DESC, desc);
        intent.putExtra(REQUEST_ACTION, lock);
        intent.setData(uri);
        return intent;
    }

    @Override
    protected void onStart() {
        if (DEBUG)
            Log.d(TAG, "onStart: " + getIntent());
        super.onStart();
        final String title = getIntent().getStringExtra(REQUEST_TITLE);
        final String desc = getIntent().getStringExtra(REQUEST_DESC);
        mPendingLock = getIntent().getBooleanExtra(REQUEST_ACTION, false);
        mPendingUri = getIntent().getData();

        final Intent intent = InputLock.createPinAuthIntent(title, desc);
        startActivityForResultAsUser(intent, REQUEST_CONFIRM_PIN, UserHandle.CURRENT);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode == REQUEST_CONFIRM_PIN) {
            Log.d(TAG, "Got result from app: " + resultCode);
            if (resultCode == Activity.RESULT_OK) {
                final String inputId = mPendingUri.getQueryParameter(KEY_LOCK_OR_UNLOCK_INPUT_ID).toString();;
                if (inputId == null) {
                    throw new IllegalArgumentException("No input ID from Uri. Uri: " + mPendingUri);
                }
                InputLock.setInputLocked(InputLockForwardActivity.this, inputId, mPendingLock, UserHandle.USER_SYSTEM);
                getContentResolver().notifyChange(mPendingUri, null);
            }
        }
        finish();
    }
}
