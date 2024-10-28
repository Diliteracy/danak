# Danak

<img src="./img/logo.png" align="right" alt="Danak logo" width="120" height="120">

Danak is the localized version of the software called “[onecourse](https://github.com/XPRIZE/GLEXP-Team-onebillion)“. Danak is designed and developed to expand literacy throughout Farsi-speaking countries, especially for the children in the underdeveloped regions of Iran, Afghanistan, and Tajikistan.
To learn more about this project please visit [here](https://keepchildreninschool.org/what-we-do-2/diliteracy-project/).

## Installation

Download and install the latest APK file from the [releases page](https://github.com/Diliteracy/danak/releases) on your android device.
After the installation is complete, the application will download necessary asset files during its first run.

### Build From Source

Open `src` directory in the Android Studio. Before building app from source code you have to provide these API keys and credentials:

```text
ASSETS_API_USERNAME=
ASSETS_API_PASSWORD=
ASSETS_USERNAME=
ASSETS_PASSWORD=
APPMETRICA_API_KEY=
APPMETRICA_POST_API_KEY=
ASSETS_ZIP_FILE_CHECKSUM=
```

Place the above snippet in a file named `secrets.properties`, then provide the necessary API keys and credentials for each line.
The `ASSETS_*` properties are required for accessing and downloading asset files from the server. You don't need these properties to use the application unless you want to work with asset management features. In that case, you can use a random string for these properties.
AppMetrica is used for crash, error and event reporting.
The `ASSETS_ZIP_FILE_CHECKSUM` is required for `offline installation` (see [here](#offline-installation)).

With the API keys and credentials provided, you can now build the application in Android Studio just like any other Android application.

### Build Variants

There are two sets of build variants to choose from:

1. ChildRelease/ChildDebug
2. ChildDevRelease/ChildDevDebug

The `release` and `debug` are self-explanatory. The key difference between `Child` and `ChildDev` lies in how they manage and expect the availability of asset files. In the `Child` flavor, the app will either download assets from a provider or rely on an `offline installation` (see [here](#offline-installation)). In contrast, with the `ChildDev` flavor, it is the developer’s responsibility to provide asset files, and the app will not check for their availability at startup. This flavor accelerates development by offering alternative methods for providing assets to the application. For more details, see [here](#pushing-assets-via-adb).

### Asset Files

Danak requires numerous audio, video, image, and configuration files to function properly. These files are stored in the `src/app/src/main/content/` directory.

#### Providing Assets

There are three ways to provide asset files to the app.

##### Online Installation

By default, when the application is built in **the `Child` flavor**, it will attempt to download asset files from a provider. The downloaded files will be stored in the device's internal storage.

##### Offline Installation

An alternative method for providing assets in **the `Child` flavor** is through `offline installation`. This approach is particularly beneficial for scenarios involving app installation on multiple devices, as it eliminates the need to download assets separately on each device. Instead, once the assets are downloaded, they can be distributed using any available sharing method. To utilize this asset providing method, create a ZIP file from the asset files as described below:

1. Move all asset files located in the `src/app/src/main/content/` directory into a new directory named after the `version code` you wish to install.
2. Create a JSON file with the following structure:
   * A `size` field representing the total size of all assets within the newly created directory, measured in bytes.
   * A `files` array containing individual asset objects. Each asset object should include:
      * A `checksum` field, which is the checksum of the asset file.
      * A `path` field, indicating the relative path to the asset file from the JSON file.
      * A `size` field, representing the size of the asset file in bytes.

    Name this JSON file in the format: `D_<versionCode>.json`.
3. Place both the JSON file and the newly created directory side by side, then compress them into a ZIP file named after the `version code`.
4. Include the MD5 checksum of the ZIP file in the `secrets.properties` file. Format it as follows:

    ```text
    ASSETS_ZIP_FILE_CHECKSUM=<checksum_of_the_zip_file>
    ```

5. Ensure that this ZIP file is made accessible to the application. You can achieve this by, for example, copying it onto a flash drive and connecting it via OTG, or by copying it directly to the device's storage.
6. Launch the application on your device. When the asset installation screen appears, select the "Offline Installation" option.
7. Select the ZIP file you previously created.
8. The assets will then be installed directly from the selected ZIP file.

Here’s how you could structure the JSON file:

```text
{
  "size": <total_size_in_bytes>,
  "files": [
    {
      "checksum": "<checksum_of_asset_1>",
      "path": "<relative_path_to_asset_1>",
      "size": <size_of_asset_1_in_bytes>
    },
    {
      "checksum": "<checksum_of_asset_2>",
      "path": "<relative_path_to_asset_2>",
      "size": <size_of_asset_2_in_bytes>
    }
    ...
  ]
}
```

##### Pushing Assets Via ADB

This asset providing solution works with **the `ChildDev` flavor** and is particularly beneficial for developers, as it facilitates faster and easier updates. `Danak Utilities` is an application designed to automate various tasks needed for developing `Danak`. It is located in the `scripts/danak-utilities-script/` directory. To run this utility application, execute the JAR file found in that directory. After launching the utility app, the `Asset Menu` provides a range of commands for pushing assets to your Android device. Ensure that `USB debugging` is enabled on your device, as these commands utilize `adb` to transfer the asset files.

## Application Structure

Danak is developed based on One Billion's [One Course](https://github.com/XPRIZE/GLEXP-Team-onebillion) application. Within this repository, the source code for One Course is organized into several modules. These, in conjunction with additional modules specific to this repository, form the Danak application. For further details, read more [here](#modules).

### Modules

There are four modules in Danak's source code (`src/` directory).

#### app module

This is the primary module of the application. It follows a typical Android app module structure and is organized using clean architecture, with the presentation layer implementing the MVVM pattern.

#### onebillion module

The `onebillion` module comprises essential classes from the `One Course` application's source code. These include UI elements (e.g., buttons), OpenGL-related classes, and media players. Modifications were made to these classes to enhance localization for Danak.

#### onecourse module

This module includes classes that are associated with the `One Course` application. The classes in this module utilize tools or components found in the `onebillion` module, such as [`units`](#units). Modifications were made to these classes to improve localization for Danak.

#### core module

This module consists of everything that is needed in all other modules.

### Units

Each unit is a distinct section of the app designed to facilitate user learning on various subjects, such as literacy and numeracy. Each unit includes a presenter to guide users through the content. For further details, please refer to [this document](UNITS.md).
