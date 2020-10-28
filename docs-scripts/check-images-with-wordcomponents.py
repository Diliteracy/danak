from os import listdir
from os.path import isfile, join, splitext
import xml.etree.ElementTree as ET


images_path = "../src/app/src/main/content/oc-literacy-gen/img/shared_3"
images = [splitext(f)[0] for f in listdir(images_path)
          if isfile(join(images_path, f)) and splitext(f)[1] == ".png"]

wordcomponent_path = "../src/app/src/main/content/oc-literacy-gen/local/fa/wordcomponents.xml"
with open(wordcomponent_path, 'r') as f:
    parser = ET.XMLParser(encoding="utf-8")
    tree = ET.parse(f, parser=parser)
    root = tree.getroot()
    words = [word.attrib['id'] for word in root.findall("words/word")]

missing_images = []
missing_words = []

for image in images:
    if not image in words:
        missing_words.append(image)

for word in words:
    if not word in images:
        missing_images.append(word)

if not missing_words:
    print("0 missing words!")
else:
    print("{} missing words :(( Check missing-words.txt".format(
        len(missing_words))
    )
    with open("./missing-words.txt", 'w') as f:
        for m in missing_words:
            f.write(m+'\n')

if not missing_images:
    print("0 missing images!")
else:
    print("{} missing images :(( Check missing-images.txt".format(
        len(missing_images))
    )
    with open("./missing-images.txt", 'w') as f:
        for m in missing_images:
            f.write(m+'\n')
