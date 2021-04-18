from os import listdir, sep
from os.path import isfile, join, splitext
import xml.etree.ElementTree as ET
from pathlib import Path
import re, random, string, csv
import tkinter as tk
from tkinter import filedialog
import argparse
import shutil


def update(xml_path):

    with open(xml_path, 'r') as xml_file, open("units.csv", "r") as csv_file, open("temp.csv", "w") as tempfile:
        parser = ET.XMLParser(encoding="utf-8")
        tree = ET.parse(xml_file, parser=parser)
        root = tree.getroot()

        units = [unit for unit in root.findall("level/unit")]

        for unit in units:
            old_id = unit.attrib["id"]
            target = unit.attrib["target"]
            params = unit.attrib["params"]
            config = unit.attrib["config"]

            is_found = False

            csv_file.seek(0)
            rows = csv_file.read().splitlines()
            for row in rows:
                columns = row.split("|")

                if columns[1] == params and columns[2] == config:
                    tempfile.write(columns[0] + "\n")
                    is_found = True

            if not is_found:
                print(old_id)


def main():
    # get xml
    tk_root = tk.Tk()
    tk_root.withdraw()
    units_xml_path = filedialog.askopenfilename(title = "Select xml file")

    update(units_xml_path)


if __name__ == "__main__":
    main()
