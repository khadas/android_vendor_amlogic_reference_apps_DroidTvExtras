package com.android.tv.opapp;

import com.android.tv.opapp.IOpAppCallbackListener;

interface IOpAppCommandService {
    void onOpAppInstall(IOpAppCallbackListener callback);
    void onOpAppUninstall(IOpAppCallbackListener callback);
}
