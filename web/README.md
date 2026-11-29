# kökiz Web Uygulaması

Android uygulamasıyla aynı **Firebase Authentication** ve özel adlı **Cloud Firestore** veritabanını (`ai-studio-android-kkiz-3bbdb1bc-c6c9-41e5-9aa3-32ac1a782777`) paylaşan React + TypeScript web arayüzü.

## Kurulum ve Çalıştırma

```bash
cd web
cp .env.example .env
# .env içine Firebase Web App yapılandırma değerlerini ekleyin
npm install
npm run dev
```

## Üretim Derlemesi

```bash
npm run build
```

## Özellikler

- **Üç Tema:** Sıcak Keten (varsayılan), Tam Siyah ve Aydınlık temaları.
- **Ortak Bulut Senkronizasyonu:** Google ile Oturum Açma, profil, `misconceptions` (Eksiklerim) ve `labSessions` koleksiyonlarıyla gerçek zamanlı eşleme.
- **Modüller:** Akış (Sürekli Akış + 10 Soruluk Hızlı Tarama), kökiz Lab, etkileşimli 3D Lab, Sinaptik, kökiz Sohbet, Eksiklerim, Derslerim (canlı pasta grafik), Kütüphane, Profil/Program ve Yardım/KVKK.
- **KVKK ve Şeffaflık:** Yapay zekâ isteklerine ad, soyad ve e-posta kesinlikle gönderilmez; KVKK onay kontrolü misafir deneme düşümünden önce uygulanır.
