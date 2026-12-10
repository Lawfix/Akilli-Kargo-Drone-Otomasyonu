package veri;

// Kargo paketinin bilgilerini tutan sınıf
public class KargoPaketi {
    private String paketId;
    private String alici;
    private String adres;
    private double agirlik;
    private String durum;
    private String atananDroneId;

    // Kurucu metot
    public KargoPaketi(String paketId, String alici, String adres, double agirlik) {
        this.paketId = paketId;
        this.alici = alici;
        this.adres = adres;
        this.agirlik = agirlik;

        // Yeni paket başlangıçta bekleme durumundadır
        durum = "BEKLİYOR";
        atananDroneId = "YOK";
    }

    // Paket ID bilgisini döndürür
    public String getPaketId() {
        return paketId;
    }

    // Alıcı bilgisi
    public String getAlici() {
        return alici;
    }

    public void setAlici(String alici) {
        this.alici = alici;
    }

    // Teslimat adresi
    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    // Paket ağırlığı
    public double getAgirlik() {
        return agirlik;
    }

    public void setAgirlik(double agirlik) {
        this.agirlik = agirlik;
    }

    // Paketin teslimat durumu
    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    // Pakete atanan drone bilgisi
    public String getAtananDroneId() {
        return atananDroneId;
    }

    public void setAtananDroneId(String atananDroneId) {
        this.atananDroneId = atananDroneId;
    }
}