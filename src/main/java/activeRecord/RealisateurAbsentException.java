package activeRecord;

public class RealisateurAbsentException extends Exception {
    public RealisateurAbsentException() {
        super("Le réalisateur est absent de la base de données");
    }

    public RealisateurAbsentException(String message) {
        super(message);
    }
}
