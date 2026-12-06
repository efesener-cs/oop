# Geçici Codex devir notu — Zed Java / JDTLS

## Görev ve sınırlar

- Proje: `/home/tarnished/Projects/apps/oop` (Arch Linux, Maven, Java 25 hedefi). Kullanıcı Türkçe yanıt istiyor.
- `Language server java` başlatılırken bağlantının neden koptuğunu araştır. Kullanıcı yerel tanı adımlarını kendisi tekrarlamak yerine ajanın terminalden yapmasını istiyor.
- Önce salt okunur incele. Java kaynaklarını, `.zed/settings.json` dosyasını, sistem varsayılan JDK'sını veya önbelleği açık izin olmadan değiştirme. `.env` dosyasını açma, kimlik bilgilerini loglardan yanıta taşıma.

## Doğrulanmış durum

- Java uygulaması ve PostgreSQL sorgusu son durumda çalışıyor (`2` yazıyor). Önceki JDBC hataları bu incelemenin konusu değil. Otomatik `Run Main` görevinin Maven çıktı satırları da JDTLS başlatma hatasından ayrı.
- Zed bildirimi: `initializing server java, id 13: Server reset the connection`. Görünen stderr yalnızca `WARNING: Using incubator modules: jdk.incubator.vector` ve Logback sağlayıcısının kaydedildiğini belirten `INFO` satırı (6 Aralık 2026, 21:01:13). Bu satırlar kök nedeni göstermiyor.
- Kullanıcının Zed terminalinde `java -version`: OpenJDK `27.0.1.1`; `JAVA_HOME` boş; `command -v jdtls` çıktı vermedi. Bu, Zed'in fiilen hangi JVM'i başlattığını tek başına kanıtlamıyor.
- Kullanıcı Zed log panelini boş gördü; `~/.cache` altında altı `jdtls-*/.metadata/.log` dosyası bulundu. Önceki ajan terminal izni olmadığı için bu dosyaları okuyamadı. Projede `.zed/settings.json` var; içeriği bu devir için okunmadı.

## İlk adımlar

1. `.zed/settings.json` ve gerekirse Zed kullanıcı ayarlarından yalnızca Java/JDTLS ile ilgili seçenekleri kontrol et. Kullanılan eklenti sürümünü ve varsa `java_home`, özel başlatıcı veya veri dizini ayarını belirle.
2. [Güncel Java eklentisi kaynağına](https://github.com/zed-extensions/java/blob/main/src/jdtls.rs) göre varsayılan veri dizini, çalışma alanı kök yolunun SHA-1 özetiyle adlandırılıyor. `printf '%s' '/home/tarnished/Projects/apps/oop' | sha1sum` ile aday dizini bul; `${XDG_CACHE_HOME:-$HOME/.cache}/jdtls-<özet>/.metadata/.log` dosyasında yakın tarihteki `!MESSAGE`, `!STACK` ve `Caused by` satırlarını incele. Eşleşme yoksa mevcut logları zaman ve proje yolu üzerinden eşleştir. Eski logu yeni hatanın kanıtı sayma.
3. Log kesin neden vermiyorsa `archlinux-java status` ile kurulu JDK'ları listele. Güncel [Zed Java belgeleri](https://zed.dev/docs/languages/java) yönetilen JDTLS için en az Java 25 istiyor. JDK 25 zaten kuruluysa, yalnız JDTLS'yi `lsp.jdtls.settings.java_home` üzerinden JDK 25'e sabitleyerek kontrollü karşılaştırma öner; ayar değişikliğini izinsiz uygulama. Java 27'yi kanıt olmadan suçlama.
4. Kullanıcıya somut log bulgusunu, doğrulanmış kök nedeni veya hâlâ eksik kanıtı ve en küçük sonraki adımı bildir. Bu dosya devir tamamlandıktan sonra kaldırılabilir.
