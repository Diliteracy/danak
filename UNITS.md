# Units Document

Each unit is a distinct section of the app designed to facilitate user learning on various subjects, such as literacy and numeracy. Each unit includes a presenter to guide users through the content.

Each unit is composed of at least one Java class, configuration files, and asset files.  

- The Java classes for the units are located in the `unit` package within the `onecourse` module.  
- These Java classes are referred to as `targets`.
- Configuration and asset files are stored under various subdirectories in the `src/app/src/main/content/` directory.

The structure of a single unit is defined in a JSON file located in the `src/app/src/main/content/masterlists/units/` directory. Each unit is categorized by its `target`, with the corresponding JSON file named after the associated target.

Below is an example of a unit structure represented in JSON format:

```json
[
    {
        "id": "Yai",
        "target": "OC_CountingTo1000_Learn",
        "config": "oc-countingto1000,oc-numeracy-gen",
        "params": "countingto1000;learn/demo=true/presenterName=sama",
        "targetDuration": "900",
        "passThreshold": "0.5",
        "lang": "fa",
        "icon": "icon_2474",
        "awardStar": "-1",
        "showBack": "",
        "catAudio": "",
        "ubIndex": "2682"
    },
    ...
]
```

Below is the description of the important fields:

1. **id**: A unique identifier for the unit, exactly three characters long and distinct across the entire app.
2. **target**: Specifies the Java class associated with the unit.
3. **config**: Indicates the subdirectories under `src/app/src/main/content/` where the unit's configuration and asset files are located.
4. **params**: Defines the parameters that dictate how the unit operates. These parameters typically hold critical data distinguishing units with the same `target`.
5. **icon**: Represents the name of the unit's icon. Icons are available in two sizes and can be found in the `src/app/src/main/content/masterlists/icons/` directory.

There is useful utilities for creating such JSON file in `Danak Utilities` which is located in the `scripts/danak-utilities-script/` directory.

This document includes at least one example of `params` for each `target`, along with detailed descriptions of the parameters’ meanings.

## OC_2dShapes_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_2dShapes_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_2dShapes_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_2dShapes_S3n

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_2dShapes_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_2dShapes_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_2dShapes_S5p

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_2dShapes_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_2dShapes_S6p

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_3dShapes_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_3dShapes_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddSubCountersPt1

### Example

1. addsubcounters;addsubcountersadd/standalone=true/annaintro=true/optdemo=true/equaudio=true/equations=6,+,1,1,1,0
2. addsubcounters;addsubcounterssub/standalone=true/annaintro=true/optdemo=false/equaudio=true/random=-,2

### addsubcounters;addsubcountersadd/addsubcounters;addsubcounterssub

First parameters define unit xml and audio target.

### standalone: boolean

If `false` after finishing work of this class, `OC_AddSubCountersPt2` will be started with same parameters. If `true` unit will be finished.

### annaintro: boolean

If `true` the presenter will introduce the Unit.

### optdemo: boolean

If `true` the presenter will teach how to use the unit to the user.

### equaudio: boolean

If `true` the presenter will read the equations.

### equations: list

A list that contains these values:
1. Number of equations in the unit.
2. The operation that will used in the unit.
3. The left number in the first equation.
4. The right number in the first equation.
5. The multiple of the index of the current equation, which is added to the first left number. The index starts from zero, so the first equation is displayed with the initial value.
6. The index multiple of the current equation, which is added to the first right number. The index starts from zero, so the first equation is displayed with the initial value

### random: list

A list that only the first value is actually used which is the operation used in the unit. Using this list all numbers will be random.

## OC_AddSubCountersPt2

### Example

addsubcounterspt2/standalone=true/annaintro=true/optdemo=false/equaudio=true/equations=10,+,3,2,1,0

### addsubcounterspt2

First parameters define unit xml and audio target.

### standalone: boolean

This only changes the presenter's last sentences a little.

### annaintro: boolean

If `true` the presenter will introduce the Unit.

### optdemo: boolean

If `true` the presenter will teach how to use the unit to the user.

### equaudio: boolean

If `true` the presenter will read the equations.

### equations: list

A list that contains these values:
1. Number of equations in the unit.
2. The operation that will used in the unit.
3. The left number in the first equation.
4. The right number in the first equation.
5. The multiple of the index of the current equation, which is added to the first left number. The index starts from zero, so the first equation is displayed with the initial value.
6. The index multiple of the current equation, which is added to the first right number. The index starts from zero, so the first equation is displayed with the initial value

## OC_AddSubtract_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddSubtract_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddSubtract_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddSubtract_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddSubtract_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddTakeAway_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddTakeAway_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddTakeAway_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddTakeAway_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddTakeAway_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddTakeAway_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_AddTakeAway_S7

### Example

event7/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Alpha1

### Example


alpha1/uppercase=false/demo=false/letters=a,b,ch,d,e,f,g,h,i,j,k,l,m,n,o,p,r,s,t,u,v,w,y,z/targetletters=a,s,f,z,p,j,k,t,

alpha1/uppercase=false/demo=false/letters=a,b,ch,d,e,f,g,h,i,j,k,l,m,n,o,p,r,s,t,u,v,w,y,z/targetletters=ch,w,m,p,s,v,r,i

### alpha1

First parameters define unit xml and audio target.

### ### uppercase: boolean

Display Uppercase words in this Unit if the value is true.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### ### letters: list

List of words that will be shown in the Unit.

### target### letters: list

List of words that will be read for the user to choose and It's sorted alphabetically.

## OC_Alpha2

### Example


alpha1;alpha2/uppercase=false/demo=false/letters=a,b,ch,d,e,f,g,h,i,j,k,l,m,n,o,p,r,s,t,u,v,w,y,z/targetletters=a,s,f,z,p,j,k,t,

alpha1;alpha2/uppercase=false/demo=false/letters=a,b,ch,d,e,f,g,h,i,j,k,l,m,n,o,p,r,s,t,u,v,w,y,z/targetletters=ch,w,m,p,s,v,r,i

### alpha1,alpha2

First parameters define unit xml and audio target.

### uppercase: boolean

Display Uppercase words in this Unit if the value is true.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### letters: list

List of words that will be shown in the Unit.

### targetletters: list

List of words that will be read for the user to choose and It's sorted alphabetically.

## OC_Alpha3

### Example


alpha3//bpm=80/sfx=beat_5/uppercase=false/letters=a,b,ch,d,e,f,g,h,i,j,k,l,m,n,o,p,r,s,t,u,v,w,y,z,

### alpha3

First parameters define unit xml and audio target.

### bpm: Int

Represent the speed on each beat (Beats per minute).

### sfx: String

Define the audio target that should be played in the beat.

### uppercase: boolean

Display Uppercase words in this Unit if the value is true.

### letters: list

List of words that will be shown in the Unit.

## OC_Alpha4

### Example

alpha3;alpha4//bpm=80/sfx=beat_5/uppercase=false/letters=a,b,ch,d,e,f,g,h,i,j,k,l,m,n,o,p,r,s,t,u,v,w,y,z,

### alpha3,alpha4

First parameters define unit xml and audio target.

### bpm: Int

Represent the speed on each beat (Beats per minute).

### sfx: String

Define the audio target that should be played in the beat.

### uppercase: boolean

Display Uppercase words in this Unit if the value is true.

### letters: list

List of words that will be shown in the Unit.

## OC_BedtimeStory

### Example

bedtimestories

### bedtimestories

