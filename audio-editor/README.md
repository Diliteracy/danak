# Audio Editor (audio-editor)

An Audio Editor For OneCourse

## Install the dependencies
```bash
npm install
```

### Start the app in development mode (hot-code reloading, error reporting, etc.)
```bash
quasar dev
```


### Build the app for production
```bash
quasar build            # for SPA
npm run -m electron     # for ELECTRON
```

### Customize the configuration
See [Configuring quasar.conf.js](https://quasar.dev/quasar-cli/quasar-conf-js).

## `Note!` First run audio-editor-server

## `Note!` Don't forget to install wine64 on linux if you intend to build windows executable (Electron version) on linux

## Change App Icon

This app uses Quasar [icon-genie app extension](https://github.com/quasarframework/app-extension-icon-genie/). In order to change icons when building the app, replace ___app-icon.png & app-splashscreen.png___ files in root folder

## Develop

This app uses [Peaks.js](https://github.com/bbc/peaks.js) library from BBC, to annotate an __MP3__ file.

For UI, [Quasar Framework](https://quasar.dev/) is used. This a VueJs UI library which empower us to share one code-base among Apache Cordova, Electron, SPA and SSR.

## ROADMAP
 
 Add support for creating folders for each story book