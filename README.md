# Royal Taksi Android — native starter

Bu proje WebView kullanmaz. Android tarafında yerel Java arayüzü vardır ve `https://royalwp.tech` adresindeki mevcut QR panel API'sine HTTPS istekleri gönderir.

## GitHub Actions ile APK alma
1. Bu ZIP'i bilgisayar/telefon üzerinden GitHub'da yeni ve **Private** bir depoya yükleyin (ZIP'i açıp içindeki dosyaları depoya yükleyin; ZIP'in kendisini tek dosya olarak koymayın).
2. Depoda `Actions` sekmesine girin.
3. `Build Royal Taksi APK` iş akışını seçip `Run workflow` düğmesine basın. `main`/`master` dalına push yapılınca da otomatik çalışır.
4. Çalışma tamamlanınca workflow sayfasındaki **Artifacts** bölümünden `royal-taksi-debug-apk` dosyasını indirin; ZIP içindeki `app-debug.apk` Android telefona kurulabilir.

## Önemli kapsam ve test notları
- Giriş, hesapları listeleme/ekleme, sohbet listesi, metin mesajlarını görüntüleme/gönderme için ilk native iskelet.
- Bu ilk sürüm henüz QR görseli üretmez, medya göndermez, Android push bildirimi veya canlı WebSocket güncellemesi içermez. QR alanı şimdilik sunucudan gelen değeri metin olarak gösterir; QR eşleştirmesi için görsel QR ekranı eklenmeden kullanıma hazır değildir.
- Sohbet API'siyle gerçek veri uyumu ve canlı sunucu testi yapılmadan üretim uygulaması olarak dağıtmayın.
- Sunucu tarafındaki mevcut API, panel parolasıyla giriş yapıp HttpOnly `panel_session` çerezi döndürür. Uygulama çerezi bellekte tutar; uygulama yeniden açıldığında yeniden giriş gerekebilir.
- APK'ya yönetici parolası, VPS parolası veya WhatsApp oturum anahtarları gömülmez.
- Sunucu projesinin kendisi bu Android deposuna kopyalanmamıştır; mevcut VPS kurulumu korunur.