First parameters define unit xml and audio target.

## OC_BiggerNumberAudioRec

### Example

bnrec/group=1/presenter=true/example=true

### bnrec

First parameters define unit xml and audio target.

### group: Int

Can be only 1 or 2. In this unit there are always 10 questions. The value of this parameter determines the range of numbers to be used in these 10 questions.

If it's 1:
1. 1 ,8
2. 9 ,15
3. 16 ,25
4. 26 ,40
5. 41 ,55
6. 56 ,65
7. 66 ,75
8. 76 ,85
9. 86 ,95
10. 80 ,99

If it's 2:
1. 1 ,9
2. 10 ,25
3. 26 ,45
4. 46 ,65
5. 66 ,85
6. 86 ,99
7. 100 ,300
8. 301 ,500
9. 501 ,750
10. 751 ,999

### presenter: boolean

If the value is true the presenter will introduce the Unit.

### Example: boolean

If the value is true the presenter will make an example at the start of Unit.

## OC_BubbleWrap

### Example

bubblewrap/image=1/presenterName=sama

### bubblewrap

First parameters define unit xml and audio target.

### image: Int

Determines which image is used in this unit along with its other data.

BubbleWrap units' data are in `content/oc-bubblewrap/local/fa/bubblewrapdata.xml`.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CapitalTrace

### Example

clt/letteraudio=lettersound/letter=A/notraces=4

### clt

First parameters define unit xml and audio target.

### letteraudio: String

always true in this app

### letter: String

The word that will be used on this Unit.

### notraces: Int

The Number of times that word will be traced on this Unit.

## OC_CapsFirst

### Example


capsfirst/persons=fc_girl_name_1,fc_girl_1;fc_boy_name_1,fc_boy_1;fc_girl_name_2,fc_girl_2;fc_boy_name_2,fc_boy_2;fc_girl_name_3,fc_girl_3/letters=a,b,ch,d,e

### capsfirst

First parameters define unit xml and audio target.

### persons: List

List of persons that will be used in this Unit.

### letter: List

List of words that will be used on this Unit.

## OC_CapsMore

### Example

capsmore/letters=f,g,h,i,j

### capsmore

First parameters define unit xml and audio target.

### letter: List

List of words that will be used on this Unit.

## OC_ClozePhrase

### Example


cloze;clzp/demo=false/showpic=true/phrases=ph4,0,fc_n_کَژدُم,fc_n_رُتِیل;ph5,0,3,fc_n_بُلبُل,fc_n_رانَندِگی;ph6,3,fc_n_شُد,fc_n_خواست

cloze;clzp/demo=false/showpic=true/phrases=ph1,0,fc_n_دِرَخت,fc_n_گُل;ph2,1,7,fc_n_بادبادَک,fc_n_باران;ph3,0,fc_n_پَشه,fc_n_مورچه

### cloze,clzp

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### showpic : boolean

If the value is true it will show a picture.

### phrases: list

List of phrases that will be used in the unit.

## OC_Compare_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Compare_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Compare_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Compare_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Compare_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Compare_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Compare_S7

### Example

event7/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count100_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count100_S1i

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count100_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count100_S3

### Example

event3/start=3a/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

### start: integer

Define number that Unit starts From.

## OC_Count100_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count100_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count100_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count20_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count20_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count20_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count20_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count20_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count20_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Count20_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountMore_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountMore_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountMore_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountMore_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountMore_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountMore_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting4To6_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting4To6_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting4To6_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting4To6_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting4To6_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting4To6_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting4To6_S7

### Example

event7/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting5and10_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting5and10_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting5and10_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting5and10_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting5and10_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting5and10_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting7To10_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting7To10_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting7To10_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting7To10_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting7To10_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting7To10_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Counting7To10_S7

### Example

event7/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountingPractice

### Example

countingpractice/mode=1/clump=1/demo=false/begin=0/total=20/maxclumps=20

### countingpractice

First parameters define unit xml and audio target.

### mode: int

Specifies the mode used in the unit. `1` for `AutomaticCount`, `2` for `CountChooseAnswer` and `3` for `ChildCountReachTarget`.

### clump: int

Specifies in what number of clumps or groups the counting will happen.

### demo: boolean

If the value is true the presenter will introduce the unit.

### begin: int

Specifies from what number will counting starts.

### total: int

Specifies total objects that will be count in the unit.

### maxclumps: int

Specifies the maximum number of clumps that will be in the unit.

## OC_CountingPractice_Grid

### Example

countingpracticegrid/demo=true/start=21/increment=1
countingpracticegrid;countingpracticegridbackwards/demo=true/start=30/increment=-1

### countingpracticegrid;countingpracticegridbackwards

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### increment: int

Difference between numbers in this Unit.

### start: integer

Define number that Unit starts From.

## OC_CountingTo1000_Learn

### Example

countingto1000;learn/demo=true

### countingto1000,learn

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

## OC_CountingTo1000_Revision

### Example

countingto1000;revision/demo=true

### countingto1000,revision

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

## OC_CountingTo1000_RevisionBackwards

### Example

countingto1000;revisionbackwards/demo=true

### countingto1000,revisionbackwards

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

## OC_CountingTo3_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountingTo3_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountingTo3_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountingTo3_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountingTo3_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountingTo3_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_CountingTo3_S7

### Example

event7/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Crdp

### Example

crdp/demo=true/words=fc_n_باد,fc_n_مِداد,fc_n_آب,fc_n_بابا

### crdp

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### words: list

List of words ID that used in this Unit.

## OC_Crdw

### Example

crdw/demo=false/words=fc_n_باد,fc_n_بام,fc_n_آب,fc_n_بابا,fc_n_مِداد,fc_n_مادَر

### crdw

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the unit.

### words: list

List of words ID that used in this unit.

## OC_Cwys1

### Example

cwys/mode=a/phase1=9,7,8;10,9,8;6,5,7;4,6,5;2,3,1;8,9,7

### crdw

First parameters define unit xml and audio target.

### mode: string

It can have the value of sub or add and specify the type of unit equations.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### phase1: list

List of numbers that will be read for the user after answering even if the answer is correct.

## OC_DiagnosticsIntro

### Example

diagnostics

### diagnostics

First parameters define unit xml and audio target.

## OC_Doodle

### Example

doodle

### doodle

First parameters define unit xml and audio target.

## OC_EchoBox

### Example

echobox/words=a1,b1,c1,d1/sentences=a2,b2,c2,d2

### echobox

First parameters define unit xml and audio target.

### words: list

Defines id of words that will be used in the unit. These words are defined in `content/oc-echobox/local/fa/words.xml`.

### sentences: list

Defines id of sentences that will be used in the unit. These sentences are defined in `content/oc-echobox/local/fa/words.xml`.

## OC_EquationAudioRec

### Example

eqrec/mode=add/level=0/presenter=true/example=true
eqrec/mode=subtract/level=0/presenter=true/example=true

### eqrec

First parameters define unit xml and audio target.

### mode: string

It can have the value of sub or add and specify the type of unit equations.

### level: int

It defines the difficulty of a unit and it can have 0,1,2 as difficulty.

### presenter: boolean

If the value is true the presenter will introduce the Unit.

### Example: boolean

If the value is true the presenter will make an example at the start of Unit.

## OC_EquationWithPic

### Example

eqpic/mode=add/size=6/pic=1,5/presenter=true/range=3,15

### eqpic

