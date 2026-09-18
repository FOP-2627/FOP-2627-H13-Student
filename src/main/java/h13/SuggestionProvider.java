package h13;

import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.List;

@DoNotTouch
@FunctionalInterface
public interface SuggestionProvider {

    List<String> getSuggestions(String prefix);
}
