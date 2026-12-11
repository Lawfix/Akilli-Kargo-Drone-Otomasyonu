package is_mantigi;

import veri.AgirYukDrone;
import veri.HizliMiniDrone;
import veri.KargoPaketi;
import veri.TeslimatAraci;
import java.util.ArrayList;

public class FiloYoneticisi {
    // Drone ve kargo bilgilerinin tutulduğu listeler
    private ArrayList<TeslimatAraci> droneListesi;
    private ArrayList<KargoPaketi> paketListesi;
    private int anlikRuzgarHizi;

    // Kurucu metot
    public FiloYoneticisi() {
        droneListesi = new ArrayList<>();
        paketListesi = new ArrayList<>();
        anlikRuzgarHizi = 15;
        hazirVerileriYukle();
    }

    // Program açıldığında örnek verileri yükler
    private void hazirVerileriYukle() {
        // Başlangıçta filoda bulunan dronelar
        droneListesi.add(new AgirYukDrone("DRN-101", "Ağır Yük Dronu"));
        droneListesi.add(new AgirYukDrone("DRN-102", "Ağır Yük Dronu"));

        // Bataryası düşük olan drone
        AgirYukDrone drone3 = new AgirYukDrone("DRN-103", "Ağır Yük Dronu");
        drone3.setBatarya(15);
        drone3.setDurum("ŞARJDA");
        droneListesi.add(drone3);

        droneListesi.add(new HizliMiniDrone("DRN-201", "Hızlı Mini Drone"));
        droneListesi.add(new HizliMiniDrone("DRN-202", "Hızlı Mini Drone"));

        HizliMiniDrone drone6 = new HizliMiniDrone("DRN-203", "Hızlı Mini Drone");
        drone6.setBatarya(65);
        droneListesi.add(drone6);

        // Örnek kargo kayıtları
        KargoPaketi paket1 = new KargoPaketi("KRG-1001", "Ahmet Yılmaz", "Kadıköy / Moda", 2.1);
        paket1.setDurum("TESLİM EDİLDİ");
        paket1.setAtananDroneId("DRN-201");
        paketListesi.add(paket1);

        KargoPaketi paket2 = new KargoPaketi("KRG-1002", "Zeynep Kaya", "Ümraniye / Çarşı", 8.5);
        paket2.setDurum("TESLİM EDİLDİ");
        paket2.setAtananDroneId("DRN-101");
        paketListesi.add(paket2);

        KargoPaketi paket3 = new KargoPaketi("KRG-1003", "Mehmet Demir", "Ataşehir / Merkez", 1.4);
        paketListesi.add(paket3);
    }

    // Filoya yeni drone ekleme
    public String yeniDroneEkle(String droneId, String tip) {
        // Aynı ID'ye sahip drone var mı kontrol edilir
        for (TeslimatAraci drone : droneListesi) {
            if (drone.getDroneId().equalsIgnoreCase(droneId)) {
                return "HATA: " + droneId + " numaralı drone zaten filoda mevcut!";
            }
        }

        // Seçilen drone tipine göre nesne oluşturulur
        if (tip.equals("Ağır Yük Dronu")) {
            droneListesi.add(new AgirYukDrone(droneId, "Ağır Yük Dronu"));
        } else {
            droneListesi.add(new HizliMiniDrone(droneId, "Hızlı Mini Drone"));
        }

        return "BAŞARILI: " + droneId + " kodlu " + tip + " filoya eklendi.";
    }

    // Dronun bakım veya müsaitlik durumunu değiştirir
    public void droneDurumGuncelle(String droneId, String yeniDurum) {
        TeslimatAraci drone = droneBul(droneId);

        if (drone != null) {
            drone.setDurum(yeniDurum);
        }
    }

    // Yeni kargo ekleme ve uygun drone atama
    public String yeniPaketEkleVeAta(String alici, String adres, double agirlik) {
        // Paket sayısına göre otomatik takip numarası oluşturulur
        String yeniId = "KRG-" + (1001 + paketListesi.size());
        KargoPaketi yeniPaket = new KargoPaketi(yeniId, alici, adres, agirlik);
        paketListesi.add(yeniPaket);

        // Paketin ağırlık sınırı kontrol edilir
        if (agirlik > 15.0) {
            yeniPaket.setDurum("İPTAL EDİLDİ (Aşırı Yük)");
            return "UYARI: Paket 15 kg sınırını aştığı için reddedildi!";
        }

        // İlk uygun dronu bul
        TeslimatAraci secilenDrone = null;

        // 1. Aşama: Paket 3 kg veya altındaysa önce Hızlı Mini Drone aranır
        if (agirlik <= 3.0) {
            for (TeslimatAraci drone : droneListesi) {
                if (drone.getModel().equals("Hızlı Mini Drone") && drone.ucabilirMi(agirlik, anlikRuzgarHizi)) {
                    secilenDrone = drone;
                    break;
                }
            }
        }

        // 2. Aşama: Uygun mini drone yoksa (veya paket 3 kg'dan ağırsa) Ağır Yük Dronu aranır
        if (secilenDrone == null) {
            for (TeslimatAraci drone : droneListesi) {
                if (drone.ucabilirMi(agirlik, anlikRuzgarHizi)) {
                    secilenDrone = drone;
                    break;
                }
            }
        }

        // Uygun drone bulunduysa paket teslimata çıkarılır
        if (secilenDrone != null) {
            secilenDrone.setDurum("GÖREVDE");
            yeniPaket.setDurum("YOLDA");
            yeniPaket.setAtananDroneId(secilenDrone.getDroneId());

            return "BAŞARILI: Paket " + secilenDrone.getDroneId() + " (" + secilenDrone.getModel() + ") ile yola çıktı.";
        } else {
            // Uygun drone yoksa paket beklemeye alınır
            yeniPaket.setDurum("BEKLİYOR");
            return "BİLGİ: Şu an uygun drone yok veya rüzgar yüksek (" + anlikRuzgarHizi + " km/s). Paket beklemeye alındı.";
        }
    }

