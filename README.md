# About The Project
Danak is the localized version of the software called “[onecourse](https://github.com/XPRIZE/GLEXP-Team-onebillion)“. Danak is designed and developed to expand literacy throughout Farsi-speaking countries, especially for the children in the underdeveloped regions of Iran, Afghanistan, and Tajikistan.
To learn more about this project please visit [here](https://keepchildreninschool.org/what-we-do-2/diliteracy-project/).

# Installation
Download and install latest APK file from [releases page](https://github.com/Diliteracy/danak/releases) on your android device.
After the installation is complete, the application will download some asset files on its first run.

## Build From Source
Open `src` directory in android studio. Before building app from source code you have to provide these API keys and credentials:
``` 
ASSETS_API_USERNAME=
ASSETS_API_PASSWORD=
ASSETS_USERNAME=
ASSETS_PASSWORD=
APPMETRICA_API_KEY=
APPMETRICA_POST_API_KEY=
```
Put snippet above in a file named `secrets.properties`, then provide required API keys and credentials for each line.
The ASSETS_* properties are needed for accessing and downloading asset files from server. You don't really need these for working with application except if you want to work with parts related to asset management. In that case you can put a random string into these properties.
AppMetrica is used for crash, error and event reporting.

With providing the API keys and credentials you can now build the application like any other android applications from android studio.

## Build Variants
There are two sets of build variants you can choose:

1. ChildRelease/ChildDebug
2. ChildDevRelease/ChildDevDebug

Release and debug are self explanatory. The only difference between `Child` and `ChildDev` is how they manage and expect availability of asset files. While in `Child` flavor, app will download assets from a provider or expect an `offline installation` (see [here](#offline-installation)), in `ChildDev` flavor providing asset files is responsibility of the developer and availability of asset files will not be checked on app start. The latter flavor will help developing app faster due to accessibility of alternative methods for providing assets to application. See [here](#pushing-assets-via-adb) for more detail.

## Asset Files
Danak needs lots of audio, video, image and config files so it can function properly. These files are stored in `src/app/src/main/content/` directory.

### Providing Assets
There are three ways to provide asset files to the app.

#### Online Installation
By default app will try to download asset files from a provider **if it was built in `Child` flavor**. Downloaded files will store in internal storage of the device.

#### Offline Installation
An alternative solution for providing assets **in `Child` flavor** is `offline installation`. This way of providing assets is useful specially when there is a need for app installation on lots of devices as this way there is no need to download assets from a provider on each device. Instead after downloading assets once, asset files can be shared through whatever sharing method available.

For using this type of providing assets, you need to use a zip file created out of asset files like below:

1. Put all asset files that are in `src/app/src/main/content/` directory in to a directory named after the `version code` you want to install.
2. Create a json file that contains a `size` field that is the size of all assets in directory you just created (in bytes) and also a `files` field which is an array of asset objects that each contains a `checksum` field which is checksum of the asset file and a `path` field which is the relative path to the asset file from this json file. Name this json file like this: `D_<versionCode>.json`.
3. Put both json file and directory you just created next to each other and in a zip file with the `version code` as its name.
4. Put this zip file into `Android/data/org.kcis.savadd.child_fa/files/` directory on android device. Create directories yourself if they are missing.
5. Run the app and if you done all above steps right, the app will starts offline installation of the assets.

Here is an example of the json file you need to create:
```
{
  "size": 24675647,
  "files: [
    {
      "checksum": "201d361b...",
      "path": "70/path/to/file.jpg"
    },
    ...
  ]
}
```

#### Pushing Assets Via ADB
This solution for providing assets **works with `ChildDev` flavor** and is useful for developers as it will make updates faster and easier. `Danak Utilities` is a command line application designed for automating some tasks needed for developing `Danak`. You can find it in `scripts/danak-utilities-script/`.
For running this utility application simply run the jar file found in that directory. After running the utility app, in `Asset Menu` you can find bunch of commands for pushing assets to your android device. Remember to enable `usb debugging` on your android device as these commands use `adb` for pushing asset files.

# Application Structure
Danak developed based on One Billion's [One Course](https://github.com/XPRIZE/GLEXP-Team-onebillion) application. In this repository `One Course`'s source code is separated into couple of modules which along side other modules specific to this repository, created the Danak application. Read more about this [here](#modules).

## Modules
There are four modules in Danak's source code (`src/` directory).

### app module
This is the main module of the application. It's a common android app module, structured using clean architecture, with MVVM in presentation layer.

### onebillion module
`onebillion` module consists of fundamental classes which exist in `One Course` application's source code. Classes such as UI elements (buttons, ...), opengl related classes and media players. Some changes were done on these classes for better localization for Danak.

### onecourse module
This module contains classes that are related to `One Course` application. Classes in this module use tools or components which are in `onebillion` module. Classes such as [`units`](#units). Some changes were done on these classes for better localization for Danak.

### core module
This module consists of everything that is needed in all other modules.

## Units
Each `unit` is a single section of the app that helps users learn something. It can be in different subjects like literacy, numeracy, etc. Each unit has a presenter that will help user through out that `unit`.
You can read more about units [here](UNITS.md).