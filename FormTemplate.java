package org.fridayhospital.model;

import java.util.List;

public record FormTemplate(String title, String description, List<String> fields) {
    public static List<FormTemplate> standardTemplates() {
        return List.of(
            new FormTemplate("Patient admission", "Basic registration and responsible contact", List.of("Patient full name", "Date of birth / age", "Address", "Phone number", "Emergency contact and relationship", "Primary care provider", "Admission date and time", "Reason for visit")),
            new FormTemplate("Medical history", "Relevant health background for clinician review", List.of("Current concern", "Known conditions", "Current medicines and doses", "Allergies and reactions", "Past surgeries / hospital stays", "Family medical history", "Pregnancy status (if relevant)", "Additional notes")),
            new FormTemplate("Consent and acknowledgement", "General acknowledgement template; obtain hospital legal review", List.of("Patient name", "Procedure / service discussed", "Questions raised", "Interpreter required and language", "Acknowledgement notes", "Patient / guardian name", "Relationship to patient"))
        );
    }
}
