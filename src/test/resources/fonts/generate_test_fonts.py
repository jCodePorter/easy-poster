import os
import struct
import time

D = os.path.dirname(os.path.abspath(__file__))
os.makedirs(D, exist_ok=True)

ASCII_PATTERNS = {
    'A': ["01110", "10001", "10001", "11111", "10001", "10001", "10001"],
    'B': ["11110", "10001", "10001", "11110", "10001", "10001", "11110"],
    'C': ["01111", "10000", "10000", "10000", "10000", "10000", "01111"],
    'D': ["11110", "10001", "10001", "10001", "10001", "10001", "11110"],
    'E': ["11111", "10000", "10000", "11110", "10000", "10000", "11111"],
    'F': ["11111", "10000", "10000", "11110", "10000", "10000", "10000"],
    'G': ["01111", "10000", "10000", "10111", "10001", "10001", "01111"],
    'H': ["10001", "10001", "10001", "11111", "10001", "10001", "10001"],
    'I': ["11111", "00100", "00100", "00100", "00100", "00100", "11111"],
    'J': ["00111", "00010", "00010", "00010", "00010", "10010", "01100"],
    'K': ["10001", "10010", "10100", "11000", "10100", "10010", "10001"],
    'L': ["10000", "10000", "10000", "10000", "10000", "10000", "11111"],
    'M': ["10001", "11011", "10101", "10101", "10001", "10001", "10001"],
    'N': ["10001", "11001", "10101", "10011", "10001", "10001", "10001"],
    'O': ["01110", "10001", "10001", "10001", "10001", "10001", "01110"],
    'P': ["11110", "10001", "10001", "11110", "10000", "10000", "10000"],
    'Q': ["01110", "10001", "10001", "10001", "10101", "10010", "01101"],
    'R': ["11110", "10001", "10001", "11110", "10100", "10010", "10001"],
    'S': ["01111", "10000", "10000", "01110", "00001", "00001", "11110"],
    'T': ["11111", "00100", "00100", "00100", "00100", "00100", "00100"],
    'U': ["10001", "10001", "10001", "10001", "10001", "10001", "01110"],
    'V': ["10001", "10001", "10001", "10001", "10001", "01010", "00100"],
    'W': ["10001", "10001", "10001", "10101", "10101", "11011", "10001"],
    'X': ["10001", "10001", "01010", "00100", "01010", "10001", "10001"],
    'Y': ["10001", "10001", "01010", "00100", "00100", "00100", "00100"],
    'Z': ["11111", "00001", "00010", "00100", "01000", "10000", "11111"],
    '0': ["01110", "10001", "10011", "10101", "11001", "10001", "01110"],
    '1': ["00100", "01100", "00100", "00100", "00100", "00100", "01110"],
    '2': ["01110", "10001", "00001", "00010", "00100", "01000", "11111"],
    '3': ["11110", "00001", "00001", "01110", "00001", "00001", "11110"],
    '4': ["00010", "00110", "01010", "10010", "11111", "00010", "00010"],
    '5': ["11111", "10000", "11110", "00001", "00001", "10001", "01110"],
    '6': ["01110", "10000", "10000", "11110", "10001", "10001", "01110"],
    '7': ["11111", "00001", "00010", "00100", "01000", "01000", "01000"],
    '8': ["01110", "10001", "10001", "01110", "10001", "10001", "01110"],
    '9': ["01110", "10001", "10001", "01111", "00001", "00001", "01110"],
    '-': ["00000", "00000", "00000", "11111", "00000", "00000", "00000"],
    '.': ["00000", "00000", "00000", "00000", "00000", "01100", "01100"],
    '!': ["00100", "00100", "00100", "00100", "00100", "00000", "00100"],
    '?': ["01110", "10001", "00001", "00010", "00100", "00000", "00100"],
    ':': ["00000", "01100", "01100", "00000", "01100", "01100", "00000"],
    '/': ["00001", "00010", "00010", "00100", "01000", "01000", "10000"],
}


def rect(x0, y0, x1, y1):
    if x1 > x0 and y1 > y0:
        return [(x0, y0), (x0, y1), (x1, y1), (x1, y0)]
    return None


