

SDK:=/usr/lib/android-sdk
V:=35
PLATFORM:=$(SDK)/platforms/android-$(V)
ANDROID_JAR:=$(SDK)/platforms/android-$(V)/android.jar
# TOOLS:=/usr/lib/android-sdk/build-tools/$(V).0.0
# aapt2:=$(TOOLS)/aapt2
# apksigner:=$(TOOLS)/apksigner
# d8:=$(TOOLS)/d8
# zipalign:=$(TOOLS)/zipalign
# ← these tools are sof-linked to /usr/bin/

KDIR:=/usr/share/kotlin/kotlinc/lib

# $(info make sure to install these Debian packages: google-android-platform-35-installer google-android-build-tools-35.0.0-installer openjdk-25-jre  build-essential kotlin)

aapt2:=$(shell which aapt2)
ifndef aapt2
$(error could not locate aapt2)
endif

apksigner:=$(shell which apksigner)
ifndef apksigner
$(error could not locate apksigner)
endif

d8:=$(shell which d8)
ifndef d8
$(error could not locate d8)
endif

zipalign:=$(shell which zipalign)
ifndef zipalign
$(error could not locate zipalign)
endif

kotlinc:=$(shell which kotlinc)
ifndef kotlinc
$(error could not locate kotlinc)
endif

tStamp != date '+%m-%d_%H%M'
TS0 = mkdir -p $(@D); date >> $@; printf "$$(tail $@)\n" > $@; chgrp tmp $@
TS = -@$(TS0)
