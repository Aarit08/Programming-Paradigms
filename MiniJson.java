package org.fridayhospital.service;

import java.util.*;

/** Small JSON encoder/parser for the single Groq chat-completions endpoint. */
final class MiniJson {
    private MiniJson() {}
    static String quote(String value) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : value.toCharArray()) switch (c) {
            case '"' -> b.append("\\\""); case '\\' -> b.append("\\\\"); case '\n' -> b.append("\\n");
            case '\r' -> b.append("\\r"); case '\t' -> b.append("\\t");
            default -> { if (c < 32) b.append(String.format("\\u%04x", (int)c)); else b.append(c); }
        }
        return b.append('"').toString();
    }
    static Object parse(String s) { return new Parser(s).value(); }
    private static final class Parser {
        final String s; int i; Parser(String s) { this.s=s; }
        Object value() { ws(); if (i>=s.length()) throw new IllegalArgumentException("Empty JSON"); char c=s.charAt(i);
            if(c=='{') return object(); if(c=='[') return array(); if(c=='"') return string();
            if(s.startsWith("true",i)){i+=4;return true;} if(s.startsWith("false",i)){i+=5;return false;} if(s.startsWith("null",i)){i+=4;return null;}
            int start=i; while(i<s.length() && "-+0123456789.eE".indexOf(s.charAt(i))>=0)i++; return Double.valueOf(s.substring(start,i)); }
        Map<String,Object> object(){i++; Map<String,Object> m=new LinkedHashMap<>(); ws(); if(take('}'))return m; do{ws();String k=string();ws();need(':');m.put(k,value());ws();if(take('}'))return m;need(',');}while(true);}
        List<Object> array(){i++;List<Object>a=new ArrayList<>();ws();if(take(']'))return a;do{a.add(value());ws();if(take(']'))return a;need(',');}while(true);}
        String string(){need('"');StringBuilder b=new StringBuilder();while(i<s.length()){char c=s.charAt(i++);if(c=='"')return b.toString();if(c=='\\'){char e=s.charAt(i++);switch(e){case '"','\\','/'->b.append(e);case 'b'->b.append('\b');case 'f'->b.append('\f');case 'n'->b.append('\n');case 'r'->b.append('\r');case 't'->b.append('\t');case 'u'->{b.append((char)Integer.parseInt(s.substring(i,i+4),16));i+=4;}default->throw new IllegalArgumentException("Bad escape");}}else b.append(c);}throw new IllegalArgumentException("Unclosed string");}
        void ws(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;} boolean take(char c){if(i<s.length()&&s.charAt(i)==c){i++;return true;}return false;}void need(char c){if(!take(c))throw new IllegalArgumentException("Expected "+c);}
    }
}