def pattern_rects(pattern, x0, top, cell_w, cell_h, thickness_w, thickness_h):
    rects = []
    for r, row in enumerate(pattern):
        for c, ch in enumerate(row):
            if ch == '1':
                x = x0 + c * cell_w
                y_top = top - r * cell_h
                re = rect(x, y_top - thickness_h, x + thickness_w, y_top)
                if re:
                    rects.append(re)
    return rects


def ascii_rects(ch, variant):
    base = ch.upper() if ch.isalpha() else ch
    pattern = ASCII_PATTERNS.get(base)
    if pattern is None:
        pattern = ["11111", "10001", "10101", "10001", "10101", "10001", "11111"]
    if variant == 0:
        rects = pattern_rects(pattern, 100, 740, 80, 90, 70, 80)
    else:
        # block variant uses thicker cells shifted down and adds a bottom bar
        rects = pattern_rects(pattern, 70, 700, 90, 92, 85, 84)
        bar = rect(60, 60, 520, 130)
        if bar:
            rects.append(bar)
    return rects


def handcrafted_char(ch):
    rs = []

    def add(x0, y0, x1, y1):
        re = rect(x0, y0, x1, y1)
        if re:
            rs.append(re)

    if ch == '字':
        add(440, 720, 560, 850)
        add(130, 640, 870, 720)
        add(130, 560, 220, 640)
        add(780, 560, 870, 640)
        add(250, 500, 750, 570)
        add(460, 180, 560, 500)
        add(200, 340, 800, 410)
        add(460, 120, 660, 190)
    elif ch == '体':
        add(220, 520, 320, 820)
        add(250, 180, 340, 700)
        add(470, 640, 880, 710)
        add(630, 180, 720, 820)
        add(450, 430, 900, 500)
        add(470, 180, 570, 310)
        add(560, 300, 660, 400)
        add(790, 300, 890, 400)
        add(750, 180, 850, 310)
    elif ch == '测':
        add(100, 650, 190, 740)
        add(90, 440, 180, 530)
        add(100, 220, 190, 310)
        add(310, 650, 610, 720)
        add(310, 360, 390, 720)
        add(530, 360, 610, 720)
        add(310, 300, 610, 370)
        add(410, 480, 490, 560)
        add(690, 260, 760, 720)
        add(810, 420, 880, 720)
    elif ch == '试':
        add(130, 650, 220, 740)
        add(140, 450, 230, 650)
        add(260, 620, 880, 690)
        add(520, 260, 610, 770)
        add(330, 230, 520, 300)
        add(380, 300, 460, 470)
        add(320, 410, 530, 470)
        add(760, 720, 850, 830)
        add(840, 480, 900, 760)
    elif ch == '中':
        add(160, 500, 840, 580)
        add(160, 310, 250, 580)
        add(750, 310, 840, 580)
        add(160, 310, 840, 390)
        add(450, 110, 550, 830)
    elif ch == '文':
        add(440, 740, 560, 850)
        add(180, 630, 820, 710)
        add(320, 430, 430, 560)
        add(250, 290, 360, 430)
        add(180, 160, 290, 290)
        add(570, 430, 680, 560)
        add(650, 290, 760, 430)
        add(720, 160, 830, 290)
    elif ch == '回':
        add(140, 650, 860, 730)
        add(140, 110, 860, 190)
        add(140, 110, 230, 730)
        add(770, 110, 860, 730)
        add(320, 470, 680, 540)
        add(320, 290, 680, 360)
        add(320, 290, 400, 540)
        add(600, 290, 680, 540)
    elif ch == '退':
        add(420, 690, 800, 760)
        add(720, 430, 800, 690)
        add(420, 430, 500, 690)
        add(500, 550, 720, 610)
        add(500, 330, 570, 550)
        add(630, 330, 700, 550)
        add(170, 720, 260, 820)
        add(150, 210, 850, 280)
        add(150, 120, 240, 280)
        add(720, 140, 850, 210)
    elif ch == '图':
        add(140, 650, 860, 730)
        add(140, 110, 860, 190)
        add(140, 110, 230, 730)
        add(770, 110, 860, 730)
        add(370, 570, 630, 630)
        add(330, 400, 430, 520)
        add(570, 400, 670, 520)
        add(420, 320, 580, 390)
        add(260, 230, 740, 300)
    elif ch == '标':
        add(130, 620, 460, 690)
        add(250, 180, 340, 800)
        add(150, 420, 430, 480)
        add(160, 220, 260, 380)
        add(370, 240, 450, 380)
        add(520, 650, 880, 720)
        add(480, 500, 920, 570)
        add(660, 180, 740, 500)
        add(500, 180, 590, 320)
        add(810, 180, 900, 320)
    elif ch == '题':
        add(150, 690, 480, 750)
        add(150, 560, 480, 630)
        add(150, 500, 230, 750)
        add(410, 500, 480, 750)
        add(150, 360, 480, 430)
        add(280, 200, 370, 360)
        add(130, 150, 500, 220)
        add(530, 660, 880, 730)
        add(530, 520, 610, 730)
        add(530, 480, 880, 550)
        add(530, 330, 610, 480)
        add(800, 330, 880, 480)
        add(530, 330, 880, 400)
        add(660, 120, 750, 330)
        add(650, 130, 850, 200)
    else:
        return None
    return rs


