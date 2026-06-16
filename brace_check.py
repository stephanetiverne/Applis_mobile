from pathlib import Path
path = Path('app/src/main/java/com/example/mobilefront/MainActivity.kt')
text = path.read_text(encoding='utf-8')
stack = []
for i, ch in enumerate(text, 1):
    if ch in '{}()':
        stack.append((i, ch))
print('total braces:', len(stack))
# print first 20
print(stack[:20])
# count open vs close
opens = sum(1 for _, c in stack if c in '({')
closes = sum(1 for _, c in stack if c in ')}')
print('opens', opens, 'closes', closes)
# show possible mismatches with simple scanning by type
def match(o, c):
    return (o=='(' and c==')') or (o=='{' and c=='}')

parse_stack = []
errors = []
for pos, ch in stack:
    if ch in '({':
        parse_stack.append((pos, ch))
    else:
        if not parse_stack:
            errors.append((pos, ch, 'unmatched close'))
        else:
            last_pos, last_ch = parse_stack[-1]
            if match(last_ch, ch):
                parse_stack.pop()
            else:
                errors.append((pos, ch, f'mismatch, expected {"}" if last_ch=="{" else ")"} after {last_ch} at {last_pos}'))
                parse_stack.pop()
print('remaining opens', parse_stack[:10])
print('errors', errors[:10])
# print lines around errors
if errors:
    print('error lines:')
    lines = text.splitlines()
    for pos, ch, msg in errors:
        line = 1 + text[:pos].count('\n')
        print(line, pos, ch, msg)
