from os import listdir
from os.path import isfile, join, splitext
import xml.etree.ElementTree as ET


puzzles_params = []
units_xml_path = "../src/app/src/main/content/masterlists/community_fa/units.xml"
with open(units_xml_path, 'r') as f:
    parser = ET.XMLParser(encoding="utf-8")
    tree = ET.parse(f, parser=parser)
    root = tree.getroot()
    puzzles_params = [unit.attrib['params'] for unit in root.findall(
        "level/unit") if unit.attrib['target'] == "OC_Puzzle"]

puzzle_words = []
for param in puzzles_params:
    temp_word = param.split('/')[-1]
    temp_word = temp_word.replace("words=", "")
    puzzle_words.extend(temp_word.split(','))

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

for p_word in list(set(puzzle_words)):
    if not p_word in words:
        missing_words.append(p_word)

for p_word in list(set(puzzle_words)):
    if not p_word in images:
        missing_images.append(p_word)

if not missing_words:
    print("0 missing words!")
else:
    print("{} missing words :(( Check missing-puzzle-words.txt".format(
        len(missing_words))
    )
    with open("./missing-puzzle-words.txt", 'w') as f:
        for m in missing_words:
            f.write(m+'\n')

if not missing_images:
    print("0 missing images!")
else:
    print("{} missing images :(( Check missing-puzzle-images.txt".format(
        len(missing_images))
    )
    with open("./missing-puzzle-images.txt", 'a') as f:
        for m in missing_images:
            f.write(m+'\n')
