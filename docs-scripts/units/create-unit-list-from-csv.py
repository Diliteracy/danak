from os import listdir, sep
from os.path import isfile, join, splitext
import xml.etree.ElementTree as ET
from pathlib import Path
import re, random, string, csv
import tkinter as tk
from tkinter import filedialog
import argparse


xml_files = []

literacy_directory_path = "../../src/app/src/main/content/masterlists/community_fa/literacy-units/"
numeracy_directory_path = "../../src/app/src/main/content/masterlists/community_fa/numeracy-units/"
literacy_files_paths = [join(literacy_directory_path, name) for name in listdir(literacy_directory_path)]
numeracy_files_paths = [join(numeracy_directory_path, name) for name in listdir(numeracy_directory_path)]
all_files_paths = literacy_files_paths
all_files_paths.append(numeracy_files_paths)

for path in all_files_paths:
    with open(path, "r") as f:
        xml_files.append(f)


def find_unit(unit_id, repeat_number):
    for xml in xml_files:
        parser = ET.XMLParser(encoding="utf-8")
        tree = ET.parse(xml, parser=parser)
        root = tree.getroot()
        units = [unit for unit in root.findall("level/unit")]

        unit = root.find(".//*[@id='{}']".format(unit_id))

        if unit is None:
            continue
        else:
            if str(repeat_number).isdigit():
                unit.attrib["id"] = "{}.repeat.{}".format(unit.attrib["id"], repeat_number)
            return unit
    
    return None


def create_list(file_name, csv_path):
    with open(file_name, 'w') as xml_file, open(csv_path, "r") as csv_file:
        content = ET.Element("content")
        ET.Element("content").attrib["token"] = "53"

        # read csv line by line
        level = 1
        counter = 0

        level_tag = ET.SubElement(content, "level", id=str(level))

        csv_file.seek(0)
        rows = csv_file.read().splitlines()
        for row in rows:
            columns = row.split("|")

            if not columns[0]:
                continue

            unit = find_unit(columns[0], column[1])
            if unit is None:
                print("Unit not found! => {}".format(columns[0]))
                continue
            
            # check number of units in current level
            if counter == 105:
                counter == 0
                level += 1

            # create a new level
            if counter == 0:
                level_tag = ET.SubElement(content, "level", id=str(level))

            level_tag.append(unit)

            counter += 1

        # write xml
        tree = ET.ElementTree(content)
        tree.write(file_name + ".xml", encoding="UTF-8", pretty_print=True)


def main():
    # get a name for xml file
    file_name = input("Enter a name for xml file: ")

    # get csv
    tk_root = tk.Tk()
    tk_root.withdraw()
    csv_path = filedialog.askopenfilename(title = "Select csv file")

    create_list(file_name, csv_path)


if __name__ == "__main__":
    main()
