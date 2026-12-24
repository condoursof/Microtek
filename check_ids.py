import os
import re

root = 'D:/kajal_Work_Space/WorkingProjects/microtek/app/src/main'
xml_path = os.path.join(root, 'res/layout/activity_lithium_edit.xml')
lithium_java_path = os.path.join(root, 'java/com/csplmrepair/microtek/ui/service/complaints/pending/lithium/LithiumEdit.java')

with open(xml_path, encoding='utf-8') as f:
    xml_content = f.read()

with open(lithium_java_path, encoding='utf-8') as f:
    lithium_java = f.read()

ids = []
for line in xml_content.splitlines():
    if '@+id/' in line:
        parts = line.split('@+id/')[1].split('"')[0]
        ids.append(parts)

def to_camel(s):
    components = s.split('_')
    return components[0] + ''.join(x.title() for x in components[1:])

# Read all java / kt files to check for R.id.<id> references specifically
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

unused_details = []

for idx, i in enumerate(ids):
    c = to_camel(i)
    # Is it used in LithiumEdit via binding.<camelCase> or findViewById(R.id.<i>)?
    used_in_binding = bool(re.search(r'binding\.' + re.escape(c) + r'\b', lithium_java))
    used_in_findview = bool(re.search(r'R\.id\.' + re.escape(i) + r'\b', all_code))

    # Check if used in activity_lithium_edit.xml constraints (appears as @id/<i> or @+id/<i> in layout_... attributes)
    # A view definition has android:id="@+id/<i>"
    # An XML constraint reference looks like "@id/<i>" or "@+id/<i>" outside the view definition
    constraint_refs = re.findall(r'layout_[a-zA-Z0-9_]+=["\']@\+?id/' + re.escape(i) + r'["\']', xml_content)

    is_used = used_in_binding or used_in_findview or len(constraint_refs) > 0

    if not is_used:
        unused_details.append((i, c, used_in_binding, used_in_findview, len(constraint_refs)))

print(f"Total IDs in XML: {len(ids)}")
print(f"Unused IDs count: {len(unused_details)}")
print("Unused IDs:")
for item in unused_details:
    print(f"  ID: {item[0]} (camel: {item[1]})")
