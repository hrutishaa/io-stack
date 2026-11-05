package com.hrutishaa.iostack.ocr;

public record OcrDraft(String sessionId, String text, String label, String engine, Double confidence) {
}
