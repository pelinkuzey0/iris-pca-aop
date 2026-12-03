# Iris Veri Seti Üzerinde PCA ve AOP Uygulaması

Bu proje, **YAZ16203 Nesneye Yönelik Programlama** dersi kapsamında geliştirilmiştir. Makine öğrenmesinde sıkça kullanılan Iris veri seti üzerinde **Temel Bileşenler Analizi (PCA)** uygulanmasını ve tüm işlem adımlarının **Aspect-Oriented Programming (AOP)** yaklaşımıyla izlenmesini, loglanmasını ve performansının ölçülmesini amaçlar.

## Proje Özellikleri

### 1. Iris Veri Seti ve PCA İşlemleri (`com.pca.core`)
* **Veri Yükleme ve İnceleme:** `iris.csv` dosyasının okunması (`IrisDataLoader`), veri nesnelerinin modellenmesi (`IrisData`) ve veri seti özet bilgilerinin çıkarılması (`DatasetInfo`).
* **Veri Ön İşleme:** PCA öncesinde özelliklerin standardize edilmesi (`DataPreprocessor`).
* **PCA Analizi:** Kovaryans matrisi, özdeğer ve özvektör hesaplamaları (`PCA`, `EigenResult`) ile boyut indirgeme.
* **Görselleştirme:** Açıklanan varyans oranlarının ve indirgenmiş sonuçların konsola ve çıktı dosyalarına aktarılması (`ResultVisualizer`).

### 2. AOP (Aspect-Oriented Programming) İşlemleri (`com.pca.aspect`)
* **Zamanlama ve Performans Ölçümü:** Metod çağrılarının çalışma sürelerinin ölçülmesi (`PerformanceAspect`) ve performans metriklerinin toplanması (`MetricsCollector`).
* **Veri Doğrulama:** Metodlara giren verilerin çalışma öncesinde kontrol edilmesi (`ValidationAspect`).
* **Log Yönetimi:** İşlem adımlarının merkezi olarak loglanması (`LoggingAspect`, `AppLogger`).
* **Hata Yönetimi:** Çalışma zamanı istisnalarının yakalanıp yönetilmesi (`ErrorHandlingAspect`).

## Kurulum ve Çalıştırma

1. Projeyi bilgisayarınıza klonlayın veya indirin.
2. **IntelliJ IDEA** ile `pom.xml` dosyasının bulunduğu ana klasörü açın.
3. Maven bağımlılıklarının (AspectJ vb.) otomatik olarak yüklenmesini bekleyin.
4. `src/main/java/com/pca/Main.java` dosyasını çalıştırın.

## Proje Yapısı

* `src/main/java/com/pca/Main.java` — Ana çalıştırma sınıfı
* `src/main/java/com/pca/core/` — Veri işleme, PCA algoritması ve görselleştirme sınıfları
* `src/main/java/com/pca/aspect/` — Loglama, performans, doğrulama ve hata yönetimi aspect sınıfları
* `src/main/resources/iris.csv` — Iris veri seti
* `pom.xml` — Maven yapılandırma ve bağımlılık dosyası# iris-pca-aop
Nesneye Yönelik Programlama dersi kapsamında Iris veri seti üzerinde PCA analizi ve AOP (loglama, performans, doğrulama, hata yönetimi) uygulaması.
