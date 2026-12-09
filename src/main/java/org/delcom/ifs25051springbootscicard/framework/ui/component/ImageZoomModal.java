package org.delcom.ifs25051springbootscicard.framework.ui.component;

import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.button.Button;

public class ImageZoomModal extends Dialog {
    public ImageZoomModal(String imageUrl) {
        setHeaderTitle("Diagram sains");
        setWidth("min(95vw, 1000px)");
        Image image = new Image(imageUrl, "Diagram sains");
        image.setWidthFull();
        image.getStyle().set("object-fit", "contain").set("max-height", "80vh");
        Button close = new Button("Tutup", event -> close());
        getFooter().add(close);
        add(image);
    }
}
