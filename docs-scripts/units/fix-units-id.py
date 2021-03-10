from os import listdir, sep
from os.path import isfile, join, splitext
import xml.etree.ElementTree as ET
from pathlib import Path
import re, random, string, csv
import tkinter as tk
from tkinter import filedialog
import argparse


def generate_new_id(used_ids):
    id = ""
    while True:
        if not id in used_ids and id != "":
            break
        id = ''.join(random.choices(string.ascii_letters + string.digits, k=3))
    return id


def fix_others(units_xml_path):
    with open(units_xml_path, 'r') as xml_file, open("units.csv", "a+") as csv_file:
        parser = ET.XMLParser(encoding="utf-8")
        tree = ET.parse(xml_file, parser=parser)
        root = tree.getroot()
        units = [unit for unit in root.findall("level/unit")]

        for unit in units:
            old_id = unit.attrib["id"]
            target = unit.attrib["target"]
            params = unit.attrib["params"]
            config = unit.attrib["config"]

            # check old units' ids so that we can prevent id duplication
            # also store id of the first instance of current unit (if it exists)
            used_ids = []
            first_instance_id = ""
            csv_file.seek(0)
            rows = csv_file.read().splitlines()
            for row in rows:
                if row == "" or row.startswith("Day "):
                    continue
                columns = row.split("|")
                used_ids.append(columns[0].split(".")[0])
                if (columns[1] == params and columns[2] == config and first_instance_id == ""):
                    # found first match. current unit is a repeated unit
                    first_instance_id = columns[0].split(".")[0]

            # generate new id based on used_ids and repeated units
            new_id = generate_new_id(used_ids)
            new_id += ".{}".format(target)
            if first_instance_id != "":
                new_id += ".repeat.{}".format(first_instance_id)
            
            # set unit's new id in xml
            unit.set("id", new_id)

            # write new unit to csv file
            csv_writer = csv.writer(csv_file, delimiter="|")
            csv_fields = [new_id, params, config]
            csv_writer.writerow(csv_fields)
            csv_file.flush()

        # write to xml
        tree.write(units_xml_path, encoding="utf-8")


def main():
    # get units.xml
    tk_root = tk.Tk()
    tk_root.withdraw()
    units_xml_path = filedialog.askopenfilename(title = "Select xml file")

    fix_others(units_xml_path)


if __name__ == "__main__":
    main()