First parameters define unit xml and audio target.

### mode: string

It defines type of equations in the unit. It can be `add`, `subtract` or `mix`. By using `mix` half of the equations will be `add` and half of them will be `subtract`.

### size: int

It defines number of equations in the unit.

### pic: list

An image with a number between the values of this list is randomly selected for the unit.

### presenter: boolean

If the value is true the presenter will introduce the Unit.

### range: list

It defines range of numbers that will use in the unit.

## OC_Fc1

### Example

fc1/nocards=8/words=fc_flower,fc_bow,fc_vulture,fc_electric_light,fc_dream_v_imp,fc_cry_imp,fc_sit_imp,fc_instrument,fc_put_imp,fc_give_imp,fc_toy,fc_they

### fc1

First parameters define unit xml and audio target.

### nocards: Int

Number of cards that will be used in this Unit.

### words: List

List of the words that will be used in this Unit.

## OC_FlappyWord

### Example

event/mode=letter/words=fc_n_آرد,fc_n_باد,fc_n_دِرَخت,fc_n_لیمو,fc_n_باران

### event

First parameters define unit xml and audio target.

### mode: string

If it equals to `letter` then the bird will catch letters of `words`, else bird will catch syllables of the `words`.

### words: list

List of words that will be used in the unit.

## OC_FlippingEquations

### Example

flippingequations;flipping/demo=true

### flippingequations;flipping

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

## OC_G3x3syl1

### Example


g3x3syl1/demo=true/words=fc_mum,fc_brother,fc_i,fc_chicken,fc_firewood,fc_ten,fc_monkey,fc_teeth/distractors=bu,se

### g3x3syl1

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### words: list

List of words ID that used in this Unit.

## OC_Grid33S

### Example


grid33s/demo=false/words=fc_sewing_thread,fc_engine,fc_mango,fc_ship,fc_anchor,fc_children,fc_office,fc_well,fc_honey/sounds=a,e,i,o,u,k,m,n,w

grid33s/demo=false/words=fc_engine,fc_stiff_porridge,fc_onion,fc_clouds,fc_pineapple,fc_idea,fc_torch,fc_ant_2,fc_lorry/sounds=i,u,k,m,n,w,t,s,l

### grid33s

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### words: list

List of words ID that used in this Unit.

### sound:list

List of LetterSound that are used in the Unit.

## OC_GridAudioRec

### Example


grec/mode=word/presenter=true/example=true/size=3,4/targets=fc_mat,fc_dream_n,fc_mountain,fc_safe,fc_morning,fc_footprints,fc_path,fc_village,fc_scorpion,fc_snake,fc_insect,fc_mum

### grec

First parameters define unit xml and audio target.

### mode: string

It can have the value of a number or letter and specify the type of unit equations.

### presenter: boolean

If the value is true the presenter will introduce the Unit.

### Example: boolean

If the value is true the presenter will make an example at the start of Unit.

### size: List

List of Numbers that defined the size of words in this Unit.

### targets:list

List of target that are used in the Unit.

## OC_Hw1

### Example

hw/demo=true/presenter=true/target=is_a
hw/demo=true/presenter=true/target=is_e

### hw

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### presenter: boolean

If the value is true the presenter will introduce the Unit.

### target: list

List of values that will be used in this Unit.

## OC_Hw2

### Example

hw/presenter=true/words=fc_fork,fc_chicken,fc_mum,fc_monkey,fc_teeth
hw/presenter=true/words=fc_vulture,fc_they,fc_rice,fc_team

### hw

First parameters define unit xml and audio target.

### presenter: boolean

If the value is true the presenter will introduce the Unit.

### words: list

List of words that will be used in this Unit.

## OC_Hw3

### Example

hw/mode=numbers/demo=true/targets=5;7;13;20
hw/mode=letters/demo=false/targets=is_a,l;is_t,l;is_g,l;is_m,l

### hw

First parameters define unit xml and audio target.

### mode: string

It can have the value of a number or letter and specify the type of unit equations.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### target: list

List of values that will be used in this Unit.

## OC_LetterTrace

### Example

lt/letter=a/notraces=4/intro=true
lt/letter=e/notraces=4/intro=true

### lt,ltr

First parameters define unit xml and audio target.

### letter: string

The word that will be used on this Unit.

### notraces: int

The Number of times that word will be traced on this Unit.

### intro: boolean

The presenter will introduce the Unit if the value is true.

## OC_Lg1

### Example


lg/type=small/presenter=false/mode1a=isyl_cha;isyl_che;isyl_chi;isyl_cho;isyl_chu/mode1b=isyl_ja;isyl_je;isyl_ji;isyl_jo;isyl_ju;isyl_ka;isyl_ke;isyl_ki;isyl_ko;isyl_ku;isyl_va;isyl_be;isyl_do;isyl_fe;isyl_ga;isyl_he;isyl_ni;isyl_po;isyl_su/size=3/trials=15/distractors=isyl_ne;isyl_pu;isyl_ho

lg/type=big/presenter=false/mode2=fc_bottle;fc_college;fc_frog;fc_leopard;fc_hatred;fc_underneath;fc_duiker;fc_underwear;fc_butcher;fc_eye;fc_sofa;fc_eyes;fc_wallet;fc_torch;fc_chalk;fc_chat_imp;fc_cheque/size=3/trials=10/distractors=fc_play_imp;fc_burn_imp

### lg

First parameters define unit xml and audio target.

### type: string

It will define Type of Unit which can be small or big.

### mode1a/mode1b/mode2: List

Shows what lexemes will be used in this unit.

### presenter: boolean

The presenter will introduce the Unit if the value is true.

### trials: Int

Number of time that User will have trail or exams.

### distractors: list

These are some lexemes that are not answers but only used to make unit harder.

## OC_Lg2

### Example


lg/type=small/presenter=true/mode1b=A,B,Ch,D,E,F,G,H,I,J,K,L,M,N,O,P,R,S,T,U,V,W,Y,Z/size=5/trials=15

lg/type=big/presenter=true/mode1b=A,B,ch,D,E,f,G,H,i,j,k,l,m,n,o,p,R,s,T,u,v,w,y,z/size=4/trials=15

### lg

First parameters define unit xml and audio target.

### type: string

it will define Type of Unit which can be small or big.

### mode1b: List

Shows what letters will be used in this unit.

### presenter: boolean

The presenter will introduce the Unit if the value is true.

### trials: Int

Number of time that User will have trail or exams.

## OC_Lg3

### Example

lg/type=small/presenter=false/mode1b=10,11,12,13,14,15,16,17,18,19,20/size=3/trials=20

lg/type=big/presenter=false/mode1b=0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20/size=4/trials=20

### lg

First parameters define unit xml and audio target.

### type: string

it will define Type of Unit which can be small or big.

### mode1b: List

Shows what numbers will be used in this unit.

### presenter: boolean

The presenter will introduce the Unit if the value is true.

### trials: Int

Number of time that User will have trail or exams.

## OC_Lg5

### Example


lg/type=image/presenter=false/outlines=false/mode1a=pentagon,triangle,hexagon/mode1b=circle,square,rectangle/size=3/trials=10/distractors=half_circle,parallelogram,polygon

lg/type=image/presenter=false/outlines=false/mode1b=circle,triangle,square,rectangle,hexagon,pentagon/size=3/trials=12/distractors=parallelogram,polygon,half_circle,oval

### lg

First parameters define unit xml and audio target.

### type: string

it will define Type of Unit which can be image.

