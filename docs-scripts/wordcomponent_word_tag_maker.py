import sys
import os

# this module is needed for sorting persian words
# install it with pip install PyICU before running the script
import icu

from os import listdir
from os.path import isfile, join, splitext

audio_files_directory = input("Where are the audio files? ")

assert os.path.exists(audio_files_directory), \
        "I did not find the audio files at, "+str(audio_files_directory)

fc_files = [f for f in listdir(audio_files_directory) 
        if isfile(join(audio_files_directory, f)) 
                and splitext(f)[0].startswith("fc_")]
fc_words = [splitext(f)[0] for f in fc_files]
words = [f.replace('fc_', '') for f in fc_words]

collator = icu.Collator.createInstance(icu.Locale('fa_IR.UTF-8'))
words = sorted(words, key=collator.getSortKey)

with open("./word_tags.xml", 'w') as f:
    for word in words:
        clean_word = word.replace("_", " ")
        f.write('<word id="fc_{}">{}</word>\n'.format(word, clean_word))
