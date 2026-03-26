package pepiniere.model;

public class Client {
    private int    noClient;
    private String nomClient;
    private String noTelephone;

    public Client() {}

    public Client(int noClient, String nomClient, String noTelephone) {
        this.noClient    = noClient;
        this.nomClient   = nomClient;
        this.noTelephone = noTelephone;
    }

    public int    getNoClient()    { return noClient; }
    public String getNomClient()   { return nomClient; }
    public String getNoTelephone() { return noTelephone; }

    public void setNoClient(int v)        { this.noClient    = v; }
    public void setNomClient(String v)    { this.nomClient   = v; }
    public void setNoTelephone(String v)  { this.noTelephone = v; }

    @Override
    public String toString() {
        return noClient + " - " + nomClient + " (" + noTelephone + ")";
    }
}