package veri;

// TeslimatAraci sınıfından kalıtım alır
public class HizliMiniDrone extends TeslimatAraci {
    private boolean turboMod;

    // Kurucu metot
    public HizliMiniDrone(String droneId, String model) {
        // Kapasite 3 kg, rüzgar sınırı 30 km/sa
        super(droneId, model, 3.0, 30);
        turboMod = true;
    }

    // Dronun uçuş şartlarını kontrol eder
    public boolean ucabilirMi(double paketAgirligi, int anlikRuzgar) {
        // Bütün şartlar sağlanırsa drone uçabilir
        return paketAgirligi <= getMaxKapasite()
                && anlikRuzgar <= getMaxRuzgarDirenci()
                && getBatarya() >= 15
                && getDurum().equals("MÜSAİT");
    }

    // Turbo modunun durumunu döndürür
    public boolean isTurboMod() {
        return turboMod;
    }
}