def cjk_rects(ch, variant):
    if variant == 0:
        rs = handcrafted_char(ch)
        if rs is not None:
            return rs
        # deterministic frame pattern for other CJK characters
        cp = ord(ch)
        rs = []
        frames = [
            (120, 700, 880, 770), (120, 150, 880, 220),
            (120, 150, 210, 770), (790, 150, 880, 770)
        ]
        for f in frames:
            re = rect(*f)
            if re:
                rs.append(re)
        # bit pattern inside 3x3 grid
        for i in range(9):
            if (cp >> i) & 1:
                col = i % 3
                row = i // 3
                x0 = 280 + col * 180
                y1 = 640 - row * 160
                re = rect(x0, y1 - 100, x0 + 120, y1)
                if re:
                    rs.append(re)
        return rs
    else:
        # block variant: thick outer border and center bar/diagonal-ish blocks
        cp = ord(ch)
        rs = []
        bars = [
            (80, 740, 920, 830), (80, 100, 920, 190),
            (80, 100, 190, 830), (810, 100, 920, 830),
        ]
        for b in bars:
            re = rect(*b)
            if re:
                rs.append(re)
        if cp % 3 == 0:
            re = rect(300, 300, 700, 620)
            if re:
                rs.append(re)
        elif cp % 3 == 1:
            re = rect(250, 300, 420, 630)
            if re:
                rs.append(re)
            re = rect(580, 300, 750, 630)
            if re:
                rs.append(re)
        else:
            re = rect(250, 560, 750, 680)
            if re:
                rs.append(re)
            re = rect(430, 280, 570, 680)
            if re:
                rs.append(re)
        return rs


CJK_CHARS = "字体测试回退图表标题中文加载成功"


