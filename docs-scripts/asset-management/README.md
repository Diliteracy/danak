# How to

Run this to see all options. __DON't forget__ to put `--` _after npm start_ to be able to pass arguments

```bash
$ npm start -- --help
```

Options:
  - -r, --root-path <rootPath>   [Required] Root directory path containing content folders.
  -  -ho, --hash-overwrite        [Optional] Overwrite hash files.
  - -do, --diff-overwrite        [Optional] Overwrite diff files.
  - -d, --diff <version>        [Optional] Create diff files. Does NOT overwrite already made diffs. all or a version number
  - -h, --help                  display help for command