    // Rüzgar hızını değiştirme
    public String ruzgarGuncelle(int degisim) {
        anlikRuzgarHizi += degisim;

        // Rüzgar hızının negatif olması engellenir
        if (anlikRuzgarHizi < 0) {
            anlikRuzgarHizi = 0;
        }

        int iptalSayisi = 0;

        // Yolda olan paketlerin uçuş durumunu kontrol et
        for (KargoPaketi paket : paketListesi) {
            if (paket.getDurum().equals("YOLDA")) {
                TeslimatAraci drone = droneBul(paket.getAtananDroneId());

                // Rüzgar sınırı aşılırsa uçuş iptal edilir
                if (drone != null && anlikRuzgarHizi > drone.getMaxRuzgarDirenci()) {
                    paket.setDurum("RÜZGAR İPTALİ");
                    paket.setAtananDroneId("YOK");
                    drone.setDurum("MÜSAİT");

                    // Dönüş sırasında harcanan batarya
                    int yeniBatarya = drone.getBatarya() - 10;

                    // Batarya değeri en az 10 olarak tutulur
                    if (yeniBatarya < 10) {
                        yeniBatarya = 10;
                    }

                    drone.setBatarya(yeniBatarya);
                    iptalSayisi++;
                }
            }
        }

        // İptal edilen uçuş varsa kullanıcıya bildirilir
        if (iptalSayisi > 0) {
            return "DİKKAT! Rüzgar " + anlikRuzgarHizi + " km/s oldu. Güvenlik nedeniyle " + iptalSayisi + " uçuş iptal edilip üsse döndürüldü!";
        }

        return "Rüzgar hızı güncellendi: " + anlikRuzgarHizi + " km/s";
    }

    // Aktif uçuşları tamamlama
    public String ucuslariTamamla() {
        int tamamlanan = 0;

        // Yolda olan paketler kontrol edilir
        for (KargoPaketi paket : paketListesi) {
            if (paket.getDurum().equals("YOLDA")) {
                paket.setDurum("TESLİM EDİLDİ");
                TeslimatAraci drone = droneBul(paket.getAtananDroneId());

                if (drone != null) {
                    // Teslimat sonrası batarya 25 puan azaltılır
                    int yeniBatarya = drone.getBatarya() - 25;

                    // Bataryanın negatif olması engellenir
                    if (yeniBatarya < 0) {
                        yeniBatarya = 0;
                    }

                    drone.setBatarya(yeniBatarya);

                    // Batarya %20'nin altındaysa drone şarja alınır
                    if (yeniBatarya < 20) {
                        drone.setDurum("ŞARJDA");
                    } else {
                        drone.setDurum("MÜSAİT");
                    }
                }

                tamamlanan++;
            }
        }

        // Tamamlanan teslimat sayısı kontrol edilir
        if (tamamlanan == 0) {
            return "Şu an havada teslimat yapan drone bulunmuyor.";
        }

        return tamamlanan + " adet kargo başarıyla teslim edildi ve dronelar üsse döndü.";
    }

    // Seçilen dronun bataryasını %100 yapar
    public void dronuSarjEt(String droneId) {
        TeslimatAraci drone = droneBul(droneId);

        if (drone != null) {
            drone.setBatarya(100);
            drone.setDurum("MÜSAİT");
        }
    }

    // ID bilgisine göre drone arama
    private TeslimatAraci droneBul(String id) {
        for (TeslimatAraci drone : droneListesi) {
            if (drone.getDroneId().equals(id)) {
                return drone;
            }
        }

        // Drone bulunamadıysa null döndürülür
        return null;
    }

    // Getter metotları
    public ArrayList<TeslimatAraci> getDroneListesi() {
        return droneListesi;
    }

    public ArrayList<KargoPaketi> getPaketListesi() {
        return paketListesi;
    }

    public int getAnlikRuzgarHizi() {
        return anlikRuzgarHizi;
    }
}
