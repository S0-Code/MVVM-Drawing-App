package scratch.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public abstract  class AbstractActionTurn extends AbstractActionWithParameter{

    private final IntegerProperty angle = new SimpleIntegerProperty(90);


    public AbstractActionTurn(Pen pen) {
        super(pen);
        setValue(angle.get());
    }

    public IntegerProperty angleProperty() { return angle; }

    public int getAngle() { return angle.get(); }

    public void setAngle(int value) {
        if (value >= 1 && value <= 180) {
            this.angle.set(value);
            setValue(value);
        }
    }



//    @Override
//    public void setValue(int value) {
//        //TODO :Il faut enregistrer l'erreur dans le modèle et signaler que le programme est invalide(
//        //Donc ne pas vérifier ici dans le setter
//        if (value >=1 && value <= 180 )
//            super.setValue(value);
//        else {
//            throw new RuntimeException("La valeur doit être comprise entre 1 et 180.");
//        }
//
//    }
}
