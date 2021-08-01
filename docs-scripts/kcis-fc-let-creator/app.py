from os import listdir, sep
from os.path import isfile, join, splitext
from pydub import AudioSegment
from lxml import etree as ET
from pathlib import Path
import argparse
import re
import os
import errno


silence_lenght = 1000

def create_audio_file(phonemes, target_filename, target_phonemes):
    for (i, t) in enumerate(target_phonemes):
        if target_phonemes[i].isupper():
            target_phonemes[i] = target_phonemes[i] + "_"
    infiles = [phonemes[f] for f in target_phonemes]

    durations = []

    combined_sounds = AudioSegment.silent(0, 0)
    for file in infiles:
        combined_sounds += AudioSegment.silent(silence_lenght)
        combined_sounds += AudioSegment.from_mp3(file)
        durations.append(combined_sounds.duration_seconds)

    combined_sounds.export("outputs/" + target_filename + ".mp3", format="mp3")
    return durations

def create_etpa_file(durations, target_filename, target_phonemes):
    xml = ET.Element("xml")
    ET.SubElement(xml, "creator", name="program").text = "KCIS-fc-let-creator"

    timings = ET.SubElement(xml, "timings")

    timings.set("text", " - ".join(target_phonemes))

    last_point = 0
    for index, letter in enumerate(target_phonemes):
        timing = ET.SubElement(timings, "timing")
        timing.set("id", str(index))
        timing.set("start", str(last_point))
        timing.set("end", str(durations[index]))
        timing.set("text", letter)

        last_point = durations[index] + (silence_lenght / 1000)

    tree = ET.ElementTree(xml)
    tree.write("outputs/" + target_filename + ".etpa", encoding="UTF-8", pretty_print=True)

def make_words():
    english_check = re.compile(r'[a-zA-Z]')

    last_dir = str(Path(__file__).resolve().parents[2])
    wordcomponent_path = "{1}{0}src{0}app{0}src{0}main{0}content{0}oc-literacy-gen{0}local{0}fa{0}wordcomponents.xml".format(sep, last_dir)
    with open(wordcomponent_path, 'r') as f:
        parser = ET.XMLParser(encoding="utf-8")
        tree = ET.parse(f, parser=parser)
        root = tree.getroot()
        words = [word for word in root.findall("words/word") if not english_check.match(word.text)]

    with open("words.txt", 'w') as f:
        for word in words:
            f.write("{0} -  - \n".format(word.attrib['id']))

def make_files():
    phonemes = {splitext(f)[0]: join("phonemes", f) for f in listdir("phonemes"+sep)
            if isfile(join("phonemes", f)) and splitext(f)[1] == ".mp3"}

    targets_phonemes = []
    targets_persian_phonemes = []
    targets_filename = []

    output_dir = "outputs"
    if not os.path.exists(output_dir):
        try:
            os.makedirs(output_dir)
        except OSError as exc: # Guard against race condition
            if exc.errno != errno.EEXIST:
                raise

    with open("words.csv", 'r') as f:
        lines = f.readlines()
        for line in lines:
            a = line.split(",")
            file_name = a[3].replace(" ", "_").replace(u"\u200C", "_")
            targets_filename.append("fc_let_n_" + file_name)
            targets_phonemes.append(a[1].split(" "))
            targets_persian_phonemes.append(a[2].strip().split(" "))

    print("Checking words...")
    for i in range(len(targets_phonemes)):
        assert len(targets_phonemes[i]) == len(targets_persian_phonemes[i]), "{} != {}".format(targets_phonemes[i], targets_persian_phonemes[i])

    for i in range(len(targets_phonemes)):
        print("Working on {}...".format(targets_filename[i]))
        durations = create_audio_file(phonemes, targets_filename[i], targets_phonemes[i])
        create_etpa_file(durations, targets_filename[i], targets_persian_phonemes[i])
        print("{} finished!".format(targets_filename[i]))

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description='')
    parser.add_argument('--makewords', dest='do', nargs='?',
                        const=make_words, default=make_files,
                        help='')
    args = parser.parse_args()
    args.do()
