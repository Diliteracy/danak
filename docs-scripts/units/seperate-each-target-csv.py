from os import listdir, sep
from os.path import isfile, join, splitext
import xml.etree.ElementTree as ET
from pathlib import Path
import re, random, string, csv
import tkinter as tk
from tkinter import filedialog
import argparse
import os


def seperate_list(csv_path):
    with open(csv_path, "r") as csv_file:
        csv_file.seek(0)
        rows = csv_file.read().splitlines()
        for row in rows:
            columns = row.split("|")

            target = columns[0].split(".")[1]
            target = target.split("_")[1]

            output_dir = "CSVs"
            if not os.path.exists(output_dir):
                try:
                    os.makedirs(output_dir)
                except OSError as exc: # Guard against race condition
                    if exc.errno != errno.EEXIST:
                        raise
            
            output = open("CSVs/OC_" + target + ".csv", "a+")
            output.write(row + "\n")
            output.close()


def main():
    # get csv
    tk_root = tk.Tk()
    tk_root.withdraw()
    csv_path = filedialog.askopenfilename(title = "Select csv file")

    seperate_list(csv_path)


if __name__ == "__main__":
    main()
