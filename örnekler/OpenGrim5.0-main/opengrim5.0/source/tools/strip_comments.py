import os


def strip_java_comments(text: str) -> str:
    out = []
    i = 0
    n = len(text)
    state = 'normal'
    while i < n:
        c = text[i]
        if state == 'normal':
            if text.startswith('//', i):
                i += 2
                while i < n and text[i] not in '\r\n':
                    i += 1
                continue
            if text.startswith('/*', i):
                i += 2
                out.append(' ')
                while i < n and not text.startswith('*/', i):
                    if text[i] == '\n':
                        out.append('\n')
                    elif text[i] == '\r':
                        out.append('\r')
                    i += 1
                if i < n:
                    i += 2
                continue
            if text.startswith('"""', i):
                state = 'textblock'
                out.append('"""')
                i += 3
                continue
            if c == '"':
                state = 'string'
                out.append(c)
                i += 1
                continue
            if c == "'":
                state = 'char'
                out.append(c)
                i += 1
                continue
            out.append(c)
            i += 1
            continue

        if state == 'string':
            out.append(c)
            if c == '\\' and i + 1 < n:
                out.append(text[i + 1])
                i += 2
                continue
            if c == '"':
                state = 'normal'
            i += 1
            continue

        if state == 'char':
            out.append(c)
            if c == '\\' and i + 1 < n:
                out.append(text[i + 1])
                i += 2
                continue
            if c == "'":
                state = 'normal'
            i += 1
            continue

        if state == 'textblock':
            if text.startswith('"""', i):
                out.append('"""')
                i += 3
                state = 'normal'
                continue
            out.append(c)
            i += 1
            continue

    return ''.join(out)


source = r'C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source'
changed = 0
removed = 0
for base in (os.path.join(source, 'src'), os.path.join(source, 'evidence'), os.path.join(source, 'tools')):
    for dirpath, _, filenames in os.walk(base):
        for filename in filenames:
            if not filename.endswith('.java'):
                continue
            path = os.path.join(dirpath, filename)
            before = open(path, encoding='utf-8', errors='replace').read()
            after = strip_java_comments(before)
            if after != before:
                open(path, 'w', encoding='utf-8', newline='').write(after)
                changed += 1
                removed += len(before.splitlines()) - len(after.splitlines())
print('java_files_changed', changed, 'line_delta', removed)
