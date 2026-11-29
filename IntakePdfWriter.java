package org.fridayhospital.service;

import org.fridayhospital.model.IntakeSession;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Writes a simple paginated, searchable PDF using the built-in Helvetica font. */
public class IntakePdfWriter {
    public void write(Path path, IntakeSession session, String patientName, String age, String contact) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("HOSPITAL INTAKE REPORT"); lines.add("For clinician review - not a diagnosis or treatment recommendation"); lines.add("");
        lines.add("Patient name: " + blank(patientName)); lines.add("Age / date of birth: " + blank(age)); lines.add("Contact: " + blank(contact)); lines.add("Session started: " + session.getStartedAt()); lines.add("");
        lines.add("CONVERSATION"); lines.add("------------------------------------------------------------");
        String transcript = session.transcript().isBlank() ? "No chat messages recorded." : session.transcript();
        for (String paragraph : transcript.split("\n", -1)) {
            if (paragraph.isBlank()) { lines.add(""); continue; }
            String remaining = paragraph;
            while (remaining.length() > 88) { int split = remaining.lastIndexOf(' ', 88); if (split < 20) split = 88; lines.add(remaining.substring(0, split)); remaining = remaining.substring(split).stripLeading(); }
            lines.add(remaining);
        }
        lines.add(""); lines.add("NOTICE: This report records user-provided information for intake. A qualified clinician must assess the patient.");
        emit(path, lines);
    }
    public void writeForm(Path path, String title, Map<String,String> values) throws IOException {
        List<String> lines=new ArrayList<>(List.of("HOSPITAL FORM - "+title.toUpperCase(Locale.ROOT), "Complete with hospital staff. Review all information before signing.", ""));
        for(var entry:values.entrySet()){lines.add(entry.getKey()+":");String value=entry.getValue();if(value==null||value.isBlank())lines.add("____________________________________________________________");else lines.add(value);lines.add("");}
        lines.add("Patient / guardian signature: ______________________________");lines.add("Date and time: ____________________   Staff witness: ____________________");
        emit(path,lines);
    }
    private void emit(Path path, List<String> lines) throws IOException {
        List<List<String>> pages = new ArrayList<>(); for (int i=0;i<lines.size();i+=48) pages.add(lines.subList(i, Math.min(i+48, lines.size())));
        int n=2+pages.size()*2; String[] obj=new String[n+1]; obj[1]="<< /Type /Catalog /Pages 2 0 R >>";
        StringBuilder kids=new StringBuilder(); for(int p=0;p<pages.size();p++) kids.append(3+p*2).append(" 0 R ");
        obj[2]="<< /Type /Pages /Kids ["+kids+"] /Count "+pages.size()+" >>";
        for(int p=0;p<pages.size();p++){
            int pageId=3+p*2, contentId=pageId+1; StringBuilder stream=new StringBuilder("BT\n/F1 10 Tf\n48 790 Td\n14 TL\n");
            for(String line:pages.get(p)) stream.append('(').append(pdfEscape(ascii(line))).append(") Tj\nT*\n");
            stream.append("ET\n"); byte[] bytes=stream.toString().getBytes(StandardCharsets.US_ASCII);
            obj[pageId]="<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 842] /Resources << /Font << /F1 << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> >> >> /Contents "+contentId+" 0 R >>";
            obj[contentId]="<< /Length "+bytes.length+" >>\nstream\n"+stream+"endstream";
        }
        ByteArrayOutputStream out=new ByteArrayOutputStream(); List<Long> offsets=new ArrayList<>(); write(out,"%PDF-1.4\n%PDF\n");
        for(int i=1;i<obj.length;i++){offsets.add((long)out.size());write(out,i+" 0 obj\n"+obj[i]+"\nendobj\n");}
        long xref=out.size();write(out,"xref\n0 "+obj.length+"\n0000000000 65535 f \n");for(long off:offsets)write(out,String.format(Locale.ROOT,"%010d 00000 n \n",off));write(out,"trailer\n<< /Size "+obj.length+" /Root 1 0 R >>\nstartxref\n"+xref+"\n%%EOF\n");
        Files.write(path,out.toByteArray());
    }
    private static String blank(String s){return s==null||s.isBlank()?"Not provided":s.strip();}
    private static String ascii(String s){StringBuilder b=new StringBuilder();for(char c:s.toCharArray())b.append(c>=32&&c<=126?c:'?');return b.toString();}
    private static String pdfEscape(String s){return s.replace("\\","\\\\").replace("(","\\(").replace(")","\\)");}
    private static void write(OutputStream out,String value)throws IOException{out.write(value.getBytes(StandardCharsets.US_ASCII));}
}
