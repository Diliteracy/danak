# About The Project
Danak is the localized version of the software called “[onecourse](https://github.com/XPRIZE/GLEXP-Team-onebillion)“. Danak is designed and developed to expand literacy throughout Farsi-speaking countries, especially for the children in the underdeveloped regions of Iran, Afghanistan, and Tajikistan.
To learn more about this project please visit [here](https://keepchildreninschool.org/what-we-do-2/diliteracy-project/).

# Installation
Download and install latest APK file from [releases page](https://github.com/Diliteracy/danak/releases) on your android device.
After the installation is completed, some asset files will be downloaded by the application with the first run. Keep the application running until the download is complete.

## Build From Source

Open `src` directory in android studio. Before building app from source code you have to provide these three API keys:
```
DROPBOX_API_KEY=
APPMETRICA_API_KEY=
APPMETRICA_POST_API_KEY=
```
Put snippet above in your `local.properties` file then provide an API key for each line. You can use your own API key for testing purposes.
Dropbox is used for providing essential asset files to the app. These asset files must upload to Dropbox in a bunch of zip files with certain names and sizes. Read more about asset files [here](#asset-files).
AppMetrica is used for crash, error and event reporting.

With providing the API keys you can now build the application like any other android applications from android studio.

## Build Variants
There are two sets of build variants you can choose:

1. ChildRelease/ChildDebug
2. ChildDevRelease/ChildDevDebug

Release and debug are self explanatory. The only difference between `Child` and `ChildDev` is how they manage and expect availability of asset files. While in `Child` flavor, app will download assets from a provider such as Dropbox or expect an `offline installation` (see [here](#offline-installation)), in `ChildDev` flavor providing asset files is responsibility of the developer and availability of asset files will not be checked on app start. The latter flavor will help developing app faster due to accessibility of alternative methods for providing assets to application. See [here](#pushing-assets-via-adb) for more detail.

## Asset Files
Danak needs lots of audio, video, image and config files so it can function properly. These files are stored in `src/app/src/main/content/` directory.

### Preparing Assets
While `ChildDev` will work with assets as they are, `Child` flavor needs assets to be in a specific format and structure. `docs-scripts/asset-management-v2/create-files.py` will create some zip files out of assets in the correct structure. This script will use git tags for versioning assets so make sure to create a tag before running the script.
Files created by this script must uploaded to a provider such as Dropbox so app can download assets it needs from that provider. See [here](#online-installation) for more info. `docs-scripts/asset-management-v2/upload-to-dropbox.py` can be used to upload files to Dropbox. Just remember to pass your Dropbox API key to it.
`docs-scripts/asset-management-v2/create-files.py` will also create `batch` directory for `offline installation`. See [here](#offline-installation) for more info.

### Providing Assets
There are three ways to provide asset files to the app.

#### Online Installation
By default app will try to download asset files from a provider such as Dropbox **if it was built in `Child` flavor**. Downloaded files will store in internal storage of the device.

#### Offline Installation
An alternative solution for providing assets **in `Child` flavor** is `offline installation`. This way of providing assets is useful specially when there is a need for app installation on lots of devices as this way there is no need to download assets from a provider on each device. Instead after downloading assets once, asset files can be shared through whatever sharing method available.
For installing app on a device using this method follow these steps:
1. Install APK file of Danak on the device **but don't run it**.
2. Download `batch` directory associated to APK version that just installed. Remember `batch` directories named after `version code` not `version name` so pay attention to installed APK's `version code`.
3. Move `batch` directory to `Android/data/org.kcis.savadd.child_fa/files/` on the device (using PC is advisable because of limitations in newer android versions).
   After that you should have something like this: `Android/data/org.kcis.savadd.child_fa/files/batch-<versionCode>/`
4. If all above steps are done correctly in first start app will ask you if you want an `offline installation` or an `online installation`. Choose `offline installation` and wait for the installation to be completed.
5. After that installation is completed you can remove `Android/data/org.kcis.savadd.child_fa/files/batch-<versionCode>/` from the device as asset files are already copied to internal storage.

#### Pushing Assets Via ADB
This solution for providing assets **works with `ChildDev` flavor** and is useful for developers as it will make updates faster and easier. `Danak Utilities` is a command line application designed for automating some tasks needed for developing `Danak`. You can find it in `docs-scripts/danak-utilities-script/`.
For running this utility application simply run the jar file found in that directory. After running the utility app, in `Asset Menu` you can find bunch of commands for pushing assets to your android device. Remember to enable `usb debugging` on your android device as these commands use `adb` for pushing asset files.

# Application Structure
Danak developed based on One Billion's [One Course](https://github.com/XPRIZE/GLEXP-Team-onebillion) application. In this repository `One Course`'s source code is separated into couple of modules which along side other modules specific to this repository, created Danak application. Read more about this [here](#modules).

## Modules
There are four modules in Danak's source code (`src/` directory).

### app module
This is the main module of the application. It's a common android app module, structured using clean architecture, with MVVM in presentation layer.

### onebillion module
`onebillion` module consists of fundamental classes which exist in `One Course` application's source code. Classes such as UI elements (buttons, ...), opengl related classes and media players. Some changes were done on these classes for better localization for Danak.

### onecourse module
This module contains classes that related to `One Course` application. Classes in this module use tools or components which are in `onebillion` module. Classes such as [`units`](#units). Some changes were done on these classes for better localization for Danak.

### core module
This module consists of everything that is needed in all other modules.

## Units
Each `unit` is a single section of app that helps users learn something. It can be in different subjects like literacy, numeracy, etc. Each unit has a presenter that will help user through out that `unit`.