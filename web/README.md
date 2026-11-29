# kökiz Web Uygulaması

Android uygulamasıyla aynı tasarım dili, tema sistemi, pedagojik akış ve isteğe bağlı **Firebase Authentication / Cloud Firestore** mimarisini paylaşan React + TypeScript web arayüzü.

## API Anahtarsız Hızlı Çalıştırma (Misafir / Demo Modu)

Herhangi bir `.env` dosyası veya API anahtarı oluşturmadan doğrudan çalıştırılabilir:

```bash
cd web
npm install
npm run dev
```

Uygulama ortam değişkeni bulamadığında otomatik olarak **Misafir / Demo Modu** ile açılır ve tüm modüller hazır örnek veriler ve yerel pedagojik teşhis motoruyla çalışır.

İsteğe bağlı olarak **Ayarlar > İsteğe Bağlı Gemini API Anahtarı (Yerel Oturum)** alanından girilen Gemini API anahtarı sunucuya gönderilmez; yalnızca tarayıcı sekmesindeki `sessionStorage` içinde tutulur.

## İsteğe Bağlı Bulut Kurulumu (.env)

```bash
cd web
cp .env.example .env
# .env içine yalnızca kendi Firebase Web App değerlerinizi ekleyin
```

## Üretim Derlemesi

```bash
npm run build
```

## Özellikler

- **Üç Tema:** Sıcak Keten (varsayılan), Tam Siyah ve Aydınlık temaları.
- **Modüller:** Akış (Sürekli Akış + 10 Soruluk Hızlı Tarama), kökiz Lab, etkileşimli 3D Lab, Sinaptik, kökiz Sohbet, Eksiklerim, Derslerim (canlı pasta grafik), Kütüphane, Profil/Program ve Yardım/KVKK.
- **KVKK ve Şeffaflık:** Yapay zekâ isteklerine ad, soyad ve e-posta kesinlikle gönderilmez; KVKK onay kontrolü misafir deneme düşümünden önce uygulanır.