### mode1b: List

### mode1a/mode1b: List

Shows what shapes will be used in this unit.

### presenter: boolean

The presenter will introduce the Unit if the value is true.

### outlines: boolean

If true shapes will only have outlines.

### trials: Int

Number of time that User will have trail or exams.

## OC_Lg6

### Example

lg/type=equation/mode=add/presenter=true/size=3/trials=10/range=1,10
lg/type=equation/mode=subtract/presenter=true/size=3/trials=10/range=1,10

### lg

First parameters define unit xml and audio target.

### type: string

it will define Type of Unit which will be equation in this Unit.

### mode: string

it will define mode of Unit which can be add or subtract.

### presenter: boolean

The presenter will introduce the Unit if the value is true.

### range: List

A range number that will be Used in this Unit.

### trials: Int

Number of time that User will have trail or exams.

## OC_Library

### Example

library

### library

First parameters define unit xml and audio target.

## OC_ListeningComprehension

### Example

listeningcomprehension/storyid=lc4/annaintro=true/listentwice=true/quaudio=true
listeningcomprehension/storyid=lc2/annaintro=true/listentwice=true/quaudio=true

### listeningcomprehension

First parameters define unit xml and audio target.

### storyid: string

It define the id of the Story in this Unit.

### listentwice: Boolean

User can listen twice in this Unit.

### quaudio: boolean

If value true Unit will have the best audio quality in this Unit.

## OC_MakeSylWord

### Example


msaw/syllables=false/demo=true/picture=false/repeats=1/words=fc_n_آب,fc_n_آتَش,fc_n_آرد,fc_n_آفتاب,fc_n_آسمان

msaw/syllables=false/demo=true/picture=false/repeats=1/words=fc_n_بابا,fc_n_باد,fc_n_بَرگ,fc_n_باران,fc_n_بَرف,fc_n_بادبادَک,fc_n_بازی

### msaw

First parameters define unit xml and audio target.

### Syllables: boolean

Define the unit syllable depends on the value.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### picture: boolean

If the value is true Unit will use a picture.

### repeats: int

Number of times that Unit will be repeated.

### words: list

List of words that will be used in this Unit.

## OC_MakingPlurals

### Example


mp/group=5/demo=true/mode1=fc_chair,fc_chairs;fc_knife,fc_knives;fc_shoe,fc_shoes;fc_potato,fc_potatoes/mode2=fc_shoe,fc_shoes;fc_potato,fc_potatoes;fc_head,fc_heads;fc_village_2,fc_villages_2;fc_book,fc_books

### mp

First parameters define unit xml and audio target.

### group: Int

Defines what type of plurals are used in this unit.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### mode1: List

List of items that will be used ib this Unit.

### mode1: List

List of items that will be used ib this Unit.

## OC_Mgp

### Example


mgp/targetletter=is_آ/phaseb=fc_n_آب,fc_n_آتَش,fc_n_آرد,fc_n_آفتاب,fc_n_آسمان/phasec=is_ک,is_ب,is_د,is_س,is_گ,is_ر,is_پ,is_ف,is_ه,is_ظ,is_ی,is_و,is_چ,is_ت,is_ل

mgp/targetletter=is_ب/phaseb=fc_n_بابا,fc_n_باد,fc_n_بَرگ,fc_n_باران,fc_n_بَرف,fc_n_بادبادَک,fc_n_بازی/phasec=is_ک,is_ن,is_د,is_س,is_گ,is_ر,is_پ,is_ف,is_ه,is_ظ,is_ی,is_و,is_چ,is_ت,is_ل

### mgp

First parameters define unit xml and audio target.

### targetletter: String

Unit will focus on this word

### phaseb: list

List of words that will be read in the Unit.

### phasec: int

List of words that will be read in the Unit.

## OC_MissingNumberAudioRec

### Example

mnrec/group=1/presenter=true/example=true/feedback=true/presenterName=sama

### mnrec

First parameters define unit xml and audio target.

### group: int

It takes the value of 1, 2, 3 or 4, each of which specifies the group from which the numbers of the questions in the unit are taken.
The groups are as follows (each line is a question):

group 1:
1. 1 ,10 ,1
2. 10 ,20 ,1
3. 2 ,10 ,2
4. 10 ,20 ,2
5. 5 ,20 ,5
6. 10 ,1 ,1
7. 20 ,10 ,1
8. 10 ,2 ,2
9. 20 ,10 ,2
10. 20 ,5 ,5

group 2:
1. 1 ,15 ,1
2. 16 ,50 ,1
3. 10 ,50 ,10
4. 2 ,30 ,2
5. 5 ,50 ,5
6. 15 ,1 ,1
7. 50 ,16 ,1
8. 50 ,10 ,10
9. 30 ,2 ,2
10. 50 ,5 ,5

group 3:
1. 1 ,30 ,1
2. 30 ,100 ,1
3. 10 ,100 ,10
4. 2 ,30 ,2
5. 5 ,100 ,5
6. 100 ,30 ,1
7. 100 ,10 ,10
8. 30 ,2 ,2
9. 100 ,5 ,5
10. random(1, 4) ,20 ,5

group 4:
1. 1 ,20 ,1
2. 20 ,100 ,1
3. 10 ,100 ,10
4. 100 ,900 ,100
5. 2 ,40 ,2
6. 100 ,999 ,1
7. 40 ,2 ,2
8. 5 ,100 ,5
9. 990 ,100 ,10
10. random(1, 4) ,30 ,5

In each group, three numbers are written for each question, which indicates the range of numbers used in the question. The first number indicates the beginning of the range, the second number indicates the end of the range, and the third number indicates the increase and decrease between the numbers.

### presenter: boolean

The presenter will introduce the Unit if the value is true.

### example: boolean

The presenter will give a example on this Unit if the value is true.

### feedback: boolean

If the value is true the unit will provide feedback.

### presenterName: string

Define the presenter that will instruct and introduce the Unit.

## OC_MissingNumbers

### Example

missingnumbers/mode=drag/distractors=3/difficulty=easy/random=false/demo=false/min=0/max=10/questions=5/increment=-1

missingnumbers/mode=type/difficulty=easy/random=false/demo=false/min=0/max=10/questions=6/increment=1

### missingnumbers

First parameters define unit xml and audio target.

### mode: string

It defines the type of unit equations.

### difficulty: string

It can have values of easy or normal or hard which define the Unit difficulty.

### Random: boolean

It defines the randomness of numbers in a Unit.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### min: int

Minimum number that is used in the Unit.

### max: int

Maximum number that is used in the Unit.

### questions: int

Number of question that will be asked in this Unit.

### increment: integer

Difference between numbers in this Unit.

## OC_MoreAddSubtract_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreAddSubtract_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreAddSubtract_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreNumbers_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreNumbers_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreNumbers_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreNumbers_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreNumbers_S4s

### Example

event4/start=4s/presenterName=sam

### event4

First parameters define unit xml and audio target.

### start: string

This does nothing in these units!

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreNumbers_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreNumbers_S5e

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreNumbers_S5k

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_MoreNumbers_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Mwyh1

### Example

mwyh1/mode=3/demo=true/picture=false/words=fc_n_آب,fc_n_آتَش,fc_n_آرد,fc_n_آفتاب,fc_n_آسمان

### mwyh1

First parameters define unit xml and audio target.

### mode: int

It can have the int value and specify the type of unit equations.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### picture: boolean

If the value is true Unit will use a picture.

### words: list

