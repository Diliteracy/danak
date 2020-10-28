from os import listdir, sep
from os.path import isfile, join, splitext
import xml.etree.ElementTree as ET
from pathlib import Path
import re


target = input("Enter target attribute value: ")
last_dir = str(Path(__file__).resolve().parents[1])

params = []
units_xml_path = "{1}{0}src{0}app{0}src{0}main{0}content{0}masterlists{0}community_fa{0}units.xml".format(sep, last_dir)
with open(units_xml_path, 'r') as f:
    parser = ET.XMLParser(encoding="utf-8")
    tree = ET.parse(f, parser=parser)
    root = tree.getroot()
    params = [unit.attrib['params'] for unit in root.findall(
        "level/unit") if unit.attrib['target'] == target]

words = []
for param in params:
    temp_word = param.split('/')[-1]
    temp_word = temp_word.replace("words=", "")
    temp_word = temp_word.replace("sets=", "")
    words.extend(re.split(';|,', temp_word))

images_path = "{1}{0}src{0}app{0}src{0}main{0}content{0}oc-literacy-gen{0}img{0}shared_3".format(sep, last_dir)
images = [splitext(f)[0] for f in listdir(images_path)
          if isfile(join(images_path, f)) and splitext(f)[1] == ".png"]

wordcomponent_path = "{1}{0}src{0}app{0}src{0}main{0}content{0}oc-literacy-gen{0}local{0}fa{0}wordcomponents.xml".format(sep, last_dir)
with open(wordcomponent_path, 'r') as f:
    parser = ET.XMLParser(encoding="utf-8")
    tree = ET.parse(f, parser=parser)
    root = tree.getroot()
    w_words = [word.attrib['id'] for word in root.findall("words/word")]

missing_images = []
missing_words = []

for word in list(set(words)):
    if not word in w_words:
        missing_words.append(word)

for word in list(set(words)):
    if not word in images:
        missing_images.append(word)

if not missing_words:
    print("0 missing words!")
else:
    print("{} missing words :(( Check missing-{}-words.txt".format(
        len(missing_words), target)
    )
    with Path(__file__).parent.joinpath("missing-{}-words.txt".format(target)).open('w') as f:
        for m in missing_words:
            f.write(m+'\n')

if not missing_images:
    print("0 missing images!")
else:
    print("{} missing images :(( Check missing-{}-images.txt".format(
        len(missing_images), target)
    )
    with Path(__file__).parent.joinpath("missing-{}-images.txt".format(target)).open('w') as f:
        for m in missing_images:
            f.write(m+'\n')
