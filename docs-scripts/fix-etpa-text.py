import xml.etree.ElementTree as ET
import tkinter as tk
from tkinter import filedialog
from os import listdir
from os.path import isfile, join


def fix_etpa_text(directory_path):
    etpas = [f for f in listdir(directory_path) \
        if isfile(join(directory_path, f)) and f.endswith(".etpa")]
        
    for etpa in etpas:
        try:
            with open(join(directory_path, etpa), 'r+') as f:
                parser = ET.XMLParser(encoding="utf-8")
                tree = ET.parse(f, parser=parser)
                root = tree.getroot()
                text = root.findall("timings")[0].attrib["text"]
                words = text.split(" ")
                timings = [timing for timing in root.findall("timings/timing")]

                for index, timing in enumerate(timings):
                    timing.set("text", words[index])

                tree.write(join(directory_path, etpa), encoding="utf-8", xml_declaration=True)
        except:
            print("Error in: " + etpa)


def main():
    tk_root = tk.Tk()
    tk_root.withdraw()
    directory_path = filedialog.askdirectory()
    fix_etpa_text(directory_path)

if __name__ == "__main__":
    main()
