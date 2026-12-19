
# On Debian linux, to get the files/binaries from require-packages.mk, install the following packages:
# google-android-platform-35-installer google-android-build-tools-35.0.0-installer openjdk-25-jre  build-essential kotlin

include require-packages.mk

KTs:=$(addprefix src/java/com/chalaev/yawerty/,$(addsuffix .kt, PhoneticEngine YawertyImeService MainActivity))

build/app-debug.apk: build/aligned.apk debug.keystore $(apksigner)
	$(apksigner) sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android build/aligned.apk
	cp build/aligned.apk build/app-debug.apk

build/aligned.apk: build/dex/classes.dex
	jar uf build/unsigned.apk -C build/dex classes.dex
	zipalign -f -p 4 build/unsigned.apk $@

build/dex/classes.dex: build/classes.txt $(ANDROID_JAR) $(KDIR)/kotlin-stdlib.jar $(KDIR)/kotlin-stdlib-jdk7.jar $(KDIR)/kotlin-stdlib-jdk8.jar
	$(d8) --lib $(ANDROID_JAR) --output build/dex \
build/obj/com/chalaev/yawerty/*.class \
$(KDIR)/kotlin-stdlib.jar $(KDIR)/kotlin-stdlib-jdk7.jar $(KDIR)/kotlin-stdlib-jdk8.jar

build/classes.txt: build/unsigned.apk $(KTs) $(ANDROID_JAR) $(KDIR)/kotlin-stdlib.jar $(KDIR)/kotlin-stdlib-jdk7.jar $(KDIR)/kotlin-stdlib-jdk8.jar
	$(kotlinc) $(KTs) build/gen/com/chalaev/yawerty/R.java \
		-cp "$(ANDROID_JAR):$(KDIR)/kotlin-stdlib.jar:$(KDIR)/kotlin-stdlib-jdk7.jar:$(KDIR)/kotlin-stdlib-jdk8.jar" \
		-d build/obj
	find build/obj -name "*.class" > $@

build/unsigned.apk:build/compiled_res.zip $(ANDROID_JAR) AndroidManifest.xml
	$(aapt2) link -I $(ANDROID_JAR) \
		--manifest AndroidManifest.xml --min-sdk-version 33 --target-sdk-version 37 \
		--auto-add-overlay \
		--java build/gen \
		-o $@ build/compiled_res.zip

build/compiled_res.zip: src/res/layout/input_view.xml
	mkdir -p build/gen build/obj build/dex build/apk
	$(aapt2) compile --dir src/res -o build/compiled_res.zip

debug.keystore:
	keytool -genkey -v -keystore $@ -alias androiddebugkey -keypass android -storepass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug, O=Android, C=US"

clean:
	rm -rf build
	@echo "remove debug.keystore manually if needed"

emacs:=$(shell which emacs)
ifdef emacs
src/java/com/chalaev/yawerty/%.kt src/res/layout/%.xml: org/%.org keyboard.org org/read-tables.el
	emacs -Q --batch -l org/read-tables.el --eval="(progn (setq org-confirm-babel-evaluate nil) (find-file \"$<\") (run-init-block) (org-babel-tangle-file \"$(notdir $<)\"))"

fullclean: clean
	-rm $(addprefix src/java/com/chalaev/yawerty/,PhoneticEngine.kt YawertyImeService.kt) src/res/layout/input_view.xml
endif

.PHONY: clean fullclean