def build_font(filename, family, ps_name, variant, fixed_pitch):
    glyphs = []  # (advance, rects)

    # glyph 0: .notdef
    notdef = [
        rect(100, 0, 200, 700), rect(800, 0, 900, 700),
        rect(100, 600, 900, 700), rect(100, 0, 900, 100)
    ]
    glyphs.append((600, notdef))

    # glyph 1: space
    glyphs.append((300, []))

    cmap_entries = {32: 1}
    next_gid = 2
    for code in range(33, 127):
        ch = chr(code)
        rects = ascii_rects(ch, variant)
        advance = 620 if variant == 0 else 680
        glyphs.append((advance, rects))
        cmap_entries[code] = next_gid
        next_gid += 1

    for ch in CJK_CHARS:
        rects = cjk_rects(ch, variant)
        advance = 1000 if variant == 0 else 1100
        glyphs.append((advance, rects))
        cmap_entries[ord(ch)] = next_gid
        next_gid += 1

    # Build glyf and loca
    glyf = bytearray()
    loca = []
    max_points = 0
    max_contours = 0
    xmin_all = 0
    ymin_all = -250
    xmax_all = 1000
    ymax_all = 850
    for advance, rects in glyphs:
        loca.append(len(glyf))
        max_contours = max(max_contours, len(rects))
        pts_all = []
        end_pts = []
        for contour in rects:
            for p in contour:
                pts_all.append(p)
            end_pts.append(len(pts_all) - 1)
        max_points = max(max_points, len(pts_all))
        if not rects:
            # empty glyph: write no data (offset equal)
            continue
        xs = [p[0] for p in pts_all]
        ys = [p[1] for p in pts_all]
        xmin, xmax = min(xs), max(xs)
        ymin, ymax = min(ys), max(ys)
        data = bytearray()
        data += struct.pack('>hhhhh', len(rects), xmin, ymin, xmax, ymax)
        for ep in end_pts:
            data += struct.pack('>H', ep)
        data += struct.pack('>H', 0)  # instruction length
        data += bytes([0x01] * len(pts_all))
        prev_x = 0
        for x in xs:
            data += struct.pack('>h', x - prev_x)
            prev_x = x
        prev_y = 0
        for y in ys:
            data += struct.pack('>h', y - prev_y)
            prev_y = y
        glyf += data
        while len(glyf) % 4 != 0:
            glyf.append(0)
    loca.append(len(glyf))
    # pad final glyf to 4
    while len(glyf) % 4 != 0:
        glyf.append(0)

    # hmtx
    hmtx = bytearray()
    advance_max = 0
    for advance, rects in glyphs:
        advance_max = max(advance_max, advance)
        lsb = 0
        if rects:
            lsb = min(p[0] for c in rects for p in c)
        hmtx += struct.pack('>Hh', advance, lsb)

    num_glyphs = len(glyphs)

    # cmap format 4
    codes = sorted(cmap_entries.keys())
    segments = []
    for code in codes:
        segments.append((code, code, cmap_entries[code]))
    segments.append((0xFFFF, 0xFFFF, 0))
    seg_count = len(segments)
    seg_count_x2 = seg_count * 2
    entry_selector = 0
    search_range = 2
    while search_range * 2 <= seg_count_x2:
        search_range *= 2
        entry_selector += 1
    range_shift = seg_count_x2 - search_range
    end_codes = b''.join(struct.pack('>H', s[1]) for s in segments)
    start_codes = b''.join(struct.pack('>H', s[0]) for s in segments)
    id_deltas = bytearray()
    for s in segments:
        if s[0] == 0xFFFF:
            delta = 1
        else:
            delta = (s[2] - s[0]) & 0xFFFF
        id_deltas += struct.pack('>H', delta)
    id_range_offsets = b''.join(struct.pack('>H', 0) for _ in segments)
    subtable = struct.pack('>HHHHHHH', 4, 0, 0, seg_count_x2, search_range, entry_selector,
                           range_shift) + end_codes + struct.pack('>H', 0) + start_codes + bytes(id_deltas) + id_range_offsets
    subtable = bytearray(subtable)
    struct.pack_into('>H', subtable, 2, len(subtable))
    cmap = struct.pack('>HHHHI', 0, 1, 3, 1, 12) + bytes(subtable)

    # name table
    names = [
        (1, family),
        (2, "Regular"),
        (3, family.replace(' ', '') + "-Regular-1.0"),
        (4, family + " Regular"),
        (5, "Version 1.0"),
        (6, ps_name),
    ]
    records = []
    strings = bytearray()
    for name_id, value in names:
        encoded = value.encode('utf-16-be')
        records.append((3, 1, 0x0409, name_id, len(encoded), len(strings)))
        strings += encoded
    record_bytes = b''.join(struct.pack('>HHHHHH', *r) for r in records)
    name_table = struct.pack('>HHH', 0, len(records), 6 + len(record_bytes)) + record_bytes + bytes(strings)

    # post
    post = struct.pack('>IihhIIIII', 0x00030000, 0, -100, 50,
                       1 if fixed_pitch else 0, 0, 0, 0, 0)

    # OS/2 version 3 (96 bytes)
    os2 = bytearray()
    os2 += struct.pack('>H', 3)
    os2 += struct.pack('>h', 500)  # xAvgCharWidth
    os2 += struct.pack('>H', 400)  # usWeightClass
    os2 += struct.pack('>H', 5)    # usWidthClass
    os2 += struct.pack('>H', 0)    # fsType
    os2 += struct.pack('>hhhh', 650, 600, 0, 75)
    os2 += struct.pack('>hhhh', 650, 600, 0, 350)
    os2 += struct.pack('>hh', 50, 300)
    os2 += struct.pack('>h', 0)
    os2 += bytes(10)  # panose
    os2 += struct.pack('>IIII', 1, 0, 0, 0)
    os2 += b'EASY'
    os2 += struct.pack('>HHH', 0x40, 0x20, 0x9F00)  # fsSelection, first, last
    os2 += struct.pack('>hhh', 850, -250, 0)
    os2 += struct.pack('>HH', 850, 250)
    os2 += struct.pack('>II', 1, 0)
    os2 += struct.pack('>hhHHH', 500, 700, 0, 32, 1)
    assert len(os2) == 96, len(os2)

    # head (with placeholder checksum adjustment)
    now = int(time.time()) + 2082844800
    head = bytearray()
    head += struct.pack('>IIIIHHQqhhhhHHhhh', 0x00010000, 0x00010000, 0, 0x5F0F3CF5,
                        0x0003, 1000, now, now, xmin_all, ymin_all, xmax_all, ymax_all,
                        0, 8, 2, 0, 0)
    # The above struct count: need exactly 54 bytes
    assert len(head) == 54, len(head)

    # hhea 36 bytes
    hhea = struct.pack('>IhhhHhhhhhhhhhhhH', 0x00010000, 850, -250, 0, advance_max,
                       0, 0, xmax_all, 1, 0, 0, 0, 0, 0, 0, 0, num_glyphs)
    assert len(hhea) == 36, len(hhea)

    # maxp 32 bytes
    maxp = struct.pack('>IHHHHHHHHHHHHHH', 0x00010000, num_glyphs, max_points, max_contours,
                       0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0)
    assert len(maxp) == 32, len(maxp)

    # loca short
    loca_table = bytearray()
    for off in loca:
        assert off % 2 == 0
        loca_table += struct.pack('>H', off // 2)

    tables = {
        b'OS/2': bytes(os2),
        b'cmap': cmap,
        b'glyf': bytes(glyf),
        b'head': bytes(head),
        b'hhea': hhea,
        b'hmtx': bytes(hmtx),
        b'loca': bytes(loca_table),
        b'maxp': maxp,
        b'name': name_table,
        b'post': post,
    }

    def checksum(data):
        padded = data + b'\0' * ((4 - len(data) % 4) % 4)
        total = 0
        for i in range(0, len(padded), 4):
            total = (total + struct.unpack('>I', padded[i:i + 4])[0]) & 0xFFFFFFFF
        return total

    tags = sorted(tables.keys())
    num_tables = len(tags)
    pow2 = 1
    entry_sel = 0
    while pow2 * 2 <= num_tables:
        pow2 *= 2
        entry_sel += 1
    search_range = pow2 * 16
    range_shift = num_tables * 16 - search_range
    header = struct.pack('>IHHHH', 0x00010000, num_tables, search_range, entry_sel, range_shift)
    offset = 12 + num_tables * 16
    directory = bytearray()
    body = bytearray()
    for tag in tags:
        data = tables[tag]
        while offset % 4 != 0:
            body.append(0)
            offset += 1
        directory += struct.pack('>4sIII', tag, checksum(data), offset, len(data))
        body += data
        offset += len(data)
    while offset % 4 != 0:
        body.append(0)
        offset += 1
    font = bytearray(header + directory + body)

    # checksum adjustment
    total = checksum(bytes(font))
    adjustment = (0xB1B0AFBA - total) & 0xFFFFFFFF
    head_offset = None
    off = 12
    for tag in tags:
        if tag == b'head':
            head_offset = struct.unpack('>I', font[off + 8:off + 12])[0]
            break
        off += 16
    assert head_offset is not None
    struct.pack_into('>I', font, head_offset + 8, adjustment)

    out_path = os.path.join(D, filename)
    with open(out_path, 'wb') as f:
        f.write(font)
    print(out_path, len(font), 'glyphs', num_glyphs, 'maxPoints', max_points, 'maxContours', max_contours)


build_font("EasyPosterTestSans.ttf", "EasyPoster Test Sans", "EasyPosterTestSans-Regular", 0, False)
build_font("EasyPosterTestBlock.ttf", "EasyPoster Test Block", "EasyPosterTestBlock-Regular", 1, True)
