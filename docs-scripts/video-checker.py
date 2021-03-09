from os import listdir, sep
from os.path import isfile, join, splitext
import xml.etree.ElementTree as ET
from pathlib import Path
import re, random, string, csv
import tkinter as tk
from tkinter import filedialog
import argparse


def check_videos(directory):
    files = listdir(directory + "/img/movies")
    subs = listdir(directory + "/local/fa")

    with open(directory + "/config/playlist_fa.xml", 'r') as xml_file:
        parser = ET.XMLParser(encoding="utf-8")
        tree = ET.parse(xml_file, parser=parser)
        root = tree.getroot()
        videos = [video.attrib["file"] for video in root.findall("video")]
        videos_sub = [video.attrib["subtitles"] for video in root.findall("video")]

        print("xml: {} | files: {}".format(len(videos), len(files)))
        for file in files:
            if not file in videos:
                print(file)

        for vid in videos:
            if not vid in files:
                print(vid)

        print("subtitles:")

        for vid in videos_sub:
            if not vid in subs:
                print(vid)


def main():
    # get xml
    tk_root = tk.Tk()
    tk_root.withdraw()
    directory = filedialog.askdirectory(title = "Select oc-video")

    check_videos(directory)


if __name__ == "__main__":
    main()
