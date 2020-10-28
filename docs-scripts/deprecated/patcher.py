# Saeid Farahi
import filecmp
import os
import shutil
import argparse
from pathlib import Path


def ensure_dir(dir):
    Path(dir).mkdir(parents=True, exist_ok=True)


def copy_file(new_dir, patch_dir, item):
    new_path = os.path.join(new_dir, item)
    ensure_dir(patch_dir)
    patch_path = os.path.join(patch_dir, item)
    print('copy_file|', patch_path)
    shutil.copy2(new_path, patch_path)


def patch_file(new_dir, old_dir, patch_dir, item):
    if not os.path.exists(os.path.join(old_dir, item)):
        copy_file(new_dir, patch_dir, item)
    elif not filecmp.cmp(os.path.join(new_dir, item), os.path.join(old_dir, item)):
        copy_file(new_dir, patch_dir, item)


def copy_dir(new_dir, patch_dir, item):
    new_path = os.path.join(new_dir, item)
    ensure_dir(patch_dir)
    patch_path = os.path.join(patch_dir, item)
    if os.path.exists(patch_path):
        shutil.rmtree(patch_path)
    print('copy_dir|', patch_path)
    shutil.copytree(new_path, patch_path)


# new_dir: base directory of new folder
# old_dir: base directory of old folder
# patch_dir: relative path of patch directory
def patch(new_dir, old_dir, patch_dir):
    # show directories
    print(new_dir)
    #
    for item in os.listdir(new_dir):
        # check if item is a file
        if os.path.isfile(os.path.join(new_dir, item)):
            patch_file(new_dir, old_dir, patch_dir, item)
        # item is a directory
        else:
            if os.path.exists(os.path.join(old_dir, item)):
                patch(os.path.join(new_dir, item), os.path.join(old_dir, item), os.path.join(patch_dir, item))
            else:
                copy_dir(new_dir, patch_dir, item)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description='Creates a patch from old_folder to new_folder.')
    parser.add_argument('--new_folder', help='new folder\'s absolute path')
    parser.add_argument('--old_folder', help='old folder\'s absolute path')
    parser.add_argument('--patch_folder', help='patch folder\'s absolute path')
    args = parser.parse_args()
    patch(args.new_folder, args.old_folder, args.patch_folder)
