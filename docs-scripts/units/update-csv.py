from os import listdir, sep
from os.path import isfile, join, splitext
import xml.etree.ElementTree as ET
from pathlib import Path
import re, random, string, csv
import tkinter as tk
from tkinter import filedialog
import argparse
from tempfile import NamedTemporaryFile
import shutil


def update(xml_path):
    tempfile = NamedTemporaryFile(mode='w', delete=False)

    with open(xml_path, 'r') as xml_file, open("units.csv", "a+") as csv_file, tempfile:
        parser = ET.XMLParser(encoding="utf-8")
        tree = ET.parse(xml_file, parser=parser)
        root = tree.getroot()

        csv_file.seek(0)
        rows = csv_file.read().splitlines()
        for row in rows:
            columns = row.split("|")

            unit = root.find(".//*[@id='{}']".format(columns[0]))
            if not unit is None:
                unit_id = unit.attrib["id"]
                params = unit.attrib["params"]
                config = unit.attrib["config"]

                if columns[0] != unit_id:
                    print("Ids mismatch! XMLs.{} != CSVs.{}".format(unit_id, columns[0]))
                    continue

                params_to_write = columns[1]
                config_to_write = columns[2]

                # change csv fields if they were changed in xml
                if columns[1] != params:
                    params_to_write = params
                if columns[2] != config:
                    config_to_write = config

                # write row to the temp file
                csv_writer = csv.writer(tempfile, delimiter="|")
                csv_fields = [unit_id, params_to_write, config_to_write]
                csv_writer.writerow(csv_fields)
                tempfile.flush()

        # replace csv with temp file
        shutil.move(tempfile.name, "units.csv")


def main():
    # get xml
    tk_root = tk.Tk()
    tk_root.withdraw()
    units_xml_path = filedialog.askopenfilename(title = "Select xml file")

    update(units_xml_path)


if __name__ == "__main__":
    main()
