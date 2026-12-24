import os
import re

root = 'D:/kajal_Work_Space/WorkingProjects/microtek/app/src/main'
xml_path = os.path.join(root, 'res/layout/activity_lithium_edit.xml')
lithium_java_path = os.path.join(root, 'java/com/csplmrepair/microtek/ui/service/complaints/pending/lithium/LithiumEdit.java')

with open(xml_path, encoding='utf-8') as f:
    xml_content = f.read()
    xml_lines = xml_content.splitlines()

# Read all java / kt files in project
code_files = []
for r, dirs, files in os.walk(root):
    for file in files:
        if file.endswith(('.java', '.kt')):
            code_files.append(os.path.join(r, file))

all_code = ""
for cf in code_files:
    if 'build' in cf:
        continue
    with open(cf, encoding='utf-8', errors='ignore') as f:
        all_code += " " + f.read()

def to_camel(s):
    components = s.split('_')
    return components[0] + ''.join(x.title() for x in components[1:])

entries = []
for idx, line in enumerate(xml_lines):
    if 'android:id="@+id/' in line:
        id_val = line.split('android:id="@+id/')[1].split('"')[0]
        tag = ""
        for j in range(idx, max(-1, idx-10), -1):
            l = xml_lines[j].strip()
            if l.startswith('<'):
                tag = l.split()[0].replace('<', '')
                break

        c_val = to_camel(id_val)

        # Check usages
        used_in_code_verbatim = bool(re.search(r'\b' + re.escape(id_val) + r'\b', all_code))
        used_in_code_camel = bool(re.search(r'\b' + re.escape(c_val) + r'\b', all_code))

        # Check constraint usages in XML
        constraint_count = xml_content.count('@id/' + id_val) + xml_content.count('@+id/' + id_val) - 1 # subtract the definition itself

        entries.append({
            'line': idx + 1,
            'tag': tag,
            'id': id_val,
            'camel': c_val,
            'used_code_verbatim': used_in_code_verbatim,
            'used_code_camel': used_in_code_camel,
            'constraint_refs': constraint_count
        })

print(f"Total android:id: {len(entries)}")
truly_unused = [e for e in entries if not e['used_code_verbatim'] and not e['used_code_camel'] and e['constraint_refs'] == 0]
print(f"Truly unused (not in code, not in constraints): {len(truly_unused)}")
print("\nTruly unused list:")
for e in truly_unused:
    print(f"Line {e['line']:4d} | Tag: {e['tag']:25s} | ID: {e['id']}")
