package h13.views.dialog;

import dev.tamboui.layout.Constraint;
import dev.tamboui.layout.Layout;
import dev.tamboui.layout.Rect;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.ArrayList;
import java.util.List;

@DoNotTouch
public final class DialogLayout {

    private final Layout horizontalLayout;
    private final Layout verticalLayout;

    private DialogLayout(Layout horizontalLayout, Layout verticalLayout) {
        this.horizontalLayout = horizontalLayout;
        this.verticalLayout = verticalLayout;
    }

    public static DialogLayout newInstance(Constraint... constraints) {
        Layout horizontalLayout = Layout.horizontal()
            .constraints(
                Constraint.fill(), // left margin
                Constraint.fill(), // content
                Constraint.fill() // right margin
            );

        List<Constraint> actualConstraints = new ArrayList<>();
        actualConstraints.add(Constraint.fill()); // top margin
        actualConstraints.addAll(List.of(constraints)); // dialog constraints
        actualConstraints.add(Constraint.fill()); // bottom margin
        Layout verticalLayout = Layout.vertical().constraints(actualConstraints.toArray(Constraint[]::new));

        return new DialogLayout(horizontalLayout, verticalLayout);
    }

    public List<Rect> split(Rect area) {
        List<Rect> centerRows = verticalLayout.split(horizontalLayout.split(area).get(1));
        return centerRows.subList(1, centerRows.size() - 1);
    }
}
