package scratch.model;

import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

public class DrawRectangle extends AbstractActionWithTwoParameters{

    private final int MIN_VALUE = 20;
    private final int MAX_VALUE = 200;
    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("La valeur doit être comprise entre " + MIN_VALUE + " et " + MAX_VALUE);


    public DrawRectangle(Pen pen) {
        super(pen, "hauteur",20, 200, "largeur",20, 200);

        setName("Rectangle ");
        setValue(new Literal(20));
        setSecondaryValue(new Literal(50));
        setType(Type.DRAW_RECTANGLE);
    }

    DrawRectangle(DrawRectangle drawRectangleOriginal) {
        this(drawRectangleOriginal.getPen());
        setValue(drawRectangleOriginal.valueProperty().get());
        setSecondaryValue(drawRectangleOriginal.secondaryValueProperty().get());
    }

    private void getRectangle (){
        /*
double x_start = x_tortue,
       y_start = y_tortue,
       x_end = x_start + width,
       y_end = y_start + height;

Segment 1 : (x_start, y_start) -> (x_start, y_end)
Segment 2 : (x_start, y_end) -> (x_end, y_end)
Segment 3 : (x_end, y_end) -> (x_end, y_start)
Segment 4 : (x_end, y_start) -> (x_start, y_start)
*/

        Point startPosition = getPen().getPosition();
        double x_start = startPosition.getX().get(),
                y_start = startPosition.getY().get(),
                x_end = x_start + secondaryValueProperty().get().resolve(),
                y_end = y_start + valueProperty().get().resolve();

        Point seg1 = new Point(x_start, y_end);
        getPen().setPosition(seg1);

        Point seg2 = new Point(x_end, y_end);
        getPen().setPosition(seg2);

        Point seg3 = new Point(x_end, y_start);
        getPen().setPosition(seg3);

        Point seg4 = new Point(x_start, y_start);
        getPen().setPosition(seg4);


    }

    @Override
    public void execute() {

        if (!getPen().penIsDownProperty().get()){
            getPen().penDown();
            getRectangle();
            getPen().penUp();
        }else getRectangle();

    }

    @Override
    public Action copy() {
        return new DrawRectangle(this);
    }

    @Override
    public ReadOnlyStringProperty validationMessageProperty() {
        return validationMessage;
    }


}