List of words that will be used in this Unit.

## OC_NonWordAudioRec

### Example

nwrec/presenter=true/example=true/words=nw_kabe,nw_josa,nw_molu,nw_mbejo,nw_hogani,nw_jongele

### nwrec

First parameters define unit xml and audio target.

### mode: int

It can have the int value and specify the type of unit equations.

### presenter: boolean

The presenter will introduce the Unit if the value is true.

### example: boolean

The presenter will give a example on this Unit if the value is true.

### words: list

List of words that will be used in this Unit.

## OC_NumberAudioRec

### Example

nrec/presenter=false/example=true/targets=15,27,34,44,62,89

### nrec

First parameters define unit xml and audio target.

### presenter: boolean

The presenter will introduce the Unit if the value is true.

### example: boolean

The presenter will give a example on this Unit if the value is true.

### targets: list

List of Numbers that will be used in this Unit.

## OC_Numberlines_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numberlines_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numberlines_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numberlines_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numberlines_S4n

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numberlines_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numbers1To10_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numbers1To10_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numbers1To10_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numbers1To10_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numbers1To10_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numbers1To10_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Numbers1To10_S7

### Example

event7/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_OnsetAndRime

### Example


onsetandrime/demo=true/showpic=true/rime=ار/words=fc_n_اَنبار,fc_n_اَفزار,fc_n_اَنار,fc_n_مار,fc_n_قَطار,fc_n_حِصار

### onsetandrime

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### showpic : boolean

If the value is true it will show a picture.

### words: list

List of words ID that used in this Unit.

## OC_ParagraphAudioRec

### Example

prrec/mode=sentence/storyid=rc28/presenter=true/example=true/target=rc28
prrec/mode=sentence/storyid=rc29/presenter=true/example=true/target=rc29

### prrec

First parameters define unit xml and audio target.

### mode: string

It defines what type of mode the Unit will be.

### storyid: string

The id of the story that will be told to the user in this Unit.

### presenter: boolean

If the value is true the presenter will introduce the Unit.

### Example: boolean

If the value is true the presenter will make an example at the start of Unit.

## OC_Patterns_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Patterns_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Patterns_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Patterns_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Patterns_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Patterns_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

## OC_Patterns_S7

### Example

event7/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Pbn

### Example

pbn/presenter=true/feedback=true/phase1=6,4;2,7;1,5;5,9;10,7;9,6
pbn/presenter=true/feedback=true/phase1=6,4;2,7;1,5;5,9;10,7;9,6

### prrec

First parameters define unit xml and audio target.

### presenter: boolean

If the value is true the presenter will introduce the Unit.

### feedback: boolean

If the value is true the unit will provide feedback.

### phase1: list

List of numbers that will be used in the Unit.

## OC_PhraseMake

### Example

phmake/demo=false/phrases=ph1,ph2,ph3
phmake/demo=false/phrases=ph4,ph5,ph6

### phmake

First parameters define unit xml and audio target.

### presenter: boolean

If the value is true the presenter will introduce the Unit.

### feedback: boolean

If the value is true the unit will provide feedback.

### phase1: list

List of phrases or words that will be used in the Unit.

## OC_PhraseSentenceAudioRec

### Example

psrec/mode=phrase/presenter=true/example=true/targets=ph112,ph111,ph94,ph86
psrec/mode=sentence/presenter=true/example=true/targets=ph113,ph111,ph94,ph86

### psrec

First parameters define unit xml and audio target.

### mode: String

It will define mode of Unit that can be phrase or sentence.

### presenter: boolean

The presenter will introduce the Unit if the value is true.

### example: boolean

The presenter will give a example on this Unit if the value is true.

### targets: list

List of items that will be used in this Unit.

## OC_PhraseSentenceType

### Example


tps/type=1/mode=phrase/presenter=true/example=true/targets=ph107,ph123,ph110/keyboard=q,w,e,r,t,y,u,i,o,p;a,s,d,f,g,h,j,k,l;z,x,c,v,b,n,m;s_space/locked=q,x

tps/type=3/mode=sentence/presenter=false/example=false/targets=se107,se162,se189/keyboard=q,w,e,r,t,y,u,i,o,p;a,s,d,f,g,h,j,k,l;z,x,c,v,b,n,m;s_space,s_dot/locked=q,x

### tps

First parameters define unit xml and audio target.

### Type: Int

It will define type of Unit.

### mode: String

It will define mode of Unit that can be phrase or sentence.

### presenter: boolean

The presenter will introduce the Unit if the value is true.

### example: boolean

The presenter will give a example on this Unit if the value is true.

### targets: list

List of items that will be used in this Unit.

### keyboard: list

List of Words that will be used in this Unit.

## OC_PlayZoneTypewrite

### Example


typewrite/keyboard=ث,ق,ف,غ,ع,ه,خ,ح,ج,چ,گ,s_back;ش,س,ی,ب,ل,ا,آ,ت,ن,ک,s_enter;ظ,ط,ژ,ز,ر,ذ,د,پ,و,م,ص,ض;#1614,#1616,#1615,#1548,s_space,#46,#1567,#33

### typewrite

First parameters define unit xml and audio target.

### keyboard: list

List of words that will be used in the Unit.

## OC_PlayZoneVideo

### Example

OC-playzone

### OC-playzone

First parameters define unit xml and audio target.

## OC_PrepM1

### Example

prepm1/testmode=units

### prepm1

First parameters define unit xml and audio target.

### testmoode: string

Define the test mode that will be conducted in this Unit.

## OC_Puzzle

### Example

1. puzzle;js/format=puzzle9/showtext=initial/demo=true/preassembled=true/words=fc_n_آب,fc_n_آتَش,fc_n_آرد,fc_n_آفتاب/specials=عا,اُ,اِ,اَ,ای,او,عَ,عُ,عِ
2. puzzle;js/format=puzzle4/showtext=none/demo=false/preassembled=false/words=fc_n_بادکُنَک,fc_n_بادبادَک,fc_n_طَبل,fc_n_عَروسَک,fc_n_مِداد,fc_n_چِراغ_قُوه,fc_n_چادُر,fc_n_چَتر/specials=عا,اُ,اِ,اَ,ای,او,عَ,عُ,عِ
3. puzzle;js/format=puzzle9/showtext=word/demo=false/preassembled=false/words=fc_n_فُروشگاه,fc_n_آزمون,fc_n_دانِشگاه,fc_n_دَبِستان/specials=عا,اُ,اِ,اَ,ای,او,عَ,عُ,عِ

### puzzle;js

First parameters define unit xml and audio target.

### format: string

Defines how many pieces the puzzles will have. It can be `puzzle4` or `puzzle9`.

### showtext: string

Defines how to show text for the puzzles.

**If set to `word` then all elements in `words` list must have fc_syl files.**

### demo: boolean

If the value is true the presenter will introduce the Unit.

### preassembled: boolean

If true the puzzle will be pre-assembled.

### words: list

List of words ID that used in this Unit.

### specials: list

When `showtext` is set to `initial`, words starting with elements in the `specials` list will display that respective element.

## OC_Pws1

### Example

pws/images=false/demo=true/words=fc_n_آب,fc_n_آتَش,fc_n_آرد,fc_n_آفتاب,fc_n_آسمان

pws/images=false/demo=true/words=fc_n_بابا,fc_n_باد,fc_n_بَرگ,fc_n_باران,fc_n_بَرف,fc_n_بادبادَک,fc_n_بازیآموزِگار

