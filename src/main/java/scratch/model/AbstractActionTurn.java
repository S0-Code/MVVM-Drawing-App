package scratch.model;

public abstract  class AbstractActionTurn extends AbstractActionWithParameter{

    public AbstractActionTurn(Pen pen) {
        super(pen);
        setValue(90);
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
