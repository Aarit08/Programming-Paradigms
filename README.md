# Programming-Paradigms

# Hospital Intake Assistant

A Java 17 / Swing desktop starter project for hospital front-desk intake. It includes a conversational symptom intake assistant (Groq API optional), three editable form templates, and a locally generated PDF intake report.

## Run

1. Install Java 17 and Maven.
2. From this directory run `mvn package`.
3. Run `java -jar target/hospital-intake-assistant-1.0.0.jar`.

To enable Groq, copy `.env.example` to `.env` and set `GROQ_API_KEY` there, or set it in the environment. The local `.env` file is ignored by Git. Optionally set `GROQ_MODEL` (default: `openai/gpt-oss-120b`). Without a key, the chatbot uses a small local intake-question flow so the rest of the application remains usable.

## Safety and privacy

This is an intake and documentation aid, not a diagnostic or treatment tool. It reminds users to seek immediate human help for emergency symptoms. The PDF is saved only to a location the user chooses. Review the generated summary and forms before adding them to a medical record. This starter has no authentication, encryption at rest, audit trail, or EHR integration; add those safeguards and have clinicians review the workflow before any real patient deployment. Do not use real patient information in an unapproved environment.