### pws

First parameters define unit xml and audio target.

### images: boolean

Define that if images will be used in this Unit.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### words: list

List of words ID that used in this Unit.

## OC_Pws2

### Example


pws/pattern=true/demo=true/syllables=isyl_ha,isyl_he,isyl_hi,isyl_ho,isyl_hu;isyl_cha,isyl_che,isyl_chi,isyl_cho,isyl_chu

pws/pattern=true/demo=false/syllables=isyl_na,isyl_ne,isyl_ni,isyl_no,isyl_nu;isyl_ma,isyl_me,isyl_mi,isyl_mo,isyl_mu;isyl_ka,isyl_ke,isyl_ki,isyl_ko,isyl_ku

### pws

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### pattern: boolean

If 'true' additional event 'pattern' will be in the unit.

### Syllables: list

List of the Unit’s syllables.

## OC_Pws3

### Example

pws/location=end/pattern=true/demo=true/words=شه:  
fc_n_ریشه,fc_n_بیشه,fc_n_تیشه,fc_n_شیشه;از:
fc_n_سَرباز,fc_n_دِراز,fc_n_گُراز,fc_n_گاز
pws/location=end/pattern=true/demo=true/words=ان:
fc_n_مامان,fc_n_چَمِدان,fc_n_نَردِبان,fc_n_آویزان;ال:fc_n_بال,fc_n_حال,fc_n_خیال,fc_n_گودال

### pws

First parameters define unit xml and audio target.

### location: string

Location of item on screen on this Unit.

### pattern: boolean

If 'true' additional event 'pattern' will be in the unit.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### word: list

List of words that will be used in this Unit.

## OC_ReadingAudioRec

### Example

staud/page=0/presenter=true/example=true
staud/page=0/presenter=true/example=true

### staud

First parameters define unit xml and audio target.

### page: int

This int value defines the start page on this Unit.

### presenter: boolean

If the value is true when the presenter will introduce the Unit.

### Example: boolean

If the value is true the presenter will make an example at the start of Unit.

## OC_ReadingComprehension

### Example

readingcomprehension/storyid=rc28/annaintro=true/listentwice=false/quaudio=true
readingcomprehension/storyid=rc29/annaintro=true/listentwice=false/quaudio=true

### readingcomprehension

First parameters define unit xml and audio target.

### storyid: string

The id of the story that will be told to the user in this Unit.

### intro: boolean

If the value is true when the presenter will introduce the Unit.

### listentwice: boolean

If the value is true the user can listen twice if not just once.

### quaudio: boolean

If value true Unit will have the best audio quality in this Unit.

## OC_ReadingIRead

### Example

stird/page=0

### stird

First parameters define unit xml and audio target.

### page: int

This int value defines the start page on this Unit.

## OC_ReadingIReadForce

### Example

strdmetx/page=0/demo=none/intro=0

### strdmetx

First parameters define unit xml and audio target.

### page: int

This int value defines the start page on this Unit.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### intro: int

The presenter will introduce the Unit if the value is true.

## OC_ReadingReadToMe

### Example

strdmetx/page=0/demo=none/intro=0

### strdmetx

First parameters define unit xml and audio target.

### page: int

This int value defines the start page on this Unit.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### intro: int

The presenter will introduce the Unit if the value is true.

## OC_ReadingReadToMeNTx

### Example

strdme/page=0/cq=true/demo=false/arrowdemo=true

### strdme

First parameters define unit xml and audio target.

### page: int

This int value defines the start page on this Unit.

### cq: boolean

If true unit will be in question mode.

### arrowdemo: boolean

The presenter will introduce the Unit with an arrow if the value is true.

## OC_SectionIT

### Example

eventit/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Segblend

### Example


sb;sb_s1/mode=syl/onebutton=true/words=fc_brother,fc_monkey,fc_chicken,fc_firewood,fc_ten,fc_mum,fc_teeth,fc_i,fc_eight

sb;sb_s1/mode=syl/onebutton=true/words=fc_firewood,fc_ten,fc_chair,fc_monkey,fc_ship,fc_trees,fc_stones,fc_teeth,fc_people,fc_pearl

### sb,sb_s1

First parameters define unit xml and audio target.

### mode: string

Depending on the value It defends Unit mode .

### onebutton: boolean

Unit will have one Button on screen.

### word: list

List of words that will be used in this Unit.

## OC_Segblend3

### Example

segblend3;sbs3/mode=phoneme/showpic=true/words=fc_n_آرد,fc_n_داد,fc_n_مار,fc_n_مَرد
segblend3;sbs3/mode=phoneme/showpic=true/words=fc_n_باد,fc_n_مِداد,fc_n_آب,fc_n_بابا

### segblend3,sbs3

First parameters define unit xml and audio target.

### mode: string

Depending on the value It defends Unit mode .

### showpic: boolean

Unit will have a picture if the value is true.

### word: list

List of words that will be used in this Unit.

## OC_SentenceMake

### Example

phmake;sentmake/demo=false/intro=false/lrdemo=false/sentences=se1,se2,se3
phmake;sentmake/demo=false/intro=false/lrdemo=false/sentences=se4,se5,se6بابا

### phmake,sentmake

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### lrdemo: boolean

The presenter will remind the user to read the sentence in the Unit if the value is true.

### intro: boolean

The presenter will introduce the Unit if the value is true.

### sentences: list

List of words that will be used in this Unit.

## OC_SentenceRead

### Example

phrs;sentread/mode=caps/optdemo=false/intro=false/lrdemo=false/sentences=se1,se2,se3
phrs;sentread/mode=caps/optdemo=false/intro=false/lrdemo=false/sentences=se4,se5,se6بابا

### phrs,sentread

First parameters define unit xml and audio target.

### mode: string

Depending on the value It defends Unit mode .

### optdemo: boolean

If the value is true the presenter will introduce the optional demo for the Unit.

### intro: boolean

The presenter will introduce the Unit if the value is true.

### lrdemo: boolean

The presenter will remind the user to read the sentence in the Unit if the value is true.

### sentences: list

List of words that will be used in this Unit.

## OC_Shapes_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Shapes_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Shapes_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Shapes_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Shapes_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Shapes_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Shapes_S7

### Example

event7/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sharing_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sharing_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sharing_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sharing_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sharing_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sharing_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sm2

### Example


sm2/demo=true/demotype=a1/noscenes=8/words=fc_n_آفتاب,fc_n_لَپه,fc_n_اُردَک,fc_n_کُلاه,fc_n_قایِق,fc_n_گُربه,fc_n_لیوان,fc_n_کاپشَن,fc_n_سیب,fc_n_پَرده,fc_n_طاق,fc_n_بام,fc_n_جیب,fc_n_خواهَر,fc_n_فُروشَنده

### sm2

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### demotype: string

It will define type of demo that Unit will have depends on value.

### noscenes: int

The number of question taht will be ask from user in this Unit.

### word: list

List of words that will be used in this Unit.

## OC_Sm3a

### Example

sm3;sm3a/demo=true/words=fc_n_آب,fc_n_بادام_زَمینی,fc_n_پارچ;fc_n_آتَش,fc_n_تَخته_سیاه,fc_n_باران;fc_n_آرد,fc_n_باغِ_وَحش,fc_n_بازی;fc_n_آفتاب,fc_n_خَرگوش,fc_n_خَندان;fc_n_آسمان,fc_n_مِداد,fc_n_چادُر/specials=عا,اُ,اِ,اَ,ای,او,عَ,عُ,عِ

