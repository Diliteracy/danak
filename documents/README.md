# SavadD-DigitalLiteracy Documentation

This is a native Android project written in Java (Android Studio IDE) using OPENGL E.S 2.0 framework. So Android device __MUST have OPENGL 2.0__

## Table of Contents

- ## Getting Started

    - ### [Folder Structure](#folder-structure)

    - ### [Build and Test](#build-and-test)

        - ### [Build Types](#build-types)

        - ### [Product Flavors](#product-flavors)
        
        - ### [Build for Development](#build-for-development)

        - ### [Build for Production](#build-for-production)

        - ### [Build for Production Check List](#build-for-production-check-list)
        
    - ### [Develop](#develop)

        - ### [OneCourse Repository](#onecourse-repository)
                
        - ### [OneCourse Localization Notes](#onecourse-localization-notes)
        
        - ### [An Application to Make Stories](#an-application-to-make-stories)

        - ### [Convert Audio Files](#convert-audio-files)

        - ### [Translate Stories](#translate-stories)
        
        - ### [Test Units](#test-units)

        - ### [Vectors for Numbers](#vector-for-numbers)

        - ### [Play Zone Videos](#play-zone-videos)

        - ### [Asset Management](#asset-management)

        - ### [Units](#units)

        - ### [Literacy Units](#literacy-units)

        - ### [Sign](#sign)

        - ### [Hash Main and Patch files](#has-main-and-patch-files)

        - ### [Persian letter handler](#persian-letter-handler)

        - ### [OCM_FatController](#ocm-fatcontroller)

    - ### [Scripts](#scripts)

        - ### [app-assets&#46;ps1](#app-assets&#46;ps1)

        - ### [app-db&#46;ps1](#app-db&#46;ps1)

        - ### [app-video-thumbnails&#46;ps1](#app-video-thumbnails&#46;ps1)

        - ### [app-copy-word&#46;ps1](#app-copy-word&#46;ps1)
        
        - ### [prefix-helper&#46;ps1](#prefix-helper&#46;ps1)
        
        - ### [search-text-helper&#46;ps1](#search-text-helper&#46;ps1)
        
        - ### [video-thumbnail-helper&#46;ps1](#video-thumbnail-helper&#46;ps1)
        
        - ### [to-m4a&#46;ps1](#to-m4a&#46;ps1)
        
        - ### [to-mp3&#46;ps1](#to-mp3&#46;ps1)

        - ### [wordcomponent_word_tag_maker&#46;py](#wordcomponent_word_tag_maker&#46;py)

        - ### [wordcomponent_word_tag_maker.py](#wordcomponent_word_tag_maker.py)

        - ### [check-images-with-wordcomponents.py](#check-images-with-wordcomponents.py)

        - ### [check-units-words.py](#check-units-words.py)
        
        - ### [check-puzzle-words.py](#check-puzzle-words.py)
        
        - ### [check-sm3a-words.py](#check-sm3a-words.py)

        - ### [create-main-patch.ps1](#create-main-patch.ps1)

        - ### [asset-server.ps1](#asset-server.ps1)

        - ### [kcis-fc-let-creator](#kcis-fc-let-creator)

---

## Folder Structure

- __audio-editor__: The SPA / ELECTRON app for creating stories
- __audio-editor-server__: The NODEJS server app for creating stories
- __docs-scripts__: Helper scripts for manipulating external assets
- __documents__: Source code documentation
- ~~__phrase-anal__~~: ~~Source code of Phrase-Analysis app~~
- __src__
    - __app/src/main__
        - __content__: assets
        - __config__: App startup configuration in .plist files
        - __fonts__: Fonts that are used in app
        - __res__: Android specific resources
        - __java/org/onebillion/onecourse__: Source code

---

## Build and Test

Open __src/__ folder in Android Studio. 

Open _build.gradle (:app)_ file from _Project_ panel.

Choose a build variant and run the app.

## Build Types

There are many build types in buld.gradle:

- ___debug_thin__: Debug mode without bundled assets (src/main/content). In this mode assets either need to be copied using _/docs-scripts/push-assets.sh_ or it will download from server.
- ___debug_full__: Debug mode with all assets bundled.
- ___release_thin__: Release mode without bundled assets (src/main/content). In this mode assets either need to be copied using _/docs-scripts/push-assets.sh_ or it will download from server.
- ___release_full__: Release mode with all assets bundled.
- ___distribution_thin__: Distribution mode without bundled assets (src/main/content). In this mode assets either need to be copied using _/docs-scripts/push-assets.sh_ or it will download from server.
- ___distribution_full__: Distribution mode with all assets bundled.

_Note:_ __distribution_thin__ and __distribution_full__ are likely to be removed because they are not used.

## Product Flavors
- __child__: The final product for end users (children) which will download assets from server.
- __child_dev__: Child version which used by developers and assets need to be copied using _/docs-scripts/push-assets.sh_.
- __child_fat__: The final product for end users (children) with all assets bundled. _Note_ that, this is likely to be removed because it is not used anymore.
- __instructor__: The final product for instructors which will download assets from server.
- __instructor_dev__: Instructor version which used by developers and assets need to be copied using _/docs-scripts/push-assets.sh_.
- __instructor_fat__: The final product for end users (children) with all assets bundled. _Note_ that, this is likely to be removed because it is not used anymore.
- __literacy_test_case__ and __literacy_test_case_dev__ and __literacy_testcase_fat__: Some test-cases for literacy app.

## Build for Development

As the apk has many _assets_ (src/main/content) we need a way to make building and installing the APK faster.

In build variant panel choose an appropriate one which neither bundled assets in apk nor download from server, based on the above build types and product flavors.

