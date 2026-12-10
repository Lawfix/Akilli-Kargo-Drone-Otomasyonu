package veri;

// Drone sınıflarının ortak özelliklerini tutan soyut sınıf
public abstract class TeslimatAraci {
    private String droneId;
    private String model;
    private int batarya;
    private double maxKapasite;
    private int maxRuzgarDirenci;
    private String durum;

    // Kurucu metot
    public TeslimatAraci(String droneId, String model, double maxKapasite, int maxRuzgarDirenci) {
        this.droneId = droneId;
        this.model = model;
        this.maxKapasite = maxKapasite;
        this.maxRuzgarDirenci = maxRuzgarDirenci;

        // Yeni drone tam şarjlı ve müsait olarak başlar
        batarya = 100;
        durum = "MÜSAİT";
    }

    // Her drone türü kendi uçuş şartlarını belirler
    public abstract boolean ucabilirMi(double paketAgirligi, int anlikRuzgar);

    // Drone ID bilgisi
    public String getDroneId() {
        return droneId;
    }

    public void setDroneId(String droneId) {
        this.droneId = droneId;
    }

    // Drone model bilgisi
    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    // Batarya seviyesi
    public int getBatarya() {
        return batarya;
    }

    public void setBatarya(int batarya) {
        this.batarya = batarya;
    }

    // Maksimum yük kapasitesi
    public double getMaxKapasite() {
        return maxKapasite;
    }

    // Maksimum rüzgar direnci
    public int getMaxRuzgarDirenci() {
        return maxRuzgarDirenci;
    }

    // Dronun mevcut durumu
    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }
}