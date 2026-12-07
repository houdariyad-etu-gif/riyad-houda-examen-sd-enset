package ma.enset.exam.beneficiary.domain;

public class BeneficiaryCreatedEvent {

    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType typePersonne;

    public BeneficiaryCreatedEvent() {
    }

    public BeneficiaryCreatedEvent(String id, String nom, String prenom, String rib, PersonType typePersonne) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.typePersonne = typePersonne;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getRib() {
        return rib;
    }

    public void setRib(String rib) {
        this.rib = rib;
    }

    public PersonType getTypePersonne() {
        return typePersonne;
    }

    public void setTypePersonne(PersonType typePersonne) {
        this.typePersonne = typePersonne;
    }
}