Doing so will make the APK about 5MB in size, but application needs `src/main/content` folder. So go to the `docs-scripts` folder and run __[push-assets.sh](#push-assets.sh)__. This script will use __adb__ to push `assets to external storage`.

Now run application from Android Studio.

## Build for Production

For production we have two options either __embed assets__ into the APK which is not recommended
or let app download its needed assets from server.
Currently we use the latter.

In build variant panel choose an appropriate one based on the above build types and product flavors.

Now run application from Android Studio.

## Build for Production Check List

Before uploading any APK for either test and deployment you should check these with the __Content Team__:

| Item | Content Team | File(s) |
| ---- | ------------ | ------- |
| All units list | [ ] | content/masterlists |
| Build Variant | [ ] | build.gradle |
| versionCode & versionNumber | [ ] | build.gradle |
| Fat Controller | [x] | Whether to use OCM_FatController_Orig or OCM_FatController_Saeid |
| SESSION_UNIT_COUNT | [x] | OCM_FatController |
| fat_controller_playzone_active_hour  | [x] | child_thin_fa.plist<br>child_fa.plist<br>instructor_thin_fa.plist<br>instructor_fa.plist |
| fat_controller_night_mode_hours | [x] | previous row files |
| debug_build_number | [ ] | in instructor pilist files, prefix version with `i-` |

---

## Develop

## OneCourse Repository

Main repository is [here](https://github.com/XPRIZE/GLEXP-Team-onebillion)

## OneCourse Localization Notes

You can read it [here](./LOCALIZE.md)

## An Application to Make Stories

For story books in application, there are __audio-editor-server__ and __audio-editor__  apps. For editing and creating __.ETPA__ files choose the latest version of `audio-editor-x.y.z` [from this release folder on dropbox](https://www.dropbox.com/sh/9h0wzbm5suo2lwr/AADpGsDsNuFCaGs8P_WqMqGca?dl=0). Run server and open http://localhost:10300/app in browser.

## Convert Audio Files

App uses `MPEG4-AAC` codec (.m4a files) for its audio. You can convert your mp3 files using the `to-m4a.sh` script inside _docs-scripts_ folder. In order to be able to use that script, you'll need __ffmpeg__ to be installed and accessible via command-line.

## Translate Stories

In `src/main/content/oc-reading/books` there are all the already translated story books each in a folder with `xr-` prefix.

Each folder has a `local/fa` folder inside. In that directory there's a `book.xml` file which has all the pages and paragraphs (Read more about this [here under part 4. Stories](./LOCALIZE.MD)) and there's an `pX_Y.etpa` associated with each page and paragraph of that page (X: page index, Y: paragraph index).

For translate new stories we need to create above files and copy them to correct directories.

For example here we translate _xr-rain_ to persian:

First we need to seperate paragraphs into `pX_Y.mp3` files with `Audacity`.

![Seperate paras with Audacity](pics/audacity-1.png?raw=true "Seperate paras with Audacity")

So we have `p0_1.mp3`, `p1_1.mp3`, `p2_1.mp3`, ..., `p8_1.mp3`.

Now we should seperate every words in each `pX_Y.mp3` using _kcis-audio-editor-x.y.z_ like below.

![Seperate words with Audio Editor](pics/audio-editor-1.png?raw=true "Seperate words with Audio Editor")

App works with `.m4a` files so we have to convert `.mp3` files. See [Convert Audio Files](#convert-audio-files).

Now copy and paste all `pX_Y.m4a` and `pX_Y.etpa` files to `src/main/content/oc-reading/books/xr-rain/local/fa`.

Put paragraphs in `book.xml`.

![Put paragraphs in book.xml](pics/book-xml-1.png?raw=true "Put paragraphs in book.xml")

Now for translating questions, first we need to seperate and save each question into their english translation file using `Audacity`. Note that file names __MUST__ remain unchanged.

Place question files also in `src/main/content/oc-reading/books/xr-rain/local/fa`.

![Place all files in books directory](pics/folder-1.png?raw=true "Place all files in books directory")

Finally run [update-book.sh](#update-book&#46;sh).

## Test Units

- Play all units of a day one-by-one to check that after the last unit, community mode (grid menu) is shown.

- Play some units of a day. Then reopen app. Now, you must be able to continue from where you closed the app.

- Play some units of a day. Close the app. Forward tablet's date by one day. Open the app. You must be able to continue from where you closed the app, `except for when you've stepped into a new week, thus first unit of the week must come first`.

- Open app. Tap on the left-bottom corner. A dialog is shown. Enter `remus`. The community mode (grid menu) is shown. `This action will mark all units of the day as completed`.

- Using __remus__ and __forwarding tablet's date__, you'll be able to finish all units. After all units are finished, you must be directed back to the first unit of app.

## Vectors for Numbers

All vectors for numbers have been done. But you may need locations. We use `InkScape` software to edit __SVG__ files. __JUST REMEMBER TO ONLY CHANGE PATH:d ATTRIBUTES, AND DO NOT CHANGE OTHER THINGS OF SVG FILE__

- ### oc-gen & oc-count20 tracing numbers:

    Number tracing files are named like `trace_[0..9].svg`. If you want to do modifications, you can use a copy of these files located in:

    ```
    docs-scripts/oc-numeracy-gen-tracingnumbers-vectors
    ```
    And then copy to these final destinations for test in APK:

    ```
    src/app/src/main/content/oc-gen/img/vector

    src/app/src/main/content/oc-count20/img/vector
    ```

- ### oc-numeracy-gen tracing numbers:
    This is complex! These vectors are scaled between 0 and 1 and are used in black board (OC_HW3) units.
    
    There are vector files named `[0..9].svg` in:
    ```
    docs-scripts/oc-numeracy-gen-tracingnumbers-vectors
    ```

    1- Edit these files with `Inkscape` or any software (__JUST REMEMBER TO ONLY CHANGE PATH:d ATTRIBUTES, AND DO NOT CHANGE OTHER THINGS OF SVG FILE__)

    2- After editing, open the following file in your browser:
    
    ```
    docs-scripts/path-d-transformer.html
    ```

    This file scales path:d values between 0 and 1. Do not change Width and Height fields. Copy the content your edited file from step 1 into the top text area field. Press _Convert_ button.

    3- There's a file in this path:
    ```
    src/app/src/main/content/oc-numeracy-gen/config/tracing_numbers.xml
    ```
    When you open this file, you notice that each number's `path` is in an `event` tag. Some numbers like __9__ have two paths. Find the path of your number.

    4- Put number's `path:d` from second text area in step 2 above, into the associated event's path:d you found in step 3.

    5- You can use __push-tracing-number-svgs.sh__ file to push all these SVG files to assets folder on tablet (For Dev).

## Play Zone Videos

Play zone videos are located in `oc-video/img/movies`.

![oc-video/img/movies](pics/oc-video_img_movies.png?raw=true "oc-video/img/movies")

The list of videos is in `oc-video/config/playlist_fa.xml` file. In this xml, the name of video, its thumbnail and subtitle files are specified using attribtues.

![playlist_fa.xml](pics/playlist_fa.png?raw=true "playlist_fa.xml")

Each video file has two associated files, one is the __thumbnail__ for that video, another is a __subtitle__ file.

In order to create thumbnails, you can copy __create-video-thumb-all&#46;sh__ from `docs-scripts` folder to `oc-video/img/movies` and then run it


```
    # create thumbnail of third second of video
    $ ./create-video-thumb-all.sh 3
```

It will __recreate__ all thumbnails inside `oc-video/img/shared_3`.

Or use __create-video-thumb&#46;sh__ for create thumbnail just for one specific video.

```
    # create thumbnail of third second of video
    $ ./create-video-thumb.sh 3 video_name_without_extension
```

In order to create subtitle file, create a file with `{video filename}.srt`. Each subtitle has 3 lines:
- subtitle index 
- time period 
- text

__For Persian subtitles, each subtitle's text needs to be prefixed and suffixed with at least one English letter__.

![subtitle](pics/subtitle.png?raw=true "subtitle")

## Asset Management

In `utils/ObUtils.java` there are two methods to retrieve assets:

- __getInputStreamForPath__: This is used for all files except audio/video files.
- __getAssetFileDescriptorForPath__: This is used for audio/video files.

In original source code, above methods check file path in this order:

1- Look into bundled assets.

2- Look in external assets `/data/onebillion/assets` or `/sdcard/onebillion/assets`.

3- Look in device file system.

When user installs an app's apk which there aren't _assets_ in it and it's not dev variant, all _assets_ will download the first time he/she opens the app.

The _assets_ which app will download is a bunch of `.zip` files that have all required _assets_ in them.

These `.zip` files seperated in two different categories:

- main
- patch

main: They are large files contaning main _assets_ which doesn't change too much during time.

patch: In every update we put app's asset's changes in a file called patch so user will able to only download changes and not forced to download whole _assets_ again. Ofcourse if user doesn't have _main assets_, he/she has to download it.

And __note__ that every main or patch file belongs to one `version code`.

So basically when user installs an app's version and doesn't have any _main_ file, he/she has to download latest main file plus all _patch_ files from __that__ _main_ file's version to __current app's__ version.

And when user actually has a _main_ file (although it could be not the latest one) and updates the app, app only downloads _patch_ files from the _main_ file's version to __current app's__ version. 

Here is a table that explains this mechanism with an example:

VersionCode1: main1 <br>
VersionCode2: main2 __or__ main1+patch2 <br>
VersionCode3: main2+patch3 __or__ main1+patch2+patch3

| Version Code | There isn't any file | There is at least one main file |
|--------------|----------------------|---------------------------------|
| 1            | main1                | \-\-\-\-\-\-\-\-\-\-\-\-\-\-\-  |
| 2            | main2                | main1\+patch2                   |
| 3            | main2\+patch3        | if main1: <br>main1\+patch2\+patch3 <br> if main2: <br> main2\+patch3  



## Units

In `content/masterlists` there are 3 folders each with a `units.xml` file:

- __library_fa/units.xml__: This file has books for playzone library. There has to be 3 `level` tags each for a row in UI.
- __playzone_fa/units.xml__: This has games for each week. Each `level` represents a week.
- __community_fa/units.xml__: This has units of applications. each `level` represents a week.

These three files have a `token` attribute in their root tag. If you change this `token` to a value different from the previous version of application, all progress will be reset.

Keep this token associated with the `versionCode` of app for better understanding of what its value reflect.

## Literacy Units
About making persian "letter"s with `inkspace` and `Gimp`,
[lettertrace-hw-letter-svg-file.mkv](documents/lettertrace-hw-letter-svg-file.mkv)

### OC_Mgp

These units teach users a letter with the letter's sound and its writing. First The target letter come out from a box then its sound plays, then there is training in which user must choose the target letter from some random letters.

Here is how to translate this type of units to persian:

In _community_fa/units.xml_ __OC_Mgp__ units are like this:<br>

```
<unit id="21.OC_Mgp" target="OC_Mgp" config="oc-meetletter,oc-literacy-gen" params="mgp/targetletter=is_آ/phaseb=fc_sky,fc_sun,fc_flour,fc_water,fc_fire/phasec=is_ک,is_ب,is_د,is_س,is_گ,is_ر,is_پ,is_ف,is_ه,is_ظ,is_ی,is_و,is_چ,is_ت,is_ل" targetDuration="900" passThreshold="0.5" catAudio="" lang="fa" icon="icon_0021" ub_index="24" awardStar="-1"/>
```
The important attribute in this xml tag is params:

- targetletter <br>
Shows the target letter which must be a letter that already included in oc-literacy-gen/wordcomponents.xml and oc-literacy-gen/letters.xml and its sound must be in oc-literacy-gen directory.
- phaseb <br>
These are words that starts with the target letter and app plays their sounds as examples. Their sound files are in oc-literacy-gen as well.
- phasec <br>
These are some random letters for training part of the unit. Also these letters must be in oc-literacy-gen/wordcomponents.xml and oc-literacy-gen/letters.xml but their sounds are not needed for this type of units.

There is also a config attribute which shows directories that have this unit's asset files. _oc-meetletter_ contains instruction audios which teach users how to use this unit.

### OC_Lg1

These unit are _listening training_ units, in which users must choose the correct letter (or word) for what he/she heared.

In _community_fa/units.xml_ __OC_Lg1__ units are like this:<br>

```
<unit id="99.OC_Lg1" target="OC_Lg1" config="oc-listeninggame,oc-literacy-gen" params="lg/type=small/presenter=false/mode1a=is_p,l;is_i,l/mode1b=is_a,l;is_s,l;is_t,l/size=3/trials=20/distractors=is_h,l;is_f,l;is_c,l;is_v,l;is_u,l;is_q,l;is_o,l;is_k,l" targetDuration="900" passThreshold="0.5" catAudio="" lang="en_GB" icon="icon_0099" ub_index="108" awardStar="-1"/>
```
The important attribute in this xml tag is params:

- mode1a <br>
These are letters (or words) which will appear in first few `trials`.
- mode1b <br>
These are letters (or words) which will appear in remaining `trials`.
- size <br>
This is the maximum _options_ that appear in one `trial`.
- trials <br>
This is number of letters (or words) that will ask from users.
- distractors <br>
These are some random letters (or words) which randomly appears in every `trial` as wrong answers.

### OC_Puzzle

There are four types of puzzles in english `units.xml` which are specified with ids, 24, 3, 7 and 18.

Differences between these units are their format (how many pieces the puzzle should has), if there should be tutorial or not and in 24 unit the first letter of the word (with its sound) shows to user.

In params attribute there is `words` section which as the name suggests is where we put words we want to make a puzzle from. Each word __MUST__ has picture in `on-literacy-gen`.

There is a problem in 24 puzzles with persian words. Persian words which starts with vowels (اَ اِ اُ) because they start with two letters, we must create an additional word tag in `wordcomponents.xml` and add `phonemes` attribute to it like below:

```
<word id="fc_puz_اَسب" phonemes="is_اَ/is_س/is_ب">اَسب</word>
```

Notice how we make a copy of the word and change its id to something that shows this word tag belongs to puzzle units. Also all `fc_let`, `fc_` and image files must duplicated.

The `phonemes` attribute only shows how the word written (اُ اِ اَ خوا او ای each are one letter not two or three letters) not how the word pronounced. For pronunciation app still use `fc_let` file (if there is one).

### OC_WordAudioRec

Reading units. Some words(or letters) show to childern then they must read those words loudly.
Meanwhile app records child voice. The correct pronunciation of word will play after playing recorded child voice finished and word image will appear on the screen.

#### Files

Sara's instructions are in `content/oc-audiorec` directory.

Words are in `content/oc-literacy-gen` directory. __Both image and sound files of words are needed__.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 5 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-audiorec` directory. It shows which files will use in this unit.
- _Section 2_: `mode` can either be letter or word.
- _Section 3_: `presenter` true/false value, indicates if Sara should appear at beginning of the unit or not.
- _Section 4_: `example` true/false value, indicates if there will be an example word(or letter) at beginning of the unit or not.
- _Section 5_: words used in this unit.

### OC_WordVideoRec

Reading units. Some words show to childern then they must read those words loudly.
Meanwhile app records child voice and capture video from camera. The correct pronunciation of word will play after playing recorded child voice finished.

#### Files

Sara's instructions are in `content/oc-videorec` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 5 sections.

- _Section 1_: __unknown__
- _Section 2_: `demo` true/false value, indicates if there will be an example word at beginning of the unit or not.
- _Section 3_: `presenter` true/false value, indicates if Sara should appear at beginning of the unit or not.
- _Section 4_: `example` true/false value, indicates if there will be an example word(or letter) at beginning of the unit or not.
- _Section 5_: words used in this unit.

### OC_Th2

Listening units. There are two type of th2 units. One with text and one without text.
In _text_ type there are 3 faces telling one word each. Then children should choose which face tell the word written bellow the faces. In _without text_ type two of the faces tell same word and children should find the face which tells different word. 

#### Files

Sara's instructions are in `content/oc-lettersandsounds` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 6 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-lettersandsounds` directory. It shows which files will use in this unit.
- _Section 2_: `presenter` true/false value, indicates if Sara should appear at beginning of the unit or not.
- _Section 3_: `mode` can either be phoneme or word.
- _Section 4_: `showText` switch between _text_ type and _without text_ type.
- _Section 5_: `demo` true/false value, indicates if there will be an example word at beginning of the unit or not.
- _Section 6_: words used in this unit, seperated every 3 words with ';'.

### OC_Crdw

Children should match same cards.

#### Files

Sara's instructions are in `content/oc-lettersandsounds` directory.

Words are in `content/oc-literacy-gen` directory. __Both image and sound files of words are needed__.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 3 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-lettersandsounds` directory. It shows which files will use in this unit.
- _Section 2_: `demo` true/false value, indicates if Sara will match two cards as an example at beginning of the unit or not.
- _Section 3_: words used in this unit.

### OC_Crdp

Children should match same cards.

#### Files

Sara's instructions are in `content/oc-lettersandsounds` directory.

Words are in `content/oc-literacy-gen` directory. __Both image and sound files of words are needed__.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 3 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-lettersandsounds` directory. It shows which files will use in this unit.
- _Section 2_: `demo` true/false value, indicates if Sara will match two cards as an example at beginning of the unit or not.
- _Section 3_: words used in this unit.

### OC_TalkingHead

Three words and one button are displayed for children. Then the children have to press the button to play the sound of one of the words. Now the children have to find the word that is read, from the three letters written.

#### Files

Sara's instructions are in `content/oc-lettersandsounds` directory.

Words and phonemes are in `content/oc-literacy-gen` directory.

`fc_let_something` files is needed in this unit when unit works with words.

_Note_ that `<word>` tags in `wordcomponents.xml` needs `phoneme` attribute. So we can control how every phoneme sepereated in the word. This only effect how words and their phonemes shown in the unit, the `fc_let_` files will use for sounds. For these changes be specific for TalkingHead units and not effect other units we make a copy of the word and change its id to something that shows this word tag belongs to talkinghead units. Also all `fc_let` and `fc_` files must duplicated.

As said before the `phonemes` attribute only shows how the word written (اُ اِ اَ خوا او ای each are one letter not two or three letters) not how the word pronounced. For pronunciation app still use `fc_let` file (if there is one). 

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 4 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-lettersandsounds` directory. It shows which files will use in this unit.
- _Section 2_: `breakdown=phoneme` app will read word phoneme by phoneme.
- _Section 3_: `demo` true/false value, indicates if Sara will match words as an example at beginning of the unit or not.
- _Section 4_: words used in this unit.

### OC_Wm1

Three words and one image shows to children. They must match the image with correct word.

#### Files

Sara's instructions are in `content/oc-lettersandsounds` directory.

Words are in `content/oc-literacy-gen` directory. __Both image and sound files of words are needed__.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 3 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-lettersandsounds` directory. It shows which files will use in this unit.
- _Section 2_: `demo` true/false value, indicates if Sara will match a word with a picture as an example at beginning of the unit or not.
- _Section 3_: words used in this unit.

### OC_LetterTrace

Children will learn how to write a letter.

#### Files

Sara's instructions are in `content/oc-lettersandsounds` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 4 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-lettersandsounds` directory. It shows which files will use in this unit.
- _Section 2_: `letter` letter to be teached in this unit
- _Section 3_: `notraces` __unknown__
- _Section 4_: `intro` true/false value, indicates if there should be an introduction at beginning of the unit or not.

### OC_Sm3a, OC_Sm3b, OC_Sm3c and OC_Sm2

Three pictures are shown to the children with their voices. Then they have to choose the right picture.

#### Files

Sara's instructions are in `content/oc-lettersandsounds` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 4 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-lettersandsounds` directory. It shows which files will use in this unit.
- _Section 2_: `demo` true/false value, indicates if Sara will match a word with a picture as an example at beginning of the unit or not.
- _Section 3_: `noscenes` __only in sm2__ number of scene in this unit.
- _Section 4_: words used in this unit.

### OC_Hw1

Children will try to write letters on a blackboard.

#### Files

Sara's instructions are in `content/oc-handwriting` directory.

Letters are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 4 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-handwriting` directory. It shows which files will use in this unit.
- _Section 2_: `demo` true/false value, indicates if Sara will write a letter as an example at beginning of the unit or not.
- _Section 3_: `presenter` true/false value, indicates if Sara should appear at beginning of the unit or not.
- _Section 4_: letter used in this unit.

### OC_Segblend3

After touching a button, a word is displayed. Then the word is read phonemically.

#### Files

Sara's instructions are in `content/oc-segblend` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 4 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-segblend` directory. It shows which files will use in this unit.
- _Section 2_: `mode` either phoneme or syllable
- _Section 3_: `showpic` true/false value, indicates if words' picture should appear or not..
- _Section 4_: words used in this unit. _Note_ that words in this unit need vowels (اَ اِ اُ).

### OC_MakeSylWord

Words' letters come out of letter box. The app reads words letter by letter.

#### Files

Sara's instructions are in `content/oc-makewordsyl` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 5 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-makewordsyl` directory. It shows which files will use in this unit.
- _Section 2_: `demo` true/false value, indicates if Sara will make a word as an example at beginning of the unit or not.
- _Section 3_: `picture` true/false value, indicates if words' picture should appear or not.
- _Section 4_: `repeats` indicates how many time a word should repeat.
- _Section 5_: words used in this unit. _Note_ that words in this unit need vowels (اَ اِ اُ).

### OC_Mwyh1

Children have to put letters together to make words.

#### Files

Sara's instructions are in `content/oc-lettersandsounds` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 5 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-lettersandsounds` directory. It shows which files will use in this unit.
- _Section 2_: `mode` if equals 1, units uses `is_` files for phonemes. If equals 2, word syllables will play instead of phonemes (`fc_syl` files). If equals 3 app uses words (`fc_` files) and `fc_let_` files for phonemes.
- _Section 3_: `demo` true/false value, indicates if Sara will make a word as an example at beginning of the unit or not.
- _Section 4_: `picture` true/false value, indicates if words' picture should appear or not.
- _Section 5_: words used in this unit. _Note_ that words in this unit need vowels (اَ اِ اُ).

### OC_Spell1, OC_Spell2 and OC_Spell3

Children make words by putting letters together.

#### Files

Sara's instructions are in `content/oc-spelling` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 5 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-spelling` directory. It shows which files will use in this unit.
- _Section 2_: `letteraudio` if equals to _lettersound_, sound of letters will play after children put them in their correct place. Other option is _none_. 
- _Section 3_: `demo` true/false value, indicates if Sara will make a word as an example at beginning of the unit or not.
- _Section 4_: `showpic` true/false value, indicates if words' picture should appear or not.
- _Section 5_: words used in this unit.

### OC_OnsetAndRime

Children practice words with the same ending.

#### Files

Sara's instructions are in `content/oc-onsetandrime` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 5 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-onsetandrime` directory. It shows which files will use in this unit.
- _Section 2_: `demo` true/false value, indicates if Sara will make a word as an example at beginning of the unit or not.
- _Section 3_: `showpic` true/false value, indicates if words' picture should appear or not.
- _Section 4_: `rime` is the ending that is the same in all words.
- _Section 5_: words used in this unit.

### OC_ClozePhrase

Children will fill in the blanks.

#### Files

Sara's instructions are in `content/oc-phrases` directory.

Words are in `content/oc-literacy-gen` directory.

Sentences are in `content/oc-phrases/local/fa`. They start with __se__. There is an `xml` file named `sentences.xml`. It has sentences' text, id (which will used in units.xml and audio files) and image name. Sentences also have image which are in `content/oc-phrases/img/shared_3`. 

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 5 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-phrases` directory. It shows which files will use in this unit.
- _Section 2_: `demo` true/false value, indicates if Sara will make a word as an example at beginning of the unit or not.
- _Section 3_: `showpic` true/false value, indicates if sentences' picture should appear or not.
- _Section 4_: `sentences` this section itself seperated in multiple sections using `;`. Each of these sections indicates one sentence. Again this section itself seperated in multiple sections using `,`. First section of these is a sentence id. Others are missing words (which showed with indices of sentence words starting from zero) and distractors. Here is an example:

![OC_ClozePhrase-example](pics/OC_ClozePhrase-example.png?raw=true "OC_ClozePhrase-example")

### OC_Pws1

Several words are taken out of the word bag one by one. Children should place the word on the corresponding pale word.

#### Files

Sara's instructions are in `content/oc-patternwordsyl` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 5 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-patternwordsyl` directory. It shows which files will use in this unit.
- _Section 2_: `images` true/false value, indicates if words' picture should appear or not.
- _Section 3_: `demo` true/false value, indicates if Sara will match a word as an example at beginning of the unit or not.
- _Section 4_: words used in this unit.
- _Section 5_: `pattern` if true words must have a letter in common. Children will practice this pattern.

### OC_Pws3

Children practice words with the same ending. They will put words in a table in correct column.

#### Files

Sara's instructions are in `content/oc-patternwordsyl` directory.

Words are in `content/oc-literacy-gen` directory.

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 5 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-patternwordsyl` directory. It shows which files will use in this unit.
- _Section 2_: `location` shows where is the pattern in words. It can be `end` or `start`.
- _Section 3_: `pattern` true/false value, indicates if words has pattern or not.
- _Section 4_: `demo` true/false value, indicates if Sara will match a word as an example at beginning of the unit or not.
- _Section 5_: words used in this unit.

### OC_SentenceRead

Children practice sentence reading. App also reads sentences for them word by word.

#### Files

Sara's instructions are in `content/oc-phrases` directory.

Words are in `content/oc-literacy-gen` directory.

Sentences are in `content/oc-phrases/local/fa`. They start with __se__. There is an `xml` file named `sentences.xml`. It has sentences' text, id (which will used in units.xml and audio files) and image name. Sentences also have image which are in `content/oc-phrases/img/shared_3`. 

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 2 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-phrases` directory. It shows which files will use in this unit.
- _Section 2_: `sentences` sentences used in this unit.

### OC_PhraseMake

Children make up the phrases they hear

#### Files

Sara's instructions are in `content/oc-phrases` directory.

Words are in `content/oc-literacy-gen` directory.

Phrases are in `content/oc-phrases/local/fa`. They start with __ph__. There is an `xml` file named `phrases.xml`. It has phrases' text, id (which will used in units.xml and audio files) and image name. Phrases also have image which are in `content/oc-phrases/img/shared_3`. 

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 2 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-phrases` directory. It shows which files will use in this unit.
- _Section 2_: `demo` true/false value, indicates if Sara will make a phrase as an example at beginning of the unit or not.
- _Section 3_: `phrases` phrases used in this unit.

### OC_SentenceMake

Children make up the sentences they hear.

#### Files

Sara's instructions are in `content/oc-phrases` directory.

Words are in `content/oc-literacy-gen` directory.

Sentences are in `content/oc-phrases/local/fa`. They start with __se__. There is an `xml` file named `sentences.xml`. It has sentences' text, id (which will used in units.xml and audio files) and image name. Sentences also have image which are in `content/oc-phrases/img/shared_3`. 

#### Attributes

_config_: shows where required files for this unit are stored.

_params_: this attribute seperated into 2 sections.

- _Section 1_: Prefix of audio files which are in `content/oc-phrases` directory. It shows which files will use in this unit.
- _Section 2_: `demo` true/false value, indicates if Sara will make a sentences as an example at beginning of the unit or not.
- _Section 3_: `sentences` sentences used in this unit.

## Sign

Use `savadd.jks` with `920904645` as password, `savadd` as alias and again `920904645` as password.

## Hash Main and Patch files

In order to hash `patch` and `main` files, application uses SHA-256 algorithm. You can run 
```
java -jar cks.jar <file_path>
```
to generate the hash. Then place this hash in `AssetPlan.java` file.

## Persian letter handler
This part of documentation is related to the files under the directory `savadd/persian_letter_handler`:

Library is created to get the persian letter exactly in the form(initial/isolated/final/medial) that is existed in word:
The idea of this library is from this [SO link](https://stackoverflow.com/questions/62850987/display-arabic-persian-letter-character-separately-in-java).
You can find all persian letters in all forms from [this wikipedia link](https://en.wikipedia.org/wiki/Persian_alphabet).

#### Letters that is not tested in the library yet 
------
All letters in wikipedia link are tested except:

- س
- ـطـ
- ظ
- ـظ
- ض
- ـق

---

## OCM_FatController

Fat Controller is the main source of logic of the software. It contains current user, session,
setups up units, menus etc. It's a single point decision that tells system what screen to display.

### Controlling Units

We have three kinds of units:
- `Study` units: which display in main screen
- `Playzone` units: which display in playzone screen (playzone box)
- `Library` units: stories in the library (which itself is in playzone screen)

Main screen has two modes. This means that `Study` units are displayed in two forms, `Community` mode or `Study` mode.

In `Study` mode `Study` units show up after each other until all `Study` units completed, then app jumps to `Community` mode. 

`Community` mode is that grid menu which we see it after all `Study` units for day are completed, also we see that when we use _remus_ password. Codes for handling password are in `OCM_ChildMenu` class ( checkPasswordAndProceed(String pass, EditText alertPopup) ).

#### Important methods for controlling units

- public void jumpToCommunity(): </br>
invoke from _OCM_ChildMenu_, gets a Map object from _OCM_FatController.getNextUnitData()_. It has a while loop that skip next unit from _OCM_FatController.getNextUnitData()_ until all unit passes then app jumps to `Community` mode.

- public Map<String,Object> getNextUnitData(): </br>
Information provided to the child menu to generate the current screen. It returns a map containing information about next unit and community mode state.

- public List<OCM_MlUnit> getUnitsForGrid(): </br>
It returns a list of units for `Community` mode.

- public void startPlayZone(final boolean transfer,final boolean first): </br>
Open Play Zone screen
@param `transfer` true if Play Zone will start with transfer animation (box opening)
@param `first` true if first time entering Play Zone during current session

- public List<OCM_MlUnit> getUnitsForPlayzone(): </br>
Returns list of units for current day of the week for playzone.

- public Map<Integer,List<OCM_MlUnit>> getUnitsForLibrary(): </br>
Get list of units for library
Returns list of levels and units for that level, there are 3 levels

- public List<OC_PlayZoneAsset> getPlayZoneAssetForCurrentUser(): </br>
Lists of various creations of the child that display at the bottom of playzone menu.
Returns List of assets

- public boolean savePlayZoneAssetForCurrentUserType(int type,String thumbnail,Map<String,String> params): </br>
save playzone assets in db

- public boolean savePlayZoneAssetForCurrentUserType(int type,String thumbnail,Map<String,String> params): </br>

- public List<OC_PlayZoneAsset> getPlayZoneAssetForCurrentUser()

- public void startUnit(final OCM_MlUnit unit, final int instanceType, final SectionOpeningCallback openingCallback): </br>
Setup and start unit for current user. Get called from `FatController`, `Library` and `PlayZone`.

- public void sectionStartedWithUnit(OCM_MlUnit unit,int type): </br>
Set current unit instance. This method used in _jumpToCommunity_ and _startUnit_.

- public void startSectionByUnit(final OCM_MlUnit unit, boolean studyMode, final SectionOpeningCallback openingCallback): </br>
Get called from `OC_ChildMenu`. It invokes _startUnit_ after decide unit's instance type.

- public boolean playZoneActive(): </br>
Returns _true_ if playbox should be enable.

- public int getMaxStudyWeek()

## OCM_ChildMenu

Show menus which `FatController` decided to show.

- public void receiveCommand(Map<String, Object> params): </br>
`ChildMenu` receives commands from `FatController` using this method. This way `FatController` decides what screen should show. `ChildMenu` stores the command in a field called `lastCommand`.

- public void initScreen(): </br>
This will show the correct screen according to `lastCommand` field.

- public void checkSmallButton(OBGroup button) throws Exception: </br>
Invokes when on small unit icons (community mode) clicked.

- public void checkBigButton() throws Exception: </br>
Invokes when on big unit icons (study mode) clicked.

- public void animateAwardStar(int starNum, int colourNum) throws Exception: </br>
Puts stars after unit completed in `Study` mode. _starNum_ is an important parameter. It's unit's `starOrder`.

- public void animateAwardStar2(OBGroup button, int colourNum) throws Exception: </br>
Puts stars after unit completed in `Community` mode.

- public void loadIconsGridForUnits(List<OCM_MlUnit> unitsList, boolean show): </br>
Puts units' icons together to make a grid of units for community mode. First parameter is usually return value of `OCM_FatController.getUnitsForGrid()`.

- public void setUpWeekBar(boolean show, boolean fill)

- public void loadWeekBar()

- public void enablePlayZoneBox()

- public boolean checkPlayZoneBoxStatus()

- public void loadPlayZoneBox(boolean show)

---

## Scripts

## app-assets&#46;ps1

This is used to manipulate assets on device. When developing the application, you'll use this script a lot!
This will let you to:

- `remove app database`
- `remove all assets`
- `push all assets`: which will remove all assets before pushing
- `push special kinds of assets combinations`: like updating _units_ or updating _anna's voice files_, ...
- `push custom folders`
     

## app-db&#46;ps1

Lets you `remove`, `upload` or `download` application database.

## app-video-thumbnails&#46;ps1

You can run this script to create thumbnails for videos inside 
`src/app/src/main/content/oc-video/img/movies`

## app-copy-word&#46;ps1

Creates a copy of a word inside oc-literacy-gen/local/fa/wordcomponents.xml for a specific unit:

e.g: 
- app-copy-word.ps1 -wordId fc_اِیوان -unit sm3a

Above example will create fc_sm3a_اِیوان.m4a, fc_let_sm3a_اِیوان.m4a and fc_let_sm3a_اِیوان.etpa files and also fc_sm3a_اِیوان.png in oc-literacy-gen/img/shared_3

## prefix-helper&#46;ps1

This will let you add or remove prefix to some files in a folder

## search-text-helper&#46;ps1

Lets you to search for a specific text inside files of a folder recursively

## video-thumbnail-helper&#46;ps1

This will create a thumbnail from a video using `ffmepg`

## to-m4a&#46;ps1

Converts audio files inside a folder to `m4a`

## to-mp3&#46;ps1

Converts audio files inside a folder to `mp3`

## wordcomponent_word_tag_maker&#46;py

This is a python script which creates _word_ tags needed in `wordcomponents.xml`. First we need to copy all the `fc_SOME_WORD.m4a` files into an empty folder. Then we run the script with following command:

```
$ python wordcomponent_word_tag_maker.py
```

After it prompt about audios directory, pass the folder path which you made in previous step.

The script will make a file named `word_tags.xml` containing all the words tags.

_Note 1:_ This script needs `icu` module so you should make sure it is installed on your system first. With following command:

```
$ pip install PyICU
```

_Note 2:_ Because this script uses file names to make xml tags, when a file name isn't the exact `word` we want to use as word tag value, script will make tag wrong. See below example:

We have `fc_تو_داخل.m4a` but our word is actually ‍‍‍‍`تو` not `تو داخل` so here we have to fix this problem manually.

## check-images-with-wordcomponents&#46;py

This script compare all images in `src/app/src/main/content/oc-literacy-gen/img/shared_3/` with `src/app/src/main/content/oc-literacy-gen/local/fa/wordcomponents.xml` file and output missing images and missing words in `missing-images.txt` and `missing-words.txt`. 

## check-units-words&#46;py

This script compare words used in units (which are in `masterlists/community_fa/units.xml`) with both images and word tags (which are in `oc-literacy-gen`). Then it will output missing words and images in two files next to script file (if there are any missing words or images).

After running this script it asks for a target. You should pass it value of the `target` attribute of `unit` tag.

For example for this unit:

```
<unit id="176.OC_Wm1" target="OC_Wm1" config="oc-lettersandsounds,oc-literacy-gen" params="wm1/demo=true/words=fc_گهواره,fc_گوش,fc_گراز;fc_گریان,fc_گوزن,fc_گروه" targetDuration="900" passThreshold="0.5" catAudio="" lang="fa" icon="icon_0176" ub_index="191" awardStar="-1"/>
```
we should pass `OC_Wm1` to script.


## check-puzzle-words&#46;py

This script compare words used in puzzle units (which are in `masterlists/community_fa/units.xml`) with both images and word tags (which are in `oc-literacy-gen`). Then it will output missing words and images in two files next to script file (if there are any missing words or images).

## check-sm3a-words&#46;py

This script compare words used in sm3a units (which are in `masterlists/community_fa/units.xml`) with both images and word tags (which are in `oc-literacy-gen`). Then it will output missing words and images in two files next to the script file (if there are any missing words or images).

## create-main-patch&#46;ps1

This script creates a main and patch for application version code, based on the previous main file.

## asset-server&#46;ps1

Copy this file to the folder of assets and call it.
It will run a http server on port 8000 to server assets

## kcis-fc-let-creator

Use this to create fc_let files from phonemes.

Usage:

```
$ python app.py --makewords # for make words.txt from wordcomponents.xml

$ python app.py # for make audio and etpa files 
```

after using `--makewords`, make sure all words in `words.txt` are correct. The correct pattern is (for word بام for example): fc_بام -  - 
now you must add two type of phonemes string in above pattern. the result for word بام is: fc_بام - b A m - ب آ م
The script makes audio and etpa files from the middle phonemes string. Each character of the middle phonemes string maps to an audio file in `phonemes` directory.
The persian phonemes string will used only in etpa files.

A -> آ.عا like آب.عابر

a -> اَ.عَ like اَسب.عَروسک

b -> ب like بام

C -> چ like چتر

d -> د like دام

e -> اِ.عِ like اِسم.عِید

f -> ف like فیل

G -> ق.غ like قارچ.غار

g -> گ like گربه

h -> ه.ح like حرف.هدیه

I -> ای.عی like عیسی.ایمیل

j -> ج like جوجه

K -> خ like خرید

k -> ک like کفش

L -> ل like لباس

m -> م like مادر

n -> ن like نان

o -> اُ.عُ like اُردک.عُصیان

p -> پ like پدر

r -> ر like راه

S -> ش like شیشه

s -> س.ص.ث like سبز.صبر.ثانیه

t -> ت.ط like توت.طاق

u -> او.عو.و like بازو.عود

v -> و like واحد

X -> خوا like خواهر

y -> ی like یاسوج

Z -> ژ like ژله

z -> ز.ظ.ض.ذ like زانو.ذلیل.ضبط.ظاهر
