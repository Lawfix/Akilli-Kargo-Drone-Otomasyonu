package arayuz;

import is_mantigi.FiloYoneticisi;
import veri.KargoPaketi;
import veri.TeslimatAraci;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AnaEkran extends JFrame {
    // İş mantığındaki metotlara ulaşmak için
    private FiloYoneticisi yonetici;

    // Sayfalar arası geçiş
    private CardLayout sayfaDuzeni;
    private JPanel icerikPaneli;

    // Üst paneldeki rüzgar bilgisi
    private JLabel lblRuzgarBilgisi;

    // Sol menü butonları
    private JButton btnFilo;
    private JButton btnYeniPaket;
    private JButton btnSimulasyon;
    private JButton btnGecmis;
    private JButton btnEnvanter;

    // Filo sayfasındaki tablo
    private DefaultTableModel droneTabloModeli;
    private JTable tblDronelar;

    // Paket ekleme formundaki alanlar
    private JTextField txtAlici;
    private JComboBox<String> cmbBolge;
    private JTextField txtAgirlik;

    // Simülasyon sayfasındaki bileşenler
    private JLabel lblSimulasyonRuzgar;
    private JTextArea txtOlayGunlugu;

    // Teslimat geçmişi ve istatistikler
    private DefaultTableModel paketTabloModeli;
    private JLabel lblIstatistik;

    // Envanter sayfasındaki bileşenler
    private JTextField txtYeniDroneId;
    private JComboBox<String> cmbYeniDroneTipi;
    private DefaultTableModel envanterTabloModeli;
    private JTable tblEnvanterDronelar;

    // Pencere ve menü
    public AnaEkran() {
        yonetici = new FiloYoneticisi();

        // Pencerenin temel ayarları
        setTitle("Otonom Kargo Drone ve Filo Yönetim Otomasyonu");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Üst başlık paneli
        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.setBackground(new Color(28, 39, 51));
        ustPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel lblBaslik = new JLabel("OTONOM DRONE KARGO FİLO SİSTEMİ");
        lblBaslik.setForeground(Color.WHITE);
        lblBaslik.setFont(new Font("Arial", Font.BOLD, 20));

        // Anlık rüzgar hızını gösteren etiket
        lblRuzgarBilgisi = new JLabel("Anlık Rüzgar: " + yonetici.getAnlikRuzgarHizi() + " km/s");
        lblRuzgarBilgisi.setForeground(new Color(45, 190, 230));
        lblRuzgarBilgisi.setFont(new Font("Arial", Font.BOLD, 14));

        ustPanel.add(lblBaslik, BorderLayout.WEST);
        ustPanel.add(lblRuzgarBilgisi, BorderLayout.EAST);
        add(ustPanel, BorderLayout.NORTH);

        // Sol menünün boyut ve renk ayarları
        JPanel solMenu = new JPanel(new GridLayout(6, 1, 5, 10));
        solMenu.setBackground(new Color(33, 45, 58));
        solMenu.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        solMenu.setPreferredSize(new Dimension(210, 0));

        // Menü butonlarının oluşturulması
        btnFilo = new JButton("1. Hava Sahası & Filo");
        btnYeniPaket = new JButton("2. Yeni Paket & Rota");
        btnSimulasyon = new JButton("3. Uçuş Simülasyonu");
        btnGecmis = new JButton("4. Teslimat Geçmişi");
        btnEnvanter = new JButton("5. Envanter & Bakım");

        Font menuFont = new Font("Arial", Font.BOLD, 16);
        JButton[] menuButonlari = {btnFilo, btnYeniPaket, btnSimulasyon, btnGecmis, btnEnvanter};

        // Bütün menü butonlarına aynı tasarım uygulanır
        for (JButton buton : menuButonlari) {
            buton.setFont(menuFont);
            butonRenginiAyarla(buton, new Color(44, 58, 74), new Color(60, 76, 94));
            solMenu.add(buton);
        }

        aktifMenuSec(btnFilo);

        // Sol menünün altındaki proje bilgisi
        JLabel lblProje = new JLabel(
                "<html><center>AKDO v1.0<br>" +
                        "Nesne Tabanlı Programlama<br>" +
                        "2026-2027 Güz Dönemi Projesi<br>" +
                        "Doğuş Üniversitesi</center></html>"
        );

        lblProje.setFont(new Font("Arial", Font.PLAIN, 11));
        lblProje.setForeground(Color.LIGHT_GRAY);
        lblProje.setHorizontalAlignment(SwingConstants.CENTER);
        solMenu.add(lblProje);

        add(solMenu, BorderLayout.WEST);

        // CardLayout ile aynı panelde farklı sayfalar gösterilir
        sayfaDuzeni = new CardLayout();
        icerikPaneli = new JPanel(sayfaDuzeni);

        icerikPaneli.add(filoSayfasiOlustur(), "FILO");
        icerikPaneli.add(paketEkleSayfasiOlustur(), "PAKET");
        icerikPaneli.add(simulasyonSayfasiOlustur(), "SIMULASYON");
        icerikPaneli.add(gecmisSayfasiOlustur(), "GECMIS");
        icerikPaneli.add(envanterSayfasiOlustur(), "ENVANTER");

        add(icerikPaneli, BorderLayout.CENTER);

        // Butonlara tıklandığında ilgili metot çalışır
        btnFilo.addActionListener(e -> btnFiloActionPerformed());

        btnYeniPaket.addActionListener(e -> btnYeniPaketActionPerformed());

        btnSimulasyon.addActionListener(e -> btnSimulasyonActionPerformed());

        btnGecmis.addActionListener(e -> btnGecmisActionPerformed());

        btnEnvanter.addActionListener(e -> btnEnvanterActionPerformed());

        // İlk açılışta tablolar doldurulur
        tablolariGuncelle();
    }

    // Seçilen menü butonunun rengini değiştirir
    private void aktifMenuSec(JButton seciliButon) {
        JButton[] menuButonlari = {btnFilo, btnYeniPaket, btnSimulasyon, btnGecmis, btnEnvanter};

        for (JButton buton : menuButonlari) {
            buton.setBackground(new Color(44, 58, 74));
        }

        seciliButon.setBackground(new Color(15, 135, 170));
    }

    // Butonların ortak renk ve kenarlık ayarları
    private void butonRenginiAyarla(JButton buton, Color renk, Color kenarRengi) {
        buton.setFocusPainted(false);
        buton.setRolloverEnabled(false);
        buton.setBackground(renk);
        buton.setForeground(Color.WHITE);
        buton.setBorder(BorderFactory.createLineBorder(kenarRengi, 1));
    }

    // Tabloların ortak görünüm ayarları
    private void tabloAyarla(JTable tablo) {
        // Kullanıcının tablodaki verileri değiştirmesi engellenir
        tablo.setDefaultEditor(Object.class, null);
        tablo.setRowHeight(30);
        tablo.setBackground(Color.WHITE);
        tablo.setGridColor(new Color(220, 225, 230));
        tablo.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tablo.getTableHeader().setBackground(new Color(36, 76, 130));
        tablo.getTableHeader().setForeground(Color.WHITE);
    }

    // Filo sayfası
    private JPanel filoSayfasiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel baslik = new JLabel("Aktif Drone Filosu ve Kapasite Durumu");
        baslik.setFont(new Font("Arial", Font.BOLD, 20));
        baslik.setForeground(new Color(28, 39, 51));
        panel.add(baslik, BorderLayout.NORTH);

        // Drone tablosunun sütunları
        String[] kolonlar = {"Drone ID", "Model", "Batarya (%)", "Max Yük (kg)", "Rüzgar Limiti", "Durum"};
        droneTabloModeli = new DefaultTableModel(kolonlar, 0);
        tblDronelar = new JTable(droneTabloModeli);
        tabloAyarla(tblDronelar);

        // Tabloya kaydırma çubuğu eklenir
        JScrollPane scrollPane = new JScrollPane(tblDronelar);
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Seçilen dronu şarj etme butonu
        JButton btnSarjEt = new JButton("Seçili Dronu Şarj Et (%100 Yap)");
        btnSarjEt.setFont(new Font("Arial", Font.BOLD, 14));
        butonRenginiAyarla(btnSarjEt, new Color(22, 148, 136), new Color(18, 125, 115));
        btnSarjEt.setPreferredSize(new Dimension(0, 52));

        btnSarjEt.addActionListener(e -> btnSarjEtActionPerformed());

        panel.add(btnSarjEt, BorderLayout.SOUTH);
        return panel;
    }

    // Paket ekleme sayfası
    private JPanel paketEkleSayfasiOlustur() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        Font etiketFont = new Font("Arial", Font.BOLD, 16);
        Font kutuFont = new Font("Arial", Font.PLAIN, 14);

        JLabel baslik = new JLabel("Yeni Kargo Paketi Girişi");
        baslik.setFont(new Font("Arial", Font.BOLD, 20));
        baslik.setForeground(new Color(28, 39, 51));
        baslik.setBounds(40, 25, 350, 30);
        panel.add(baslik);

        // Alıcı adı için etiket ve metin kutusu
        JLabel lblAlici = new JLabel("Alıcı Adı Soyadı:");
        lblAlici.setFont(etiketFont);
        lblAlici.setBounds(40, 85, 220, 30);
        panel.add(lblAlici);

        txtAlici = new JTextField();
        txtAlici.setFont(kutuFont);
        txtAlici.setBounds(270, 85, 350, 32);
        panel.add(txtAlici);

        // Teslimat bölgesi seçimi
        JLabel lblBolge = new JLabel("Teslimat Bölgesi:");
        lblBolge.setFont(etiketFont);
        lblBolge.setBounds(40, 135, 220, 30);
        panel.add(lblBolge);

        // Teslimat yapılabilecek bölgeler
        String[] bolgeler = {"Kadıköy / Moda", "Ümraniye / Çarşı", "Ataşehir / Merkez", "Beşiktaş / Levent", "Üsküdar / Sahil", "Çekmeköy / Mimar Sinan"};
        cmbBolge = new JComboBox<>(bolgeler);
        cmbBolge.setFont(kutuFont);
        cmbBolge.setBounds(270, 135, 350, 32);
        cmbBolge.setBackground(Color.WHITE);
        cmbBolge.setFocusable(false);
        cmbBolge.setBorder(BorderFactory.createLineBorder(Color.BLACK, 0));
        panel.add(cmbBolge);

        // Paket ağırlığının girileceği alan
        JLabel lblAgirlik = new JLabel("Paket Ağırlığı (kg - Max 15):");
        lblAgirlik.setFont(etiketFont);
        lblAgirlik.setBounds(40, 185, 220, 30);
        panel.add(lblAgirlik);

        txtAgirlik = new JTextField();
        txtAgirlik.setFont(kutuFont);
        txtAgirlik.setBounds(270, 185, 350, 32);
        panel.add(txtAgirlik);

        // Paketi kaydetme ve drone atama butonu
        JButton btnKaydet = new JButton("Paketi Ekle ve Otonom Drone Ata");
        btnKaydet.setFont(new Font("Arial", Font.BOLD, 14));
        butonRenginiAyarla(btnKaydet, new Color(22, 148, 136), new Color(18, 125, 115));
        btnKaydet.setBounds(270, 240, 350, 36);
        panel.add(btnKaydet);

        btnKaydet.addActionListener(e -> btnKaydetActionPerformed());

        return panel;
    }

    // Uçuş simülasyonu
    private JPanel simulasyonSayfasiOlustur() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        // Mevcut rüzgar hızını gösterir
        lblSimulasyonRuzgar = new JLabel("Mevcut Rüzgar Hızı: " + yonetici.getAnlikRuzgarHizi() + " km/s");
        lblSimulasyonRuzgar.setFont(new Font("Arial", Font.BOLD, 19));
        lblSimulasyonRuzgar.setForeground(new Color(28, 39, 51));
        lblSimulasyonRuzgar.setBounds(20, 20, 330, 42);
        panel.add(lblSimulasyonRuzgar);

        // Simülasyonda kullanılacak butonlar
        JButton btnUcusTamamla = new JButton("Uçuşları Tamamla (1 Saat İleri Sar)");
        JButton btnRuzgarArtir = new JButton("Rüzgarı Artır (+10 km/s)");
        JButton btnRuzgarAzalt = new JButton("Havayı Sakinleştir (-10 km/s)");

        Font butonFont = new Font("Arial", Font.BOLD, 13);
        btnUcusTamamla.setFont(butonFont);
        btnRuzgarArtir.setFont(butonFont);
        btnRuzgarAzalt.setFont(butonFont);

        butonRenginiAyarla(btnUcusTamamla, new Color(22, 148, 136), new Color(18, 125, 115));
        butonRenginiAyarla(btnRuzgarArtir, new Color(45, 190, 230), new Color(45, 190, 230));
        butonRenginiAyarla(btnRuzgarAzalt, new Color(192, 57, 43), new Color(155, 45, 35));

        // Butonların konum ve boyutları
        btnUcusTamamla.setBounds(360, 20, 330, 42);
        btnRuzgarArtir.setBounds(20, 75, 330, 42);
        btnRuzgarAzalt.setBounds(360, 75, 330, 42);

        panel.add(btnUcusTamamla);
        panel.add(btnRuzgarArtir);
        panel.add(btnRuzgarAzalt);

        // Simülasyon sırasında gerçekleşen olaylar burada gösterilir
        txtOlayGunlugu = new JTextArea();
        txtOlayGunlugu.setEditable(false);
        txtOlayGunlugu.setFont(new Font("Arial", Font.PLAIN, 13));
        txtOlayGunlugu.setText("Sistem başlatıldı. Güvenlik kuralları aktif (Mini Drone Limit: 30 km/s, Ağır Drone Limit: 45 km/s).\n");

        JScrollPane kaydirmaCubugu = new JScrollPane(txtOlayGunlugu);
        kaydirmaCubugu.setBounds(20, 135, 670, 283);
        panel.add(kaydirmaCubugu);

        // Simülasyon butonlarının olayları
        btnRuzgarArtir.addActionListener(e -> btnRuzgarArtirActionPerformed());

        btnRuzgarAzalt.addActionListener(e -> btnRuzgarAzaltActionPerformed());

        btnUcusTamamla.addActionListener(e -> btnUcusTamamlaActionPerformed());

        return panel;
    }

    // Teslimat geçmişi
    private JPanel gecmisSayfasiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel baslik = new JLabel("Tüm Kargo Hareketleri ve Teslimat Kayıtları");
        baslik.setFont(new Font("Arial", Font.BOLD, 20));
        baslik.setForeground(new Color(28, 39, 51));
        panel.add(baslik, BorderLayout.NORTH);

        // Kargo kayıtlarının gösterileceği tablo
        String[] kolonlar = {"Takip No", "Alıcı", "Bölge", "Ağırlık (kg)", "Atanan Drone", "Durum"};
        paketTabloModeli = new DefaultTableModel(kolonlar, 0);
        JTable tblPaketler = new JTable(paketTabloModeli);
        tabloAyarla(tblPaketler);

        JScrollPane scrollPane = new JScrollPane(tblPaketler);
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Toplam ve teslim edilen kargo sayısını gösterir
        lblIstatistik = new JLabel("Toplam Kargo: 0 | Teslim Edilen: 0");
        lblIstatistik.setFont(new Font("Arial", Font.BOLD, 15));
        lblIstatistik.setForeground(new Color(28, 39, 51));
        lblIstatistik.setPreferredSize(new Dimension(0, 40));
        panel.add(lblIstatistik, BorderLayout.SOUTH);

        return panel;
    }

    // Drone envanteri
    private JPanel envanterSayfasiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        Font baslikFont = new Font("Arial", Font.BOLD, 16);
        Font etiketFont = new Font("Arial", Font.BOLD, 13);
        Font kutuFont = new Font("Arial", Font.PLAIN, 14);

        // Yeni drone ekleme formu
        JPanel formPaneli = new JPanel();
        formPaneli.setLayout(null);
        formPaneli.setBackground(Color.WHITE);
        formPaneli.setPreferredSize(new Dimension(0, 155));

        javax.swing.border.TitledBorder formCerceve = BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "Yeni Drone Envanter Kaydı");
        formCerceve.setTitleFont(baslikFont);
        formCerceve.setTitleColor(new Color(28, 39, 51));
        formPaneli.setBorder(formCerceve);

        // Drone ID giriş alanı
        JLabel lblDroneId = new JLabel("Drone ID (Örn: DRN-204):");
        lblDroneId.setFont(etiketFont);
        lblDroneId.setBounds(20, 30, 190, 30);
        formPaneli.add(lblDroneId);

        txtYeniDroneId = new JTextField();
        txtYeniDroneId.setFont(kutuFont);
        txtYeniDroneId.setBounds(220, 30, 350, 30);
        formPaneli.add(txtYeniDroneId);

        // Drone tipi seçim alanı
        JLabel lblDroneTip = new JLabel("Drone Tipi:");
        lblDroneTip.setFont(etiketFont);
        lblDroneTip.setBounds(20, 70, 190, 30);
        formPaneli.add(lblDroneTip);

        String[] droneTipleri = {"Hızlı Mini Drone", "Ağır Yük Dronu"};
        cmbYeniDroneTipi = new JComboBox<>(droneTipleri);
        cmbYeniDroneTipi.setFont(kutuFont);
        cmbYeniDroneTipi.setBounds(220, 70, 350, 30);
        cmbYeniDroneTipi.setBackground(Color.WHITE);
        cmbYeniDroneTipi.setFocusable(false);
        cmbYeniDroneTipi.setBorder(BorderFactory.createLineBorder(Color.BLACK, 0));
        formPaneli.add(cmbYeniDroneTipi);

        // Filoya yeni drone ekleme butonu
        JButton btnDroneEkle = new JButton("Yeni Dronu Filoya Ekle");
        btnDroneEkle.setFont(new Font("Arial", Font.BOLD, 14));
        butonRenginiAyarla(btnDroneEkle, new Color(22, 148, 136), new Color(18, 125, 115));
        btnDroneEkle.setBounds(220, 110, 350, 32);
        formPaneli.add(btnDroneEkle);

        // Envanter tablosunun bulunduğu panel
        JPanel tabloPaneli = new JPanel(new BorderLayout(8, 10));
        tabloPaneli.setBackground(Color.WHITE);
        javax.swing.border.TitledBorder tabloCerceve = BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "Envanter Durumu & Bakım İşlemleri");
        tabloCerceve.setTitleFont(baslikFont);
        tabloCerceve.setTitleColor(new Color(28, 39, 51));
        tabloPaneli.setBorder(BorderFactory.createCompoundBorder(tabloCerceve, BorderFactory.createEmptyBorder(8, 10, 10, 10)));

        // Envanter tablosunun sütunları
        String[] kolonlar = {"Drone ID", "Model", "Batarya (%)", "Max Yük (kg)", "Rüzgar Limiti", "Durum"};
        envanterTabloModeli = new DefaultTableModel(kolonlar, 0);
        tblEnvanterDronelar = new JTable(envanterTabloModeli);
        tabloAyarla(tblEnvanterDronelar);

        JScrollPane scrollPane = new JScrollPane(tblEnvanterDronelar);
        scrollPane.getViewport().setBackground(Color.WHITE);
        tabloPaneli.add(scrollPane, BorderLayout.CENTER);

        // Bakım butonlarının bulunduğu alt panel
        JPanel altButonlar = new JPanel(new GridLayout(1, 2, 12, 0));
        altButonlar.setBackground(Color.WHITE);
        altButonlar.setPreferredSize(new Dimension(0, 36));

        JButton btnBakimaAl = new JButton("Seçili Dronu Bakıma Al");
        JButton btnBakimdanCikar = new JButton("Bakımdan Çıkar (Müsait Yap)");
        btnBakimaAl.setFont(new Font("Arial", Font.BOLD, 14));
        btnBakimdanCikar.setFont(new Font("Arial", Font.BOLD, 14));

        butonRenginiAyarla(btnBakimaAl, new Color(36, 76, 130), new Color(28, 60, 105));
        butonRenginiAyarla(btnBakimdanCikar, new Color(192, 57, 43), new Color(155, 45, 35));

        altButonlar.add(btnBakimaAl);
        altButonlar.add(btnBakimdanCikar);
        tabloPaneli.add(altButonlar, BorderLayout.SOUTH);

        // Form ve tablo panelleri birleştirilir
        panel.add(formPaneli, BorderLayout.NORTH);
        panel.add(tabloPaneli, BorderLayout.CENTER);

        // Envanter butonlarının olayları
        btnDroneEkle.addActionListener(e -> btnDroneEkleActionPerformed());

        btnBakimaAl.addActionListener(e -> btnBakimaAlActionPerformed());

        btnBakimdanCikar.addActionListener(e -> btnBakimdanCikarActionPerformed());

        return panel;
    }

    // Buton işlemleri

    // Filo sayfasını açar
    private void btnFiloActionPerformed() {
        aktifMenuSec(btnFilo);
        tablolariGuncelle();
        sayfaDuzeni.show(icerikPaneli, "FILO");
    }

    // Yeni paket sayfasını açar
    private void btnYeniPaketActionPerformed() {
        aktifMenuSec(btnYeniPaket);
        sayfaDuzeni.show(icerikPaneli, "PAKET");
    }

    // Simülasyon sayfasını açar
    private void btnSimulasyonActionPerformed() {
        aktifMenuSec(btnSimulasyon);
        lblSimulasyonRuzgar.setText("Mevcut Rüzgar Hızı: " + yonetici.getAnlikRuzgarHizi() + " km/s");
        sayfaDuzeni.show(icerikPaneli, "SIMULASYON");
    }

    // Teslimat geçmişi sayfasını açar
    private void btnGecmisActionPerformed() {
        aktifMenuSec(btnGecmis);
        tablolariGuncelle();
        sayfaDuzeni.show(icerikPaneli, "GECMIS");
    }

    // Envanter sayfasını açar
    private void btnEnvanterActionPerformed() {
        aktifMenuSec(btnEnvanter);
        tablolariGuncelle();
        sayfaDuzeni.show(icerikPaneli, "ENVANTER");
    }

    // Seçilen dronu şarj eder
    private void btnSarjEtActionPerformed() {
        int seciliSatir = tblDronelar.getSelectedRow();

        // Tablodan drone seçilmediyse uyarı verilir
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(null, "Lütfen tablodan şarj edilecek bir drone seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Seçilen satırın ilk sütunundan drone ID alınır
        String droneId = droneTabloModeli.getValueAt(seciliSatir, 0).toString();
        yonetici.dronuSarjEt(droneId);
        tablolariGuncelle();
        JOptionPane.showMessageDialog(null, droneId + " şarj edildi ve MÜSAİT durumuna alındı.");
    }

    // Yeni paket kaydetme işlemi
    private void btnKaydetActionPerformed() {
        try {
            // Formdaki bilgiler alınır
            String alici = txtAlici.getText().trim();
            String bolge = cmbBolge.getSelectedItem().toString();
            String agirlikMetni = txtAgirlik.getText().trim().replace(",", ".");

            // Boş alan kontrolü
            if (alici.isEmpty() || agirlikMetni.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Alıcı adı ve ağırlık alanı boş bırakılamaz!", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Girilen ağırlık sayısal değere dönüştürülür
            double agirlik = Double.parseDouble(agirlikMetni);

            // Geçersiz ağırlık değerleri kontrol edilir
            if (agirlik <= 0 || Double.isNaN(agirlik) || Double.isInfinite(agirlik)) {
                JOptionPane.showMessageDialog(null, "Paket ağırlığı 0'dan büyük ve geçerli bir sayı olmalıdır!", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Paket eklenir ve uygun drone aranır
            String sonucMesaji = yonetici.yeniPaketEkleVeAta(alici, bolge, agirlik);
            JOptionPane.showMessageDialog(null, sonucMesaji);

            // İşlemden sonra form temizlenir
            txtAlici.setText("");
            txtAgirlik.setText("");
            tablolariGuncelle();

        } catch (NumberFormatException ex) {
            // Ağırlık alanına sayı dışında geçersiz bir değer girilirse hata verilir
            JOptionPane.showMessageDialog(null, "Lütfen ağırlık kısmına geçerli bir sayı giriniz! (Örn: 2.5)", "Format Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Rüzgar hızını 10 artırır
    private void btnRuzgarArtirActionPerformed() {
        String mesaj = yonetici.ruzgarGuncelle(10);
        ekranlariGuncelle(mesaj);
    }

    // Rüzgar hızını 10 azaltır
    private void btnRuzgarAzaltActionPerformed() {
        String mesaj = yonetici.ruzgarGuncelle(-10);
        ekranlariGuncelle(mesaj);
    }

    // Aktif uçuşları tamamlar
    private void btnUcusTamamlaActionPerformed() {
        String mesaj = yonetici.ucuslariTamamla();
        ekranlariGuncelle(mesaj);
    }

    // Yeni drone ekleme işlemi
    private void btnDroneEkleActionPerformed() {
        String id = txtYeniDroneId.getText().trim().toUpperCase();
        String tip = cmbYeniDroneTipi.getSelectedItem().toString();

        // Drone ID alanı boş bırakılamaz
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Lütfen Drone ID giriniz!", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sonuc = yonetici.yeniDroneEkle(id, tip);
        JOptionPane.showMessageDialog(null, sonuc);
        txtYeniDroneId.setText("");
        tablolariGuncelle();
    }

    // Seçilen dronu bakıma alır
    private void btnBakimaAlActionPerformed() {
        int seciliSatir = tblEnvanterDronelar.getSelectedRow();

        // Drone seçilip seçilmediği kontrol edilir
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(null, "Lütfen tablodan bir drone seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String droneId = envanterTabloModeli.getValueAt(seciliSatir, 0).toString();
        yonetici.droneDurumGuncelle(droneId, "BAKIMDA");
        tablolariGuncelle();
        JOptionPane.showMessageDialog(null, droneId + " bakıma alındı. Uçuşlara katılamayacak.");
    }

    // Seçilen dronu bakımdan çıkarır
    private void btnBakimdanCikarActionPerformed() {
        int seciliSatir = tblEnvanterDronelar.getSelectedRow();

        // Drone seçilip seçilmediği kontrol edilir
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(null, "Lütfen tablodan bir drone seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String droneId = envanterTabloModeli.getValueAt(seciliSatir, 0).toString();
        yonetici.droneDurumGuncelle(droneId, "MÜSAİT");
        tablolariGuncelle();
        JOptionPane.showMessageDialog(null, droneId + " bakımdan çıktı ve MÜSAİT durumuna alındı.");
    }

    // Rüzgar bilgilerini ve olay günlüğünü günceller
    private void ekranlariGuncelle(String mesaj) {
        lblRuzgarBilgisi.setText("Anlık Rüzgar: " + yonetici.getAnlikRuzgarHizi() + " km/s");
        lblSimulasyonRuzgar.setText("Mevcut Rüzgar Hızı: " + yonetici.getAnlikRuzgarHizi() + " km/s");
        txtOlayGunlugu.append(">> " + mesaj + "\n");
        tablolariGuncelle();
    }

    // Tablolardaki kayıtları yenile
    private void tablolariGuncelle() {
        // Eski drone kayıtları tablodan temizlenir
        droneTabloModeli.setRowCount(0);
        envanterTabloModeli.setRowCount(0);

        // Drone listesindeki bilgiler tablolara aktarılır
        for (TeslimatAraci drone : yonetici.getDroneListesi()) {
            Object[] satir = {
                    drone.getDroneId(),
                    drone.getModel(),
                    "%" + drone.getBatarya(),
                    drone.getMaxKapasite() + " kg",
                    drone.getMaxRuzgarDirenci() + " km/s",
                    drone.getDurum()
            };

            droneTabloModeli.addRow(satir);
            envanterTabloModeli.addRow(satir);
        }

        // Kargo tablosu temizlenir
        paketTabloModeli.setRowCount(0);
        int teslimSayisi = 0;
        int toplamSayi = yonetici.getPaketListesi().size();

        // Kargo listesindeki bilgiler tabloya aktarılır
        for (KargoPaketi paket : yonetici.getPaketListesi()) {

            // Teslim edilen paketlerin sayısı hesaplanır
            if (paket.getDurum().equals("TESLİM EDİLDİ")) {
                teslimSayisi++;
            }

            Object[] satir = {
                    paket.getPaketId(),
                    paket.getAlici(),
                    paket.getAdres(),
                    paket.getAgirlik() + " kg",
                    paket.getAtananDroneId(),
                    paket.getDurum()
            };

            paketTabloModeli.addRow(satir);
        }

        // Teslimat istatistikleri güncellenir
        lblIstatistik.setText("Toplam Kayıtlı Kargo: " + toplamSayi + "   |   Başarıyla Teslim Edilen: " + teslimSayisi);
    }

    // Programın başlangıç noktası
    public static void main(String[] args) {
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));

        // Ana pencerenin oluşturulması ve gösterilmesi
        SwingUtilities.invokeLater(() -> {
            AnaEkran ekran = new AnaEkran();
            ekran.setVisible(true);
        });
    }
}