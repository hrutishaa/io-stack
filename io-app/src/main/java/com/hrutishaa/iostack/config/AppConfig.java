package com.hrutishaa.iostack.config;

import com.hrutishaa.iostack.hardware.Camera;
import com.hrutishaa.iostack.hardware.Display;
import com.hrutishaa.iostack.hardware.InMemoryDisplay;
import com.hrutishaa.iostack.hardware.Microphone;
import com.hrutishaa.iostack.hardware.PassthroughSpeechRecognizer;
import com.hrutishaa.iostack.hardware.SpeechRecognizer;
import com.hrutishaa.iostack.hardware.StubCamera;
import com.hrutishaa.iostack.hardware.StubMicrophone;
import com.hrutishaa.iostack.ocr.OcrEngine;
import com.hrutishaa.iostack.ocr.StubOcrEngine;
import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(IoProperties.class)
public class AppConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    Microphone microphone(Clock clock) {
        return new StubMicrophone(clock);
    }

    @Bean
    SpeechRecognizer speechRecognizer() {
        return new PassthroughSpeechRecognizer();
    }

    @Bean
    Camera camera(Clock clock) {
        return new StubCamera(clock);
    }

    @Bean
    Display display() {
        return new InMemoryDisplay();
    }

    @Bean
    OcrEngine ocrEngine() {
        return new StubOcrEngine();
    }
}
