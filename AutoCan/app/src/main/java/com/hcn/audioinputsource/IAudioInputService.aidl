// IAudioInputService.aidl
package com.hcn.audioinputsource;

// Declare any non-default types here with import statements

interface IAudioInputService {
    /**
     * Demonstrates some basic types that you can use as parameters
     * and return values in AIDL.
     */
     void startAuxRecord(int stream_type);
     void stopAuxRecord();
     void setMicrophone(boolean external);
}
