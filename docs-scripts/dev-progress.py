# Saeid Farahi
# Generates a report showing our progress in localizing the app
import os
import xml.etree.ElementTree as ET

dir = '../src/app/src/main/content/masterlists/community_fa/'


def get_version_code():
    root = ET.parse(os.path.join(dir, 'units-fa.xml')).getroot()
    return root.get('token')


def get_targets(filename):
    root = ET.parse(os.path.join(dir, filename)).getroot()
    targets = []
    for level in root:
        for unit in level:
            targets.append(unit.attrib['target'])
    return set(targets)


def get_units_count(filename):
    root = ET.parse(os.path.join(dir, filename)).getroot()
    res = 0
    for level in root:
        for unit in level:
            res = res + 1
    return res


def get_target_units(filename, target):
    root = ET.parse(os.path.join(dir, filename)).getroot()
    units = []
    for level in root:
        for unit in level:
            if unit.attrib['target'] == target:
                units.append(unit)
    return units

def create(f, versionCode):
    # english targets
    en_targets = get_targets('units-en.xml')
    en_units_count = get_units_count('units-en.xml')
    # farsi targets
    fa_targets = get_targets('units-fa.xml')
    fa_units_count = get_units_count('units-fa.xml')
    # targets in english but not in farsi
    en_targets_not_in_fa = en_targets.difference(fa_targets)
    fa_targets_not_in_en = fa_targets.difference(en_targets)
    en_targets_percentage = round(
        100 * len(en_targets) / max(len(en_targets), len(fa_targets)), 2)
    fa_targets_percentage = round(
        100 * len(fa_targets) / max(len(en_targets), len(fa_targets)), 2)
    f.write('<h1>SavadD - Progress Report for Version: {}</h1>'.format(versionCode))
    f.write('<table><tbody>')
    f.write('<tr><th></th><th>English</th><th>Persian</th></tr>')
    f.write('<tr><th>{}</th><td>{} ({}%)</td><td>{} ({}%)</td></tr>'
            .format('Targets', len(en_targets), en_targets_percentage, len(fa_targets), fa_targets_percentage))
    f.write('<tr><th>{}</th><td>{}</td><td>{}</td></tr>'.format('Exclusive Targets',
                                                                len(en_targets_not_in_fa), len(fa_targets_not_in_en)))
    f.write('<tr><th>{}</th><td>{}</td><td>{}</td></tr>'.format('Units Count',
                                                                en_units_count, fa_units_count))
    f.write('</tbody></table>')


    f.write('<h2>English exclusive targets</h2>')
    if len(en_targets_not_in_fa) > 0:
        f.write('<table><tbody>')
        f.write('<tr><th>Target</th><th>Number of Units</th></tr>')
        total_units_count = 0
        for t in en_targets_not_in_fa:
            units_count = len(get_target_units("units-en.xml", t))
            total_units_count = total_units_count + units_count
            f.write('<tr><td>{}</td><td>{}</td>'.format(t, units_count))
        f.write('<tr><th>{}</th><th>{}</th>'.format('Total', total_units_count))
        f.write('</tbody></table>')
    else:
        f.write('<h4>No exclusive targets for English</h4>')

    
    f.write('<h2>Persian exclusive targets</h2>')
    if len(fa_targets_not_in_en) > 0:
        f.write('<table><tbody>')
        f.write('<tr><th>Target</th><th>Number of Units</th></tr>')
        total_units_count = 0
        for t in fa_targets_not_in_en:
            units_count = len(get_target_units("units-fa.xml", t))
            total_units_count = total_units_count + units_count
            f.write('<tr><td>{}</td><td>{}</td>'.format(t, units_count))
        f.write('<tr><th>{}</th><th>{}</th>'.format('Total', total_units_count))
        f.write('</tbody></table>')
    else:
        f.write('<h4>No exclusive targets for Persian</h4>')


def main():

    versionCode = get_version_code()

    path = './report-v{}.html'.format(versionCode)
    if os.path.exists(path):
        os.remove(path)
    f = open(path, 'a', encoding='utf8')
    f.write('<html><head></head><body>')
    create(f, versionCode)
    f.write('</body></html>')
    f.close()


if __name__ == '__main__':
    main()
