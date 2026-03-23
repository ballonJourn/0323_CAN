LOCAL_PATH:= $(call my-dir)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := $(call all-java-files-under, sdk/com/hcn/autocan/aidl/) \
					app/src/main/java/com/hcn/util/HCNConstants.java \
					app/src/main/java/com/hcn//autocan/hiworld/gm/air/AIR.java \
					app/src/main/java/com/hcn//autocan/aidl/AirCtrlManager.java \
					app/src/main/java/com/hcn/autocan/hiworld/gm/setting/MyContants.java \
					app/src/main/java/com/hcn/autocan/hiworld/gm/air/IAir.java
					

LOCAL_NO_MANIFEST:=true
LOCAL_CERTIFICATE := platform
LOCAL_MODULE:= autoCanLib
LOCAL_JAVA_LIBRARIES := framework
LOCAL_MODULE_TAGS := optional
include $(BUILD_JAVA_LIBRARY)

include $(CLEAR_VARS)

LOCAL_MODULE_TAGS := optional

LOCAL_STATIC_JAVA_LIBRARIES += \
    android-support-v4 \
    constraint-layout-solver

LOCAL_STATIC_JAVA_AAR_LIBRARIES := \
        constraint-layout \
				
LOCAL_SRC_FILES := $(call all-java-files-under, app/src/main/java) \
					app/src/main/java/com/hcn/audioinputsource/IAudioInputService.aidl \
LOCAL_SRC_FILES += $(call all-Iaidl-files-under, app/src/main/aidl)

LOCAL_AIDL_INCLUDES += $(LOCAL_PATH)/app/src/main/aidl


					
LOCAL_RESOURCE_DIR := $(LOCAL_PATH)/app/src/main/res
LOCAL_RESOURCE_DIR += $(LOCAL_PATH)/app-language/src/main/res

#LOCAL_ASSET_FILES += $(call find-subdir-assets)
LOCAL_ASSET_DIR :=$(LOCAL_PATH)/app/src/main/assets

LOCAL_MANIFEST_FILE := app/src/main/AndroidManifest.xml

LOCAL_AAPT_FLAGS := \
    --auto-add-overlay \
    --extra-packages android.support.constraint \

LOCAL_SHARED_LIBRARIES :=libserialport
LOCAL_JAVA_LIBRARIES := carservices mediatek-framework
LOCAL_STATIC_JAVA_LIBRARIES += dom4j
LOCAL_STATIC_JAVA_LIBRARIES += hcn_bluetooth
LOCAL_STATIC_JAVA_LIBRARIES += theme-utils

LOCAL_PACKAGE_NAME := AutoCan
LOCAL_CERTIFICATE := platform
LOCAL_PRIVATE_PLATFORM_APIS := true
LOCAL_DEX_PREOPT := false
LOCAL_PROGUARD_FLAG_FILES := app/src/main/proguard.cfg
LOCAL_PROGUARD_ENABLED := full
LOCAL_AAPT_INCLUDE_ALL_RESOURCES := true

include $(BUILD_PACKAGE)




include $(CLEAR_VARS)

LOCAL_SRC_FILES := /app/src/main/jni/SerialPort.c
	
#LOCAL_LDLIBS :=-llog

LOCAL_MODULE := libserialport
LOCAL_CFLAGS += -Wno-unused-parameter
LOCAL_CFLAGS += -Wno-sign-compare
include $(BUILD_SHARED_LIBRARY)

include $(CLEAR_VARS)  
LOCAL_MODULE_TAGS := optional  
LOCAL_PREBUILT_STATIC_JAVA_LIBRARIES := \
    dom4j:app/src/main/libs/dom4j-1.6.1.jar \
    hcn_bluetooth:app/src/main/libs/hcn_bluetooth.jar \
    theme-utils:app/src/main/libs/theme-utils-1.0.0.aar 
include $(BUILD_MULTI_PREBUILT)