### sm3;sm3a

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### word: list

List of words that will be used in this Unit.

### specials: list

For words that starts with elements in the `specials` list that respective element will be displayed.
For other words, their first letter will be displayed.

## OC_Sm3b

### Example


sm3;sm3b/demo=true/words=fc_n_قو,fc_n_اُردَک,fc_n_ماهی;fc_n_قاشُق,fc_n_خیار,fc_n_سیب;fc_n_قِرمِز,fc_n_آبی,fc_n_سیاه;fc_n_قَلب,fc_n_گوش,fc_n_چَشم;fc_n_قارچ,fc_n_کَلَم,fc_n_پیاز;fc_n_قورباغه,fc_n_جوجه,fc_n_خارپُشت;fc_n_قایِق,fc_n_لَنگَر,fc_n_دَریا;fc_n_قَند,fc_n_اِستِکان,fc_n_چای;fc_n_قوطی,fc_n_طوطی,fc_n_خَرچَنگ

### sm3,sm3b

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### word: list

List of words that will be used in this Unit.

## OC_Sm3c

### Example


sm3;sm3c/demo=false/words=fc_n_آناناس,fc_n_بَرگ,fc_n_لِباس;fc_n_دَهان,fc_n_تِمساح,fc_n_کودَک;fc_n_غَذا,fc_n_پارچه,fc_n_گاو

### sm3,sm3c

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### word: list

List of words that will be used in this Unit.

## OC_Sorting_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sorting_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sorting_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sorting_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sorting_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sorting_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Sorting_S7

### Example

event7/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_SpeedyNumberlines

### Example

spnl/mode=1/ranges=12,28,6,12/presenter=true/example=true/count=5

### spnl

First parameters define unit xml and audio target.

### mode: int

Depending on the value It defends Unit mode .

### ranges: list

List of int values that will be used in Unit .

### presenter: boolean

If the value is true when the presenter will introduce the Unit.

### Example: boolean

If the value is true the presenter will make an example at the start of Unit.

### count: int

Define the number of equations that are used in this Unit.

## OC_Spell1

### Example

spelling;spl1/letteraudio=lettersound/demo=true/showpic=true/words=fc_n_آب;fc_n_آتَش;fc_n_آرد;fc_n_آفتاب;fc_n_آسمان

spelling;spl1/letteraudio=lettersound/demo=true/showpic=true/words=fc_n_بابا;fc_n_باد;fc_n_بَرگ;fc_n_باران;fc_n_بَرف;fc_n_بادبادَک;fc_n_بازی

### spelling,spl1

First parameters define unit xml and audio target.

### letteraudio: string

Always true on this app .

### demo: boolean

If the value is true the presenter will introduce the Unit.

### showpic: boolean

If the value is true when the Unit will have a picture.

### word: list

List of words that will be used in this Unit.

## OC_Spell2

### Example

spelling;spl2/letteraudio=none/demo=false/showpic=true/rademo=false/words=fc_n_باد;fc_n_بام;fc_n_آب;fc_n_بابا;fc_n_مِداد;fc_n_مامان

spelling;spl2/letteraudio=none/demo=false/showpic=true/rademo=false/words=fc_n_آرد;fc_n_داد;fc_n_مار;fc_n_بار;fc_n_مَرد;fc_n_دَرد

### spelling,spl2

First parameters define unit xml and audio target.

### letteraudio: string

Always true on this app .

### rademo: boolean

If the value is true the presenter will introduce the Unit.

### showpic: boolean

If the value is true when the Unit will have a picture.

### word: list

List of words that will be used in this Unit.

## OC_Spell3

### Example

spelling;spl3/letteraudio=none/demo=false/showpic=true/rademo=false/words=fc_n_آهو;fc_n_آغوش;fc_n_آبگیر;fc_n_آناناس

spelling;spl3/letteraudio=none/demo=false/showpic=true/rademo=false/words=fc_n_آجُر;fc_n_آشپَزی;fc_n_آشیانه;fc_n_آسمان

### spelling,spl3

First parameters define unit xml and audio target.

### letteraudio: string

Always true on this app .

### rademo: boolean

If the value is true the presenter will introduce the Unit.

### showpic: boolean

If the value is true when the Unit will have a picture.

### word: list

List of words that will be used in this Unit.

## OC_TalkingHead

### Example

1. th/demo=true/words=is_ش,is_آ,is_خ;is_س,is_ای,is_ب;is_پ,is_اَ,is_ن;is_ی,is_س,is_د;is_ر,is_ای,is_ف/answers=is_آ,is_ب,is_ن,is_د,is_ر/mouthVowels=a:َ,ﹷ,آ,ا,ﺎ;e:ِ,ﹻ;i:ی,ﻳ,ﯿ,ﯽ;o:ُ,ﹹ,و;u:
2. th/demo=true/words=is_م,is_خ,is_ض;is_س,is_ای,is_چ;is_ت,is_اَ,is_ق/answers=is_م,is_س,is_اَ/mouthVowels=a:َ,ﹷ,آ,ا,ﺎ;e:ِ,ﹻ;i:ی,ﻳ,ﯿ,ﯽ;o:ُ,ﹹ,و;u:

### th

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### word: list

List of words that will be used in this Unit.

### answers: list

List of words that will be the answer for this Unit.

### mouthVowels: map

The avatars mouth will moved based on `a,e,i,o,u` vowels.  
The `mouthVowels` maps letters to corresponding vowel sounds. When a `word` element contains one of these letters, the avatar's mouth will adjust accordingly.

## OC_Th2

### Example


th2/presenter=true/mode=word/showText=false/demo=true/sets=fc_n_آب,fc_n_آب,fc_n_آرد;fc_n_آب,fc_n_آش,fc_n_آب;fc_n_آتَش,fc_n_آتَش,fc_n_آرد;fc_n_آفتاب,fc_n_آسمان,fc_n_آفتاب;fc_n_آجیل,fc_n_آجیل,fc_n_آچار;fc_n_آهو,fc_n_آهو,fc_n_آبی;fc_n_آش,fc_n_آشیانه,fc_n_آش;fc_n_آرِزو,fc_n_آیِنه,fc_n_آرِزو

th2/presenter=true/mode=word/showText=false/demo=true/sets=fc_n_بابا,fc_n_باد,fc_n_بابا;fc_n_باد,fc_n_بَرگ,fc_n_باد;fc_n_باران,fc_n_بَهار,fc_n_باران;fc_n_باران,fc_n_بازی,fc_n_بازی;fc_n_بادبادَک,fc_n_بادکُنَک,fc_n_بادبادَک;fc_n_بَبر,fc_n_بَبر,fc_n_بُز;fc_n_بام,fc_n_بال,fc_n_بام;fc_n_بَرف,fc_n_بَرگ,fc_n_بَرف

### th2

First parameters define unit xml and audio target.

### presenter: boolean

If the value is true when the presenter will introduce the Unit.

### mode: int

Depending on the value It defends Unit mode.

### showtext: boolean

Showing the text if value is true.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### sets: list

List of words that will be used in this Unit.

## OC_Th7

### Example


th7/demo=true/words=nw_keli,nw_bube,nw_ifa;nw_luto,nw_mapa,nw_sine;nw_vili,nw_ulu,nw_waga;nw_rabe,nw_pitu,nw_oko;nw_kuvi,nw_leku,nw_josa;nw_gazu,nw_fipe,nw_hefa;nw_howe,nw_ario,nw_pitu/answers=nw_bube,nw_sine,nw_vili,nw_oko,nw_leku,nw_gazu,nw_pitu

