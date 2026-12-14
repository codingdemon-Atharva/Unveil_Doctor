package com.example.unveildoctor.domain.model

enum class ConsentCategory(val id: String, val displayName: String, val description: String) {
    BASIC_INFO("basic_info", "Basic patient information", "Name, age, gender, contact details"),
    CONDITIONS("conditions", "Medical conditions and health issues", "Current diagnosed medical conditions"),
    MEDICAL_HISTORY("medical_history", "Medical history", "Past surgical and clinical history"),
    MEDICATIONS("medications", "Medications", "Active prescriptions and OTC drugs"),
    ALLERGIES("allergies", "Allergies", "Drug, food, and environmental allergies"),
    HEALTH_RECORDS("health_records", "Health records and reports", "Lab results, imaging, and clinical reports"),
    JOURNAL_ENTRIES("journal_entries", "Patient journal entries", "Self-reported daily journal notes"),
    PREVIOUS_CONSULTATIONS("previous_consultations", "Previous consultation information", "Notes from past doctor visits")
}
