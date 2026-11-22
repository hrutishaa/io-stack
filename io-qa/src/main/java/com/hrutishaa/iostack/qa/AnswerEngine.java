package com.hrutishaa.iostack.qa;

import com.hrutishaa.iostack.context.MemoryItem;
import java.util.List;

/**
 * Produces an answer from memory already selected for a question.
 * The default engine quotes matching sentences and does not call a network.
 */
public interface AnswerEngine {

    Answer answer(String question, List<MemoryItem> context, int examined);
}
