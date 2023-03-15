import json, subprocess, re, hashlib, os, zipfile, yaml


PIPE = subprocess.PIPE
BUF_SIZE = 65536
MAX_BATCH_SIZE = 104857600

buildGradleFilePath = "src/app/build.gradle"
contentPath = "src/app/src/main/content/"
files_folder = "files_to_upload/"

config = yaml.safe_load(open("scripts/asset-management-v2/config.yml"))


def getTags():
    process = subprocess.Popen(['git', 'tag', '--sort=creatordate'], stdout=PIPE, stderr=PIPE, universal_newlines=True)
    stdoutput, stderroutput = process.communicate()
    print(stdoutput)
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


def getCorrectTagVersionCodePair(tags):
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

    result = {k:v for k, v in result.items() if "rc" not in k}

    result.update(necessary_rcs)

    return result


def getDiffs(latestVersionCode, tagVersionCodePair):
    result = {}
    latestTag = [k for k,v in tagVersionCodePair.items() if v == latestVersionCode][0]
    for tag, versionCode in tagVersionCodePair.items():
        if versionCode == latestVersionCode:
            continue

        added = []
        updated = []
        deleted = []
        others = []

        process = subprocess.Popen(['git', 'diff', tag, latestTag, '--name-status', '--no-renames', '--no-find-copies', '--', contentPath], stdout=PIPE, stderr=PIPE, universal_newlines=True)
        stdoutput, stderroutput = process.communicate()
        for change in stdoutput.splitlines():
            if change.startswith('A'):
                added.append(change.split("src/app/src/main/content/")[1])
            elif change.startswith('M'):
                updated.append(change.split("src/app/src/main/content/")[1])
            elif change.startswith('D'):
                deleted.append(change.split("src/app/src/main/content/")[1])
            else:
                others.append(change.split("src/app/src/main/content/")[1])

        if len(others) != 0:
            added.extend(others)

        result["diff-{}-{}".format(versionCode, latestVersionCode)] = {
            "added": added,
            "updated": updated,
            "deleted": deleted
        }

    return result



def createListFile(versionCode):
    process = subprocess.Popen(['find', contentPath, '-type', 'f'], stdout=PIPE, stderr=PIPE, universal_newlines=True)
    stdoutput, stderroutput = process.communicate()
    files = [f.split(contentPath)[1] for f in stdoutput.splitlines()]
    with open(files_folder + "list-{}.json".format(versionCode), "w") as f:
        json.dump({"files": sorted(files, key=lambda s: s.lower())}, f, ensure_ascii=False, indent=2)
        print("list-{}.json".format(versionCode))


def getHashOfFile(file):
    md5 = hashlib.md5()
    with open(file, 'rb') as f:
        while True:
            data = f.read(BUF_SIZE)
            if not data:
                break
            md5.update(data)
    return md5.hexdigest()


def createHashFile(versionCode):
    process = subprocess.Popen(['find', contentPath, '-type', 'f'], stdout=PIPE, stderr=PIPE, universal_newlines=True)
    stdoutput, stderroutput = process.communicate()
    files = stdoutput.splitlines()
    hashFiles = {}
    for file in files:
        hashFiles[file.split(contentPath)[1]] = getHashOfFile(file)
    with open(files_folder + "hash-{}.json".format(versionCode), "w") as f:
        json.dump(hashFiles, f, ensure_ascii=False, indent=2)
        print("hash-{}.json".format(versionCode))


