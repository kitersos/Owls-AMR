"""Adapt the pinned runtime to reuse user-selected ISO descriptors."""
import hashlib
import struct


def patch_runtime(original):
    assert hashlib.sha256(original).hexdigest() == '27aee8b3900c7be7350203c5440bc18b7cef211ce83ca2e3f80e269666f4cbb2'
    assert original[:6] == b'\x7fELF\x02\x01'
    data = bytearray(original)
    offset = struct.unpack_from('<Q', data, 40)[0]
    size, count, names_index = struct.unpack_from('<HHH', data, 58)
    sections = [struct.unpack_from('<IIQQQQIIQQ', data, offset + i * size) for i in range(count)]
    names = sections[names_index]
    labels = data[names[4]:names[4] + names[5]]
    dynamic = next(s for s in sections if labels[s[0]:].split(b'\0', 1)[0] == b'.dynstr')
    start, length = dynamic[4:6]
    strings = bytes(data[start:start + length])
    for before, after in [(b'__open_2\0', b'kr_open2\0'), (b'liblog.so\0', b'libiso.so\0')]:
        assert len(before) == len(after) and strings.count(before) == 1
        strings = strings.replace(before, after)
    data[start:start + length] = strings
    assert len(data) == len(original)
    return bytes(data)
