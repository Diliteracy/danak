# Saeid Farahi
# Regenerates Ids for units.xml tags
import os
import xml.etree.ElementTree as ET


def main():
    dir = '../src/app/src/main/content/masterlists/community_fa/'
    root = ET.parse(os.path.join(dir, 'units-fa.xml')).getroot()
    new_root = ET.Element('content')
    new_root.set('token', root.get('token'));
    week_counter = 1
    for level in root:
        # create new level
        newLevel = ET.Element('level')
        newLevel.set('id', level.get('id'))
        # units
        daycounter = 1
        counter = 1
        reset = 15
        for unit in level:
            oldid = unit.get('id')
            newid = str(week_counter) + '.' + str(daycounter) + '.' + str(counter) + '.' + '.'.join(oldid.split('.')[1:])
            if counter == reset:
                daycounter += 1
                counter = 1
            else:
                counter += 1
            new_unit = ET.Element('unit')
            new_unit.attrib.update(unit.attrib)
            new_unit.set('id', newid)
            # add to unit
            newLevel.append(new_unit)
        week_counter += 1
        new_root.append(newLevel)
    path = os.path.join(dir, 'units.xml')
    if os.path.exists(path):
        os.remove(path)
    f = open(path, 'a', encoding='utf8')
    f.write('<?xml version="1.0" encoding="UTF-8"?>')
    f.write(str(ET.tostring(new_root, encoding='utf-8', method='xml').decode()))
    f.close()


if __name__ == '__main__':
    main()
