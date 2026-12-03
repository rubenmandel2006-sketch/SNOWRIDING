package exceptions;

/** Fichier de domaine mal formé, avec le numéro de la ligne fautive. */
public class InvalidDomainFormatException extends Exception {
    /** Numéro de la ligne fautive (0 = fin du fichier). */
    private final int numeroLigne;

    /**
     * Crée l'exception.
     * @param numeroLigne ligne fautive (0 = constaté à la fin du fichier)
     * @param message explication de l'erreur
     */
    public InvalidDomainFormatException(int numeroLigne, String message) {
        super(numeroLigne > 0 ? "Ligne " + numeroLigne + " : " + message : "Fin du fichier : " + message);
        this.numeroLigne = numeroLigne;
    }

    /**
     * Renvoie le numéro de la ligne fautive (0 = fin du fichier).
     * @return le numéro de la ligne fautive (0 = fin du fichier)
     */
    public int getNumeroLigne() {
        return numeroLigne;
    }
}
