package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

@Route("")
public class HomeView extends Div implements BeforeEnterObserver {
    @Override public void beforeEnter(BeforeEnterEvent event) {
        event.forwardTo("dashboard");
    }
}
