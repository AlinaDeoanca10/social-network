package domain;

/**
 * Reprezinta un utilizator de tip rata
 */
public class Duck extends User {
    private TipRata tip;
    private double viteza;
    private double rezistenta;
    private Card card;

    public Duck(Long id, String username, String email, String password,
                TipRata tip, double viteza, double rezistenta) {
        super(id, username, email, password);
        this.tip = tip;
        this.viteza = viteza;
        this.rezistenta = rezistenta;
    }

    public void participaLaEveniment(String eveniment) {
        System.out.println("Rata " + username + " participa la evenimentul: " + eveniment);
    }

    public void trimiteMesajAutomat() {
        System.out.println("Rata " + username + ": Quack! Am terminat antrenamentul!");
    }

    public double getViteza() { return viteza; }
    public double getRezistenta() { return rezistenta; }
    public TipRata getTip() { return tip; }

    public void setCard(Card card) { this.card = card; }

    @Override
    public String toString() {
        return "Duck{id=" + id +
                ", username='" + username + '\'' +
                ", tip=" + tip +
                ", viteza=" + viteza +
                ", rezistenta=" + rezistenta +
                '}';
    }
}