package com.hrutishaa.iostack.core;

public final class Confidence {

    private Confidence() {
    }

    public static double check(Double value, double fallback) {
        double confidence = value == null ? fallback : value;
        if (Double.isNaN(confidence) || confidence < 0.0 || confidence > 1.0) {
            throw new BadRequestException("confidence must be between 0 and 1");
        }
        return confidence;
    }
}
