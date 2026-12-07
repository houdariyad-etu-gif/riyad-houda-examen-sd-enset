package ma.enset.exam.beneficiary.query;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ma.enset.exam.beneficiary.domain.PersonType;

@Entity
@Table(name = "beneficiary_projection")
public class BeneficiaryProjection {

    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;

    @Enumerated(EnumType.STRING)
    private PersonType typePersonne;

    protected BeneficiaryProjection() {
    }

    public BeneficiaryProjection(String id, String nom, String prenom, String rib, PersonType typePersonne) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.typePersonne = typePersonne;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getRib() {
        return rib;
    }

    public PersonType getTypePersonne() {
        return typePersonne;
    }
}
