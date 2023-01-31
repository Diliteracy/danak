import dropbox
import os
import glob
import sys
import json, subprocess, re, yaml


PIPE = subprocess.PIPE
access_token = sys.argv[1]
dbx = dropbox.Dropbox(access_token, timeout=900)

buildGradleFilePath = "src/app/build.gradle"
config = yaml.safe_load(open("scripts/asset-management-v2/config.yml"))


def getTags():
    process = subprocess.Popen(['git', 'tag'], stdout=PIPE, stderr=PIPE, universal_newlines=True)
    stdoutput, stderroutput = process.communicate()
    tags = stdoutput.splitlines()
    return tags


def getVersionCode(tag):
    result = -1
    try:
        process = subprocess.Popen(['git', 'show', '{}:{}'.format(tag, buildGradleFilePath)], stdout=PIPE, stderr=PIPE, universal_newlines=True)
        stdoutput, stderroutput = process.communicate()
        result = int(re.search(r'versionCode (\d+)', stdoutput).group(1))
    except:
        result = config["tagVersionCodePairFallback"][tag]
    return result


def getRemovableTagVersionCodePair(tags):
    result = {}
    for tag in tags:
        versionCode = getVersionCode(tag)
        if versionCode not in result.values():
            result[tag] = versionCode

    necessary_rcs = {}
    if "rc" in tags[-2]:
        necessary_rcs[tags[-2]] = result[tags[-2]]
    if "rc" in tags[-1]:
        necessary_rcs[tags[-1]] = result[tags[-1]]

    result = {k:v for k, v in result.items() if "rc" in k and k not in necessary_rcs.keys()}

    return result


def getRemovableFiles(versionCodes):
    all_files = dbx.files_list_folder("")
    files_to_remove = []
    
    for file in all_files.entries:
        for versionCode in versionCodes:
            if str(versionCode) in file.path_display: 
                files_to_remove.append(file.path_display)

    return files_to_remove


def removeFilesFromDropbox(path):
    response = dbx.files_delete_v2(path)
    print(response)


def main():
    for file_path in getRemovableFiles(getRemovableTagVersionCodePair(getTags()).values()):
        removeFilesFromDropbox(file_path)


if __name__=="__main__":
    main()