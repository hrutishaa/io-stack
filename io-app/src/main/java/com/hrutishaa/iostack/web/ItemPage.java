package com.hrutishaa.iostack.web;

import java.util.List;

public record ItemPage<T>(String sessionId, List<T> items) {
}
