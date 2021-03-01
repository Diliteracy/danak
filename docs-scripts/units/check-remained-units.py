from os import listdir, sep
from os.path import isfile, join, splitext
import xml.etree.ElementTree as ET
from pathlib import Path
import re, random, string, csv
import tkinter as tk
from tkinter import filedialog
import argparse


def check_list(xml_path, csv_path):
    with open(xml_path, 'r') as xml_file, open(csv_path, "r") as csv_file:
        parser = ET.XMLParser(encoding="utf-8")
        tree = ET.parse(xml_file, parser=parser)
        root = tree.getroot()
        units = [unit for unit in root.findall("level/unit")]

        wrote_units = []

        for unit in units:
            unit_id = unit.attrib["id"]
            target = unit.attrib["target"]
            params = unit.attrib["params"]
            config = unit.attrib["config"]

            is_present = False
            should_write = True

            csv_file.seek(0)
            rows = csv_file.read().splitlines()
            for row in rows:
                columns = row.split("|")

                if columns[1] == params and columns[2] == config:
                    is_present = True                            
                    break

            if not is_present:
                for item in wrote_units:
                    c = item.split("|")
                    if c[0] == params and c[1] == config:
                        should_write = False

                if should_write:
                    xmlstr = ET.tostring(unit, encoding='unicode')
                    output = open(target + ".xml", "a+")
                    output.write(xmlstr)
                    output.close()

                    wrote_units.append("{}|{}".format(params, config))


def main():
    # get csv
    tk_root = tk.Tk()
    tk_root.withdraw()
    csv_path = filedialog.askopenfilename(title = "Select csv file")

    # get xml
    tk_root = tk.Tk()
    tk_root.withdraw()
    units_xml_path = filedialog.askopenfilename(title = "Select xml file")

    check_list(units_xml_path, csv_path)


if __name__ == "__main__":
    main()
