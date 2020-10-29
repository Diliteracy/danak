## How to use
There are 4 zip files which are used in TestAssetPlan.java to test update process.
Push these files to `/sdcard/`.

## How to Create Zip and CheckSum
Run these commands `inside` a folder.
```
$ zip -0 -r <zip file name>.zip *
$ shasum -a 256 <zip file name>.zip
$ diff -qr main-2 main-3 # for diff two folders
```