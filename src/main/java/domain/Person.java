package domain;

/**
 * Reprezinta un utilizator uman.
 */
public class Person extends User {
    private String nume;
    private String prenume;
    private String ocupatie;
    private double nivelEmpatie;

    public Person(Long id, String username, String email, String password,
                  String nume, String prenume, String ocupatie, double nivelEmpatie) {
        super(id, username, email, password);
        this.nume = nume;
        this.prenume = prenume;
        this.ocupatie = ocupatie;
        this.nivelEmpatie = nivelEmpatie;
    }

    public void createEvent(String eventName) {
        System.out.println("Persoana " + username + " a creat evenimentul: " + eventName);
    }

    public String getNume() {
        return nume;
    }

    public String getPrenume() {
        return prenume;
    }

    public String getOcupatie() {
        return ocupatie;
    }

    @Override
    public void sendMessage(User receiver, String content) {
        System.out.println("Persoana " + username + " trimite mesaj: " + content);
        receiver.receiveMessage(this, content);
    }

    @Override
    public void receiveMessage(User sender, String content) {
        System.out.println(username + " (Persoana) a primit mesaj de la " + sender.getUsername() + ": " + content);
    }
    public double getNivelEmpatie() { return nivelEmpatie; }

    @Override
    public String toString() {
        return "Person{id=" + id +
                ", username='" + username + '\'' +
                ", empatie=" + nivelEmpatie +
                '}';
    }

}