th7/demo=false/words=nw_zolo,nw_zefu,nw_zami;nw_suko,nw_leku,nw_kine;nw_josa,nw_jami,nw_keyo;nw_laye,nw_leku,nw_liho;nw_molu,nw_mapa,nw_liho;nw_yenda,nw_ronza,nw_nziki;nw_ndise,nw_mwate,nw_ndanga/answers=nw_zolo,nw_leku,nw_keyo,nw_leku,nw_molu,nw_nziki,nw_ndise

### th7

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### words: list

List of words that will be used in this Unit.

## OC_Twrd1

### Example


twrd/demo=true/keyaudio=false/keyboard=q,w,e,r,t,y,u,i,o,p;a,s,d,f,g,h,j,k,l;z,x,c,v,b,n,m/locked=q,x

### twrd

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### keyboard: list

List of words that will be used in this Unit.

## OC_Twrd2

### Example


twrd/demo=false/keyaudio=false/image=true/words=fc_tree,fc_river,fc_person,fc_child/keyboard=q,w,e,r,t,y,u,i,o,p;a,s,d,f,g,h,j,k,l;z,x,c,v,b,n,m/locked=q,x

twrd/demo=false/keyaudio=false/image=true/words=fc_mosquito,fc_dog,fc_beak,fc_uncle/keyboard=q,w,e,r,t,y,u,i,o,p;a,s,d,f,g,h,j,k,l;z,x,c,v,b,n,m/locked=q,x

### twrd

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### image: boolean

If the value is true will use image on the Unit.

### words: list

List of words that will be used in this Unit.

### keyboard: list

List of keyboards that will be used in this Unit.

## OC_Twrd3

### Example


twrd/demo=false/keyaudio=false/image=true/words=fc_tree,fc_river,fc_person,fc_child/keyboard=q,w,e,r,t,y,u,i,o,p;a,s,d,f,g,h,j,k,l;z,x,c,v,b,n,m/locked=q,x

twrd/demo=false/keyaudio=false/image=true/words=fc_mosquito,fc_dog,fc_beak,fc_uncle/keyboard=q,w,e,r,t,y,u,i,o,p;a,s,d,f,g,h,j,k,l;z,x,c,v,b,n,m/locked=q,x

### twrd

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### image: boolean

If the value is true will use image on the Unit.

### words: list

List of words that will be used in this Unit.

### keyboard: list

List of keyboards that will be used in this Unit.

## OC_Twrd4

### Example


twrd/demo=false/keyaudio=false/image=true/words=fc_tree,fc_river,fc_person,fc_child/keyboard=q,w,e,r,t,y,u,i,o,p;a,s,d,f,g,h,j,k,l;z,x,c,v,b,n,m/locked=q,x

twrd/demo=false/keyaudio=false/image=true/words=fc_mosquito,fc_dog,fc_beak,fc_uncle/keyboard=q,w,e,r,t,y,u,i,o,p;a,s,d,f,g,h,j,k,l;z,x,c,v,b,n,m/locked=q,x

### twrd

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### image: boolean

If the value is true will use image on the Unit.

### words: list

List of words that will be used in this Unit.

### keyboard: list

List of keyboards that will be used in this Unit.

## OC_VideoPlayback

### Example

menu/playlist=playlist_fa

### event7

First parameters define unit xml and audio target.

### playlist: String

The playlist to be shown in this Unit.

## OC_VideoPlaybackStudy

### Example

vps/(null)/video=tablet_care_fa
vps/video=tablet_care_fa

### vps

First parameters define unit xml and audio target.

### video: String

The target video that will be played in this Unit.

## OC_Where_S1

### Example

event1/presenterName=sam

### event1

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Where_S2

### Example

event2/presenterName=sam

### event2

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Where_S3

### Example

event3/presenterName=sam

### event3

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Where_S4

### Example

event4/presenterName=sam

### event4

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Where_S5

### Example

event5/presenterName=sam

### event5

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Where_S6

### Example

event6/presenterName=sam

### event6

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Where_S7

### Example

event7/presenterName=sam

### event7

First parameters define unit xml and audio target.

### presenterName: String

Define the presenter that will instruct and introduce the Unit.

## OC_Wm1

### Example


wm1/demo=true/words=fc_n_آب,fc_n_آرد,fc_n_باد;fc_n_بابا,fc_n_داد,fc_n_مِداد;fc_n_بار,fc_n_مار,fc_n_مَرد;fc_n_دام,fc_n_دُم,fc_n_داس

wm1/demo=true/words=fc_n_باد,fc_n_داد,fc_n_مَرد;fc_n_داس,fc_n_بار,fc_n_مار;fc_n_مَن,fc_n_ما,fc_n_دَر;fc_n_دُم,fc_n_آن,fc_n_آب;fc_n_نَم,fc_n_کَم,fc_n_نام;fc_n_بام,fc_n_آب,fc_n_دام;fc_n_اَسب,fc_n_سَرد,fc_n_مَرد;fc_n_دَر,fc_n_سَر,fc_n_دَرس;fc_n_دَرس,fc_n_بَند,fc_n_سَبَد;fc_n_تاس,fc_n_اَبر,fc_n_بَبر;fc_n_سَبَد,fc_n_ماست,fc_n_دَست;fc_n_دوست,fc_n_مادَر,fc_n_بَرادَر

### wm1

First parameters define unit xml and audio target.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### words: list

List of words that will be used in this Unit.

## OC_WordAudioRec

### Example


wrec/mode=letter/presenter=true/Example=true/words=fc_n_آب,is_آ;fc_n_آتَش,is_آ;fc_n_آرد,is_آ;fc_n_آفتاب,is_آ;fc_n_آسمان,is_آ

wrec/mode=letter/presenter=true/Example=true/words=fc_n_بابا,is_ب;fc_n_باد,is_ب;fc_n_بَرگ,is_ب;fc_n_باران,is_ب;fc_n_بَرف,is_ب;fc_n_بادبادَک,is_ب;fc_n_بازی,is_ب

### wrec

First parameters define unit xml and audio target.

### presenter: boolean

If the value is true when the presenter will introduce the Unit.

### mode: int

Depending on the value It defends Unit mode .

### Example: boolean

If the value is true the presenter will make an example at the start of Unit.

### words: list

List of words that will be used in this Unit.

## OC_WordProblems

### Example

wp/presenter=true/questions=1,1;1,2;1,3;1,4;1,5
wp/presenter=true/questions=1,2;2,2;1,3;2,3;1,4;2,4

### wp

First parameters define unit xml and audio target.

### presenter: boolean

If the value is true when the presenter will introduce the Unit.

### questions: list

List of number that will be ask in this Unit.

## OC_WordVideoRec

### Example


wordvideorec/demo=true/presenter=true/words=fc_n_مَن,fc_n_ما,fc_n_آن,fc_n_آب,fc_n_دَر,fc_n_دُم,fc_n_نَم,fc_n_کَم

wordvideorec/demo=true/presenter=true/words=fc_n_باد,fc_n_داد,fc_n_مَرد,fc_n_دَرد,fc_n_بار,fc_n_مار

### wordvideorec

First parameters define unit xml and audio target.

### presenter: boolean

If the value is true when the presenter will introduce the Unit.

### demo: boolean

If the value is true the presenter will introduce the Unit.

### words: list

List of words that will be used in this Unit.
