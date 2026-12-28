# Headlines — framework-only build (JDK + Android SDK tools + make).
SDK ?= $(HOME)/Android/Sdk
BUILD_TOOLS ?= $(SDK)/build-tools/37.0.0
ANDROID_JAR ?= $(SDK)/platforms/android-36/android.jar
KEYSTORE ?= $(HOME)/.android/debug.keystore
KS_PASS ?= android
KEY_PASS ?= android

BUILD := build
SRC := src/dev/portal/headlines/MainActivity.java
CLASSES := $(BUILD)/classes
CLASSES_JAR := $(BUILD)/headlines-classes.jar
DEX := $(BUILD)/classes.dex
UNSIGNED := $(BUILD)/headlines-unsigned.apk
ALIGNED := $(BUILD)/headlines-aligned.apk
APK := $(BUILD)/headlines.apk

.PHONY: all clean
all: $(APK)

export HEADLINES_KS_PASS := $(KS_PASS)
export HEADLINES_KEY_PASS := $(KEY_PASS)

$(APK): $(UNSIGNED)
	$(BUILD_TOOLS)/zipalign -f 4 $(UNSIGNED) $(ALIGNED)
	$(BUILD_TOOLS)/apksigner sign --ks $(KEYSTORE) --ks-pass env:HEADLINES_KS_PASS \
		--key-pass env:HEADLINES_KEY_PASS --out $(APK) $(ALIGNED)
	$(BUILD_TOOLS)/apksigner verify --verbose $(APK)

$(UNSIGNED): AndroidManifest.xml $(DEX) $(shell find assets res -type f 2>/dev/null)
	mkdir -p $(BUILD)
	$(BUILD_TOOLS)/aapt package -f -M AndroidManifest.xml \
		-A assets -S res -I $(ANDROID_JAR) -F $(UNSIGNED)
	cd $(BUILD) && $(BUILD_TOOLS)/aapt add \
		headlines-unsigned.apk classes.dex

$(DEX): $(SRC)
	mkdir -p $(BUILD)
	rm -rf $(CLASSES)
	mkdir -p $(CLASSES)
	javac -source 8 -target 8 -cp $(ANDROID_JAR) -d $(CLASSES) $(SRC)
	cd $(CLASSES) && jar cf ../headlines-classes.jar .
	$(BUILD_TOOLS)/d8 --min-api 28 --output $(BUILD) $(CLASSES_JAR)

clean:
	rm -rf $(BUILD)