def createBatchFiles(versionCode):
    process = subprocess.Popen(['find', contentPath, '-type', 'f'], stdout=PIPE, stderr=PIPE, universal_newlines=True)
    stdoutput, stderroutput = process.communicate()
    files = sorted(stdoutput.splitlines(), key=lambda s: s.lower())

    batches = []
    i = 0
    while len(files) > 0:
        currentBatchSize = 0
        batch = []
        for file in files:
            fileSize = os.path.getsize(file)
            if fileSize + currentBatchSize <= MAX_BATCH_SIZE:
                batch.append(file)
                currentBatchSize += fileSize
            elif len(batch) == 0:
                batch.append(file)
                currentBatchSize += fileSize
                break
            else:
                break
        files = [f for f in files if f not in batch]

        jsonFileName = "batch-{}/{}.json".format(versionCode, i)
        zipFileName = "batch-{}/{}.zip".format(versionCode, i)
        batches.append({"json": jsonFileName, "zip": zipFileName})

        if not os.path.exists(files_folder + "batch-{}".format(versionCode)):
            os.mkdir(files_folder + "batch-{}".format(versionCode))
        
        with open(files_folder + jsonFileName, "w") as f:
            json.dump([b.split(contentPath)[1] for b in batch], f, ensure_ascii=False, indent=2)
            print(jsonFileName)

        with zipfile.ZipFile(files_folder + zipFileName, "w") as f:        
            for file in batch:
                f.write(file, arcname=file.split(contentPath)[1], compress_type=zipfile.ZIP_DEFLATED)
            print(zipFileName)

        i += 1

    with open(files_folder + "batch-{}/manifest.json".format(versionCode), "w") as f:
            json.dump({"version": versionCode, "batches": batches}, f, ensure_ascii=False, indent=2)
            print("batch-{}/manifest.json".format(versionCode))



def createDiffFile(firstVersionCode, secondVersionCode, diff):
    fileName = "diff-{}-{}".format(firstVersionCode, secondVersionCode)
    with open(files_folder + "{}.json".format(fileName), "w") as f:
        json.dump({
            "from": firstVersionCode,
            "to": secondVersionCode,
            "deleted": diff["deleted"],
            "added": diff["added"],
            "updated": diff["updated"]
        }, f, ensure_ascii=False, indent=2)
        print("{}.json".format(fileName))


def createDiffBatchFiles(firstVersionCode, secondVersionCode, diff):
    files = diff["added"]
    files.extend(diff["updated"])

    if not os.path.exists(files_folder + "batch-{}-{}".format(firstVersionCode, secondVersionCode)):
        os.mkdir(files_folder + "batch-{}-{}".format(firstVersionCode, secondVersionCode))

    batches = []
    i = 0
    while len(files) > 0:
        currentBatchSize = 0
        batch = []
        for file in files:
            fileSize = os.path.getsize(os.path.join(contentPath, file))
            if fileSize + currentBatchSize <= MAX_BATCH_SIZE:
                batch.append(file)
                currentBatchSize += fileSize
            elif len(batch) == 0:
                batch.append(file)
                currentBatchSize += fileSize
                break
            else:
                break
        files = [f for f in files if f not in batch]

        jsonFileName = "batch-{}-{}/{}.json".format(firstVersionCode, secondVersionCode, i)
        zipFileName = "batch-{}-{}/{}.zip".format(firstVersionCode, secondVersionCode, i)
        batches.append({"json": jsonFileName, "zip": zipFileName})
        
        with open(files_folder + jsonFileName, "w") as f:
            json.dump(batch, f, ensure_ascii=False, indent=2)
            print(jsonFileName)

        with zipfile.ZipFile(files_folder + zipFileName, "w") as f:        
            for file in batch:
                f.write(os.path.join(contentPath, file), arcname=file, compress_type=zipfile.ZIP_DEFLATED)
            print(zipFileName)

        i += 1

    with open(files_folder + "batch-{}-{}/manifest.json".format(firstVersionCode, secondVersionCode), "w") as f:
            json.dump({
                "from": firstVersionCode,
                "to": secondVersionCode,
                "removedFiles": diff["deleted"],
                "batches": batches
            }, f, ensure_ascii=False, indent=2)
            print("batch-{}-{}/manifest.json".format(firstVersionCode, secondVersionCode))


def main():
    if not os.path.exists(files_folder):
        os.mkdir(files_folder)

    tags = getTags()
    latestVersionCode = getVersionCode(tags[-1])
    tagVersionCodePair = getCorrectTagVersionCodePair(tags)
    diffs = getDiffs(latestVersionCode, tagVersionCodePair)

    createListFile(latestVersionCode)
    createHashFile(latestVersionCode)
    createBatchFiles(latestVersionCode)

    for key, diff in diffs.items():
        versionCode = int(re.search(r'diff-(\d+)-', key).group(1))
        if versionCode != latestVersionCode:
            createDiffFile(versionCode, latestVersionCode, diff)
            createDiffBatchFiles(versionCode, latestVersionCode, diff)
            

if __name__=="__main__":
    main()