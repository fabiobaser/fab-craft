package dev.fabmods.build;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** A minimal reader and writer for Minecraft's NBT format, for build tasks that have no Minecraft classes. */
public final class Nbt {
    public static final byte END = 0, BYTE = 1, SHORT = 2, INT = 3, LONG = 4, FLOAT = 5, DOUBLE = 6,
            BYTE_ARRAY = 7, STRING = 8, LIST = 9, COMPOUND = 10, INT_ARRAY = 11, LONG_ARRAY = 12;

    /** A tag with its type. Compounds hold a {@code Map<String, Tag>}, lists a {@link ListValue}. */
    public record Tag(byte type, Object value) {
        @SuppressWarnings("unchecked")
        public Map<String, Tag> compound() {
            return type == COMPOUND ? (Map<String, Tag>) value : Map.of();
        }

        public Tag get(String key) {
            return compound().get(key);
        }

        public String string() {
            return type == STRING ? (String) value : null;
        }
    }

    public record ListValue(byte elementType, List<Tag> elements) {
    }

    /** The root tag of a file, its name, and whether the file was compressed. */
    public record Root(String name, Tag tag, boolean compressed) {
    }

    private Nbt() {
    }

    public static Root read(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        boolean compressed = bytes.length > 1 && (bytes[0] & 0xff) == 0x1f && (bytes[1] & 0xff) == 0x8b;
        InputStream in = new ByteArrayInputStream(bytes);
        if (compressed) {
            in = new GZIPInputStream(in);
        }
        try (DataInputStream data = new DataInputStream(new BufferedInputStream(in))) {
            byte type = data.readByte();
            String name = data.readUTF();
            return new Root(name, readPayload(data, type), compressed);
        }
    }

    public static void write(Path file, Root root) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        OutputStream out = root.compressed() ? new GZIPOutputStream(bytes) : bytes;
        try (DataOutputStream data = new DataOutputStream(out)) {
            data.writeByte(root.tag().type());
            data.writeUTF(root.name());
            writePayload(data, root.tag());
        }
        Files.createDirectories(file.getParent());
        Files.write(file, bytes.toByteArray());
    }

    /** A copy of the tag in which every string is replaced by what {@code change} returns for it. */
    public static Tag mapStrings(Tag tag, UnaryOperator<String> change) {
        return switch (tag.type()) {
            case STRING -> new Tag(STRING, change.apply(tag.string()));
            case COMPOUND -> {
                Map<String, Tag> copy = new LinkedHashMap<>();
                tag.compound().forEach((key, value) -> copy.put(key, mapStrings(value, change)));
                yield new Tag(COMPOUND, copy);
            }
            case LIST -> {
                ListValue list = (ListValue) tag.value();
                List<Tag> copy = new ArrayList<>();
                list.elements().forEach(element -> copy.add(mapStrings(element, change)));
                yield new Tag(LIST, new ListValue(list.elementType(), copy));
            }
            default -> tag;
        };
    }

    private static Tag readPayload(DataInput in, byte type) throws IOException {
        Object value = switch (type) {
            case BYTE -> in.readByte();
            case SHORT -> in.readShort();
            case INT -> in.readInt();
            case LONG -> in.readLong();
            case FLOAT -> in.readFloat();
            case DOUBLE -> in.readDouble();
            case BYTE_ARRAY -> {
                byte[] array = new byte[in.readInt()];
                in.readFully(array);
                yield array;
            }
            case STRING -> in.readUTF();
            case LIST -> {
                byte elementType = in.readByte();
                int size = in.readInt();
                List<Tag> elements = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    elements.add(readPayload(in, elementType));
                }
                yield new ListValue(elementType, elements);
            }
            case COMPOUND -> {
                Map<String, Tag> entries = new LinkedHashMap<>();
                byte entryType;
                while ((entryType = in.readByte()) != END) {
                    String key = in.readUTF();
                    entries.put(key, readPayload(in, entryType));
                }
                yield entries;
            }
            case INT_ARRAY -> {
                int[] array = new int[in.readInt()];
                for (int i = 0; i < array.length; i++) {
                    array[i] = in.readInt();
                }
                yield array;
            }
            case LONG_ARRAY -> {
                long[] array = new long[in.readInt()];
                for (int i = 0; i < array.length; i++) {
                    array[i] = in.readLong();
                }
                yield array;
            }
            default -> throw new IOException("Unknown NBT tag type " + type);
        };
        return new Tag(type, value);
    }

    private static void writePayload(DataOutput out, Tag tag) throws IOException {
        switch (tag.type()) {
            case BYTE -> out.writeByte((Byte) tag.value());
            case SHORT -> out.writeShort((Short) tag.value());
            case INT -> out.writeInt((Integer) tag.value());
            case LONG -> out.writeLong((Long) tag.value());
            case FLOAT -> out.writeFloat((Float) tag.value());
            case DOUBLE -> out.writeDouble((Double) tag.value());
            case BYTE_ARRAY -> {
                byte[] array = (byte[]) tag.value();
                out.writeInt(array.length);
                out.write(array);
            }
            case STRING -> out.writeUTF(tag.string());
            case LIST -> {
                ListValue list = (ListValue) tag.value();
                out.writeByte(list.elements().isEmpty() && list.elementType() == END ? END : list.elementType());
                out.writeInt(list.elements().size());
                for (Tag element : list.elements()) {
                    writePayload(out, element);
                }
            }
            case COMPOUND -> {
                for (Map.Entry<String, Tag> entry : tag.compound().entrySet()) {
                    out.writeByte(entry.getValue().type());
                    out.writeUTF(entry.getKey());
                    writePayload(out, entry.getValue());
                }
                out.writeByte(END);
            }
            case INT_ARRAY -> {
                int[] array = (int[]) tag.value();
                out.writeInt(array.length);
                for (int value : array) {
                    out.writeInt(value);
                }
            }
            case LONG_ARRAY -> {
                long[] array = (long[]) tag.value();
                out.writeInt(array.length);
                for (long value : array) {
                    out.writeLong(value);
                }
            }
            default -> throw new IOException("Unknown NBT tag type " + tag.type());
        }
    }
}
