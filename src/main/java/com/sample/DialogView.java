package com.sample;

import java.util.List;
import java.util.Map;

public interface DialogView {
    // Each button returns the original fact created in DRL.
    void question(String text, Map<String, Object> options);

    void result(List<String> items);

    void message(String text);
}
