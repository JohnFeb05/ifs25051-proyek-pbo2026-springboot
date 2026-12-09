package org.delcom.ifs25051springbootscicard.framework.ui.component;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

public class ScienceFormulaRenderer extends Div {
    public ScienceFormulaRenderer(String text) {
        addClassName("formula-renderer");
        setText("");
        if (text == null) return;
        String[] parts = text.split("\\$", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i % 2 == 1) {
                Span formula = new Span("$" + parts[i] + "$");
                formula.addClassName("formula");
                add(formula);
            } else if (!parts[i].isEmpty()) {
                Span prose = new Span(parts[i]);
                prose.getStyle().set("white-space", "pre-wrap");
                add(prose);
            }
        }
    }
}
