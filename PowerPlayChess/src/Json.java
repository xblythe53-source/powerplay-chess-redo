import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Very small JSON reader/writer (maps, lists, strings, ints, booleans, null)
public class Json
{
    public static String write(Object value)
    {
        StringBuilder sb = new StringBuilder();
        writeValue(sb, value, 0);
        return sb.toString();
    }

    private static void pad(StringBuilder sb, int indent)
    {
        for (int i = 0; i < indent; i++)
        {
            sb.append("  ");
        }
    }

    private static void writeString(StringBuilder sb, String s)
    {
        sb.append('"');
        for (char c : s.toCharArray())
        {
            if (c == '"' || c == '\\')
            {
                sb.append('\\');
            }
            sb.append(c);
        }
        sb.append('"');
    }

    private static void writeValue(StringBuilder sb, Object v, int indent)
    {
        if (v == null)
        {
            sb.append("null");
        }
        else if (v instanceof String)
        {
            writeString(sb, (String) v);
        }
        else if (v instanceof Number || v instanceof Boolean)
        {
            sb.append(v);
        }
        else if (v instanceof Map)
        {
            Map<?, ?> map = (Map<?, ?>) v;
            if (map.isEmpty())
            {
                sb.append("{}");
                return;
            }
            sb.append("{\n");
            int i = 0;
            for (Map.Entry<?, ?> e : map.entrySet())
            {
                pad(sb, indent + 1);
                writeString(sb, String.valueOf(e.getKey()));
                sb.append(": ");
                writeValue(sb, e.getValue(), indent + 1);
                i++;
                sb.append(i < map.size() ? ",\n" : "\n");
            }
            pad(sb, indent);
            sb.append("}");
        }
        else if (v instanceof List)
        {
            List<?> list = (List<?>) v;
            boolean simple = true;
            for (Object o : list)
            {
                if (o instanceof Map || o instanceof List)
                {
                    simple = false;
                }
            }
            if (list.isEmpty())
            {
                sb.append("[]");
            }
            else if (simple)
            {
                sb.append("[");
                for (int i = 0; i < list.size(); i++)
                {
                    if (i > 0)
                    {
                        sb.append(", ");
                    }
                    writeValue(sb, list.get(i), indent);
                }
                sb.append("]");
            }
            else
            {
                sb.append("[\n");
                for (int i = 0; i < list.size(); i++)
                {
                    pad(sb, indent + 1);
                    writeValue(sb, list.get(i), indent + 1);
                    sb.append(i < list.size() - 1 ? ",\n" : "\n");
                }
                pad(sb, indent);
                sb.append("]");
            }
        }
        else
        {
            throw new IllegalArgumentException("Can't write " + v.getClass());
        }
    }

    private final String text;
    private int pos;

    private Json(String text)
    {
        this.text = text;
    }

    public static Object parse(String text)
    {
        return new Json(text).readValue();
    }

    private void skipSpaces()
    {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos)))
        {
            pos++;
        }
    }

    private Object readValue()
    {
        skipSpaces();
        char c = text.charAt(pos);
        if (c == '{')
        {
            return readObject();
        }
        if (c == '[')
        {
            return readArray();
        }
        if (c == '"')
        {
            return readString();
        }
        if (text.startsWith("true", pos))
        {
            pos += 4;
            return Boolean.TRUE;
        }
        if (text.startsWith("false", pos))
        {
            pos += 5;
            return Boolean.FALSE;
        }
        if (text.startsWith("null", pos))
        {
            pos += 4;
            return null;
        }
        int start = pos;
        while (pos < text.length() && "-0123456789".indexOf(text.charAt(pos)) >= 0)
        {
            pos++;
        }
        return Integer.valueOf(text.substring(start, pos));
    }

    private Map<String, Object> readObject()
    {
        Map<String, Object> map = new LinkedHashMap<>();
        pos++;
        skipSpaces();
        if (text.charAt(pos) == '}')
        {
            pos++;
            return map;
        }
        while (true)
        {
            skipSpaces();
            String key = readString();
            skipSpaces();
            pos++; // the colon
            map.put(key, readValue());
            skipSpaces();
            char c = text.charAt(pos++);
            if (c == '}')
            {
                return map;
            }
        }
    }

    private List<Object> readArray()
    {
        List<Object> list = new ArrayList<>();
        pos++;
        skipSpaces();
        if (text.charAt(pos) == ']')
        {
            pos++;
            return list;
        }
        while (true)
        {
            list.add(readValue());
            skipSpaces();
            char c = text.charAt(pos++);
            if (c == ']')
            {
                return list;
            }
        }
    }

    private String readString()
    {
        StringBuilder sb = new StringBuilder();
        pos++;
        while (text.charAt(pos) != '"')
        {
            char c = text.charAt(pos++);
            if (c == '\\')
            {
                c = text.charAt(pos++);
            }
            sb.append(c);
        }
        pos++;
        return sb.toString();
    }
}
