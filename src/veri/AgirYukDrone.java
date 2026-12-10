package veri;

// TeslimatAraci sınıfından kalıtım alır
public class AgirYukDrone extends TeslimatAraci {
    private boolean ciftPervaneModu;

    // Kurucu metot
    public AgirYukDrone(String droneId, String model) {
        // Kapasite 15 kg, rüzgar sınırı 45 km/sa
        super(droneId, model, 15.0, 45);
        ciftPervaneModu = true;
    }

    // Dronun uçuş şartlarını kontrol eder
    public boolean ucabilirMi(double paketAgirligi, int anlikRuzgar) {
        // Bütün şartlar sağlanırsa drone uçabilir
        return paketAgirligi <= getMaxKapasite()
                && anlikRuzgar <= getMaxRuzgarDirenci()
                && getBatarya() >= 20
                && getDurum().equals("MÜSAİT");
    }

    // Çift pervane modunun durumunu döndürür
    public boolean isCiftPervaneModu() {
        return ciftPervaneModu;
    }
}